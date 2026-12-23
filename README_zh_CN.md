<div align="center">
  <h2>HMA-OSS UID</h2>

  <img src="HideMyAss-OSS.svg" alt="HMA-OSS Logo" style="max-width:360px;width:60%;height:auto;">

  <p>
    <a href="https://github.com/frknkrc44/HMA-OSS" style="text-decoration:none">
      <img src="https://img.shields.io/badge/上游-frknkrc44%2FHMA--OSS-blue?logo=github">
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

- [English](README.md)
- **中文（简体）**
- [Türkçe](README_tr.md)
- [日本語](README_ja.md)
- [Indonesia](README_id.md)
- [Português](README_pt.md)
- [Français](README_fr.md)

> 本仓库是 [HMA-OSS](https://github.com/frknkrc44/HMA-OSS) 的个人增强分支，命名为 **HMA-OSS UID**。
> 在保留原版 Zygisk 应用隐藏能力的基础上，加入了作用域 UID 过滤、全中文安装与状态提示，以及自动化的 GitHub Actions 构建和发布流程。

## 本分支增强内容

- **作用域 UID 过滤（ARM64）**：按 HMA 隐藏规则，对已开启隐藏的应用过滤其 UID 查询。仅作用于普通应用 UID（10xxx–19xxx），系统应用、管理器自身、Root 管理器和共享系统 UID 的应用保持原状。规则按调用方 UID 逐个生成且绝不截断：若隐藏目标数量超过内核限制，该应用会直接跳过而不是只隐藏一部分。
- **全局与单应用开关**：设置页提供 UID 过滤总开关；每个应用的详情页、默认隐藏配置和批量配置向导都有独立的“UID 过滤”开关，并会显示真实生效状态及中文失败原因。
- **应用列表状态标记**：应用管理页显示 `已隐藏 · UID 过滤生效` / `已隐藏 · UID 过滤未启用`，并按状态分组排序。
- **可靠的规则发布**：系统服务在开机完成后自动生成规则；配置变化时，只有影响 UID 结果的字段发生变化才会重新发布，并自动清理过期的规则版本目录。
- **完整中文化**：模块安装提示、签名迁移、备份校验和模块状态说明均为中文。
- **自动构建发布**：推送到 `master` 后，GitHub Actions 会自动编译 ARM64 原生后端、系统服务、管理器 APK 和迁移辅助程序，打包签名后的模块 ZIP。版本号从 `1.0` 开始，每次构建增加 `0.1`（满 10 次进位，例如 `1.0` → `1.1` → … → `1.9` → `2.0`），并保留提交短哈希（例如 `v1.0-dc0a642b`）。模块会自动发布 GitHub Release 和中文更新说明，并更新 `update.json` 供模块内更新器使用。

## 使用说明

- 仅支持 **ARM64（arm64-v8a）** 架构、Android 10（API 29）及以上系统，并需要可用的 Zygisk 框架（Magisk / KernelSU / APatch）。
- 刷入模块 ZIP 后重启一次并打开管理器。UID 过滤默认开启；单个应用的 UID 过滤需要重启目标应用后生效。
- 管理器使用仓库维护者自己的密钥签名。如手机上已安装其他签名版本，刷入时会由模块内的签名迁移流程处理；若迁移失败，请先卸载旧管理器再安装。
- UID 过滤属于尽力而为的隐私增强功能，其可探测边界请查看应用内说明。

## 关于该模块
虽然“检测安装的应用”是不正确的做法，但是并不是所有的与 root 相关联的插件类应用都提供了随机包名支持。这就意味着检测到安装了此类应用（如 Fake Location 、存储空间隔离）与检测到了 root 本身区别不大。（会使用检测手段的 app 可不会认为你是在“我就蹭蹭不进去”）
与此同时，部分“不安分”的应用会使用各种漏洞绕过系统权限来获取你的应用列表，从而对你建立用户画像。（如陈叔叔将安装了 V2Ray 的用户分为一类），或是类似于某某校园某某乐跑的软件会要求你卸载作弊软件。
该模块提供了一些检测方式用于测试您是否成功地隐藏了某些特定的包名，如 Magisk Manager；同时可作为 Zygisk 模块用于隐藏应用列表或特定应用，保护隐私。

## 更新日志
- [本分支的 Releases](https://github.com/qiulai22/HMA-OSS/releases)
- [中文更新说明](publication/RELEASE_NOTES_ZH.md)
- [上游提交记录](https://github.com/frknkrc44/HMA-OSS/commits)
