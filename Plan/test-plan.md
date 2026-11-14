# Test Plan

## Scope and Objectives

This plan starts with build, JUnit and gameplay checks for the original Swing Pong game. It grows to cover defect fixes, refactoring and new features. In M06, the same release candidate ZIP is verified on macOS, Windows and the laboratory desktop.

The [M01 baseline record](m01-baseline.md) contains the original gameplay and environment observations. The [project plan](plan.md) sets out the task order and responsibilities.

## Environment and Execution

### Test environments

| Environment | JDK | Maven | Use |
| --- | --- | --- | --- |
| macOS 27.0.1, arm64 | Oracle JDK 26.0.2.1 | 3.9.16 | Yiwei Zhang's local build, JUnit and desktop checks. |
| Windows 11, x64 | Eclipse Temurin 26.0.2.1 | 3.9.11 (bundled with IntelliJ IDEA) | Zihui Zeng used the bundled Maven because `mvn` was unavailable on his PowerShell `PATH`. |
| Laboratory desktop | Record during P17.1 | Record during P17.1 | Release candidate ZIP verification. |

### Build and launch

Run the checks from a clean copy of the revision being verified. In IntelliJ IDEA, import `pong/pom.xml` and use JDK 26 for the project and Maven runner. The original Swing sources retain their Java 8 compilation target. Run the terminal commands below from `pong/`.

1. **Clean build.** In IDEA's **Maven → Lifecycle** panel, run **clean**, wait for it to finish, then run **compile**. Check in the **Run** window that Maven compiled all nine Swing source files. The equivalent terminal command is `mvn clean compile`.
2. **Launch Pong.** For manual gameplay checks, run `org.comp2059.pong.Main` in IDEA and follow the steps in the relevant case. To verify Maven's build output, run **clean** and **compile** first. In the IDEA Application configuration, enable **Do not build before run** and set the VM options to `-classpath target/classes` with `pong/` as the working directory. The equivalent terminal command is `java -cp target/classes org.comp2059.pong.Main`. Click **Start Game**, observe the ball move, close the window and check the exit code.

### Run JUnit tests

Tests are in `pong/test/`. Maven runs them with JUnit Jupiter 5.13.4 and Maven Surefire 3.5.4.

- **One test or test class.** Click the Run icon beside a method or class. View the JUnit results in the **Run** window.
- **Full suite.** In IDEA, open **Maven → Lifecycle → test**. Check the Surefire summary in the **Run** window for the number of tests run, failures, errors and skips.
- **Clean headless run.** Create a Maven run configuration in IDEA for the `pong/` project with JDK 26 and enter `-B -Djava.awt.headless=true clean test` in the **Run** field. The equivalent terminal command is `mvn -B -Djava.awt.headless=true clean test`.

## Test Cases

