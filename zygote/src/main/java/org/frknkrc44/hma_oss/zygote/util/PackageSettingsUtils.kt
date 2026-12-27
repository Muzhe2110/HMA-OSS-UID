package org.frknkrc44.hma_oss.zygote.util

import android.annotation.SuppressLint
import android.os.Build
import android.util.ArraySet
import android.util.SparseArray
import com.v7878.unsafe.Reflection.unreflect
import icu.nullptr.hidemyapplist.common.Constants.sharedUsersShouldNotHide
import icu.nullptr.hidemyapplist.common.Utils.getAppIdFromCallingUid
import org.frknkrc44.hma_oss.zygote.service.SystemServerHook
import org.frknkrc44.hma_oss.zygote.service.UserService.service
import org.frknkrc44.hma_oss.zygote.util.Logcat.logE
import org.frknkrc44.hma_oss.zygote.util.Logcat.logW
import org.frknkrc44.hma_oss.zygote.util.ServiceUtils.binderLocalScope
import org.frknkrc44.hma_oss.zygote.util.ZLUtils.findField
import java.lang.invoke.MethodHandle
import java.util.concurrent.ConcurrentHashMap

@SuppressLint("PrivateApi")
object PackageSettingsUtils {
    const val TAG = "PackageSettingsUtils"

    private val candidateComputerClasses by lazy {
        listOf(
            "com.android.server.pm.ComputerEngine",
            "com.android.server.pm.PackageManagerService\$ComputerEngine",
            "com.android.server.pm.PackageManagerServiceEx",
            "com.android.server.pm.PackageManagerService"
        ).mapNotNull { name ->
            runCatching { SystemServerHook.classLoader.loadClass(name) }.getOrNull()
        }.distinct()
    }

    @Volatile
    private var reflectWarned = false

    private fun warnOnce(cause: Throwable, site: String) {
        if (reflectWarned) return
        synchronized(this) {
            if (!reflectWarned) {
                logW(TAG, cause) { "@$site: reflection failed on this ROM, falling back to IPackageManager" }
                reflectWarned = true
            }
        }
    }

    private inline fun <T : Any> safeReflect(site: String, block: () -> T?): T? = try {
        block()
    } catch (cause: Throwable) {
        if (cause is VirtualMachineError || cause is ThreadDeath) throw cause
        warnOnce(cause, site)
        null
    }

    @Volatile
    private var settingsResolved = false

    @Volatile
    private var cachedSettings: Any? = null

    val systemPackagesShouldNotHide by lazy {
        mutableSetOf<String>().apply {
            sharedUsersShouldNotHide.forEach { sharedUser ->
                addAll(resolvePackageNames(sharedUser))
            }
        }
    }

    fun resolvePackageNames(sharedUser: String) = binderLocalScope {
        runCatching {
            sharedUsers?.get(sharedUser)?.let {
                getPackageNames(it)
            }
        }.getOrNull() ?: emptyList()
    }

    fun getPackageName(packageSettings: Any?): String? {
        if (packageSettings == null) return null

        val accessor = packageNameAccessors.computeIfAbsent(packageSettings.javaClass) {
            resolvePackageNameAccessor(packageSettings.javaClass)
        }
        return runCatching { accessor(packageSettings) }.getOrNull()
    }

    fun getPackagesForUid(uid: Int): Array<String>? {
        val appId = getAppIdFromCallingUid(uid)
        val sett = settings ?: return service?.pms?.getPackagesForUid(uid)
        val sus = safeReflect<Any>("settings.getSettingLPr") {
            resolveGetSettingLPrAccessor(sett)?.invoke(sett, appId)
        } ?: return service?.pms?.getPackagesForUid(uid)

        val sharedPackages = runCatching { getPackages(sus) }.getOrNull()

        return sharedPackages?.mapNotNull { getPackageName(it) }?.toTypedArray()
            ?: getPackageName(sus)?.let { arrayOf(it) }
    }

    fun getPreferredActivities(userId: Int): Iterator<*>? {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
            return null
        }

