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

The post-merge develop CI passed all 132 invocations, with zero failures, errors or skips. All 21 source, test and Maven inputs remain identical to accepted P07.5, so the existing Windows evidence retains its original dates and scope. The P08.3 MR provides the design decisions and class-diagram inputs. The full-suite workflow covers MRs targeting develop or main and pushes to either branch.

The next stage first refactors existing Pong with the selected OO patterns, then develops the required screens and selected features. The final class-diagram PDF and delivery documentation follow that implementation; they are not completed by this milestone.

## [M05] Pattern-based refactoring, game features and acceptance

**Planned dates:** 3–10 December 2026

### Goal

Refactor the accepted JavaFX Pong flow using five course-taught OO patterns, then deliver the required screens, score history and five selected game additions. Keep original local two-player Pong playable and distinguish structural refactoring from new gameplay. After P09.4, complete three serial issues rather than parallel feature branches.

### Planned work

- Yiwei Zhang owns P10.1 computer-opponent Pong, difficulty selection and four temporary power-up effects, including their UI and verification. He then reviews Zihui's complete P11.1 delivery.
- Zihui Zeng owns P11.1 solo/cooperative Breakout progression, power-up integration and one distinct boss encounter, including rules, UI and verification. He reviews Yiwei's P10.1 and P12.1 deliveries.
- Yiwei Zhang owns P12.1 local CSV history/rankings, at least eight working background colours, final instructions and integrated M05 acceptance. Both members record their own affected desktop checks and review the other member's changes.

### Tasks and issues

The remaining scope was consolidated on 8 December to reduce handovers and competing changes.

| Task | Issue | Scope | Assignment and review |
| --- | --- | --- | --- |
| P09 | [P09.1] Apply five taught OO patterns to the existing Pong flow | Completed existing-code Strategy, Observer, Adapter, Factory Method and Template Method refactoring, with distinct collaboration and regression evidence. MVC is explained separately. | **Assignee:** Yiwei Zhang consolidated implementation and evidence. **Reviewer:** Zihui Zeng independently reviewed all five collaborations and verified Windows behaviour. Actual implementation assistance and review contributions are recorded separately. |
| P09 | [P09.2] Build the required home screen and mode navigation | Completed MAIN/game image, START, OPTION/INFO destinations, live preview and clean navigation/session ownership. | **Assignee:** Zihui Zeng. **Reviewer:** Yiwei Zhang. |
| P09 | [P09.4] Define round completion and display the required score popup | Completed single-game scoring, three-second waits, opening input lock, SCORE, menus, final result and accepted ball feel; the detailed contract remains below. | **Assignee:** Yiwei Zhang. **Reviewer:** Zihui Zeng. |
| P10 | [P10.1] Add computer-opponent Pong and four power-up effects | Completed two selectable computer difficulties and optional four-effect item play in solo and local two-player Pong, with moving pickups, next-hit charges, aligned menus and isolated home demonstrations. Retired multi-game APIs with effective single-game coverage preserved. | **Assignee:** Yiwei Zhang delivered rules, selection, presentation, tests and macOS checks. **Reviewer:** Zihui Zeng completed independent review and Windows verification. |
| P11 | [P11.1] Add solo and cooperative Breakout progression with a boss encounter | One visible Boss across three phases: first shield formation, moving shield formation with attacks, then exposed core. Solo and same-side rear/forward cooperation share lives and results, with optional existing power-ups. Deliver rules, presentation, retry and navigation together. | **Assignee:** Zihui Zeng owns implementation, tests and Windows checks. **Reviewer:** Yiwei Zhang reviews geometry, cooperation and damage/progression and records macOS checks. |
| P12 | [P12.1] Add local rankings, history and background settings and verify M05 | Local CSV history, compatible ranking groups, at least eight applied background colours, accurate mode instructions and complete feature/pattern/quality acceptance. Optional sound, animation and minor UI polish follow mandatory work. | **Assignee:** Yiwei Zhang owns storage, UI, settings and acceptance evidence. **Reviewer:** Zihui Zeng independently reviews; both members verify the complete candidate on their own computers. |

