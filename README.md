<p align="center">
  <img src="app/src/main/ic_launcher-playstore.png" width="120" alt="PenRemap 图标">
</p>

<h1 align="center">PenRemap</h1>

<p align="center">
  小米灵感触控笔二代 · 按应用改键 · LSPosed 模块
</p>

<p align="center">
  <img src="https://img.shields.io/github/v/release/Kongbai-Yr/PenRemap" alt="Release">
  <img src="https://img.shields.io/badge/Android-17-green" alt="Android 17">
  <img src="https://img.shields.io/badge/LSPosed-系统作用域-blue" alt="LSPosed">
  <img src="https://img.shields.io/badge/Root-需要-orange" alt="Root">
</p>

---

官方系统只给了触控笔侧键两个固定长按动作：截图和速记，改不了。PenRemap 把上下两个侧键的**短按、长按**全部接管过来，**每个应用单独配置**：在抖音里短按翻页、长按返回，在桌面长按回主页，在笔记应用里长按撤销。没单独配置的应用走全局默认。

## ✨ 功能

- **按应用改键**：每个应用分别配置短按上键、短按下键、长按上键、长按下键四个槽位
- **全局默认**：未单独配置的应用自动使用全局配置
- **动作丰富**：方向键、空格、回车、Esc、Tab、PageUp/PageDown、Home/End、退格、Ctrl 组合键（Z/Y/C/V/S）、返回、桌面、最近任务、音量、播放控制等
- **长按判定可调**：250–800ms 自由设置，默认 400ms
- **不影响实体键盘**：只识别触控笔的按键事件，键盘的 PageUp/PageDown 原样放行
- **总开关**：一键启停全部改键

## 🎯 使用示例

| 应用 | 短按上键 | 短按下键 | 长按上键 | 长按下键 |
| --- | --- | --- | --- | --- |
| 抖音 | 方向上 | 方向下 | 返回 | 桌面 |
| 桌面 | PageUp | PageDown | 返回 | 无动作 |
| 笔记应用 | PageUp | PageDown | Ctrl+Z 撤销 | Ctrl+Y 重做 |

## 📋 系统要求

- 小米灵感触控笔二代
- Root + LSPosed，模块作用域勾选**系统框架（system）**
- 已验证环境：小米平板 5 Pro 12.4（dagu），HyperOS 4 / Android 17（第三方修改 ROM）
- 其他机型与系统版本未经验证，欢迎反馈

## 📥 安装

1. 从 [Releases](https://github.com/Kongbai-Yr/PenRemap/releases) 下载最新版 APK 并安装
2. 打开 LSPosed，启用 PenRemap，作用域勾选**系统框架**
3. 重启设备
4. 打开 PenRemap，按应用配置按键动作

## 🛠 工作原理

模块在系统进程中 Hook 输入服务的按键入口（`interceptKeyBeforeQueueing`），在系统快捷键逻辑之前接管触控笔事件：

1. 按设备名称与厂商/产品 ID 识别触控笔侧键（上键 PageUp、下键 PageDown），与实体键盘区分
2. 按下时记录前台应用，启动长按计时器
3. 超过判定时间执行长按动作；提前松开执行短按动作
4. 原事件被吞掉，目标动作以系统按键事件注入前台应用

配置通过 ContentProvider 从应用进程同步到系统进程，修改后约 1 秒内生效，无需重启。

## ⚠ 已知限制

- 长按动作选「系统原样」时，官方截图/速记不会触发（原事件已被接管），后续版本处理
- 前台应用识别失败时回落到全局默认配置
- 仅在上述已验证环境测试过，其他 HyperOS 版本可能存在差异

## 🔨 自行构建

用 Android Studio 打开工程，同步后即可构建。Xposed API 以本地 stub jar 形式放在 `app/libs`，仅编译期使用，运行时由 LSPosed 提供。正式版请用自己的签名密钥打包，密钥文件不要提交到仓库。

## 📄 许可证

暂未声明许可证，保留所有权利。

---

<p align="center">为灵感触控笔二代而作 · Made for Xiaomi Smart Pen (2nd generation)</p>