        val sett = settings ?: return null
        return safeReflect<Iterator<*>>("settings.mPreferredActivities") {
            val act = mPrefActField
            act.isAccessible = true
            val mainList = act.get(sett) as? SparseArray<*> ?: return@safeReflect null
            val userList = mainList.get(userId) ?: return@safeReflect null
            userList.javaClass.getMethod("filterIterator").let { itr ->
                itr.isAccessible = true
                itr.invoke(userList) as? Iterator<*>
            }
        }
    }

    private val settingsClazz by lazy {
        SystemServerHook.classLoader.loadClass("com.android.server.pm.Settings")
    }

    private val mPrefActField by lazy {
        settingsClazz.getDeclaredField("mPreferredActivities")
    }

    private val settings get(): Any? {
        if (settingsResolved) return cachedSettings
        synchronized(this) {
            if (settingsResolved) return cachedSettings
            cachedSettings = resolveSettings()
            settingsResolved = true
            return cachedSettings
        }
    }

    private fun resolveSettings(): Any? {
        if (Build.VERSION.SDK_INT < Build.VERSION_CODES.TIRAMISU) {
            val pms = service?.pms ?: return null
            val field = findFieldInHierarchy(pms.javaClass, "mSettings")
            if (field != null) {
                return safeReflect<Any>("settings.pms.mSettings") {
                    field.apply { isAccessible = true }.get(pms)
                }
            }
            // OEM variants (e.g. PackageManagerServiceEx) may not expose mSettings
            // at all; try to locate the Settings object by structure and fall back
            // silently instead of reporting an expected layout difference as WARN.
            return findSettingsByStructure(null, pms)
        }

        val pmn = service?.pmn ?: return null
        val pms = safeReflect<Any>("settings.mPm") {
            pmn.javaClass.getDeclaredField("mPm").apply { isAccessible = true }.get(pmn)
        } ?: return null
        val computer = safeReflect<Any>("settings.snapshotComputer") {
            pms.javaClass.getMethod("snapshotComputer").invoke(pms)
        } ?: return null

        // AOSP: ComputerEngine.mSettings; dynamic class first, candidate classes as fallback
        val direct = safeReflect<Any>("settings.mSettings") {
            val field = (listOf(computer.javaClass) + candidateComputerClasses)
                .firstNotNullOfOrNull { c ->
                    runCatching { c.getDeclaredField("mSettings") }.getOrNull()
                } ?: return@safeReflect null
            field.isAccessible = true
            field.get(computer)
        }
        if (direct != null) {
            // Future's two-level layout: the inner object may still carry mSettings
            val nested = safeReflect<Any>("settings.nested.mSettings") {
                direct.javaClass.getDeclaredField("mSettings").apply { isAccessible = true }.get(direct)
            }
            return nested ?: direct
        }

        // OEM (HyperOS PackageManagerServiceEx / ColorOS): locate Settings by structure
        return findSettingsByStructure(computer, pms)
    }

    private fun findFieldInHierarchy(clazz: Class<*>, name: String): java.lang.reflect.Field? {
        var current: Class<*>? = clazz
        while (current != null && current != Any::class.java) {
            runCatching { current.getDeclaredField(name) }.getOrNull()?.let { return it }
            current = current.superclass
        }
        return null
    }

    private fun findSettingsByStructure(computer: Any?, pms: Any?): Any? {
        val candidates = ArrayList<Any>()
        for (source in listOfNotNull(computer, pms)) {
            for (f in source.javaClass.declaredFields) {
                runCatching {
                    f.isAccessible = true
                    f.get(source)
                }.getOrNull()?.let { candidates.add(it) }
            }
        }
        for (obj in candidates) {
            if (looksLikeSettings(obj.javaClass)) return obj
        }
        return null
    }

    private fun looksLikeSettings(clazz: Class<*>): Boolean {
        if (runCatching { clazz.getDeclaredField("mSharedUsers") }.isSuccess) return true
        if (runCatching { clazz.getDeclaredMethod("getSettingLPr", Int::class.javaPrimitiveType) }.isSuccess) return true
        if (runCatching { clazz.getDeclaredMethod("getPackageStates") }.isSuccess) return true
        return false
    }

    @Suppress("UNCHECKED_CAST")
    private val sharedUsers get() = settings?.let { s ->
        safeReflect<Map<String, *>>("settings.mSharedUsers") {
            s.javaClass.getDeclaredField("mSharedUsers")
                .apply { isAccessible = true }.get(s) as? Map<String, *>
        }
    }

    private fun getPackages(sus: Any): ArraySet<*>? {
        return if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            // A single-package PackageSetting has no getPackageStates(); that is a
            // normal layout difference and must not trigger the reflection warning.
            val method = runCatching { sus.javaClass.getDeclaredMethod("getPackageStates") }.getOrNull()
                ?: runCatching { sus.javaClass.getMethod("getPackageStates") }.getOrNull()
                ?: return null
            safeReflect<ArraySet<*>>("settings.getPackageStates") {
                method.apply { isAccessible = true }.invoke(sus) as? ArraySet<*>
            }
        } else {
            val field = runCatching { sus.javaClass.getDeclaredField("packages") }.getOrNull()
                ?: return null
            safeReflect<ArraySet<*>>("settings.packages") {
                field.apply { isAccessible = true }.get(sus) as? ArraySet<*>
            }
        }
    }

    private fun getPackageNames(sus: Any) = getPackages(sus)?.mapNotNull {
        getPackageName(it)
    }

    private val packageNameAccessors = ConcurrentHashMap<Class<*>, (Any) -> String?>()

    private fun resolvePackageNameAccessor(clazz: Class<*>): (Any) -> String? {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            val handle = runCatching {
                unreflect(clazz.getMethod("getPackageName"))
            }.getOrNull()

            if (handle != null) {
                return { handle.invoke(it) as? String }
            }

            logW(TAG) { "@resolvePackageNameAccessor: Cannot find the accessor, trying alt method" }
        }

        val name = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) "mName" else "name"
        val field = findField(clazz, name)?.takeIf { it.type == String::class.java }
        if (field != null) {
            return { field.get(it) as? String }
        }

        logE(TAG) { "@resolvePackageNameAccessor: Cannot find the accessor, all attempts failed" }
        return { null }
    }

    @Volatile
    private var getSettingLPrHandle: MethodHandle? = null

    @Volatile
    private var getSettingLPrResolved = false

    private fun resolveGetSettingLPrAccessor(settings: Any): MethodHandle? {
        if (getSettingLPrHandle == null) {
            synchronized(this) {
                try {
                    getSettingLPrHandle = settings.javaClass
                        .getMethod("getSettingLPr", Int::class.javaPrimitiveType)
                        .apply { isAccessible = true }
                        .let { unreflect(it) }
                } catch (cause: Throwable) {
                    if (!getSettingLPrResolved) {
                        logW(TAG, cause) { "@getSettingLPr: handler cannot be generated, using fallback" }
                    }
                } finally {
                    getSettingLPrResolved = true
                }
            }
        }

        return getSettingLPrHandle
    }
}
