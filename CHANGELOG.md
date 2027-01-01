# Changelog

## [Unreleased] / 未发布

### 中文

#### 修复
- 智能倍增样板兼容 GTLCore 编程电路的自动批次派发。（by [@C-H716](https://github.com/C-H716) in [90f874f](https://github.com/C-H716/ExtendedAE_Plus/commit/90f874f)）
- 智能倍增样板适配 GTCEu 样板缓冲区（ME Pattern Buffer）的批次派发，经缓冲区中转的缩放样板可按既有规则正常派发。（by [@C-H716](https://github.com/C-H716) in [b47f9f7](https://github.com/C-H716/ExtendedAE_Plus/commit/b47f9f7)）
- 批次派发接入 GTLCore CPU 执行链路：新增超合成任务批次兼容与机器批次选择逻辑，移除独立的编程电路批次提供器注入，派发统一经由 GTLCore CPU 处理。（by [@C-H716](https://github.com/C-H716) in [d3142c9](https://github.com/C-H716/ExtendedAE_Plus/commit/d3142c9)）

### English

#### Fixed
- Smart-doubling patterns are now compatible with automatic batch dispatch by GTLCore programmed circuits. (by [@C-H716](https://github.com/C-H716) in [90f874f](https://github.com/C-H716/ExtendedAE_Plus/commit/90f874f))
- Adapted smart-doubling patterns to batch dispatch through GTCEu ME pattern buffers; scaled patterns routed through buffers are dispatched by the existing rules. (by [@C-H716](https://github.com/C-H716) in [b47f9f7](https://github.com/C-H716/ExtendedAE_Plus/commit/b47f9f7))
- Routed batch dispatch through the GTLCore CPU pipeline: added transfinite crafting job batch compatibility and machine batch selection, and removed the standalone programmed-circuit batch provider injection. (by [@C-H716](https://github.com/C-H716) in [d3142c9](https://github.com/C-H716/ExtendedAE_Plus/commit/d3142c9))

## [1.0.8]

### 中文

#### 修复
- 修复 GTLCore 环境下 JEI 无线提取被重复处理的问题，禁用 GTLCore 的重复提取入口。（by [@C-H716](https://github.com/C-H716) in [c09e987](https://github.com/C-H716/ExtendedAE_Plus/commit/c09e987)）

### English

#### Fixed
- Fixed duplicate handling of JEI wireless extraction under GTLCore by disabling GTLCore's redundant extraction entry. (by [@C-H716](https://github.com/C-H716) in [c09e987](https://github.com/C-H716/ExtendedAE_Plus/commit/c09e987))

## [1.0.7]

### 中文

#### 变更
- 扩展样板供应器容量改为以 GTLCore 配置值为基数、按扩容卡数量加成：0 张 ×1、1 张 ×2、2 张 ×3、3 张 ×4。（by [@C-H716](https://github.com/C-H716) in [8ddd8bd](https://github.com/C-H716/ExtendedAE_Plus/commit/8ddd8bd)）
- 底层库存按 GTLCore 配置值 × 4 预分配，并以更低的 Mixin priority 覆盖 ExtendedAE Plus 硬编码的容量上限；运行中增减扩容卡无需重建供应器逻辑。（by [@C-H716](https://github.com/C-H716) in [8ddd8bd](https://github.com/C-H716/ExtendedAE_Plus/commit/8ddd8bd)）

### English

#### Changed
- Extended Pattern Provider capacity now scales from the GTLCore-configured base value by expansion cards: ×1 with none, ×2 with one, ×3 with two, and ×4 with three. (by [@C-H716](https://github.com/C-H716) in [8ddd8bd](https://github.com/C-H716/ExtendedAE_Plus/commit/8ddd8bd))
- Backing inventory is pre-allocated as the GTLCore value × 4 and overrides ExtendedAE Plus's hardcoded capacity limit at lower mixin priority; expansion cards can be added or removed at runtime without rebuilding provider logic. (by [@C-H716](https://github.com/C-H716) in [8ddd8bd](https://github.com/C-H716/ExtendedAE_Plus/commit/8ddd8bd))

## [1.0.6]

### 中文

#### 新增
- 屏蔽 GTLCore 书签界面 JEI 可合成角标，并停止其每 20 tick 一次的可合成查询发包。（by [@C-H716](https://github.com/C-H716) in [f6a8561](https://github.com/C-H716/ExtendedAE_Plus/commit/f6a8561)）

#### 修复
- executeCrafting 注入改为仅按方法名匹配，同时兼容 GTLCore fix6 与 fix7。（by [@C-H716](https://github.com/C-H716) in [6b6a751](https://github.com/C-H716/ExtendedAE_Plus/commit/6b6a751)）

### English

#### Added
- Hid the JEI craftable badge on GTLCore's bookmark screen and stopped its craftability query packets sent every 20 ticks. (by [@C-H716](https://github.com/C-H716) in [f6a8561](https://github.com/C-H716/ExtendedAE_Plus/commit/f6a8561))

#### Fixed
- The executeCrafting injection now matches by method name only, remaining compatible with both GTLCore fix6 and fix7. (by [@C-H716](https://github.com/C-H716) in [6b6a751](https://github.com/C-H716/ExtendedAE_Plus/commit/6b6a751))

## [1.0.4]

### 中文

#### 变更
- 项目自 ExtendedAE Plus 拆分为独立附属模组 ExtendedAE Plus GTLAdd，并完成 GTLCore 兼容初始化。（by [@C-H716](https://github.com/C-H716) in [6565fd0](https://github.com/C-H716/ExtendedAE_Plus/commit/6565fd0)）
- 智能倍增适配 GTLCore 环境下的样板缓冲区、样板身份识别、样板中继与合成任务派发。（by [@C-H716](https://github.com/C-H716) in [1c2f9d6](https://github.com/C-H716/ExtendedAE_Plus/commit/1c2f9d6)）
- 声明 ExtendedAE Plus（≥ 1.6.1）与 GTLCore（≥ 1.2.3.2-fix1）为强制前置依赖。（by [@C-H716](https://github.com/C-H716) in [4f6dc41](https://github.com/C-H716/ExtendedAE_Plus/commit/4f6dc41)）
- 未找到可用装配矩阵时样板上传静默跳过，不再显示提示。（by [@C-H716](https://github.com/C-H716) in [5923000](https://github.com/C-H716/ExtendedAE_Plus/commit/5923000)）

#### 修复
- 吞噬盘与 AppliedFlux 联动配方改为直接使用物品 ID，避免标签缺失导致配方失效。（by [@C-H716](https://github.com/C-H716) in [27048e0](https://github.com/C-H716/ExtendedAE_Plus/commit/27048e0)）

### English

#### Changed
- The project was split from ExtendedAE Plus into the standalone addon ExtendedAE Plus GTLAdd with initial GTLCore compatibility. (by [@C-H716](https://github.com/C-H716) in [6565fd0](https://github.com/C-H716/ExtendedAE_Plus/commit/6565fd0))
- Smart doubling now adapts to GTLCore pattern buffers, pattern identity handling, pattern relays, and crafting job dispatch. (by [@C-H716](https://github.com/C-H716) in [1c2f9d6](https://github.com/C-H716/ExtendedAE_Plus/commit/1c2f9d6))
- Declared ExtendedAE Plus (≥ 1.6.1) and GTLCore (≥ 1.2.3.2-fix1) as mandatory dependencies. (by [@C-H716](https://github.com/C-H716) in [4f6dc41](https://github.com/C-H716/ExtendedAE_Plus/commit/4f6dc41))
- Pattern uploads now skip silently when no usable assembly matrix is found, without showing a notification. (by [@C-H716](https://github.com/C-H716) in [5923000](https://github.com/C-H716/ExtendedAE_Plus/commit/5923000))

#### Fixed
- Annihilation Plane / AppliedFlux linkage recipes now reference items directly by ID, avoiding failures caused by missing tags. (by [@C-H716](https://github.com/C-H716) in [27048e0](https://github.com/C-H716/ExtendedAE_Plus/commit/27048e0))