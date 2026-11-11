# Pong 双人协作计划

内部工作底稿，供 Yiwei Zhang、Zihui Zeng 与各自的助手交接。老师可见的英文计划是 [Project Plan](plan.md)。排期使用 Asia/Shanghai。课程截止为 **2026-12-14 周一 12:00**，两人计划在 10:00 前完成正式交付核对。

[里程碑与任务](#1-里程碑与任务索引) · [Issue 候选清单](#2-按阶段拆分-issue) · [源码分析](#4-遗留源码分析) · [当前状态](#10-当前状态与下一步)

## 1 里程碑与任务索引

### M 编号

| 编号 | 英文里程碑 | 计划日期 | 结束时应能核对的证据 |
| --- | --- | --- | --- |
| M01 | Legacy Pong baseline and environment | 11/06–11/10 | 核对仓库与权限。两人从同一份旧版源码运行，记录玩法、复现结果和工具链差异。明确待确认的回合语义 |
| M02 | Regression tests and model boundary | 11/11–11/17 | 干净检出可构建及运行 JUnit。保留旧版行为记录，完成首批小步重构和一个真实调用模型的 JavaFX 切片 |
| M03 | JavaFX MVC and core gameplay | 11/18–11/23 | 主界面、游戏、颜色、说明和回合计分全部可演示。核心缺陷逐项复现、修复并复测。两个开发环境实跑 |
| M04 | Leaderboard, difficulty and match rules | 11/24–11/29 | F1–F3 分别具备可演示价值、规则边界、正反用例和真实贡献记录 |
| M05 | Optional additions and design review | 11/30–12/03 | 验收实际选做的 F4/F5，核对五项新增与五种 OO 模式的证据，冻结功能范围 |
| M06 | Cross-platform verification and documentation | 12/04–12/08 | 从学校仓库下载的 ZIP 可在两人各自的电脑上运行。类图、Javadocs、README 和测试记录对应最终候选版本 |
| M07 | Release candidate and demo | 12/09–12/11 | 冻结并回归发布候选。视频顺序、音频、字幕和时长通过检查，两人的贡献证据和声明材料齐备 |
| M08 | Delivery and contingency | 12/12–12/14 12:00 | 12–13 日验证最终 GitLab ZIP，含实验室桌面检查，并处理交付阻断。14 日 10:00 为团队目标，12:00 前核对学校 GitLab 交付和各自 Moodle 提交 |

### P 编号

**P 是计划中的任务包。** 每条 issue 单独占一行，标题可以共用同一个 `[Pxx]` 前缀。下文的 `P05.1` 等是内部候选索引。建 issue 后，用所在平台实际编号引用、开分支和记录结果。只有需要独立分工、验收或合并的工作才拆 issue。同一范围内的步骤和用例放进验收清单。

| P | 阶段 | 任务包 | 主责与配合 |
| --- | --- | --- | --- |
| P01 | M01 | 仓库与协作流程初始化 | Yiwei 主责，Zihui 独立复核 |
| P02 | M01 | 原版行为基线与缺陷复现 | Yiwei 主责汇总，两人分别运行 |
| P03 | M01 | 两人各自电脑的开发环境核对 | Zihui 主责，两人分别记录环境 |
| P04 | M02 | 可复现构建与 JUnit 入口 | Zihui 主责，Yiwei 用干净检出复测 |
| P05 | M02 | 领域回归、边界和职责提取 | Yiwei 主责，Zihui 审查模型与界面契约 |
| P06 | M02 | JavaFX 切片与 MVC 接入契约 | Zihui 主责，Yiwei 审查规则是否仍由模型拥有 |
| P07 | M03 | 主菜单、游戏画面、颜色、说明与 SCORE | Zihui 主责，Yiwei 复核流程及规则 |
| P08 | M03 | 核心缺陷修复、生命周期与集成回归 | Yiwei 主责物理与计分，Zihui 主责输入与窗口接入 |
| P09 | M04 | F1 玩家排行榜与历史 | Zihui 主责，Yiwei 复核记录和排序规则 |
| P10 | M04 | F2 电脑对手与难度 | Yiwei 主责行为策略，Zihui 主责界面选择 |
| P11 | M04 | F3 可配置比赛规则 | Yiwei 主责规则，Zihui 主责设置入口 |
| P12 | M05 | F4 可组合临时效果 | Yiwei 主责规则，Zihui 负责显示与复核 |
| P13 | M05 | F5 对局统计与摘要 | Zihui 主责统计与视图，Yiwei 核对事件及样本 |
| P14 | M05–M06 | 评分证据、类图、学术来源与测试文档 | Yiwei 主责，Zihui 独立复核 |
| P15 | M06 | Javadocs、README 及远程 ZIP 互测 | Zihui 主责运行文档，两人独立复测 |
| P16 | M07 | 发布候选、演示视频、贡献与声明准备 | 两人各自负责贡献证据，交叉验收 |
| P17 | M08 | 最终 ZIP 验证、提交确认与应急缓冲 | Yiwei 协调 GitLab，两人各自确认 Moodle |

**推进顺序。** P01 确认后，P02/P03 可并行。P04 先提供构建和测试入口，P05/P06 围绕同一个最小接口并行，避免两人同时改公共入口。M03 核心回归通过后再接 F1–F3。若 11/17 构建或 JavaFX 切片阻塞，先解除环境和接口问题。若 11/23 核心未通过，先缩减 F4/F5 的范围。12/03 冻结新增，12/08 前完成 ZIP 复测与文档，12/12–13 留给交付问题。

## 2 按阶段拆分 issue

本节是内部候选清单。M01 的三条链接是当前实际 GitHub issue。后续行供团队开工前确认，验收栏描述应取得的证据。分工中单人任务只指派主责，另一位为复核人。两人各有独立产出时同时指派，并指定汇总人。下表 Yiwei 和 Zihui 分别指 Yiwei Zhang 和 Zihui Zeng。

### M01 — Baseline

| 索引 | 英文 issue 标题 | 依赖与验收 | 分工 |
| --- | --- | --- | --- |
| P01.1 | [\[P01\] Verify repository setup and development workflow](https://github.com/zyw0815/COMP2059-Pong/issues/5) | 核对学校仓库 Private、两位教师 Maintainer、基线分支、忽略规则和仍被跟踪的 IDEA 文件。确认 README 可打开 `Plan/plan.md`。记录学校 issue 与 milestone 的真实链接 | Yiwei 初始化并领 issue，Zihui 独立复核 |
| P02.1 | [\[P02\] Record the original Pong gameplay baseline](https://github.com/zyw0815/COMP2059-Pong/issues/7) | P01。两人记录同一源码提交的启动、键位、球拍、碰撞、得分、重置、关闭。对照本计划 §4 的风险，记录哪些复现，并记录原版计分和是否有回合或比赛结束条件。缺陷移交到实际处理的阶段 | 两人各自运行，Yiwei 汇总，Zihui 对照 |
| P03.1 | [\[P03\] Verify both development environments](https://github.com/zyw0815/COMP2059-Pong/issues/8) | P01。记录两人各自电脑的 OS、架构、JDK、IDEA、可用构建工具和依赖获取方式。标明 JavaFX 候选版本、Scene Builder 是否需要、未测试事项及负责人 | 两人各报本机环境，Zihui 汇总至基线文档，Yiwei 复核 |

### M02 — Build, regression and model boundary

| 索引 | 英文 issue 标题 | 依赖与验收 | 分工 |
| --- | --- | --- | --- |
| P04.1 | [P04] Select and verify a reproducible build entry point | P03。记录 Maven/Gradle 选型和实际版本。原版入口从干净检出编译运行，目录变动可追溯。验证依赖获取、相对路径、JDK 约束 | Zihui，Yiwei 复测 |
| P04.2 | [P04] Add a repeatable JUnit test entry point | P04.1。两人用相同命令执行实际断言与报告，记录用例数量与失败行为。模型测试可独立运行，不需桌面 | Zihui，Yiwei 复测 |
| P04.3 | [P04] Remove generated classes and machine-specific project artefacts from tracking | P01、P04.1。核对 18 个已跟踪 `.class`、NetBeans 生成标记和 `nbproject/private/`。独立确认清理范围，干净检出仍通过构建与原版运行。保存初始导入历史和本机所需文件 | Zihui，Yiwei 复核 |
| P05.1 | [P05] Characterise legacy paddle, ball, scoring and reset behaviour | P02、P04.2。把已确认行为与已知缺陷分别记录。优先覆盖 §5 的 E01–E06，首批回归能在前后两版比较 | Yiwei，Zihui 复核 |
| P05.2 | [P05] Separate game session state from the Swing components | P05.1。分开状态与视图，旧 Swing 仍能运行。两个会话的比分、边界及生命周期可独立验证。记录原静态依赖的变化与理由 | Yiwei，Zihui 复核 |
| P05.3 | [P05] Separate motion, collision and scoring responsibilities | P05.2。以行为回归支撑小步迁移。定位原 update 顺序、发球和计分归属，跨职责接口有明确输入与输出。确认的行为修复另跟 P08 | Yiwei，Zihui 复核 |
| P05.4 | [P05] Separate game rules, input bindings and presentation settings | P05.2。领域逻辑不依赖 Swing、JavaFX 的键值或颜色。配置和尺寸约束集中在归属处。先保留默认行为，校验变更与颜色功能分开验收 | Yiwei，Zihui 复核 |
| P05.5 | [P05] Make serve variation and match events verifiable | P05.3。能在重复输入下复现同一发球与关键事件顺序。明确通知边界、订阅生命周期与重复事件策略。只有真实有多个消费者时采用自制 Observer | Yiwei，Zihui 复核 |
| P05.6 | [P05] Review unused legacy state and duplicate control paths | P05.3–P05.5。对照调用、历史及回归检查球初始快照、未生效的加速度和重复复位路径。只清理证据支持的项目 | Yiwei，Zihui 复核 |
| P06.1 | [P06] Agree on the model and controller interface | P02、P03。双方同意读状态、发命令、时间推进入口和 round/match 事件语义。说明所有权、调用顺序、重置和错误处理 | 两人共同产出，Yiwei 汇总接口，Zihui 汇总 UI 需求 |
| P06.2 | [P06] Run a JavaFX slice against the migrated Pong model | P04.1、P06.1 和最小领域边界。画面显示真实球桌状态，输入能驱动模型，一次状态更新可回到视图。记录两人的启动结果与拟用 JavaFX 版本 | Zihui，Yiwei 复核 |
| P06.3 | [P06] Review the migration boundary and maintain package responsibilities | P05.2、P06.2。核对 JavaFX MVC、包依赖方向、资源位置和迁移中旧 Swing 的用途。用实跑结果判断何时替换默认入口并保留原版可追溯历史 | Zihui，Yiwei 复核 |

### M03 — JavaFX MVC and core gameplay

| 索引 | 英文 issue 标题 | 依赖与验收 | 分工 |
| --- | --- | --- | --- |
| P07.1 | [P07] Implement the main menu and gameplay navigation | P06.2。主画面有来源可交代的游戏图片及 START、OPTION、INFO。START 进入真实游戏，返回再进入时状态与焦点可预期。缺少资源时有可复现诊断 | Zihui，Yiwei 复核 |
| P07.2 | [P07] Add background colour selection and gameplay instructions | P07.1。至少 8 种颜色可选且实际应用于球桌。切换场景后表现一致。INFO 的键位和规则来自真实实现，能返回菜单 | Zihui，Yiwei 复核 |
| P07.3 | [P07] Display a score popup when a round ends | P06.1、P08.3 的计分契约。每回合恰好一次，显示正确分数、区分回合与比赛。测试继续、重置、退出、连续回合、最后一回合与弹窗焦点 | Zihui，Yiwei 复核 |
| P08.1 | [P08] Fix right paddle placement and verify both playable edges | P02、P05.1。先保存右球拍位于画布外的复现。修复后两边可见且碰撞区域和绘制一致，比较大小变化、边线与最大移动范围 | Yiwei，Zihui 复核 |
| P08.2 | [P08] Verify and correct asymmetric ball speed limits | P05.1、P05.3。复现正负方向限速差异，确认双向规则并核对默认发球、碰撞和未来速度效果 | Yiwei，Zihui 复核 |
| P08.3 | [P08] Verify scoring, serve transitions and reset lifecycle | P05.3、P06.1。左右越界各计一分，命中不误计，连续得分无重复事件。核对延迟期间球是否移动、暂停与继续语义、重置和窗口关闭后的时钟 | Yiwei，Zihui 复核 |
| P08.4 | [P08] Fix input focus and control consistency | P06.2、P07.1。记录两组键、同时按键、按住、松开和失焦行为。回菜单、弹窗后输入可恢复，无粘键或后台推进。按实际键位核对说明 | Zihui，Yiwei 复核 |
| P08.5 | [P08] Verify and resolve collision separation and edge cases | P05.1、P05.3。限时检查墙角、球拍侧碰、重叠、零速和高速跨越，记录哪些能复现。修复后确认处理终止，且每步位移和计分符合规则 | Yiwei，Zihui 复核 |
| P08.6 | [P08] Verify JavaFX MVC integration on both computers | P07/P08 核心项。两人从同一提交实跑菜单、设置、说明、操作、SCORE、重开和退出。核对逻辑由模型决策，视图和控制器职责可说明 | 两人分别运行，Yiwei 汇总，Zihui 核对 GUI |

### M04 — Three additions with independent acceptance

| 索引 | 英文 issue 标题 | 依赖与验收 | 分工 |
| --- | --- | --- | --- |
| P09.1 | [P09] Define leaderboard records and persistence behaviour | M03。确认玩家名、日期、分数、模式和排序规则。空记录首次启动、并列、重启读取、损坏或无权限时可验证 | Zihui，Yiwei 复核 |
| P09.2 | [P09] Show leaderboard and match history | P09.1。实际完成的比赛只记录一次，用户能查看名次与历史，检验重启和失败提示。局制或模式不同的成绩如何比较需明示 | Zihui，Yiwei 复核 |
| P10.1 | [P10] Add computer opponent behaviour and distinct difficulty strategies | M03。至少两档有可观察差异，考虑反应、失误和移动边界。确定输入可复测，各档不越过合法操作。保留原双人模式 | Yiwei，Zihui 复核 |
| P10.2 | [P10] Expose opponent and difficulty selection | P10.1。界面与实际策略一致，切换或重开无旧状态残留，双人模式可回归 | Zihui，Yiwei 复核 |
| P10.3 | [P10] Evaluate a shared creation workflow for distinct game modes | P10.1–P10.2。仅在共用启动步骤与可替换的创建行为确实存在时实施。分别验证双人和电脑对战的创建结果，记录 Factory Method 与直接创建的取舍 | Yiwei，Zihui 复核 |
| P11.1 | [P11] Define configurable match rules and win conditions | M03。先约定 point、round、match、有效目标值和胜负规则，再测边界、必要时的平分规则及重新开局。区别于单纯更换标签 | Yiwei，Zihui 复核 |
| P11.2 | [P11] Integrate match settings with the game and score flow | P11.1、P07.3。界面校验输入，规则在正确的生命周期生效，计分和最后一回合弹窗一致，重开状态正确 | Zihui，Yiwei 复核 |

### M05 — Optional additions and design review

| 索引 | 英文 issue 标题 | 依赖与验收 | 分工 |
| --- | --- | --- | --- |
| P12.1 | [P12] Add and verify composable temporary gameplay effects | M03、P10.1。先确认触发规则及至少两种有独立价值的效果。核对单个、组合、重复、顺序、到期、重置及限速。保留关闭效果时的基线 | Yiwei，Zihui 复核 |
| P12.2 | [P12] Display active effects and recovery feedback | P12.1。画面或提示反映真实激活与消失，连续触发和重置不会留下过期状态，画面更新不改变规则 | Zihui，Yiwei 复核 |
| P13.1 | [P13] Derive match statistics from recorded gameplay events | M03、P08.3。定义事件与指标口径，以已知事件序列核对往返次数、持续时间和分数，排除暂停影响与重复计数，跨局隔离 | Zihui，Yiwei 复核 |
| P13.2 | [P13] Show and verify the post-match summary | P13.1。摘要呈现可解释的过程统计，与排行榜的跨局比较独立。验证重开清空、实际成绩一致、空或异常结束处理 | Zihui，Yiwei 复核 |
| P13.3 | [P13] Evaluate reuse across match summary outputs | P13.1–P13.2。仅在第二种输出已有明确用户用途时开。先比较两条真实流程的公共步骤和差异，再评估 Template Method 与普通组合，分别验证输出 | Zihui，Yiwei 复核 |
| P14.1 | [P14] Audit distinct additions and applied design patterns | 已实现候选。按 §6 记录模式解决的问题、实际参与者、协作、来源和可运行证据。确认前五种模式、四种课程来源及前五项新增的独立性和风险 | 两人分别核对自己的实现，Yiwei 汇总 |
| P14.2 | [P14] Freeze release scope and resolve evidence gaps | P14.1。冻结前登记高价值缺口、责任人和复测条件。没有实际采用的模式和未完成新增单列，不计入成果 | Yiwei 协调，Zihui 复核 |

### M06–M08 — Verification, release and submission

| 阶段 / 索引 | 英文 issue 标题 | 依赖与验收 | 分工 |
| --- | --- | --- | --- |
| M06 / P14.3 | [P14] Verify the final high-level class diagram | P14.2。PDF 只画有关类和接口、包及实际关系，能定位 JavaFX MVC 和关键协作，和最终代码双向核对 | Yiwei，Zihui 复核 |
| M06 / P14.4 | [P14] Assemble and verify the test and design evidence | P14.2。填写测试目标、类型、环境、类、方法、输入、预期和实际。核查学术来源、术语、对应实现与结果 | Yiwei，Zihui 复核 |
| M06 / P15.1 | [P15] Generate and verify the Javadocs | P14.2。从最终源码在 IDE 生成到 `javadocs/`。抽查关键类、公开方法的契约与适用标签，核对页面入口和链接 | Zihui，Yiwei 复核 |
| M06 / P15.2 | [P15] Verify the README and final navigation | P14.4、P15.1。核对字数、构建命令、运行入口、测试表、前五项新增和模式、文件路径及英文链接 | Zihui，Yiwei 复核 |
| M06 / P15.3 | [P15] Run the school repository ZIP on both computers | 候选提交确定。记录实际下载来源、提交、OS、架构、JDK、构建与游戏结果。覆盖资源、写入位置、重启和两台电脑的兼容性 | 两人各测本机，Yiwei 汇总 |
| M07 / P16.1 | [P16] Verify the release candidate and each member’s contributions | M06。两人从候选提交做关键回归，核对实际贡献与 issue/MR/测试证据，标注未验证项 | 两人各自提供证据，互审 |
| M07 / P16.2 | [P16] Record and review the assessed demonstration | P16.1。学生本人录制并审核 MP4，顺序及内容按 §7。验证可播放、字幕、音频和实际时长。覆盖希望计分的实现 | 两人分别演示本人工作，合审成片 |
| M07 / P16.3 | [P16] Complete the joint declaration and verify the signed PDF | P16.1。两人按真实使用情况完成同一表格、共同成绩确认和签名。核对文件可打开 | 两人本人确认并签署 |
| M08 / P17.1 | [P17] Verify the release and final school repository contents | P16.1–P16.3。核对 release MR、提交、tag、私有性、老师权限与仓库结构。提交 Moodle 前，从学校 GitLab 下载最终待交付提交的 ZIP，在实验室桌面解压、构建、启动并检查关键玩法和资源路径。记录提交号、实验室环境、步骤及实际结果。交付阻断单独追踪 | Yiwei 主责，Zihui 复核 |
| M08 / P17.2 | [P17] Confirm individual Moodle submission and delivery receipts | P16.3、P17.1。两人分别上传同一签署 PDF，核对平台成功记录、提交时间与文件 | 两人各自操作，互相确认 |

M03 物理修复若同时出现限速与重叠挂起等独立现象，可在 `P08` 下拆成同前缀的多个 issue，各带自己的复现与验收。M04/M05 的新增按玩家能感受到的独立功能计数，表中的实现 issue 数量不影响新增数量。

## 3 分工、协作和向正式计划摘录

| 成员 | 主要贡献 | 对方复核的范围 |
| --- | --- | --- |
| Yiwei Zhang（20721596，`zyw0815`） | 协调排期、接口、集成与验收，主导规则、物理、计分、测试和部分新增 | Zihui 核对领域回归、接口及验收证据 |
| Zihui Zeng（20721430，`xinguangjun`） | 主导构建、JavaFX 视图与控制、资源、持久化、排行榜、统计和跨机验证 | Yiwei 核对构建、界面、文件边界及文档 |
| 两人 | 各自提交真实改动，独立复测，说明自己的技术决策和贡献 | 共享任务明确哪一部分由谁产出和谁汇总，保留双方实际审查 |

建议每人每周投入 8–10 小时，约 1 小时用于审查。周二 20:00–22:00 联调与接口，周四 20:00–22:00 实现和互审，周日 15:00–18:00 回归与计划，其余 1–3 小时个人任务。实际安排可调整，保留每周一次共同验收。issue 候选清单是上限，按独立交付范围决定是否合并相邻小项。时间不足时优先核心玩法、回归、课程门槛和交付，先收紧可选新增与模式范围。

正式开发遵守 [协作指南](../AGENTS.md)。先开 Issue，从 `develop` 创建任务分支，完成验证及互审后合回 `develop`。合并后保留远程任务分支，验收通过的 Issue 关闭并保留讨论历史。重要阶段验收或发版时，可将 `develop` 合入 `main`，tag 单独决定。未确认修好的缺陷保持 Issue 开启并保留分支，等待 Yiwei 实测。本人在 issue 记录开工范围、实测、交接与复核。两位助手以仓库、提交和实际 issue 为共同记录。

从本文件向英文 `Plan/plan.md` 摘录时，团队先确认阶段、任务、分工和验收条件。每个真实创建的 issue 单独占一行，保留相同 P 前缀；新缺陷按归属阶段追加。学校和私有平台的 issue、MR、提交号分别核对。里程碑验收后记录真实结果、调整原因、阻塞及下一阶段已确认任务。正式计划不需要内部源码推演或未开 issue 的候选长表。要同步到学校 GitLab 的记录和老师可见的材料用英文。只留在私有 GitHub 的提交信息按 [协作指南](../AGENTS.md#提交信息的语言) 使用中文。成员按课程 §5 独立实现、测试和撰写需要本人完成的材料。

## 4 遗留源码分析

分析对象为源码树 `54694275f3a70c84b5301d421ec5fca576a59151`，与初始基线 `608f5a3` 的 `pong/src` 一致。九个 Java 文件都在 `org.comp2059.pong`。源链接的行号对应当前旧版，迁移后可从该基线提交复查。运行观察来自一台 macOS arm64 电脑上的原版程序。队友机器、自然对打及实际键盘操作由成员在 P02/P03 复测。

### 九个类的职责与依赖

| 类 | 现在做什么 | 维护压力与对应任务 |
| --- | --- | --- |
| [Main](../pong/src/org/comp2059/pong/Main.java#L5) | 创建 `PongGame` 并直接调用 `run()`。入口未显式调度到 Swing EDT | 保留可运行入口和基线，迁移时检查 UI 线程和关闭行为。P06、P08 |
| [PongGame](../pong/src/org/comp2059/pong/PongGame.java#L4) | 公开 `window`，`run` 建窗口，帮助、关闭、重置由它转调 | UI 所有权和生命周期散落，重复 `run`、初始化前调用等契约待定。P05、P06 |
| [GameFrame](../pong/src/org/comp2059/pong/GameFrame.java#L9) | 建球桌、操作栏、比分栏。三组件是静态字段，暴露静态 getter。窗口关闭采用 EXIT_ON_CLOSE，`close()` 只调 `dispose()` | 新窗口覆盖旧组件引用，操作和比分可能串到另一会话。窗口销毁和时钟清理要统一检查。帮助含当前入口无法选用的电脑演示描述。P05、P07、P08 |
| [ControlPanel](../pong/src/org/comp2059/pong/ControlPanel.java#L15) | 含 Start Game 和 Reset。首次 Start 先 reset，Start 和 Reset 切换按钮可用状态 | `initialized` 与游戏状态分开，按钮直接通过静态窗口找球桌。动作与显示的同步散在多个对象中。P05、P06、P08 |
| [PongTable](../pong/src/org/comp2059/pong/PongTable.java#L13) | Swing 画布、按键监听、10ms Timer、球与拍、尺寸、比分、计分及发球都集中于此 | 改规则、计时或展示都要改此类。静态人类控制标志与配置脱节，物理边界受面板尺寸影响。P05、P07、P08、P10 |
| [Ball](../pong/src/org/comp2059/pong/Ball.java#L7) | 管理位置、速度、半径和初始快照，负责随机发球、碰撞、速度上限、AWT 矩形和绘制 | 静态边界、随机源、运动和视图耦合。碰撞分离循环缺少明确停止边界，有非对称速度限制与状态重复。P05、P08 |
| [Paddle](../pong/src/org/comp2059/pong/Paddle.java#L6) | 继承可变 `Rectangle`，保存启用状态，按上下边界移动并绘制 | 上层可直接改继承字段。默认尺寸和球桌内硬编码重复，边界与尺寸跨实例共享。P05、P08 |
| [ScorePanel](../pong/src/org/comp2059/pong/ScorePanel.java#L9) | 持有静态标签，`updateScore()` 通过 `GameFrame` 读当前球桌再写界面 | 产生 `PongTable → ScorePanel → GameFrame → PongTable` 的环，比分状态与 UI 实例容易错配。P05、P06、P07 |
| [Customization](../pong/src/org/comp2059/pong/Customization.java#L6) | 接口提供颜色、尺寸、键码、球半径、延迟和人类控制标志。多个类用 `implements` 访问常量 | 同一接口混合规则和展示，静态颜色不支持运行时选项。两个 `isHuman*` 标志未被现有输入路径读取。P05、P07、P10 |

### 一次运行的状态变化

1. `Main.main → PongGame.run → GameFrame` 建窗口和三个 Swing 组件。初始球在 `(-1,-1)`，默认球拍在屏外，比分标签是 `0:0`。启动或重置路径设置球场边界和位置。
2. 首次 `ControlPanel.startClick` 先执行 `PongTable.resetGame`，顺序为边界、按键、比分、球拍、球和时钟。然后启用球拍、请求焦点、启动时钟。键位为左方 Q/A、右方 ↑/↓。按下保存标志并触发 `keyAction`，松开清标志。计时回调未驱动按键移动，持续按住的实际体验需测键重复和焦点。
3. `PongTable.ballAction` 依次检查上下墙、左拍、右拍、左右得分线，再调用当前球的 `move`。墙或球拍接触时，`Ball` 内部可能已移动一次或多次。一次 tick 的实际位移因碰撞路径而异。
4. 达到得分线且未被前面的碰撞处理移开时，`scoreSequence` 重启计时器并设置 1500ms 初始延迟，按横向方向决定得分侧，刷新标签，创建随机方向的新球。当前 tick 末尾仍会先移动新球一次。原版没有胜负阈值、回合弹窗、排行榜或可切换难度。
5. Reset 停表、清分、重置球和球拍、清按键并刷新比分，恢复 Start。窗口按钮关闭会退出进程，`PongGame.close()` 走 `dispose()`。是否仍有活跃时钟须在独立路径复测。

### 源码发现和验收归属

| 证据 | 定位及观察 | 判断与下一步 |
| --- | --- | --- |
| A01 右拍位置 | [PongTable.resetPaddles](../pong/src/org/comp2059/pong/PongTable.java#L61) 将右拍左缘设为画布宽度。探查得到面板宽 `790`、右拍 `x=790`、宽 `10` | 已确认右拍矩形从可见范围外开始。球心靠右且同高时仍可因球半径与碰撞顺序碰到拍。本机观察到反向且不计分。P08.1 检查可见范围和撞击范围 |
| A02 速度上限不对称 | [Ball.speedLimitCheck](../pong/src/org/comp2059/pong/Ball.java#L135) 只判断 `> 6`。从 `(100,100)` 推一步，`(20,-20)` 到 `(106,80)`，`(-20,20)` 到 `(80,106)` | 已确认方法层不对称。正常原版发球为 ±6，实际对打能否超过上限需独立验证。P08.2 先确定双向限速契约，F4 改速度时复测 |
| A03 随机变化名实不符 | [Ball.randomSpeedChange](../pong/src/org/comp2059/pong/Ball.java#L111) 的 `(int)(Math.random() * 1)` 总为 0。发球方向的两次随机反转仍有效。方法内的 `max=10` 还受随后的 `max=6` 影响 | 源码可证。保留旧版发球方向与速度记录，另确认是否有产品需求引入速度变化。P05.5、P08.2 |
| A04 碰撞分离循环 | [Ball.collisionPaddle / collisionBoundaryHorizontal](../pong/src/org/comp2059/pong/Ball.java#L144) 反向后反复移动直至脱离。上下墙重叠且纵向速度为零时，纵坐标无法离开碰撞带。持续重叠且两轴都为零时，球拍路径也没有进展 | 可由源码推导的风险，普通对打是否会达到该状态仍待查。隔离并限时复现。P08.5 |
| A05 接触顺序与位移 | [PongTable.ballAction](../pong/src/org/comp2059/pong/PongTable.java#L146) 在移动前检查接触。球以整数化 AABB（轴对齐包围盒）判拍碰撞，墙拍处理可追加移动 | 角接触、同 tick 墙加拍、重入、靠边擦过和未来高速度是风险。普通常速穿透尚未复现。P05.1、P08.5 |
| A06 计分与下一球 | [PongTable.scoreSequence](../pong/src/org/comp2059/pong/PongTable.java#L155) 用 `x` 方向决定得分，零速落入右方分支。在球拍上方指定位置探查，右侧漏接得到 `1:0`，再左侧漏接得到 `1:1`，Reset 得到 `0:0` | 已观察到受控状态。自然对打、连续得分和弹窗语义仍待验收。约定按出界侧或速度判分，行为变更单列。P08.3、P07.3 |
| A07 重复的左右边界路径 | [Ball.collisionBoundaryVertical](../pong/src/org/comp2059/pong/Ball.java#L161) 会复位并随机发球。实际 tick 使用 `collidesWithBoundaryVertical` 和 `PongTable.scoreSequence` | 九类中未找到对前者的调用。先查外部调用和历史用途，再决定是否移除以免计分和发球有两条实现。P05.3、P05.6 |
| A08 坐标原点与尺寸 | [Ball 构造函数](../pong/src/org/comp2059/pong/Ball.java#L25) 取边界差的一半，未加左或上原点，且执行整数除法。`resetBounds` 以常数扣出可玩区 | 对非零原点、奇数尺寸和缩放明确坐标、取整和中心规则。先测原默认边框和最小可玩区域。P05.4、P08.1 |
| A09 球拍移动跨度 | [Paddle.moveUp / moveDown](../pong/src/org/comp2059/pong/Paddle.java#L38) 步幅是有效桌高除以 `paddleStep=7`。夹取依赖静态边界及有效高度 | 验证对称移动、禁用、边界、过小桌面和按住行为。P05.1、P08.1、P08.4 |
| A10 输入重复与失焦 | [PongTable.keyTyped / keyPressed](../pong/src/org/comp2059/pong/PongTable.java#L102) 两条路径读键码，`keyAction` 遍历当前按住的标志。Reset 清标志，普通失焦路径无显式清理 | 同时按键、系统键重复、松开先后、失焦及弹窗恢复都需实际测试。P08.4 |
| A11 静态跨会话状态 | [GameFrame](../pong/src/org/comp2059/pong/GameFrame.java#L9)、[ScorePanel](../pong/src/org/comp2059/pong/ScorePanel.java#L9)、[Ball](../pong/src/org/comp2059/pong/Ball.java#L14) 和 [Paddle](../pong/src/org/comp2059/pong/Paddle.java#L7) 共享静态组件、标签、边界或尺寸 | 明确的耦合与测试隔离问题。保护单会话旧行为，验证多个会话。P05.2、P06.3 |
| A12 生命周期与线程 | [Main](../pong/src/org/comp2059/pong/Main.java#L5) 直接创建窗口，[GameFrame.close](../pong/src/org/comp2059/pong/GameFrame.java#L44) 与窗口关闭按钮不同，[ControlPanel](../pong/src/org/comp2059/pong/ControlPanel.java#L39) 单独管初始化标志 | `close()` 的停表和释放待测。切场景、退出、重复点击、重置和 UI 线程分别验收。P06、P08.3 |
| A13 混合配置与未用状态 | [Customization](../pong/src/org/comp2059/pong/Customization.java#L6) 混合 UI 与规则，球拍尺寸重复。球的加速度只保存和恢复，`move()` 未使用。未发现 `reverseDirection` 和 `setSizePaddle` 的项目内调用 | 先核查调用者和历史再做小步清理。P05.4、P05.6 |
| A14 信息与界面差距 | [GameFrame.displayControls](../pong/src/org/comp2059/pong/GameFrame.java#L50) 描述电脑演示。控制栏只有 Start/Reset，未见调用该方法的可点击入口。现有比分为常驻面板 | 分开记录旧版已实现功能、未接通的描述和必须新增的 MAIN、OPTION、INFO、SCORE。P07、P10 |
| A15 构建与跟踪 | [build.xml](../pong/build.xml) 导入 NetBeans 生成入口，`nbproject/project.properties` 指向 Java 8、`src`、`test` 和 `org.comp2059.pong.Main`。已跟踪 18 个 `.class`、构建标记及私有配置，`test` 下暂无测试源码 | 以 P04 验证干净构建，分开处理编译产物和本机项目设置。P01 核对 GitLab 仍跟踪的两份 IDEA 文件 |
| A16 资源与数据 | 旧版源码未加载图片、FXML 或持久化数据。引入 MAIN 图片、JavaFX 资源与排行榜后出现相应部署问题 | 记录资源来源，复测大小写、相对路径、空数据、无写权限和 ZIP 解压构建。P07、P09、P15 |

**本次执行记录。** 用 Oracle JDK 26.0.2.1 将九个源文件以 `--release 8 -encoding UTF-8` 编译到临时目录。编译成功并提示 Java 8 目标过时。用旧入口打开 Swing 窗口，在事件线程检查右拍位置、指定接触、左右漏接和 Reset，另直接观察了正负速度的实际位移。临时输入、类文件和窗口已清理。正式验收由成员亲自记录实跑的机器、提交和结果。

## 5 回归矩阵与迁移验收

| 验证索引 | 场景 | 应记录的证据 | 归属 |
| --- | --- | --- | --- |
| E01 | 干净检出、编译、启动、关闭 | 同一提交、OS、架构、JDK、构建命令、窗口状态、退出结果，区分实编源码和旧字节码 | P02、P03、P04 |
| E02 | 运动、发球、速度 | 四种发球象限，正负速度、零速、限值和单步位移 | P05.1、P05.5、P08.2 |
| E03 | 左右球拍和键位 | Q/A、↑/↓、按下和松开、同时输入、上下夹取、左右可见与碰撞区 | P05.1、P08.1、P08.4 |
| E04 | 墙、拍、角和高速 | 上下墙、左右拍、未命中、刚接触、已重叠、同 tick 接触和停止条件。记录碰撞次数和位移 | P05.1、P08.5 |
| E05 | 左右漏接、下一球、连续得分 | 得分侧、只加一次、延迟、发球位置、计分与通知先后 | P05.1、P08.3、P07.3 |
| E06 | 重置、暂停、退出、双会话 | 清分、复位、无残留键、时钟和订阅停止，两个会话互不影响 | P05.2、P08.3 |
| E07 | 主界面、颜色、说明、SCORE | 按钮目标、8 种颜色实际变化、返回保持、真实键位、SCORE 显示与次数、焦点 | P07、P08.4、P08.6 |
| E08 | 规则、难度和事件 | 策略差异、非法配置、回合和整局区分、取消订阅、重开隔离 | P10、P11、P13 |
| E09 | 数据和失败边界 | 首次空文件、并列、重启、无权限、损坏数据、重复保存、摘要与事件一致 | P09、P13 |
| E10 | 正式候选和交付 | 在两人各自的电脑上从学校 GitLab ZIP 解压、构建并运行关键流程。提交前在实验室桌面对最终 ZIP 重做关键检查，确认资源、路径和权限 | P15.3、P16.1、P17.1 |

先在 Swing 保留行为对照，再建立不依赖 GUI 的状态和规则，让 JavaFX 切片读取同一模型，最后接入完整场景和事件流程。每次记录旧位置、改动目的、新职责、用例和实际结果。JavaFX 负责输入与渲染，模型负责运动、碰撞、计分、胜负和回合状态，控制器把命令传给模型并协调场景。包依赖由视图与控制器指向模型，模型的规则无需知道窗口、控件或文件存储。资产、持久化与构建入口分别验证。随机、时间和文件依赖按真实测试需要隔离。临时兼容层由实际迁移和交付需要决定。

暂以 **point** 表示一次漏接触发的得分。**round** 和 **match** 的结束条件由两人在 P02/P06 确认，必要时问教师。先明确 SCORE 显示单回合或累计比分、最后一回合与比赛结束的关系、暂停和继续、重开、入榜和时钟归属，再据此验收。旧版没有弹窗，课程的回合定义需要单独确认。

## 6 新增与设计模式的最高档路线

目标是五项各有价值的新增、JavaFX MVC 加五种正确应用的 OO 模式，并有学术依据与实测证据。规范 §4 评 README 所列的前五个 distinct features 和前五种 distinct patterns。五种模式至少四种为模块讲授，MVC 单独展示。菜单、颜色与 SCORE 是核心要求。排行榜是规范明确列出的高分方向，它是否也可占五项创新中的一项，由团队按课程口径核对。

| 候选 | 独立玩家价值 | 必验内容 |
| --- | --- | --- |
| F1 排行榜与历史 | 跨场次比较玩家成绩与日期 | 验证排序、重启、首次使用、损坏文件及模式差异 |
| F2 可调难度电脑对手 | 单人可选择挑战，保留双人模式 | 两档以上有可观察的策略差异，能复现和对比，切换不串状态 |
| F3 比赛规则配置 | 不同局制改变策略和结束条件 | 合法及非法配置、胜负边界、重开、计分与说明一致 |
| F4 可组合临时效果 | 带来不同于基础玩法的操作决策 | 少量可见且独立的效果，验证组合、时效、顺序、重置和数值约束 |
| F5 对局统计与摘要 | 说明一场对局如何进行并支持复盘 | 用真实事件验证指标和跨局隔离，清楚区分 F1 的跨场次排名 |
| 备用方向 | 需要替代项且排期允许时评估有明确目标的训练关卡或短片段回放 | 先核对独立价值、数据和演示成本，再建 issue |

| 候选模式 | 对应问题及适用条件 | 核对证据 |
| --- | --- | --- |
| Strategy | F2 多种难度或人机行为需要共用控制契约 | 实际委托、可互换、保留双人，各策略有测试。Lecture 02 pp.4–8 |
| 自制 Observer | 分数、回合或统计事件确有多个独立消费者 | 本人实现注册、取消和通知，验证次序、重复注册、场景退出取消。JavaFX 自带监听可服务 UI，课程模式以自制协作为证据。Lecture 03 pp.17–21 |
| Decorator | F4 需要将独立效果组合到同一行为上 | 实际包装与委托、叠加、顺序、到期和重置。Lecture 02 pp.11–17 |
| Factory Method | 共用模式初始化流程，具体创建者需要决定控制或规则对象 | 指出创建者和子类覆盖的创建步骤。单个 switch 工厂或固定构造不足以体现这一模式。Lecture 03 pp.4–9 |
| Template Method | 有两种真实输出或流程，共享固定步骤并有实际变化步骤 | 先验证共同流程，再判断模板或普通组合。摘要和另一种输出都须有用途。Lecture 04 pp.18–22 |
| 备用 Adapter | 原有与新模型、存储或展示接口真实不匹配，适配层在最终版本有用途 | 展示实际转换和边界。最终移除的迁移辅助层不列为交付模式。Lecture 03 |

每种模式在 P14 核对实际问题、参与类和方法、调用关系、理由和代价、学术来源、回归证据。每项新增另核对用户操作、可见效果、关键实现位置、异常边界和演示。成员核实学术来源并自己说明。如果第五种模式缺少自然场景，M05 前评估备用模式与工时，以实际交付证据决定最终清单。

## 7 评分证据与最终交付

| 需求编号 | 计划中如何验收 |
| --- | --- |
| R01 原版基线 | M01 P01–P03，保留原版导入和两人运行记录 |
| R02 主界面、颜色、帮助 | M03 P07.1–P07.2，图片、START、OPTION、INFO、至少八色 |
| R03 回合比分 | M03 P07.3、P08.3，回合语义、SCORE 与计分一致 |
| R04 维护与缺陷修复 | M02–M03 P05、P06、P08，领域回归、职责和前后复现 |
| R05 Git 证据 | P01、各 issue、阶段复核及 P16，真实双人工作可追溯 |
| R06 正式交付 | M06–M08 P14–P17，源代码、README、图、Javadocs、MP4 和声明 |
| H01 JavaFX MVC | P06–P08，真实入口、分离职责及跨机回归 |
| H02 五种 OO 模式 | P05–P13 按实际需要评估，P14.1 核对五种与课程出处 |
| H03 排行榜历史 | P09，玩家姓名、日期、成绩、重启和错误处理 |
| H04 构建和 JUnit | P04、P05、P15.3，干净构建、实际断言与 ZIP 复测 |
| H05 五项独立新增 | P09–P13、P14.1，按 §6 核对真实实现和验证 |
| H06 学术与交付证据 | P14–P16，学术来源、术语、文档、测试和视频互相对应 |

| 项目 | 权重 | 最高档关注点和对应工作 |
| --- | --- | --- |
| Git 使用 | 30% | 持续且可解释的历史、恰当分支与合并、issue/label/milestone、清楚提交、适当 `.gitignore` 和真实双人证据。P01、各阶段、P16 |
| 重构 | 40% | 36–40 档考察正确 JavaFX MVC、至少五种不同 OO 模式、充分重构理由、准确术语及学术引用。P05–P08、P14 |
| 新增 | 10% | 五项独立功能有创造性、难度、清楚解释和理由。P09–P14 |
| 文档 | 10% | 高层类图包信息清楚，Javadocs 的契约与标签专业，README 组织和说明图清楚，测试计划与用例格式完整。P14、P15 |
| 视频 | 10% | 玩法、Git、文档、重构和新增说明完整，有清楚音频及字幕，两人贡献可辨。P16 |

该作业占课程 75%。阶段检查以任务单、规范与评分表为准。学校 GitLab 名称采用 `AE2DMS-CW-ID1-ID2`，必须 Private，`z2019017` 与 `z2025091` 都为 Maintainer。保留原版导入与后续演进的历史。

- 根目录 `README.md` 正文最多 1,000 词，测试用例和表格不计。代码标识、方法和文件用行内代码。说明运行环境、构建与启动、重大改动、前五项新增与前五种 OO 模式，以及实际测试结果。测试记录包含框架、目标、类型、环境、测试类、被测方法、输入、预期、实际。
- `diagram/` 的高层类图为 PDF，显示相关类、接口、包及关系。IDE 生成的 Javadocs 放 `javadocs/`，抽查公开契约、`@param`、`@return` 和其他适用标签。
- `video/` 的 MP4 最多 10 分钟，顺序为玩法演示 → Git → 文档、设计原则、模式和新增 → 个人贡献。希望计分的实现需明确呈现。两人本人完成视频、文字、字幕和说明。
- 两人完成并签署同一份声明，包含共同成绩确认与真实使用情况。各自将同一 PDF 交 Moodle 并核对回执。评分分工及扣分见规范 §§3、6 和协作指南。
- 从学校 GitLab 下载最终待交付提交的 ZIP，确认 `pong/`、README、类图、Javadocs、MP4 和项目计划可见。提交 Moodle 前在实验室桌面完成 P17.1 的解压、构建与运行验证，并登记实际结果。空目录须有文件才会出现在远程。

## 8 风险与决策记录

| 待确认 | 负责人 | 节点与下一步 |
| --- | --- | --- |
| 两位老师权限、IDEA 跟踪及学校仓库状态 | Yiwei 核对，Zihui 复核 | P01，以真实项目设置与追踪结果验收 |
| JavaFX 26.0.1、JDK、两台电脑的架构、构建网络 | Zihui 主责，Yiwei 复核 | M01 记录事实，M02 实测切片，M06 用学校 ZIP 验证候选。版本依据结果选择 |
| 回合定义、分数显示和数据入榜时机 | 两人 | M01–M02 约定，必要时询问教师，M03 用实际场景验收 |
| 原版缺陷优先级和复现范围 | Yiwei 主责，Zihui 复测 | M01 记录观察，M02 保留行为证据，M03 修复已确认项 |
| 五项功能和模式的独立性 | 两人 | M02 定候选，M04 核对证据，M05 冻结。有老师回复时留真实记录 |
| 课程资料或日期更新 | 两人 | 每周及提交前核对正式通知，及时更新排期 |

## 9 来源索引

| 文件 | 页数或形式 | 使用位置 |
| --- | --- | --- |
| [新版课程规范](../Requirement/Specification%20Sheet.pdf) | 11 页 | pp.1–5 旧版与仓库，pp.6–8 评分与功能，pp.8–9 保留评估分支与交付，pp.9–10 AI 使用范围，pp.10–11 扣分。第 11 页链接到详细规范 PDF |
| [任务单](../Requirement/issue_sheet.pdf) | 1 页 | 占比、日期、格式、GitLab 与 Moodle |
| [评分表](../Requirement/marking_rubric.pdf) | 1 页 | Exceptional 分档与证据 |
| [声明表](../Requirement/declaration_form.docx) | DOCX | 两人共用、签名、个人提交 |
| Lecture 01 - Export | 13 页 | pp.1–2、8–12 可维护性、维护类型、理解旧系统 |
| Lecture 02 - Export | 19 页 | pp.4–8、11–17 Strategy、组合、Decorator、YAGNI |
| Lecture 03 - Design Principles and Patterns 2 | 23 页 | pp.2–21 SOLID、Factory Method、Singleton、Adapter、Observer、MVC |
| Lecture 04 - Export | 26 页 | pp.3–24 行为保持、回归、Template Method、Pong 小步重构 |
| Lecture 05 - Refactoring Skills 2 | 22 页 | pp.2–14 气味与 IDE 检查，pp.19–20 Pong 记录和验证 |
| Lecture 06 - Export.pdf（Maintainable GUI Development (1/2)） | 26 页 | pp.4–6 界面一致性与状态反馈，pp.7–15 事件、JavaFX 启动与场景图，pp.16–21 布局、属性绑定、监听器与 lambda，pp.22–25 MVC 职责、Observer 与主从视图。供 JavaFX 迁移和界面审查时查阅 |

课件位于课程资料目录。原工作站路径为 `/Users/yiweizhang/Study/Slides/Year3Autumn/Developing Maintainable Software (COMP2059)/`。Lecture 05 的记录格式包含气味、位置、拟做改动、理由和验证。每条都需说明受影响的维护场景，并区分已复现缺陷、源码可证明的行为、待验证风险和结构气味。

## 10 当前状态与下一步

### M01 已核对的状态

| 事项 | 已核对状态 |
| --- | --- |
| GitHub | [M01](https://github.com/zyw0815/COMP2059-Pong/milestone/2) 已关闭。P01 `#5`、P02 `#7`、P03 `#8` 均已关闭。P01、P02 指派 Yiwei，P03 指派 Zihui。M01 通过 [MR #11](https://github.com/zyw0815/COMP2059-Pong/pull/11) 从 `develop` 合入 `main`，合并提交为 `889b961`。P02、P03 远程任务分支均保留 |
| 学校 GitLab | 用户提供的看板显示 P01 `#1`、P02 `#2`、P03 `#3` 均已关闭，MR 列表显示 `!1`、`!2`、`!3` 均已合并。本地缓存的 `origin/main` 上有 M01 合并提交 `a18f05c` 和更新后的验收标准，且仍有两条任务分支的远程跟踪引用。截图未显示 GitLab 里程碑本身的关闭状态 |
| 英文记录 | 两边的 `main` 均有 `Plan/plan.md` 和 `Plan/m01-baseline.md`。M01 记录可复现缺陷与环境阻塞，按实际处理阶段建立对应任务 |
| GitLab 本地跟踪检查 | `.idea/vcs.xml` 和 `pong/pong.iml` 仍被跟踪且命中本地忽略规则。这是本地副本的观察结果 |

| 任务 | GitHub | GitLab | 已完成与移交 |
| --- | --- | --- | --- |
| P01 | [Issue #5](https://github.com/zyw0815/COMP2059-Pong/issues/5) | Issue `#1` | 仓库设置和协作流程检查已关闭，README 和项目计划入口已建立 |
| P02 | [Issue #7](https://github.com/zyw0815/COMP2059-Pong/issues/7)、[MR #9](https://github.com/zyw0815/COMP2059-Pong/pull/9) | Issue `#2`、MR `!1` | 两人于 11 月 9 日各自运行原版 Swing。两台电脑均复现右球拍不可见，右拍操作和碰撞未验证。原版累加比分，无自动结束回合或比赛的规则 |
| P03 | [Issue #8](https://github.com/zyw0815/COMP2059-Pong/issues/8)、[MR #10](https://github.com/zyw0815/COMP2059-Pong/pull/10) | Issue `#3`、MR `!2` | 已汇总 macOS 和 Windows 环境。macOS 独立 JavaFX 窗口检查通过。Windows 已解析 JavaFX 模块，窗口启动待验证。Pong 的 Maven 干净构建及 JavaFX 启动留待后续任务 |

### 下一步

1. 等 Yiwei 确认启动 M02 后，两人确认阶段范围、分工和验收。GitHub 尚未创建 M02 或 P04 issue。本文件前面的日期和后续任务仍是候选排期。
2. 第一项候选是 P04。Zihui 主责，Yiwei 复测。按基线记录的约定，两人从同一 Pong 版本的干净检出使用同一 Maven 入口，确认 Maven 实际使用 JDK 26，并记录 macOS arm64 和 Windows x64 的构建结果。
3. 构建和测试入口就绪后，先补能区分原版行为与缺陷的回归检查，再逐项修复已确认的缺陷并复测，最后进入结构重构。右球拍不可见已有两台电脑的复现证据。其他源码风险按各自的证据核实，随后更新候选任务的顺序和验收边界。
