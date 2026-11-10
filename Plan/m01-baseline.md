# M01 Legacy Pong Baseline

This record captures the original Swing game and the checks on both team members' computers before refactoring. Add the results after each run.

## Baseline version

| Field | Record |
| --- | --- |
| Baseline commit | `40340ae` — `docs(workflow): name task branches by owner and P number` |
| Run dates | Both members ran the game on 9 November 2026. |
| Launch steps | Both members opened `Main.java` in IntelliJ IDEA, ran `main()` using the gutter icon and clicked **Start Game**. |
| Evidence | The team shares gameplay observations in the P02 issue comments and development environment details in the P03 issue comments. |

## Test environments

Zihui Zeng consolidated the environment checks for [P03](https://github.com/zyw0815/COMP2059-Pong/issues/8). The macOS results come from [Yiwei Zhang's environment report](https://github.com/zyw0815/COMP2059-Pong/issues/8#issuecomment-6760376123). Yiwei will review the consolidated record.

| Environment | OS and architecture | JDK | IntelliJ IDEA and build tools | Swing launch result | JavaFX version and verification | Blockers or next check |
| --- | --- | --- | --- | --- | --- | --- |
| Yiwei Zhang's computer | macOS `27.0.1`, Apple M3 (arm64) | IDEA Project SDK: JDK 26 (arm64). Swing and standalone JavaFX ran on Oracle JDK `26.0.2.1`. Terminal `java` and `javac`: JDK 27. | IntelliJ IDEA `2026.3`. Maven worked in a separate IDEA sample project. `mvn`, `gradle` and `ant` were unavailable on the terminal `PATH`. Pong build with these tools: Not tested. | In IDEA, `Main.java` opened the Pong window, **Start Game** started play, and closing the window returned exit code `0`. | JavaFX SDK `26.0.2`: standalone sample compiled, opened a window and exited normally. Pong JavaFX build and launch: Not tested. | Confirm which JDK Maven uses for the clean Pong build. |
| Zihui Zeng's computer | Windows 11 Home (Chinese edition) `10.0.26300` (build `26300`), x64 | IDEA Project SDK displays Eclipse Temurin `26.0.2`. The `Main` launch used Temurin `26.0.2.1+1`. PowerShell: Oracle Java `25.0.2` LTS (build `25.0.2+10-LTS-69`) and `javac 25.0.2`. | IntelliJ IDEA `2026.1.5.1` (build `IU-261.27258.136`) has bundled Maven `3.9.11` selected. `mvn`, `gradle` and `ant` were unavailable in PowerShell. No Ant plugin was found in IDEA's Installed list. Pong build with these tools: Not tested. | P02 (`40340ae`): the Swing window opened and closed normally from `Main.main()` in IDEA. P03 (`8460bc8`): IDEA ran `Main` with exit code `0` using identical game sources. | Windows x64 SDK `26.0.2+3` is installed. Temurin 26 resolved the controls and FXML modules. The IDEA Swing launch classpath included the Windows SDK JARs. JavaFX build and window launch: Not tested. | Verify that the P04 build runs on JDK 26 even though PowerShell defaults to JDK 25. |

The planned JavaFX candidate was `26.0.1`. The installed SDKs recorded here are `26.0.2`. A Windows JavaFX window check and Pong's JavaFX build and launch on both computers remain open.

**P04 first check (proposed, pending agreement).** Use the same Maven entry point from a clean checkout of the same Pong revision on Windows x64 and macOS arm64. The proposed target is JDK 26. The check passes when Maven reports JDK 26 on each computer and the clean build exits with code `0` on both. The current Pong checkout has a legacy Ant build file and no Maven or Gradle build files or wrappers. The build configuration belongs to P04.

## Observed behaviour

Both members run the original game from the baseline commit and record their own observations in P02. Yiwei Zhang consolidates the results and Zihui Zeng reviews them.

| Check | Yiwei Zhang's observation | Zihui Zeng's observation | Comparison |
| --- | --- | --- | --- |
| Launch and start | The game window opened. The ball moved after clicking **Start Game**. | The game window opened. The ball moved after clicking **Start Game**. | Consistent on both computers. |
| Paddle visibility | The right paddle was invisible. | The right paddle was invisible. | Reproduced on both computers. |
| Controls | `Q` moved the left paddle up and `A` moved it down. Right paddle controls remain unverified because the paddle was invisible. | `Q` and `A` moved the left paddle. The arrow keys could not be verified while the right paddle was invisible. | Left paddle controls were consistent. Right paddle controls remain unverified. |
| Paddle boundaries | The left paddle stopped at the top and bottom limits. Further presses in the same direction did not move it. | The left paddle stopped at both vertical movement limits. The right paddle limits could not be verified. | Left paddle limits were consistent. Right paddle limits remain unverified. |
| Collisions | No issues observed when checking bounces off the top and bottom edges and the left paddle. Right paddle collisions remain unverified. | The ball bounced off the top and bottom edges and the left paddle. Right paddle collisions could not be verified. | Wall and left paddle collisions were consistent. Right paddle collisions remain unverified. |
| Scoring | No issues observed when checking that the opposite player gained a point when the ball went out on either side. | The right player scored when the ball reached the left edge. The left player scored when it reached the right edge. | Consistent on both computers. |
| Reset | **Reset** stopped the game, returned the visible paddle and ball to their starting positions, and reset both scores to zero. | **Reset** returned both scores to zero. | Both scores returned to zero on both computers. Yiwei Zhang also observed that the game stopped and the visible paddle and ball returned to their starting positions. |
| Exit | Closed the game with the macOS window close button. IntelliJ IDEA reported exit code `0`. | Closing the window exited the game normally. | Closing the window exited normally on both computers. |

### Legacy scoring and game lifecycle

- **Point.** The player on the opposite side gains one point when the ball goes out. The game resets the ball and keeps the running scores.
- **Round and match.** The legacy game has no rule that ends a round or a match. **Reset** stops play and clears both scores. The rules for ending a round or a match will be agreed during the later design work.
