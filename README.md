# Dark RPS / 暗弈

一个基于对手出拳习惯分析的石头剪刀布策略辅助 Android App。

本项目不是为了“稳赢”，而是作为一个有趣的本科小作品：通过记录不同对手的出拳历史，使用简单策略算法预测对手下一局可能的手势，并给出克制建议。项目包含本地数据存储、策略引擎、对手档案、对局记录、数据分析，以及可选的黑屏振动模式。

---

## 1. 项目目标

Dark RPS 希望完成一个完整的小型 Android 应用闭环：

- 记录不同对手的石头剪刀布出拳习惯

- 根据历史数据预测对手下一局可能出拳

- 给出推荐出拳

- 保存对局历史

- 展示统计分析结果

- 后续支持黑屏振动提示模式

---

## 2. 核心功能

### V1.0 必做功能

- 对手档案管理

- 普通对局模式

- 记录对手每局出拳

- 根据历史数据给出下一局建议

- 撤销上一局

- 查看当前对手统计数据

- 本地数据库保存历史记录

### V1.5 扩展功能

- 记录自己每局出拳

- 自动计算胜负平

- 对局复盘报告

- AI 建议采纳率统计

- JSON 导入 / 导出

### V2.0 可选功能

- 黑屏盲操模式

- 振动提示

- 策略权重调整

- 图表分析

- 多策略对比实验

---

## 3. 技术栈

- Kotlin

- Jetpack Compose

- Room

- DataStore

- Coroutines / Flow

- MVVM 架构

- Material 3

---

## 4. 项目结构

```text
com.darkrps/
├── MainActivity.kt
├── DarkRpsApp.kt
│
├── core/
│   ├── model/
│   │   ├── RpsMove.kt
│   │   ├── RoundResult.kt
│   │   └── Prediction.kt
│   │
│   ├── config/
│   │   └── AppConfig.kt
│   │
│   └── util/
│       └── RpsRules.kt
│
├── data/
│   ├── local/
│   │   ├── AppDatabase.kt
│   │   ├── dao/
│   │   │   ├── OpponentDao.kt
│   │   │   ├── GameDao.kt
│   │   │   └── RoundDao.kt
│   │   │
│   │   └── entity/
│   │       ├── OpponentEntity.kt
│   │       ├── GameEntity.kt
│   │       └── RoundEntity.kt
│   │
│   └── repository/
│       ├── OpponentRepository.kt
│       ├── GameRepository.kt
│       └── RoundRepository.kt
│
├── engine/
│   ├── PredictEngine.kt
│   ├── Strategy.kt
│   ├── FrequencyStrategy.kt
│   ├── RecentTrendStrategy.kt
│   ├── PatternStrategy.kt
│   └── StrategyMixer.kt
│
├── feature/
│   ├── match/
│   │   ├── MatchScreen.kt
│   │   ├── MatchViewModel.kt
│   │   └── MatchUiState.kt
│   │
│   ├── opponent/
│   │   ├── OpponentScreen.kt
│   │   ├── OpponentViewModel.kt
│   │   └── OpponentUiState.kt
│   │
│   ├── analysis/
│   │   ├── AnalysisScreen.kt
│   │   ├── AnalysisViewModel.kt
│   │   └── Analyzer.kt
│   │
│   ├── settings/
│   │   ├── SettingsScreen.kt
│   │   └── SettingsViewModel.kt
│   │
│   └── blackscreen/
│       ├── BlackScreen.kt
│       ├── GestureController.kt
│       └── VibrationController.kt
│
└── navigation/
    └── AppNavGraph.kt
```

---

## 5. 页面设计

### 5.1 对局页 Match

核心页面。

功能：

- 显示当前对手

- 显示下一局建议

- 显示预测置信度

- 记录对手出拳

- 撤销上一局

- 结束本局对战

页面布局：

```text
当前对手：小王

建议下一局出：
【布】

预测：对手可能出石头
置信度：62%

[ 对手出了剪刀 ]
[ 对手出了石头 ]
[ 对手出了布 ]

[ 撤销上一局 ]   [ 结束对局 ]
```

---

### 5.2 对手页 Opponent

功能：

- 创建对手

- 编辑对手名称和备注

- 删除对手

- 选择当前对手

- 查看对手总局数和最近对局时间

---

### 5.3 分析页 Analysis

功能：

- 总局数

- 对手出拳分布

- 用户胜率

- AI 预测准确率

- AI 建议理论胜率

- 对手行为摘要

示例文案：

```text
对手最常出石头，占比 43%。

最近 10 局中，对手明显偏向布。

当前策略建议：
下局优先出剪刀。
```

---

### 5.4 设置页 Settings

功能：

- 开启 / 关闭振动

- 开启 / 关闭黑屏模式入口

- 策略参数设置

- 数据导出

- 清空本地数据

---

## 6. 数据模型

### RpsMove

