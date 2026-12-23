<div align="center">
  <img src="https://cdn.jsdelivr.net/gh/qiulai22/hma-oss-uid@master/HideMyAss-OSS.svg" alt="HMA-OSS UID" width="360">

  <h1>HMA-OSS UID</h1>

  <p><strong>HMA-OSS 增强分支 · Zygisk 应用隐藏 · 作用域 UID 过滤（ARM64）</strong></p>

  <p>
    <a href="https://github.com/qiulai22/hma-oss-uid/releases/latest"><img alt="Latest release" src="https://img.shields.io/github/v/release/qiulai22/hma-oss-uid?style=flat-square&label=Release&logo=github"></a>
    <a href="https://github.com/qiulai22/hma-oss-uid/actions"><img alt="Build status" src="https://img.shields.io/github/actions/workflow/status/qiulai22/hma-oss-uid/build-uid-module.yml?branch=master&style=flat-square&label=Build&logo=github"></a>
    <a href="https://github.com/qiulai22/hma-oss-uid/releases/latest"><img alt="Downloads" src="https://img.shields.io/github/downloads/qiulai22/hma-oss-uid/total?style=flat-square&label=Downloads&logo=github"></a>
    <a href="https://github.com/frknkrc44/HMA-OSS"><img alt="Upstream" src="https://img.shields.io/badge/Upstream-frknkrc44%2FHMA--OSS-blue?style=flat-square&logo=github"></a>
    <a href="LICENSE.md"><img alt="License" src="https://img.shields.io/badge/License-GPL--3.0-orange?style=flat-square"></a>
  </p>

  <p>
    <a href="README_EN.md">English</a> · <strong>简体中文</strong> ·
    <a href="https://github.com/qiulai22/hma-oss-uid/releases/latest">下载最新模块</a> ·
    <a href="https://github.com/qiulai22/hma-oss-uid/releases">更新日志</a>
  </p>
</div>

> [!IMPORTANT]
> **本项目永久免费、开源**，不包含任何付费功能或收费入口，请勿从第三方渠道付费购买。

> [!NOTE]
> **HMA-OSS UID** 是在 [HMA-OSS](https://github.com/frknkrc44/HMA-OSS) 基础上维护的个人增强分支。保留原版 Zygisk 应用隐藏能力，并新增 **作用域 UID 过滤**、全中文安装与状态提示，以及自动构建发布流程。
>
> 仅支持 **ARM64（arm64-v8a）**、Android 10（API 29）及以上，需要可用的 Zygisk 框架（Magisk / KernelSU / APatch）。

## ✨ 主要特性

| 功能 | 说明 |
| --- | --- |
| 🛡️ **作用域 UID 过滤** | 按 HMA 隐藏规则过滤目标应用的 UID 查询，只作用于普通应用 UID（10xxx–19xxx）；系统应用、管理器、Root 管理器及共享系统 UID 应用不受影响。规则按调用方 UID 精确生成，超出内核限制时整包跳过，不做部分隐藏。 |
| 🎛️ **独立开关** | 设置页提供全局 UID 过滤总开关；应用详情页、默认隐藏配置与批量配置向导均提供独立的“UID 过滤”开关。 |
| 💬 **真实状态反馈** | 应用管理页显示 `已隐藏 · UID 过滤生效` / `已隐藏 · UID 过滤未启用` 并自动分组；无法开启时会用中文说明具体原因。 |
| ⚡ **可靠的规则发布** | 系统服务在开机完成后生成策略；只有 UID 相关配置或预设发生变化时才重新发布，并自动清理过期规则目录。 |
| 🌏 **完整中文化** | 模块安装器、签名迁移、备份校验、模块状态说明与更新日志均为中文。 |
| 🤖 **自动构建发布** | 推送到 `master` 自动编译 ARM64 原生后端、系统服务、管理器 APK 和迁移辅助程序，打包签名模块 ZIP 并发布 Release。 |

## 📦 安装与使用

1. 从 [最新 Release](https://github.com/qiulai22/hma-oss-uid/releases/latest) 下载 `HMA-OSS-UID-v*.zip`。
2. 在 Root 管理器（Magisk / KernelSU / APatch）中刷入模块，重启一次。
3. 打开 `HMA-OSS UID` 管理器，在“设置”中确认 UID 过滤总开关已开启。
4. 在应用管理页选择需要隐藏的应用并开启“启用隐藏”，按需打开该应用的“UID 过滤”；重启目标应用后生效。

> [!TIP]
> **签名说明**：管理器使用本仓库维护者自己的密钥签名。如果手机上已安装其他签名的版本，模块内的签名迁移流程会尝试保留配置并迁移；若迁移失败，请先卸载旧管理器再安装。

## 📋 兼容性

| 项目 | 要求 |
| --- | --- |
| 架构 | ARM64（arm64-v8a） |
| 系统 | Android 10（API 29）及以上 |
| 框架 | Magisk / KernelSU / APatch（需启用 Zygisk，如 ZygiskNext） |

## 📝 版本与更新

- 版本号从 `1.0` 开始，每次构建增加 `0.1`，满 10 次进位（`1.0 → 1.1 → … → 1.9 → 2.0`），并保留 8 位提交短哈希，例如 `v1.2-b1dd2610`。
- 每次发布都会生成**独立的中文更新日志**，归档在 [`publication/changelogs/`](publication/changelogs/)。
- 模块支持通过 `update.json` 检查本仓库的 Release 更新。

## ℹ️ 关于原模块

虽然“检测安装的应用”并不是正确的做法，但并非所有与 root 相关的插件类应用都支持随机包名。一旦检测到安装了此类应用（如 Fake Location、存储空间隔离），与检测到 root 本身区别不大。同时，部分应用会利用各种漏洞获取您的应用列表，用于建立用户画像或进行其他不当用途。本模块可作为 Zygisk 模块隐藏应用列表或特定应用，从而保护隐私。

- 上游项目：[frknkrc44/HMA-OSS](https://github.com/frknkrc44/HMA-OSS)
- 上游 Wiki：<https://github.com/frknkrc44/HMA-OSS/wiki>

## 👥 致谢

- **frknkrc44** — HMA-OSS 原作者
- **Moderate-Qi** — UID 过滤功能作者
- **qiulai22** — HMA-OSS UID 维护者

<details>
<summary>其他贡献者与致谢</summary>

- [CREDITS.md](CREDITS.md)
- [上游项目贡献者](https://github.com/frknkrc44/HMA-OSS/graphs/contributors)

</details>
