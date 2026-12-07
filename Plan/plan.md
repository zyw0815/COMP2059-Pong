# Project Plan

## [M01] Legacy Pong baseline and environment

**Planned dates:** 6–10 November 2026

### Goal

Establish a reproducible baseline for the original Pong game before refactoring.

### Planned work

- Yiwei Zhang will verify repository access, instructor roles, branches and ignore rules. After setup, he will run the original game and consolidate both gameplay observations in the baseline record.
- Zihui Zeng will review the setup, run the same baseline independently and consolidate the development environment findings from both computers.

### Tasks and issues

A task is a planned unit of work identified by a P number. Each row tracks one issue. A task can appear in several rows when its issues can be assigned and verified separately.

| Task | Issue | Scope | Assignment and review |
| --- | --- | --- | --- |
| P01 | Verify repository setup and development workflow | Check access, branches and tracked files. Initialise the README and project plan. | **Assignee:** Yiwei Zhang sets up the repository and documentation. **Reviewer:** Zihui Zeng independently verifies the acceptance checklist. |
| P02 | Record the original Pong gameplay baseline | Run the same baseline on both computers and document controls, boundaries, collisions, scoring, reset and exit in the baseline record. | **Assignees:** Both run the checks independently. Yiwei Zhang consolidates the observations and Zihui Zeng reviews them. |
| P03 | Verify both development environments | Document both members' development environments and outstanding build or JavaFX checks in the baseline record. | **Assignees:** Both record their own environments. Zihui Zeng consolidates the findings. Yiwei Zhang reviews them. |

P02 and P03 can proceed in parallel after P01 is verified and development starts. Both issues contribute to the [M01 baseline record](m01-baseline.md).

### Exit criteria

- Both members can launch the original game from the same baseline commit and have recorded their results.
- The team has compared gameplay observations and reviewed the shared baseline record, including how the original game awards points and whether it defines any round or match end conditions.
- The baseline record identifies the tested environments and any outstanding build or JavaFX checks.
- Reproducible defects and environment blockers are documented and carried forward to the milestone where they will be addressed.

## [M02] Reproducible build and legacy tests

**Planned dates:** 11–21 November 2026

### Goal

Establish a reproducible Maven build and a regression test baseline for the original Pong game before fixing legacy defects.

### Planned work

- Zihui Zeng will establish the Maven build and JUnit entry point, review tracked build output and machine-specific files, and check keyboard input and window lifecycle.
- Yiwei Zhang will establish the shared test plan, write regression tests for legacy gameplay, and consolidate the defect evidence. Both members will verify the build and tests on their own computers and review each other's results.


### Tasks and issues

| Task | Issue | Scope | Assignment and review |
| --- | --- | --- | --- |
| P04 | [P04.1] Verify a clean Maven build on both development machines | Verify that both computers can build and run the original Swing game from the same clean revision with Maven and JDK 26. | **Assignee:** Zihui Zeng records the shared build and Windows launch. **Reviewer:** Yiwei Zhang independently verifies the build and launch on macOS. |
| P04 | [P04.2] Establish a repeatable JUnit entry point | Establish a common Maven entry point for JUnit and verify test discovery, failure reporting and execution on both computers. | **Assignee:** Zihui Zeng sets up the test entry point and records the results. **Reviewer:** Yiwei Zhang repeats the checks on macOS and reviews the evidence. |
| P04 | [P04.3] Remove tracked build output and machine-specific metadata | Identify and remove tracked build output and local IDE metadata while retaining project sources, required build inputs and local settings. Repeat the clean build. | **Assignee:** Zihui Zeng reviews the tracked files and records the cleanup. **Reviewer:** Yiwei Zhang reviews the changes and verifies the clean checkout. |
| P05 | [P05.1] Establish the shared test plan | Create the shared test plan in `Plan/test-plan.md` and link it from this plan. Record objectives, environments, test case IDs, planned checks and actual results. | **Assignee:** Yiwei Zhang creates the shared test plan. **Reviewer:** Zihui Zeng reviews the coverage and environment details. |
| P05 | [P05.2] Characterise legacy movement, collision and scoring | Write repeatable checks for original movement, serves, collisions, scoring and reset. Record passing behaviour and defect reproductions separately. | **Assignee:** Yiwei Zhang writes the gameplay tests and consolidates the results. **Reviewer:** Zihui Zeng reviews the assertions and repeats relevant checks. |
| P05 | [P05.3] Reproduce legacy input and window lifecycle issues | Check keyboard input, focus, repeated start and reset, and window closure. Record reproducible issues and the environments used. | **Assignee:** Zihui Zeng consolidates input and lifecycle findings. **Reviewer:** Yiwei Zhang runs the corresponding macOS checks and reviews the evidence. |
| P05 | [P05.4] Review legacy defect evidence before starting fixes | Review gameplay and lifecycle evidence. Prioritise confirmed legacy defects and record the remaining verification needed for the next milestone. | **Assignee:** Yiwei Zhang consolidates the defect evidence and handoff. **Reviewer:** Zihui Zeng reviews the build, input and lifecycle evidence. |