| ID | Task | Type | Scenario / Inputs | Expected Result | Status | Test Class | Method Under Test | Actual Result |
| --- | --- | --- | --- | --- | --- | --- | --- | --- |
| TC-001 | P04.1 | Build | Run a clean Maven compile on both development machines with JDK 26. | Maven compiles all nine source files and exits with code 0. | Pass | — | — | On both development computers, Maven compiled all nine sources and exited with code `0`. |
| TC-002 | P04.1 | Manual | Launch from `target/classes`, click **Start Game** and close the window. | The game opens, the ball moves and the process exits with code 0. | Pass | — | `Main.main` | On both development computers, Pong opened from `target/classes`, started play and exited with code `0` when the window closed. |
| TC-003 | P04.2 | JUnit | Create a paddle with width 12, height 45 and position (20, 30). Run the original assertion, change the expected width to 13 in a temporary copy, then restore the original assertion and rerun. | One test is discovered each time in headless mode. The runs exit with codes 0, 1 and 0. The middle run reports the width mismatch and Surefire produces a test report. | Pass | `PaddleConstructionTest` | `Paddle(int, int, int, int)` and `getBounds()` | On both development computers, Maven ran one JUnit test in headless mode on each run. The original and restored assertions passed, and the temporary assertion failed as expected. The macOS failure report showed an expected width of `13` and an actual width of `12`. The exit codes were `0`, `1` and `0`. Surefire generated XML reports. |
| TC-004 | P05.2 | JUnit | Move an enabled paddle within the table and past each vertical boundary. | Movement inside the table changes its position by the requested amount. At either limit the paddle stays within the playable area. | Planned | To be assigned | `Paddle.move` | Not run. |
| TC-005 | P05.2 | JUnit or controlled check | Check serve direction, positive and negative speeds, and values at and beyond the speed limit. | Record the original serve directions and the result for each signed input. Compare both directions against the intended speed limit. | Planned | To be assigned | Ball serve and speed methods | Not run. |
| TC-006 | P05.2 | JUnit or controlled check | Move the ball towards the top and bottom edges and a paddle. Check a normal contact and a controlled corner or overlap case. | Normal contacts reflect the ball in the expected direction. Record contact, displacement and whether each edge case completes. | Planned | To be assigned | Ball and table collision methods | Not run. |
| TC-007 | P05.2 | Manual or controlled check | Let the ball pass the left side and the right side, then observe the next serve and press **Reset**. | The opposing player gains one point per miss. Record when the next ball moves. Reset stops play and clears both scores. | Planned | — | — | Not run. |
| TC-008 | P05.3 | Manual defect reproduction | Start play and check whether both paddles are visible. Try `Q` / `A` and `↑` / `↓`. The M01 record reports an invisible right paddle on both machines. | Both paddles should be visible and respond to their assigned keys. Record visibility and input separately if the right paddle cannot be observed. | Planned | — | — | Not run. |
| TC-009 | P05.3 | Manual | Hold a movement key, press another key and try both players' controls. With a visible paddle away from its travel limit, hold its movement key and switch to another window. Release the key while Pong is unfocused. Return to Pong and observe the paddle before pressing another key. | Record which paddles respond to the controls. The paddle should stay still when focus returns. Record any continued movement. | Planned | — | — | Not run. |
| TC-010 | P05.3 | Manual | Repeat **Start Game** and **Reset**, restart play and close the window. | Each restart responds normally, reset stops play and clears scores, and closing the window ends the process. | Planned | — | — | Not run. |
| TC-011 | P08.2 | Manual regression | Launch JavaFX Pong and repeat the verified controls, scoring, reset and exit checks after the migration. | The migrated game reproduces the verified behaviour and closes normally on both development machines. | Planned | — | — | Not run. |
| TC-012 | P09.1–P16.1 | Acceptance | Open each selected game mode and exercise its agreed rules, settings, scoring and navigation. | The selected features satisfy their acceptance criteria. Returning to the menu and starting another game leaves a clean session. | Planned | — | — | Not run. |
| TC-013 | P17.1 | Cross-platform | Extract the same GitLab release candidate ZIP on macOS, Windows and the laboratory desktop. Build, launch and play the selected modes. | The documented commands work in all three environments. Required resources load and supported save data can be written and read. | Planned | — | — | Not run. |
| TC-014 | P04.3 | Build and repository check | From a clean copy after the cleanup, run the documented Maven build and launch Pong from `pong/target/classes`. Inspect the files tracked by Git. | The build and launch still work. Removed build outputs and local metadata stay out of the tracked files. | Planned | — | — | Not run. |

## TDD and Regression

- **M02 · Original game.** Verify the build and JUnit setup, check original gameplay and reproduce suspected defects. In P05.4, review the P05.2 and P05.3 evidence together. Carry confirmed defects into M03 with their reproduction steps and keep unresolved observations open.
- **M03 · Defect fixes.** Keep the original reproduction and write down the intended behaviour. After the fix, rerun the same check and any affected regression cases. Record the original and corrected results under the same case ID.
- **M04 · Refactoring and JavaFX migration.** Identify the passing checks for the behaviour verified after the fixes. Run them again after each refactoring change and repeat the affected desktop checks during the migration.
- **M05 · New features.** Add acceptance checks for each selected feature. When a new rule has a clear expected outcome, add a test before implementing it. Record the expected first failure, the passing result and the subsequent regression run. Candidate rules include match completion, opponent difficulty, level progression, boss state, power-up effects and score storage. Assign concrete inputs and case IDs when each rule is agreed.

## Execution and Follow-up

### Record results

- Keep the case ID when the implementation or test class changes. Start new cases with `Status` set to `Planned` and `Actual Result` set to `Not run`.
- Record the observed outcome in `Actual Result` and set `Status` to `Pass`, `Fail` or `Blocked` as appropriate. For defect reproduction, say whether the observed behaviour matches the intended behaviour.
- For a rerun, append the date, tested commit title and observed outcome in the same `Actual Result` cell. Keep the earlier results and update `Status` to reflect the latest run. If the case requires both development computers, record each computer's latest result and mark the case `Pass` once both meet the expected result.
- Surefire writes XML and text reports under `pong/target/surefire-reports/`. Record a failure before the next clean run replaces its report.

### Completed checks

P04.1 and P04.2 were verified before the Maven project moved into `pong/`. Their recorded paths are relative to the repository root at the time of those checks.

- **TC-001 and TC-002 · 11 November 2026.** Both development computers verified `build(pong): configure Maven for the legacy Swing game`.
- **TC-003 · 12 November 2026.** Both development computers verified `test(pong): establish the Maven JUnit entry point`.

### Checks to repeat

- Rerun the JUnit check on the integrated P04.2 revision.
- Repeat the clean build after P04.3.
