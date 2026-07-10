# 暗弈 / Dark RPS

> 记录对手出拳习惯，用轻量策略引擎给出下一局建议的 Android 辅助工具。

[![Platform](https://img.shields.io/badge/Platform-Android%208.0%2B-green)](https://developer.android.com)
[![Kotlin](https://img.shields.io/badge/Kotlin-2.x-blue)](https://kotlinlang.org)
[![Compose](https://img.shields.io/badge/UI-Jetpack%20Compose-4285F4)](https://developer.android.com/jetpack/compose)
[![License](https://img.shields.io/badge/License-MIT-lightgrey)](#license)

暗弈不是「必胜外挂」，而是一个可完整演示的本科个人作品：为不同对手建档，在对局中记录历史，由本地策略混合引擎预测其下一手并给出克制建议，同时支持黑屏盲操与对局统计分析。

**当前版本：** `v1.0.0` · Room DB `v5`

---

## 功能概览

| 模块 | 已实现能力 |
|------|-----------|
| **对局** | 选对手 / 快速对局；AI 建议卡片（含简短理由）；撤销、新对局、新对手；本局赢/负/平统计 |
| **对局模式** | **听 AI 建议**（只记对手，统计预测命中）/ **自主出拳**（记双方出拳）；首局记录后锁定，新对局可切换 |
| **对手** | 双栏列表；长按多选删除；合并（新建 / 并入已有 / 可选删原记录）；重名校验；双击进分析；选人确认返回 |
| **分析** | 对手出拳分布；你的出拳分布与赢负平；预测准确率；行为摘要与策略提示 |
| **策略** | 频率 / 近期趋势 / 模式 三策略权重可调，实时影响建议 |
| **黑屏** | 听 AI：1/2/3 记对手 + 振动提示建议，4+ 新对局；自主：两轮连击先记自己再记对手；长按退出 |
| **设置** | 屏幕常亮、振动、黑屏开关、默认对局模式、保留对局历史、使用手册入口 |

---

## 技术栈

- **语言 / UI：** Kotlin · Jetpack Compose · Material 3
- **架构：** MVVM · 单 Activity · Navigation Compose
- **数据：** Room (v5) · DataStore Preferences · Coroutines / Flow
- **策略引擎：** `FrequencyStrategy` · `RecentTrendStrategy` · `PatternStrategy` · `FirstMoveStrategy` → `StrategyMixer`

---

## 项目结构

```text
app/src/main/java/com/darkrps/
├── core/           # 模型、规则、策略权重配置
├── data/           # Room 实体/DAO、Repository、DataStore
├── engine/         # 预测策略与混合器
├── feature/
│   ├── match/      # 对局页
│   ├── opponent/   # 对手管理
│   ├── analysis/   # 数据分析
│   ├── strategy/   # 策略调参
│   ├── settings/   # 设置
│   ├── blackscreen/# 黑屏盲操
│   └── help/       # 使用手册
├── navigation/     # 底部 Tab 与路由
└── ui/             # 主题、开屏动画、眼睛组件
```

---

## 快速开始

### 环境要求

- Android Studio Ladybug 或更高版本
- JDK 17
- Android SDK 35（`compileSdk = 35`，`minSdk = 26`）

### 从源码构建

```bash
git clone https://github.com/nhaok169/DarkRPS.git
cd DarkRPS

# Windows
gradlew.bat assembleDebug

# macOS / Linux
./gradlew assembleDebug
```

Debug APK 输出路径：

```text
app/build/outputs/apk/debug/app-debug.apk
```

### 直接安装

前往 [Releases](https://github.com/nhaok169/DarkRPS/releases) 下载打包好的 ZIP，解压后安装 APK。首次安装需在系统设置中允许「未知来源」。

---

## 使用说明

### 常规对局

1. 在**对手**页创建或选择对手（也可使用**快速对局**）。
2. 进入**对局**页，选择 **听 AI 建议** 或 **自主出拳**。
3. 每局记录出拳后，查看 AI 建议与置信度；可随时撤销。
4. 结束后在**分析**页查看该对手的长期习惯与你的战绩。

### 黑屏盲操

在设置中开启黑屏模式后，对局页可进入全黑界面：

| 模式 | 手势 | 说明 |
|------|------|------|
| 听 AI | 连击 1 / 2 / 3 | 记录对手 石头 / 剪刀 / 布 |
| 听 AI | 连击 4+ | 开始新对局（保持黑屏） |
| 听 AI | — | 建议以振动反馈；长按退出 |
| 自主出拳 | 第一轮 1/2/3 | 记录你的出拳 |
| 自主出拳 | 第二轮 1/2/3 | 记录对手出拳 |
| 自主出拳 | 连击 4+ | 新对局；无振动；长按退出 |

---

## 策略引擎

引擎根据历史 `RoundEntity` 列表，由多个策略分别给出预测，再按权重投票输出最终建议：

- **FrequencyStrategy** — 全局出拳频率最高项
- **RecentTrendStrategy** — 近期 N 局偏向
- **PatternStrategy** — 简单重复模式检测
- **FirstMoveStrategy** — 无历史时的起手策略

权重可在**策略**页滑动调整，持久化到 DataStore。

---

## 数据模型（简要）

| 表 | 关键字段 |
|----|---------|
| `opponents` | 名称、备注、创建/更新时间 |
| `games` | 对手 ID、起止时间、`recordingMode` |
| `rounds` | 双方出拳、AI 预测/建议、胜负结果、局序号 |

---

## 后续扩展

以下为已验证方向、尚未实现的改进点：

- **策略升级：** Markov 转移矩阵 / WSLR 等可量化策略，替代或补充当前启发式混合
- **效果评估：** A/B 对比不同策略配置的实际胜率与预测命中率
- **数据互通：** JSON / CSV 导入导出，便于备份与实验
- **发布链路：** Release 签名配置、R8 混淆、GitHub Actions 自动构建
- **体验增强：** 分析页图表可视化、多设备云同步（可选）

---

## License

MIT — 详见仓库内 LICENSE 文件（如未添加，默认保留作者署名即可自由使用与学习）。

---

<p align="center">
  <sub>本科个人作品 · 仅供学习与交流</sub>
</p>