The Pong Maven project is in `pong/`. The [shared test plan](test-plan.md) explains how to build and run it, and records the test cases, execution results and follow-up checks.

P04.1 comes first. P04.2, P04.3 and P05.1 can start once the clean build is verified. P05.2 and P05.3 can run in parallel after P04.2 and P05.1. P05.4 follows both and records the handoff to legacy defect fixes.

### Exit criteria

- Both members can build and run the original Swing game from the same clean revision using the same Maven entry point and JDK 26 on macOS arm64 and Windows x64.
- Both members can run the same JUnit suite and distinguish passing regression checks from documented defect reproductions.
- The shared test plan records test scope, planned checks and actual results. Reproducible defects have evidence for the next milestone, and unverified cases have clear follow-up checks.

### Outcome

M02 was integrated on 22 November 2026. Clean Maven builds and launches were recorded on macOS and Windows. Both development computers reported 118 JUnit invocations, with 94 passes and the same 24 legacy assertion failures. P05.4 recorded the confirmed defects, agreed rules and remaining checks in the [shared test plan](test-plan.md).

## [M03] Confirmed legacy defect fixes

**Planned dates:** 22–27 November 2026

### Goal

Fix and verify the confirmed defects in the original Swing game so that M04 can use the corrected behaviour as its refactoring baseline.

### Planned work

- Yiwei Zhang will set up the automated Maven build check and address paddle placement, playfield bounds, collision handling, scoring and serve timing. Zihui Zeng will review the changes and repeat the affected checks.
- Zihui Zeng will correct directional speed limits and verify serves. He will also reproduce and address keyboard, focus and window lifecycle defects and correct paddle movement in short playfields. Yiwei Zhang will review the changes and repeat the corresponding macOS checks.

### Tasks and issues

| Task | Issue | Scope | Assignment and review |
| --- | --- | --- | --- |
| P06 | [P06.1] Add automated Maven build checks | Run the Maven compilation check on MRs and on develop. Record the runner and JDK used. | **Assignee:** Yiwei Zhang configures CI and records the runs. **Reviewer:** Zihui Zeng checks the trigger and results. |
| P06 | [P06.2] Restore the right paddle and align the playable bounds | Restore the visible right paddle. Verify playable bounds, the serve centre, paddle movement and an aligned rebound. | **Assignee:** Yiwei Zhang fixes placement and records the affected checks. **Reviewer:** Zihui Zeng repeats them on Windows. |
| P06 | [P06.3] Resolve verified startup, reset and close lifecycle defects | Reproduce startup, reset and close problems. Check repeated start, timer activity after disposal and a fresh launch. | **Assignee:** Zihui Zeng reproduces and addresses confirmed lifecycle faults. **Reviewer:** Yiwei Zhang repeats the affected checks on macOS. |
| P06 | [P06.4] Correct directional speed limits and verify serves | Apply the six-pixel movement limit for either direction on each axis and preserve the four serve directions. | **Assignee:** Zihui Zeng fixes the limit and records the before-and-after results. **Reviewer:** Yiwei Zhang checks the rule and repeats the affected tests. |
| P06 | [P06.5] Resolve reproducible collision stalls and contact errors | Verify that controlled overlaps terminate and check valid, missed and wrong-way contacts against the agreed rules. | **Assignee:** Yiwei Zhang fixes the reproduced contact and termination problems. **Reviewer:** Zihui Zeng reviews the contact rules and regression results. |
| P06 | [P06.6] Correct scoring and serve transition defects | Award one point to the opponent of the crossed scoring line and verify ball replacement and the next serve. | **Assignee:** Yiwei Zhang fixes scoring and records the serve and reset checks. **Reviewer:** Zihui Zeng verifies both scoring sides and serve timing. |
| P06 | [P06.7] Fix reproduced keyboard and focus defects | Reproduce the reported key sequences and verify independent controls and focus recovery. | **Assignee:** Zihui Zeng records the Windows results and fixes reproduced faults. **Reviewer:** Yiwei Zhang repeats the affected checks in the macOS game window. |
| P06 | [P06.8] Correct paddle movement in short playfields | Keep oversized paddles at the upper boundary when they cannot fit. Move one pixel in the requested direction when the calculated step is zero and room remains. Recheck ordinary movement and TC-004.15 and TC-004.17. Strengthen TC-006.38 for next-tick scoring after wall contact and TC-009.18 for held A/Down input during the serve wait. | **Assignee:** Zihui Zeng fixes the movement, extends the regressions and records Windows results. **Reviewer:** Yiwei Zhang repeats the affected checks on macOS. |

