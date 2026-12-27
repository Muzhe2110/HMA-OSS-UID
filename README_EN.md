<div align="center">
<h2>HMA-OSS UID</h2>
<img src="HideMyAss-OSS.svg" alt="HMA-OSS Logo" style="max-width:360px;width:60%;height:auto;">
<p>
<a href="LICENSE.md" style="text-decoration:none">
<img src="https://img.shields.io/badge/License-AGPL--3.0-blue.svg">
</a>
</p>
</div>

---

**English** · [简体中文](README.md) · [Download latest module](https://github.com/Muzhe2110/HMA-OSS-UID/releases/latest) · [Changelog](https://github.com/Muzhe2110/HMA-OSS-UID/releases)

> **Note**
>
> **HMA-OSS UID** is based on [HMA-OSS](https://github.com/frknkrc44/HMA-OSS), adding scoped UID filtering and removing network features.
>
> Supports **ARM64 (arm64-v8a)** and **Android 10 (API 29)** or above, and requires a working Zygisk implementation (Magisk / KernelSU / APatch, with Zygisk Next or ReZygisk).

## Key features

| Feature | Description |
| --- | --- |
| Scoped UID filtering | Generates UID filtering rules from each target app's hiding list and republishes them when the hiding configuration changes. |
| No network features | Network-dependent features are removed. |

## Installation and usage

1. Download the latest `HMA-OSS-UID-*.zip` from [Releases](https://github.com/Muzhe2110/HMA-OSS-UID/releases/latest).
2. Flash the module in your root manager (Magisk / KernelSU / APatch) and reboot once.
3. Open the `HMA-OSS UID` manager and confirm that the UID filtering master switch is enabled in Settings.
4. Select target apps in App Management, enable hiding and UID filtering as needed, then force-stop and reopen each target app for changes to take effect.

> **Tip**
>
> The manager is signed with this repository's own key. If a differently signed version is already installed, the module's signature migration flow attempts to preserve your configuration and restore it after installation; if migration fails, uninstall the old manager first.

## Compatibility

| Item | Requirement |
| --- | --- |
| Architecture | ARM64 (arm64-v8a) |
| Android | 10 (API 29) and above |
| Root / Zygisk | Magisk / KernelSU / APatch with Zygisk (Zygisk Next or ReZygisk) |

## Versioning and updates

- Version numbers increment by 1 for a formal release, by 0.1 for a preview release, and by 0.01 for a bug fix release (`7.6` → `7.6.1` → `8.0`).
- Release notes are published with each [Release](https://github.com/Muzhe2110/HMA-OSS-UID/releases).

## About this module

Although it's bad practice to detect the installation of specific apps, not every app using root provides random package name support. In this case, if apps related to root (such as Fake Location and Storage Isolation) are detected, it is tantamount to detecting that the device is rooted.

Additionally, some apps use various loopholes to acquire your app list, in order to use it as fingerprinting data or for other nefarious purposes.

This module can work as a Zygisk module to hide apps or reject app list requests.

## About HMA-OSS

https://github.com/frknkrc44/HMA-OSS/wiki

## Credits

- [frknkrc44](https://github.com/frknkrc44) — HMA-OSS author
- [longze777](https://github.com/longze777) — author of [UID-](https://github.com/longze777/UID-), source of the native UID filtering component
- [Moderate-Qi](https://github.com/Moderate-Qi) — UID filtering integration
- Upstream design references — UID hiding provenance, see [NOTICE.md](NOTICE.md)
- See [CREDITS.md](CREDITS.md) and [NOTICE.md](NOTICE.md) for all other contributors and third-party notices.

## License

[AGPL-3.0](LICENSE.md); the UID and Loader components retain their [Apache-2.0](uid-native/UID-LICENSE) and [MIT](uid-native/LOADER-LICENSE) licenses respectively.
