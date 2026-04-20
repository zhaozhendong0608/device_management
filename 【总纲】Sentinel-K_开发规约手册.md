# 📔 Sentinel-K 开发规约手册

> **核心目标**: 通过“意图驱动”与“受控执行”，构建 AI 原生时代的高质量软件工程。
> **文档规模**: 深度实战指南。
> **维护者**: Zhao Zhendong

---

## <a name="preface"></a>🧊 破冰序言：为受困于“AI 幻觉”的开发者而写

> 💡 **提示**
> **🚀 官方资源与视频教程**
> 本手册所提及的所有工作流脚本（Workflows）、`.cursorrules` 配置文件及配套资源，均开源在官方 GitHub 仓库：**[zhaozhendong0608/Sentinel-K](https://github.com/zhaozhendong0608/Sentinel-K)**。
> 建议在阅读本书时，配合仓库中不定时更新的**实录教学小视频**一起食用，实操效果更佳！

**如果你正在使用 Cursor、Windsurf 或 GitHub Copilot，你一定经历过这些令人崩溃的瞬间：**

1. **“越改越乱的无底洞”**：你只是想让 AI 给商品列表加一个分页条。结果它不仅加了分页，还顺手把原本写好的权限拦截器给删了，同时引入了 3 个新的报错。

2. **“无法继承的遗产”**：昨天你花了 2 个小时跟 AI 掰扯清楚了某个业务的特殊计费逻辑。今天你新开了一个对话框，它像失忆一样，又给你写出了一个完全不合规的代码。

3. **“不敢合并的恐惧”**：AI 唰唰唰生成了 500 行代码，告诉你“搞定了，直接跑吧！”。可是你看着密密麻麻的改动，根本不敢提交代码。你甚至不知道它是不是悄悄碰了数据库核心模型。

这并不怪你，甚至也不怪 AI 大模型（LLM）能力不够。核心问题在于——**我们在用错误的方式领导 AI。**
在过去，我们把自己当成了 AI 的“教练”，试图在聊天框里一行行地教它怎么写代码；这就像你在驾驶舱里拉着方向盘教飞机怎么飞。这必然导致上下文污染和幻觉灾难。

**《Sentinel-K 意图驱动工程》就是你的解药。**
它并不是教你怎么写奇技淫巧的 Prompt。它是一套从大厂工程实践中凝练出来的**标准操作程序 (SOP)**。
它的核心理念只有一个：**“把代码生成转化为确定的软件交付”**。
不再有黑盒，不再有猜测。我们将通过建立强制的安全护栏（资产管控）、任务分解体系（Pizza Slicing）和不可篡改的证据链（Evidence），让你真正成为掌控机器的**“软件指挥官”**。

![受众雷达图](docs/images/target_audience.svg)

> ⚠️ **警告**
> ⚠️ **【阅读警告：请先确认这是否适合你】**
>
> 并不是每一个开发者都需要 Sentinel-K。为了避免浪费你的时间，请核对：
> 
> **🎯 这是为你准备的，如果：**
> - 你是 Tech Lead，急需一套工程规约来控制团队里氾滥成灾的“AI 劣质代码”。
> - 你是重度 Cursor 玩家，苦恼于 AI 遗忘上下文或改 A 坏 B，渴望突破“单人开发瓶颈”。
> - 你想从敲击代码的“打字员”，进化为只做决策和验收的“软件指挥官”。
> 
> **🚫 强烈建议你立刻关闭本文档，如果：**
> - **你是零基础小白**：系统设计和代码审美是不可替代的。如果你看不懂代码好坏，你将无法验收大模型的“证据”。
> - **你是“一键生成论”信徒**：如果你幻想着一句 Prompt 生成整个淘宝，这里没有魔法，这里只有工业流的高压和纪律。
> - **你只写百行量级的玩具脚本**：用战斧导弹去打蚊子只会加重你的负担。

---

## <a name="case-study"></a>⚔️ 课前实战：一次简单的“添加缓存”需求引发的惨案

为了让你更直观地理解 Sentinel-K 的威力，我们来看一个真实的开发场景：

> **需求背景**：在一个基于 Spring Boot/NodeJS 等框架的常见电商项目中，你需要给原来已经写好的“获取商品详情”接口，加上 Redis 缓存（Cache）功能。

### ❌ 典型的惨案重现：被 AI 带节奏

你打开 Cursor/Claude，这样输入指令：
*“给 `ProductService` 里的 `getProductInfo` 方法加上 redis 缓存逻辑，用 5 分钟过期。”*

AI 非常积极地在 5 秒钟内吐出了代码：
```java
// 哎呀，AI 为了方便，直接在这里面帮你引入了 RedisTemplate，
// 还悄悄帮你重构了一些“它觉得不优雅”的查询参数判定逻辑。
// 甚至忘记判断库存商品已下架的异常情况...
```
**结果**：你为了修复它悄悄改乱的参数和异常处理，又花了半小时和它极限拉扯。这就是典型的需求污染！**你失去了代码控制权。**

### ✅ Sentinel-K 的解法：受控执行与原子化切片

如果我们使用 Sentinel-K 规约，你的操作将是降维打击般的冷静：

**步骤一：发射探测雷达 (Planning)**
你不会让 AI 直接“去改服务层”。在这个阶段，你需要把它当做你的“参谋”，把下面的 Prompt 发给它：
> 💡 *【复制这句发给 AI】* 
> “以 Sentinel-K 模式启动。目标是给商品详情加上 Redis 缓存，5 分钟过期。**你先不要写代码！**先做需求雷达扫描（Radar），评估这会触碰到哪些资产结构？并列出你建议的拆片 (Pizza Slice) 方案。”

AI 侦测后会汇报（产出规划工件）：
*“检测到需要引入 Redis 依赖，属于核心基础组件变更（Solid-Strict 触碰）-> 需要产生架构决策日志 (ADR)。*
*建议任务切分为两片：*
*S1 (骨架切片)：不改逻辑，只引入 Redis 相关配置类和 Cache 接口定义。*
*S2 (肌肉切片)：在原来的 `ProductService` 中注入接口依赖实现。”*

**步骤二：要求提供绝对证据 (Evidence)**
在执行 S2 时，你不会允许它直接应用补丁，而是命令它提供无法造假的“修改证据”：
> 💡 *【复制这句发给 AI】* 
> “思路没问题。现在开始执行 S2。执行完毕后，**必须输出验证证据块 (Verification Evidence) 并且提供本地跑通单元测试的日志截图/文本**，等待我的确认 (ACK)。”

AI 将不敢说谎，它必须生成结构化的审查报告向你请示：
*“证据：修改了 `ProductService.java` (+12 增 加, -0 删除)。未触碰核心实体规则。本地测试 `ProductSuite` 已通过（绿灯）。请求指挥官 ACK（授权合并）。”*

这就是 Sentinel-K 的魅力：**所有的过程都高度可预测，它不能再趁着你没注意时搞破坏。只有当你检查完“证据（Evidence）”并回复 `ACK` 时，变更才会真正落盘。**

准备好了吗？翻开下一页，我们正式建立你在硅基时代的“指挥官体系”。

---

## ⚡ 3 分钟速通指南 (Quick Start Guide)
如果你是第一次接触 Sentinel-K，面对长达几万字的规约感到无从下手，**不要慌**。你只需先记住并实践以下三大核心步骤，就能过滤掉 80% 的 AI 幻觉引发的灾难。

### 核心 1：永远用“两步走”下达需求

不要一次性让 AI “生成全部代码”。把所有的日常开发当成一场分为两段的侦察任务。

1. **先问“思路”**：“我准备做 X 功能，你先扫一下 (Radar) 这会碰哪些核心文件？分几步做比较靠谱？”

2. **再给“授权”**：“思路正确，先按你说的执行第一步 (S1)。做完告诉我 Diff (代码差异)，我再决定是否继续。”

### 核心 2：要求“见证者”(Witness)

当 AI 说“我写完了”时，永远不要相信。必须强制它拿出“已经写完且无副作用”的客观证据。最简单的提问模板：
> “代码我收到了。现在请执行本地自动化测试，把最终跑绿的输出日志和修改文件的行数统计贴给我核对（出具 Evidence 报告）。”

### 核心 3：保护好你的“极硬资产”(Solid-Strict)

数据库的 Entity 模型、核心鉴权中间件、全局配置文件，这些都是**极硬资产**。这三样东西，尽量手写或者亲自 Review，**坚决不让 AI 私自发发散补写**。其余的逻辑胶水代码、前端页面，放手让它写。

_掌握以上三点，你就已经是一名合格的初段“软件指挥官”了。接下来，你可以把本手册当成一本字典，按需查阅。_

---

## 🛡️ 战地纪实：为什么我们能把命托付给这套规约？

在推出 Sentinel-K 之前，我们自己的内部商业项目中也曾被 AI 折磨得几近崩溃。在长达三个月的高压开发（2026年1月-2月）中，我们全程依赖大模型。

**在使用本规约之前（混沌期）：**

- ❌ **一周内发生了 4 起严重的“覆写事故”**：AI 在修 UI 的时候，把底层的数据鉴权逻辑改成了 `return true`。由于缺乏 Evidence (审计证据)，这直接合入了主分支，险些引发生产环境的越权灾难。

- ❌ **每次对话长达 40 轮的极限拉扯**：每次 AI 忘掉旧代码，我们都要把几大千行的文件重新喂给它，导致 Token 爆仓，不仅烧钱而且进度停滞。

**引入 Sentinel-K 之后（觉醒期）：**

- ✅ **“致命幻觉”拦截率提升至 100%**：基于“Solid-Strict 红线”和“合并必须出具 Evidence 测试日志”的规约，AI 生成的 30% 残次代码在开发者点下 `Accept` 之前就被自动化测试拦截，再未发生过核心逻辑被意外改坏的情况。

- ✅ **零损耗的“项目交接”**：由于我们强制实行了 ADR (决策日志) 机制，新人（甚至是一扇新的 AI 窗口）只需要用 1 个 Token 请求读取 `docs/` 目录，就能在 5 秒钟内无缝接管一个长达一个月的复杂迭代任务。

这套方法论没有任何魔术，有的全是**“血泪教训换来的纪律”**。
当你开始感受并享受这份纪律带来的“绝对控制感”时，你就会明白：**让编程变得枯燥、让设计变得性感，才是 AI 时代最好的工程体验。**

---

## 🐣 从 0 到 1：如何开始你的第一个 Sentinel-K 原生项目？
前面我们讲了如何在老项目里“戒大模型瘾”，但如果你想体验这套工作流的终极威力，强烈建议你用官方仓库来一把 **“建构级别的原生应用”**：

1. **克隆官方阵地库**：直接拉取本开源仓库（[zhaozhendong0608/Sentinel-K](https://github.com/zhaozhendong0608/Sentinel-K)），它本身就是基于 Sentinel-K 规范孕育和维护的最佳参考。

2. **初始化外挂大脑**：在根目录下修改 `docs/01_项目全景.md`，写上你要做的产品定义（比如：“这是一个用 Next.js + Tailwind 构建的待办事项管理系统”）。

3. **唤醒 02_需求雷达**：把这句原始需求，连带 `02_需求雷达.md` 脚本一起扔给 AI，让它帮你把一句话的需求拆解出“骨架切片（S1）”和“肌肉切片（S2）”。

4. **启动 03_受控执行**：挑出一个雷达给出的切片，要求 AI 执行，并明确要求它出具跑通了的断言反馈日志作为 Evidence（证据）。

5. **入库与 05_归档重启**：当你合并了这份完美的绿色代码，将当前的进展记录进全景图或 ADR 中，然后**毫不犹豫地关掉当前乱七八糟的对话框**。新开一个窗口，用 `01_启动自检` 恢复神智，开始下一块披萨的切割。

---

> ⚠️ **警告**
> 🧠 **【关于后续章节的阅读心法】**
> 下方的全景大纲和正文一到十一章，将脱离第一章平易近人的风格，正式进入**工业操作规程**的严酷语境。
> 里面充斥着对大模型的铁腕防守、红线契约和惩罚熔断机制。
> **建议你第一次只需跳读每一章开头黑体字的“核心规则指令”，建立“资产”与“切片”概念；**
> 等你真正在一线开发中被 AI 改乱了核心逻辑时，再把它们当做**法律条款**回来逐字查阅。

## 🗺️ 体系全景图 (Universal Outline)

### 序章：重塑 AI 编程体验

- **[破冰序言：为什么你需要“意图驱动”？](#preface)**

- **[课前实战：一次“添加缓存”需求引发的惨案](#case-study)**

- **[3 分钟速通指南 (Quick Start Guide)](#quick-start)**

### 第一部分：理念篇 —— 认知重塑

1. **[第一章：Sentinel-K 意图驱动开发](#chapter-1)** 🧠

    - 1.1 本章契约 (Contract)

    - 1.2 准入协议与适用边界 (Applicability)

    - 1.3 定义 Vibecoding (Definitions & Score)

    - 1.4 意图 (Intent) vs 代码 (Code)

    - 1.5 指挥官意识与三大职责 (Role & Evidence)

    - 1.6 哨兵报警与安全处置 SOP (Safety)

2. **[第二章：AI 原生开发法则](#chapter-2)** 🛡️

    - 2.1 确定性与随机性的博弈 (Principles)

    - 2.2 切披萨法则：原子化任务拆解 (Pizza Logic)

    - 2.3 反向测试法则 (Reverse Testing SOP)

    - 2.4 ADR 驱动与连续性保护 (ADR & Continuity)

    - 2.5 实战速通：复杂逻辑的原子化攻坚

### 第二部分：资产篇 —— 上下文资产管理 📂

3.  **[第三章：数字化外挂大脑 (The Brain)](#chapter-3)**

    - 3.1 长期记忆：项目全景图 (Architecture & Tech Stack)

    - 3.2 短期记忆：任务清单 (Task Lifecycle)

    - 3.3 法律存证：决策日志 (ADR) 的不可篡改性

4.  **[第四章：工程结构规约 —— 物理世界的秩序](#chapter-4)** 📂

    - 4.1 结构蓝图与放置决策树

    - 4.2 资产分级与依赖矩阵

    - 4.3 治理规范 (配置、迁移、契约)

    - 4.4 指挥官文档体系标准化

    - 4.5 结构反模式与 DoD 对齐

### 第三部分：流程篇 —— SOP 标准流程 🏎️

5.  **[第五章：四阶段认知闭环](#chapter-5)**

    - 5.1 阶段一：需求雷达 (Planning)

    - 5.2 阶段二：受控执行 (Execution)

    - 5.3 阶段三：质量关卡 (Audit)

    - 5.4 阶段四：归档重启 (Archiving)

    - 5.5 异常熔断机制 (Circuit Breaker)

6.  **[第六章：交互设计与原型驱动](#chapter-6)** 🎨

    - 6.1 为什么交互逻辑胜过代码逻辑

    - 6.2 利用 H5 原型进行“剧情预演”的 SOP

### 第四部分：工具篇 —— 工具链与自动化 🛠️

7.  **[第七章：Antigravity IDE 深度实战](#chapter-7)** 🛸

    - 7.1 代理模式 (Agentic Mode) 的进阶用法

    - 7.2 智能工件系统 (Artifacts) 的联动效应

    - 7.3 终端、浏览器与代码生成器的协同作战

8.  **[第八章：自定义工作流设计 (Workflow Design)](#chapter-8)**

    - 8.1 Prompt as Code：工作流文件的解剖

    - 8.2 构建团队专属的“动作库”

    - 8.3 工作流自举 (Bootstrapping) 与预置库

### 第五部分：实战与维护篇 —— 救火与进化 🚑

9.  **[第九章：哨兵拦截与错误恢复](#chapter-9)**

    - 9.1 熔断机制：当信心评分低于 80 分

    - 9.2 救火指南：报错堆栈分析与极速维护

    - 9.3 Git 后悔药：版本回滚与决策审计

10. **[第十章：实战案例集锦 (Case Studies)](#chapter-10)** ⚔️

    - 10.1 复杂算子编排引擎的攻坚历程

    - 10.2 从 0 到 1 的 MVP 构建经验复盘

11. **[第十一章：遗留系统与团队协作](#chapter-11)** 🤝

    - 11.1 遗留系统接入 SOP (Legacy Onboarding)

    - 11.2 Legacy 模式的 Pack 策略与“上下文探针”

    - 11.3 证据可信度：见证者 (Witness) 与不可伪造证据

    - 11.4 反向测试加固：测试锁定与防欺诈

    - 11.5 多人并发：ADR 编号、资产锁与分支策略

---

<a name="chapter-1"></a>
## 第一章：核心理念 —— Sentinel-K 意图驱动开发 🧠

> **写在前面 (大白话概念)**
> 为什么 AI 总是写出让你崩溃的代码？为什么它总是“记不住”你的要求？
> 本章将告诉你：AI 不是你的“雇员”，而是你的“兵器”。你不需要学习如何教它写代码，而要学习如何**下达正确的指令**。

### 1.1 本章契约 (Chapter Contract)

```mermaid
graph TD
    subgraph "Commander (You)"
        Intent["意图 (Intent Card)"]
        Audit["控制清单 (Audit Checklist)"]
    end

    subgraph "The Vibe (Force Field)"
        Spec["工程规约 (Spec)"]
        Landscape["项目全景图"]
        ADR["决策日志 (ADR)"]
    end

    subgraph "AI Agent (Executor)"
        Score["信心评分 (Evaluation Card)"]
        Code["代码实现 (Liquid Assets)"]
        Evidence["验证证据 (Evidence Block)"]
    end

    Intent --> |"对齐校准"| Spec
    Spec --> Score
    Landscape --> Score
    Score --> |"ACK"| Code
    Code --> Evidence
    Evidence --> |"一票否决"| Audit
    Audit --> |"存档"| ADR

```

#### 1.1.1 核心权威资产 (Authority Assets)

为确保指令对齐，项目必须具备以下四类逻辑资产：

| 逻辑资产名称 | 核心职责 | 示例物理路径 (Example Path) |
| :--------------- | :------------------------------- | :------------------------------------------------ |
| **`总纲`** | 开发元规约、SOP 标准 | `Sentinel-K_内核/00_【总纲】...md` |
| **`项目全景图`** | 架构图、技术栈、领域模型 | `Sentinel-K_内核/01_项目全景 (Landscape).md` |
| **`工程规约`** | 统一代码风格、安全、异常标准 | `Sentinel-K_内核/02_开发规约 (Specs)/后端规约.md` |
| **`决策日志`** | ADR (架构决策记录)、重大变更留痕 | `Sentinel-K_内核/03_决策日志 (ADR).md` |

> 💡 **提示**
> **引用原则**: 建议直接引用“逻辑名称”。引用规约具体条目统一采用 `SPEC#[ID]` (如 `SPEC#SECURITY`) 或 `ADR-[ID]` 格式。
> **示例说明**: 本手册中出现的具体文件路径（如 `Sentinel-K_内核/02_开发规约 (Specs)/`）均为占位示例，请根据实际项目进行映射。

#### 1.3 AI 阅读协议 (Token Optimization) `[K-READ]`

> 🚨 **重要**
> **AI 阅读红线**: 本手册超过 2000 行（130KB+），严禁 AI 为了“参考”而全量读取。
> 1. **检索模式**: 优先使用 `grep_search` 定位关键词，或通过 `view_file_outline` 查看章节。
> 2. **局部读取**: 找到精准锚点后，使用 `view_file` 读取目标行前后 50 行内容。
> 3. **缓存意识**: 除非指挥官强制要求（如“全量审计”），否则单次交互读取本文件严禁超过 800 行。

#### 1.1.2 读者画像与交付物

- **读者画像**: 一线工程师（默认 Java/Spring 语境，其他栈类比迁移）。

- **适用场景**: 新功能开发 / 存量代码重构 / 复杂算子开发。

- **不适用场景**: 涉及核心机密、无监控反馈、需 100% 人工逐行审计的极高风险变更。

- **交付物 (Deliverables)**:

    - [ ] **Intent Card (意图卡)**: 对齐 [附录 A](#appendix-a)。

    - [ ] **Vibe Spec (调性规约)**: 对齐 [附录 B](#appendix-b)。

    - [ ] **Audit Checklist (控制清单)**: 对齐 [附录 C](#appendix-c)。

    - [ ] **DoD & Verification**: 对齐 [附录 D](#appendix-d)。

#### 1.1.3 IDE 上下文装载协议 (IDE Context Pack)

针对 Cursor / Qoder / Antigravity 等 IDE 助手，指挥官应分档勾选并引用上下文：

- **Pack-0 (启动包)**: `总纲` + `工程规约` + 任务受影响的代码入口类（1-3 个）。

- **Pack-1 (实施包)**: `Pack-0` + `项目全景图` + 相关子模块目录 + 契约定义 (OpenAPI/DTO)。

- **Pack-2 (Index + Relevant)**: `Pack-1` + `ADR Index + Relevant ADRs` + 数据库 DDL (Migration) + CI/项目配置文件。

> 🚨 **重要**
> 执行官在输出信心评分卡时，必须显式声明其当前使用的 **Context Pack 级别** 及其包含的关键文件/符号。

---

### 1.2 准入协议与适用边界

在进入具体的开发工作流之前，必须明确本手册的适用范围。

#### 1.2.1 角色定义 (Persona)

- **指挥官 (Commander)**: 具有工程经验的人类。负责定义边界、审计安全、验收结果。

- **执行官 (Agent)**: 具备 **推理与任务分解能力** 的 AI。负责推演逻辑、生成代码、执行验证任务。

#### 1.2.2 适用场景 (Applicability)

- ✅ **准入**: 新项目 0-1、业务模块迭代、数据转换算子、样板代码生成。

- ⚠️ **受控**: 核心安全算法、高并发性能压测、涉及敏感资金流变动。

- ❌ **阻断**: 模型能力尚未覆盖的冷门领域、无 CI/CD 验证能力的黑盒环境。

---

### 1.3 定义 Vibecoding (意图编程)

在 AI 原生时代，开发范式发生了从“过程控制”到“意图驱动”的根本转变。

#### 1.3.1 工程化定义与判定

1. **Intent (意图)**: 必须包含 5 核心要素：**目标(Goal)、范围(Scope)、约束(Constraints)、DoD(验收标准)、风险(Risk)**。

2. **Vibe (调性)**: 必须包含：**目录约定、依赖白名单、异常/日志规范、命名风格**。

3.  **判定信号**: **信心评分 (Confidence Score) ≥ 80分**。

#### 1.3.2 信心评分量化表 (Evaluation Card)

执行官 (AI) 必须按下表输出回复。**每项评分必须附带具体的证据引用 (Evidence Reference)**。

| 维度 | 评分依据与证据要求 | 权重 |
| :--------------- | :--------------------------------------------------------------------------------- | :--- |
| **上下文覆盖** | 是否加载了正确的 **Context Pack**。**证据**: 已加载的文件名、符号名或 @ 引用列表。 | 20 |
| **项目约束复述** | 对 `工程规约` 关键项的内化。**证据**: 摘录具体规约条目编号或核心规则片段。 | 20 |
| **风险识别** | 指出潜在破坏点。**证据**: 路径+小节标题/唯一字符串、符号名或代码片段唯一标识。 | 20 |
| **方案完整性** | 涵盖数据/业务/接口/异常。**证据**: 拟新增的类、函数或模块清单。 | 20 |
| **可执行路径** | 提供红绿 (TDD) 路径。**证据**: 指定的测试类名/Runner 与预期的断言状态。 | 20 |

> 🚨 **重要**
> **指挥官一票否决权 (Veto Power)**
> 1. **核心项保底**: “项目约束复述”与“风险识别”任一项得分 < 10 分，必须立即触发 **熔断 (Circuit Break)**。
> 2. **证据审计**: 指挥官必须抽查评分证据。若发现 AI 复述错误或隐匿风险，即便总分 > 80，也必须强制重置 Vibe。**严禁在缺乏核查证据的情况下下达 ACK 指令。**

#### 💡 黄金标准：一份合格的信心评分输出 (Example)

### 信心评分: 90/100

- **上下文覆盖 (20/20)**: 已读取 `总纲`, `项目全景图`, `工程规约`。

- **项目约束复述 (20/20)**: 对齐 `SPEC#SECURITY` (敏感脱敏) 与 `SPEC#THROTTLE` (流控约束)。

- **风险识别 (10/20)**: 注意到 `CORE_SERVICE` 的旧逻辑未处理并发冲突，拟引入分布式锁，可能造成 50ms 延迟。

- **方案完整性 (20/20)**: 拟新增 `TRANS_DTO`, `DATA_CONVERTER`, `APP_SERVICE#process_task`。

- **可执行路径 (20/20)**: 已准备 `TEST_RUNNER` 执行 `BUSINESS_CORE_TEST`。预期：逻辑对齐。

#### 1.3.3 闭环度量与质量阈值 (DoD Specs)

为了确保质量落地，产物必须通过以下质量闸口：

0. **证据可信度 (Trust)**: 任何“绿灯”结论都必须可复核，禁止仅凭 AI 复述。

    - **要求**: Evidence 必须能回到“机器产出的原始结果”（CI 产物/报告文件/IDE 终端原文）。

    - **禁止**: 由 AI 手写/编造 Run/Scan 文本作为通过依据（LLM 可能产生幻觉）。

1. **静态扫描**: **“阻断级告警必须为 0”**。

    - **基准要求**: 报告必须说明扫描工具名（如 SonarQube, Checkstyle）与规则集版本。

2. **自动化测试 (DoD 最小集)**: 

    - **分层原则**: 逻辑层建议单元测试，接口层建议集成/切片测试。

    - **回归策略**: 涉及全局配置或基础设施的改动必须执行全量回归。

    - **测试结论**: 必须全部通过（Green）。

> 💡 **提示**
> **切披萨法则 (Pizza Logic) `[K-PIZZA]`**
> 当意图涉及变更内容 **> 3 个文件** 或 **> 100 行代码** 时，必须强制执行原子化拆解。详见 `Sentinel-K_内核/00_系统总纲 (Kernel).md`。
> - **实验性/小微项目**: 可适当放宽限制以追求交付效能。

3.  **人工审计**: **控制清单 (Audit Checklist)** 中的核心项（安全、架构隔离）必须全选并签署。

> 🚨 **重要**
> **证据最低门槛原则 (Minimum Evidence Threshold)**
> 凡是进入“绿灯 (Pass)”阶段的交付，其 **验证证据块 (Evidence Block)** 必须同时包含以下要素，否则指挥官 **严禁执行 ACK 合并**：
> 1. **Run Result**: 明确的自动化测试运行摘要（或手动自评逻辑通过的详实步骤）。
> 2. **Scan Result**: 阻断级告警为 0 的静态扫描结果。
> 3. **Diff Preview**: 必须先行输出 Patch/Diff 进行人工核读。
> **降级规则**: 若项目无工具链，AI 必须提供符合 `SPEC#SECURITY` 的“逻辑项双重自检陈述”作为补偿证据。

---

### 1.4 意图 (Intent) vs 代码 (Code)

在 Sentinel-K 体系中，理解“意图”与“代码”的本质区别，是决定你能否成为合格指挥官的关键。

> **简单理解**: 
> - **意图** 是“目标”（我要去上海）。
> - **代码** 是“工具”（我是开车还是坐高铁）。
> 哪怕工具坏了（代码报错），只要目标（意图）还在，你总能换个方式到达。

#### 维度对比表

| 特性 | 意图 (Intent) | 代码 (Code) |
| :--------- | :----------------------------------------- | :------------------------------------- |
| **维度** | **高维**: 包含业务价值、用户体验、安全边界 | **低维**: 具体语法、API 调用、循环控制 |
| **语言** | 自然语言 + 结构化文档 (Markdown) | 编程语言 (Java, Python, JS 等) |
| **稳定性** | **强**: 业务目的通常不会轻易改变 | **弱**: 随着技术栈升级或重构而频繁变动 |
| **执行者** | **人类指挥官** (思考与决策) | **AI 代理** (编写与翻译) |

#### 为什么意图比代码更重要？

1. **意图是“协议”，代码是“实现”**: 
    意图描述“保护数据安全”，代码实现 AES。实现会过时，协议永恒。

2. **意图决定了天花板**: 
    AI 幻觉 90% 源于意图描述的歧义。

3.  **理解重于编写**: 
    在 AI 时代，代码是**低廉**的，理解代码逻辑的**成本**才是真实的开发成本。

**关键认知**: 不要爱上你的代码，因为它随时会被 AI 重写；要守护你的意图，因为那是项目唯一的资产。

#### 1.4.1 资产二元锚定与锁定策略

为了在效率与质量间取得平衡，我们必须区分固化资产与生成的资产：

- **固化的资产 (Solid Assets - 严禁执行官私自修改)**: 

    - **默认范围 (Physical Boundaries)**: 

        - **契约/协议层**: DTO 定义、接口声明、第三方依赖配置 (`pom.xml` / `package.json`)。

        - **核心安全**: 数据库 Migration 脚本、Security/鉴权过滤器、加密算法配置。

        - **质量底线**: 既有核心测试套件 (`Test Suites`)。

    - **动态提拔原则**: 凡在 PR 阶段被识别为“脆弱点”或曾发生业务事故的模块，应立即升级锁定为 Solid Assets。

    - **锁定机制**: 

        - **专业版**: CI/CD 强制阻断 `Solid Assets` 变更。

        - **轻量版 (推荐个人/小团队)**: 在 **控制清单 (Audit Checklist)** 声明禁止修改此类文件，变更时必须进行 **WIP Commit 留痕** 并由人类人工审计 (Double Check)。

- **生成的资产 (Liquid Assets - 交由执行官反复生成)**: 

    - **范围**: 样板代码 (Boilerplate)、简单的 CRUD 转换、胶水层、存量迁移脚本。

    - **准则**: 只要通过了“固化资产”中的测试套件，允许 AI 按照 Vibe 进行多次重写和优化。

#### 1.4.2 先补丁后应用协议 (Patch-First Protocol)

在 IDE 场景下，必须遵守以下安全护栏：

1. **默认预览**: 指令默认只允许执行官输出 **Diff/Patch 预览**，严禁未经确认一键 Apply。

2. **强制熔断条件 (默认值, 可根据项目调优)**: 满足以下任一条件时，AI 必须停止自动应用源码动作：

    - 改动文件数 > 5 或跨多个业务模块。

    - 涉及基础依赖、安全拦截或全局配置修改。

    - 修改或删除了 `Solid Assets` (如核心断言)。

3.  **安全白名单 (例外)**: 以下任务满足 **信心评分 ≥ 90** 时，允许自动应用：

    - 单一符号重命名 (Rename Refactor)。

    - 补齐 Javadoc / 注释 / 格式化。

    - 仅新增文件且不触碰任何既有代码逻辑。

4.  **应用门槛**: **信心评分 ≥ 80** + **指挥官抽查 Veto 证据** -> 方可点击 Apply。

#### 1.4.3 跨栈架构层对照表 (Cross-Stack Mapping)

非 Java 开发者请参考下表映射进行“方案完整性”评估：

| 逻辑层 | Java (Spring) | Node (Nest/Express) | Python (FastAPI/Django) | Go (Gin/Go-Zero) |
| :--------- | :------------ | :-------------------- | :---------------------- | :--------------- |
| **接口层** | Controller | Controller / Route | Router / View | Handler / API |
| **业务层** | Service | Service / Provider | Use Case / Manager | Logic / Service |
| **数据层** | DAO / Mapper | Repository / Entity | ORM Model / Repo | Model / DAO |
| **模型层** | DTO / VO | Interface / Class DTO | Pydantic Schema | Struct / Types |

> **💡 指挥官大白话 (SQL vs 存储引擎类比)**
> 想象你在操作数据库：
> *   **意图 (Intent)**: 就像你写下一行 **SQL** 指令。无论你底层数据库升级还是重构，这个意图永远是稳定的。
> *   **代码 (Code)**: 就像数据库底层的 **存储引擎** 执行计划。它到底是用 B-tree 索引快，还是全表扫描快，那是执行器的事情。
> 数据库引擎（代码）会随着索引优化、分区设计而变得非常复杂且多变，但作为指挥官，你只需要守护好你的 SQL 声明（意图）。
> 
> **⚠️ 类比边界**: SQL 引擎是确定的算法，AI 代理具有**概率性**。因此，意图下达后，必须包含 **[验收标准]**（如：结果不为空、性能 < 100ms），否则 AI 的“执行计划”可能会偏离。

---

### 1.5 指挥官意识与三大职责

![信任证据链图解](docs/images/evidence_chain.svg)
从“打字员 (Coder)”向“指挥官 (Commander)”的角色转变，不是职责的增加，而是维度的跃迁。

#### 1.5.1 打字员 vs 指挥官

- **打字员思维 (Micro)**: 

    - “这个类应该叫什么名字？”

    - “这个 SQL 怎么写效率最高？”

    - “怎么处理这个异常？”

    - **结果**: 沉溺于细节，容易被 AI 的错误方案带偏，最终陷入“修不完的 Bug”黑洞。

- **指挥官思维 (Macro)**: 

    - “用户的原始需求在方案中完整体现了吗？”

    - “这个新功能会破坏现有的模块隔离吗？”

    - “交互逻辑通过 H5 原型验证了吗？”

    - **结果**: 把控全局，将细节外包给 AI，通过**验收**和**审计**来确保交付质量。

#### 1.5.2 三大职责与其标准化产物

| 职责 | 核心动作 | 最小化产物 (MVP) | 证据要求 (Evidence Block) |
| :---------------- | :------- | :----------------------------- | :--------------------------------------- |
| **定义 (Define)** | 边界设定 | **意图卡 (Intent Card)** | 包含目标、约束、验收准则的结构化文本。 |
| **验收 (Accept)** | 逻辑闭环 | **验证报告 (Verification)** | 必须满足“最低证据门槛” (见 1.3.3)。 |
| **审计 (Audit)** | 质量扫描 | **控制清单 (Audit Checklist)** | 涵盖安全、异常、架构、命名的人工签署项。 |

#### 1.5.3 验证证据块标准 (Verification Evidence Block)

执行官 (AI) 交付成果时，必须输出证据块。针对不同环境提供两套模板：

#### 1.5.3.1 证据可信度与“见证者”机制 (Third-Party Witness)

Evidence Block 的目的不是“写一段看起来很像日志的文字”，而是建立一条可审计的信任链。

- **核心原则**: 证据的生产者必须是“机器”（IDE 终端/测试运行器/CI），AI 只能做摘要与引用。符合 `[K-EVIDENCE]` 标准。

- **证据键名别名表 (Alias Table)**:

| 旧键名 (Legacy) | SSOT 标准键名 `[K-EVIDENCE]` | 备注 |
| :-------------- | :--------------------------- | :--------------- |
| Diff | **Diff_Summary** | 代码变更逻辑摘要 |
| Run / Run(IDE) | **Test_Run** | 测试运行报告 |
| Scan | **Scan_Result** | 静态扫描结果 |
| ReverseProof | **Reverse_Proof** | 反向测试证明 |

- **最小落地**: Evidence 中必须新增 `Evidence_Source` 与 `Artifact_Ref` 字段；涉及 Run/Scan 的关键行必须提供 `Raw_Excerpt` 原文摘录（必要时脱敏）。

> 🛑 **注意**
> **Trust Gap 红线**: “AI 写代码 -> AI 跑测试 -> AI 口头说通过”属于不完整信任链。没有可复核 `Artifact_Ref` 的 Green 结论，视为未通过 Audit。

**模板 A: IDE 助手版 (Cursor/Qoder/Antigravity)**

### 📢 Verification Evidence `[K-EVIDENCE]`

- **Context_Log**: 本次加载的文件范围

- **Diff_Summary**: 代码变更摘要

- **Test_Run**: 自动化测试运行状态

- **Scan_Result**: 静态扫描结果

- **Reverse_Proof**: 反向证明过程

**模板 B: 命令行/CLI 版**

### 📢 Verification Evidence (CLI) `[K-EVIDENCE]`

- **Evidence_Source**: [CLI_TERMINAL_COPY/CI_ARTIFACT/REPORT_FILE]

- **Artifact_Ref**: [报告文件路径/CI 产物链接/构建号]

- **Context_Log**: [本次加载的文件范围]

- **Diff_Summary**: [代码变更摘要]

- **Test_Run**: `TEST_RUNNER` 执行 `BUSINESS_SERVICE_TEST`

- **Result**: `Tests run: 5, Failures: 0, Errors: 0`

- **Raw_Excerpt (Test_Run)**: [原文摘录关键行，含 runner/用例范围/汇总]

- **Scan_Result**: `SCAN_RUNNER` -> [Block/Critical = 0]

- **Raw_Excerpt (Scan_Result)**: [原文摘录关键 3-10 行]

- **Report**: `target/site/surefire-report.html`

- **Notes**: "已覆盖异常拦截器边界情况。"

#### 1.5.4 指挥官黄金准则

> **"Don't do AI's job, and don't let AI do your job."**
> 
> 让 AI 去写那些枯燥的逻辑，指挥官负责那些具有**主观审美**和**商业判断**的决策。

---

---

### 1.6 哨兵报警与安全处置 (Red Flags & SOP)

当你在开发过程中观察到以下“信号”时，说明当前的 Vibe 已经失控，应立即执行**熔断 (Circuit Break)**。

1. **逻辑打转**: AI 连续两次尝试修复同一 Bug，且代码变动范围呈扩散趋势。

    - *处置*: **执行 `git add -A && git commit -m "WIP: Reset"` (留存现场)** -> 使用 `git restore -p` 回滚。

2. **回答冗长**: 简单需求输出超过 3 轮对话。

    - *处置*: 指出具体违反的约束 -> 强制结束当前会话 -> 拆分任务。

3.  **幻觉库/反规约**: 引入了 `工程规约(SPEC)` 之外的第三方库或违反了 `SPEC#DEPENDENCY`。（**处置**: 强制 Flush 内存并警告）。

    - *处置*: 指出规约条款 -> 要求 AI 移除并重写。

4.  **测试欺诈 (High Risk)**: AI 为了跑通测试修改了原有断言，或引入了 `Thread.sleep`、`Random` 来通过。

    - *原因*: AI 在追求“任务完成”而非“逻辑正确”。

    - *处置*: 锁定测试文件 (**Solid Assets**) -> 执行 `git restore <test_file>` -> 要求 AI 在不改动测试的前提下重新实现。

5.  **变量语义丧失**: 使用 `a`, `obj`, `data1` 等无意义命名。

    - *处置*: 开启 **Flush** 动作 (新会话 + 重新同步)。

6.  **契约/迁移遗漏**: AI 修改了核心数据结构或 API 契约，但未通过 **决策日志 (ADR)** 声明。

    - *处置*: 撤销变动 -> 强制 AI 先编写方案并同步到日志 -> 重新对齐意图。

7.  **逻辑重复 (Wheel Reinvention)**: 实现了一个项目中已存在的公共组件。

    - *原因*: AI 未完整读取 `项目全景图` 或 `工程规约` 相关逻辑。

    - *处置*: 指出既有组件位置 -> 要求重构成调用该组件。

**安全处置 SOP (极简别名版)**:

- **Save**: `git add -A && git commit -m "WIP: Safe Point"` (必须先存档，防止回滚过度)。

- **Diff**: `git status` (检查波及范围)。

- **Restore**: `git restore <file>` (精准回滚单个文件)。

- **Flush**: **强制开启新会话** + 重新喂入全量 `Authority List` 文档 + 重新执行信心评估。

- **Stash**: `git stash -u` (慎用：若忘记 `pop` 或发生冲突，可能导致新写的 Intent Card 覆盖丢失)。

---

#### 🎭 实战小剧场：指挥官的逻辑

- **动作**: AI 刚刚写完了一个 500 行的算法，逻辑非常复杂。

- **打字员做法**: 盯着这 500 行代码看半天，试图看懂每一行，累得半死还怕看漏。

- **指挥官做法**:

    1.  运行 `task_boundary` 检查 AI 状态。

    2.  命令 AI：“请针对第 10 行的逻辑缺陷，编写 3 个单元测试来验证它，如果不通过，请重写。”

    3.  通过测试后进行审计。

- **结论**: 指挥官通过**规则**管理成果，而不是通过**肉眼**盯着代码。

> **💡 指挥官大白话 (K8s 调度 vs 容器运行类比)**
> 想象你在管理一个容器集群：
> *   **打字员**: 亲自去写 `Dockerfile`、去部署容器、去配置网络端口。
> *   **指挥官**: 编写 `Deployment` 的 **描述文件 (YAML)**。你告诉 K8s：我需要保持 3 个副本，镜像版本是 v2。
> 每一个容器（AI）如何被创建、如何被销毁、如何拉起镜像，那是调度引擎的事情。如果副本挂了，你只需查看事件日志（意图监控），并更新描述文件，而不是跳进容器环境里手动配置进程。

---

---

## 🚀 实战速通：你的第一次 Vibecoding —— 安全查询接口

> 🚨 **重要**
> **目标**: 开发一个基于 ID 查询用户信息的 API。

### 1. 环境准备 (Vibe Setup)

确认已读取 `项目全景图 (LANDSCAPE)`。确认已同步 `工程规约 (SPEC)` 中关于 `SPEC#SECURITY` 的条目。

### 2. 强制工作流演练

**第一步：校准 (Alignment)**
> **人类**: "阅读全局文档。现在的 Vibe 是安全第一。确认你已进入状态并解释本项目的异常处理规范。"
> **AI 确认后方可进行。**

**第二步：方案与验收 (Plan & DoD)**
> **人类**: "我的意图是实现 `GET /user/{id}`。
> - **目标**: 查询并脱敏手机号。
> - **验收**: 输入 ID 后返回 `138****0001`，若 ID 不存在需返回 `API-404` 错误码。
> 请先输出 **实施方案** 和 **测试计划**，严禁生成代码。"

**第三步：红灯先行 (Test First)**
> **人类**: "根据当前方案生成核心逻辑的 **切片测试** 或 **单元测试**。
> - **覆盖**: ‘业务成功’和‘异常触发’两种典型路径。
> - **状态**: 此时执行测试应 **失败 (红灯)**，因为尚未实现逻辑。
> 先输出测试代码并确认红灯状态。"

**第四步：实现到绿灯 (Develop & Green)**
> **方案与测试确认后**: "现在补全业务实现，直到上述测试全部 **通过 (绿灯)**。完成后请对照 **[控制清单]** 自查逻辑。"

---

### 1.7 🚀 15 分钟 Quickstart (IDE 助手版)

如果你正面对 Cursor / Qoder / Antigravity 的 Chat 窗口，只需三句 Prompt 即可开启受控开发：

#### 第一板斧：对齐 (Alignment)

> **人类**: "阅读 `总纲` 和 `工程规约`。请进入 Sentinel-K 指挥官模式，并确认你已加载 Pack-0 上下文。解释一下你对该项目 [某核心规范，如‘异常处理’] 的理解。"

#### 第二板斧：评分 (Evaluation Card)

> **人类**: "我的意图是 [描述需求]。请针对此需求输出 **Evaluation Card** (五维打分)，列出你读取的 Context、识别的风险点及方案 Component。不要写代码，等待我的 ACK 指令。"

#### 第三板斧：证据 (Evidence & Patch-First)

> **AI 交付代码后，人类**: "请输出 **Verification Evidence (IDE)**。包含：1) 改动的符号列表；2) Test Runner 的运行摘要；3) 你需要我重点核查的风险。**警告**: 请先给出 Patch/Diff 预览供我阅读，严禁自行应用修改。等待我的 ACK 指令。"

---

### <a name="appendix-a"></a>A. Intent Card (意图卡模板)

# Intent: [项目名] - [功能简述]

- **目标(Goal)**: [一句话描述期望结果]

- **范围(Scope)**: [涉及模块, 如: iot-api, iot-db]

- **约束(Constraints)**: [如: 性能 < 50ms, 禁止引入三方库, 遵守规约 V1.2]

- **验收(DoD)**: [包含哪些测试路径, 文档/配置是否同步]

- **风险(Risk)**: [可能影响的旧逻辑或性能瓶颈]

### <a name="appendix-b"></a>B. Vibe Spec (调性规约模板)

项目基准规约引用标志: `SPEC#[ID]` (如: `SPEC#SECURITY`)

- **命名规范**: 驼峰式命名, 强制 DTO/VO 分离 (禁止 PO 直接返回 API)。

- **依赖白名单**: 遵循 `pom.xml`。**禁止** 引入项目外日志库 (仅准用 Slf4j)。

- **异常处理**: 统一拦截。**错误码格式**: `MODULE-CODE` (如: `USER-404`)。

- **日志标准**: 自动脱敏已开启。**敏感字段**: `phone`, `password`, `email`。

### <a name="appendix-c"></a>C. Audit Checklist (审计清单)

- [ ] **边界检查**: 空指针、空集合、数值越界是否覆盖？

- [ ] **架构隔离**: 逻辑是否违规越层 (如 API 直连 DAO)？

- [ ] **信息安全**: 日志或返回报文中是否存在明文敏感数据？

- [ ] **信心复核**: Confidence Score 依据是否通过指挥官人工抽查？

### <a name="appendix-d"></a>D. DoD & Verification (验收标准与报告)

#### DoD (Definition of Done)

- [ ] 核心单元测试 100% Pass (Green)。

- [ ] 静态扫描无 `Block/Critical` 告警。

- [ ] (可选) 交互原型演示逻辑闭环。

#### Verification (验证报告)

- **测试结果**: [附上 JUnit 报告截图或控制台摘要]

- **审计结论**: [人类指挥官签署: 已审计/已锁定]

### <a name="appendix-e"></a>E. Glossary (术语表)

| 术语 | 定义 |
| :------------------ | :----------------------------------------------------------------- |
| **Vibecoding** | 意图编程模式。通过调性约束 (Vibe) 引导 AI 生成符合工程预期的代码。 |
| **ACK** | 指挥官下达的“确认执行”指令。标志着方案与 Vibe 已达成共识。 |
| **Guardrails** | 防御性护栏。包含工程规约、安全扫描、硬性 DoD。 |
| **Circuit Break** | 熔断。当 Confidence Score 过低或发现欺诈时，必须立即停止当前会话。 |
| **Evaluation Card** | 信心评分量化表。AI 必须输出的、带证据的自评文档。 |
| **Solid Assets** | 固化资产。核心架构与测试集，AI 严禁私自修改。 |
| **Liquid Assets** | 流动资产。业务实现与胶水代码，AI 可反复重写直到通过测试。 |

### <a name="appendix-f"></a>F. Action Alias Library (命令别名/动作库)

若由于开发环境限制无法直接执行 `Antigravity` 专用工具指令或 Slash 命令，请使用以下等效工程动作：

| 动作/指令 | 命令行 (CLI) 操作方式 | IDE (Cursor/Antigravity) 等效动作 |
| :------------------ | :------------------------------------------- | :-------------------------------------------------- |
| **`Save`** | `git add -A && git commit -m "WIP"` | IDE Commit Window -> 勾选全量 -> 无需 Push 直接提交 |
| **`Restore`** | `git restore <file>` / `git checkout <file>` | 右键文件 -> `Git` -> `Rollback` 或 `Revert` |
| **`Undo Part`** | `git restore -p` | 编辑器行号旁点击 `Revert Selection / Hunk` |
| **`Flush / Reset`** | 开启新会话 + 重新喂入 `Authority List` | 点击 `New Chat` + 重新勾选 Pack-0 + 重出评分卡 |
| **`Audit`** | `git log -p` | 右键文件 -> `Local History` -> `Show History` |
| **`Patch Preview`** | `git diff` | Cursor/Qoder 默认预览窗口 (不要轻易点 Apply) |

---

## 🧭 下一步指引 (Roadmap)
恭喜你完成了“指挥官”的第一次试飞。手册第一章确立了意图、证据与安全红线。

**在即将到来的第二章中，我们将解锁以下硬核工程能力**:

1. **反向测试 (Reverse Testing)**: 强制 AI 证明自己的实现通过了破坏性测试。

2. **切披萨法则 (Pizza Logic)**: 将复杂意图原子化拆解为“一次过”指令的艺术。

3.  **ADR 驱动开发**: 如何利用 **决策日志 (ADR)** 强制 AI 遵守历史技术决策。

4.  **影子执行 (Shadowing)**: 在不破坏老逻辑的前提下，让 AI 在侧路并行推演。

**点击进入下一章**: [**第二章：AI 原生开发法则 —— 确定性与随机性的博弈**](#chapter-2)

<a name="chapter-2"></a>
---

## 第二章：AI 原生开发法则 —— 确定性与随机性的博弈 🛡️

> **写在前面**
> 在第一章中，我们学会了如何下达意图。但意图（Intent）是高维的、模糊的，而代码是精准的、低维的。
> 如何防止 AI 在翻译过程中产生“幻觉”？如何防止复杂的逻辑让 AI “脑干缺失”？
> 本章将交付一套**对抗随机性**的硬核法则，通过工程手段强制 AI 保持确定性输出。

> 💡 **提示**
> **第二章极速上手 (Law Quickstart)**
> 1. **切披萨 (Pizza Logic) `[K-PIZZA]`**: 遵从 `[K-PIZZA]` 阈值（见 Ch2.2），触发后停止并拆分。
> 2. **反向测试 (Reverse_Proof)**: 构造测试 (Red) -> 实现业务 (Green) -> 破坏核心逻辑 (Red) -> 恢复并回归 (Green)。
> 3. **ADR 存档 (Law Library)**: 重大架构选型（如分布式锁、数据库事务、MQ）必须先写入 `决策日志` (ADR)，AI 指令中通过 ID 强制引用。

#### 2.0.1 术语与占位符对照表 (Terminology Legend)

本章统一使用逻辑名称 (Logical Name) 指代物理实体，请在项目中自行建立映射：

| 逻辑名称 (Logical Term) | 物理实体示例 (Project-Specific) | 说明 (Description) |
| :---------------------- | :------------------------------------- | :----------------------------------------------- |
| **决策日志 (ADR)** | `Sentinel-K_内核/03_决策日志 (ADR).md` | 技术选型与历史决策库 |
| **工程规约 (SPEC)** | `Sentinel-K_内核/02_开发规约 (Specs)/` | 代码风格与开发规范 |
| **SPEC#[ID]** | `SPEC#SECURITY` | 具体的规约条款锚点 |
| **ADR-[ID]** | `ADR-20260215-0930` / `ADR-005` | 具体的架构决策编号（推荐时间序列，减少并发抢号） |
| **Test Runner** | `mvn test`, `npm test` | 项目实际使用的测试运行器 |

#### 2.1.0 法则与工件绑定索引 (Binding Table)

法则不是口头禅，其核心在于强化第一章的证据链。所有法则交付均 **严格继承** 第一章的证据门槛，法则本身仅在此基础上追加特化项。
**Evidence Formula**: `Compliance = Base (Diff_Summary / Test_Run / Scan_Result) + Law Extension`

| 法则名称 | 核心绑定工件 (Artifacts) | 建议上下文 (Context) | 追加证据要求 (Extra Evidence) |
| :------------------ | :-------------------------- | :------------------------ | :------------------------------------ |
| **Pizza Logic** | 子意图卡 (Sub-Intent Card) | Pack-1 (分块加载) | Base + **[Pizza_Info]** (切片信息) |
| **Reverse Testing** | 验证证据块 (Evidence Block) | Pack-1 (测试上下文) | Base + **[Reverse_Proof]** (破坏证明) |
| **ADR Driving** | 决策日志 (ADR) | Pack-2 (Index + Relevant) | Base + **[ADR_Entry]** (回扣声明) |
| **Shadowing** | 对证报告 (Comparison) | Pack-2 (新老对比) | Base + **[Comparison]** (差异矩阵) |

> ⚠️ **全局红线 (Global Hard Stop)**
> 本章所有法则的最终交付物，必须 **同时满足** 第一章定义的 **Base Evidence (Diff_Summary + Test_Run + Scan_Result)** 标准。
> 任何仅展示“扩展证据”而缺失“基础证据”的产物，均视为不可合并的中间状态。

### 2.1 确定性与随机性的博弈

#### 2.1.1 核心法则：承认概率，锁定结果

AI 的本质是**概率预测模型**。无论指令多完美，输出结果永远带有随机性波动。

- **工程公式**: `确定结果 = 概率生成 (AI) + 确定性守卫 (Tests/ADR)`

- **指挥官认知**: 不要试图通过“求神拜佛”或“玄学 Prompt”来改变 AI 的波动，而要通过设立**物理障碍**（自动化测试、架构约束）来过滤掉错误的波动。

#### 2.1.2 确定性守卫的三道防线

1. **第一道：自动化测试 (The Verifier)**: 只有机器运行通过的结果才是合法的。

2. **第二道：架构约束 (The Vibe)**: 只有符合 `工程规约 (SPEC)` 的代码才是合法的。

3.  **第三道：历史决策 (The Continuity)**: 只有尊重 **决策日志 (ADR)** 中既有定论的代码才是合法的。

---

### 2.2 切披萨法则：原子化任务拆解 (Pizza Logic)

![切披萨法则图解](docs/images/pizza_logic.svg)

AI 的推理能力随着上下文长度和逻辑复杂度的增加呈**非线性衰减**。面对大海，AI 会迷路；面对小水坑，AI 就是神。

#### 2.2.1 为什么要切披萨？

- **防止幻觉爆发**: 任务越小，AI 可能生成的错误路径越少。

- **防止回滚代价过大**: 若一个 500 行的变更出错，你可能需要重写全量；若一个 20 行的变更出错，修正只需秒级。

#### 2.2.2 原子化拆解 SOP

当意图卡 (Intent Card) 中的“范围”涉及超过 **3 个类文件** 或 **100 行逻辑** 时，必须启动拆解：

1. **阶段 A：骨架定义 (Bone)**

    - 指令: "只定义接口签名、DTO 结构和异常标识，严禁实现逻辑。"

    - 目标: 锁定契约，防止 AI 在细节中跑偏。

2. **阶段 B：桩逻辑注入 (Stub)**

    - 指令: "实现所有接口的 Mock 返回，编写并跑通端到端测试。"

    - 目标: 验证调用链路是否通顺。

3.  **阶段 C：细节填充 (Muscle)**

    - 指令: "现在填充 `Service` 层的具体业务逻辑。" (每次只填充一个核心方法)。

    - 目标: 集中 token 算力解决核心算法。

#### 2.2.3 任务切片标准与命名规范 (Pizza Specs)

当任务触发表格中的阈值时，指挥官必须将 **Intent Card** 拆分为 **Sub-Intent Card (子意图)**，并在 Evidence Block 中显式追加 **`Pizza_Info`** 证据段落。

**Pizza_Info 最小样例**:

- **Pizza_Info**:

    - **Sub-Intent**: `INTENT-101-S1`

    - **Slice**: 1/3 (Stage A - Bone)

    - **Merge Ready**: 🔴 No (Wait for S2/S3)

**子意图命名与串联规范**:

- **编号规则**: `INTENT-[ID]-S[Seq]` (如 `INTENT-101-S1`)。

- **合并红线**: 单片披萨必须独立产出 `Diff_Summary + Test_Run + Scan_Result` 证据块（Legacy: Diff+Run+Scan）。**严禁**在 Feature Branch 跑通所有切片且证据齐备前，合并至主分支。

**子意图拆分模板 (Sub-Intent Template)**:
> **目标**: [Sub-Goal，如：实现仓库层接口]
> **范围**: [不超过 2 个文件 / 50 行逻辑]
> **依赖**: [前置披萨块的输出，如：DTO 已就绪]
> **DoD**: [本碎块的独立验证条件]

**拆解硬约束 (Hard Constraints)**:

- **单片规模**: 严禁超过 3 个文件或 100 行新代码。

- **验证隔离**: 每一片披萨必须有独立的 `Test Runner` 验证点。

- **禁止连打**: 禁止在未验证完上一片披萨前，下达下一片披萨的指令。

#### 2.2.4 极简标准 Prompt (Pizza Mode)

> **人类**: "执行 `Pizza Logic`。目前任务过大，请先拆解为 3 个 `Sub-Intent`。目前加载 `Pack-1`，请先实现 Stage A (骨架层)，完成后输出编译通过的证明。"

> 💡 **提示**
> **指挥官大白话 (切披萨)**
> 想象你在喂一个胃口很好但容易噎住的孩子。如果你把整张披萨（一个大功能）塞给他，他会吐出来，而且你还得收拾一地狼藉（回滚 Git）。
> 你应该按原子化的碎块喂他：先喂他面饼（接口），再喂他芝士（基础逻辑），最后喂他火腿（核心算法）。每喂一口，都要看他咽下去没（跑测试）。

> ⚠️ **硬性红线**: 任何 `Pizza Logic` 的最终交付，都必须同时满足 **Base Evidence (Diff_Summary + Test_Run + Scan_Result)** 门槛，否则严禁合并。对于 Stage A/B 等 **中间态切片**，允许仅提供 `Test_Run + Diff_Summary`（Legacy: Run + Diff），但必须显式标注 `🔴 Merge Ready: No`。

---

### 2.3 反向测试法则 (Reverse Testing SOP)

在 AI 开发中，最危险的不是“代码不通”，而是“盲目绿灯”。AI 可能会为了通过测试而修改断言，或者通过巧合（Lucky Pass）让测试通过。

#### 2.3.1 什么是反向测试？

反向测试（Reverse Testing）要求指挥官不只是看到“绿灯”，还要看到“**合理的红灯**”。

#### 2.3.2 标准三步闭环 (The Reverse Loop)

1. **第一步：红灯先行 (Fake Red)**

    - 指令: "在不写业务实现的前提下，先写出测试。运行并输出失败信息，证明测试确实在监控该逻辑点。"

2. **第二步：绿灯实现 (Green Implementation)**

    - 指令: "实现业务逻辑，使测试通过 (Green)。"

3.  **第三步：破坏性证明 (Destructive Proof)**

    - 指令: "现在故意修改逻辑中的一个核心判断条件，贴出 `Test Runner` 失败的具体错误报告（预期红灯），证明逻辑已生效，最后恢复绿灯。"

> 🚨 **重要**
> **反向测试加固：测试锁定 (Lock Test Files)**
> 破坏性证明阶段必须防止“改测试配合业务”的欺诈路径：
> 1. **锁定范围**: 在进入 Destructive Proof 前，将本轮用于验收的测试文件视为“临时 Solid”（只读）。
> 2. **同次提交红线**: 在“破坏 -> 红灯 -> 恢复 -> 绿灯”的闭环中，严禁修改任何测试文件；破坏动作只能发生在业务实现文件。
> 3. **Diff Guard**: 必须在 Evidence 中给出“测试文件 Diff=0”的证明（例如 `git diff -- tests/` 为空，或 IDE Diff 视图确认无改动）。

#### 2.3.3 验证记录规范 (Evidence Specs)

**Reverse_Proof** 必须在 Evidence Block 中包含以下四要素：

- **Position**: 破坏的具体符号位置 (Symbol)。

- **Action**: 施加的破坏性修改动作。

- **Error**: 捕获到的预期红灯报错摘要。

- **Recover**: 确认破坏代码已彻底撤销，且 Diff 不包含破坏性代码（**严禁提交破坏性代码**）。

同时必须追加：

- **Test_Lock**: [本轮验收测试文件列表] + [Diff Guard 结果：No Change]

#### 2.3.4 IDE 操作实务

为了避免空口证明，建议指挥官要求 AI 提供破坏时刻的 `Test Runner` 截图或日志片段。

#### 2.3.5 什么时候必须执行？

- **核心算法变动**: 涉及公式、复杂条件分支。

- **安全拦截逻辑**: 验证“非法请求”是否确实被拦截（AI 经常在拦截器里写出 `return true` 的幻觉）。

- **重大重构**: 确保新老逻辑的边界行为完全一致。

> ⚠️ **硬性红线**: 任何 `Reverse Testing` 的最终交付，都必须同时满足 **Base Evidence (Diff_Summary + Test_Run + Scan_Result)** 门槛，否则严禁合并。

> 🛑 **注意**
> **红旗提醒：测试欺诈**
> 如果 AI 交付的测试报告中，所有测试都在 10ms 内完成，且没有具体的断言日志输出。
> **处置**: 强制 AI 修改断言使其失败，若测试仍然显示 Green，说明 AI 引入了“空测试”。

---

### 2.4 ADR 驱动与连续性保护 (ADR & Continuity)

AI 的“瞬间失忆”是工程的天敌。随着对话轮次的增加，AI 会忘记 10 轮前你关于“禁止使用某依赖”的警告。

#### 2.4.1 数字化外挂大脑：决策日志 (ADR)

不要在对话中进行非正式约定。所有的架构权衡、选型决策必须写入 **决策日志 (ADR)**。

#### 2.4.2 ADR 最小模板与生命周期

每一个被引用的 ADR 必须具备以下核心字段，且 **`决策日志` 属于 Solid Asset (固化资产)**，任何变更操作均需 Evidence Block 及指挥官签署。

| 字段 | 职责 |
| :-------------------- | :------------------------------------------ |
| **Status (状态)** | `Draft` / `Active` / `Deprecated` |
| **Owner (责任人)** | 决策提出者 (Owner) |
| **Updated (更新)** | 最后更新时间 (Last Updated) |
| **Effective (生效)** | 生效版本 / 日期 |
| **Context (背景)** | 为什么需要这个决策？关联的 SPEC# 或 issue。 |
| **Decision (决策)** | 最终技术选型。 |
| **Supersedes (替代)** | **Supersedes**: `ADR-[ID]` (本决策替代了谁) |
| **Verify (验证)** | AI 在 Evidence Block 中如何回扣审计本条。 |

**ADR 生命周期**:

- **草案 (Draft)**: AI 在评分卡中提出的架构提案。

- **现行 (Active)**: 经过指挥官审计签署，分配 `ADR-[ID]` 并锁定。

- **废弃 (Deprecated)**: 当新决策覆盖旧决策时，标注 `Deprecated` 并填写 `Supersedes` 字段。

#### 2.4.3 影子执行对比库与报告模板 (Shadowing Specs)

针对不同风险场景，按需选择策略并录入 **Evidence Block** 的 **`[Comparison]`** 扩展段落中。
**Fail Action**: 若 Conclusion 为 FAIL，则 **严禁合并**，需回退至 Pizza 拆分阶段重新设计。
**Pass Action**: 若 Conclusion 为 PASS，则允许合并，并可视情况更新 ADR 或固化数据集为 Solid Assets。

**Comparison Sub-Block Structure** (必须作为 `Comparison` 字段的值或子块存在，严禁作为非结构化的 Notes 附言):
> **Input Set**: [测试数据集摘要，如：1000条订单数据]
> **Diff Summary**: [差异点统计，如：0 Diff 或 仅时间戳差异]
> **Sample**: [典型差异样例 JSON]
> **Conclusion**: [PASS/FAIL - 是否允许替换]

**策略选择表**:

| 策略方案 | 适用场景 | 证据要求 (Comparison Report) |
| :------------------ | :----------------------------- | :------------------------------------- |
| **Golden Master** | 算法重构、纯逻辑平移 | 输出 JSON 快照，对比字段一致性。 |
| **差分测试 (Diff)** | 老逻辑本身不可靠、需探索新边界 | 核心输入集 + 结果差异摘要 + 判定结论。 |
| **契约一致性** | 接口迁移、三方服务替换 | OpenAPI 契约校验 + Status Code 匹配。 |

#### 2.4.4 标准指令模板 (ADR/Shadow)

> **ADR 对齐**: "基于 `ADR-005` 执行开发。请在 Evidence Block 中显式说明，你的逻辑实现是如何回扣满足该 ADR 要求的 [具体条款] 的。"
> **影子对比**: "执行 `Shadowing` 法则。采用 `Golden Master` 策略，对比 `OLD_SERVICE` 与 `SHADOW_SERVICE` 的输出快照，结果录入 Comparison Report。"

> ⚠️ **硬性红线**: 任何 `ADR/Shadowing` 的最终交付，都必须同时满足 **Base Evidence (Diff_Summary + Test_Run + Scan_Result)** 门槛，否则严禁合并。

---

### 2.5 交付全景样本：法则驱动的高保真证明 (Case Study)

本案例演示通过 `Pizza Logic` 拆分后的一次完整交付。

#### 1. 子意图定义 (Sub-Intent Card)

> **编号**: `INTENT-RETRY-S2` (Muscle 实现层)
> **目标**: 填充 `RETRY_ASPECT` 的具体锁重试逻辑。
> **DoD**: 满足最低证据门槛 + 反向测试证明 + ADR-005 回扣。

#### 2. 终极交付：高保真验证证据块 (Final Specimen)

### 📢 Verification Evidence (IDE)

- **Compliance_Status**: 🟢 已集成最低门槛 (Diff_Summary + Test_Run + Scan_Result)

- **Law Extensions**: Reverse_Proof, ADR_Entry

- **Diff_Summary**: `RETRY_ASPECT.java` (+45, -2) [核心逻辑位置: `doIntercept`]

- **Test_Run (JUnit)**: `RETRY_TEST_SUITE` -> **15 Passed, 0 Failed**. (执行时长: 1.2s)

- **Scan_Result (Sonar)**: 阻断/紧急告警: 0。重复率: 1.2% (符合项目规约)。

- **Reverse_Proof**: 

    - **位置**: `Symbol#check_lock_status`

    - **动作**: 故意修改 `if(!locked)` 为 `if(true)`。

    - **错误**: `LockException: Expected lock failed but got success` (证明有效)。

    - **恢复**: 撤销破坏，测试回归绿灯。

- **ADR_Entry**:

    - **Reference (引用)**: `ADR-005` (连接释放准则)。

    - **Compliance (回扣)**: 已在 `finally` 块显式调用 `release_connection`，防止连接泄露。

- **Notes**: "涉及分布式锁，建议指挥官重点审计 `tryLock` 等待时长配置。"

#### 2.5.3 [附录] 法则专用证据扩展模板 (Extension Template)

建议指挥官在 **[附录 G (Master Case)](#appendix-g)** 所示的高保真场景或日常交付中使用以下增强模板：

### 📦 法则专用证据扩展项 (Extra Evidence)

- **Reverse_Proof**: [Symbol#Position] -> [Expected Error Code] -> [Fix Confirmed]

- **ADR_Entry**: [ADR-ID] -> [Decision Point] -> [Implementation Evidence]

- **Comparison**: [Strategy] -> [Dataset Size] -> [Diff Summary & Conclusion]

- **Pizza_Info**: [Sub-Intent ID] -> [Merging Readiness]

---

## 🧭 下一步指引 (Roadmap)
**点击进入下一章**: [**第三章：外挂大脑与资产管理法则 —— 突破上下文瓶颈**](#chapter-3)

<a name="chapter-3"></a>
---

## 第三章：外挂大脑与资产管理法则 —— 突破上下文瓶颈 🧠

![外挂大脑图解](docs/images/the_brain.svg)

> **写在前面**
> AI 开发中最大的瓶颈不是智商，而是“记忆力”。Context Window 是有限的，Knowledge Cutoff 是残酷的。
> 如何让 AI 记住 10 天前的架构决策（长期记忆）？如何让 AI 知道现在任务进展到了哪里（短期记忆）？
> 本章将建立一套**资产化的上下文管理体系**，让 AI 从“凭空生成”进化为“基于资产生成”。

> 💡 **提示**
> **第三章极速上手 (Brain Quickstart)**
> 1. **资产分类 (Code Physics)**: `Solid Assets` (如 Security/Migration) 只能读，`Liquid Assets` (如 Service) 随便改。
> 2. **Pack 选择决策树**: 改 Bug -> Pack-0; 加功能 -> Pack-1 (Plan) + Pack-2 (Execute)。
> 3. **短期记忆 (Task Lifecycle)**: 任何任务必须经历 Ready -> In-Progress (Pizza) -> Review -> Done 状态流转。
> 4. **决策防篡改 (ADR)**: ADR 只能 **Body Immutable (正文不可变)**，严禁修改正文。

---

### 3.1 资产分类模型 (Asset Model)

我们把项目中的文件定义为 **两大核心物理状态与一种特殊状态**，严禁混淆：

#### 3.1.1 固化资产 (Solid Assets)

高价值、低频变动、全局共享的知识。

- **特性**: **Read-Only Reference** (AI 必须引用，严禁擅自修改)。

- **操作原则**: 任何变更都需要独立意图 (Intent) 和指挥官审批。

- **Core List (默认清单, 可扩展)**:

    - **Architecture**: `Sentinel-K_内核/03_决策日志 (ADR).md` (ADR), `Sentinel-K_内核/02_开发规约 (Specs)/`

    - **Domain**: `Entity`, `Public Contracts (External DTO/VO)`, `Public Interfaces`

    - **Security**: `Permissions`, `Auth Filters`, `Encryption Utils`

    - **Infra**: `Migration Scripts`, `CI/CD Config`, `pom.xml/package.json`

    - **Quality**: `Core Test Suites` (核心断言集)

#### 3.1.2 流动资产 (Liquid Assets)

具体的业务实现、逻辑胶水。

- **特性**: **Generation Target** (AI 的主要生成目标，随需求高频变动)。

- **操作原则**: 在满足 Solid Assets 约束的前提下，AI 可拥有较高的实现自由度。

- **List**:

    - `ServiceImpl`, `Controller`

    - `Unit/Integration Tests` (新功能的测试)

    - `Internal Transfer DTO`, `DTOMapper`, `Helper/Utils`

#### 3.1.3 幽灵资产 (Ghost Assets)

过期的文档、误导性的 TODO、被注释掉的代码。

- **动作**: **Archive First** (先归档 -> 更新索引 -> 30天 (Project Configurable) 后物理删除)。

- **SOP**: 发现 `Deprecated` 代码 -> 移动至 **逻辑归档区 (Logical Archive Zone)** -> 提交 `Asset_Update` 记录并强制全库扫描引用 (Global Search + Build/Test Check or Manual Smoke Test)。

#### 3.1.4 长期记忆：项目全景图 (Project Landscape)

- **定义**: 长期记忆的物理载体 (`LANDSCAPE.md`)，AI 理解项目的首要入口。

- **SOP**: 每次 Pack-1/2 级别的架构变更后，必须检查是否需要更新全景图的 **"核心模型"** 或 **"技术债"** 章节。任何 Entity/Table 的增删改，必须在全景图中同步映射。

- **Evidence Rule**: 任何架构变更任务，必须在 **Evidence Block** 的 `Asset_Update` 中显式注明 `LANDSCAPE.md` 的状态 (**Updated** 或 **NO CHANGE**)。

- **Landscape 最小模版 (Minimum Template)**:

    - **Core Models**: 核心实体关系图 (Mermaid)。

    - **Boundaries**: 模块边界与依赖白名单。

    - **Tech Stack**: 关键中间件 / JDK 版本 / 硬性约束。

    - **Entry Points**: 核心模块入口类 (Application/Main) / 关键 Controller。

    - **Key ADR Index**: 架构决策索引表。

    - **Tech Debt**: Top-N 技术债清单 (需定期清理)。

---

### 3.2 上下文装载策略 (Context Pack Strategy)

为了解决 Token 浪费，我们定义了三层逻辑 Context Pack：

#### 3.2.1 Pack 定义 (Logical Definition)

此处的 Pack 指“逻辑组合”，具体落地可对应 `.cursorrules` 或 IDE 的 `@Files` 组。

| Pack ID | 名称 | 逻辑边界 | 典型物理载体示例 |
| :--------- | :------------------- | :--------------------------------- | :-------------------------------- |
| **Pack-0** | **System Meta** | **Role + Laws + Core Specs** | `.cursorrules`, `总纲`, `SPEC.md` |
| **Pack-1** | **Bone (Arch)** | **Domain + API + Landscape** | `LANDSCAPE.md`, `Entity/*.java` |
| **Pack-2** | **Index + Relevant** | **Service + Test + Relevant ADRs** | `Relevant ADRs`, `ServiceImpl` |

> 📝 **备注**
> **对齐说明**: 本章 Pack 定义是对第一章 IDE 上下文装载协议的逻辑细化与补充。
> **Pack-2** 是第一章 "Index + Relevant" 的 **任务视图子集**，仅包含 Implementation 相关的 Service/Test/ADR。
> **Extension Rule**: 涉及 `Migration` (`db/migration/*.sql`) / `Config` (`application.yml`) / `CI` (`.github/workflows/*.yml`) 变更时，**必须** 显式追加加载对应文件到 Pack-2。
>   *Example*: `Context_Log: Pack-1 + Pack-2 (Service) + (Ext: db/migration/V1__init.sql, .github/workflows/ci.yml)`

#### 3.2.2 Pack 选择决策树 (Decision Tree)

```mermaid
graph TD
    A[开始任务] --> B{任务类型?}

    B --> |修复 Bug| C["Pack-0 + 报错上下文 (若涉及语义升级Pack-1)"]
    B --> |新功能特性| D["Pack-1 (Bone)"]
    D --> E{Pizza Stage?}
    E --> |Stage A: 设计| F[维持 Pack-1]
    E --> |Stage B: 实现| G[切换至 Pack-2]
    B --> |架构/模型重构| H["Pack-2 (Index + Relevant) + Ext (Migration/Config)"]

```

#### 3.2.3 Pack 流转阈值表 (Transition Thresholds)

| 当前阶段 | 升级/降级条件 (Transition Condition) | 目标动作 (Action) |
| :--------- | :------------------------------------------------------- | :---------------------------------------------------------------------------------------------------- |
| **Pack-0** | 涉及接口签名 / 领域模型 / 依赖变更 | **-> Upgrade Pack-1** |
| **Pack-1** | 涉及具体业务逻辑实现 / 复杂算法 / 测试编写 | **-> Upgrade Pack-2** |
| **Pack-2** | 文件变动 > 5 / 跨模块修改 / 触碰 Solid Assets / 逻辑打转 | **-> Circuit Break** (Deliverables: Evaluation Card, Pizza_Info [New ID], Context_Log, Evidence TODO) |

---

#### 3.2.4 遗留系统的“上下文灾难”与 Legacy 模式 (Legacy Context Hazard)

当项目处于“大泥球 (Big Ball of Mud)”状态时，Pack 的分层加载可能失效：改动一个 Service 可能隐式依赖全局大量文件。

- **Legacy Mode 触发条件**（任一满足即触发）:

    - 依赖关系不清晰/存在循环；修改点无法在 5 分钟内定位“上游/下游”。

    - 缺少可靠的核心测试套件（或测试极少、覆盖薄）。

    - 一个小改动反复触发跨模块连锁改动。

- **Legacy Mode 的第一件事：上下文探针 (Context Probe Slice)**

    - 目标不是写功能，而是收集“可执行的最小上下文白名单”。

    - 产物是 `Legacy_Probe` 工件：入口点、影响锥 (Impact Cone)、关键符号清单、可运行的最小回归命令。

- **基本规则**: 在未完成 `Legacy_Probe` 前，禁止进入大范围实施；先用 Pizza 的 S0（探针片）止损。

`Legacy_Probe` 最小模板:

### 🧭 Legacy_Probe (Context Probe Slice)

- **Entry Points**: [Controller/Main/Job/Listener]

- **Impact_Cone**: [可能被影响的模块/包/关键类清单]

- **Key Symbols**: [关键方法/配置 key/表名]

- **Run Baseline**: [能跑通的最小测试/冒烟命令 + 报告路径]

- **Risk Notes**: [1-3 个最可能翻车的隐式依赖]

---

### 3.3 短期记忆：任务生命周期 (Task Lifecycle)

AI 容易“做着做着就忘了上一轮在干嘛”。所有复杂任务必须维护以下状态模板：

#### 3.3.1 任务看板模板 (Short-Term Memory Board)

建议在 Session 开头置顶或在 artifact 中维护：

| # 📌 Task: INTENT-101-S2 | Stage: B (Impl) | 🟢 In-Progress |

> **Context_Log**: Pack-0 (Meta) + Pack-1 (Arch) + Pack-2 (Service)
> **Next**: Run Unit Test (Red -> Green)
> **Evidence TODO**: `Diff`, `Run`, `Scan`, `Pizza_Info`, `Asset_Update`

#### 3.3.2 状态流转规则

- **Ready**: Intent Card 已确认，Pack 已装载。

- **In-Progress**: 正在执行 Pizza 切片 (Stage A/B)。

- **Review**: 代码已生成，正在收集 `Diff_Summary + Test_Run + Scan_Result` 证据。

- **Done**: 证据通过，执行 `Asset_Update` (若有) 并合并。

---

### 3.4 法律存证：ADR 防篡改 SOP (Immutable ADR)

ADR (决策日志) 是项目的宪法，保障技术演进的连续性。

#### 3.4.1 防篡改法则 (The Immutable Laws)

1. **Body Immutable (正文绝对不可变)**: 严禁修改已生效 ADR 的正文段落。任何正文修订必须通过发布**新 ADR** 完成。

2. **Header Mutable (仅表头元数据可变)**: 若新决策推翻旧决策，仅允许修改旧 ADR Front-matter 中的 `Status` 和 `Supersedes` 字段。
    > 🚨 **重要**
    > **Header Change = Solid Change**: 修改 Header 属于 Solid Assets 变更，必须在 **Asset_Update** 中显式留痕并由指挥官签署。

3.  **Traceability (可追溯)**: 代码中必须通过 **代码注释** 或 **Docstring** 引用 ADR ID (如 `@see ADR-005` 或 `# Ref ADR-005`)，建立双向链接。

#### 3.4.2 审计标准

在 **Evidence Block** 中，若涉及架构变更，必须包含 `Asset_Update` 字段并引用 ADR 变更记录。

---

### 3.5 验收标准 (DoD)

第三章的交付物必须包含 **Context Evidence**，并统一使用以下标准 Key。

#### 3.5.1 标准证据键名 (Canonical Keys)

全书（含 Ch2, Ch3, Appendix）统一强制使用：

- `Reverse_Proof` (反向测试证明)

- `ADR_Entry` (合规回扣)

- `Comparison` (新老对比)

- `Pizza_Info` (切片状态)

- `Context_Log` (当前上下文包)

- `Asset_Update` (资产变更记录)

#### 3.5.2 综合证据示例

### 📦 Context Evidence

- **Context_Log**: Pack-0 (SPEC) + Pack-1 (Landscape/Domain) + Pack-2 (Service/Test + Relevant ADRs)

- **Pizza_Info**: `INTENT-101-S2`, Merge Ready: 🟢 Yes

- **Asset_Update**: 

    - `03_决策日志 (ADR).md`: Added `ADR-006` (Idempotency Key) -> **Status: Active**

    - `OrderEntity.java`: **NO CHANGE** (Verified)

    - `LANDSCAPE.md`: **NO CHANGE** (Verified)

- **ADR_Entry**: 

    - Ref `ADR-006`: Implemented check in `OrderService#create`.

---

## 🧭 下一步指引 (Roadmap)
至此，我们已经构建了完整的大脑（Chapter 3）。
接下来，我们将进入 **第四章：工程结构规约**，定义这些资产在文件系统中的物理落地标准。

**点击进入下一章**: [**第四章：工程结构规约**](#chapter-4)

---

<a name="chapter-4"></a>
## 第四章：工程结构规约 —— 物理世界的秩序 📂

![资产分级图解](docs/images/asset_types.svg)

> **写在前面**
> 意图（Intent）是灵魂，文件结构（Structure）是骨骼。
> 本章定义了 Sentinel-K 的**物理法则**。我们不再只是给出路径示例，而是交付一套可执行、可审计的工程蓝图。

### 4.1 结构蓝图与放置决策树 (Blueprint)

#### 4.1.1 推荐目录树骨架 (Standard Skeleton)

所有符合 Sentinel-K 规约的项目应映射至以下逻辑结构。在物理落地时，`src/main/java/` 或 `src/test/java/` 之下的包前缀（项目坐标）被视为隐式基础，规约关注其后的分层：

```text
[项目根目录]/
├── api/                # [Logical] 对外契约 (Mapping: src/main/java/**/api)
├── app/                # [Logical] 应用层 (Mapping: src/main/java/**/app)
├── domain/             # [Logical] 领域核心 (Mapping: src/main/java/**/domain)
├── infra/              # [Logical] 基础设施 (Mapping: src/main/java/**/infra)
├── adapters/           # [Logical] 适配层 (Mapping: src/main/java/**/adapters)
├── config/             # 项目配置 (Spring Config, YAML, .env.example)
├── docs/               # 指挥官文档库 (INDEX, SPEC, ADR, Landscape)
├── tests/              # 测试集 (core/ 核心基准, feature/ 新功能)
└── bin/ (或 scripts/)   # 运维/开发自动化脚本
```

> 📝 **备注**
> 物理路径示例：`src/main/java/com/company/project/domain/model/User.java` 逻辑上落点为 `domain/`。

#### 4.1.2 新增文件放置决策树 (Placement Decision Tree)

当执行官（AI）需要新增文件时，必须按此逻辑选址：

```mermaid
graph TD
    A[Intent: 新增文件] --> B{产物类型?}

    B --> |对外契约/API接口| C[api/ 目录]
    B --> |核心模型/业务规则| D[domain/ 核心层]
    B --> |具体的业务流程编排| E[app/ 应用层]
    B --> |数据库/中间件实现| F[infra/ 基础层]
    B --> |测试代码| G[tests/ 目录]
    B --> |文档/决策记录| H[docs/ 目录]

```

---

### 4.2 资产分级与依赖矩阵 (Isolation)

#### 4.2.1 物理资产分级治理 (Asset Grading)

我们将文件分为三级，并对其变更后的交付物（Evidence）设定不同门槛：

| 级别 | 定义 | 包含项 | 变更要求与最小 Evidence |
| :------------------ | :----------------- | :---------------------------------------------------------------- | :-------------------------------------------------------------------------------------------------------------------------------------------------------------------------------- |
| **Solid-Strict** | 绝不（或极少）修改 | 对外契约、SQL Migration、CI、依赖清单、核心测试基准、.env.example | **最高限制**: 必须有单独 ADR。Evidence 必含 `Base Evidence (Diff_Summary + Test_Run + Scan_Result)` + `Asset_Update` + `ADR_Entry`。**审计命令**: 触发全量回归（如 `mvn test`）。 |
| **Solid-Regulated** | 可演进但受监管 | 核心领域模型、关键业务策略 | **中度限制**: Evidence 必含 `Base Evidence (Diff_Summary + Test_Run + Scan_Result)` + `Asset_Update` + `ADR_Entry`。**审计命令**: 需覆盖关联套件（如 `mvn test -Dtest=Order*`）。 |
| **Liquid** | 自由迭代 | ServiceImpl、Controller 逻辑、新功能测试 | **常规限制**: 满足 `Base Evidence` (Diff_Summary + Test_Run + Scan_Result) 即可。 |

#### 4.2.2 依赖方向矩阵 (Dependency Matrix)

严禁产生循环依赖或违规越层。

| 调用者 (Source) | 目标 (Target) | 状态 | 判定与规则 |
| :--------------- | :------------------------------------- | :--- | :---------------------------------------------------------------------------- |
| **api** | **app** | ✅ | 接口层调用应用层 |
| **app** | **domain** | ✅ | 应用层调用领域模型 |
| **infra** | **domain** | ✅ | 实现层引用领域接口 |
| **adapters** | **domain/app** | ✅ | 适配器入站/出站转换，可读核心模型/应用服务**接口**（严禁依赖实现类）。 |
| **app/domain** | **adapters** | ❌ | **不可逆**: 核心层禁反向依赖适配层。 |
| **domain** | **app/api** | ❌ | **越层**: 核心层禁反向依赖上位层。 |
| **api** | **infra** | ❌ | **跳级**: 禁止直连数据库/中间件实现。 |
| **config/tests** | **All Layers** | ✅ | 配置与测试可引用全层，但业务逻辑禁止依赖 tests 产物。 |
| **All Layers** | **config/tests** | ❌ | **反向依赖禁止**: 严禁生产/业务代码 import 任何测试产物或测试框架专属工具类。 |
| **Example** | **com.company.api -> com.company.app** | ✅ | (包路径映射示例) |

> 💡 **提示**

| > **方向口诀**: 核心（Domain）最稳，基础（Infra）最厚，适配（Adapter）最薄，应用（App）最忙。 | 核心不看外，应用不看底，**代码不看测**。 |

> 💡 **提示**
> **落地检查方式**: 建议集成 `ArchUnit` (Java) 或 `depcheck` (JS)，在 CI 阶段自动化审计“引用规则”。

---

### 4.3 治理规范 (Governance)

#### 4.3.1 配置与数据库治理 (Config & Migration)

- **.env.example**: **Solid-Strict**。它定义了开发环境的“最小公约数”。由于其作为新同学及 AI 的“脚踏石”，严禁包含真实密钥，但必须包含所有必需的占位 Key。

- **Migration (SQL)**: 必须与对应的 **ADR** ID 绑定。

    - **物理落点**: 推荐存放于 `src/main/resources/db/migration/` (符合 Spring Boot 默认标准)。

    - **命名规范**: 必须满足项目迁移工具（如 Flyway/Liquibase）的解析规则，ADR ID 作为可读描述附带。

        - *Example*: `V2026.02.15.01__ADR_008_AddColumn.sql` (遵循工具 YYYY.MM... 规范)。

- **回滚 (Rollback)**: 任何 Migration 提交必须伴随 README 中的回滚说明（或配套的回退脚本）。

#### 4.3.2 契约与生成物治理 (Contracts & Generated)

- **位置**: OpenAPI/Protobuf 文件统一存放于 `api/contracts/`。

- **Generated Code (生成代码)**:

    - **提交策略**: 若生成物属于编译强依赖且生成环境不稳定，应提交至仓库（存放于 `infra/generated/`）；若已集成自动化构建，则仅提交 Source Contract。

    - **再生成命令**: 必须将再生成脚本存放于 `bin/` 或 `scripts/` 中。

    - **审计规则**: 生成物变更必须单独 Diff 展示，且与对应的 Contract 或 Migration 绑定。严禁手动修改生成物内容。

---

### 4.4 指挥官文档体系标准化 (Docs Standard)

#### 4.4.1 索引页 (docs/INDEX.md)

作为 AI 的“首入口导航”，必须包含：

- **Context Pack 清单**: 推荐的 Pack-0/1/2 勾选文件列表。

- **模块导航**: 快速定位核心代码的索引。

#### 4.4.2 ADR 分卷处理

- **03_决策日志 (ADR).md**: 仅作为 **汇总索引表**，必须稳定指向分卷文件。

- **具体记录**: 存储于 `docs/adr/ADR-[ID]-[Title].md` (如 `docs/adr/ADR-012-Paging.md`)。遵循 Ch3 定义的 **Body Immutable**（正文不可变）。

#### 4.4.3 SPEC 条目锚点

所有规约条目必须支持锚点跳转（如 `docs/SPEC.md#SECURITY`），确保执行官能快速回扣。锚点应具有唯一性，严禁因章节调整而随意变更 ID。

---

### 4.5 结构案例、DOA 与 DoD (Practical)

- **DOA (Definition of Approach)**: 实施路径定义。在复杂结构重构任务中，执行官建议先输出 DOA（或在方案阶段显式体现），描述文件物理落点、受影响引用链、及迁移过渡策略。

- **DoD (Definition of Done)**: 本章定义的验收终点。

#### 4.5.1 实战：Context_Log 可复制样例

### 📦 Context Evidence

- **Context_Log**: 

    - **Pack-0 (Meta)**: `Sentinel-K_内核/内核地图.md`, `Sentinel-K_内核/02_开发规约 (Specs)/`

    - **Pack-1 (Bone)**: `docs/LANDSCAPE.md`, `domain/User.java`

    - **Pack-2 (Muscle)**: `app/UserImpl.java` + `docs/adr/ADR-012-Paging.md`

    - **Ext**: `src/main/resources/db/migration/V2026.sql` (Schema 变更)

#### 4.5.2 结构反模式红线 (Redlines)

- ❌ **流浪文件**: 放置在根目录或不匹配决策树的子目录中。

    - **SOP**: AI 必须先执行 `Move` 动作并在 `Asset_Update` 中记录。

- ❌ **Utils 膨胀**: 将具象业务逻辑塞入工具类。

    - **判定**: 工具类不应持有任何 Service、Repository 引用。

- ❌ **层级 DTO 混用**: 在接口层/应用层直接将领域模型 (Entity/Aggregate Root) 返给前端。

    - **判定**: 严禁 `com.company.api` (接口层) 出现对 `com.company.domain.model.*` 的直接 import。

    - **修正方法**: 使用 `api.dto` 或 `app.dto` 作为传输载体，映射逻辑通常落入 `adapters/mapper`。

- ❌ **Migration 漂移**: 未经 ADR 修改已发布的 SQL 指令。

    - **SOP**: 禁止原地修改，必须通过新增 `V_...__Undo` 或修复脚本配合 ADR 演进。

#### 4.5.3 结构变更 DoD (Definition of Done)

1. **Base Evidence**: 改动虽小，仍需产出 `Diff_Summary + Test_Run + Scan_Result`（Legacy: Diff+Run+Scan）。

2. **Context_Log**: 必须显式出现在证据块中。

3. **Asset_Update**: 若改动了 `Solid` 资产（如 docs/ 或 migration/），必须包含本键名并注明状态。

4. **Link Check**: 手动确认文档链接是否因结构调整而失效。

---

## 🧭 下一步指引 (Roadmap)
至此，Sentinel-K 已为您搭建了从理念到物理落地的全套框架。

**阅读下一章**: [**第五章：四阶段认知闭环**](#chapter-5)

---

## <a name="chapter-5"></a>第五章：四阶段认知闭环 —— 动态协作的引擎 🔄

![四阶段认知闭环图解](docs/images/four_stages.svg)

> **写在前面**
> 静态的规约是死的，动态的闭环是活的。
> 本章将 Sentinel-K 的静态规范（Pack/Solid/Evidence）串联为一套**工业级、SOP 化**的动态协作工作流。
> 这是一个不断**消除熵增**的过程：Planning (定锚) -> Execution (受控) -> Audit (验收) -> Archiving (归档)。

> 🚨 **重要**
> **本章总契约 (Stage Contract)**
> 1. **阶段化**: 每轮协作必须按 5.1~5.4 顺序推进；任意阶段不满足退出条件，禁止进入下一阶段。
> 2. **可审计**: 任何被执行的动作都必须能在 `Context_Log`、`Diff`、`Run`、`Scan` 中找到对应证据。
> 3. **上下文白名单**: 输出中引用的文件/符号必须出现在 `Context_Log` 中；否则视为“上下文幻觉”，直接触发 5.5 熔断。
> 4. **工具链占位符**: 若项目未固定命令，请使用 `TEST_RUNNER` / `SCAN_RUNNER` / `REPORT_PATH` 作为占位并在本轮 Evidence 中声明实际等效物。

### 5.0 流程分级与“速通通道” (Fast Track)

为了避免“指挥官疲劳”，Sentinel-K 允许对低风险任务启用轻量流程，但必须保持最小证据链。

- **Fast Track 适用**（全部满足才可用）:

    - 变更为低风险：文案/注释/格式化/非核心 UI 微调/临时脚本；不触碰 `Solid-Strict`；不跨模块扩散。

    - 变更范围小：<= 2 个文件，且不涉及核心业务状态机/权限/资金/数据迁移。

- **Fast Track 交付物**（替代 5.1~5.4 的全套工件，压缩但不缺证据）:

    - `Mini_Intent`（一句话 Goal + Scope）

    - `Diff`（必须）

    - `Run`（按需：能跑就跑；跑不了必须说明原因与替代验证）

    - `Scan`（按需：能跑就跑；否则说明当前项目缺失工具链/规则集）

    - `Evidence_Source + Artifact_Ref + Raw_Excerpt`（对齐 1.5.3）

> 📝 **备注**
> **边界**: Fast Track 不是“跳过审计”，而是“缩短工件”。一旦出现范围扩散/触碰 Solid/证据不可复核，立刻回到标准四阶段闭环并触发 Pizza。

### 5.1 阶段一：需求雷达 (Planning - Radar) 📡

> **"Look before you leap."**

#### 5.1.0 阶段入口/出口 (DoR / DoD)

- **DoR (入口)**: 已加载 `Pack-0`；已明确需求目标与边界；已知涉及模块/接口。

- **DoD (出口)**: 输出一份可执行的 Planning 工件（见 5.1.2 模板），并完成：Scope 边界、风险分级、是否触发 Pizza、依赖图、触碰 Solid 的声明。

#### 5.1.1 核心动作 (SOP)

1. **Expert Audit (专家审计)**: 

    - AI 进入 `Expert Persona` (如 DBA/Security Architect)。

    - **风险预警**: 识别需求中可能触碰的 `Solid` 资产（Schema变动、鉴权绕过、核心依赖变更）。

2. **Dependency Scan (依赖探测)**:

    - 识别受影响的文件范围 (Scope)。

    - **Gate**: 若涉及 `Solid-Strict` 资产（如 `.env.example`, `api/contracts`），必须在此阶段显式声明并获得指挥官 ACK。

3. **Scope Freeze (范围冻结)**:

    - 将本轮目标拆成 `Task List`（每个 Task 可独立验证）。

    - 明确是否触发 `Pizza Logic`（参考 Ch2 阈值），并给出 `Pizza_Info`。

4. **Dependency Map (依赖图谱)**:

    - 输出“模块/包/关键符号级”依赖关系（不要求画图，但必须结构化）。

    - 标注“必须读哪些文件才能执行”的最小上下文集合，为 5.2 的 Pack Loading 提供白名单。

#### 5.1.2 交付物 (Output)

- **Planning 工件 (必须结构化，可复制粘贴)**:

### 📡 Planning Output (Radar)

- **Context_Log**:

    - Pack-0: [列出已加载文件]

- **Intent**:

    - Goal: ...

    - Scope: ...

    - Constraints: ...

    - DoD: ...

    - Risk: ...

- **Scope_Freeze**:

    - Target Modules/Areas: ...

    - Non-Goals (Out of Scope): ...

- **Task_List**:

    - T1: [可独立验证的最小任务]

    - T2: ...

- **Dependency_Map**:

    - Upstream: ...

    - Downstream: ...

    - Key Symbols/Contracts: ...

- **Pizza_Info**:

    - Triggered: [Yes/No]

    - If Yes: [INTENT-XXX-S1 ...] + Slice Plan

- **Solid_Touch_Declaration**:

    - Solid-Regulated: [可能触碰的文件/目录]

    - Solid-Strict: [可能触碰的文件/目录]

    - ADR Required: [Yes/No] + Reason

    - **Approval_Hash (Optional)**: [指挥官授予的令牌/口令；仅当 Solid-Strict 触碰时必填]

---

### 5.2 阶段二：受控执行 (Execution - Sentry) 🛡️

> **"Trust, but verify."**

#### 5.2.0 阶段入口/出口 (DoR / DoD)

- **DoR (入口)**: 已完成 5.1 Planning 工件；当前只选择一个 `Task` 进入执行；已声明本 Task 的最小 Pack 白名单。

- **DoD (出口)**: 交付本 Task 的 `Diff Snapshot` + 可复核的 `Context_Log` 更新（见 5.2.2）；若触碰 Solid，必须先满足 5.3 对 Solid 的附加门槛。

#### 5.2.1 核心动作 (SOP)

1. **Pack Loading (按需装载)**: 

    - **分级策略**: 默认 `Pack-0` 常驻；Planning 阶段加载 `Pack-1`；Execution 阶段按需加载 `Pack-2`。**严禁脱离 Pack-0/1 语境或由 AI 自行全量读取代码库**。

    - **白名单规则**: 本 Task 允许引用的文件/符号必须提前列入 `Context_Log`；引用未列入内容即视为越权。

2. **Atomic Execution (原子执行)**:

    - 单次只执行一个 Task。

    - **TDD (Test-Driven)**: 对于逻辑复杂任务，必须先写 Test，再写 Implementation。

3. **Sentry Mode (哨兵监控)**:

    - 实时监控 `Solid` 资产状态。若 Liquid 任务意外修改了 Solid 文件，**立即阻断并回滚**。

    - **Trigger**: 发现越权修改 -> 阻断 -> 回滚 Solid 变更 -> 重新生成 Evidence。`Reverse_Proof` 仅作为验证测试红灯的手段，不可作为自愈机制。

4. **Scope Drift Check (范围漂移检查)**:

    - 若变更文件数、模块跨度、或新增依赖超出 5.1 的 `Scope_Freeze`，必须回到 5.1 重新冻结范围。

#### 5.2.2 交付物 (Output)

- **Context_Log (实时更新，强制白名单)**。

- **Diff Snapshot (仅包含当前 Task)**。

### 🛡️ Execution Output (Sentry)

- **Task**: T1 / INTENT-XXX-S1

- **Progress_Link**:

    - Parent_Task_Ref: [例如：INTENT-XXX-S1 的 Output 链接/摘要锚点；无则 N/A]

    - Upstream_Deliverable: [复用的上游产物，如 DTO/Contract/ADR-ID；无则 N/A]

    - Approval_Hash_Check: [若本 Task 触碰 Solid-Strict：写入 Planning 中的 Approval_Hash；否则 N/A]

- **Context_Log**:

    - Pack-0: ...

    - Pack-1: ...

    - Pack-2: ...

    - Ext (Optional): ...

- **Diff Snapshot**:

    - Changed: `a/b/c` (+X, -Y)

    - New: `...`

    - Notes: [本 Task 的关键符号与变更意图]

- **Run Plan**:

    - TEST_RUNNER: ...

    - Target Tests: ...

- **Risk Notes**:

    - [需要指挥官重点核查的 1-3 个点]

---

### 5.3 阶段三：质量关卡 (Audit - Quality Gate) ⚖️

> **"Quality is free, but only to those who possess it."**

#### 5.3.0 阶段入口/出口 (DoR / DoD)

- **DoR (入口)**: 已完成至少一个 Task 的 Execution Output；Diff 已可预览；已明确是否触碰 Solid。

- **DoD (出口)**: 输出符合 Ch1 模板的 `Verification Evidence`，并满足本节“变更类型矩阵”的对应门槛。

#### 5.3.1 核心动作 (SOP)

1. **Verification (验身)**:

    - 执行资产分级定义的**最小 Evidence 集合**。

    - **Liquid**: `Base Evidence` (Diff_Summary + Test_Run + Scan_Result)。

    - **Solid**: `Base Evidence` + `Asset_Update` + `ADR_Entry`。

    - **强制要求**: 最终交付 Evidence Block 必须按 Ch1 模板输出，且严格包含上述所有标准键名。

2. **Regression (回归)**:

    - 运行关联测试套件 (`mvn test -Dtest=...`)。

    - 若 `Solid-Strict` 变更，必须触发全量回归。

#### 5.3.2 变更类型矩阵 (Change Type Matrix)

| 变更类型 | 判定信号 (Examples) | 必须证据 | 回归要求 |
| :-------------- | :------------------------------------------------------ | :----------------------------------------------------------------- | :---------------------------- |
| Liquid-only | 仅业务实现/新增测试/新增非核心文件 | `Diff_Summary + Test_Run + Scan_Result` | 目标测试 + 关联切片/集成测试 |
| Solid-Regulated | docs/ 变更、非核心配置、ADR 新增/索引更新 | `Diff_Summary + Test_Run + Scan_Result + Asset_Update` | 目标测试 + 关键链路回归 |
| Solid-Strict | 契约(contract)、migration、安全/鉴权、核心依赖/全局配置 | `Diff_Summary + Test_Run + Scan_Result + Asset_Update + ADR_Entry` | 全量回归 + 指挥官人工审计签署 |

> 💡 **提示**
> **Test_Run/Scan_Result/Format/Lint 口径统一 (建议)**
> - **Test_Run** (Legacy: Run): `TEST_RUNNER` 的可复核摘要（通过/失败数量、用例范围、报告路径）。
> - **Scan_Result** (Legacy: Scan): `SCAN_RUNNER` 的可复核摘要（规则集版本、Block/Critical=0）。
> - **Format/Lint**: 在出 Evidence 前先执行一次项目约定的自动修复（示例：`FORMAT_RUNNER` / `LINT_FIX_RUNNER`），避免因缩进/换行/导入顺序触发扫描失败。
> - 若当前项目尚未固定命令，请在 `docs/INDEX.md` 或 `工程规约(SPEC)` 里补齐映射。

#### 5.3.3 交付物 (Output)

- **Verification Evidence**: 符合 Ch1 定义的标准证据块。

---

### 5.4 阶段四：归档重启 (Archiving - Reset) 💾

> **"Clean code, clear mind."**

#### 5.4.0 阶段入口/出口 (DoR / DoD)

- **DoR (入口)**: 5.3 已得到可合并的 Evidence；指挥官已完成必要审计项。

- **DoD (出口)**: 产出可复盘的归档记录（见模板），并完成必要索引/资产状态同步；结束会话并重置到 Pack-0。

#### 5.4.1 核心动作 (SOP)

1. **Summary (压缩)**: 将本轮会话的有效信息（决策、变更点）压缩为简短摘要。

2. **Cleanup (清理)**: 

    - 清理临时测试代码、临时分支。

    - 更新 `docs/LANDSCAPE.md` (若架构有变)。

3. **Reset (重启)**: 

    - 结束当前会话。下一轮会话从 `Pack-0` (Low Noise) 重新开始。

4. **Archive Record (归档记录)**:

    - 将本轮的关键结论写入可检索的归档载体（示例：`docs/SESSION_LOG.md` 或任务系统），并在记录中包含 Evidence 的可复核入口（报告路径/构建号/PR 链接等）。

#### 5.4.2 交付物 (Output)

- **Walkthrough**: 变更复盘与下一步指引。

### 💾 Archiving Output (Reset)

- **Session_Summary**: [一句话概括本轮交付价值]

- **Key_Decisions**: [本轮新增/更新 ADR 的要点；若无则写 NO CHANGE]

- **Scope**: [本轮实际修改的模块/文件范围]

- **Evidence_Ref**:

    - Run: [摘要 + REPORT_PATH]

    - Scan: [摘要 + REPORT_PATH]

    - Diff: [可预览入口，如 patch/diff/PR]

- **Asset_Update**: [LANDSCAPE/ADR/SPEC 的 Updated 或 NO CHANGE]

- **Follow_Up**: [后续需要做的 1-3 条，含责任人/触发条件]

---

### 5.5 异常熔断机制 (Circuit Breaker) 🔌

当 AI 陷入以下状态时，立即触发熔断：

1. **幻觉循环**: 连续 2 次无法正确引用现有文件路径。

    - **Action**: Stop -> Re-read `docs/LANDSCAPE.md` -> Ask Human。

2. **测试红灯死锁**: 连续 3 次尝试修复测试失败无效。

    - **Action**: Stop -> Revert to last Green state -> Request Human Intervention.

    - **Artifact**: 交付 `Circuit Breaker Evidence` (Diff 清空 + 失败原因分析)。

3. **越权修改**: 试图修改 `Solid-Strict` 但未提供 ADR。

    - **Action**: Block -> Alert Human ("Permission Denied: Strict Asset Touched").

4. **范围扩散**: 变更文件数/模块跨度持续超过 5.1 `Scope_Freeze` 且无法收敛。

    - **Action**: Stop -> 回到 5.1 重写 Task_List 并启用 Pizza。

5. **证据缺失**: 交付中缺少 `Diff`/`Run`/`Scan` 任一基础证据，或口径不可复核。

    - **Action**: Stop -> 补齐最小证据；无法补齐则降级为“不可合并中间态”。

6. **上下文越权/幻觉**: 输出引用了未出现在 `Context_Log` 的文件/符号。

    - **Action**: Stop -> 清空推断 -> 重新装载 Pack 并要求人类指定入口文件。

#### 5.5.1 熔断证据模板 (Circuit Breaker Evidence)

### 🔌 Circuit Breaker Evidence

- **Trigger**: [触发条目，如 5.5-2 测试红灯死锁]

- **Last_Green_Ref**: [最近一次绿灯提交/构建号/证据摘要；若无写 N/A]

- **Current_State**:

    - Context_Log: [本轮使用的 Pack 与关键文件]

    - Diff_Status: [是否已清空 Diff；如未清空，列出需要回滚的文件]

    - Run_Result: [失败摘要]

- **Root_Cause_Hypothesis**: [1-2 条可验证假设]

- **Next_Action**:

    - Option A: [回到 5.1 重新冻结范围]

    - Option B: [拆成 INTENT-XXX-S1/S2]

    - Option C: [请求人类补齐关键信息/入口点]

---

---

### <a name="appendix-g"></a>G. 终极实战：端到端大师级案例 (Master Case)

本案例演示从零开始对齐上下文并开发一个“带权限校验的敏感数据导出”功能的全过程。

#### 1. 启动会话与上下文对齐 (Alignment)

> **人类**: "使用 `Pack-0` 加载 `总纲` 和 `工程规约`。确认你已进入 Sentinel-K 模式。我们需要开发‘导出数据’功能。本项目关于‘权限拦截’和‘文件流读写’的规约是什么？"
> **AI**: "已进入模式。根据 `SPEC#SECURITY`，权限必须在 Service 层进行二次校验。文件流需统一使用 `SPEC#RESOURCE_CLOSE` 定义的回调标准以确保资源安全释放。"

#### 2. 输出信心评分卡 (Evaluation/Low-Noise)

> **AI 输出**:
> > ### 信心评分: 95/100
> - **上下文覆盖 (20/20)**: 已读取 `项目全景图`, `工程规约`。
> - **项目约束复述 (20/20)**: 对齐 `SPEC#SECURITY` (权限二验) 与 `SPEC#IO_FLOW` (资源闭环)。
> - **风险识别 (20/20)**: 识别到大文件可能触发 OOM，通过 `SPEC#BATCH_SIZE` 指引需引入分页。
> - **方案完整性 (15/20)**: 拟新增 `EXPORT_SERVICE`, `DATA_GENERATOR`, `TASK_DTO`。
> - **可执行路径 (20/20)**: 已准备 `EXPORT_SERVICE_TEST#test_AuthDenied` (预期回归红灯)。
> ```

#### 3. 验证与审计 (Verification/High-Fidelity)

> **AI 交付代码后**: [输出证据块]
> ```markdown
> ### 📢 Verification Evidence (IDE)
> - **Compliance_Status**: 🟢 已集成最低门槛 (Diff_Summary + Test_Run + Scan_Result)
> - **Law Extensions**: Reverse_Proof, ADR_Entry
> - **Context_Log**: Pack-0 (SPEC) + Pack-1 (UserEntity) + Pack-2 (ExportService + Relevant ADRs)
> - **Diff_Summary**:
>   `EXPORT_SERVICE.java` (+45, -2) [实现分页与权限校验符号: `check_permission`]
>   `DATA_GENERATOR.java` [NEW, 引用 `IO_CALLBACK` 符号]
> - **Test_Run(IDE)**: 使用 IDE Test Runner 运行 `EXPORT_TEST_SUITE` -> **12 Pass, 0 Fail**.
> - **Scan_Result**: Sonar/ESLint 扫描通过，阻断级告警为 0.
> - **Reverse_Proof**: 
>   - **Position**: `ExportService.java:45` (check_permission)
>   - **Action**: 修改判定逻辑 `return true` (Force Allow)
>   - **Error**: Runner 捕获明确失败 `AssertionError: Expected 403 but got 200` (Red Check).
>   - **Recover**: 撤销破坏 -> Test Runner 回归 Green -> Diff Check 确认未残留破坏代码。
> - **ADR_Entry**: 引用 `ADR-012` [分页策略]，通过 BATCH_SIZE 约束内存。 
> - **Asset_Update**: 
>   - `docs/adr/ADR-012-Paging.md`: **Status: Active** [Solid-Regulated]
>   - `LANDSCAPE.md`: **NO CHANGE** (Verified)
> - **Notes**: "由于使用了流式导出，堆内存峰值稳定在 128MB 以下，符合性能基准。"
> ```
> **人类**: [勾选 Audit Checklist] -> "ACK. 确认质量符合 Vibe，允许合并。"

---

<a name="chapter-6"></a>
## 第六章：交互设计与原型驱动 —— 用“剧情预演”锁定需求 🎨

![交互设计优先图解](docs/images/prototype_driven.svg)

> **写在前面**
> 在 AI 协作里，最昂贵的不是写代码，而是“写错代码后再返工”。
> 交互原型的价值不在于好看，而在于把模糊的需求转成可演练的剧情：每一步点什么、系统怎么回、失败时提示什么。
> 当剧情跑通，代码只是翻译工作；当剧情不通，任何代码都在制造熵增。

> 🚨 **重要**
> **本章总契约 (Interaction Contract)**
> 1. **先剧情后实现**: 只要需求影响用户路径（页面/表单/流程/导出/审批/权限），必须先给出交互剧情与原型证据，再进入实现。
> 2. **交互即契约**: 原型中的关键状态与文案，等同于“外部契约”；未经指挥官 ACK，不得在实现阶段随意改剧情。
> 3. **证据可复核**: 原型必须能被复现（链接/离线包/录屏）；否则视为“口头原型”。
> 4. **与四阶段闭环衔接**: Planning 定剧情，Execution 按剧情实现，Audit 验证剧情覆盖，Archiving 归档原型与决策。

---

### <a name="6-1"></a>6.1 为什么交互逻辑胜过代码逻辑 (Interaction over Code)

#### 6.1.0 核心结论

1. **交互决定验收口径**: DoD 的本体是“用户能否完成目标”，不是“接口能否返回 200”。

2. **交互决定系统边界**: 权限/幂等/分页/导出/撤销这些边界，往往先在交互里暴露，而不是在代码里。

3. **交互更接近真实风险**: 空态、失败态、重试态、超时态、重复提交、并发点击，这些是事故高发区。

4. **交互是上下文压缩器**: 一个可点的原型，能把 20 轮对话压缩成 2 分钟演练。

#### 6.1.1 典型反模式 (Anti-Patterns)

- ❌ **先写接口再想页面**: 导致契约反复变更，返工成本指数级上升。

- ❌ **只有主流程，没有异常流程**: 最终在上线后由用户“帮你补测试”。

- ❌ **只写 PRD，不给可演练的剧情**: AI 会在模糊处“自动补完”，高概率补错。

- ❌ **原型不含文案**: 错误码、提示语、按钮可用性全丢失，验收无法落锚。

#### 6.1.2 交互驱动的最小交付物 (Interaction MVP)

markdown

### 🎬 Interaction MVP

- **Scenario_Table**:

    - S1: [主流程：用户从 A 到 B]

    - S2: [失败流程：权限不足/校验失败]

    - S3: [边界流程：空态/超时/重复提交]

- **Screen_Map**:

    - Screen-1: ...

    - Screen-2: ...

- **State_Model (Optional)**:

    - [关键状态机：Pending/Running/Success/Fail/Cancelled]

- **Copy_Deck**:

    - [按钮/提示/错误信息最小文案]

- **Contract_Seeds**:

    - API Draft: [接口草案 + 错误码]

    - Data Shape: [关键字段/分页/排序]
```

---

### <a name="6-2"></a>6.2 利用 H5 原型进行“剧情预演”的 SOP (Prototype Rehearsal)

> **定义 (本项目标准)**: H5 原型统一采用 **纯 HTML 可运行包 (No-Backend)**。
> - **目标**: 离线可复现 + 可点击演练 + 可被归档与 Diff。
> - **约束**: 禁止包含真实敏感数据；默认不引入构建工具（能用静态文件解决就不要上工程化）。
> - **组件复用 (允许)**: 若项目已有标准 UI 组件库，可通过 **CDN (版本必须固定)** 引入以提升还原度；但 **严禁**引入 Webpack/Vite 等构建链。
>   - **归档要求**: 若使用 CDN，必须在 `README.md` 记录依赖与版本；若需要离线可复现，需将依赖另存为 `assets/vendor/` 并优先走本地引用。
> - **资产等级**: 原型包与其 `README.md` 视为 `Solid-Regulated`（可改，但需要 Evidence 记录）。

#### 6.2.0 阶段入口/出口 (DoR / DoD)

- **DoR (入口)**: 已完成 5.1 Planning；需求影响用户路径；已列出最少 3 条 Scenario。

- **DoD (出口)**: 原型可点击演练；Scenario 覆盖明确；与 API/错误码/权限边界一致；产出 Prototype Evidence。

#### 6.2.1 核心动作 (SOP)

1. **Scene Setup (剧情设定)**:

   - 写 `Scenario_Table`（主/失败/边界至少各 1 条）。

   - 明确关键角色与权限（Visitor/User/Admin 等）。

2. **Low-Fi First (先低保真)**:

   - 先画结构与按钮位置，严禁陷入 UI 细节。

   - 强制补齐空态/加载态/失败态。

3. **Clickable Pass (可点击通关)**:

   - 为每条 Scenario 提供“起点 -> 终点”的可点击路径。

   - 每个关键节点必须写出按钮可用性与提示文案。

4. **Contract Lock (契约锁定)**:

   - 从原型反推 `Contract_Seeds`：接口草案、状态码、错误码、分页/排序。

   - 若触碰 `Solid-Strict`（契约/鉴权/迁移），必须回到 5.1 填 `Approval_Hash` 并准备 ADR。

5. **Rehearsal Review (预演评审)**:

   - 指挥官按 Scenario 逐条“点击演练”。

   - 发现歧义：立刻修改原型/文案/契约草案，禁止用口头补丁。

6. **Task Mapping (映射到执行切片)**:

   - 将每条 Scenario 映射成 5.1 的 `Task_List` 或 `Pizza` 切片（例如：每个屏幕/接口/校验点一片）。

#### 6.2.2 交付物 (Output)

### 🎨 Prototype Evidence

- **Prototype_Lifecycle**:

    - Strategy: [Disposable/Evergreen]

    - Status: [Active/Archived]

- **Prototype_Package**:

    - Path: `docs/prototypes/INTENT-XXX/`

    - Entry: `index.html`

    - Run: `python3 -m http.server 8080` (or any static server)

    - Notes: [是否需要模拟登录/权限开关]

- **UI_Dependency**:

    - Library: [None/Project-UI]

    - Mode: [Local/CDN]

    - Version: [x.y.z or N/A]

- **Scenario_Coverage**:

    - S1: PASS (可点击)

    - S2: PASS

    - S3: PASS

- **Open_Questions**:

    - Q1: ...

    - Q2: ...

- **Contract_Seeds**:

    - API Draft: ...

    - Error Codes: ...

    - Permissions: ...

- **Data_Safety**:

    - Real_Data: NO

    - Masking: [phone/email/id 等字段脱敏规则]

- **Progress_Link**:

    - Parent_Task_Ref: [关联 Planning Output / INTENT-ID]

    - Upstream_Deliverable: [ADR-ID / SPEC# 关键条款]

- **Notes**: [指挥官需重点确认的 1-3 个交互风险点]

#### 6.2.3 纯 HTML 原型包规范 (Package Spec)

```text
docs/prototypes/
  INTENT-XXX/
    index.html
    README.md
    assets/
      style.css
      app.js
      vendor/
      img/
    screens/
      screen-1.html
      screen-2.html
    fixtures/
      mock-data.json
```

**README.md 最小内容**:

1. `Scenario_Table`（编号必须与 5.1 Planning 一致）。

2. 本原型的“权限开关/状态开关”（例如 `?role=admin` 或页面内 toggle）。

3. 已覆盖的失败态与边界态清单。

4. 与 `Contract_Seeds` 对应的接口草案与错误码表。

5. `Prototype_Lifecycle`（`Disposable`/`Evergreen`）与 `Status`（`Active`/`Archived`），以及关联的 PR/版本号（如有）。

6. `UI_Dependency`（若使用组件库/CDN，必须记录版本与来源；若提供 `assets/vendor/`，注明本地引用方式）。

**运行方式 (任选其一)**:

- `python3 -m http.server 8080` -> 打开 `http://localhost:8080/docs/prototypes/INTENT-XXX/`

- 任意静态服务器均可；禁止要求后端依赖才能演练。

> 🛑 **注意**
> **安全红线**
> - 原型内出现手机号/身份证/邮箱等字段，必须使用虚构数据并保持脱敏展示。
> - 禁止把线上接口地址/密钥写入原型；如需模拟请求，只能使用本地 mock。

> 💡 **提示**
> **原型也要“最小证据”**
> - 能复现：链接可打开或离线包可运行。
> - 能演练：Scenario 一条条点得通。
> - 能落锚：关键文案与错误码明确。
> - 能归档：至少保存链接 + 变更摘要（避免下轮会话丢失）。
> - 能止损：原型的主要价值在于锁定契约；除非作为组件库文档，否则 Feature 上线后原型包原则上只读不改，作为历史快照归档。

#### 6.2.4 原型生命周期 (The Lifecycle of Prototypes)

**策略 A: Disposable (默认/推荐)**

- **定位**: 原型只用于 Planning/Execution 锁定剧情与契约。

- **归档时点**: Feature 合并/上线后，将原型 `Status` 置为 `Archived`，并停止维护。

- **归档方式**:

    - 允许保留在原路径，但 `README.md` 必须标记 `Archived` 与对应版本；后续变更需新建新目录（新 `INTENT-XXX`）。

    - 若团队希望更强的物理隔离，可移动至 `docs/prototypes/_archive/INTENT-XXX/`。

**策略 B: Evergreen (可选)**

- **定位**: 原型作为长期 UI 文档/组件库的一部分（例如 Storybook/Design System）。

- **代价**: 需要持续投入与版本管理；其变更应与产品迭代同步，并纳入常规测试/发布流程。

- **规则**: 选择 Evergreen 时，必须在 `README.md` 显式声明 Owner、更新频率与验收口径。

---

<a name="chapter-7"></a>
## 第七章：Antigravity IDE 深度实战 —— 把“受控执行”做成肌肉记忆 🛸

> **写在前面**
> IDE 不是聊天窗口，而是驾驶舱。你要把 Pack、Pizza、Evidence、Patch-First 这些“规约”，变成 IDE 里的可重复动作。
> 本章不讨论“怎么写更聪明的 Prompt”，而是讨论：如何让 IDE 帮你**约束范围**、**生成可审计工件**、**串联验证证据**。

> 🚨 **重要**
> **本章总契约 (IDE Contract)**
> 1. **工具服从规约**: IDE 功能必须落在 Ch5 的四阶段闭环内；任何“省事捷径”不得降低证据门槛。
> 2. **默认 Patch-First**: 除白名单任务外，交付必须先给 `Diff` 预览再 Apply。
> 3. **上下文白名单**: 不允许“让 IDE/AI 自己全库扫一遍”；必须按 Pack 分级加载，并在 `Context_Log` 里可复核。
> 4. **Evidence 可复制**: 每轮交付必须能复制出 Evidence Block（Run/Scan/Diff/Context_Log/Asset_Update 等键名齐全）。

---

### <a name="7-1"></a>7.1 代理模式 (Agentic Mode) 的进阶用法

#### 7.1.0 代理模式 = 带护栏的“连续动作”

代理模式适合处理“需要多步执行但边界清晰”的任务，例如：按 Pizza 切片推进、先测后写、补证据块。

**不适合**:

- 一句话包含多个目标（需求 + 重构 + 性能 + 文档全做）。

- 需要全库扫描才能定位入口的任务。

#### 7.1.1 代理会话启动 SOP (推荐固定成一键模板)

### 🛸 Agentic Session Boot

- **Pack**: 我将使用 Pack-0/1/2 分级装载，不允许全库自由读取。

- **Mode**: Patch-First；任何改动先给 Diff 预览。

- **Task**: 本轮只做 1 个 Task（若过大，先 Pizza 拆分）。

- **Evidence**: 交付必须包含 `Context_Log` + `Diff_Summary` + `Test_Run` + `Scan_Result` (+ `Asset_Update`/`ADR_Entry` if needed)。

- **Stop Rules**: 触发 5.5 任一熔断条件立即停。

#### 7.1.2 三段式驱动：Plan -> Execute -> Evidence

把代理输出强制切成三段，避免“边写边跑偏”。

1. **Plan (只出方案，不写代码)**:

   - 复述约束（SPEC/ADR）与风险点。

   - 输出 5.1 Planning 工件（或子意图）。

2. **Execute (只做一个 Task)**:

   - 输出 5.2 Execution Output（含 `Progress_Link`）。

3. **Evidence (只出证据块)**:

   - 输出符合 Ch1/Ch5 的 Evidence Block。

#### 7.1.3 常用“硬指令词”

- `Only-Plan`: 只允许输出方案与测试计划，禁止生成实现代码。

- `Test-First`: 先输出测试并声明预期红灯。

- `Patch-First`: 必须先给 Diff 预览，等待 ACK 才能 Apply。

- `One-Task`: 只允许做当前 Task；若扩散必须回到 5.1。

- `Evidence-Only`: 只允许输出 Evidence Block，不得夹带新方案或新改动。

> 🛑 **注意**
> **代理模式的最大风险**是“连续自动驾驶”。一旦你发现：文件数扩散、跨模块、触碰 Solid、或上下文引用不一致，立刻触发 5.5 熔断。

---

### <a name="7-2"></a>7.2 智能工件系统 (Artifacts) 的联动效应

#### 7.2.0 工件不是附件，是“可检索的记忆”

把每轮对话的关键产物固化成工件，可以显著降低 AI 失忆与团队口径漂移。

**推荐工件类型 (与 Ch5/Ch6 对齐)**:

- `Planning Output (Radar)`

- `Execution Output (Sentry)`

- `Verification Evidence`

- `Circuit Breaker Evidence`

- `Prototype Evidence` (若有交互路径)

- `ADR Draft/Entry` (若触碰 Solid-Strict)

#### 7.2.1 工件命名与串联规范

```text
INTENT-XXX          : 一轮需求的主编号
INTENT-XXX-S1/S2... : Pizza 切片编号
ADR-###             : 架构决策编号
```

**串联规则**:

1. 任意 Execution Output 必须带 `Progress_Link.Parent_Task_Ref` 指向上游 Planning Output / Slice。

2. 任意 Evidence Block 必须能反推：做了哪个 Task、读了哪些 Pack、改了哪些文件、跑了哪些验证。

3. 任意触碰 Solid-Strict 的动作，必须在工件中出现 `Approval_Hash` 与 `ADR_Entry`（缺一即违规）。

#### 7.2.2 IDE 中的“工件落地”建议

- 在 IDE 里固定一个 `Artifacts` 面板/目录视角：每轮把关键工件复制进去（或导出为 Markdown）。

- 若团队不想引入新系统，最低限度可把工件落到 `docs/`（例如 `docs/prototypes/`、`docs/adr/`），并在 5.4 归档时记录引用。

---

### <a name="7-3"></a>7.3 终端、浏览器与代码生成器的协同作战

#### 7.3.0 三件套分工

- **浏览器**: 查规约/查 ADR/查第三方文档；确认契约与边界（Planning）。

- **代码生成器**: 产出 Liquid 资产（实现/测试/脚手架），但必须受 Pack 与 Patch-First 约束（Execution）。

- **终端**: 产出证据（Run/Scan/Format/Lint/Report），并把摘要写回 Evidence Block（Audit）。

#### 7.3.1 Evidence 驱动的终端 SOP

### 🧪 Terminal Evidence SOP

1) Diff: `git diff` / IDE diff preview
2) Format/Lint: `FORMAT_RUNNER` / `LINT_FIX_RUNNER`
3) Run: `TEST_RUNNER`
4) Scan: `SCAN_RUNNER`
5) Report: `REPORT_PATH`
6) Evidence: 把摘要写入 Evidence Block（禁止只说“已通过”）
7) Error Echo (If Fail): 若终端出现失败/报错，AI 必须先在 Evidence 中**原文摘录**关键报错行（含错误类型/文件/行号/提示），再提出修复方案；严禁只说“发现错误已修复”而不展示错误原文。

#### 7.3.2 浏览器使用的“证据化”原则

- 任何来自浏览器的关键结论（例如：HTTP 状态码语义、第三方 API 约束、合规要求）必须回写到 Planning Output 的 `Constraints/Risk`。

- 若结论会影响架构决策，必须写入 ADR（至少 Draft），避免下轮对话丢失。

- 外部代码片段/实践（StackOverflow/Blog 等）必须经过 `SPEC` 与 Pack-0 过滤：不引入项目禁用依赖、不使用过时 API/写法；如无法确认，先当作风险项写入 Planning 并请求指挥官确认。

#### 7.3.3 代码生成器的安全阈值

- 生成器只负责 Liquid 资产；触碰 `Solid-Strict` 前必须验证 `Approval_Hash_Check` 与 `ADR_Entry`。

- 当生成器输出“建议改动范围很大”时，立即切换到 Pizza：先骨架、再 stub、再 muscle。

> 💡 **提示**
> **把 IDE 变成闭环引擎**
> - Planning 时把“入口文件/关键符号/Pack 白名单”写死。
> - Execution 时只做一个 Task，输出 Diff Snapshot。
> - Audit 时把终端输出压缩成 Evidence Block。
> - Archiving 时把工件链接归档，下一轮从 Pack-0 重启。

---

<a name="chapter-8"></a>
## 第八章：自定义工作流设计 (Workflow Design) —— Prompt as Code，过程可复用

> **写在前面**
> 一次成功的 AI 协作，靠的不是“灵感 Prompt”，而是可复制的流程：Pack 怎么选、任务怎么切、证据怎么出、遇到异常怎么熔断。
> 当你把流程写成文件，团队就能复用；当你把动作写成库，协作就能规模化。

> 🚨 **重要**
> **本章总契约 (Workflow Contract)**
> 1. **工作流必须服从 Ch5**: 工作流只是把四阶段闭环固化成模板，不能绕过 Evidence/熔断/资产分级。
> 2. **最小可执行**: 每个工作流都要能产出明确的 `Output`（Planning/Execution/Evidence 等），否则视为“口号”。
> 3. **可审计**: 工作流执行结果必须能落到 `Artifacts`，且可被追溯到输入/上下文/变更。
> 4. **安全优先**: 禁止把密钥、线上链接、敏感数据写入工作流文件；任何外部片段必须经 `SPEC` 过滤。

---

### <a name="8-1"></a>8.1 Prompt as Code：工作流文件的解剖

#### 8.1.0 为什么要把 Prompt 写成“工作流文件”

1. **降噪**: 让每轮对话只填变量，不重复背诵规约。

2. **固化证据链**: 让 `Context_Log/Diff/Run/Scan` 变成必填项，而不是“看心情”。

3. **统一口径**: 让团队对“什么叫完成/什么叫可合并”有同一份机器可读的定义。

#### 8.1.1 工作流文件的资产等级与放置

- **建议物理路径**: `docs/workflows/`（便于审计与检索）。

- **资产等级**: 工作流文件视为 `Solid-Regulated`（可演进，但变更必须记录 Evidence）。

#### 8.1.2 最小工作流模板 (YAML)

```yaml
id: WF-001-pizza-slice
version: 1.0
status: Active  # Draft/Active/Deprecated
owner: Team
purpose: "按 Pizza 切片推进一个任务，并输出可合并证据"

inputs:
  intent_id: "INTENT-XXX"
  slice_id: "INTENT-XXX-S1"
  task: "一句话描述当前 Task"

context:
  pack_0:

    - docs/00_【总纲】Sentinel-K_开发规约手册.md

    - docs/SPEC.md
  pack_1:

    - docs/LANDSCAPE.md
  pack_2:

    - "(Only if needed) relevant modules/files"

constraints:
  patch_first: true
  one_task_only: true
  solid_strict_requires:

    - approval_hash

    - adr_entry
  no_full_repo_read: true

steps:

    - name: Plan
    output: Planning_Output
    rules:

      - "Only-Plan"

    - name: Execute
    output: Execution_Output
    rules:

      - "One-Task"

      - "Patch-First"

    - name: Verify
    output: Verification_Evidence
    rules:

      - "Terminal Evidence SOP (7.3.1)"

    - name: Archive
    output: Archiving_Output

stop_rules:

    - "Trigger Circuit Breaker (5.5)"

artifacts:

    - Planning_Output

    - Execution_Output

    - Verification_Evidence

    - Circuit_Breaker_Evidence
```

> 💡 **提示**
> **模板使用法**
> - 指挥官只需填 `inputs`（intent_id/slice_id/task）与 `context.pack_*` 的最小集合。
> - 执行官必须按 `steps` 顺序输出对应工件，禁止跳步。
> - **IDE 兼容性**: 为兼容 Cursor/Antigravity 的 Slash Command 索引，建议将 YAML 内容嵌入到 `.md` 文件的代码块中，并配合自然语言说明（目的/输入/输出/停止条件）。

#### 8.1.3 工作流变更的 DoR/DoD

- **DoR**: 变更目的明确；说明影响哪些流程/证据键名；不降低安全门槛。

- **DoD**: 至少用一个真实任务演练一轮，产出 Evidence Block；并在 5.4 归档中记录“工作流版本号”。

---

### <a name="8-2"></a>8.2 构建团队专属的“动作库”

#### 8.2.0 动作库的定位

动作库不是“命令清单”，而是把高频动作包装成可复用的“原子操作”，并绑定证据输出。

**动作库与工作流的关系**:

- 工作流 = 编排（Plan/Execute/Verify/Archive）。

- 动作库 = 原子动作（Save/Diff/Restore/Run/Scan/Format 等）。

#### 8.2.1 动作定义模板 (Action Spec)

```yaml
id: ACT-010-run-tests
name: Run Tests
scope: Liquid-only
intent: "运行测试并输出可复核摘要"

command:

    - TEST_RUNNER

evidence:
  required:

    - Run_Result

    - Report_Path
  echo_on_fail:

    - "原文摘录关键报错行"  # 对齐 7.3.1 Error Echo

safety:
  secrets: "never print"
  writes: false
  touches_solid_strict: false
```

#### 8.2.2 建议内置的动作清单 (Minimal Set)

    Action ID | 名称 | 作用 | 证据输出

| :-------- | :-------------- | :-------------- | :----------------------- |
| ACT-001 | Save | 存档现场（WIP） | Commit/Hash |
| ACT-002 | Diff | 输出 Diff 预览 | Diff Snapshot |
| ACT-003 | Restore | 精准回滚文件 | Restore Log |
| ACT-010 | Run Tests | 运行测试 | Run Result + Report |
| ACT-011 | Scan | 静态扫描 | Scan Result + Ruleset |
| ACT-012 | Format/Lint Fix | 自动修复格式 | Format/Lint Summary |
| ACT-020 | Evidence Block | 汇总证据块 | Evidence Block |
| ACT-030 | Circuit Break | 熔断与止损 | Circuit Breaker Evidence |

> 🛑 **注意**
> **动作库的安全边界**
> - 任意会修改 `Solid-Strict` 的动作必须要求 `Approval_Hash`，并显式声明将产生 `ADR_Entry`。
> - 任意会联网获取外部片段的动作，必须经过 `SPEC` 过滤与风险标注。

---

### <a name="8-3"></a>8.3 工作流自举 (Bootstrapping) 与预置库 (Standard Library)

#### 8.3.0 为什么需要自举

新项目第一天没有任何工作流文件时，团队会回到“口头约定 + 临场发挥”，导致 Pack/Evidence/熔断口径漂移。

#### 8.3.1 推荐的预置工作流清单 (官方标准库)

> **落点建议**:
> - `docs/workflows/` 保存“规范本体”（便于审计）。
> - `.agent/workflows/` 保存“IDE 可索引的入口”（便于 Slash Command/快捷调用）。
> - 两者内容可一致：以 Markdown 为载体，内部包含 `yaml` 代码块。

**建议文件名**:

1. `docs/workflows/WF-000-init.md`

2. `docs/workflows/WF-001-pizza-slice.md`

3. `docs/workflows/WF-002-planning-radar.md`

4. `docs/workflows/WF-003-audit-quality-gate.md`

5. `docs/workflows/WF-004-circuit-breaker.md`

6. `docs/workflows/WF-005-prototype-rehearsal.md` (若项目有前端/交互路径)

#### 8.3.2 WF-000-init (Bootstrap) 最小模板

# WF-000-init: Sentinel-K Workflow Bootstrap

## Purpose
在空项目中初始化 Sentinel-K 工作流与动作库的最小集合。

## Outputs

- `docs/workflows/` 标准库文件（WF-001..）

- (Optional) `.agent/workflows/` 镜像入口

## Steps
1) 创建目录: `docs/workflows/`（以及可选 `.agent/workflows/`）
2) 生成 WF-001..WF-005 的 Markdown 文件（每个文件包含 YAML code block）
3) 在 `docs/INDEX.md` 或等效索引里登记（若项目已有索引页）
4) 用一个真实任务演练 WF-001，产出 Evidence Block 并归档

## Guardrails

- 不写入任何密钥/线上地址

- YAML 内容必须引用 Ch5 的 Evidence/熔断门槛

#### 8.3.3 第一天怎么用 (Day-1 Quickstart)

1. 执行 `WF-000-init`，生成标准库。

2. 新需求进入时，默认使用 `WF-002-planning-radar` 输出 Planning 工件。

3. 进入实现时，按规模选择 `WF-001-pizza-slice`（小步原子化）。

4. 交付前必须跑 `WF-003-audit-quality-gate` 出 Evidence。

5. 出现异常则切换 `WF-004-circuit-breaker` 留证并止损。

---

<a name="chapter-9"></a>
## 第九章：哨兵拦截与错误恢复 —— 先止血，再复盘，再进化 🚑

> **写在前面**
> AI 协作里，“出错”不可怕，“失控”才可怕。
> 本章交付一套可复用的救火 SOP：当信心不足/测试红灯/线上告警出现时，如何第一时间止损、快速定位、最小修复，并把经验写回资产（SPEC/ADR/Workflows）。

> 🚨 **重要**
> **本章总契约 (Recovery Contract)**
> 1. **先止血**: 任何错误恢复必须先执行“保现场 + 控范围”，否则你会在修 Bug 的过程中制造更大的熵增。
> 2. **先证据后结论**: 故障分析必须先输出 `Error Echo`（7.3.1）与可复核的 `Run/Scan/Diff`，再给出修复建议。
> 3. **最小修改**: 优先做“最小可逆修复”；当改动范围扩散时，立即回到 Ch5/Ch2 触发 Pizza 拆分。
> 4. **修复必须留下免疫力**: 每次修复至少补 1 条回归测试或对比证据（Golden Master/Diff Test），否则下次必复发。
> 5. **把事故写回资产**: 需要改动规则/架构/契约时，必须写入 `SPEC#...` 或 `ADR-[ID]` 并在归档记录里引用。

---

### <a name="9-1"></a>9.1 熔断机制：当信心评分低于 80 分 🔌

本节处理的是“开发过程失控”而不是“代码错误”。当执行官给出的 **Confidence Score < 80**（或虽 >= 80 但任一核心项触发 1.3 的 Veto 条款）时，禁止进入 Implementation/Apply 阶段，必须先做熔断与降噪。

#### 9.1.1 触发条件 (Triggers)

满足任一项即熔断（与 5.5 兼容，可叠加）：

1. **Confidence < 80**，且缺口来自“上下文覆盖/约束复述/风险识别”任一项。

2. **证据不可复核**: 只能口头描述，没有 `Context_Log` 或引用了未在 `Context_Log` 出现的文件/符号。

3. **范围漂移**: 变更范围超过 5.1 `Scope_Freeze` 且无法收敛。

4. **触碰 Solid-Strict 无授权**: 未提供 `Approval_Hash` / `ADR_Entry`。

#### 9.1.2 处置 SOP (Low-Confidence Recovery)

1. **Freeze (冻结)**: 本轮只允许输出 `Planning Output` 或“需要人类补齐的信息清单”，禁止写实现代码。

2. **Pack Repair (补上下文)**: 只补“缺口相关”的 Pack（按 1.1.3 Pack-0/1/2），禁止全库扫。

3. **Scope Reduce (缩范围)**: 将目标拆成 1 个可验证的 Task；若仍过大，启动 Pizza（Ch2）。

4. **Proof First (先证明)**: 用 `Test-First` 或最小脚本先构造可复现失败（红灯），把问题锚定到具体符号/输入集。

#### 9.1.3 熔断/降噪证据模板 (Low-Confidence Evidence)

### 🔌 Low-Confidence Evidence

- **Confidence_Score**: [x/100] (原因必须对应 Evaluation Card 维度)

- **Trigger**: [9.1-1/9.1-2/5.5-...]

- **Context_Log**:

    - Pack-0: ...

    - Pack-1: ...

    - Pack-2: ...

- **Unknowns (Blocking)**:

    - U1: [缺的入口文件/契约/规则/运行命令]

    - U2: ...

- **Scope_Reduction**:

    - Before: [原目标]

    - After:  [缩减后的单一 Task / Slice]

- **Next_Action**:

    - Option A (Recommended): [补齐哪个上下文/哪个测试/哪个原型]

    - Option B: ...

    - Option C: ...

---

### <a name="9-2"></a>9.2 救火指南：报错堆栈分析与极速维护 🧯

本节处理“已经有明确报错/告警”的情况。目标是：**一分钟止血、十分钟定位、半小时最小修复**（时间仅为心智模型，实际按风险调整）。

#### 9.2.1 救火四步法 (SOP)

1. **Save the Scene (保现场)**:

   - IDE 场景：先生成 `Diff Snapshot`；必要时做一次 `WIP` 提交（对齐附录 F 的 `Save`）。

   - 原则：先能回到“最近一次绿灯”，再开始救火。

2. **Error Echo (原文摘录)**:

   - 必须摘录关键错误行：错误类型、文件/类/行号、最内层 cause、以及触发命令。

   - 禁止只说“修复了/已通过”。

3. **Triage (分类定位)**:

   - 编译/构建失败、单测失败、集成失败、运行时异常、数据/权限/契约错误。

   - 每类只做一件事：把失败收敛到一个最小可复现入口（MRE）。

> 💡 **提示**
> **MRE 的强制红灯 (Red Test First)**
> 在动手修复前，必须先构造一个“必然失败”的测试用例或最小脚本（Red Test）把问题钉死。
> 若无法构造 Red Test，说明你还没有真正定位到问题（高概率 Lucky Fix），此时 **严禁改代码**：回到 Triage 继续收敛入口/补上下文/缩范围。

4. **Small Fix + Immunize (小修复 + 免疫)**:

   - 修复必须尽量小（优先改 Liquid 资产；若触碰 Solid，按 5.3 矩阵补齐 `Asset_Update/ADR_Entry`）。

   - 至少补 1 条回归测试/对比证据，证明问题不会回归。

#### 9.2.2 堆栈分析的“最小定位表”

```text
Step-1: Top Error Type     -> (Compilation/Test/Runtime/HTTP/DB)
Step-2: Failing Entry      -> (TestClass#method / endpoint / job id)
Step-3: First Project Frame-> (找到第一个属于本项目包名的 stack frame)
Step-4: Root Cause Guess   -> (列 1-3 条可验证假设)
Step-5: One Change Verify  -> (一次只验证一个假设)
```

#### 9.2.3 救火证据模板 (Firefight Evidence)

### 🧯 Firefight Evidence

- **Incident**:

    - Symptom: [用户/监控看到什么]

    - Severity: [S1/S2/S3] (建议: S1=线上不可用/数据风险)

    - Start_Time: [timestamp]

- **Context_Log**: [Pack 与关键文件]

- **Last_Green_Ref**: [commit/build/evidence]

- **Error_Echo**:

    - Command: `...`

    - Snippet:
    ```
    <原文 10-30 行关键报错>
    ```

- **Triage**:

    - Type: [Compilation/Test/Runtime/...]

    - Failing_Entry: ...

    - First_Project_Frame: ...

- **Hypotheses**:

    - H1: ... (How to verify)

    - H2: ...

- **Fix**:

    - Diff: [changed files + key symbols]

    - Risk: [本次修复可能破坏的边界]

- **Run/Scan**:

    - Run: [TEST_RUNNER + 摘要]

    - Scan: [SCAN_RUNNER + 摘要]

- **Immunization**:

    - New_Test: [test name] (covers: ...)

    - Or Comparison: [Golden Master/Diff Test] (dataset: ...)

- **Follow_Up**:

    - [需要写回 SPEC/ADR/Workflow 的项]

> 🛑 **注意**
> **救火红线**
> - 不允许为了“绿灯”修改既有核心断言（Solid 里的核心测试套件）。
> - 不允许在不理解原因时扩大改动范围；扩散即回到 Pizza。
> - 不允许在日志/报错摘录里泄露密钥/Token/用户隐私；必要时先脱敏再贴。

---

### <a name="9-3"></a>9.3 Git 后悔药：版本回滚与决策审计 🧷

Git 不是“撤销键”，而是**止损与可审计性的工具**。本节目标：在不同状态下选用最安全的后悔药，并把回滚与决策审计串起来，避免“回滚了但不知道为什么”。

#### 9.3.1 回滚决策树 (最常见 4 种状态)

1. **未提交 (Working Tree Dirty)**:

   - 推荐：`git diff` 先看范围；用 `git restore -p` 精准回滚；必要时先 `WIP` 提交保现场。

2. **已提交未推送 (Local Commits Only)**:

   - 推荐：创建新提交修复/回滚，或在确保不丢历史的前提下做本地整理；对外共享前必须再跑一次 Evidence。

3. **已推送到共享分支 (Remote Shared)**:

   - 推荐：使用 `git revert <sha>` 生成“反向提交”回滚（保留历史，审计友好）。

4. **已合并到主干/已发布 (Main/Release)**:

   - 推荐：`revert` + 打 tag 标记“事故版本/回滚版本”；并产出 Postmortem/ADR 更新（见模板）。

> 🛑 **注意**
> **禁止项（默认）**
> - 在共享分支上使用破坏历史的回滚（例如强推/重写历史）属于 `Solid-Strict` 级操作：必须有指挥官明确授权与 `ADR_Entry`。

#### 9.3.2 回滚计划模板 (Rollback Plan)

### 🧷 Rollback Plan

- **Reason**: [为什么要回滚：风险/故障/数据不一致]

- **Target_State**:

    - Last_Green_Ref: [commit/tag/build]

    - Rollback_Method: [revert/restore/cherry-pick]

- **Scope**:

    - Affected Modules: ...

    - Data Impact: [None/Read-only/Write-risk]

- **Steps**:
  1) Save Scene (WIP/Tag)
  2) Apply Rollback
  3) Run/Scan (Base Evidence)
  4) Smoke/Canary (if prod)

- **Verification Evidence**:

    - Run: ...

    - Scan: ...

    - Diff: ...

- **Decision Audit**:

    - ADR_Entry: [ADR-??? or Draft]

    - SPEC Update: [SPEC#??? or NO CHANGE]

    - Incident Log: [where recorded]

#### 9.3.3 复盘与写回资产 (Postmortem / ADR Entry)

每一次“救火/回滚”至少写回一个可检索的结论：

1. **规则类问题**（例如日志脱敏、异常码口径、测试欺诈）：写入 `SPEC#...`。

2. **架构/契约类问题**（例如事务边界、接口语义、迁移策略）：写入 `ADR-[ID]`。

3. **流程类问题**（例如缺少 Error Echo、缺少回归测试）：写入 `docs/workflows/WF-004-circuit-breaker.md` 或动作库条目。

---

<a name="chapter-10"></a>
## 第十章：实战案例集锦 (Case Studies) —— 把规约跑成肌肉记忆 ⚔️

> **写在前面**
> 规约不是背诵题，只有在真实任务里跑通“Planning->Execution->Audit->Archiving”，才会变成团队的肌肉记忆。
> 本章提供两类高频战场的范例：复杂编排引擎的攻坚（高风险、强约束），以及从 0 到 1 的 MVP（高不确定、强节奏）。

> 🚨 **重要**
> **本章总契约 (Case Study Contract)**
> 1. **案例不是故事**: 必须能还原为 Ch5 的四阶段闭环与 Evidence 键名（Context_Log/Diff/Run/Scan/...）。
> 2. **案例必须可复用**: 每个案例都要给出“可复制的模板/清单”，而不仅是复盘叙述。
> 3. **案例必须可审计**: 明确哪些是 Solid / Liquid，哪些地方触发了 ADR。
> 4. **案例必须可止损**: 至少包含一次“异常/熔断/救火”的演练点（哪怕是模拟）。

---

### 10.0 案例记录模板 (团队可直接复制)

## Case: [CASE-ID] - [Title]

- **Intent**: [INTENT-ID]

- **Scenario**: [一句话描述用户路径/业务目标]

- **Risk Level**: [High/Medium/Low]

### Planning (Radar)

- **Context_Log**: Pack-0/1/2

- **Scope_Freeze**: [In/Out]

- **Task_List / Pizza_Info**: ...

- **Solid_Touch_Declaration**: ...

### Execution (Sentry)

- **Slices**:

    - S1: ... (Diff Snapshot)

    - S2: ...

### Audit (Quality Gate)

- **Verification Evidence**: Run + Scan + Diff (+ Asset_Update/ADR_Entry if needed)

### Archiving (Reset)

- **Session_Summary**: ...

- **Asset_Update**: LANDSCAPE/SPEC/ADR (Updated or NO CHANGE)

### Firefight (Optional but recommended)

- **Error_Echo**: ...

- **MRE + Red Test**: ...

- **Fix + Immunization**: ...

**建议工作流映射（把案例写进流程）**:

```text
Planning   -> WF-002-planning-radar
Execution  -> WF-001-pizza-slice
Audit      -> WF-003-audit-quality-gate
异常/熔断  -> WF-004-circuit-breaker
原型预演   -> WF-005-prototype-rehearsal (如适用)
```

#### 10.0.1 Failure Mode 反面教材对照表（不按规约会发生什么）

| Failure Mode (不按规约)       | 典型表现                                     | 直接后果                      | 对应规约补救                                                                             |
| :---------------------------- | :------------------------------------------- | :---------------------------- | :--------------------------------------------------------------------------------------- |
| **Without Planning**          | 边写边改状态机/契约，需求边界反复漂移        | 逻辑爆炸 + 返工指数级增长     | 回到 5.1 重新 `Scope_Freeze`；必要时补 `ADR Draft`                                       |
| **Without Pizza**             | 一次提交 10-20 个文件、跨模块扩散            | Review 无法进行；回滚成本巨大 | 启动 Ch2 Pizza：Bone/Stub/Muscle 拆片，每片独立 Evidence                                 |
| **Without Patch-First**       | 直接 Apply 大改，未先 Diff 核读              | 引入隐性破坏点，难定位        | 强制 `Patch-First`；触发 5.5 熔断并 `Save Scene`                                         |
| **Without Context Whitelist** | 引用未读文件/符号，“靠脑补”修                | 方案与代码脱离项目现实        | 补 `Context_Log`；按 Pack 分级补上下文                                                   |
| **Without Red Test / MRE**    | 没有必然失败用例就开始改                     | Lucky Fix；上线/并发/边界又挂 | 9.2 强制 MRE + Red Test；一次只验证一个假设                                              |
| **Without Audit Evidence**    | 只说“已修复/已通过”，无 Test_Run/Scan_Result | 无法审计；问题复发无抓手      | 5.3 质量关卡：`Diff_Summary + Test_Run + Scan_Result`（必要时 `Asset_Update/ADR_Entry`） |
| **Without Archiving**         | 做完不写回 SPEC/ADR/Workflow                 | 经验丢失；同坑反复踩          | 5.4 归档：更新资产索引与流程库（WF/Action）                                              |

---

### <a name="10-1"></a>10.1 复杂算子编排引擎的攻坚历程 (Operator Orchestration Engine)

> **场景**: 一套“算子编排/ETL/流程引擎”需要支持 DAG 编排、重试、幂等、可观测、以及失败恢复。此类任务的典型风险：
> - 需求隐含边界多（重试语义、幂等键、失败重放、状态机）。
> - 逻辑分叉多，AI 容易“脑补”并引入不一致。
> - 一旦范围扩散，很容易触发 5.5 熔断。

#### 10.1.1 Planning：先锁定“状态机与契约”

- **推荐 Pack**: Pack-1 起步（Pack-0 + LANDSCAPE + 核心入口模块 + 现有任务/算子契约）。

- **关键决策点（建议写 ADR）**:

    - 任务状态机：`Pending/Running/Succeeded/Failed/Cancelled` 的语义与可逆性。

    - 幂等键：以 `job_id + node_id + attempt` 还是以业务 key 为准。

    - 重试策略：指数退避/最大尝试/不可重试错误清单。

**Planning Output 样例（节选）**:

### 📡 Planning Output (Radar)

- **Intent**: 构建 DAG 编排执行器（先骨架后实现）

- **Scope_Freeze**:

    - In: 编排引擎核心模块、算子接口、任务状态持久化

    - Out: UI/控制台、分布式调度（先单机）

- **Pizza_Info**:

    - Triggered: Yes

    - Slices:

    - S1 (Bone): 契约/DTO/状态机枚举

    - S2 (Stub): 假执行 + 端到端链路测试

    - S3 (Muscle): 真执行 + 重试/幂等/恢复

- **Solid_Touch_Declaration**:

    - Solid-Strict: [若触碰 migration/contract/security 则列出]

    - ADR Required: Yes (state machine + retry semantics)

#### 10.1.2 Execution：三片 Pizza 的典型打法

1. **S1 - Bone**（只定契约，不实现）:

   - 产物：接口签名、DTO、错误码枚举、状态机定义。

   - 风险：此处一旦含糊，后续会指数级返工。

2. **S2 - Stub**（先跑通链路）:

   - 产物：用 stub 算子把 DAG 跑通；先把可观测/日志/事件打通。

   - Evidence：允许 `Test_Run + Diff_Summary`，但必须标 `Merge Ready: No`（对齐 Ch2）。

3. **S3 - Muscle**（填核心语义）:

   - 产物：重试、幂等、失败恢复；补齐回归测试与破坏性证明（Reverse_Proof）。

   - Evidence：必须达成 `Diff_Summary + Test_Run + Scan_Result`，并在需要时补 `ADR_Entry`。

#### 10.1.3 Audit：最容易漏的 6 个验收点

1. **幂等是否真的幂等**（重复执行同一个节点不会产生双写）。

2. **重试是否可控**（不可重试错误不进入重试；重试次数可配置）。

3. **失败恢复是否可复现**（MRE + Red Test 能稳定失败；修复后稳定通过）。

4. **状态机是否单向一致**（禁止出现“成功后又失败”的非法跳转）。

5. **日志与错误码是否可追溯**（Error Echo 信息足够定位）。

6. **范围是否收敛**（若跨模块扩散，回到 5.1 重新冻结）。

#### 10.1.4 Firefight（演练）：一次典型的“假修复”拦截

> 现象：某节点执行偶发失败，重试后成功，但最终结果出现重复写入。

- **MRE**: 构造一个“同一 job 重放两次”的用例。

- **Red Test**: 先写测试断言“只写一次”；在修复前应必然失败（Red）。

- **Fix**: 引入幂等键校验（或写前查重）并确保在事务边界内。

- **Immunization**: 增加一个破坏性证明（Reverse_Proof）：把幂等判断短路，测试应立刻 Red。

---

### <a name="10-2"></a>10.2 从 0 到 1 的 MVP 构建经验复盘 (MVP from Scratch)

> **场景**: 需求不确定、迭代快、目标是最短时间获得真实反馈。
> MVP 的核心不是“快写代码”，而是“快锁定验收口径”，避免把不确定性转成技术债。

#### 10.2.1 MVP 的三段式策略：原型 -> 垂直切片 -> 固化资产

1. **原型先行（Ch6）**:

   - 用纯 HTML 原型把主流程/失败态/边界态演练通关。

   - 原型中的文案与错误码作为“外部契约种子”。

2. **垂直切片（Ch5 + Ch2）**:

   - 一次只交付一个端到端场景（UI/接口/数据/异常），避免横向铺开。

   - 超过阈值就 Pizza：S1 骨架、S2 stub、S3 muscle。

3. **固化资产（Solidization）**:

   - MVP 跑通后，把最易出事故的部分“提拔”为 Solid（测试套件、SPEC 条款、关键 ADR）。

#### 10.2.2 MVP 交付的最小证据包 (Minimum Evidence Bundle)

### 📦 MVP Evidence Bundle

- **Prototype Evidence**: [链接/离线包 + Scenario 覆盖]

- **Planning Output**: [Scope_Freeze + Task_List]

- **Diff_Summary**: [changed files + key symbols]

- **Test_Run**: [TEST_RUNNER + 摘要]

- **Scan_Result**: [SCAN_RUNNER + 摘要] (若无工具链，说明降级依据)

- **Risk Notes**: [最可能翻车的 1-3 点]

- **Asset_Update**: LANDSCAPE/SPEC/ADR (Updated or NO CHANGE)

#### 10.2.3 复盘要点：MVP 最常见的 5 个坑

1. **只做主流程**：没做失败态/边界态，上线后用户帮你补测试。

2. **没有 Scope Freeze**：每次迭代都“顺手重构”，最终失控。

3. **没有 Red Test**：出现 Lucky Fix，问题反复。

4. **把固化资产当 Liquid**：随手改契约/迁移/鉴权，导致不可回溯。

5. **不写回资产**：同样的坑在下轮对话/下个成员身上复发。

---

<a name="chapter-11"></a>
## 第十一章：遗留系统与团队协作 —— 在大泥球与多人并发中保持证据链 🤝

> **写在前面**
> 真实世界不是绿地项目：依赖网状、测试薄弱、多人并发改同一份资产。
> 本章给出两套“压力场景”的落地补丁：**Legacy 接入 SOP** 与 **团队并发治理**。

---

### 11.1 遗留系统接入 SOP (Legacy Onboarding)

遗留系统接入 Sentinel-K 的目标不是“一夜重构”，而是把它逐步纳入 **可复核证据链**。

#### 11.1.1 三步渐进式接入

1. **Baseline First（先能跑）**:

   - 固定 `TEST_RUNNER / SCAN_RUNNER / REPORT_PATH` 的真实映射（写入 `docs/INDEX.md` 或 `SPEC`）。

   - 产出一次“空变更基线证据”：证明你知道怎么跑出报告。

2. **Safety Net（先有网）**:

   - 为最脆弱的边界补一层“表征测试 (Characterization Tests)”或 Golden Master 快照（对齐 Ch2/Ch9）。

   - 目标不是覆盖率，而是把“最常炸的路径”变成可复现的 Red/Green。

3. **Solidization（再提拔固化资产）**:

   - 将 **契约/迁移/鉴权/核心测试套件/关键配置** 标为 `Solid-Strict`。

   - 将 **核心领域模型/关键策略** 标为 `Solid-Regulated`。

   - 其余默认 `Liquid`，允许 AI 高速迭代。

> 💡 **提示**
> **遗留系统最小胜利**: 不是“重构成功”，而是“任何改动都能提供 Diff+Run(或替代)+证据来源”。

---

### 11.2 Legacy 模式的 Pack 策略与“上下文探针”

Pack 在遗留系统里容易失效的根因，是“依赖无法被直觉穷举”。因此要引入 **S0 探针片**。

#### 11.2.1 S0：Context Probe Slice（强制前置）

- **目的**: 获取最小上下文白名单（入口/影响锥/关键符号/可运行回归）。

- **DoD**: 产出 `Legacy_Probe` + 能跑通的 `Run Baseline` 证据（对齐 3.2.4 模板）。

#### 11.2.2 Legacy Pack 组合建议

- **Pack-0**: `总纲` + `SPEC`（常驻）。

- **Pack-1**: `LANDSCAPE`（若无则先补最小骨架：入口点 + 模块边界 + ADR Index）。

- **Pack-2**: 只加载“影响锥”内的相关文件（由 `Legacy_Probe` 产出白名单）。

- **Ext**: 把“隐式依赖入口”显式列入：`application.yml`、migration、CI 配置、环境变量样例。

> 🛑 **注意**
> **遗留红线**: 未做探针就直接让 AI 写大范围实现，通常等价于“凭空修泥球”。先探针、再 Pizza。

---

### 11.3 证据可信度：见证者 (Witness) 与不可伪造证据

LLM 的风险不止“写错代码”，还包括“写出看似可信的假证据”。因此 Evidence 必须可被第三方复核。

#### 11.3.1 Witness 等级（从弱到强）

1. **IDE 见证**: 指挥官直接看到 IDE Terminal/Test Runner 的原始输出（或截图/录屏）。

2. **报告文件见证**: 通过 `REPORT_PATH` 访问本地生成的 HTML/XML 报告。

3. **CI 见证（推荐）**: CI 构建号 + 产物链接（JUnit/覆盖率/扫描报告），并能在 PR 上复核。

#### 11.3.2 “证据捕获插件/流水线自动抓取”概念 (建议)

为彻底修补 Trust Gap，建议团队引入 **Evidence Capture** 机制，把 Evidence 的生成权从 AI 手里收回给机器：

- **IDE 插件**: 一键导出本次运行的 Terminal 原始日志 + 测试报告路径 + git diff 摘要，生成 `evidence.json`/`evidence.md`。

- **CI Job**: 在 PR 上强制生成并上传工件（Run/Scan/Reports），并把链接回写到 Evidence Block。

> 🚨 **重要**
> **规约落地口径**: 没有 `Evidence_Source + Artifact_Ref + Raw_Excerpt` 的“通过”，一律视为未通过。

---

### 11.4 反向测试加固：测试锁定与防欺诈

Reverse Testing 的目标是“合理红灯”，但必须同时防御“改测试配合业务”的漏洞。

#### 11.4.1 双提交/双阶段建议（把欺诈空间变小）

1. **提交 A（建立监控）**: 只引入/完善测试，让它从 Red->Green（业务实现补齐后），此时确定测试的断言口径。

2. **提交 B（Destructive Proof，不改测试）**:

   - 在本地做“破坏 -> 红灯 -> 恢复 -> 绿灯”闭环。

   - Evidence 必须包含 `Test_Lock`（测试文件列表 + Diff Guard 结果）。

#### 11.4.2 审计要点

- 破坏性证明时，**测试文件 Diff 必须为 0**。

- 破坏动作不得进入最终 Diff（对齐 2.3.3 Recover）。

- 若发现测试被放松断言/删除关键断言：按 1.6 / 5.5 视为“测试欺诈”，立即熔断。

---

### 11.5 多人并发：ADR 编号、资产锁与分支策略

Sentinel-K 默认是单指挥官工作流；团队并发需要额外的“分布式秩序”。

#### 11.5.1 分支与任务单位

- **分支建议**: 以 Intent 为单位建分支：`intent/INTENT-XXX`；Pizza 切片以 commit/PR 串联。

- **合并前提**: 每个可合并切片必须独立满足 `Base Evidence`（对齐 Ch2）。

#### 11.5.2 ADR 编号冲突的治理

- **推荐**: ADR ID 由“中心化流程”分配（CI/脚本/仓库规则），避免两个分支同时抢号。

- **轻量方案（本手册默认）**:

    - ADR ID 使用时间序列：`ADR-YYYYMMDD-HHMM`（例如 `ADR-20260215-0930`），文件命名为 `docs/adr/ADR-YYYYMMDD-HHMM-[Title].md`。

    - `03_决策日志 (ADR).md` 只做索引表；索引按时间倒序展示即可。发生冲突时，仅需在合并阶段解决索引行冲突。

    - **引用口径**: 代码/文档中的引用统一使用 `ADR-YYYYMMDD-HHMM`（不依赖文件名 Title，避免重命名导致断链）。

#### 11.5.3 Solid 资产的“软锁”机制（团队最小可用）

当多人同时改同一份 Solid（契约/迁移/鉴权/核心测试）时，建议引入可审计的锁声明：

### 🔒 Solid Lock Manifest (示例)

| - Asset: `api/contracts/` | Owner: @alice | Branch: intent/INTENT-120 | Expires: 2026-02-20 |

| - Asset: `db/migration/` | Owner: @bob | Branch: intent/INTENT-121 | Expires: 2026-02-18 |

- **规则**: 触碰 Solid-Strict 前先登记锁；超期必须续约或释放。

- **审计**: Evidence 的 `Asset_Update` 中回扣锁信息（Owner/Branch/有效期）。

> 📝 **备注**
> **更强方案**（可选）: CODEOWNERS/强制评审 + CI 阻断 Solid-Strict 无 ADR 的变更 + 自动检查 Lock Manifest 冲突。

---

## 📖 核心术语一览 (Sentinel-K Glossary)

在你开始深度阅读后续章节前，建议先通过下表对本规约中的“黑话”建立统一共识：

| 术语                        | 定义                                                               | 形象比喻             |
| :-------------------------- | :----------------------------------------------------------------- | :------------------- |
| **Intent (意图)**           | 开发者希望系统达到的最终状态，而不是具体的代码实现。               | 目的地坐标           |
| **Pizza Slicing (切片)**    | 将一个复杂伪意图拆解为 AI 一次性能 100% 正确执行呈现的原子任务。   | 把大象装进冰箱分几步 |
| **Evidence (证据)**         | AI 提交代码的同时，必须出具的自动化测试报告或运行时日志。          | 投名状 / 完工证明    |
| **Landscape (全景)**        | 描述项目顶层架构、技术栈和业务域的静态文档，是 AI 的长期记忆。     | 城市地图             |
| **ADR (决策日志)**          | 记录为什么选择 A 而不是 B 的决策过程，防止 AI 在重构时反复横跳。   | 防杠指南 / 历史档案  |
| **Solid Asset (固态资产)**  | 系统中极硬、极稳、严禁 AI 随意重写核心逻辑的部分（如 DB Schema）。 | 钢筋混凝土承重墙     |
| **Liquid Asset (液态资产)** | 易变的、低风险的逻辑部分（如 UI 样式、简单的逻辑胶水）。           | 墙面壁纸 / 装饰挂件  |

---

## 🙋 跑路前必看：高频硬核解答 (FAQ)

光看理论总觉得不踏实？这几个问题肯定已经在你脑袋里转悠半天了。不用猜，我直接回答你：

### Q1：这套规约必须配合付费版 Cursor (Pro) 才能用吗？

**A1**：**完全不需要。** 这套规约的核心是“切薄片 (Pizza Slicing)”和“立契约 (Solid Asset)”，而不是拼模型的算力。你就算用免费版的 Windsurf、甚至是在网页版 ChatGPT 甚至 DeepSeek 里通过复制粘贴来肉身互动，只要严格遵照“先要计划、再抓证据”的纪律，效果一样吊打那些买着 20 刀订阅却让 AI 满文件乱拉屎的人。当然，有本地 IDE 插件的自动读取会更爽。

### Q2：这套方法看起来很底层，只能用来写 Java 这种重型后端工程吗？

**A2**：**大错特错。** 任何编程语言写出来的系统，本质上都是信息结构的组合。你用 Next.js 写全栈、用 Python 写爬虫、用 Go 写微服务，难道就没有“基础配置层”和“液态视图层”的区别了？只要是软件工程，就一定有**极硬资产**和**液态资产**的划分。本手册教的是“战术思想”，不是某门语言的语法糖。

### Q3：说实话，这流程加了这么多“申请、审查、出具证据”，会不会严重拖慢我的开发速度？

**A3**：**前期一定会，因为你在还技术债；后期绝对起飞。** 
如果你所追求的“快”，是指“10秒钟写出500行代码，然后花一整个下午在那找这 500 行代码到底把哪个类给覆盖掉了”的这种“快”，那 Sentinel-K 确实会拖慢你敲字的速度。
Sentinel-K 的代价是每次对话前多花 1 分钟敲定意图，换来的是**零返工、零回滚、绝对的安全感**。你想要哪种“快”？

### Q4：我想在团队推行，但我同事觉得这是“脱裤子放屁”，死活非要自己手撸代码怎么办？

**A4**：**不用管他，随他去。** 
真正让这套体系发挥威力的，不是在 IDE 里逼着同事怎么用 AI，而是**落地那几个 Solid-Strict 锁和 ADR 决策库**。只要你守住了核心资产的高压红线（动核心模块必须出审计日志），外围那些液态代码（Liquid）他爱怎么手撸就怎么手撸。当他连续几天被复杂的业务逻辑改得头昏脑胀，而你喝着咖啡看着 AI 跑完了单元测试然后轻松点下 `Merge` 时，他自然会过来求你把 `.cursorrules` 文件拷给他的。

### Q5：我的项目是一个五年历史的“超级大屎山”，根本没有测试覆盖，我也能用这套方法吗？

**A5**：**不仅能用，而且这是屎山维保的唯一出路。**
在没有任何测试的遗留系统里让 AI 自由发挥，等于在火药库里点烟。对于屎山，你的第一步“需求雷达”扫描出的第一份 ADR，必须是**“建立受影响模块的保护性契约”**。在切披萨的 S1 阶段，强迫 AI 先给你补齐针对这个老方法的单元测试（无论多丑陋），跑通断言（哪怕断言的是一个 Bug 行为）。有了这个丑陋的“锚点”，再让它去改 S2 业务逻辑。

### Q6：AI 常常在写 S2（肌肉切片）的时候，一激动把 S1（骨架切片）的接口签名又给改了，怎么防？

**A6**：**这叫“越界破坏”，说明你的 Evidence 指令下得不够狠。**
这就需要在 Prompt 里加强纪律审查：“你的修改被严格限制在 `XxxServiceImpl` 内部，**严禁修改** `XxxService` 的接口契约。输出的 Evidence 必须显式声明你没有改动接口。”
如果它还是改了，立刻熔断：“你违反了契约，撤销上述代码，重新生成。”两次警告不听，开新的对话窗口。

### Q7：如果我觉得切片太麻烦，遇到一些极小的需求（比如改个文案、加个字段），还需要“先雷达再切片”吗？

**A7**：**你得有基于“资产定级”的判断力。**
复习第四章的“资产分级体系”。如果是改一个前台文案（Liquid 液态资产），直接一句话让 AI 去搞，不用走 ADR 也不用切片；但如果是往数据库表里加个枚举字段（Solid-Strict 极硬资产），哪怕只改一行代码，也**必须**雷达扫描 -> 出具 ADR -> 修改迁移脚本。偷懒的代价往往是隐性灾难。

### Q8：我的上下文窗口（Context Window）满了，AI 开始胡言乱语或者忘记前面的设定，这时候该怎么办？

**A8**：**毫不犹豫地“物理重启”（参考 05_归档重启工作流）。**
不要试图在充满污染的烂尾楼里搞装修。把当前已经跑通的代码（Solid）用 Git 提交（Commit）。在新窗口里，丢给它最新的 `ADR` 和 `项目全景图`：“以此为基础，继续昨天的任务”。断舍离是每个指挥官必修的内功。

### Q9：我怎么知道该把任务切成几片（Pizza Slices）最合适？

**A9**：**记住“一次一验证”法则。**
如果某一切片的修改，AI 需要超过 1 次的来回反复修正才能通过测试，这就说明这片切得太厚了。下一次遇到类似的，就把它再切成两片。一个完美的切片，应该能让 AI 一次性给出一把绿灯的 Evidence（或者最多修正一次 Typo）。

### Q10：这套理念和传统的 TDD（测试驱动开发）有什么区别？

**A10**：**TDD 规范的是人脑，Sentinel-K 规范的是硅基暴政。**
TDD 让你先写测试再写实现，这在人类时代很难推行，因为太反直觉。但在 AI 时代，Sentinel-K 提倡的“反向测试法则（Reverse Testing）”变成了极其廉价的操作。其实两者本质相同：**都是用客观证据锁死行为的边界。**

### Q11：我按照要求让它生成 ADR，结果它给我写了一段废话，根本起不到“决策依据”的作用。

**A11**：**因为你没给它提供选项。**
要求生成 ADR 时，重点是要求 AI 提供“Alternatives (被否决的方案)”。你得这么问：“写一份 ADR，列出三个不同量级的实现方案，对比它们的优缺点，并陈述我为什么选择了方案 B”。没有假想敌的 ADR 就是形式主义。

### Q12：我目前没有 `docs/` 目录，也没有 `项目全景图 (Landscape)`，这活能往下接吗？

**A12**：**能，但你会很痛苦。**
你每次都要花 5 步聊天去让 AI 弄懂你们工程里怎么读配置、怎么处理异常。磨刀不误砍柴工，花半天时间，自己（或者带上大模型）强行把 `Landscape.md` 梳理出来。这份图不需要太长，但必须说明：技术栈版本、顶层架构分层、脚手架运行命令。这是它的“出厂记忆”。

### Q13：为什么我在 Cursor 的 Composer 里跑这套流，感觉有时候它不听话？

**A13**：**因为 Composer 是为了“一键全自动”设计的，它不具备断点能力。**
Composer 默认开启了“自动应用 (Auto-apply)”，它恨不得一口气把代码都写好让你点 Accept。建议在使用 Sentinel-K 进行核心逻辑重构时，尽量使用普通的 Chat 模式（或者把 Composer 当作纯文本对话使用）。你要的是“逐步审阅”，而不是“一键打包”。

### Q14：我还是有点慌，这套系统看起来对开发者的架构能力要求很高？

**A14**：**恰恰相反，它是你培养架构能力的最佳“驾校”。**
你不需要懂天书一样的架构设计模式。你只需要会两件事：1. 问 AI 打算怎么干（雷达）。2. 评判它拿出来的测试证据到底能不能跑通（门控）。在这个一问一答的监督过程中，你的大局观会在不知不觉中被培养成顶级架构师的水平。

### Q15：如果我坚持按过去那种“直接问，错了再补救”的纯聊天模式开发，最后会怎样？

**A15**：**你会陷入“智力外包”的陷阱。**
不出三个月，你对自己项目里底层的运转逻辑将一无所知；一旦出现诡异的线上生产事故，也就是 AI “撒谎”而你没拦截住导致的内存泄漏，你连怎么 Debug 都不知道，因为这些代码不是你写的。不控制 AI，你就会成为废掉的 AI 操作员。

---

## 🚀 结语：从程序员到“软件指挥官”的蜕变

我们目前正处在软件工程历史上最巨变的前夜。
大模型生成代码的能力，每个月都在以肉眼可见的速度进化。**但写出千行代码从来都不是软件工程的难点，难点在于“维护、审查与承担责任”。**

如果你把 AI 当作一个永远不会犯错的“超级雇员”，你就会被它层出不穷的幻觉拖进深渊，每天在修 Bug 中度过；
但如果你学会了使用 Sentinel-K 这样的工业级规约，**把 AI 降级为一个算力无限但必须严加看管的“代码生成引擎”**，你就能彻底解放自己的双手。

你不再是一个在 IDE 里敲击键盘的码农，而是一名端坐在监控屏幕前的**软件指挥官 (Software Commander)**。
你只需要关注架构的演进、意图的拆解（Pizza Slice）和最终证据（Evidence）的验收。

### 🎯 下一步行动建议 (Next Steps)

为了将这份规约内化为你的日常生产力，千万不要把它当作一本看完就扔的小说。请立刻采取以下行动：

1. **为你的项目建立外挂大脑**：在你的项目根目录创建 `docs/` 文件夹，手写第一版包含核心业务域的 `项目全景图 (Landscape.md)`。这是让 AI 摆脱失忆的第一步。

2. **制定你的专属指令 (System Prompt)**：将本书的精华要求转化为你所使用的 AI 工具的底层配置（见下方附录）。

3. **加载工作流引擎**：把随书附赠的 `01_启动自检.md` 扔给 AI，要求它以哨兵模式启动。看着它向你汇报第一个 Confidence Score 吧！

---

## 🎁 附录：Sentinel-K 军火库 (The Toolkit) 
光有理论是不够的，工业级规约必须能够**“零成本接入”**。
为了感谢你对本手册的阅读，我们为你准备了一个开箱即用的**「Sentinel-K 军火库压缩包」**（随本书附件提供，请查看您所购买平台的附件下载区）。

**工具包内包含两件核心法宝：**

### 1. 核心护城河：全局宪法模板文件

这套配置是你的底层思想钢印，我们默认为 Cursor 提供了 `.cursorrules` 文件。你只需要把它复制到你项目的根目录下：

- 它会**强制** AI 在每次回答前回忆“项目全景图”。

- 它会**强制** AI 在生成代码前必须先做雷达扫描并提供 Pizza Slice。

> **🛠️ 非 Cursor 用户（Windsurf / Copilot / 网页端）平替防滑指南：**
> - **Windsurf 用户**：只需将 `.cursorrules` 文件重命名为 `.windsurfrules`，一切机制完美平移兼容。
> - **Antigravity AI (Google) 用户**：你可以利用 Agentic Mode 下强大的 `workflows/` 系统，直接使用 `@` 引用本地的工作流文件。也可以把宪法内容注册给相关的 Subagent。
> - **Copilot / Claude / DeepSeek 网页端用户**：将 `.cursorrules` 的文本直接喂给你界面的 `System Prompt（预设指令）`。如果没有这个功能，那就将其保存在剪贴板或快捷短语中，**在你每天建的第一个对话框里，作为开场白发给 AI**。纪律不受平台限制！

### 2. 自动化生产线：`workflows/` 模板库

你在本书中所看到的那些强大的自动化执行动作，都已经为你编写为了标准的 `.md` 声明式脚本：

- `01_启动自检.md`：用于每天上班第一次与 AI 对话，恢复上下文并自检信心。

- `02_需求雷达.md`：输入一句话需求，输出架构受影响点与拆片建议。

- `03_受控执行.md`：核心！强制它按意图进行原子化修改，并输出证据 (Evidence)。

**使用方法**：将这些文件拷贝到你项目的 `.agent/workflows/`（或其他你习惯的工作流目录）下，直接在 AI 对话框中 `@` 它们即可召唤执行！

---

## 🤝 加入兵营：与先驱者并肩作战 (Community)

你已经读到了最后，但这不是结束，而是你在 AI 时代的全新起跑线。
随着模型能力（如 GPT-4.5 / Claude 3.5）的快速迭代，**Sentinel-K 大纲也将持续进化**（V1.x -> V2.0）。

为了确保你手中拿着的始终是最锋利的武器，我们为你预留了以下“商业服务后门”：

> 📝 **备注**
> 🔗 **官方开源阵地 (获取核心更新)**
> 点亮 Star 并保持 Watch：[zhaozhendong0608/Sentinel-K (GitHub)](https://github.com/zhaozhendong0608/Sentinel-K)
> 我们会在仓库里不定时发布最新的 Workflow 演进源码和防坑指南。

> 💡 **提示**
> 💬 **进入指挥部 (私域交流群)**
> 一个人在这个混沌的时代闭门造车是孤独的。拿着你的 `.cursorrules` 和 `Landscape.md`，来和我们分享你“切披萨”和“防暴走”的实战成败。
> **如果有关于企业内训、高阶咨询或商业项目的合作诉求，欢迎直接发邮件联系我：[zhaozhendong0608@gmail.com](mailto:zhaozhendong0608@gmail.com)**

欢迎来到意图驱动的时代。
**Stop coding. Start commanding.**

---

## 📜 版本说明与修订计划 (Roadmap)

本手册并非一成不变的法典，它将随着 AI 模型能力（Reasoning 模型的演进）而持续迭代。

- **V1.0 (Current)**：确立意图驱动核心框架，建立受控执行与证据链体系。

- **V1.5 (Planned)**：深度集成 Python/Go 语言专属规约；加入“多 Agent 协作流”下的冲突治理策略。

- **V2.0 (Planned)**：全自动化“证据链”闭环；针对垂直领域（如嵌入式、高频交易）的定制化预设。

> 感谢你的阅读。如果有任何建议，欢迎通过 GitHub Issue 或邮件建联。每一条反馈都将成为 V1.5 更新的动力。