P06.1, P06.2, P06.4 and the reproduction work in P06.3 can start in parallel. P06.5 and P06.6 start after P06.2 verifies the right paddle position. The two-paddle desktop checks in P06.7 use the corrected placement. P06.8 was scheduled for 26–27 November after P06.2 verified the supported playfield bounds. Both members recorded the P06.8 checks under the existing case IDs in the [shared test plan](test-plan.md).

The first CI check compiles the game and test sources. The full JUnit suite becomes a required check once it passes consistently in CI.

### Exit criteria

- The original Swing game builds and runs on macOS and Windows. The CI pipeline records a Maven compilation result for MRs targeting develop and for updates to develop.
- Each confirmed defect addressed in this milestone has a before-and-after result and a regression check in Plan/test-plan.md. The reviewer verifies the relevant behaviour before the fix is accepted.
- Remaining observations have a recorded result or a follow-up check. The verified Swing behaviour and the latest test results are available for M04.

### Outcome

Verification finished on 28 November 2026, one day after the planned end date. The team verified the fixes for paddle placement and movement, ball speed and contact handling, scoring and delayed serves, keyboard input, and window cleanup. The [shared test plan](test-plan.md#completed-checks) records the original failures and the results after the fixes. The automated Maven check compiled the game and test sources.

On Windows, all 44 focused checks and all 143 JUnit invocations passed through Maven. Desktop checks also passed for both players’ controls, paddle limits, Reset and restart, and window closure. All 143 JUnit invocations also passed on macOS using IntelliJ IDEA. The corrected Swing behaviour provides the regression baseline for M04.

## [M04] Behaviour-preserving refactoring and JavaFX MVC

**Planned dates:** 29 November–3 December 2026

### Goal

Use the verified M03 Swing build as the regression baseline. Separate game rules and session state from the user interface, then migrate the original two-player game to JavaFX MVC.

### Planned work

- Yiwei Zhang will enable the full JUnit suite in CI, isolate the sessions, separate model responsibilities, remove verified unused paths and address static-analysis findings in production and test code. He will review the JavaFX integration on macOS and address the stepped paddle input reported during desktop play.
- Zihui Zeng will review the model and CI changes, verify the JavaFX build and migrate the playable flow. Both members will run the integrated game and record their own results.

### Tasks and issues

| Task | Issue | Scope | Assignment and review |
| --- | --- | --- | --- |
| P07 | [P07.1] Run the full JUnit regression suite in CI | Replace the compile-only pipeline with a clean headless Maven test run and verify the triggers. Record the 143-invocation baseline before model changes. | **Assignee:** Yiwei Zhang configures CI and records the baseline. **Reviewer:** Zihui Zeng checks the triggers and runner results. |
| P07 | [P07.2] Isolate game sessions from Swing components | Isolate playfield bounds, ball, paddles and score in each session. Remove global score lookups and compare the two-session checks before and after. | **Assignee:** Yiwei Zhang owns the model interface and isolation checks. **Reviewer:** Zihui Zeng checks isolation and reviews the JavaFX integration interface. |
| P07 | [P07.3] Separate game rules from timing and lifecycle callbacks | Separate contact processing, scoring and state changes from timers and cleanup. Recheck event order, accumulated travel limits, the serve wait and restart. | **Assignee:** Yiwei Zhang refactors the model and records the results. **Reviewer:** Zihui Zeng reviews the timing and lifecycle contracts. |
| P07 | [P07.4] Separate geometry, input bindings and presentation settings | Encapsulate model geometry and separate player actions, key bindings, gameplay parameters and styles. Preserve placement, movement, controls and defaults. | **Assignee:** Yiwei Zhang owns model geometry and input actions. **Reviewer:** Zihui Zeng checks the presentation and keyboard interfaces. |
| P08 | [P08.1] Verify a JavaFX slice against the Pong model | Run a JavaFX table backed by the isolated model. Verify real state rendering, keyboard input and score updates from a clean build on both computers. | **Assignee:** Zihui Zeng builds the JavaFX slice. **Reviewer:** Yiwei Zhang repeats the launch and model integration checks on macOS. |
| P08 | [P08.2] Migrate the playable legacy flow to JavaFX MVC | Migrate the complete two-player flow. Verify physical input, gameplay, application-thread responsibilities and cleanup on macOS and Windows. | **Assignee:** Zihui Zeng owns the migration and Windows checks. **Reviewer:** Yiwei Zhang reviews MVC boundaries and repeats the macOS checks. |
| P07 | [P07.6] Replace stepped paddle input with continuous movement | Record the large first step and repeat delay, then use bounded elapsed-time movement in the JavaFX session. Verify consistent travel, controls, bounds, serve waiting and cleanup. Preserve the historical Swing input contract. | **Assignee:** Yiwei Zhang implements the input change and records macOS results. **Reviewer:** Zihui Zeng reviews the contract and repeats the Windows checks. |
| P07 | [P07.5] Clean up legacy paths and resolve static-analysis findings | Review production and test code with IntelliJ IDEA and SonarQube for IDE. Check callers before removing obsolete paths, retain effective regression assertions, clarify names and contracts, and simplify complex collision methods without changing behaviour. | **Assignee:** Yiwei Zhang records the scan baseline, performs focused cleanup and verifies macOS results. **Reviewer:** Zihui Zeng reviews caller checks, warning dispositions and Windows regressions. |
| P08 | [P08.3] Review MVC boundaries and capture class diagram inputs | Review actual MVC dependencies, design choices and class-diagram inputs against the accepted JavaFX build. | **Assignee:** Yiwei Zhang consolidates the model, diagram and verification records. **Reviewer:** Zihui Zeng checks the design/documentation and confirms that existing Windows evidence remains applicable. |

P07.1 comes first. After P07.2 establishes the session interface, P08.1 can proceed while P07.3 and P07.4 separate the model responsibilities. P08.2 follows the model work and the JavaFX slice. P07.6 addresses the stepped paddle movement reported during the JavaFX desktop review before P07.5 reviews superseded paths and static-analysis findings. P08.3 then reviews the integrated build and prepares evidence for later features and the final class diagram.

P07.6 was added on 2 December as a behaviour change, separate from refactoring. Desktop acceptance established 600 px/s movement and a 50 ms input-recovery limit. P07.5 was expanded on 3 December to include production/test scans, retirement of the accepted migration's Swing entry points and consolidation of tests around live model/controller APIs. Preserve effective assertions and historical TC results rather than a fixed test count.

The [shared test plan](test-plan.md#p075-cleanup-and-static-analysis-checks) holds scan settings, caller/removal checks, warning dispositions, coverage migration and actual macOS/Windows results. It also records the M03 baseline. The P07.5 and P08.3 MRs hold the design decisions and trade-offs. Supporting academic references will be consolidated and checked against the implementation in the final README. P08.3 is a documentation-only review of the accepted JavaFX inputs: retain the original verification dates and investigate new gaps with targeted checks. Update Javadoc with any later public-contract changes.

### Exit criteria

- CI runs the full headless Maven test suite for changes to develop. The test plan records the baseline run, affected regressions and desktop checks.
- Two sessions with different bounds remain independent. The model can be tested without launching a user interface and preserves the verified gameplay and lifecycle rules.
- The original two-player game builds and runs through the JavaFX entry point on macOS and Windows. Both members verify paddle controls, scoring, Reset, restart and closure.
- The P07.6 JavaFX paddles move continuously without the former large initial jump or repeat delay. Both members verify the accepted speed, independent controls, bounds and lifecycle behaviour.
- P07.5 completes full production and test scans under the recorded inspection settings, with zero code errors and no unresolved valid warnings. Any remaining false positives or justified exceptions are listed explicitly rather than reported as zero warnings. The clean build, full JUnit suite, Javadoc checks and affected macOS and Windows desktop checks pass.
- The design record identifies actual MVC responsibilities and dependencies. It links significant design decisions to source locations and regression evidence for the final class diagram. Supporting academic references are deferred to the final README.

### Outcome

P07.1–P07.6 and P08.1–P08.3 are integrated into develop. JavaFX is the sole supported entry point for the two-player game. Each session owns its model state and bounds; gameplay and collision rules are separated from interface rendering, input binding and timing. P07.6 established continuous paddle movement at 600 px/s with a 50 ms input-recovery limit. The [shared test plan](test-plan.md#m04-verification-summary) retains the verification results and original failures.

P07.5 retired the Swing launcher, components, timers and superseded compatibility APIs after checking callers and migrating effective assertions to the live model/controller interfaces. The consolidated suite contains 132 invocations; historical cases and results remain in the test plan. The recorded production/test scans, strict Javadoc checks and affected macOS/Windows desktop checks passed. Framework entry points and the non-blocking macOS shutdown diagnostic retain their documented treatment and follow-up conditions.

Zihui approved the P08.3 design and documentation for integration. The post-merge develop CI passed all 132 invocations, with zero failures, errors or skips. All 21 source, test and Maven inputs remain identical to accepted P07.5, so the existing Windows evidence retains its original dates and scope. The P08.3 MR provides the design decisions and class-diagram inputs. The full-suite workflow covers MRs targeting develop or main and pushes to either branch.

The next stage first refactors existing Pong with the selected OO patterns, then develops the required screens and selected features. The final class-diagram PDF and delivery documentation follow that implementation; they are not completed by this milestone.

## [M05] Pattern-based refactoring, game features and acceptance

**Planned dates:** 3–9 December 2026

### Goal

Refactor the accepted JavaFX Pong flow using five course-taught OO patterns, then deliver the required screens, score history and five selected game additions. Keep the original local two-player Pong playable and distinguish structural changes from new rules and modes.

### Planned work

- Yiwei Zhang will coordinate and consolidate the five P09.1 refactoring boundaries and their verification evidence, own the complete P09.4 scoring/countdown/UI and ball-feel work, and implement computer control, cooperative paddles and power-up effects. He will consolidate the regression evidence and scope review.
- Zihui Zeng will independently review the input and page-creation refactoring and lead home/options/info screens, navigation and score persistence. He independently reviews P09.4 and records its affected Windows checks. He will own Breakout levels and the boss battle, including gameplay rules, tests and UI integration. Both members will review each other's changes and record affected desktop checks on their own computers.

### Tasks and issues

The scope below was agreed on 6 December. All 11 issues were opened under M05 on the same date, with one assignee, explicit review responsibilities and the M05/category labels. The planned start and due dates recorded with each issue fall on 6–9 December. The milestone retains its original 3–9 December planning window; these dates do not imply implementation or acceptance is complete.

**P09.1 progress, 6 December:** all five existing-code boundaries are integrated into develop following Zihui Zeng's formal approval. The clean macOS suite passes 155 invocations; strict Javadoc, complete scans with explicit warning dispositions and affected JavaFX checks are recorded in the [test plan](test-plan.md#p091-macos-refactoring-checks). Zihui Zeng independently reviewed all five collaborations and confirmed that his Windows results from 6 December remain applicable to the identical 33 production/test/Maven inputs, retaining their original date, methods and scope. He also reported 26 targeted tests passing with no failures, errors or skips. [TC-017.1–TC-017.5 are Pass](test-plan.md#p091-windows-verification-and-independent-review). The [post-merge develop CI](test-plan.md#p091-integration-result) passed all 155 tests with zero failures, errors or skips. This completes P09.1 only; the remaining M05 tasks require separate implementation and acceptance.

**P09.4 progress, 8 December:** the single-game scoring, three-second waits, opening input lock, SCORE presentation, game menus and accepted ball-speed profile are integrated into develop. Yiwei confirmed macOS gameplay/presentation and Zihui completed the independent review and Windows checks. TC-012.4 and its thirteen subcases are Pass. The MR and post-merge develop CI each passed all 190 tests with zero failures, errors or skips; the tested implementation is unchanged. The task Issue is closed and its assessment branch is retained. See the [integration result](test-plan.md#p094-integration-result). P09.3 and the remaining M05 additions retain their separate acceptance requirements.

| Task | Issue | Scope | Assignment and review |
| --- | --- | --- | --- |
| P09 | [P09.1] Apply five taught OO patterns to the existing Pong flow | Refactor existing collision queries with Strategy, score updates with an explicit project-defined Observer, JavaFX input conversion with Adapter, existing page creation with Factory Method, and the shared page-display sequence with Template Method. Keep these changes in one issue, branch and MR, with focused, independently verified commits. Preserve behaviour and explain each pattern's distinct participants, collaboration and maintenance benefit. | **Assignee:** Yiwei Zhang consolidates the five-boundary implementation and evidence. **Reviewer:** Zihui Zeng independently reviews the implementation, particularly input/page ownership, and records Windows verification. Actual implementation assistance and review contributions are recorded separately. |
| P09 | [P09.2] Build the required home screen and mode navigation | Provide MAIN with a game image, START, OPTION and INFO. START reaches a playable game; mode selection preserves classic local two-player Pong and exposes only implemented modes. Verify return, replacement and closure. | **Assignee:** Zihui Zeng owns screens and navigation. **Reviewer:** Yiwei Zhang checks the full flow and session boundaries. |
| P09 | [P09.3] Add background options and accurate game instructions | Offer at least eight background colours that apply to the intended screens. INFO describes the actual controls, rules and completion conditions; settings and instructions match the selected mode. | **Assignee:** Zihui Zeng implements options and instructions. **Reviewer:** Yiwei Zhang verifies application and accuracy. |
| P09 | [P09.4] Define round completion and display the required score popup | Implement the agreed rally/point, 11-point win-by-two game and default single-game match rules; point-by-point SCORE, three-second opening and post-point countdowns, a final result and ball-feel changes. Verify New Game, return to MAIN, focus and closure. See the detailed rules below. | **Assignee:** Yiwei Zhang owns rules, all countdown/SCORE/completion UI, ball feel, tests and macOS verification. **Reviewer:** Zihui Zeng independently reviews the implementation and records affected Windows verification. |
| P10 | [P10.1] Add single-player classic Pong with selectable computer difficulty | Play classic Pong against a computer through the supported control interface. Provide two initial difficulty levels with observable, tested differences in reaction or movement. Agree their parameters before coding, keep movement bounded and preserve local two-player play. Support optional power-ups after P14.1. | **Assignee:** Yiwei Zhang owns computer control and its tests. Zihui Zeng integrates difficulty selection and feedback. **Reviewer:** Zihui reviews the controller; Yiwei checks the UI integration. |
| P11 | [P11.1] Add front-and-rear local cooperative paddles | Give two human players independent paddles on the same side, one ahead of the other, so the rear paddle can rescue a missed ball. Agree layout, controls, simultaneous-contact handling and shared score/lives before coding. Deliver cooperation in Breakout, with the same contract reusable by the boss battle. | **Assignee:** Yiwei Zhang owns cooperative rules and input behaviour. Zihui Zeng integrates controls and feedback. **Reviewer:** Zihui reviews the model; Yiwei checks the UI integration. |
| P12 | [P12.1] Add fixed-layout Breakout challenge levels | Add Breakout alongside Pong, initially with two or three fixed layouts. Agree brick scoring, lives, progression, retry and completion rules. Verify collisions, one-time brick removal, missed balls, transitions and clean restart; connect cooperation after P11.1. | **Assignee:** Zihui Zeng owns level rules, gameplay tests, selection and result feedback. **Reviewer:** Yiwei Zhang reviews shared collision contracts, progression and the cooperative integration boundary. |
| P13 | [P13.1] Add a distinct Breakout boss battle | Build one boss encounter on the Breakout flow, playable solo or cooperatively. Give the boss health, one distinct avoidable attack and independent win/loss conditions; verify damage, defeat, failure, retry and cleanup. A larger ordinary brick alone does not satisfy this scope. | **Assignee:** Zihui Zeng owns boss rules, behaviour tests, feedback and navigation. **Reviewer:** Yiwei Zhang reviews damage/completion rules, cooperative compatibility and cleanup. |
| P14 | [P14.1] Add optional power-up play to classic Pong | Start with temporary paddle-extension and slow-ball effects. Agree spawn/catch rules, effect strength, duration and repeat handling; verify activation, expiry, bounds, scoring and restoration on Reset or exit. Support local two-player and computer-opponent Pong. Complex stacking and multi-ball are outside the initial scope. | **Assignee:** Yiwei Zhang owns effects and controlled-time tests. Zihui Zeng integrates the option and active-effect feedback. **Reviewer:** Zihui reviews the model; Yiwei checks the UI integration. |
| P15 | [P15.1] Store and display high scores and match history | Provide the stated higher-mark scoreboard/history with player name, date, mode, rules, difficulty or player configuration where relevant. Compare only compatible results. Verify file persistence, ties, empty/corrupt/unwritable data and one-time saving of a completed result. | **Assignee:** Zihui Zeng owns storage and display. **Reviewer:** Yiwei Zhang checks comparability, failure behaviour and gameplay integration. |
| P16 | [P16.1] Verify M05 refactoring and features and freeze the release scope | Review the five actual pattern implementations separately from MVC, required screens, score history and the five additions. Verify each feature and their supported combinations, retained Pong behaviour, scans, Javadoc, CI and affected macOS/Windows flows. Freeze the demonstrated scope and carry any unfinished item explicitly. | **Assignee:** Yiwei Zhang consolidates scope and evidence. **Reviewer:** Zihui Zeng reviews the complete result. Each records their own runtime checks and contribution. |

Responsibilities were rebalanced on 6 December: Yiwei Zhang is the assignee for six issues and Zihui Zeng for five. Breakout levels and the boss battle transfer to Zihui as complete gameplay/test/UI tasks, not just coordination. For P09.1, Yiwei consolidates the implementation and evidence, while Zihui provides independent review and Windows verification. P16.1 retains joint verification.

P09.1 uses the accepted M04 build and precedes behaviour additions. P09.2 follows it; P09.3 and P09.4 follow the shared navigation contract. P10.1 and P12.1 can proceed in parallel once navigation and round semantics are agreed. P12.1 accepts the single-player Breakout baseline without waiting for cooperation. P11.1 then adds and accepts cooperation in that flow; P13.1 follows both P12.1 and P11.1. P10.1 accepts the computer-only Pong baseline; P14.1 follows the shared rule boundary and accepts the optional computer-plus-power-up integration after P10.1. P15.1 starts once completed-result and comparability rules are agreed, then integrates each delivered mode. P16.1 follows all work selected for release.

The five additions are computer-opponent Pong, front-and-rear cooperation, power-up play, Breakout challenges and the boss battle. Power-ups can combine with computer-opponent Pong; cooperation is supported in Breakout and the boss battle. Required screens and score history are separate tasks, not substitutes for these five additions. Parameter choices and new rules are agreed in their own issues before implementation.

P09.1 targets existing behaviour only. Strategy must delegate real contact-query algorithms through a common contract; method extraction alone is not enough. Observer includes explicit registration, cancellation and notification. Factory Method requires concrete creators overriding a creation step; Template Method must have a meaningful common sequence with different page steps. Adapter makes the existing JavaFX-to-logical-control conversion explicit. Record actual evidence and trade-offs rather than claim implementation from these planned names. Significant design reasons belong in the relevant MR; academic references are checked against the final implementation in the README.

#### P09.4 rules and delivery agreed on 7 December

These are the accepted behaviour changes; implementation checks and cross-platform acceptance are recorded in the [test plan](test-plan.md#p094-single-game-and-menu-revision). In classic Pong, a **round/rally** runs from a serve to a miss and awards one point to the opponent of the missed side. A **game** ends at 11 or more points with a lead of at least two; 10:10 continues until that lead is reached, without a score cap. A **match** consists of one game: its winner also wins the match. These scoring rules do not impose table-tennis service or side-changing rules on Pong.

| Area | Agreed behaviour |
| --- | --- |
| Opening countdown | On Play or New Game, show the table beneath a full-playfield translucent overlay with 3, 2, 1 and GO. Keep this overlay within the playfield, enlarge its explanatory text, and retain the existing countdown digits and three-second duration. Ball and paddles stay still until it finishes; opening key presses are ignored rather than queued. Ordinary post-point waits still allow paddle movement. |
| Point SCORE | After each completed rally, show a temporary SCORE panel above the table with the scoring player and updated cumulative game score, including the game-winning and match-winning points. There is no permanent in-game score strip; the popup is separate from game/match completion. |
| Ordinary next serve | After a non-terminal point, show the next-serve countdown (3, 2, 1, GO) and wait three seconds in total, replacing the earlier 1.5-second delay. SCORE and the countdown share this interval, including the popup entrance, display and exit animations; no confirmation click or extra consecutive wait is required. Resume the ball only after the countdown has finished and SCORE is fully hidden. If rendering is delayed, defer the serve rather than start behind the popup. |
| Game and match completion | Stop play after the single game and show the winner and final point score in a full-window result overlay. Use the same dimmed/blurred backdrop and enlarged action sizes as the pause menu, including coverage of the bottom-right hint. Offer New Game or Exit to Main Menu. New Game closes the previous session, clears all point/game counts and held input, resets ball and paddles, and starts a fresh three-second opening countdown. There is no Next Game step in classic Pong. |
| Match configuration | Capture a one-game format at match creation. Explicit longer odd formats may remain supported by the model for future settings, but classic Pong currently always uses one game. A later settings change must affect new matches only; the selector is deferred. |
| In-game menu | Esc toggles the menu. Keep only Resume, New Game and Exit to Main Menu inside this single menu. New Game consolidates the previous Reset/Start restart workflow, preserving score clearing, ball/paddle reset and stale-callback cleanup. Use larger, clearly spaced menu text and buttons. Cover the complete game content area with a dimmed, blurred backdrop, including the bottom-right Esc hint; remove separate Reset, Start Game and application Exit menu entries. Keep application Exit on MAIN and title-bar closure. There is no permanent top score or paddle-control strip; keep a small Esc pause hint during play. While open, freeze the ball, paddle input, countdown and SCORE animation; closing resumes the remaining time and clears held input. INFO explains the controls. |
| Ball feel | The profile accepted on both development computers uses initial components of ±3 px per 10 ms tick (about 424 px/s total), adds 30 px/s per valid paddle rebound and caps total speed at 780 px/s. Wall contacts do not accelerate the ball; corner rebounds preserve speed magnitude. Each new serve restores the initial profile. Acceptance and controlled checks are recorded in the test plan. |

Yiwei Zhang owns the complete P09.4 delivery: model rules, countdowns, SCORE and completion UI, ball-speed changes, tests and macOS checks. Zihui Zeng independently reviews the changes and verifies affected behaviour on Windows. Keep ball-speed changes in a separate focused commit from scoring/completion. TDD remains limited to the selected completion conditions and single completion notifications; UI presentation and feel use affected automated/desktop checks. Verify New Game, focus loss, return to MAIN and title-bar closure during countdowns and result displays, including cancellation of stale callbacks. Preserve the existing 600 px/s paddle movement and 50 ms input-recovery cap.

**Testing approach agreed on 6 December.** TDD is required only for these selected core rules, not for every new feature:

- **P09.4:** the agreed rally/game/match completion conditions and single completion notifications, including one SCORE notification for each completed rally.
- **P14.1:** temporary-effect activation, expiry and restoration on Reset or exit.
- **P15.1:** saving a completed result once, without duplicate writes on repeated callbacks or navigation.

For these rules, use a genuine failing test, the smallest passing implementation, then refactoring and regression; record the actual results. Other features may be developed directly, without first creating or changing tests. Run the retained suite and affected desktop checks afterward, and add or update coverage when needed for the agreed behaviour. Layout, colours and animation presentation use visual and GUI checks. Preserve existing tests and historical evidence; do not relabel implementation-first work as TDD. Extending the selected TDD scope requires agreement.

Each task branch will add its concrete checks and actual results to the [test plan](test-plan.md). Existing TC IDs, actual results and retired-case history remain available as the regression baseline.

### Exit criteria

- Five distinct, correctly applied OO patterns have implementation and regression evidence in P09.1. MVC is explained separately. Structural commits preserve collision geometry and ordering, scoring, whole-pixel defaults, session isolation, 600 px/s input, the 50 ms input-recovery cap and 1500 ms serve waiting.
- MAIN, START, OPTION with at least eight working background colours and INFO satisfy the agreed flow. P09.4 shows SCORE once per completed rally, uses three-second opening and post-point countdowns, 11-point win-by-two single-game matches, and verifies separate completion, restart and accepted ball feel.
- Each of the five additions is independently playable and demonstrable. Computer difficulty has two actual behaviours; power-ups work in local and computer-opponent Pong; the front-and-rear team works in Breakout and against the boss. The original local two-player Pong remains playable without these options.
- High scores/history preserve the identifying result details, compare compatible results and handle file failures without breaking play or duplicating completed results.
- The clean Maven suite, CI, strict Javadoc and full production/test scans pass under the recorded rules and thresholds. List justified exceptions explicitly. Both members record affected runtime and lifecycle checks, including cross-mode cleanup. Historical M04 runs do not count as execution of new M05 cases.
- P16.1 records actual pattern/feature scope, limitations, contributions, verification and remaining work. M06 receives a stable candidate for three-environment ZIP checks; final class-diagram and README work remains with M07.

## Maintaining this plan

Add issues under the relevant milestone when they are opened. Log changes to scope, responsibilities or dates with the reason and the associated issue. At the end of each milestone, record the verified outcome and carry any unfinished work forward explicitly. Append the next milestone and its confirmed tasks as work is planned.