**Serial dependencies.** P09.4 -> P10.1 -> P11.1 -> P12.1. Begin each implementation only after its predecessor has been reviewed, accepted and merged into develop; create its branch from that updated develop. The other member reviews and tests the active task rather than developing the next one. Keep focused commits inside one issue, branch and MR per delivery.

**P10.1 agreed implementation scope.** Select Two players or Vs Computer, difficulty and optional power-ups on Game Mode before Play. Easy follows ball positions delayed by 110 ms at 600 px/s. Hard predicts wall-reflected arrivals from observations delayed by 110 ms at 600 px/s: 10% of incoming flights receive a stable 90–130 px target error, while the other 90% receive no added random offset. Easy has no random target-error rule. The menu shows only Easy and Hard; the parameter/behaviour subtitle is hidden for both. This is a target-selection probability, not a guaranteed missed-return rate. Human movement stays at 600 px/s with the 50 ms recovery cap. Each fresh game captures its own immutable options; New Game retains those options.

Four compact items spawn at random centre-line positions every 5–8 active seconds, one at a time, and travel left or right at 120 px/s for paddle collection. Long/short paddle uses x1.5/x0.5 for six active seconds. Fast/slow shot arms the collecting paddle for its next valid rebound within six active seconds: apply normal acceleration first, then x1.5/x0.5 and consume the charge. A fast flight can exceed the ordinary 780 px/s cap up to 1170 px/s. Both fast and slow flight multipliers survive wall bounces and end after at most six active seconds or on the opponent's valid return, before that return's ordinary acceleration and any new charge. Opposing charges replace rather than compound the flight multiplier. Catching a speed item does not immediately change the ball. Same-category catches refresh or replace rather than stack; size and shot channels are independent. Pause freezes timers. Every point, New Game and disposal clear items/effects and restore defaults. Match setup, icons, charged-paddle feedback and INFO follow existing styles. Buff icons are blue and debuff icons yellow, distinct from the player colours. Size effects only change paddle length; a charged shot adds a matching blue/yellow outline while preserving the paddle body. Navigation page titles, columns and footer hints stay aligned; related options are grouped closely, with larger gaps between sections and no settings panels. The right-hand illustration is centred. MAIN alternates Classic Pong and Classic Pong (Power-ups) every twenty visible seconds; each variant owns a real isolated game, and the hidden variant pauses rather than losing its effects. The visible title follows the variant without a Live Demo suffix. Playable computers and both preview paddles share conservative item decisions: follow only reachable blue buffs with time to return, avoid yellow debuffs within legal travel while still covering an incoming ball, and hold clear until the item has fully passed. Delayed playable observations apply to items as well as the ball; an urgent ball always takes priority.

The immutable session snapshot and completion result supply mode, difficulty, item setting, final points and the single-game winner for later history. Unique result IDs, names, timestamps, elapsed-duration storage and CSV writing remain P12.1 work. P11.1 must agree its brick/boss speed-effect lifetime before integration; the accepted Pong next-hit contract does not silently define those new rules.

**P11.1 confirmed encounter, 8 December.** The agreed design replaces the initial level-then-Boss sequence with one Boss visible from the beginning: (1) a 24-brick shield, (2) a different 22-brick shield while the Boss moves and warns before firing, and (3) a moving exposed 20-HP core with more frequent attacks. Both solo and cooperative play traverse all three phases. Solo uses a left Q/A paddle with the Boss on the right. Cooperative play places both vertical paddles on the left: Q/A controls the leftmost rear paddle at x=30, and Up/Down controls the forward paddle at x=80. Shields and Boss remain on the right. Both paddles return leftward arrivals to the right, while rightward rear returns pass through the forward paddle. The left miss line costs one shared life; the right boundary rebounds. Attack targets alternate between the two paddles, and pickups travel left for either paddle to collect. Three shared lives, ten points per destroyed brick, and one life lost for a miss or a hazard touching either paddle. Loss and phase transitions clear pickups, size effects and speed charges; phase changes retain points and apply the phase-clear life recovery defined below. Retry creates a fresh phase-one encounter. These were the confirmed design and initial tuning values at the 8 December design checkpoint, before playability acceptance. The subsequent dated verification records below document the later results.

