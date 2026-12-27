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
> **HMA-OSS UID** 基于 [HMA-OSS](https://github.com/frknkrc44/HMA-OSS)，在应用隐藏之外增加作用域 UID 过滤，并去除联网功能。
>
> 仅支持 **ARM64（arm64-v8a）**、Android 10（API 29）及以上，需要可用的 Zygisk 框架（Magisk / KernelSU / APatch，搭配 Zygisk Next 或 ReZygisk）。

## 主要特性

| 功能 | 说明 |
| --- | --- |
| 作用域 UID 过滤 | 按作用应用的隐藏名单生成对应 UID 过滤规则，隐藏配置变化后重新下发。 |
| 去除联网功能 | 移除依赖网络的功能组件。 |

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
- **longze777** — [UID-](https://github.com/longze777/UID-) 作者，UID 过滤原生组件来源
- **Moderate-Qi** — UID 过滤集成
- 上游思路参考 — UID 隐藏相关实现思路来源见 [NOTICE.md](NOTICE.md)
- 其他贡献者与第三方版权记录见 [CREDITS.md](CREDITS.md)、[NOTICE.md](NOTICE.md)

## 许可证

[AGPL-3.0](LICENSE.md)；UID 与 Loader 组件分别保留 [Apache-2.0](uid-native/UID-LICENSE) 和 [MIT](uid-native/LOADER-LICENSE)。