```kotlin
enum class RpsMove {
    ROCK,
    PAPER,
    SCISSORS
}
```

### RoundResult

```kotlin
enum class RoundResult {
    WIN,
    LOSE,
    DRAW
}
```

### Prediction

```kotlin
data class Prediction(
    val predictedOpponentMove: RpsMove,
    val suggestedMove: RpsMove,
    val confidence: Float,
    val reason: String
)
```

---

## 7. 数据库设计

### OpponentEntity

```kotlin
@Entity(tableName = "opponents")
data class OpponentEntity(
    @PrimaryKey(autoGenerate = true)
    val id: Long = 0,
    val name: String,
    val note: String = "",
    val createdAt: Long,
    val updatedAt: Long
)
```

### GameEntity

```kotlin
@Entity(tableName = "games")
data class GameEntity(
    @PrimaryKey(autoGenerate = true)
    val id: Long = 0,
    val opponentId: Long?,
    val startTime: Long,
    val endTime: Long? = null
)
```

### RoundEntity

```kotlin
@Entity(tableName = "rounds")
data class RoundEntity(
    @PrimaryKey(autoGenerate = true)
    val id: Long = 0,
    val gameId: Long,
    val roundNumber: Int,
    val opponentMove: RpsMove,
    val userMove: RpsMove? = null,
    val aiPredictedOpponentMove: RpsMove?,
    val aiSuggestedMove: RpsMove?,
    val result: RoundResult? = null,
    val createdAt: Long
)
```

---

## 8. 策略引擎设计

### Strategy 接口

```kotlin
interface Strategy {
    val name: String

    fun predict(history: List<RoundEntity>): Prediction?
}
```

### 内置策略

#### FrequencyStrategy

统计对手最常出的手势。

```text
如果对手最常出石头，则建议出布。
```

#### RecentTrendStrategy

只看最近 N 局。

```text
如果最近 5 局中对手 3 次出布，则认为下一局继续出布概率较高。
```

#### PatternStrategy

检测简单重复模式。

```text
石头 - 剪刀 - 石头 - 剪刀
下一局可能继续出石头。
```

### StrategyMixer

综合多个策略结果。

```kotlin
class StrategyMixer(
    private val strategies: List<Strategy>
) {
    fun predict(history: List<RoundEntity>): Prediction {
        // 1. 收集各策略预测
        // 2. 按权重投票
        // 3. 输出最终建议
    }
}
```

---

## 9. App 使用流程

### 普通模式

1. 选择或创建对手。

2. 进入对局页。

3. 观察对手本局出了什么。

4. 点击对应按钮记录。

5. App 根据历史数据给出下一局建议。

6. 对局结束后进入分析页查看统计。

### 黑屏模式，后续版本

1. 长按进入黑屏。

2. 单指 1/2/3 连击记录对手手势。

3. App 用振动提示建议。

4. 上滑退出黑屏。

---

## 10. 开发计划

### Phase 1：基础项目搭建

- 创建 Android 项目

- 配置 Compose

- 配置 Room

- 搭建底部导航

- 完成基础数据模型

### Phase 2：对手管理

- 对手列表

- 新增对手

- 编辑对手

- 删除对手

- 选择当前对手

### Phase 3：普通对局

- 对局页

- 记录对手出拳

- 撤销上一局

- 保存对局历史

### Phase 4：策略引擎

- 实现 FrequencyStrategy

- 实现 RecentTrendStrategy

- 实现 PatternStrategy

- 实现 StrategyMixer

- 页面展示建议和原因

### Phase 5：分析页

- 总局数

- 手势分布

- 建议命中率

- 理论胜率

- 对手画像摘要

### Phase 6：黑屏模式

- 黑屏页面

- 单指连击识别

- 振动提示

- 退出手势

---

## 11. 开发优先级

建议先按这个顺序做：

```text
1. 数据模型
2. Room 数据库
3. 对手管理
4. 普通对局页
5. 简单频率策略
6. 分析页
7. 最近趋势策略
8. 模式策略
9. 设置页
10. 黑屏模式
```

不要一开始做黑屏模式。  
先把普通 App 闭环做出来，后面再做盲操会稳很多。

---

## 12. 项目亮点

- 小而完整的 Android 应用

- 有明确数据闭环

- 有本地数据库

- 有策略算法

- 有统计分析

- 有可扩展空间

- 适合作为本科期间个人作品

---

## 13. 后续扩展想法

- 策略权重可视化调整

- 不同策略胜率对比

- 对手行为画像

- CSV / JSON 导出

- 图表分析

- 黑屏振动交互

- 简单训练模式

- 本地轻量模型预测

---

## 14. 当前版本目标

V1.0 的目标不是“预测特别准”，而是完成一个稳定、可展示、可迭代的项目：

> 用户可以创建对手，记录对手出拳，App 根据历史习惯给出下一局建议，并在分析页展示对手行为数据。

这是最适合你现在开始开发的版本。
