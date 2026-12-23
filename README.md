<div align="center">
  <h2>HMA-OSS UID</h2>

  <img src="HideMyAss-OSS.svg" alt="HMA-OSS Logo" style="max-width:360px;width:60%;height:auto;">

  <p>
    <a href="https://github.com/frknkrc44/HMA-OSS" style="text-decoration:none">
      <img src="https://img.shields.io/badge/Upstream-frknkrc44%2FHMA--OSS-blue?logo=github">
    </a>
    <a href="https://github.com/qiulai22/HMA-OSS/actions" style="text-decoration:none">
      <img src="https://img.shields.io/github/actions/workflow/status/qiulai22/HMA-OSS/build-uid-module.yml?branch=master&logo=github">
    </a>
    <a href="https://github.com/qiulai22/HMA-OSS/releases/latest" style="text-decoration:none">
      <img src="https://img.shields.io/github/v/release/qiulai22/HMA-OSS?label=Release">
    </a>
    <a href="https://github.com/qiulai22/HMA-OSS/releases/latest" style="text-decoration:none">
      <img src="https://img.shields.io/github/downloads/qiulai22/HMA-OSS/total">
    </a>
    <a href="https://choosealicense.com/licenses/gpl-3.0/" style="text-decoration:none">
      <img src="https://img.shields.io/github/license/frknkrc44/HMA-OSS?label=License">
    </a>
  </p>
</div>

---

- **English**
- [中文（简体）](README_zh_CN.md)
- [Türkçe](README_tr.md)
- [日本語](README_ja.md)
- [Indonesia](README_id.md)
- [Português](README_pt.md)
- [Français](README_fr.md)

> This repository is a personal enhanced fork of [HMA-OSS](https://github.com/frknkrc44/HMA-OSS), named **HMA-OSS UID**.
> It keeps the original Zygisk app-hiding features and adds scoped UID filtering, Chinese installer output and automated GitHub Actions builds/releases.

## Fork highlights

- **Scoped UID filtering (ARM64)**: filters UID queries made by apps that have HMA hiding enabled, based on the same hiding rules. It only applies to normal app UIDs (10xxx–19xxx); system apps, the manager, root managers and shared-UID system apps stay untouched. Rules are produced per caller UID and never truncated: if the target list exceeds the kernel limit, that app is skipped instead of being partially hidden.
- **Global and per-app switches**: a global UID filtering switch in Settings, plus an independent "UID filtering" switch on each app's detail page, in the default hide configuration, and in the bulk configuration wizard. The UI shows the real effective state and a human-readable Chinese reason when a switch cannot be enabled.
- **App list status**: the app management page labels entries as `已隐藏 · UID 过滤生效` / `已隐藏 · UID 过滤未启用`, and groups apps by status.
- **Reliable publication**: rules are published by the system service after boot completes; configuration changes only trigger a republish when UID-related fields change, and obsolete rule generations are pruned automatically.
- **Chinese localization**: module installer, signature migration, backup verification and module status descriptions are all in Chinese.
- **Automated releases**: every relevant push to `master` builds the ARM64 native backend, the system service, the manager APK and the migration helper, then packages a signed Magisk module. Versions start at `1.0`, increase by `0.1` per build (`1.0` → `1.1` → … → `1.9` → `2.0`) and keep the short commit hash (for example `v1.0-dc0a642b`). They are published as GitHub Releases with Chinese release notes; `update.json` is updated for the in-module updater.

## Usage notes

- Requires an **ARM64 (`arm64-v8a`)** device running Android 10 (API 29) or newer, and a working Zygisk framework (Magisk / KernelSU / APatch).
- Install the module ZIP, reboot once, and open the manager. UID filtering is enabled by default; each app's UID filtering takes effect after the target app is restarted.
- The manager is signed with the repository owner's own key. If a build signed with a different key is already installed, the module's signature migration will handle it; if migration is declined or fails, uninstall the old manager first.
- UID filtering is a best-effort privacy hardening feature; see the in-app description for its probing boundaries.

## About this module

Although it's bad practice to detect the installation of specific apps, not every app using root provides random package name support. In this case, if apps related to root (such as Fake Location and Storage Isolation) are detected, it is tantamount to detecting that the device is rooted.

Additionally, some apps use various loopholes to acquire your app list, in order to use it as fingerprinting data or for other nefarious purposes.

This module can work as a Zygisk module to hide apps or reject app list requests.

## About HMA-OSS

https://github.com/frknkrc44/HMA-OSS/wiki

## I want to contribute translation
You can contribute translation [here](https://crowdin.com/project/frknkrc44-hma-oss).

## Update log
- [Releases of this fork](https://github.com/qiulai22/HMA-OSS/releases)
- [Per-version Chinese changelogs](publication/changelogs/)
- [Upstream commits](https://github.com/frknkrc44/HMA-OSS/commits)
