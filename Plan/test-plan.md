# Test Plan

## Scope and Objectives

This plan starts with the checks for the original Swing Pong game and will grow as changes are tested. The [M01 baseline record](m01-baseline.md) contains the original gameplay and environment observations. The [project plan](plan.md) sets out the task order and responsibilities.

- M02 records reproducible builds, JUnit execution, legacy gameplay and defect reproduction.
- M03 records the reproduction and fix for each confirmed defect, together with the affected regression checks.
- M04 compares the refactored code and JavaFX migration with the verified behaviour after the fixes.
- M05 adds tests for agreed game rules and acceptance checks for each selected feature.
- M06 verifies the same release candidate ZIP on macOS, Windows and the laboratory desktop.

## Environment and Execution

| Environment | JDK | Maven | Use |
| --- | --- | --- | --- |
| macOS 27.0.1, arm64 | Oracle JDK 26.0.2.1 | 3.9.16 | Yiwei Zhang's local build, JUnit and desktop checks. |
| Windows 11, x64 | Eclipse Temurin 26.0.2.1 | 3.9.11 (bundled with IntelliJ IDEA) | Zihui Zeng used the bundled Maven because `mvn` was unavailable on his PowerShell `PATH`. |
| Laboratory desktop | Record during P17.1 | Record during P17.1 | Release candidate ZIP verification. |

Run the checks from a clean copy of the revision being verified. Use JDK 26 for the build and test runs. The original Swing sources retain their Java 8 compilation target.

- For day-to-day JUnit checks, import the root `pom.xml` into IntelliJ IDEA. Click the Run icon beside a test class or method and inspect the results in the **Run** window.
- To run the full suite through Maven from IDEA, open **Maven → Lifecycle** and run **test**. For a clean headless verification, create a Maven run configuration with JDK 26 and enter `-B -Djava.awt.headless=true clean test` in the **Run** field.
- For manual cases, launch Pong in a desktop session, follow the case steps and record what you observe.

| Check | Command or procedure |
| --- | --- |
| P04.1 clean build | Run `mvn clean compile` from the repository root. Check that Maven compiles all nine Swing source files. |
| P04.1 Swing launch | Run `java -cp target/classes org.comp2059.pong.Main` with JDK 26. Click **Start Game**, observe the ball move, then close the window and check the exit code. |
| P04.2 JUnit entry point | On the P04.2 revision, run the headless Maven configuration above or use `mvn -B -Djava.awt.headless=true clean test`. It uses JUnit Jupiter 5.13.4 and Maven Surefire 3.5.4. Repeat the check after the JUnit configuration is integrated. |
| Test reports | Read the JUnit results in IDEA's **Run** window. For a Maven run, check the Surefire summary for the number of tests run, failures, errors and skips. Surefire writes XML and text reports under `target/surefire-reports/`. Record a failure before the next clean run replaces its report. |

## Test Cases

`Planned` identifies a check awaiting execution. `Pass`, `Fail` and `Blocked` describe actual results. For defect reproduction, record the observed behaviour and whether it matches the intended behaviour. Each row keeps its ID when the implementation or test class changes. Record each outcome in `Actual Result` and use `Not run` for checks awaiting execution. For a rerun, append the date, tested commit title and observed outcome in the same cell. Keep earlier results and update `Status` to reflect the latest run.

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
| TC-014 | P04.3 | Build and repository check | From a clean copy after the cleanup, run the documented Maven build and launch Pong from `target/classes`. Inspect the files tracked by Git. | The build and launch still work. Removed build outputs and local metadata stay out of the tracked files. | Planned | — | — | Not run. |

## TDD and Regression

- For a confirmed defect, keep the original reproduction, write the intended outcome and rerun the same check after the fix. Record the original and corrected results under the same case ID.
- Before refactoring, identify the passing checks for the behaviour that will be preserved. Run them again after each change and repeat the affected desktop checks during the JavaFX migration.
- For a new rule with a clear expected outcome, add its case before implementation and record the expected first failure, the passing result and the subsequent regression run. Candidate rules include match completion, opponent difficulty, level progression, boss state, power-up effects and score storage. Assign concrete inputs and case IDs when each rule is agreed.
- During P05.4, review the P05.2 and P05.3 evidence together. Carry confirmed defects into M03 with their reproduction steps and keep unresolved observations open for follow-up.

## Execution and Follow-up

The completed entries summarise the local checks on both development computers. P04.1 used `build(pong): configure Maven for the legacy Swing game` on 11 November 2026. P04.2 used `test(pong): establish the Maven JUnit entry point` on 12 November 2026.

Rerun the JUnit check on the integrated P04.2 revision and repeat the clean build after P04.3.
