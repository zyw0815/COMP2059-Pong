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
| TC-004.1 | P05.2 | JUnit | Set vertical bounds to `20` and `300`. Start with an enabled `12 × 45` paddle at `(40, 100)`. Move by `+15`. | The top edge moves to `y = 115`. | Pass | `PaddleMovementTest`<br>`movesByRequestedDistanceWithinBounds` | `Paddle.move` | 14 November 2026, macOS. Top edge reached `y = 115`.<br>15 November 2026, macOS. Top edge again reached `y = 115`. |
| TC-004.2 | P05.2 | JUnit | Use the same starting setup as TC-004.1. Move by `-100`. | The top edge stops at `y = 20`. | Pass | `PaddleMovementTest`<br>`clampsTopEdgeAtUpperBoundary` | `Paddle.move` | 14 November 2026, macOS. Top edge stopped at `y = 20`.<br>15 November 2026, macOS. Top edge again stopped at `y = 20`. |
| TC-004.3 | P05.2 | JUnit | Use the same starting setup as TC-004.1. Move by `+200`. | The top edge stops at `y = 255`, with the bottom edge at `y = 300`. | Pass | `PaddleMovementTest`<br>`clampsBottomEdgeAtLowerBoundary` | `Paddle.move` | 14 November 2026, macOS. Top edge stopped at `y = 255`.<br>15 November 2026, macOS. Top edge again stopped at `y = 255`. |
| TC-004.4 | P05.2 | JUnit | Use the same starting setup as TC-004.1. Move by `-15`. | The paddle moves to `(40, 85)`. | Pass | `PaddleMovementTest`<br>`movesUpByRequestedDistanceWithinBounds` | `Paddle.move` | 15 November 2026, macOS. The paddle reached `(40, 85)`. |
| TC-004.5 | P05.2 | JUnit | Use the same starting setup as TC-004.1. Move by `-80` to reach the upper boundary exactly. | The top edge is at `y = 20`. | Pass | `PaddleMovementTest`<br>`reachesUpperBoundaryExactly` | `Paddle.move` | 15 November 2026, macOS. Top edge reached `y = 20`. |
| TC-004.6 | P05.2 | JUnit | Use the same starting setup as TC-004.1. Move by `+155` to reach the lower boundary exactly. | The top edge is at `y = 255` and the bottom edge is at `y = 300`. | Pass | `PaddleMovementTest`<br>`reachesLowerBoundaryExactly` | `Paddle.move` | 15 November 2026, macOS. Top and bottom edges reached `y = 255` and `y = 300`. |
| TC-004.7 | P05.2 | JUnit | Use the same height and bounds as TC-004.1. Start at `y = 20` and apply two consecutive moves of `-15`. | The top edge remains at `y = 20` after each move. | Pass | `PaddleMovementTest`<br>`staysAtUpperBoundaryWhenMovedFurtherUp` | `Paddle.move` | 15 November 2026, macOS. Top edge remained at `y = 20` after each move. |
| TC-004.8 | P05.2 | JUnit | Use the same height and bounds as TC-004.1. Start at `y = 255` and apply two consecutive moves of `+15`. | The top edge remains at `y = 255` after each move. | Pass | `PaddleMovementTest`<br>`staysAtLowerBoundaryWhenMovedFurtherDown` | `Paddle.move` | 15 November 2026, macOS. Top edge remained at `y = 255` after each move. |
| TC-004.9 | P05.2 | JUnit | Use the same starting setup as TC-004.1. Disable the paddle and move by `+15`. | The top edge remains at `y = 100`. | Pass | `PaddleMovementTest`<br>`staysInPlaceWhenDisabled` | `Paddle.setEnabled`, `Paddle.move` | 15 November 2026, macOS. Top edge remained at `y = 100`. |
| TC-004.10 | P05.2 | JUnit | Use the same starting setup as TC-004.1. Call `moveUp()` once. | The paddle moves up by 40 pixels to `y = 60`. | Pass | `PaddleMovementTest`<br>`moveUpMovesPaddleByOneStep` | `Paddle.moveUp` | 15 November 2026, macOS. Top edge reached `y = 60`. |
| TC-004.11 | P05.2 | JUnit | Use the same starting setup as TC-004.1. Call `moveDown()` once. | The paddle moves down by 40 pixels to `y = 140`. | Pass | `PaddleMovementTest`<br>`moveDownMovesPaddleByOneStep` | `Paddle.moveDown` | 15 November 2026, macOS. Top edge reached `y = 140`. |
| TC-004.12 | P05.2 | JUnit | Use the same dimensions and bounds as TC-004.1. Start at `(40, 35)` and call `moveUp()` once. | The top edge stops at `y = 20`. | Planned | `PaddleMovementTest`<br>`moveUpClampsAtUpperBoundary` | `Paddle.moveUp`, `Paddle.move` | Not run. |
| TC-004.13 | P05.2 | JUnit | Use the same dimensions and bounds as TC-004.1. Start at `(40, 240)` and call `moveDown()` once. | The top edge stops at `y = 255`, with the bottom edge at `y = 300`. | Planned | `PaddleMovementTest`<br>`moveDownClampsAtLowerBoundary` | `Paddle.moveDown`, `Paddle.move` | Not run. |
| TC-004.14 | P05.2 | JUnit | Set vertical bounds to `20` and `65`. Start with an enabled `12 × 45` paddle at `(40, 20)`. Call `moveUp()`, then `moveDown()`. | After each call, the top and bottom edges remain at `y = 20` and `y = 65`. | Planned | `PaddleMovementTest`<br>`staysInPlaceWhenPaddleExactlyFitsBounds` | `Paddle.moveUp`, `Paddle.moveDown` | Not run. |
| TC-004.15 | P05.2 | JUnit | Set vertical bounds to `20` and `60`. Start with an enabled `12 × 45` paddle at `(40, 20)` and call `moveDown()` once. | The move keeps the top edge at `y >= 20`. | Planned | `PaddleMovementTest`<br>`moveDownRespectsUpperBoundaryWithOversizedPaddle` | `Paddle.moveDown`, `Paddle.move` | Not run. |
| TC-004.16 | P05.2 | JUnit | Set vertical bounds to `20` and `301`. Use an enabled `12 × 45` paddle starting at `(40, 100)` for each call to `moveUp()` and `moveDown()`. | The top edge reaches `y = 60` after moving up and `y = 140` after moving down. Each step is `40` pixels. | Planned | `PaddleMovementTest`<br>`usesWholePixelStepWhenTableHeightIsNotDivisibleBySeven` | `Paddle.moveUp`, `Paddle.moveDown` | Not run. |
| TC-004.17 | P05.2 | JUnit | Set vertical bounds to `20` and `26`. Use an enabled `12 × 4` paddle starting at `(40, 21)` for each call to `moveUp()` and `moveDown()`. | The top edge moves up on `moveUp()` and down on `moveDown()`. The paddle stays within the vertical bounds after each call. | Planned | `PaddleMovementTest`<br>`movesInRequestedDirectionWhenShortTableHasRoom` | `Paddle.moveUp`, `Paddle.moveDown` | Not run. |
| TC-005 | P05.2 | JUnit or controlled check | Check serve direction, positive and negative speeds, and values at and beyond the speed limit. | Record the original serve directions and the result for each signed input. Compare both directions against the intended speed limit. | Planned | To be assigned | Ball serve and speed methods | Not run. |
| TC-006 | P05.2 | JUnit or controlled check | Move the ball towards the top and bottom edges and a paddle. Check a normal contact and a controlled corner or overlap case. | Normal contacts reflect the ball in the expected direction. Record contact, displacement and whether each edge case completes. | Planned | To be assigned | Ball and table collision methods | Not run. |
| TC-007 | P05.2 | Manual or controlled check | Let the ball pass the left side and the right side, then observe the next serve and press **Reset**. | The opposing player gains one point per miss. Record when the next ball moves. Reset stops play and clears both scores. | Planned | — | — | Not run. |
| TC-008.1 | P05.3 | Manual | Start play and press `Q` and `A` separately. | The left paddle moves up and down, respectively. | Pass | — | — | Windows: `Q` and `A` moved the left paddle. macOS: matched Windows. |
| TC-008.2 | P05.3 | Manual defect reproduction | Check whether the right paddle is visible after starting play. | The right paddle is visible. | Fail | — | — | Windows and macOS: the right paddle was invisible. |
| TC-008.3 | P05.3 | Manual | Press `↑` and `↓` after starting play. | The right paddle moves up and down, respectively. | Blocked | — | — | Windows and macOS: movement could not be verified visually because the right paddle was invisible. |
| TC-009.1 | P05.3 | Manual | Hold and release `Q` with the left paddle away from its travel limit. | The left paddle responds while the key is held and stops after release. | Pass | — | — | Windows: no unexpected movement was observed. macOS: matched Windows. |
| TC-009.2 | P05.3 | Manual | Press `Q` and `A` together, then release both keys. | Only the left paddle responds, and it stops after release. | Planned | — | — | Windows: no unexpected left paddle movement was reported during the combined key checks. The `Q` + `A` result was not recorded separately. macOS: the left paddle moved one step in the direction of the first key pressed, then stopped. Releasing both keys did not move it. |
| TC-009.3 | P05.3 | Manual | Hold `Q` away from the travel limit and tap `X` twice, observing each tap. Compare the result with holding `Q` alone. | `X` does not interrupt movement or cause an extra step. | Fail | — | — | Windows: no unexpected movement was reported overall. The effect of `X` was not recorded separately. macOS: holding `Q` alone moved the paddle up to the top edge. While `Q` was held, the first tap of `X` stopped movement and the second moved the paddle up one extra step. |
| TC-009.4 | P05.3 | Manual | Hold `Q` away from the travel limit, switch windows, release `Q`, and return to Pong. Observe the left paddle before pressing any key, then tap `X` and try `A`. | The paddle stays still when focus returns and when `X` is pressed. `A` still moves it down. | Fail | — | — | Windows: no unexpected movement was reported overall. Movement on focus return and on the first `X` press was not recorded separately. macOS: the paddle stayed still until the first tap of `X`, which moved it up one step. Further taps moved it towards the top edge. `A` did not move it down as usual until `Q` was pressed and released in Pong. |
| TC-009.5 | P05.3 | Manual | Use `↑` or `↓` while holding `Q` or `A`, then release both keys. | Each key moves only its assigned paddle, and both paddles stop after release. | Blocked | — | — | Windows: no unexpected left paddle movement was reported during the combined key checks. The effect of `Q` + `↑` was not recorded separately. macOS: neither arrow key affected the left paddle's response to `Q` or `A`. On both systems, the invisible right paddle prevented visual verification of its response. |
| TC-009.6 | P05.3 | Manual defect reproduction | During active play, press `Tab` and try `Q` and `A`. If the controls stop responding, try pressing `Tab` again or pressing `Shift` + `Tab`. | The left paddle continues to respond to `Q` and `A` after `Tab`. | Fail | — | — | Windows: Not run. macOS: the left paddle stopped responding to `Q` and `A` after `Tab`. Pressing `Tab` again or pressing `Shift` + `Tab` restored both controls. |
| TC-010.1 | P05.3 | Manual | Launch Pong from `pong/target/classes`. | The Pong window opens. | Pass | — | `Main.main` | Windows: Pong opened from freshly compiled classes. macOS: matched Windows. |
| TC-010.2 | P05.3 | Manual | Try **Start Game** again while a game is running. Note whether the button is enabled and whether play or timing changes. | A repeated attempt does not start another game or change the running game's timing. | Planned | — | — | Windows: the run confirmed restarts after **Reset** in TC-010.4. Whether **Start Game** was tried again during active play was not confirmed. macOS: **Start Game** was greyed out and could not be clicked during active play. |
| TC-010.3 | P05.3 | Manual | Wait for a score, then click **Reset**. | Both scores return to 0–0 and the ball stops. | Pass | — | — | Windows: both scores returned to 0–0 and the ball stopped. macOS: matched Windows. |
| TC-010.4 | P05.3 | Manual | Repeat **Start Game** after **Reset** and observe the serve. | Play resumes with a new serve. | Pass | — | — | Windows: play resumed and the serve direction varied. macOS: matched Windows. |
| TC-010.5 | P05.3 | Manual | Close the window with the title-bar button during play. | The window closes and Java exits. | Pass | — | — | Windows: the window closed and Java exited with code 0. macOS: Yiwei confirmed the same close behaviour. |
| TC-010.6 | P05.3 | Controlled check | During active play, call `PongGame.close()` using the temporary Java probe described under [Programmatic close procedure](#programmatic-close-procedure) or the IntelliJ IDEA debugger. | The window is disposed and Java exits on its own. | Pass | — | `PongGame.close()` | Windows: the probe started play, called `close()` about two seconds later while the ball was moving, and printed `Displayable after close: false`. Java exited on its own with code 0. macOS: Yiwei Zhang used the IntelliJ IDEA debugger to call `PongGame.close()` during play. The window closed, `isDisplayable()` returned `false`, and Java exited on its own with code 0. |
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
- Give each independently reportable check its own row and status. Keep related checks under the same base number, such as TC-004.1 through TC-004.3. For JUnit, include the test method with its class so the result can be matched to the test runner.
- Record the observed outcome in `Actual Result` and set `Status` to `Pass`, `Fail` or `Blocked` as appropriate. For defect reproduction, say whether the observed behaviour matches the intended behaviour.
- For a rerun, append the date, tested commit title and observed outcome in the same `Actual Result` cell. Keep the earlier results and update `Status` to reflect the latest run. If the case requires both development computers, record each computer's latest result and mark the case `Pass` once both meet the expected result.
- Surefire writes XML and text reports under `pong/target/surefire-reports/`. Record a failure before the next clean run replaces its report.

### Completed checks

P04.1 and P04.2 were verified before the Maven project moved into `pong/`. Their recorded paths are relative to the repository root at the time of those checks.

- **TC-001 and TC-002 · 11 November 2026.** Both development computers verified `build(pong): configure Maven for the legacy Swing game`.
- **TC-003 · 12 November 2026.** Both development computers verified `test(pong): establish the Maven JUnit entry point`.
- **TC-004.1–TC-004.3 · 14 November 2026.** Yiwei ran Maven `test` in IntelliJ IDEA on macOS against `test(pong): cover paddle movement and vertical bounds`. The full suite ran 4 tests with 0 failures, 0 errors and 0 skips.
- **TC-004.1–TC-004.11 · 15 November 2026.** Yiwei verified `test(pong): cover additional paddle movement cases` on macOS 27.0.1 (arm64) with Oracle JDK 26.0.2.1. Running `PaddleMovementTest` directly in IntelliJ IDEA passed all 11 movement tests. Maven `test` ran those 11 tests and the paddle construction test, with 0 failures, 0 errors and 0 skips.
- **TC-008.1–TC-010.6 · Windows, 14 November 2026.** The Windows checks used the build from `build(pong): move the Maven project into pong`. Maven 3.9.11 with Temurin 26.0.2.1 compiled all nine sources from a clean export, and Pong launched from `pong/target/classes`. See each case's `Actual Result` for the Windows and macOS observations and pending checks.

### Checks to repeat

- Rerun the JUnit check on the integrated P04.2 revision.
- Repeat the clean build after P04.3.
- On Windows, repeat the combined key checks in TC-009.2 and TC-009.5, the `X` and focus checks in TC-009.3 and TC-009.4, the `Tab` check in TC-009.6, and the repeated **Start Game** attempt in TC-010.2. Carry the macOS failures in TC-009.3, TC-009.4 and TC-009.6 into P05.4 for review.

### Programmatic close procedure

1. Build the game from a clean copy with JDK 26. Create a temporary `CloseProbe.java` file.
2. In the probe's `main` method, use `SwingUtilities.invokeLater` to create a `PongGame`, call `game.run()`, and then call `GameFrame.getControlPanel().startClick()` to start play.
3. In that same callback, start a `javax.swing.Timer` with a 2,000 ms delay and set `setRepeats(false)`. In the timer's callback, call `game.close()` and print `game.window.isDisplayable()`.
4. From `pong/`, run `java --class-path target/classes /path/to/CloseProbe.java`, replacing the source path with the temporary file's location.
5. Check that the probe reports `false` and that Java returns to the terminal without intervention. Record the exit code. If Java is still running 10 seconds after the close call, record that it did not exit within the observation period before stopping the probe.