**P11.1 effect and timing contract.** Clearing each Boss phase restores one shared life, capped at three. Shield-phase recovery precedes the next countdown; final victory records the pre-recovery life count, while final recovery updates only the current state. Reuse the four accepted collector-owned effects. Size changes and unused shot charges last six active seconds. In Breakout, consuming a fast/slow charge changes flight speed for at most six active seconds; uncharged subsequent hits preserve the remaining lifetime and penetration budget. Only a newly consumed charge replaces that budget. Fast destroys the first shield brick without rebounding, then destroys the second and rebounds at normal speed, clearing the flight effect. Slow destroys no shield brick: its first shield contact leaves the brick and score unchanged, clears the flight effect and rebounds at normal speed. Expiry restores normal speed without changing direction. Exposed-core damage is normal 1, fast 2, slow 1. Shield drops cycle through all four types every third destroyed brick; the exposed core supplies a drop every six active seconds so effects remain obtainable in the final phase. Pause freezes all clocks. Opening, replacement-ball and phase-transition waits last three seconds with locked movement; a fresh movement press is required afterward. Boss attacks use a fixed warned lane: phase two warns for one second after 3.8 active seconds, phase three for 0.7 seconds after 2.8 active seconds. The field is 790 x 419 pixels, with 600 px/s vertical input and a 50 ms recovery cap. Completion captures immutable mode/item settings, outcome, score, lives, phase and active duration; persistence remains P12.1.

