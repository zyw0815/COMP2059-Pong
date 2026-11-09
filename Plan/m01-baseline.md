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

Zihui Zeng consolidates the P03 environment records. Yiwei Zhang reviews them. List the available build tools and distinguish a candidate JavaFX version from an actual build or launch result. Mark unperformed checks as `Not tested` and explain any blocker.

| Environment | OS and architecture | JDK | IntelliJ IDEA and build tools | Swing launch result | JavaFX version and verification | Blockers or next check |
| --- | --- | --- | --- | --- | --- | --- |
| Yiwei Zhang's computer | Pending | Pending | Pending | Pending | Pending | Pending |
| Zihui Zeng's computer | Pending | Pending | Pending | Pending | Pending | Pending |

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
