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

**简体中文** · [English](README_EN.md) · [下载最新模块](https://github.com/Muzhe2110/HMA-OSS-UID/releases/latest) · [更新日志](https://github.com/Muzhe2110/HMA-OSS-UID/releases)

> **说明**
>
> **HMA-OSS UID** 是在 [HMA-OSS](https://github.com/frknkrc44/HMA-OSS) 基础上维护的个人增强分支。保留原版 Zygisk 应用隐藏能力，并新增 **作用域 UID 过滤**，同时去除联网功能。
>
> 仅支持 **ARM64（arm64-v8a）**、Android 10（API 29）及以上，需要可用的 Zygisk 框架（Magisk / KernelSU / APatch，搭配 Zygisk Next 或 ReZygisk）。

## 主要特性

| 功能 | 说明 |
| --- | --- |
| 作用域 UID 过滤 | 根据每个作用应用的 HMA 隐藏规则生成配套 UID 策略，应用列表隐藏与 UID 查询隐藏共用一套配置。 |
| 独立开关 | 设置页提供全局 UID 过滤总开关；应用详情页与「默认隐藏配置」提供独立开关，手动关闭后持久保留。 |
| 真实状态反馈 | 应用管理列表区分 UID 过滤已启用与未启用的应用并自动分组；无法开启时用中文说明具体原因。 |
| 开机自动恢复 | 系统就绪后恢复规则与开关状态，配合后台重试处理服务启动时序。 |
| 去除联网功能 | 移除依赖网络的功能组件。 |
| 完整刷入包 | 在 Root 管理器中刷入 ZIP，一次完成后端、管理器与签名迁移辅助程序的配套更新；签名切换时备份并恢复管理器配置。 |

## 安装与使用

1. 从 [最新 Release](https://github.com/Muzhe2110/HMA-OSS-UID/releases/latest) 下载 `HMA-OSS-UID-*.zip`。
2. 在 Root 管理器（Magisk / KernelSU / APatch）中刷入模块，重启一次。
3. 打开 `HMA-OSS UID` 管理器，在「设置」中确认 UID 过滤总开关已开启。
4. 在「应用管理」中选择作用应用并开启隐藏与 UID 过滤；关闭并重新打开目标应用后生效。

> **提示**
>
> 管理器使用本仓库维护者的密钥签名。若手机已安装其他签名的版本，模块内的签名迁移流程会尝试保留配置并迁移；若迁移失败，请先卸载旧管理器再安装。

## 兼容性

| 项目 | 要求 |
| --- | --- |
| 架构 | ARM64（arm64-v8a） |
| 系统 | Android 10（API 29）及以上 |
| Root / Zygisk | Magisk / KernelSU / APatch，需启用 Zygisk（Zygisk Next 或 ReZygisk） |

## 版本与更新

- 版本号规则：正式版本跨 1、预览版跨 0.1、bug 修复跨 0.01（例如 `7.6` → `7.6.1` → `8.0`）。
- 更新说明随每次 [Release](https://github.com/Muzhe2110/HMA-OSS-UID/releases) 发布。

## 关于原模块

虽然「检测安装的应用」并不是正确的做法，但并非所有与 root 相关的插件类应用都支持随机包名。一旦检测到安装了此类应用（如 Fake Location、存储空间隔离），与检测到 root 本身区别不大。同时，部分应用会利用各种漏洞获取应用列表，用于建立用户画像或其他用途。本模块可作为 Zygisk 模块隐藏应用列表或特定应用，从而保护隐私。

- 上游项目：[frknkrc44/HMA-OSS](https://github.com/frknkrc44/HMA-OSS)
- 上游 Wiki：[https://github.com/frknkrc44/HMA-OSS/wiki](https://github.com/frknkrc44/HMA-OSS/wiki)

## 致谢

- **frknkrc44** — HMA-OSS 原作者
- **Moderate-Qi** — UID 过滤功能作者
- 其他贡献者与第三方版权记录见 [CREDITS.md](CREDITS.md)

## 许可证

[AGPL-3.0](LICENSE.md)；UID 与 Loader 组件分别保留 [Apache-2.0](uid-native/UID-LICENSE) 和 [MIT](uid-native/LOADER-LICENSE)。
