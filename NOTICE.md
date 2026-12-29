# 来源与版权记录

直接上游为 [Moderate-Qi/HMA-OSS-UID](https://github.com/Moderate-Qi/HMA-OSS-UID)（已归档），基础项目为 [frknkrc44/HMA-OSS](https://github.com/frknkrc44/HMA-OSS) future，当前基线提交 `d841bca6`（选择性合入检测修复）。保留 HMA 的 Kr328、Vladimir Kozelkov、frknkrc44 与各源文件原作者记录。主项目沿用 LICENSE.md 中的 AGPL-3.0。

UID 集成、策略发布、开关、开机恢复和管理器迁移由 Moderate-Qi 维护，主项目修改沿用 AGPL-3.0。UID 组件含 longze777/UID- 32b9924 的 Apache-2.0 代码，许可证见 uid-native/UID-LICENSE；Loader 组件许可证见 uid-native/LOADER-LICENSE（MIT）。AOSP atexit 与 Zygisk API 的原版权头继续保留。

UID 隐藏功能的实现思路来自上游项目（上游思路参考）。本项目的 UID 原生实现基于 `longze777/UID-` 32b9924（Apache-2.0），未包含任何 GPL-2.0 内核模块代码。

publication/manager-migration 中的 Java 源码对应刷入时使用的 helper.dex。签名证书 DER 是公开证书；签名私钥与本机 properties 独立保管。源码的 external 子模块按 .gitmodules 固定版本继承各自许可证。
