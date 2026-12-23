<div align="center">
  <img src="https://cdn.jsdelivr.net/gh/qiulai22/hma-oss-uid@master/HideMyAss-OSS.svg" alt="HMA-OSS UID" width="360">

  <h1>HMA-OSS UID</h1>

  <p><strong>Enhanced HMA-OSS fork · Zygisk app hiding · Scoped UID filtering (ARM64)</strong></p>

  <p>
    <a href="https://github.com/qiulai22/hma-oss-uid/releases/latest"><img alt="Latest release" src="https://img.shields.io/github/v/release/qiulai22/hma-oss-uid?style=flat-square&label=Release&logo=github"></a>
    <a href="https://github.com/qiulai22/hma-oss-uid/actions"><img alt="Build status" src="https://img.shields.io/github/actions/workflow/status/qiulai22/hma-oss-uid/build-uid-module.yml?branch=master&style=flat-square&label=Build&logo=github"></a>
    <a href="https://github.com/qiulai22/hma-oss-uid/releases/latest"><img alt="Downloads" src="https://img.shields.io/github/downloads/qiulai22/hma-oss-uid/total?style=flat-square&label=Downloads&logo=github"></a>
    <a href="https://github.com/frknkrc44/HMA-OSS"><img alt="Upstream" src="https://img.shields.io/badge/Upstream-frknkrc44%2FHMA--OSS-blue?style=flat-square&logo=github"></a>
    <a href="LICENSE.md"><img alt="License" src="https://img.shields.io/badge/License-GPL--3.0-orange?style=flat-square"></a>
  </p>

  <p>
    <strong>English</strong> · <a href="README.md">简体中文</a> ·
    <a href="https://github.com/qiulai22/hma-oss-uid/releases/latest">Download latest module</a> ·
    <a href="https://github.com/qiulai22/hma-oss-uid/releases">Changelogs</a>
  </p>
</div>

> [!IMPORTANT]
> **This project is permanently free and open source** — there are no paid features or paid entry points. Do not pay third parties for it.

> [!NOTE]
> **HMA-OSS UID** is a personal enhanced fork of [HMA-OSS](https://github.com/frknkrc44/HMA-OSS). It keeps the original Zygisk app hiding features and adds **scoped UID filtering**, Chinese installer/status output, and automated builds and releases.
>
> Requires **ARM64 (arm64-v8a)**, Android 10 (API 29) or newer, and a working Zygisk framework (Magisk / KernelSU / APatch).

## ✨ Highlights

| Feature | Description |
| --- | --- |
| 🛡️ **Scoped UID filtering** | Filters UID queries for apps with HMA hiding enabled, following the same hiding rules. Applies only to normal app UIDs (10xxx–19xxx); system apps, the manager, root managers and shared-UID system apps stay untouched. Rules are generated per caller UID and never truncated: if the target list exceeds the kernel limit, the app is skipped instead of being partially hidden. |
| 🎛️ **Per-app & global switches** | A global UID filtering switch in Settings, plus an independent "UID filtering" switch on each app's detail page, default hide configuration and bulk configuration wizard. |
| 💬 **Clear status & reasons** | The app management page labels entries as `Hidden · UID filtering active` / `Hidden · UID filtering off` and groups them by status. When a switch cannot be enabled, a readable Chinese reason is shown. |
| ⚡ **Reliable publication** | Rules are published after boot completes; republishing happens only when UID-related config or presets change, and obsolete rule generations are pruned automatically. |
| 🌏 **Chinese localization** | Module installer, signature migration, backup verification, module status descriptions and release notes are all in Chinese. |
| 🤖 **Automated releases** | Every relevant push to `master` builds the ARM64 native backend, system service, manager APK and migration helper, packages a signed module ZIP and publishes a GitHub Release. |

## 📦 Installation

1. Download `HMA-OSS-UID-v*.zip` from the [latest release](https://github.com/qiulai22/hma-oss-uid/releases/latest).
2. Flash it in Magisk / KernelSU / APatch and reboot once.
3. Open the `HMA-OSS UID` manager and confirm that UID filtering is enabled in Settings.
4. In Manage apps, enable hiding for the target app and toggle its "UID filtering" switch as needed; restart the target app to take effect.

> [!TIP]
> **Signing**: the manager is signed with the repository owner's key. If a build signed with a different key is already installed, the module's signature migration will try to keep your configuration; if migration fails, uninstall the old manager first.

## 📋 Compatibility

| Item | Requirement |
| --- | --- |
| Architecture | ARM64 (arm64-v8a) |
| Android | Android 10 (API 29) or newer |
| Framework | Magisk / KernelSU / APatch with Zygisk enabled (e.g. ZygiskNext) |

## 📝 Versioning & changelogs

- Versions start at `1.0` and increase by `0.1` per build, carrying over every tenth step (`1.0 → 1.1 → … → 1.9 → 2.0`), with an 8-character commit hash such as `v1.2-b1dd2610`.
- Every release has its own Chinese changelog, archived under [`publication/changelogs/`](publication/changelogs/).
- The module checks this repository's Releases through `update.json`.

## ℹ️ About the module

Although it's bad practice to detect the installation of specific apps, not every app using root provides random package name support. In this case, detecting root-related apps (such as Fake Location or Storage Isolation) is tantamount to detecting root itself. Some apps also use various loopholes to acquire your app list for fingerprinting or other purposes. This module works as a Zygisk module to hide apps or reject app list requests.

- Upstream project: [frknkrc44/HMA-OSS](https://github.com/frknkrc44/HMA-OSS)
- Upstream wiki: <https://github.com/frknkrc44/HMA-OSS/wiki>

## 👥 Credits

- **frknkrc44** — HMA-OSS developer
- **Moderate-Qi** — UID filtering author
- **qiulai22** — HMA-OSS UID maintainer

<details>
<summary>More credits</summary>

- [CREDITS.md](CREDITS.md)
- [Upstream contributors](https://github.com/frknkrc44/HMA-OSS/graphs/contributors)

</details>