**P12.1 verification, 11 December.** All **18 TC-019 cases are Pass** after consolidating the case-specific macOS evidence and the Windows report. See [the verification record](test-plan.md#p121-current-status-11-december-2026). CI passed all **411** tests with zero failures, errors or skips and BUILD SUCCESS.

**P12.1 agreed scope.**

| Area | Delivered contract |
| --- | --- |
| History and rankings | Store natural final completions in ignored UTF-8 `pong/data/history.csv`: stable ID, entered names, date, rules/configuration and terminal performance. Exclude abandoned games, New Game and demos. Local Classic is history-only; computer victories rank by margin/time within difficulty/item groups, Boss victories by pre-recovery lives/time within solo/cooperative/item groups. Equal performance shares rank; dates only order display. Keep numeric ranks and 3/2/1 podium crowns. |
| Safe persistence | Quote CSV fields, retain valid data on malformed input and fail safely if atomic replacement is unavailable. Repeated callbacks/reload never duplicate a result; pending failed writes retain their identity/date and remain retryable until closure. Names/configuration are captured immutably at Play. INFO explains storage and eligibility. |
| Common presentation | Reuse the fixed header/footer, title/preview alignment, Chakra Petch/Barlow semibold typography and two-offset-paddle Pong mark. Eight coordinated page/surface/court palettes retain semantic actor/item colours and readable contrast. Computed title height supports both languages; all supported pages/overlays must avoid clipping, jumps and white flashes. Classic and Boss share bottom-left effect feedback while entered names remain above the court. |
| Settings and language | Background, Display, Controls and Audio persist palette, window/fullscreen, reduced motion, conflict-checked movement keys, volume and independent cue selections. English defaults; Chinese covers menus and live countdown/score/result/error states, retaining entered names, actual key labels and Pong branding. INFO has six navigable chapters with reading-position selection and a chevron. |
| Navigation and feedback | Explicit mode selection precedes Next; compact setup radios and names sit beside/below a centred court. MAIN/pause share one gray pointer/keyboard focus; only press/armed confirmation uses white fill, activating on release. MAIN and Next arrows use the right inset; pause has no arrow. Focus/disposal cancels held confirmation. Radio activation clears temporary gray fill, retaining the circle; palettes/dots avoid redundant ticks/frames, and Classic/Boss samples use grouped tabs. |
| Demonstrations | MAIN alone animates five isolated actual-game models/artwork, switching every 20 seconds or by manual indicators. Use the wider court at the actual 790:419 aspect ratio. Demo paddles chase the ball without item targeting; Boss demos also dodge telegraphs/projectiles. Hidden models freeze, demos never save results, and mode/setup/background samples share static actual-model artwork. |
| Audio and hazards | Nine independent cues cover button, paddle, wall, glass-like brick, metallic shield, resonant core, magical collection, lost ball and victory. Preview on enabling a cue; prevent duplicate dispatch and keep automatic demos silent. Computer matches sound loss only for a human miss. Use a centred fixed-width slider/percentage without an outer focus frame, eight cues in two rows and collection directly beneath Shield hit. Boss warnings/bullet silhouettes are red and directed, retaining collision bounds and attack timing. |
| Moving-paddle response | After geometric reflection, add 25% of actual vertical paddle velocity to unscaled ball velocity. Bound adjusted non-vertical rebounds to 65 degrees, preserving post-carry magnitude by redirecting steep returns before the existing total-speed cap. Keep contact-normal safety, separation/travel/scoring order and Fast/Slow scaling. Stationary/purely vertical geometric returns retain their response; blocked/opposed input adds none, and input/lifecycle clearing removes stale movement. Classic local/computer, solo/cooperative encounters and all five demos share this rule. |
| Development checks | One-time completion saving retains its genuine red/green/refactor/regression history. The UI/settings/paddle additions use implementation-first checks. Preserve effective test cases and dated results; document warning dispositions and fresh physical/independent checks rather than treating automated layout or diagnostic runs as physical acceptance. |

**P11.1 requested presentation feedback.** Shield bricks use deep-blue panels distinct from the mint/apricot paddles. The Boss is rendered as a bevelled mechanical chassis with segmented armour, an iris core and a health strip within its existing collision bounds. Breakout and Classic Pong share the home preview's six-dot mint trail and a restrained white contact ripple. Resolved wall, paddle and shield contacts supply bounded immutable presentation evidence; the visual layer never changes movement, damage, scoring or collision order. Ripples fade within 280 ms, remain local to the court, freeze during pause and clear on replacement/disposal.

**P11.1 mode navigation.** MAIN Start opens a first-level choice between Classic Pong and Breakout / Boss Challenge. Each mode then opens its own player and optional power-up setup before Play. Difficulty appears only for computer Pong. Back/Esc returns one level while retaining choices; previews and effect details are presentation-only and allocate no playable session. Both setups share layout, keyboard feedback and explicit preview disposal. Classic and Breakout also share the charged-paddle renderer: unused Fast/Slow charges use the same blue/yellow outline while retaining player colours, then clear on expiry or consumption. Both modes now share active-ball colours: Fast blue, Slow yellow, ordinary white; unused charges recolour only the paddle outline until consumed. INFO and setup details use the same explanation.

**P11.1 presentation and focus revision.** Boss and Classic share pause/countdown components, court placement and compact framing. Boss phase changes gain a pause-aware reveal within the existing three-second wait. Classic now automatically pauses on window-focus loss and requires explicit Resume/Esc after focus returns, matching Boss play.

#### P09.4 rules and delivery agreed on 7 December

These are the accepted behaviour changes; implementation checks and cross-platform acceptance are recorded in the [test plan](test-plan.md#p094-single-game-and-menu-revision). In classic Pong, a **round/rally** runs from a serve to a miss and awards one point to the opponent of the missed side. A **game** ends at 11 or more points with a lead of at least two; 10:10 continues until that lead is reached, without a score cap. A **match** consists of one game: its winner also wins the match. These scoring rules do not impose table-tennis service or side-changing rules on Pong.

| Area | Agreed behaviour |
| --- | --- |
| Opening countdown | On Play or New Game, show the table beneath a full-playfield translucent overlay with 3, 2, 1 and GO. Keep this overlay within the playfield, enlarge its explanatory text, and retain the existing countdown digits and three-second duration. Ball and paddles stay still until it finishes; opening key presses are ignored rather than queued. Ordinary post-point waits still allow paddle movement. |
| Point SCORE | After each completed rally, show a temporary SCORE panel above the table with the scoring player and updated cumulative game score, including the game-winning and match-winning points. There is no permanent in-game score strip; the popup is separate from game/match completion. |
| Ordinary next serve | After a non-terminal point, show the next-serve countdown (3, 2, 1, GO) and wait three seconds in total, replacing the earlier 1.5-second delay. SCORE and the countdown share this interval, including the popup entrance, display and exit animations; no confirmation click or extra consecutive wait is required. Resume the ball only after the countdown has finished and SCORE is fully hidden. If rendering is delayed, defer the serve rather than start behind the popup. |
| Game completion | Stop play after the single game and show the winner and final point score in a full-window result overlay. Use the same dimmed/blurred backdrop and enlarged action sizes as the pause menu, including coverage of the bottom-right hint. Offer New Game or Exit to Main Menu. New Game closes the previous session, clears point scores, completion state and held input, resets ball and paddles, and starts a fresh three-second opening countdown. There is no Next Game step in classic Pong. |
| Session configuration | Classic Pong supports one 11-point, win-by-two game per session. The model/controller and result/snapshot data have no configurable match length, games-won totals or next-game continuation. New Game creates fresh state while retaining mode, difficulty and item choices. |
| In-game menu | Esc toggles the menu. Keep only Resume, New Game and Exit to Main Menu inside this single menu. New Game consolidates the previous Reset/Start restart workflow, preserving score clearing, ball/paddle reset and stale-callback cleanup. Use larger, clearly spaced menu text and buttons. Cover the complete game content area with a dimmed, blurred backdrop, including the bottom-right Esc hint; remove separate Reset, Start Game and application Exit menu entries. Keep application Exit on MAIN and title-bar closure. There is no permanent top score or paddle-control strip; keep a small Esc pause hint during play. While open, freeze the ball, paddle input, countdown and SCORE animation; closing resumes the remaining time and clears held input. INFO explains the controls. |
| Ball feel | The profile accepted on both development computers uses initial components of ±3 px per 10 ms tick (about 424 px/s total), adds 30 px/s per valid paddle rebound and caps total speed at 780 px/s. Wall contacts do not accelerate the ball; corner rebounds preserve speed magnitude. Each new serve restores the initial profile. Acceptance and controlled checks are recorded in the test plan. |

Yiwei Zhang owns the complete P09.4 delivery: model rules, countdowns, SCORE and completion UI, ball-speed changes, tests and macOS checks. Zihui Zeng independently reviews the changes and verifies affected behaviour on Windows. Keep ball-speed changes in a separate focused commit from scoring/completion. TDD remains limited to the selected completion conditions and single completion notifications; UI presentation and feel use affected automated/desktop checks. Verify New Game, focus loss, return to MAIN and title-bar closure during countdowns and result displays, including cancellation of stale callbacks. Preserve the existing 600 px/s paddle movement and 50 ms input-recovery cap.

**Selected core TDD, retained in the 8 December consolidation.**

- **P09.4 (completed):** rally/game/match completion and single completion notifications for SCORE; preserve its recorded results.
- **P10.1:** four temporary effects' activation, expiry and restoration on New Game or leaving. Use controlled time/random inputs; retain the genuine failing test, smallest passing implementation, refactoring and regression.
- **P12.1:** saving a completed result once despite repeated callbacks or navigation, with the same genuine red/green/refactor/regression sequence.

Computer behaviour, cooperation, levels, boss design, storage presentation and other UI can be implemented directly, followed by the retained suite, necessary additional coverage and affected desktop checks. P11.1 reuses and reruns the accepted effect checks; do not manufacture a second TDD history for unchanged logic. Layout, colours and animation use visual/GUI checks. Extending TDD scope requires agreement. Concrete new cases are expanded on the active task branch; preserve existing TC IDs and historical results.

**Schedule.** M05 now ends on 10 December. Its three tasks run sequentially; completion is established by actual acceptance, not the calendar. M06 source-ZIP verification and final documentation follow P12.1, planned for 11–12 December. M07 video production and final submission are planned for 13–14 December. On 12 December, the remaining work was regrouped into two issues per milestone so that reviewed documentation precedes the completed demonstration.

### Exit criteria

- Five correctly applied OO patterns retain their P09.1 evidence, with MVC separate. The accepted P09.4 single-game rules, three-second waits, SCORE, New Game, input and lifecycle contracts remain covered.
- MAIN/game image, START, at least eight applied background colours, accurate INFO and consistent accessible navigation/presentation work across supported modes.
- All five additions are individually demonstrable, including both computer difficulties with and without items, local two-player item play, solo/cooperative Breakout and the boss. Original local two-player Pong remains playable without items.
- History covers the agreed completed results; rankings compare compatible configurations; CSV failures do not interrupt play or duplicate/lose valid completed records.
- The clean Maven suite, CI, strict Javadoc and full production/test scans meet the recorded rules and thresholds; justified exceptions are explicit. Both members record affected runtime and lifecycle checks on their own computers. Historical checks are not relabelled as execution of new features.
- P12.1 consolidates actual feature/pattern scope, limitations, contributions and verification and freezes the M05 candidate for P13.1 three-environment ZIP checks. P13.2 completes the class diagram, Javadocs, README and shared plans in M06. P14.1 produces the video and P14.2 checks final delivery in M07; optional polish does not replace mandatory acceptance.

### Outcome

M05 was accepted and integrated into main on 11 December 2026. The [shared test plan](test-plan.md) retains the consolidated feature acceptance and the original dates and scope of automated, macOS and Windows results. The accepted game remains the candidate for the separate P13.1 source-ZIP verification; M05 acceptance does not mark that check as executed.

## [M06] Cross-platform verification and final documentation

**Planned dates:** 11–12 December 2026

### Goal

Verify the accepted M05 candidate from one school GitLab source ZIP across macOS, Windows and a laboratory desktop, and complete all project documentation for the same candidate.

### Planned work

- Zihui Zeng owns P13.1: organise the three-environment source-ZIP checks, consolidate the actual results and resolve blocking failures. Yiwei Zhang reviews the evidence. Each result identifies its actual executor.
- Yiwei Zhang owns P13.2: finalise README, the high-level class diagram PDF, IDE-generated Javadocs, the project plan, test evidence and actual design/contribution references. Zihui Zeng reviews the complete documentation.

### Tasks and issues

| Task | Issue | Scope | Assignment and review |
| --- | --- | --- | --- |
| P13 | [P13.1] Validate one school GitLab ZIP across three environments | Extract, build, test and play one candidate source ZIP on macOS, Windows and a laboratory desktop. Verify supported modes, resources, settings/history persistence and lifecycle behaviour. Record actual executors, environments, commands and results under TC-013; reproduce and recheck blockers. | **Assignee:** Zihui Zeng organises execution and consolidates the three-environment results. **Reviewer:** Yiwei Zhang reviews the evidence. Each participant records only checks they actually perform. |
| P13 | [P13.2] Finalise and verify all project documentation | Complete README, the high-level class diagram PDF in `diagram/`, IDE-generated Javadocs in `javadocs/`, the project plan and consolidated test evidence. Check real design/contribution references, formats, links and the README word limit. | **Assignee:** Yiwei Zhang prepares and consolidates all project documentation. **Reviewer:** Zihui Zeng checks it against the candidate and actual evidence. |

P13.1 starts from the accepted M05 candidate. P13.2 documentation preparation can proceed alongside it, but its final test summary depends on the actual P13.1 results. Coordinate edits to the [shared test plan](test-plan.md): P13.1 records the checks and P13.2 consolidates them without changing the executor, date or tested scope. Update TC-013 against the actual three-environment evidence; test-case status remains separate from formal task and milestone approval.

**P13.1 progress, 12 December 2026:** Zihui Zeng completed the laboratory and personal Windows checks on the accepted M05 source ZIP. Yiwei Zhang independently verified the matching M05 runtime inputs from the supplied source ZIP on macOS. Each clean suite passed 433 tests with zero failures, errors or skips. The recorded desktop, storage/restart and lifecycle checks passed, including both closure routes returning 0 in each environment. [TC-013](test-plan.md#p131-source-zip-verification-12-december-2026) is Pass and preserves the actual environments, controlled/physical methods, retained 11 December observations and diagnostics. Yiwei Zhang reviewed and approved P13.1, which was merged into develop on 12 December 2026. The original execution dates and verification scope remain unchanged.

**P13.2 progress, 13 December 2026:** Zihui Zeng reviewed and approved the final documentation, and P13.2 was merged into develop. The README contains 949 counted words excluding tables and test cases; the member-free class diagram retains all five OO pattern collaborations; IDE-generated Javadocs and the shared evidence remain consistent with the implementation. Both task MRs are integrated; the M06 stage outcome is recorded below.

### Exit criteria

- The same candidate source ZIP has been extracted, built, tested and played in all three environments. TC-013 records actual environments, commands, resource loading, persistence and runtime results; blocking failures are resolved and reviewed.
- README, diagram/ and javadocs/ are complete, readable and consistent with the candidate. README meets the 1,000-word limit, excluding test cases and tables, and retains meaningful test information.
- The shared plans preserve real execution dates, environments, authorship and historical evidence. Documentation and actual contributions have been reviewed by Zihui Zeng.
- The verified candidate and completed documentation are ready for P14.1 video production and P14.2 final delivery checks.

### Outcome

On 13 December 2026, Zihui Zeng approved the M06 stage candidate and Yiwei Zhang authorised its merge from develop into main. The merged main CI passed all 433 tests with zero failures, errors or skips. The P13.1 and P13.2 records retain their actual dates, executors and verification scope. The accepted candidate and documentation are ready for P14.1 video production and P14.2 final delivery checks.

## [M07] Demonstration video and final submission

**Planned dates:** 13–14 December 2026

### Goal

Produce the assessed demonstration using the M06-verified candidate and documentation, then check every final coursework deliverable and submission requirement.

### Planned work

- Yiwei Zhang owns P14.1 and coordinates the recording. Zihui Zeng records and narrates the gameplay demonstration; Yiwei records and narrates the remaining sections on Git, documentation, design, implementation, testing and contributions. Zihui checks content accuracy, edits the footage and adds synchronised full subtitles; Yiwei reviews the final video.
- Zihui Zeng owns P14.2: check the final school GitLab candidate, repository permissions, assessment branches, file formats, deliverable access and submission readiness. Yiwei Zhang reviews the final checks; both students complete their required declaration and submission actions.

### Tasks and issues

| Task | Issue | Scope | Assignment and review |
| --- | --- | --- | --- |
| P14 | [P14.1] Record, edit and review the assessed demonstration | Record gameplay and engineering explanations using the M06-verified candidate and completed documentation. Cover Git, maintenance/refactoring, MVC and five OO patterns, five additions, documentation/testing, actual contributions and the required use declaration. Export a reviewed MP4 of no more than ten minutes to `video/`. | **Assignee:** Yiwei Zhang coordinates recording and narrates the sections after the gameplay demonstration. **Contributor:** Zihui Zeng records and narrates gameplay, checks content accuracy, edits the footage and adds full synchronised subtitles. Yiwei reviews the final export; both confirm accuracy. |
| P14 | [P14.2] Verify all final coursework deliverables and submission readiness | Check the final school repository, teacher permissions, retained assessment branches, all deliverable formats/paths and access, final source-ZIP consistency, declaration form and required submission status. Revalidate affected runtime inputs if changed after M06. | **Assignee:** Zihui Zeng consolidates the final checks and outstanding items. **Reviewer:** Yiwei Zhang reviews the candidate, deliverables and actual submission status. Both students sign and complete their required submission actions. |

P14.1 uses accepted P13.1 results and reviewed P13.2 documentation. Gameplay and Git footage may be captured earlier; the completed video must match the final candidate and documents. P14.2 preliminary checks can start earlier, but final acceptance depends on P13.1, P13.2 and P14.1. Resolve blockers and check actual submission status before closing the task. The team target is 14 December 2026 at 10:00 China Standard Time; the official deadline is 12:00 that day.

### Exit criteria

- A reviewed MP4 in video/ lasts no longer than ten minutes, plays correctly and has readable visuals, clear narration and accurate full subtitles. It explains gameplay, Git usage, maintenance/refactoring, MVC and the five OO patterns, five additions, documentation/testing and actual contributions.
- The video and declaration form accurately declare any permitted GenAI use as required by the coursework issue sheet.
- The final school GitLab project is Private, both specified teachers are Maintainers, assessment branches are retained and all required files are accessible in the prescribed folders and formats.
- The final source, build configuration and runtime resources are compared with the M06-tested candidate. Any changed behaviour or runtime inputs receive affected revalidation; unresolved blocking failures prevent completion.
- Both students have signed the declaration form and the required Moodle submission status is checked. Yiwei Zhang reviews the final deliverables and actual submission status by the team target of 14 December at 10:00 China Standard Time, ahead of the course deadline at 12:00.

## Maintaining this plan

Add issues under the relevant milestone when they are opened. Log changes to scope, responsibilities or dates with the reason and the associated issue. At the end of each milestone, record the verified outcome and carry any unfinished work forward explicitly. Append the next milestone and its confirmed tasks as work is planned.
