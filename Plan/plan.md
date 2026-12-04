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
| P08 | [P08.3] Review MVC boundaries and capture class diagram inputs | Review real MVC dependencies and record justified design choices, regression evidence and class diagram inputs. Verify the integrated build on both computers. | **Assignee:** Yiwei Zhang consolidates the model, diagram and verification records. **Reviewer:** Zihui Zeng checks the JavaFX design and Windows results. |

P07.1 comes first. After P07.2 establishes the session interface, P08.1 can proceed while P07.3 and P07.4 separate the model responsibilities. P08.2 follows the model work and the JavaFX slice. P07.6 addresses the stepped paddle movement reported during the JavaFX desktop review before P07.5 reviews superseded paths and static-analysis findings. P08.3 then reviews the integrated build and prepares evidence for later features and the final class diagram.

On 2 December, the team added P07.6 as an explicit paddle-control behaviour change rather than a behaviour-preserving refactoring. Its candidate speed and elapsed-time contract require desktop acceptance. The additional verification moves the M04 target end date to 3 December; P07.5 and P08.3 follow that verification. Retain the earlier input results as historical evidence and record the new expectations separately.

On 3 December, a review of IDE findings extended P07.5 to include project-wide static analysis of production and test code, excluding generated output. Record the tool versions, inspection profiles, rules and thresholds before cleanup, deduplicate overlapping reports, and use the same settings for the final scan. Resolve valid findings in small, regression-checked steps; record any remaining false positive or justified exception by location, rule and reason. Do not disable rules or apply blanket suppressions to obtain a clean report. Preserve whole-pixel centring, contact and scoring order, and the accepted 600 px/s paddle movement with its 50 ms recovery limit. Framework entry points, intentional empty callbacks and Swing serialization findings require caller and contract checks. Test cleanup retains effective behaviour assertions; removing an obsolete or duplicate test requires a recorded explanation of the coverage retained. Add actual scan and regression results to the shared test plan during implementation, preserving historical results.

P07.5 scope clarification on 3 December: after JavaFX and continuous input acceptance, retire the migration-period Swing launcher, components and timers, together with their unused compatibility methods. Migrate still-relevant geometry, scoring, reset and session-isolation assertions to the live model/controller APIs; retire Swing-only event and timer checks. Consolidate tests by responsibility, preserving effective coverage and historical TC records rather than a fixed class or invocation count. Repeat local verification on this JavaFX-only build before requesting Windows review.

The [shared test plan](test-plan.md) provides the M03 baseline and records M04 results. Retain the original case IDs and behaviour assertions as the tests move to the new interfaces. Record changes to the cases and report automated results separately from desktop checks. Update Javadoc alongside new or changed public contracts.

### Exit criteria

- CI runs the full headless Maven test suite for changes to develop. The test plan records the baseline run, affected regressions and desktop checks.
- Two sessions with different bounds remain independent. The model can be tested without launching a user interface and preserves the verified gameplay and lifecycle rules.
- The original two-player game builds and runs through the JavaFX entry point on macOS and Windows. Both members verify paddle controls, scoring, Reset, restart and closure.
- The P07.6 JavaFX paddles move continuously without the former large initial jump or repeat delay. Both members verify the accepted speed, independent controls, bounds and lifecycle behaviour.
- P07.5 completes full production and test scans under the recorded inspection settings, with zero code errors and no unresolved valid warnings. Any remaining false positives or justified exceptions are listed explicitly rather than reported as zero warnings. The clean build, full JUnit suite, Javadoc checks and affected macOS and Windows desktop checks pass.
- The design record identifies actual MVC responsibilities and dependencies. It links significant design decisions to source locations, relevant references and regression evidence for the final class diagram.

### P08.3 review in progress

The P08.3 source review and macOS checks are recorded for the integrated JavaFX-only build after P07.5 and P07.6. The [MVC design record](test-plan.md#p083-integrated-mvc-review) identifies actual responsibilities, input/scoring paths, lifecycle ownership, significant decisions and class-diagram relationships. Existing regression cases are reused; TC-011.6 records the integrated review. The macOS full suite passed all 132 invocations, strict Javadoc passed, and separate default-launch Exit and title-bar close checks returned code 0. Windows verification and independent JavaFX review remain required before M04 acceptance; final diagram and OO-pattern evidence will follow the implemented features.

## Maintaining this plan

Add issues under the relevant milestone when they are opened. Log changes to scope, responsibilities or dates with the reason and the associated issue. At the end of each milestone, record the verified outcome and carry any unfinished work forward explicitly. Append the next milestone and its confirmed tasks as work is planned.
