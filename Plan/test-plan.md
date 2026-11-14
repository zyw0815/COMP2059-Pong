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
| TC-008.1 | P05.3 | Manual | Start play and press `Q` and `A` separately. | The left paddle moves up and down, respectively. | Pass | — | — | Windows: `Q` and `A` moved the left paddle. macOS: matched Windows. |
| TC-008.2 | P05.3 | Manual defect reproduction | Check whether the right paddle is visible after starting play. | The right paddle is visible. | Fail | — | — | Windows and macOS: the right paddle was invisible. |
| TC-008.3 | P05.3 | Manual | Press `↑` and `↓` after starting play. | The right paddle moves up and down, respectively. | Blocked | — | — | Windows and macOS: movement could not be verified visually because the right paddle was invisible. |
| TC-009.1 | P05.3 | Manual | Hold and release `Q` with the left paddle away from its travel limit. | The left paddle responds while the key is held and stops after release. | Pass | — | — | Windows: no unexpected movement was observed. macOS: matched Windows. |
| TC-009.2 | P05.3 | Manual | Press `Q` and `A` together, then release both keys. | Only the left paddle responds, and it stops after release. | Planned | — | — | Windows: no unexpected left paddle movement was reported during the combined key checks. The `Q` + `A` result was not recorded separately. macOS: matched the reported Windows manual checks. |
| TC-009.3 | P05.3 | Manual | Hold `Q` away from the travel limit and tap `X` once. Compare the paddle's movement with holding `Q` alone. | Pressing `X` does not cause an extra step. | Planned | — | — | Windows: no unexpected movement was reported overall. Whether `X` caused a single extra step was not recorded separately. macOS: matched the reported Windows manual checks. |
| TC-009.4 | P05.3 | Manual | Hold `Q` away from the travel limit, switch windows, release `Q`, and return to Pong. Observe the left paddle before pressing any key, then tap `X` once and observe it again. | The paddle stays still when focus returns and when `X` is first pressed. | Planned | — | — | Windows: no unexpected movement was reported overall. Movement immediately after focus returned and movement on the first `X` press were not recorded separately. macOS: matched the reported Windows focus check. |
| TC-009.5 | P05.3 | Manual | Press `Q` and `↑` together, then release both keys. | Each key moves its assigned paddle, and both paddles stop after release. | Blocked | — | — | Windows: no unexpected left paddle movement was reported during the combined key checks. The exact left paddle movement for `Q` + `↑` was not recorded separately. macOS: matched the reported Windows manual checks. On both systems, the invisible right paddle prevented visual verification of its response. |
| TC-010.1 | P05.3 | Manual | Launch Pong from `pong/target/classes`. | The Pong window opens. | Pass | — | `Main.main` | Windows: Pong opened from freshly compiled classes. macOS: matched Windows. |
| TC-010.2 | P05.3 | Manual | Try **Start Game** again while a game is running. Note whether the button is enabled and whether play or timing changes. | A repeated attempt does not start another game or change the running game's timing. | Planned | — | — | Windows: the run confirmed restarts after **Reset** in TC-010.4. Whether **Start Game** was tried again during active play was not confirmed. macOS: no separate result was reported for this check. |
| TC-010.3 | P05.3 | Manual | Wait for a score, then click **Reset**. | Both scores return to 0–0 and the ball stops. | Pass | — | — | Windows: both scores returned to 0–0 and the ball stopped. macOS: matched Windows. |
| TC-010.4 | P05.3 | Manual | Repeat **Start Game** after **Reset** and observe the serve. | Play resumes with a new serve. | Pass | — | — | Windows: play resumed and the serve direction varied. macOS: matched Windows. |
| TC-010.5 | P05.3 | Manual | Close the window with the title-bar button during play. | The window closes and Java exits. | Pass | — | — | Windows: the window closed and Java exited with code 0. macOS: Yiwei confirmed the same close behaviour. |
| TC-010.6 | P05.3 | Controlled check | Run the temporary Java probe described under [Programmatic close procedure](#programmatic-close-procedure). | The window is disposed and Java exits on its own. | Planned | — | `PongGame.close()` | Windows: the probe started play, called `close()` about two seconds later while the ball was moving, and printed `Displayable after close: false`. Java exited on its own with code 0. macOS: Not run. |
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
- **TC-008.1–TC-010.6 · Windows, 14 November 2026.** The Windows checks used the build from `build(pong): move the Maven project into pong`. Maven 3.9.11 with Temurin 26.0.2.1 compiled all nine sources from a clean export, and Pong launched from `pong/target/classes`. See each case's `Actual Result` for the Windows and macOS observations and pending checks.

### Checks to repeat

- Rerun the JUnit check on the integrated P04.2 revision.
- Repeat the clean build after P04.3.
- For P05.3, record the left paddle's response for each key combination, any extra step triggered by `X`, and the separate observations on focus return and the first `X` press. Record the repeated **Start Game** attempt during active play and repeat the programmatic close check on macOS.

### Programmatic close procedure

1. Build the game from a clean copy with JDK 26. Create a temporary `CloseProbe.java` file.
2. In the probe's `main` method, use `SwingUtilities.invokeLater` to create a `PongGame`, call `game.run()`, and then call `GameFrame.getControlPanel().startClick()` to start play.
3. In that same callback, start a `javax.swing.Timer` with a 2,000 ms delay and set `setRepeats(false)`. In the timer's callback, call `game.close()` and print `game.window.isDisplayable()`.
4. From `pong/`, run `java --class-path target/classes /path/to/CloseProbe.java`, replacing the source path with the temporary file's location.
5. Check that the probe reports `false` and that Java returns to the terminal without intervention. Record the exit code. If Java is still running 10 seconds after the close call, record that it did not exit within the observation period before stopping the probe.
