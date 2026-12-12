# AE2DMS-CW-20721596-20721430

[Run Pong](#run-pong) · [Bug fixes](#bug-fixes) · [Refactoring](#refactoring) · [Design patterns](#design-patterns) · [Additions](#additions) · [Testing](#testing) · [References](#references)

We migrated the supplied two-player Pong game from Swing to JavaFX. In Classic, two players compete across the court. In cooperative Breakout, they defend the same side.

| Contributor | Main work | Independent checks |
| --- | --- | --- |
| **Yiwei Zhang**<br>[scyyz45@nottingham.edu.cn](mailto:scyyz45@nottingham.edu.cn) | Session model, collisions, scoring, computer opponent, items, records, settings, integration and documentation | Repeated Zihui's JavaFX and Boss checks on macOS, including [four solo/cooperative configurations](Plan/test-plan.md#p111-macos-four-configuration-completion-repeat-reported-on-9-december). |
| **Zihui Zeng**<br>[scyzz22@nottingham.edu.cn](mailto:scyzz22@nottingham.edu.cn) | Maven setup, input and window fixes, JavaFX migration, navigation, Breakout, Boss encounters and three-environment test coordination | Reviewed the [five pattern changes](Plan/test-plan.md#p091-windows-verification-and-independent-review) that Yiwei integrated and repeated the page replacement and scoring checks on Windows. |

The [project plan](Plan/plan.md) pairs each issue owner with a reviewer. We used task branches and cross-reviewed merge requests into `develop`. We reserved `main` for accepted milestones.

## Run Pong

Use JDK 26 and Maven 3.9.16. In IntelliJ IDEA, import [`pong/pom.xml`](pong/pom.xml) and select JDK 26 for both the project and Maven runner. From the repository root:

```sh
cd pong
mvn -B "-Djava.awt.headless=true" "-DfailIfNoTests=true" clean test
mvn javafx:run
```

Choose **Start → Classic Pong → Next**, set **Players** to **Local** and **Power-ups** to **Off**, then select **Play**. Use **Q/A** for Player 1 and **↑/↓** for Player 2 (up/down). Remap either pair under **OPTION → Controls**. **Esc** pauses play.

<details>
<summary>Launch options, controls and save locations</summary>

| Where | What to do |
| --- | --- |
| Source | Maven downloads JavaFX 26.0.2 and JUnit Jupiter 5.13.4 on first use. Launch [`FxPongApplication`](pong/src/org/comp2059/pong/fx/FxPongApplication.java) in a desktop session. Use JDK 26 even though the compiler targets Java 8. |
| MAIN | Navigate with ↑/↓ and Enter. For the challenge, select **Breakout / Boss → Next → Solo** or **Cooperative**, then **Play**. INFO explains each mode. In Classic, reach 11 with a two-point lead. Switching away pauses play. |
| [Packaged builds][packaging] | Extract the whole archive. Open `Pong/Pong.exe` on Windows x64 or `Pong.app` on Apple Silicon or Intel macOS. Java and JavaFX are bundled. The builds are unsigned. The macOS builds are not notarised. There is no Linux package. |
| [`DataFiles.directory`](pong/src/org/comp2059/pong/history/DataFiles.java) | `-Dpong.dataDir=...` takes priority. Development uses `pong/data`. [Windows][windows-data] packages use `%LOCALAPPDATA%/Pong` (fallback: `~/AppData/Local/Pong`); [macOS][mac-data] uses `~/Library/Application Support/Pong`. Saves do not migrate automatically. |

</details>

## Bug fixes

Neither of us could see the right paddle in the [original game](Plan/m01-baseline.md#observed-behaviour). [Direct key-handler tests](Plan/test-plan.md#p054-evidence-review) showed that it moved. An aligned shot crossed the scoring line before reaching the paddle. That explained why changing the drawing code alone would not fix the game.

On each machine, 94 of 118 [baseline checks](Plan/plan.md#m02-reproducible-build-and-legacy-tests) passed. The 24 failures included several inputs for the same defect. We repeated the failing inputs after each fix. Once [all 143 checks passed](Plan/plan.md#m03-confirmed-legacy-defect-fixes), we switched [CI](Plan/plan.md#m04-behaviour-preserving-refactoring-and-javafx-mvc) from compilation to full regression testing before refactoring.

| Reproduction and expected behaviour | Before | Cause and correction | Same input after repair (M03) |
| --- | --- | --- | --- |
| [TC-006.33](Plan/test-plan.md#wall-and-paddle-collisions) · At (764,188), velocity (6,6) should reach the right paddle. | The paddle started outside the court at x=790. Tick four made the score 1:0. | `PongTable.resetPaddles` used the full table width. We subtracted the inset, gap and paddle width. | With the paddle at x=775 the ball rebounded left. Score 0:0. Both paddles were visible (TC-008.2). |
| [TC-005.20](Plan/test-plan.md#ball-movement-serve-direction-and-speed) · Centre the serve inside x=3…787, y=3…416. | (392,206) | The `Ball` constructor halved the span but omitted the origin. We added the origin to each half-span. | (395,209), including the three-pixel inset. |
| [TC-005.13](Plan/test-plan.md#ball-movement-serve-direction-and-speed) · Move from x=100 at −7, with a six-pixel limit. | x=93 | `Ball.speedLimitCheck` capped positive components only. We applied the same limit in both directions. | x=94. Zero and exact-limit inputs still passed. |
| [TC-006.7](Plan/test-plan.md#wall-and-paddle-collisions) · A ball at (100,7) moving (3,4) should leave the top wall. | The handler exceeded the two-second deadline in a child JVM. | An overlap loop could run indefinitely. `Ball.advanceTick` now limits contact iterations and lets the ball move away. | The call returned within the deadline, clear of the wall with vertical speed +4. |
| [TC-006.34](Plan/test-plan.md#wall-and-paddle-collisions) · A radius-six ball should hit the corner at (15,150). | No rebound. After two ticks: (10,137). | Endpoints missed a contact between ticks. We tested the [swept path][collision] against faces and corners. | P06.5: (18,137) after two ticks. Later speed tuning changed the endpoint to (19,134) in A072. Both kept the ball in play at 0:0. |
| [TC-007.9](Plan/test-plan.md#scoring-serve-timing-and-reset) · Left miss at (−4,70), now moving right at +6. Award the right player one point. | 1:0 | `PongTable.scoreSequence` inferred the side from velocity. The crossed line now determines who scores. | 0:1 and one replacement ball. TC-006.38 checks the following tick. |
| [TC-010.7](Plan/test-plan.md#keyboard-input-and-window-lifecycle) · Close during play. Expect no more updates. | Windows recorded 46 callbacks in the next 500 ms. | Disposing the window left its timer running. `PongTable.removeNotify` stopped it and cleared input. | Zero callbacks in 500 ms; the process exited normally. TC-010.8 repeated removal on both systems. |
| [TC-009.3](Plan/test-plan.md#keyboard-input-and-window-lifecycle) · Hold Q and tap X twice. Only Q should move the paddle. | First tap stopped movement; second added a step. | `PongTable.keyPressed` ran movement even for unrelated keys. We isolated held controls and cleared them on focus loss. | Neither tap affected movement on the Windows desktop or in the controlled macOS repeat. |
| [TC-004.15 and .17](Plan/test-plan.md#p068-regression-checks) · Move a paddle taller than its field, then a four-pixel paddle in a six-pixel field. | The first moved above y=20 to 15. The second stayed at 21 in both directions. | `Paddle.move` now checks clearance before clamping and preserves a one-pixel step when space remains. | The first stayed at 20; the second reached 20 or 22. All 143 regression checks passed. |

**Corner contact in M03.** Both sampled positions clear the corner. Halfway through the same tick, the ball overlaps it.

```text
TC-006.34             start            halfway           end if unchecked
Ball centre           (22,149)  ---->  (19,146)  ---->   (16,143)
Distance to corner    7.07 px          5.66 px           7.07 px
Radius = 6 px         clear            contact           clear
```

In cooperative Breakout, one Fast charge could destroy three bricks instead of two. Zihui changed [`BreakoutSession.chargeFlight`](pong/src/org/comp2059/pong/breakout/BreakoutSession.java) so only a fresh charge renews the allowance. Yiwei [repeated all four inputs on macOS](Plan/test-plan.md#p111-macos-fast-boundary-follow-up-reported-on-9-december).

| [TC-018.12](Plan/test-plan.md#p111-fast-budget-across-uncharged-returns-9-december-2026) · After one brick, 9 Dec | Expected | Before | After |
| --- | --- | --- | --- |
| Rear or front paddle returns without a charge | 20 points total | 30 with either paddle | 20 with either paddle |
| Rear or front paddle spends a fresh Fast charge | 30 points total | 30 with either paddle | 30 with either paddle; all 320 checks passed on each platform |

## Refactoring

### From a shared table to independent games

Resetting a second table changed the first ball's boundary checks without moving it. We made the bounds local, then used [Extract Class and Extract Method][refactoring] to separate decisions that change independently, following [Parnas's information-hiding criterion][parnas].

| Original responsibility and risk | Structural change | Behaviour checked |
| --- | --- | --- |
| `Ball` and `Paddle` stored static edges. A smaller second table changed what counted as a miss. | Give each [`GameSession`](pong/src/org/comp2059/pong/GameSession.java) its own immutable [`PlayfieldBounds`](pong/src/org/comp2059/pong/PlayfieldBounds.java). Pass the bounds to its ball and paddles. | [TC-015.1](Plan/test-plan.md#session-isolation): resetting a 400 × 200 table had changed both checks from false to true. Both now stay false at (395,209) on the 790 × 419 table. |
| `PongTable` handled painting, input and timing. Its `ballAction` and `scoreSequence` also changed the game state. | Extract the session. [`Ball.advanceTick`](pong/src/org/comp2059/pong/Ball.java) reports a crossed line. The session awards one point; the controller schedules the serve. | [TC-007](Plan/test-plan.md#scoring-serve-timing-and-reset): one replacement, no second point for the same miss. A test can now advance a rally without a window. |
| `Paddle` inherited public mutable coordinates from `Rectangle`. `Customization` mixed sizes, keys and colours. | Encapsulate [`Paddle`](pong/src/org/comp2059/pong/Paddle.java) geometry. Put movement in the model, remapping in [`BackgroundSettings`](pong/src/org/comp2059/pong/fx/BackgroundSettings.java) with [`Properties`][java-properties] and colours in [`BackgroundTheme`](pong/src/org/comp2059/pong/fx/BackgroundTheme.java). | [`PaddleTest`](pong/test/org/comp2059/pong/PaddleTest.java) checks clamping. [`PresentationSettingsTest`](pong/test/org/comp2059/pong/fx/PresentationSettingsTest.java) checks remapping, conflicts and reload. |
| Sonar measured [cognitive complexity][sonar] of 20 for `Ball.advanceTick` and 38 for `BallContact.sweptPaddle`. Both exceeded the threshold of 15. | Extract the scoring decisions into methods and the paddle geometry into `BallContact.PaddleSweep`. [`BallContact`](pong/src/org/comp2059/pong/BallContact.java) carries the result; `Ball` compares its time with the scoring-line crossing. | [P07.5](Plan/test-plan.md#p075-cleanup-and-static-analysis-checks): no method exceeded 15 after extraction. [TC-006](Plan/test-plan.md#wall-and-paddle-collisions): a valid save still takes priority over a simultaneous line crossing. |
| `ScorePanel.updateScore` read the current table through `GameFrame`. A replacement window could change the source of a score. | Render a session snapshot rather than looking up a global component. [`PongGameFlow`](pong/src/org/comp2059/pong/control/PongGameFlow.java) closes the previous controller before replacing it. | [TC-011.2–3](Plan/test-plan.md#migration-feature-acceptance-and-release): replacement rejects stale input; repeated close is safe. |

We treated continuous movement as a rule change. Keyboard repeat had caused an initial jump followed by a delay. Once movement used elapsed time and retained fractional pixels, [six pulse schedules](Plan/test-plan.md#continuous-javafx-paddle-input) all moved a paddle 120 pixels in 200 ms.

### JavaFX and MVC

Yiwei extracted the rules while Swing still used them. Zihui connected a JavaFX screen to the same model before migrating the full game. This let us compare both interfaces before [retiring Swing](Plan/test-plan.md#p075-swing-retirement-and-coverage-migration).

| [MVC role][mvc] | Responsibility in this game | Why the boundary matters |
| --- | --- | --- |
| Model | `GameSession`, [`MatchScore`](pong/src/org/comp2059/pong/MatchScore.java) and [`BreakoutSession`](pong/src/org/comp2059/pong/breakout/BreakoutSession.java) own movement, scores and completion. | Model tests need neither JavaFX nor a running clock. |
| Controller | [`FxPongController`](pong/src/org/comp2059/pong/fx/FxPongController.java) routes events and pulses. [`PongSessionController`](pong/src/org/comp2059/pong/control/PongSessionController.java) and [`BreakoutController`](pong/src/org/comp2059/pong/breakout/BreakoutController.java) advance their sessions. | Tests supply elapsed time directly. A suspended window must not replay missed frames on return. |
| View | [`PongView`](pong/src/org/comp2059/pong/fx/PongView.java) draws a snapshot. [`BreakoutPage`](pong/src/org/comp2059/pong/fx/BreakoutPage.java) renders `BreakoutSnapshot` and owns its scene filters and timer. | The view reads a copy of the state. Drawing the same frame twice cannot award another point. |

**[Classic at deuce](Plan/test-plan.md#p094-scoring-countdown-and-ball-feel-checks).** The right player misses at 10:10. `MatchScore` keeps play open at 11:10. `FxPongController` displays SCORE and holds the next serve until both the three-second wait and the overlay have finished. At 12:10, play stops instead. [`PongSessionCountdownTest`](pong/test/org/comp2059/pong/control/PongSessionCountdownTest.java) checks the timing.

### Design patterns

MVC separates the interface from the rules. We used five [object-oriented patterns][patterns] within those layers.

| Pattern | Problem and decision | Participants and trade-off | Verification |
| --- | --- | --- | --- |
| **Strategy** | Wall and paddle intersections need different geometry but must agree on which collision comes first. | `Ball.advanceTick` asks [`WallContactQuery`](pong/src/org/comp2059/pong/WallContactQuery.java) and [`PaddleContactQuery`](pong/src/org/comp2059/pong/PaddleContactQuery.java) for candidates through [`ContactQuery.find`](pong/src/org/comp2059/pong/ContactQuery.java). This costs three short-lived objects per moving tick. Only `Ball` decides the order. | TC-017.1, [`ContactQueryTest`](pong/test/org/comp2059/pong/ContactQueryTest.java): contact time, overlap depth and corner geometry. |
| **Observer** | Registration and reset must publish the score without triggering a rally popup. | `GameSession` registers, removes and notifies observers directly. [`ScoreObserver`](pong/src/org/comp2059/pong/ScoreObserver.java) receives score state; [`RoundObserver`](pong/src/org/comp2059/pong/RoundObserver.java) receives completed rallies for serve timing, SCORE and recording. `GamePage.release` removes its recording subscription. | TC-017.2, [`ScoreObserverTest`](pong/test/org/comp2059/pong/ScoreObserverTest.java) and [`RallyObserverTest`](pong/test/org/comp2059/pong/RallyObserverTest.java): duplicate registration, reset, removal and one event per rally. |
| **Adapter** | JavaFX keys can change; movement rules should not depend on key codes. | [`FxInputAdapter`](pong/src/org/comp2059/pong/fx/FxInputAdapter.java) converts `KeyEvent` into [`PaddleInput`](pong/src/org/comp2059/pong/control/PaddleInput.java) presses and releases. It must also clear held input on focus loss and disposal. | TC-017.3, [`FxInputAdapterTest`](pong/test/org/comp2059/pong/fx/FxInputAdapterTest.java): mapped and unrelated keys, focus and close. |
| **Factory Method** | Each destination needs different dependencies. Repeating the page replacement sequence risks leaving old controllers alive. | `FxPongApplication.ScreenCreator.show` detaches the old page. `GameScreenCreator` and `NavigationScreenCreator` override `createPage(Stage)` to return [`GamePage`](pong/src/org/comp2059/pong/fx/GamePage.java) and [`NavigationPage`](pong/src/org/comp2059/pong/fx/NavigationPage.java). Each destination needs its own creator. | [TC-017.4](Plan/test-plan.md#p091-macos-refactoring-checks): 30 game/end-page cycles in P09.1. [P09.2](Plan/test-plan.md#p092-verification-records) checked the new MAIN flow. |
| **Template Method** | Page construction varies, but attachment and cleanup must follow the same order. | Final [`FxPage.show`](pong/src/org/comp2059/pong/fx/FxPage.java) and `close` call page-specific `bind` and `release` hooks. Each page is single-use. | TC-017.5: a recording page checked binding order, rejected reuse and one release even after repeated close. |

In [P09.1](Plan/test-plan.md#p091-macos-refactoring-checks), all 132 existing checks and 23 new ones passed. We also replayed 30,000 starting states for two ticks each. Position, velocity and scoring line matched the earlier build in all 60,000 states.

## Additions

### 1. Computer opponent

We gave both opponents the same 110 ms reaction delay and 600 px/s speed limit. Only Hard predicts where to intercept a return.

| Decision | Implementation and check |
| --- | --- |
| Easy follows the last observed ball height. Hard predicts its height after wall reflections. | [`ComputerOpponent.predict`](pong/src/org/comp2059/pong/control/ComputerOpponent.java) uses delayed observations. Hard has a 10% chance of misjudging each approach. Sampling once prevents the aim from jittering between frames. [`ComputerOpponentTest`](pong/test/org/comp2059/pong/control/ComputerOpponentTest.java) controls time and randomness. [Reynolds][steering] gives the pursuit principle; the reflection rule and tuning are ours. |
| A useful pickup is not worth conceding a point. | [`PickupSteering.target`](pong/src/org/comp2059/pong/control/PickupSteering.java) checks travel and return time. [`PickupSteeringTest`](pong/test/org/comp2059/pong/control/PickupSteeringTest.java) contrasts safe detours with urgent returns. Home previews track the ball without seeking items. |

### 2. Same-side cooperation

The forward player can intercept a shot while the rear player covers a miss. Both defend the left side, so the rear player's return must pass the forward paddle on its way out.

| Rule | Implementation and check |
| --- | --- |
| Independent controls | `BreakoutController` handles rear (Q/A) and forward (↑/↓) inputs independently. [TC-018.2 and .28](Plan/test-plan.md#p111-breakout-and-boss-checks) check opposite movement and an unobstructed return. |
| Three shared lives | A miss or a projectile hitting either paddle costs one life. `BreakoutSession.loseLife` clears hazards before the next serve so simultaneous hits cannot cost two lives (TC-018.3 and .10). |

### 3. Power-ups

We separated paddle size from shot speed. Catching Fast while enlarged arms the next return without cancelling Grow or accelerating a ball already in flight.

| Mechanic | Rule and implementation | Verification |
| --- | --- | --- |
| Grow / Shrink | [`PowerUpEffects.activate`](pong/src/org/comp2059/pong/PowerUpEffects.java) sets length to 1.5× or 0.5× the original for six active seconds. Repeat pickups refresh rather than multiply. | [`PowerUpEffectsTest`](pong/test/org/comp2059/pong/PowerUpEffectsTest.java): ownership, replacement and expiry. |
| Fast / Slow | `PowerUpEffects.takeShotMultiplier` applies 1.5× or 0.5× speed on the collector's next hit. Unused charges expire after six active seconds. In Classic an opponent return ends the flight effect. | [`GameSessionPowerUpTest`](pong/test/org/comp2059/pong/GameSessionPowerUpTest.java): missed catches, charge ownership, returns, expiry and reset. A272 checks pause. |
| Paddle motion with items on or off | [`PaddleDeflection`](pong/src/org/comp2059/pong/PaddleDeflection.java) adds 25% of actual paddle velocity before shot scaling. Moving returns are capped at 65° from horizontal. Purely vertical rebounds and paddles held still at a boundary are unchanged. | [`PaddleDeflectionTest`](pong/test/org/comp2059/pong/PaddleDeflectionTest.java), TC-019.18: with post-reflection components (300,100), paddle speeds +600, −600 and 0 give vertical speeds 250, −50 and 100. |

### 4. Brick challenge

The first shield has three columns of eight bricks. Two gaps in the second formation change the available angles. Fast can break two bricks before rebounding. Slow leaves the first brick intact.

| State change | Implementation and check |
| --- | --- |
| Clear 24 bricks, then 22 | `BreakoutSession.brickContact` awards 10 points per brick destroyed. [`BreakoutSessionTest`](pong/test/org/comp2059/pong/breakout/BreakoutSessionTest.java) checks that Slow cannot score and an uncharged return cannot renew Fast (TC-018.12–14). |
| Prepare the next serve | Clearing a formation restores one shared life up to three. `BreakoutSession.beginServe` clears temporary effects so a charge cannot carry into a fresh formation (TC-018.4 and .42). |

### 5. Three-phase Boss

Clearing bricks opens a path to a separate target. The Boss is visible from the first serve, but only the exposed core takes damage.

| Phase | Player decision | Rule and check |
| --- | --- | --- |
| 1 · Shielded | Aim for bricks, not the core. | Hitting the shielded Boss causes a rebound without damage (TC-018.5). |
| 2 · Moving Boss | Leave the red warning lane before the shot arrives. | `BreakoutSession.updateAttack` gives one second of warning. Pausing stops the clock. In cooperation the target alternates between paddles (TC-018.9, .30). |
| 3 · Exposed core | Choose between a safe return and a charged attack. | `BreakoutSession.resolve` removes 1 HP for normal or Slow hits and 2 for Fast. The warning shortens to 0.7 s. Defeating the 20 HP core records the remaining lives before the final reward (TC-018.6–7, .42). |

<details>
<summary>Menus, feedback and local records</summary>

| Feature | Decision | Check |
| --- | --- | --- |
| MAIN / INFO | Home demonstrations use separate sessions so they cannot change results. Boss previews dodge incoming shots. INFO explains the current controls and rules. | [`PongPreviewControllerTest`](pong/test/org/comp2059/pong/control/PongPreviewControllerTest.java), [`BreakoutPreviewControllerTest`](pong/test/org/comp2059/pong/breakout/BreakoutPreviewControllerTest.java) |
| OPTION | Eight palettes apply to menus and courts. English and Chinese retain player names and key labels. Nine selectable [`AudioClip`][audio] cues distinguish events. Against the computer only the human's miss plays the loss cue. | [`BackgroundContrastTest`](pong/test/org/comp2059/pong/fx/BackgroundContrastTest.java) uses [contrast benchmarks][wcag]; [`UiTextTest`](pong/test/org/comp2059/pong/fx/UiTextTest.java), [`GameSoundsTest`](pong/test/org/comp2059/pong/fx/GameSoundsTest.java). Fonts: [Barlow](pong/resources/org/comp2059/pong/fx/fonts/Barlow-OFL.txt) and [Chakra Petch](pong/resources/org/comp2059/pong/fx/fonts/ChakraPetch-OFL.txt) licences. |
| History | Store names, date and result only for completed games. [`CompletionRecorder`](pong/src/org/comp2059/pong/history/CompletionRecorder.java) retries with the original identity. [`HistoryStore`](pong/src/org/comp2059/pong/history/HistoryStore.java) uses [file locks][java-channel] and [atomic replacement][java-files]. If replacement is unsupported, saving fails without overwriting the previous history. | [`HistoryStoreTest`](pong/test/org/comp2059/pong/history/HistoryStoreTest.java) checks quoted names and damaged files. [`CompletionRecorderTest`](pong/test/org/comp2059/pong/history/CompletionRecorderTest.java) checks retries and duplicate callbacks. |
| Rankings | Compare victories only within the same mode, difficulty and item setting. Use Classic point margin or Boss lives, then shorter active time. Dates order ties without changing rank. Local two-player Classic games stay in history. | [`RankingsTest`](pong/test/org/comp2059/pong/history/RankingsTest.java), [completed-game checks](Plan/test-plan.md#p121-case-results) |

</details>

## Testing

### Objectives and strategy

Our [test plan](Plan/test-plan.md) tracks which behaviours a change should preserve and which it should correct. [JUnit Jupiter 5.13.4][junit] unit tests isolate geometry, time and score. Integration tests follow input through a session or reload saved games. When we [retired Swing](Plan/test-plan.md#p075-swing-retirement-and-coverage-migration), the suite fell from 161 invocations to 132. We kept 70, removed 91 tied to Swing or stepped input, and added 62 session and controller checks.

### Test-driven development (TDD)

We used [test-first development][tdd] for selected rules. At 11:9, both “first to eleven” and “win by two” give the same winner. Testing 11:10 exposed the difference.

| Rule and evidence | Red | Green | Refactoring or regression |
| --- | --- | --- | --- |
| [P09.4 · 8 Dec](Plan/test-plan.md#p094-final-contract-verification) · [`MatchScoreTest`](pong/test/org/comp2059/pong/MatchScoreTest.java) | One of two checks failed. The game ended at 11:10. | Require a two-point lead. Both passed. | 157 passed. The current test also continues through 40:40 and rejects points after 42:40. |
| P09.4 · [`RallyObserverTest`](pong/test/org/comp2059/pong/RallyObserverTest.java) | Missing subscription methods stopped test compilation. JUnit did not run. | Publish one `RoundResult` after each rally. All five observer checks passed. | Extracting snapshot logic preserved all 169 passes. |
| [P10.1 · 8 Dec](Plan/test-plan.md#p101-final-rule-development-checks) · effects and collection | The effect tests failed to compile until the API existed. The session tests then exposed missing integration methods at compile time. | 13 effect checks passed, followed by 26 session checks. | Clean suites grew from 190 to 203 and then 229 passes. We tested the computer opponent and UI after implementing them. |
| [P12.1 · 11 Dec](Plan/test-plan.md#p121-macos-verification-11-december-2026) · save once | Replaying the test-only checkpoint gave three assertion failures in four runnable tests. | The same four passed with atomic save and retry. | 411 passed. This repeated the earlier development sequence. |

### Environment and results

On [12 December 2026](Plan/test-plan.md#p131-source-zip-verification-12-december-2026), we tested the same M05 source ZIP in three environments. Each run passed all 433 invocations with zero failures, errors or skips.

| Run | Executor | System and JDK | Clean suite | Exit codes: MAIN / title bar |
| --- | --- | --- | --- | --- |
| A | Yiwei Zhang | macOS 27.2.1 arm64, Oracle 26.0.2.1 | 433/433 | 0 / 0 |
| B | Zihui Zeng | Windows 11 x64, Temurin 26.0.2.1 | 433/433 | 0 / 0 |
| C | Zihui Zeng | Laboratory Windows 11 Education x64, Oracle 26.0.1 | 433/433 | 0 / 0 |

### Complete automated test cases

A001–A433 identify individual invocations from run A, including each parameter set. Numbered links open the test method. Results summarise the passing assertions and include selected coordinates from the test logs.

| Module | Classes | Methods | Invocations |
| --- | ---: | ---: | ---: |
| [Core](pong/test/org/comp2059/pong/) | 15 | 171 | 217 |
| [Controls](pong/test/org/comp2059/pong/control/) | 8 | 65 | 82 |
| [Breakout](pong/test/org/comp2059/pong/breakout/) | 3 | 37 | 65 |
| [JavaFX](pong/test/org/comp2059/pong/fx/) | 10 | 29 | 37 |
| [Records](pong/test/org/comp2059/pong/history/) | 4 | 24 | 32 |
| **Total** | **40** | **326** | **433** |

<details>
<summary>Core: ball, contacts and paddles (125)</summary>

| Test class | Cases | Shared setup and notation |
| --- | --- | --- |
| [`BallMovementTest`](pong/test/org/comp2059/pong/BallMovementTest.java) | A001–021 | Standalone radius-6 ball, starting at (100,100) except for centring checks. Velocity components are in pixels per tick. |
| [`BallRallySpeedTest`](pong/test/org/comp2059/pong/BallRallySpeedTest.java) | A022–029 | Ball from a 790×419 session. Speed is the magnitude in pixels per tick. |
| [`BallCollisionTest`](pong/test/org/comp2059/pong/BallCollisionTest.java) | A030–047 | Radius 6; walls at y=3 and 416; 10×110 paddles at (5,150) and (775,150). Pairs give centre and velocity. |
| [`BallCollisionTerminationTest`](pong/test/org/comp2059/pong/BallCollisionTerminationTest.java) | A048–052 | Each radius-6 ball runs in a separate JVM. After startup the probe must report a result and exit normally within 2 s. Pairs give centre and velocity. |
| [`ContactQueryTest`](pong/test/org/comp2059/pong/ContactQueryTest.java) | A053–061 | Bounds x=3..787, y=3..416. Radius 6, one tick available unless stated. Paddles measure 10×110 at y=150. |
| [`GameSessionCollisionTest`](pong/test/org/comp2059/pong/GameSessionCollisionTest.java) | A062–080 | 790×419 session. Paddles at (5,150) and (775,150) unless stated. Pairs give ball centre and incoming velocity. Rebounds retain the original ball at 0:0. |
| [`PaddleTest`](pong/test/org/comp2059/pong/PaddleTest.java) | A081–093 | Unless stated, a 12×45 paddle starts at (40,100) in a field spanning y=20..300. Positive distances move down. |
| [`PaddleDeflectionTest`](pong/test/org/comp2059/pong/PaddleDeflectionTest.java) | A094–125 | Velocity triples are (vx, vy, paddle speed), positive downwards. Session comparisons use matched paddle positions and incoming (±3,1) after 10 ms of input. |

| `BallMovementTest` | Method under test | Input | Expected result | Actual result |
| --- | --- | --- | --- | --- |
| [A001](pong/test/org/comp2059/pong/BallMovementTest.java#L24 "movesDownRightAtSpeedLimit") | `Ball.advanceTick` | Velocity (6,6) | Initial direction (1,1); centre (106,106) after one tick | Pass · (106,106) |
| [A002](pong/test/org/comp2059/pong/BallMovementTest.java#L29 "movesUpRightAtSpeedLimit") | `Ball.advanceTick` | Velocity (6,-6) | Initial direction (1,-1); centre (106,94) after one tick | Pass · (106,94) |
| [A003](pong/test/org/comp2059/pong/BallMovementTest.java#L34 "movesDownLeftAtSpeedLimit") | `Ball.advanceTick` | Velocity (-6,6) | Initial direction (-1,1); centre (94,106) after one tick | Pass · (94,106) |
| [A004](pong/test/org/comp2059/pong/BallMovementTest.java#L39 "movesUpLeftAtSpeedLimit") | `Ball.advanceTick` | Velocity (-6,-6) | Initial direction (-1,-1); centre (94,94) after one tick | Pass · (94,94) |
| [A005](pong/test/org/comp2059/pong/BallMovementTest.java#L44 "keepsPositiveXAndNegativeYBelowSpeedLimit") | `Ball.advanceTick` | Velocity (4,-3) | Centre (104,97) after one tick | Pass · (104,97) |
| [A006](pong/test/org/comp2059/pong/BallMovementTest.java#L49 "keepsNegativeXAndPositiveYBelowSpeedLimit") | `Ball.advanceTick` | Velocity (-4,3) | Centre (96,103) after one tick | Pass · (96,103) |
| [A007](pong/test/org/comp2059/pong/BallMovementTest.java#L54 "keepsXUnchangedAtZeroHorizontalSpeed") | `Ball.advanceTick` | Velocity (0,-3) | Initial direction (0,-1); centre (100,97) after one tick | Pass · (100,97) |
| [A008](pong/test/org/comp2059/pong/BallMovementTest.java#L59 "keepsYUnchangedAtZeroVerticalSpeed") | `Ball.advanceTick` | Velocity (4,0) | Initial direction (1,0); centre (104,100) after one tick | Pass · (104,100) |
| [A009](pong/test/org/comp2059/pong/BallMovementTest.java#L64 "staysInPlaceAtZeroSpeed") | `Ball.advanceTick` | Velocity (0,0) | Initial direction (0,0); centre (100,100) after one tick | Pass · (100,100) |
| [A010](pong/test/org/comp2059/pong/BallMovementTest.java#L69 "clampsHorizontalSpeedJustAbovePositiveLimit") | `Ball.advanceTick` | Velocity (7,0) | Centre (106,100) after one tick | Pass · (106,100) |
| [A011](pong/test/org/comp2059/pong/BallMovementTest.java#L74 "clampsVerticalSpeedJustAbovePositiveLimit") | `Ball.advanceTick` | Velocity (0,7) | Centre (100,106) after one tick | Pass · (100,106) |
| [A012](pong/test/org/comp2059/pong/BallMovementTest.java#L79 "clampsHorizontalSpeedJustBeyondNegativeLimit") | `Ball.advanceTick` | Velocity (-7,0) | Centre (94,100) after one tick | Pass · (94,100) |
| [A013](pong/test/org/comp2059/pong/BallMovementTest.java#L84 "clampsVerticalSpeedJustBeyondNegativeLimit") | `Ball.advanceTick` | Velocity (0,-7) | Centre (100,94) after one tick | Pass · (100,94) |
| [A014](pong/test/org/comp2059/pong/BallMovementTest.java#L89 "clampsBothPositiveSpeedComponents") | `Ball.advanceTick` | Velocity (20,20) | Centre (106,106) after one tick | Pass · (106,106) |
| [A015](pong/test/org/comp2059/pong/BallMovementTest.java#L94 "clampsPositiveXAndNegativeY") | `Ball.advanceTick` | Velocity (20,-20) | Centre (106,94) after one tick | Pass · (106,94) |
| [A016](pong/test/org/comp2059/pong/BallMovementTest.java#L99 "clampsNegativeXAndPositiveY") | `Ball.advanceTick` | Velocity (-20,20) | Centre (94,106) after one tick | Pass · (94,106) |
| [A017](pong/test/org/comp2059/pong/BallMovementTest.java#L104 "clampsBothNegativeSpeedComponents") | `Ball.advanceTick` | Velocity (-20,-20) | Centre (94,94) after one tick | Pass · (94,94) |
| [A018](pong/test/org/comp2059/pong/BallMovementTest.java#L109 "centresServeBallInOddSizedField") | `Ball(PlayfieldBounds, int, int, int)` | Bounds x=0..201, y=0..161 | Centre (100,80) | Pass · (100,80) |
| [A019](pong/test/org/comp2059/pong/BallMovementTest.java#L114 "centresServeBallWithinInsetBounds") | `Ball(PlayfieldBounds, int, int, int)` | Bounds x=3..787, y=3..416 | Centre (395,209) | Pass · (395,209) |
| [A020](pong/test/org/comp2059/pong/BallMovementTest.java#L125 "samplesRandomizedServeDirectionsAndMagnitudes") | `Ball.randomizeStartDirection` | 128 randomised serves from (3,4) velocity | All four diagonal directions appear | Pass · all four diagonals |
| [A021](pong/test/org/comp2059/pong/BallMovementTest.java#L147 "checksSpeedBeforeAndAfterMovingOnServe") | `Ball.advanceTick` | Randomise (20,20) up to 64 times; sample both signs per axis | Each axis moves at most 6 px per tick | Pass · steps (6,−6), (−6,6) |

| `BallRallySpeedTest` | Method under test | Input | Expected result | Actual result |
| --- | --- | --- | --- | --- |
| [A022](pong/test/org/comp2059/pong/BallRallySpeedTest.java#L12 "serveUsesTheSlowerCandidateSpeed") | `GameSession.reset` | Reset a new session | Serve speed √18, below 600 px/s | Pass · √18 |
| [A023](pong/test/org/comp2059/pong/BallRallySpeedTest.java#L19 "validPaddleReboundAddsOneSmallIncrement") | `Ball.advanceTick` | Left hit at (20,200), velocity (-3,0) | Travels right at speed 3.3 | Pass · 3.3 right |
| [A024](pong/test/org/comp2059/pong/BallRallySpeedTest.java#L29 "wallReboundDoesNotChangeSpeed") | `Ball.advanceTick` | At (395,8), velocity (0,-3) | Travels down at speed 3 | Pass · 3 down |
| [A025](pong/test/org/comp2059/pong/BallRallySpeedTest.java#L39 "cornerReboundDoesNotLoseMagnitudeThroughComponentClipping") | `Ball.advanceTick` | At (21,146), velocity (-6,6); left corner | Travels right at speed 7.8 | Pass · 7.8 right |
| [A026](pong/test/org/comp2059/pong/BallRallySpeedTest.java#L50 "repeatedPaddleHitsCannotExceedTheTotalSpeedCap") | `Ball.advanceTick` | 100 left hits, each at (20,200) with (-8,0) | Speed 7.8 after each hit | Pass · 7.8 both times |
| [A027](pong/test/org/comp2059/pong/BallRallySpeedTest.java#L61 "separatingPaddleContactDoesNotAccelerate") | `Ball.advanceTick` | At (20,200), velocity (3,0); leaving left paddle | Speed stays at 3 | Pass · 3 throughout |
| [A028](pong/test/org/comp2059/pong/BallRallySpeedTest.java#L70 "replacementServeRestoresInitialSpeed") | `GameSession.advanceTick` | Hit left paddle at (-6,0), then miss on right | Speed rises above √18, then returns to √18 | Pass · back to √18 |
| [A029](pong/test/org/comp2059/pong/BallRallySpeedTest.java#L81 "totalSpeedLimitPreservesVelocityDirection") | `Ball.advanceTick` | At (395,209), velocity (20,-20) | Speed 7.8; equal and opposite components, up-right | Pass · 7.8 up-right |

| `BallCollisionTest` | Method under test | Input | Expected result | Actual result |
| --- | --- | --- | --- | --- |
| [A030](pong/test/org/comp2059/pong/BallCollisionTest.java#L16 "leavesBallUnchangedBeforeTopWall") | `Ball.collidesWithBoundaryHorizontal` | (100,10), (3,-4) | No contact; centre and velocity unchanged | Pass · no contact |
| [A031](pong/test/org/comp2059/pong/BallCollisionTest.java#L22 "leavesBallUnchangedBeforeBottomWall") | `Ball.collidesWithBoundaryHorizontal` | (100,409), (3,4) | No contact; centre and velocity unchanged | Pass · no contact |
| [A032](pong/test/org/comp2059/pong/BallCollisionTest.java#L28 "reflectsAtTopWall") | `Ball.advanceTick` | (100,9), (3,-4) | Clears wall with velocity (3,4) | Pass · (3,4) |
| [A033](pong/test/org/comp2059/pong/BallCollisionTest.java#L34 "reflectsAtBottomWall") | `Ball.advanceTick` | (100,410), (3,4) | Clears wall with velocity (3,-4) | Pass · (3,−4) |
| [A034](pong/test/org/comp2059/pong/BallCollisionTest.java#L40 "resolvesTopWallOverlapOnce") | `Ball.advanceTick` | (100,7), (3,-4); two ticks | Clears wall on first tick; keeps (3,4) on second | Pass · (3,4) retained |
| [A035](pong/test/org/comp2059/pong/BallCollisionTest.java#L46 "resolvesBottomWallOverlapOnce") | `Ball.advanceTick` | (100,412), (3,4); two ticks | Clears wall on first tick; keeps (3,-4) on second | Pass · (3,−4) retained |
| [A036](pong/test/org/comp2059/pong/BallCollisionTest.java#L52 "reflectsFromLeftPaddleFront") | `Ball.advanceTick` | Left paddle, (20,200), (-6,2) | Clears paddle with velocity (6,2) | Pass · (6,2) |
| [A037](pong/test/org/comp2059/pong/BallCollisionTest.java#L59 "reflectsFromRightPaddleFront") | `Ball.advanceTick` | Right paddle, (770,200), (6,-2) | Clears paddle with velocity (-6,-2) | Pass · (−6,−2) |
| [A038](pong/test/org/comp2059/pong/BallCollisionTest.java#L66 "leavesBallUnchangedBeforePaddle") | `Ball.collidesWithPaddle` | Left paddle, (22,200), (-6,0) | No contact; centre and velocity unchanged | Pass · no contact |
| [A039](pong/test/org/comp2059/pong/BallCollisionTest.java#L72 "clearsTopOfPaddle") | `Ball.collidesWithPaddle` | Left paddle, (20,143), (-6,0) | No contact; centre and velocity unchanged | Pass · no contact |
| [A040](pong/test/org/comp2059/pong/BallCollisionTest.java#L78 "clearsBottomOfPaddle") | `Ball.collidesWithPaddle` | Left paddle, (20,267), (-6,0) | No contact; centre and velocity unchanged | Pass · no contact |
| [A041](pong/test/org/comp2059/pong/BallCollisionTest.java#L84 "observesTopFaceContact") | `Ball.advanceTick` | Left paddle, (10,145), (0,4) | Starts in contact; clears short face in one tick | Pass · (10,140) |
| [A042](pong/test/org/comp2059/pong/BallCollisionTest.java#L90 "observesBottomFaceContact") | `Ball.advanceTick` | Left paddle, (10,265), (0,-4) | Starts in contact; clears short face in one tick | Pass · (10,269) |
| [A043](pong/test/org/comp2059/pong/BallCollisionTest.java#L96 "detectsTruePaddleCornerContact") | `Ball.advanceTick` | Left corner, (19,146), (-3,4) | Overlap detected and cleared in one tick | Pass · (23,142) |
| [A044](pong/test/org/comp2059/pong/BallCollisionTest.java#L109 "avoidsFalseCornerRebound") | `Ball.collidesWithPaddle` | Left paddle, (20,145), (-4,-4) | No contact; centre and velocity unchanged | Pass · corner clear |
| [A045](pong/test/org/comp2059/pong/BallCollisionTest.java#L115 "preservesMotionAwayFromLeftPaddle") | `Ball.advanceTick` | Left paddle, (20,200), (6,0) | Moves right; clear on court side by tick 2 | Pass · right by tick 2 |
| [A046](pong/test/org/comp2059/pong/BallCollisionTest.java#L121 "preservesMotionAwayFromRightPaddle") | `Ball.advanceTick` | Right paddle, (770,200), (-6,0) | Moves left; clear on court side by tick 2 | Pass · left by tick 2 |
| [A047](pong/test/org/comp2059/pong/BallCollisionTest.java#L127 "clearsDeepOverlapAcrossBoundedTicks") | `Ball.advanceTick` | Inside left paddle, (10,200), (-3,1) | Clear at x≥21 within 8 ticks; next tick continues right at same velocity | Pass · 11 pixels |

| `BallCollisionTerminationTest` | Method under test | Input | Expected result | Actual result |
| --- | --- | --- | --- | --- |
| [A048](pong/test/org/comp2059/pong/BallCollisionTerminationTest.java#L26 "doesNotStallWhenLeavingTopWall") | `Ball.advanceTick` | (100,7), (3,4); top wall | Returns moving down, clear of wall | Pass · (102,11) |
| [A049](pong/test/org/comp2059/pong/BallCollisionTerminationTest.java#L35 "doesNotStallWhenLeavingBottomWall") | `Ball.advanceTick` | (100,412), (3,-4); bottom wall | Returns moving up, clear of wall | Pass · (102,407) |
| [A050](pong/test/org/comp2059/pong/BallCollisionTerminationTest.java#L44 "doesNotStallWithZeroVerticalSpeed") | `Ball.advanceTick` | (100,7), (3,0); top wall overlap | Returns within 2 s | Pass · (102,9) |
| [A051](pong/test/org/comp2059/pong/BallCollisionTerminationTest.java#L50 "doesNotStallBetweenWalls") | `Ball.advanceTick` | (100,6), (3,4); walls at y=0 and 12 | Returns within 2 s | Pass · (100,6) |
| [A052](pong/test/org/comp2059/pong/BallCollisionTerminationTest.java#L56 "doesNotStallOnStationaryPaddleOverlap") | `Ball.advanceTick` | (20,200), (0,0); left paddle overlap | Returns within 2 s | Pass · (21,200) |

| `ContactQueryTest` | Method under test | Input | Expected result | Actual result |
| --- | --- | --- | --- | --- |
| [A053](pong/test/org/comp2059/pong/ContactQueryTest.java#L15 "queriesWallPlane [1]") | `WallContactQuery.find` | At (100,10), velocity (0,-6) | Contact at 1/6 tick, normal (0,1), depth 0 | Pass · 1/6, ny=+1 |
| [A054](pong/test/org/comp2059/pong/ContactQueryTest.java#L15 "queriesWallPlane [2]") | `WallContactQuery.find` | At (100,409), velocity (0,6) | Contact at 1/6 tick, normal (0,-1), depth 0 | Pass · 1/6, ny=−1 |
| [A055](pong/test/org/comp2059/pong/ContactQueryTest.java#L27 "queriesInitialWallOverlap [1]") | `WallContactQuery.find` | Stationary at (100,5) | Contact at time 0, depth 4, vertical normal 1 | Pass · depth 4 |
| [A056](pong/test/org/comp2059/pong/ContactQueryTest.java#L27 "queriesInitialWallOverlap [2]") | `WallContactQuery.find` | Stationary at (100,415) | Contact at time 0, depth 5, vertical normal -1 | Pass · depth 5 |
| [A057](pong/test/org/comp2059/pong/ContactQueryTest.java#L37 "rejectsWallOutsideRemainingTime") | `WallContactQuery.find` | y=10, vy=-6 for 0.1 tick; then stationary at y=200 | Neither query returns a hit | Pass · two misses |
| [A058](pong/test/org/comp2059/pong/ContactQueryTest.java#L45 "queriesPaddleFrontFace [1]") | `PaddleContactQuery.find` | Paddle x=5; ball (22,200), velocity (-6,0) | Contact at 1/6 tick, normal (1,0); paddle stays at x=5 | Pass · 1/6, nx=1 |
| [A059](pong/test/org/comp2059/pong/ContactQueryTest.java#L45 "queriesPaddleFrontFace [2]") | `PaddleContactQuery.find` | Paddle x=775; ball (768,200), velocity (6,0) | Contact at 1/6 tick, normal (-1,0); paddle stays at x=775 | Pass · 1/6, nx=−1 |
| [A060](pong/test/org/comp2059/pong/ContactQueryTest.java#L57 "delegatesCornerGeometryWithoutChangingIt") | `PaddleContactQuery.find` | Paddle x=5; ball (22,144), velocity (-6,6) | Time, normal and depth match `BallContact.sweptPaddle` | Pass · same geometry |
| [A061](pong/test/org/comp2059/pong/ContactQueryTest.java#L71 "overlapPrecedesSweepAndEmptyPaddlesDoNotContact") | `PaddleContactQuery.find` | Paddle x=5; ball (18,200), velocity (6,0); then empty paddle at origin | Initial contact at time 0, depth 3; empty paddle returns no hit | Pass · depth 3; then miss |

| `GameSessionCollisionTest` | Method under test | Input | Expected result | Actual result |
| --- | --- | --- | --- | --- |
| [A062](pong/test/org/comp2059/pong/GameSessionCollisionTest.java#L21 "reboundsOnceAtLeftFace") | `GameSession.advanceTick` | (21,200), (-6,2) | Clear and moving right by tick 2; still moving right on tick 3 | Pass · tick 2: (33,204) |
| [A063](pong/test/org/comp2059/pong/GameSessionCollisionTest.java#L27 "reboundsOnceAtRightFace") | `GameSession.advanceTick` | (769,200), (6,-2) | Clear and moving left by tick 2; still moving left on tick 3 | Pass · tick 2: (756,195) |
| [A064](pong/test/org/comp2059/pong/GameSessionCollisionTest.java#L33 "recordsDisplacementAfterWallRebound") | `GameSession.advanceTick` | (100,9), (3,-4) | Clears top wall moving down | Pass · (103,13) |
| [A065](pong/test/org/comp2059/pong/GameSessionCollisionTest.java#L44 "recordsDisplacementAfterPaddleRebound") | `GameSession.advanceTick` | (20,200), (-6,2) | Clears left paddle moving right | Pass · (26,201) |
| [A066](pong/test/org/comp2059/pong/GameSessionCollisionTest.java#L55 "resolvesTopWallAndLeftPaddleContact") | `GameSession.advanceTick` | (20,8), (-3,-4); left paddle (5,3) | Clears both surfaces moving down-right in one tick | Pass · (23,11) |
| [A067](pong/test/org/comp2059/pong/GameSessionCollisionTest.java#L65 "resolvesBottomWallAndRightPaddleContact") | `GameSession.advanceTick` | (770,411), (3,4); right paddle (775,306) | Clears both surfaces moving up-left in one tick | Pass · (766,407) |
| [A068](pong/test/org/comp2059/pong/GameSessionCollisionTest.java#L75 "leftPaddleHitDoesNotScore") | `GameSession.advanceTick` | (8,200), (-6,0); left paddle (5,154) | Rebounds right despite scoring-line overlap | Pass · (14,200) |
| [A069](pong/test/org/comp2059/pong/GameSessionCollisionTest.java#L84 "rightPaddleHitClearingLineDoesNotScore") | `GameSession.advanceTick` | (786,200), (6,0); right paddle (790,154) | Rebounds left despite scoring-line overlap | Pass · (779,200) |
| [A070](pong/test/org/comp2059/pong/GameSessionCollisionTest.java#L93 "rightPaddleHitNearScoringLineDoesNotScore") | `GameSession.advanceTick` | (788,200), (6,0); right paddle (790,154) | Rebounds left despite scoring-line overlap | Pass · (781,200) |
| [A071](pong/test/org/comp2059/pong/GameSessionCollisionTest.java#L102 "alignedBallCanReachDefaultRightPaddle") | `GameSession.advanceTick` | (764,188), (6,6); default paddles | Rebounds left within 4 ticks | Pass · (768,193) |
| [A072](pong/test/org/comp2059/pong/GameSessionCollisionTest.java#L111 "detectsCornerCrossingWithinSpeedLimit") | `GameSession.advanceTick` | (22,149), (-6,-6); two ticks | Nonzero velocity along or away from corner; centre on court side within rounding tolerance | Pass · (19,134) |
| [A073](pong/test/org/comp2059/pong/GameSessionCollisionTest.java#L141 "overspeedBallReboundsBeforeScoring") | `GameSession.advanceTick` | (30,200), (-40,0) | Rebounds right within 12 ticks | Pass · (27,200) |
| [A074](pong/test/org/comp2059/pong/GameSessionCollisionTest.java#L147 "resolvesTopContactReachedDuringTick") | `GameSession.advanceTick` | (100,13), (3,-6) | Clear of wall and moving down by tick 2 | Pass · (106,17) |
| [A075](pong/test/org/comp2059/pong/GameSessionCollisionTest.java#L153 "resolvesBottomContactReachedDuringTick") | `GameSession.advanceTick` | (100,406), (3,6) | Clear of wall and moving up by tick 2 | Pass · (106,402) |
| [A076](pong/test/org/comp2059/pong/GameSessionCollisionTest.java#L164 "awardsOnePointWhenWallReboundReachesScoringLine [1]") | `GameSession.advanceTick` | (10,9), (-6,-6); three ticks | At line on tick 1; one replacement and 0:1 on tick 2; unchanged on tick 3 | Pass · tick 2: 0:1 |
| [A077](pong/test/org/comp2059/pong/GameSessionCollisionTest.java#L164 "awardsOnePointWhenWallReboundReachesScoringLine [2]") | `GameSession.advanceTick` | (780,9), (6,-6); three ticks | At line on tick 1; one replacement and 1:0 on tick 2; unchanged on tick 3 | Pass · tick 2: 1:0 |
| [A078](pong/test/org/comp2059/pong/GameSessionCollisionTest.java#L164 "awardsOnePointWhenWallReboundReachesScoringLine [3]") | `GameSession.advanceTick` | (10,410), (-6,6); three ticks | At line on tick 1; one replacement and 0:1 on tick 2; unchanged on tick 3 | Pass · tick 2: 0:1 |
| [A079](pong/test/org/comp2059/pong/GameSessionCollisionTest.java#L164 "awardsOnePointWhenWallReboundReachesScoringLine [4]") | `GameSession.advanceTick` | (780,410), (6,6); three ticks | At line on tick 1; one replacement and 1:0 on tick 2; unchanged on tick 3 | Pass · tick 2: 1:0 |
| [A080](pong/test/org/comp2059/pong/GameSessionCollisionTest.java#L199 "continuesAfterWallAndPaddleCornerContact") | `GameSession.advanceTick` | (19,9), (-6,-6); left paddle (5,11) | Six ticks within 2 s; still moving clear of paddle on tick 6 | Pass · (47,25) |

| `PaddleTest` | Method under test | Input | Expected result | Actual result |
| --- | --- | --- | --- | --- |
| [A081](pong/test/org/comp2059/pong/PaddleTest.java#L19 "constructorSetsPositionAndSize") | `Paddle(int, int, int, int)` | Width 12, height 45, x=20, y=30 | Bounds (20,30,12,45) | Pass · (20,30,12,45) |
| [A082](pong/test/org/comp2059/pong/PaddleTest.java#L25 "movesByRequestedDistanceWithinBounds") | `Paddle.move` | Move +15 | Bounds (40,115,12,45) | Pass · y=115 |
| [A083](pong/test/org/comp2059/pong/PaddleTest.java#L32 "clampsTopEdgeAtUpperBoundary") | `Paddle.move` | Move -100 | Top y=20 | Pass · y=20 |
| [A084](pong/test/org/comp2059/pong/PaddleTest.java#L39 "clampsBottomEdgeAtLowerBoundary") | `Paddle.move` | Move +200 | Top y=255, bottom y=300 | Pass · y=255 |
| [A085](pong/test/org/comp2059/pong/PaddleTest.java#L48 "movesUpByRequestedDistanceWithinBounds") | `Paddle.move` | Move -15 | Bounds (40,85,12,45) | Pass · y=85 |
| [A086](pong/test/org/comp2059/pong/PaddleTest.java#L55 "reachesUpperBoundaryExactly") | `Paddle.move` | Move -80 | Top y=20 | Pass · y=20 |
| [A087](pong/test/org/comp2059/pong/PaddleTest.java#L62 "reachesLowerBoundaryExactly") | `Paddle.move` | Move +155 | Top y=255, bottom y=300 | Pass · y=255 |
| [A088](pong/test/org/comp2059/pong/PaddleTest.java#L71 "staysAtUpperBoundaryWhenMovedFurtherUp") | `Paddle.move` | Start y=20, move -15 twice | Top stays at y=20 after each move | Pass · held at 20 |
| [A089](pong/test/org/comp2059/pong/PaddleTest.java#L82 "staysAtLowerBoundaryWhenMovedFurtherDown") | `Paddle.move` | Start y=255, move +15 twice | Top stays at y=255 after each move | Pass · held at 255 |
| [A090](pong/test/org/comp2059/pong/PaddleTest.java#L93 "staysInPlaceWhenDisabled") | `Paddle.move` | Disable; move +15 | Bounds unchanged | Pass · unchanged |
| [A091](pong/test/org/comp2059/pong/PaddleTest.java#L102 "staysInPlaceWhenPaddleExactlyFitsBounds") | `Paddle.move` | Field y=20..65; start y=20; move -15 then +15 | Bounds stay (40,20,12,45) | Pass · y=20 |
| [A092](pong/test/org/comp2059/pong/PaddleTest.java#L115 "clampsBothDirectionsWithOversizedPaddle") | `Paddle.move` | Field y=20..60; start y=20; move +15, -15, +15 | Bounds stay (40,20,12,45) | Pass · y=20 |
| [A093](pong/test/org/comp2059/pong/PaddleTest.java#L131 "movesInRequestedDirectionWhenShortTableHasRoom") | `Paddle.move` | Field y=20..26; two 12×4 paddles at y=21; move -1 and +1 | Top edges reach y=20 and y=22 respectively | Pass · 20 and 22 |

| `PaddleDeflectionTest` | Method under test | Input | Expected result | Actual result |
| --- | --- | --- | --- | --- |
| [A094](pong/test/org/comp2059/pong/PaddleDeflectionTest.java#L18 "carriesOneQuarterOfActualVerticalMovement [1]") | `PaddleDeflection.vertical` | (300,100,600) | Outgoing vy=250 | Pass · vy=250 |
| [A095](pong/test/org/comp2059/pong/PaddleDeflectionTest.java#L18 "carriesOneQuarterOfActualVerticalMovement [2]") | `PaddleDeflection.vertical` | (300,100,-600) | Outgoing vy=-50 | Pass · vy=-50 |
| [A096](pong/test/org/comp2059/pong/PaddleDeflectionTest.java#L18 "carriesOneQuarterOfActualVerticalMovement [3]") | `PaddleDeflection.vertical` | (300,-100,600) | Outgoing vy=50 | Pass · vy=50 |
| [A097](pong/test/org/comp2059/pong/PaddleDeflectionTest.java#L18 "carriesOneQuarterOfActualVerticalMovement [4]") | `PaddleDeflection.vertical` | (-300,-100,-600) | Outgoing vy=-250 | Pass · vy=-250 |
| [A098](pong/test/org/comp2059/pong/PaddleDeflectionTest.java#L18 "carriesOneQuarterOfActualVerticalMovement [5]") | `PaddleDeflection.vertical` | (300,100,0) | Outgoing vy=100 | Pass · vy=100 |
| [A099](pong/test/org/comp2059/pong/PaddleDeflectionTest.java#L18 "carriesOneQuarterOfActualVerticalMovement [6]") | `PaddleDeflection.vertical` | (0,420,600) | Outgoing vy=420 | Pass · vy=420 |
| [A100](pong/test/org/comp2059/pong/PaddleDeflectionTest.java#L18 "carriesOneQuarterOfActualVerticalMovement [7]") | `PaddleDeflection.vertical` | (300,0,600) | Outgoing vy=150 | Pass · vy=150 |
| [A101](pong/test/org/comp2059/pong/PaddleDeflectionTest.java#L24 "boundsMovingReboundAngle [1]") | `PaddleDeflection.vertical` | (300,10000,600) | Absolute rebound angle 65° from horizontal | Pass · 65° |
| [A102](pong/test/org/comp2059/pong/PaddleDeflectionTest.java#L24 "boundsMovingReboundAngle [2]") | `PaddleDeflection.vertical` | (-300,-10000,-600) | Absolute rebound angle 65° from horizontal | Pass · 65° |
| [A103](pong/test/org/comp2059/pong/PaddleDeflectionTest.java#L30 "angleLimitingDoesNotCollapseTheSpeedOfASteepReturn") | `PaddleDeflection.horizontal` | (1,400,600) | Angle 65°, vx above 200; speed equals hypot(1,550) | Pass · 65°, speed retained |
| [A104](pong/test/org/comp2059/pong/PaddleDeflectionTest.java#L38 "rejectsNonFiniteInputs") | `PaddleDeflection.vertical` | Replace each entry of (1,1,1) in turn with NaN, +∞ and -∞ | `IllegalArgumentException` in all nine cases | Pass · 9 rejections |
| [A105](pong/test/org/comp2059/pong/PaddleDeflectionTest.java#L48 "actualLocalAndComputerPaddlesTransferTheirMovement [1]") | `GameSession.advanceTick` | Local, hold LEFT_DOWN | vy differs from stationary by +1.5; ball goes right; no point | Pass · Δvy=+1.5 |
| [A106](pong/test/org/comp2059/pong/PaddleDeflectionTest.java#L48 "actualLocalAndComputerPaddlesTransferTheirMovement [2]") | `GameSession.advanceTick` | Local, hold LEFT_UP | vy differs from stationary by -1.5; ball goes right; no point | Pass · Δvy=−1.5 |
| [A107](pong/test/org/comp2059/pong/PaddleDeflectionTest.java#L48 "actualLocalAndComputerPaddlesTransferTheirMovement [3]") | `GameSession.advanceTick` | Computer, hold RIGHT_DOWN | vy differs from stationary by +1.5; ball goes left; no point | Pass · Δvy=+1.5 |
| [A108](pong/test/org/comp2059/pong/PaddleDeflectionTest.java#L48 "actualLocalAndComputerPaddlesTransferTheirMovement [4]") | `GameSession.advanceTick` | Computer, hold RIGHT_UP | vy differs from stationary by -1.5; ball goes left; no point | Pass · Δvy=−1.5 |
| [A109](pong/test/org/comp2059/pong/PaddleDeflectionTest.java#L60 "effectScalingDoesNotChangeTheUnderlyingCarry [1]") | `GameSession.advanceTick` | Left GROW; hold LEFT_DOWN | vy difference +1.5; flight multiplier 1 | Pass · Δvy=+1.5 |
| [A110](pong/test/org/comp2059/pong/PaddleDeflectionTest.java#L60 "effectScalingDoesNotChangeTheUnderlyingCarry [2]") | `GameSession.advanceTick` | Left SHRINK; hold LEFT_DOWN | vy difference +1.5; flight multiplier 1 | Pass · Δvy=+1.5 |
| [A111](pong/test/org/comp2059/pong/PaddleDeflectionTest.java#L60 "effectScalingDoesNotChangeTheUnderlyingCarry [3]") | `GameSession.advanceTick` | Left FAST; hold LEFT_DOWN | vy difference +2.25; flight multiplier 1.5 | Pass · Δvy=+2.25 |
| [A112](pong/test/org/comp2059/pong/PaddleDeflectionTest.java#L60 "effectScalingDoesNotChangeTheUnderlyingCarry [4]") | `GameSession.advanceTick` | Left SLOW; hold LEFT_DOWN | vy difference +0.75; flight multiplier 0.5 | Pass · Δvy=+0.75 |
| [A113](pong/test/org/comp2059/pong/PaddleDeflectionTest.java#L73 "aHeldKeyAtTheBoundaryProducesNoCarry [1]") | `GameSession.advanceTick` | Hold LEFT_UP at top boundary | Outgoing vy equals stationary control | Pass · Δvy=0 |
| [A114](pong/test/org/comp2059/pong/PaddleDeflectionTest.java#L73 "aHeldKeyAtTheBoundaryProducesNoCarry [2]") | `GameSession.advanceTick` | Hold LEFT_DOWN at bottom boundary | Outgoing vy equals stationary control | Pass · Δvy=0 |
| [A115](pong/test/org/comp2059/pong/PaddleDeflectionTest.java#L73 "aHeldKeyAtTheBoundaryProducesNoCarry [3]") | `GameSession.advanceTick` | Hold RIGHT_UP at top boundary | Outgoing vy equals stationary control | Pass · Δvy=0 |
| [A116](pong/test/org/comp2059/pong/PaddleDeflectionTest.java#L73 "aHeldKeyAtTheBoundaryProducesNoCarry [4]") | `GameSession.advanceTick` | Hold RIGHT_DOWN at bottom boundary | Outgoing vy equals stationary control | Pass · Δvy=0 |
| [A117](pong/test/org/comp2059/pong/PaddleDeflectionTest.java#L85 "clearingInputDoesNotLeaveAnOldImpulse [1]") | `GameSession.advanceTick` | LEFT_DOWN then release | Outgoing vy equals stationary control | Pass · Δvy=0 |
| [A118](pong/test/org/comp2059/pong/PaddleDeflectionTest.java#L85 "clearingInputDoesNotLeaveAnOldImpulse [2]") | `GameSession.advanceTick` | LEFT_DOWN then clear holds | Outgoing vy equals stationary control | Pass · Δvy=0 |
| [A119](pong/test/org/comp2059/pong/PaddleDeflectionTest.java#L85 "clearingInputDoesNotLeaveAnOldImpulse [3]") | `GameSession.advanceTick` | LEFT_DOWN then stop and restart | Outgoing vy equals stationary control | Pass · Δvy=0 |
| [A120](pong/test/org/comp2059/pong/PaddleDeflectionTest.java#L85 "clearingInputDoesNotLeaveAnOldImpulse [4]") | `GameSession.advanceTick` | LEFT_DOWN then reset and restart | Outgoing vy equals stationary control | Pass · Δvy=0 |
| [A121](pong/test/org/comp2059/pong/PaddleDeflectionTest.java#L85 "clearingInputDoesNotLeaveAnOldImpulse [5]") | `GameSession.advanceTick` | LEFT_DOWN then also hold LEFT_UP for 10 ms | Outgoing vy equals stationary control | Pass · Δvy=0 |
| [A122](pong/test/org/comp2059/pong/PaddleDeflectionTest.java#L102 "carryStillRespectsOrdinaryAndChargedSpeedCaps [1]") | `GameSession.advanceTick` | LEFT_DOWN, uncharged, ball (22,209) at (-12,6) | Speed 7.8; absolute rebound angle at most 65° | Pass · speed 7.8 |
| [A123](pong/test/org/comp2059/pong/PaddleDeflectionTest.java#L102 "carryStillRespectsOrdinaryAndChargedSpeedCaps [2]") | `GameSession.advanceTick` | LEFT_DOWN, FAST, ball (22,209) at (-12,6) | Speed 11.7; absolute rebound angle at most 65° | Pass · speed 11.7 |
| [A124](pong/test/org/comp2059/pong/PaddleDeflectionTest.java#L114 "simultaneousWallContactNeverReceivesAnInwardImpulse") | `Ball.advanceTick` | Ball (20,8) at (-3,-4); left paddle (5,3) moving at -600 | Within 1 s: finite vx positive, vy nonnegative, centre y≥9 | Pass · clear within 1 s |
| [A125](pong/test/org/comp2059/pong/PaddleDeflectionTest.java#L124 "seededMovingContactsRemainFiniteAndWithinTravelAndSpeedBudgets") | `GameSession.advanceTick` | Seed 20591210; 128 trials, both sides, four effects, 10–50 ms movement | Finite inward returns; speed within effect cap, travel ≤max(7.8, cap), y=9..410; no point | Pass · no limit exceeded |

</details>

<details>
<summary>Core: sessions, scores and effects (92)</summary>

| Test class | Cases | Shared setup and notation |
| --- | --- | --- |
| [`GameSessionTest`](pong/test/org/comp2059/pong/GameSessionTest.java) | A126–154 | New 790×419 session. Misses use y=70, vy=0; standard left/right misses start at x=8/782 with vx=-6/+6. Scores read left:right. |
| [`MatchScoreTest`](pong/test/org/comp2059/pong/MatchScoreTest.java) | A155–159 | Fresh score starting at 0:0. Scores read left:right; winners 1 and 2 denote left and right. |
| [`ScoreObserverTest`](pong/test/org/comp2059/pong/ScoreObserverTest.java) | A160–165 | Start with a fresh session. Scoring cases use a 790×419 field, y=70 and horizontal velocity ±6. |
| [`RallyObserverTest`](pong/test/org/comp2059/pong/RallyObserverTest.java) | A166–170 | Fresh 790×419 session. Force a miss at (8,70) or (782,70), velocity (-6,0) or (6,0), respectively. |
| [`ImpactHistoryTest`](pong/test/org/comp2059/pong/ImpactHistoryTest.java) | A171–174 | Use a new history or a started 790×419 session. Impact positions describe contact surfaces, not ball centres. |
| [`PowerUpEffectsTest`](pong/test/org/comp2059/pong/PowerUpEffectsTest.java) | A175–187 | Start with empty size and shot channels on both paddles. Player indices 0 and 1 denote left and right. Time advances only during play. |
| [`GameSessionPowerUpTest`](pong/test/org/comp2059/pong/GameSessionPowerUpTest.java) | A188–217 | 790×419 local game with items enabled unless stated. Left and right hits start at (22,209) and (768,209). Speeds are in pixels per 10 ms tick. |

| `GameSessionTest` | Method under test | Input | Expected result | Actual result |
| --- | --- | --- | --- | --- |
| [A126](pong/test/org/comp2059/pong/GameSessionTest.java#L30 "scoresOnTickAfterCrossing [1]") | `GameSession.advanceTick` | x=10, vx=-6; two ticks | x=4, 0:0 on first; new ball and 0:1 on second | Pass · 0:0 → 0:1 |
| [A127](pong/test/org/comp2059/pong/GameSessionTest.java#L30 "scoresOnTickAfterCrossing [2]") | `GameSession.advanceTick` | x=780, vx=6; two ticks | x=786, 0:0 on first; new ball and 1:0 on second | Pass · 0:0 → 1:0 |
| [A128](pong/test/org/comp2059/pong/GameSessionTest.java#L55 "awardsPointToOpponentOfMiss [1]") | `GameSession.advanceTick` | x=9, vx=-6; one tick | New ball and 0:1 | Pass · 0:1 |
| [A129](pong/test/org/comp2059/pong/GameSessionTest.java#L55 "awardsPointToOpponentOfMiss [2]") | `GameSession.advanceTick` | x=781, vx=6; one tick | New ball and 1:0 | Pass · 1:0 |
| [A130](pong/test/org/comp2059/pong/GameSessionTest.java#L55 "awardsPointToOpponentOfMiss [3]") | `GameSession.advanceTick` | x=8, vx=-6; one tick | New ball and 0:1 | Pass · 0:1 |
| [A131](pong/test/org/comp2059/pong/GameSessionTest.java#L55 "awardsPointToOpponentOfMiss [4]") | `GameSession.advanceTick` | x=782, vx=6; one tick | New ball and 1:0 | Pass · 1:0 |
| [A132](pong/test/org/comp2059/pong/GameSessionTest.java#L55 "awardsPointToOpponentOfMiss [5]") | `GameSession.advanceTick` | x=-4, vx=-6; one tick | New ball and 0:1 | Pass · 0:1 |
| [A133](pong/test/org/comp2059/pong/GameSessionTest.java#L55 "awardsPointToOpponentOfMiss [6]") | `GameSession.advanceTick` | x=794, vx=6; one tick | New ball and 1:0 | Pass · 1:0 |
| [A134](pong/test/org/comp2059/pong/GameSessionTest.java#L55 "awardsPointToOpponentOfMiss [7]") | `GameSession.advanceTick` | x=-4, vx=6; one tick | New ball and 0:1 | Pass · 0:1 |
| [A135](pong/test/org/comp2059/pong/GameSessionTest.java#L55 "awardsPointToOpponentOfMiss [8]") | `GameSession.advanceTick` | x=794, vx=-6; one tick | New ball and 1:0 | Pass · 1:0 |
| [A136](pong/test/org/comp2059/pong/GameSessionTest.java#L55 "awardsPointToOpponentOfMiss [9]") | `GameSession.advanceTick` | x=-4, vx=0; one tick | New ball and 0:1 | Pass · 0:1 |
| [A137](pong/test/org/comp2059/pong/GameSessionTest.java#L55 "awardsPointToOpponentOfMiss [10]") | `GameSession.advanceTick` | x=794, vx=0; one tick | New ball and 1:0 | Pass · 1:0 |
| [A138](pong/test/org/comp2059/pong/GameSessionTest.java#L63 "accumulatesLeftScore") | `GameSession.advanceTick` | Two right misses | 1:0 then 2:0; new ball each time | Pass · 2:0 |
| [A139](pong/test/org/comp2059/pong/GameSessionTest.java#L70 "accumulatesRightScore") | `GameSession.advanceTick` | Two left misses | 0:1 then 0:2; new ball each time | Pass · 0:2 |
| [A140](pong/test/org/comp2059/pong/GameSessionTest.java#L77 "accumulatesScoresIndependently") | `GameSession.advanceTick` | Right, left, right misses | 1:0, 1:1, 2:1; new ball each time | Pass · 2:1 |
| [A141](pong/test/org/comp2059/pong/GameSessionTest.java#L83 "doesNotCountSameMissTwice") | `GameSession.advanceTick` | Right miss, then three further ticks | Same replacement ball and 1:0 throughout | Pass · one point only |
| [A142](pong/test/org/comp2059/pong/GameSessionTest.java#L95 "createsBallWithNormalServeSpeed") | `GameSession.advanceTick` | Right miss | 1:0; new radius-6 ball with both velocity components ±3 | Pass · 1:0, fresh serve |
| [A143](pong/test/org/comp2059/pong/GameSessionTest.java#L108 "keepsPaddlePositionsAndEnabledStates") | `GameSession.advanceTick` | Move left +12, right -12; disable right; right miss | 1:0; both bounds preserved; only left enabled | Pass · bounds retained |
| [A144](pong/test/org/comp2059/pong/GameSessionTest.java#L127 "keepsReplacementCentredInScoringTick") | `GameSession.advanceTick` | Right miss; inspect end of scoring tick | 1:0; replacement at original centre | Pass · centred at 1:0 |
| [A145](pong/test/org/comp2059/pong/GameSessionTest.java#L135 "resetRestoresScoresBallAndPaddles") | `GameSession.reset` | Move both paddles, reach 2:1 and reset | 0:0, initial paddle positions, centred ball; input disabled | Pass · 0:0, stopped |
| [A146](pong/test/org/comp2059/pong/GameSessionTest.java#L154 "resetClearsEveryHeldDirection [1]") | `GameSession.reset` | Hold LEFT_UP, reset, restart and advance controls 10 ms | All holds clear; both y=154; fresh press accepted only after restart | Pass · both at 154 |
| [A147](pong/test/org/comp2059/pong/GameSessionTest.java#L154 "resetClearsEveryHeldDirection [2]") | `GameSession.reset` | Hold LEFT_DOWN, reset, restart and advance controls 10 ms | All holds clear; both y=154; fresh press accepted only after restart | Pass · both at 154 |
| [A148](pong/test/org/comp2059/pong/GameSessionTest.java#L154 "resetClearsEveryHeldDirection [3]") | `GameSession.reset` | Hold RIGHT_UP, reset, restart and advance controls 10 ms | All holds clear; both y=154; fresh press accepted only after restart | Pass · both at 154 |
| [A149](pong/test/org/comp2059/pong/GameSessionTest.java#L154 "resetClearsEveryHeldDirection [4]") | `GameSession.reset` | Hold RIGHT_DOWN, reset, restart and advance controls 10 ms | All holds clear; both y=154; fresh press accepted only after restart | Pass · both at 154 |
| [A150](pong/test/org/comp2059/pong/GameSessionTest.java#L172 "initializesPlayableLayout") | `GameSession.reset` | Reset to 790×419 | 0:0; radius 6 at (395,209), clear of walls; 10×110 paddles at (5,154) and (775,154) | Pass · centre (395,209) |
| [A151](pong/test/org/comp2059/pong/GameSessionTest.java#L186 "firstServeMovesThreePixelsOnBothAxes") | `GameSession.advanceTick` | First tick after reset | 3 px on each axis; no point | Pass · 3 px per axis |
| [A152](pong/test/org/comp2059/pong/GameSessionTest.java#L196 "resettingSecondSessionPreservesFirst") | `GameSession.reset` | Reset second session to 400×200 | First ball remains at (395,209), clear of walls; right bounds 787 and 397 | Pass · first unaffected |
| [A153](pong/test/org/comp2059/pong/GameSessionTest.java#L212 "inputStaysLocalToEachSession") | `GameSession.advanceHeldControls` | In two sessions, hold LEFT_DOWN for 10 ms each in turn | Only the active left paddle moves 6 px per step | Pass · left only |
| [A154](pong/test/org/comp2059/pong/GameSessionTest.java#L234 "scoresAndResetStayLocalToEachSession") | `GameSession.reset` | First game 0:1; second game 1:0; reset second | First retains 0:1, ball and position; second returns to 0:0 | Pass · 0:1 and 0:0 |

| `MatchScoreTest` | Method under test | Input | Expected result | Actual result |
| --- | --- | --- | --- | --- |
| [A155](pong/test/org/comp2059/pong/MatchScoreTest.java#L10 "completesOnlyAtElevenWithTwoPointLead") | `MatchScore.awardPoint` | 11 left points then one attempted right point | First 10 nonterminal; player 1 wins 11:0; later point refused | Pass · 11:0 final |
| [A156](pong/test/org/comp2059/pong/MatchScoreTest.java#L25 "rightPlayerCanWin") | `MatchScore.awardPoint` | 11 right points then one attempted left point | Player 2 wins 0:11; later point refused | Pass · 0:11 final |
| [A157](pong/test/org/comp2059/pong/MatchScoreTest.java#L37 "deuceContinuesUntilTwoPointLead") | `MatchScore.awardPoint` | Alternate points to 40:40; left scores twice | Continues through 41:40; ends 42:40; later point refused | Pass · 42:40 |
| [A158](pong/test/org/comp2059/pong/MatchScoreTest.java#L54 "resetClearsWholeMatch") | `MatchScore.reset` | Right wins 0:11; reset; left scores | 0:0 with no winner or last result; new rally numbered 1 | Pass · 0:0, rally 1 |
| [A159](pong/test/org/comp2059/pong/MatchScoreTest.java#L67 "publishesOneResultPerRallyIncludingTerminalPoint") | `MatchScore.awardPoint` | One right point, 11 left points, 20 extra attempts and reset | Results 1 and 12 preserve 0:1 and 11:1; extra attempts return null | Pass · both results intact |

| `ScoreObserverTest` | Method under test | Input | Expected result | Actual result |
| --- | --- | --- | --- | --- |
| [A160](pong/test/org/comp2059/pong/ScoreObserverTest.java#L16 "registersOnceAndPublishesCompletedPointAndReset") | `GameSession.addScoreObserver` | Subscribe twice; right miss, left miss, reset | 0:0, 1:0, 1:1, 0:0; snapshot matches and ball centred at each callback | Pass · 4 callbacks |
| [A161](pong/test/org/comp2059/pong/ScoreObserverTest.java#L36 "ordinaryMovementDoesNotPublishScores") | `GameSession.advanceTick` | Subscribe; start, move left down 10 ms, tick, snapshot and stop | Only the initial 0:0 notification | Pass · 1 callback |
| [A162](pong/test/org/comp2059/pong/ScoreObserverTest.java#L50 "removalAndDisposalStopUpdates") | `GameSession.removeScoreObserver` | Subscribe, remove twice and reset; resubscribe, clear twice and score | Only the two registration events at 0:0 | Pass · 2 registrations |
| [A163](pong/test/org/comp2059/pong/ScoreObserverTest.java#L67 "cancellationDuringNotificationPreservesOrder") | `GameSession.removeScoreObserver` | First listener removes second on left point | First then third receive the point | Pass · first → third |
| [A164](pong/test/org/comp2059/pong/ScoreObserverTest.java#L85 "sessionsKeepSubscriptionsIndependent") | `GameSession.addScoreObserver` | Observe A; reset B, clear A, subscribe to B, score in A | Only initial events for A and B | Pass · initial only |
| [A165](pong/test/org/comp2059/pong/ScoreObserverTest.java#L99 "rejectsNullObserver") | `GameSession.addScoreObserver` | Register null | `NullPointerException` | Pass · null rejected |

| `RallyObserverTest` | Method under test | Input | Expected result | Actual result |
| --- | --- | --- | --- | --- |
| [A166](pong/test/org/comp2059/pong/RallyObserverTest.java#L12 "duplicateRegistrationDoesNotDuplicateCompletions") | `GameSession.addRoundObserver` | Register same observer twice; right miss, extra tick and snapshot | Second registration rejected; no initial event; one result with left score 1, ball x=395 | Pass · one result |
| [A167](pong/test/org/comp2059/pong/RallyObserverTest.java#L29 "winningPointPublishesOnceAndStopsFurtherScoring") | `GameSession.advanceTick` | 11 right misses; force another miss, advance 20 ticks; start and hold LEFT_DOWN | 11 events, last complete; left remains at 11; further input refused | Pass · 11 events |
| [A168](pong/test/org/comp2059/pong/RallyObserverTest.java#L46 "resetAndRemovalDoNotInventCompletions") | `GameSession.removeRoundObserver` | Reset, left miss, reset, remove twice, right miss | Only one event; saved score remains 0:1 | Pass · 0:1 retained |
| [A169](pong/test/org/comp2059/pong/RallyObserverTest.java#L66 "subscriptionsCanCancelDuringNotification") | `GameSession.removeRoundObserver` | First listener removes second on left miss; clear all before right miss | Only first and third run, in order, once | Pass · first → third |
| [A170](pong/test/org/comp2059/pong/RallyObserverTest.java#L84 "separateSessionsAndNullValidation") | `GameSession.addRoundObserver` | Subscribe to one game; force right miss in another; register null | No cross-session event; null raises `NullPointerException` | Pass · isolated |

| `ImpactHistoryTest` | Method under test | Input | Expected result | Actual result |
| --- | --- | --- | --- | --- |
| [A171](pong/test/org/comp2059/pong/ImpactHistoryTest.java#L13 "historyIsBoundedImmutableAndNeverReusesClearedIds") | `ImpactHistory.snapshot` | Add 100 contacts, snapshot, clear and add (200,40) | 32 entries bounded by IDs 69 and 100; new ID 101; saved list still has 32 | Pass · 32 retained |
| [A172](pong/test/org/comp2059/pong/ImpactHistoryTest.java#L27 "actualWallReboundPublishesItsSurfacePointWithoutChangingScoring") | `GameSession.advanceTick` | One pixel below top contact, x=200, vy=-6 | One WALL impact at top edge, ball moves down; no score | Pass · 1 wall hit |
| [A173](pong/test/org/comp2059/pong/ImpactHistoryTest.java#L43 "approachingPaddlePublishesThePaddleFace") | `GameSession.advanceTick` | One pixel short of left paddle, vx=-6 | One PADDLE impact at right face; ball moves right; no score | Pass · 1 paddle hit |
| [A174](pong/test/org/comp2059/pong/ImpactHistoryTest.java#L58 "departingPaddleOverlapDoesNotInventAnImpact") | `GameSession.advanceTick` | One pixel inside left paddle contact, vx=6 | No impact; ball continues right | Pass · no impact |

| `PowerUpEffectsTest` | Method under test | Input | Expected result | Actual result |
| --- | --- | --- | --- | --- |
| [A175](pong/test/org/comp2059/pong/PowerUpEffectsTest.java#L16 "activatesOnlyTheSelectedChannel [1]") | `PowerUpEffects.activate` | Activate GROW for index 0 | Left size ×1.5; no charge; right paddle unaffected | Pass · 1.5× length |
| [A176](pong/test/org/comp2059/pong/PowerUpEffectsTest.java#L16 "activatesOnlyTheSelectedChannel [2]") | `PowerUpEffects.activate` | Activate SHRINK for index 0 | Left size ×0.5; no charge; right paddle unaffected | Pass · 0.5× length |
| [A177](pong/test/org/comp2059/pong/PowerUpEffectsTest.java#L16 "activatesOnlyTheSelectedChannel [3]") | `PowerUpEffects.activate` | Activate FAST for index 0 | Left FAST ×1.5 for 6 s; size unchanged; right paddle unaffected | Pass · Fast armed |
| [A178](pong/test/org/comp2059/pong/PowerUpEffectsTest.java#L16 "activatesOnlyTheSelectedChannel [4]") | `PowerUpEffects.activate` | Activate SLOW for index 0 | Left SLOW ×0.5 for 6 s; size unchanged; right paddle unaffected | Pass · Slow armed |
| [A179](pong/test/org/comp2059/pong/PowerUpEffectsTest.java#L36 "consumesAShotOnce [1]") | `PowerUpEffects.takeShotMultiplier` | Activate FAST on right; consume left, right, right | Multipliers 1, 1.5, 1; right charge cleared | Pass · 1 → 1.5 → 1 |
| [A180](pong/test/org/comp2059/pong/PowerUpEffectsTest.java#L36 "consumesAShotOnce [2]") | `PowerUpEffects.takeShotMultiplier` | Activate SLOW on right; consume left, right, right | Multipliers 1, 0.5, 1; right charge cleared | Pass · 1 → 0.5 → 1 |
| [A181](pong/test/org/comp2059/pong/PowerUpEffectsTest.java#L47 "expiresSizeAtTheExactDeadline") | `PowerUpEffects.advance` | Left GROW; advance 5,999,999,999 ns then 1 ns | Size ×1.5 with 1 ns left; then ×1 and no size effect | Pass · size restored |
| [A182](pong/test/org/comp2059/pong/PowerUpEffectsTest.java#L59 "expiresAnUnusedCharge") | `PowerUpEffects.advance` | Left SLOW; advance 5,999,999,999 ns then 1 ns | Charge present before deadline; next shot ×1 at 6 s | Pass · expired at 6 s |
| [A183](pong/test/org/comp2059/pong/PowerUpEffectsTest.java#L69 "refreshesWithoutStacking") | `PowerUpEffects.activate` | Left GROW at 0 and 5 s; inspect at 10 and 11 s | Size ×1.5 at 10 s and ×1 at 11 s | Pass · expired at 11 s |
| [A184](pong/test/org/comp2059/pong/PowerUpEffectsTest.java#L81 "replacesOppositesWithoutLosingOtherEffects") | `PowerUpEffects.activate` | Both GROW, left FAST; apply left SHRINK then SLOW | Left size and shot ×0.5; right size ×1.5 | Pass · 0.5× and 1.5× |
| [A185](pong/test/org/comp2059/pong/PowerUpEffectsTest.java#L94 "clearsAllFourChannelsIdempotently") | `PowerUpEffects.clear` | Left GROW and FAST; right SHRINK and SLOW; clear twice | Both sizes and shots ×1; types cleared and size timers zero | Pass · all reset |
| [A186](pong/test/org/comp2059/pong/PowerUpEffectsTest.java#L111 "snapshotsStayIndependentOfLaterExpiryAndPickups") | `PowerUpEffects.snapshot` | Save left FAST; advance by maximum long; apply GROW | Saved FAST still has 6 s and no size effect; live charge absent | Pass · snapshot intact |
| [A187](pong/test/org/comp2059/pong/PowerUpEffectsTest.java#L123 "rejectsInvalidInputWithoutChangingActiveState") | `PowerUpEffects.activate` | Left GROW; try -1 ns, players 2 and -1, null type; advance 0 | Argument, index and null exceptions; left size still ×1.5 | Pass · invalid calls rejected |

| `GameSessionPowerUpTest` | Method under test | Input | Expected result | Actual result |
| --- | --- | --- | --- | --- |
| [A188](pong/test/org/comp2059/pong/GameSessionPowerUpTest.java#L17 "armsWithoutChangingVelocity") | `GameSession.advanceTick` | Left FAST; ball velocity (3,0), no hit | vx remains 3; left charge still FAST | Pass · vx=3 |
| [A189](pong/test/org/comp2059/pong/GameSessionPowerUpTest.java#L27 "appliesTheChargeOnlyOnTheOwnersValidHit") | `GameSession.advanceTick` | Left FAST hit at vx=-3, then another tick | vx=4.95 on both ticks; left charge spent | Pass · vx=4.95 |
| [A190](pong/test/org/comp2059/pong/GameSessionPowerUpTest.java#L39 "slowsAReboundAfterItsNormalAcceleration") | `GameSession.advanceTick` | Left SLOW hit at vx=-3 | vx=1.65 | Pass · vx=1.65 |
| [A191](pong/test/org/comp2059/pong/GameSessionPowerUpTest.java#L49 "limitsTheChargedFlightToOneAndAHalfTimesTheOrdinaryCap") | `GameSession.advanceTick` | Left FAST hit at vx=-12, then another tick | vx=11.7 on both ticks | Pass · vx=11.7 |
| [A192](pong/test/org/comp2059/pong/GameSessionPowerUpTest.java#L61 "restoresOrdinarySpeedOnTheOpponentsReturn") | `GameSession.advanceTick` | Left FAST hit at vx=-3, then right return | vx=4.95 then -3.6 | Pass · 4.95 → −3.6 |
| [A193](pong/test/org/comp2059/pong/GameSessionPowerUpTest.java#L71 "preservesFastFlightThroughWallContact") | `GameSession.advanceTick` | Left FAST hit at (-6,-6); top bounce from (395,10) | Speed 11.7 before and after bounce; outgoing vy positive | Pass · 11.7 retained |
| [A194](pong/test/org/comp2059/pong/GameSessionPowerUpTest.java#L86 "opposingFastChargesReplaceInsteadOfCompoundingTheFlightBoost") | `GameSession.advanceTick` | Both FAST; hit left at vx=-3, then right, then left | vx=-5.4 on right return, then 3.9 | Pass · −5.4 → 3.9 |
| [A195](pong/test/org/comp2059/pong/GameSessionPowerUpTest.java#L98 "anOpposingSlowChargeAppliesAfterRestoringOrdinarySpeed") | `GameSession.advanceTick` | Left FAST hit at vx=-3; right SLOW return | vx=-1.8 on return | Pass · vx=−1.8 |
| [A196](pong/test/org/comp2059/pong/GameSessionPowerUpTest.java#L107 "clearsTheFastFlightAtAPoint") | `GameSession.advanceTick` | Left FAST hit at vx=-12; right miss; repeat hit uncharged | Point awarded; serve vx=±3; next rebound vx=7.8 | Pass · fresh serve |
| [A197](pong/test/org/comp2059/pong/GameSessionPowerUpTest.java#L119 "clearsTheFastFlightOnStopAndReset") | `GameSession.stop` | Left FAST hit at vx=-3; stop, reset, hit at vx=-12 | vx=3.3 on stop and 7.8 after new hit | Pass · 3.3 then 7.8 |
| [A198](pong/test/org/comp2059/pong/GameSessionPowerUpTest.java#L132 "restoresOrdinarySpeedAfterASlowFlight") | `GameSession.advanceTick` | Left SLOW hit at vx=-3, then right return | vx=1.65 then -3.6 | Pass · 1.65 → −3.6 |
| [A199](pong/test/org/comp2059/pong/GameSessionPowerUpTest.java#L141 "preservesSlowFlightThroughWallsButNotTheOpponentReturn") | `GameSession.advanceTick` | Left SLOW hit at (-6,-6); top bounce from (395,10); right return | Speed 3.9 through bounce, 7.8 after return | Pass · 3.9 then 7.8 |
| [A200](pong/test/org/comp2059/pong/GameSessionPowerUpTest.java#L160 "opposingSlowChargesDoNotCompoundTheFlightMultiplier") | `GameSession.advanceTick` | Both SLOW; hit left at vx=-3, then right, then left | vx=-1.8 on right return, then 3.9 | Pass · −1.8 → 3.9 |
| [A201](pong/test/org/comp2059/pong/GameSessionPowerUpTest.java#L172 "anOpposingFastChargeReplacesTheSlowFlight") | `GameSession.advanceTick` | Left SLOW hit at vx=-3; right FAST return | vx=-5.4 on return | Pass · vx=−5.4 |
| [A202](pong/test/org/comp2059/pong/GameSessionPowerUpTest.java#L181 "clearsSlowFlightOnStopResetAndPoint") | `GameSession.advanceTick` | Left SLOW hit at vx=-3; stop, reset, repeat, score, hit at vx=-12 | vx=3.3 on stop; serve vx=±3; next rebound vx=7.8 | Pass · normal speed restored |
| [A203](pong/test/org/comp2059/pong/GameSessionPowerUpTest.java#L199 "flightExpires [1]") | `GameSession.advanceTick` | Left FAST hit at vx=-3; keep ball central for 600 ticks; right return | vx=4.95 at tick 599, 3.3 at 600 with multiplier 1, then -3.6 | Pass · 3.3 at tick 600 |
| [A204](pong/test/org/comp2059/pong/GameSessionPowerUpTest.java#L199 "flightExpires [2]") | `GameSession.advanceTick` | Left SLOW hit at vx=-3; keep ball central for 600 ticks; right return | vx=1.65 at tick 599, 3.3 at 600 with multiplier 1, then -3.6 | Pass · 3.3 at tick 600 |
| [A205](pong/test/org/comp2059/pong/GameSessionPowerUpTest.java#L222 "capturesActiveFlightForPresentation [1]") | `GameSession.snapshot` | Charge left FAST, hit at vx=-3, return; repeat hit and stop | Captured multipliers 1 then 1.5 persist; charge spent; live multiplier 1 after return or stop | Pass · 1.5× captured |
| [A206](pong/test/org/comp2059/pong/GameSessionPowerUpTest.java#L222 "capturesActiveFlightForPresentation [2]") | `GameSession.snapshot` | Charge left SLOW, hit at vx=-3, return; repeat hit and stop | Captured multipliers 1 then 0.5 persist; charge spent; live multiplier 1 after return or stop | Pass · 0.5× captured |
| [A207](pong/test/org/comp2059/pong/GameSessionPowerUpTest.java#L260 "wallHitsDoNotConsumePaddleCharges") | `GameSession.advanceTick` | Left FAST; ball at (395,11) with (3,-3) | vy positive; left charge still FAST | Pass · charge kept |
| [A208](pong/test/org/comp2059/pong/GameSessionPowerUpTest.java#L271 "resizesAndRestoresWithinThePlayfield") | `GameSession.advanceTick` | Left y=306; GROW for 600 ticks; SHRINK twice | Height 165 within bounds at 599, 110 at 600, then 55 after each SHRINK | Pass · 165 → 110 → 55 |
| [A209](pong/test/org/comp2059/pong/GameSessionPowerUpTest.java#L290 "clearsEverythingAtAPoint") | `GameSession.advanceTick` | Left GROW, right FAST; right miss at (782,70) | Left height 110; no right charge or item; serve vx=±3 | Pass · 110, no charge |
| [A210](pong/test/org/comp2059/pong/GameSessionPowerUpTest.java#L303 "stopsAndResetsWithoutLeavingChargesOrDimensionsBehind") | `GameSession.stop` | Left GROW, right SLOW; tick, capture, stop and reset | Left height 110, charge cleared, no item; old snapshot retains 165 and SLOW | Pass · snapshot intact |
| [A211](pong/test/org/comp2059/pong/GameSessionPowerUpTest.java#L319 "spawnsMovesAndCollectsOneItem") | `GameSession.advanceTick` | Stationary ball; force centre spawn moving right; run 810 ticks | No item at 499; centre (395,209) at 500; gone at 810 with GROW only on right for under 6 s | Pass · right only |
| [A212](pong/test/org/comp2059/pong/GameSessionPowerUpTest.java#L337 "disabledItemsNeverSpawn") | `GameSession.advanceTick` | Disable items; stationary ball for 2,000 ticks | No item in final snapshot | Pass · no item |
| [A213](pong/test/org/comp2059/pong/GameSessionPowerUpTest.java#L345 "aDifferentPaddleCannotConsumeTheOwnersCharge") | `GameSession.advanceTick` | Left FAST; right hit at vx=3 | vx=-3.3; left keeps FAST | Pass · left still armed |
| [A214](pong/test/org/comp2059/pong/GameSessionPowerUpTest.java#L355 "expiryBeforeAContactPreventsALateChargedHit") | `GameSession.advanceTick` | Left FAST; wait 599 ticks; hit at vx=-3 on tick 600 | Armed at 599; vx=3.3 and charge gone at 600 | Pass · expired before hit |
| [A215](pong/test/org/comp2059/pong/GameSessionPowerUpTest.java#L368 "aMissedPickupLeavesTheFieldWithoutActivatingAnEffect") | `GameSession.advanceTick` | Force low y spawn with stationary ball; run 500 then 350 ticks | Item at y=15 then gone; neither paddle has a size effect | Pass · no size change |
| [A216](pong/test/org/comp2059/pong/GameSessionPowerUpTest.java#L390 "restoresTheCentreWithoutRepeatedRoundingDrift") | `GameSession.advanceTick` | Six left SHRINK and expiry cycles, ball stationary | Each cycle restores original y after height drops to 55 | Pass · no drift |
| [A217](pong/test/org/comp2059/pong/GameSessionPowerUpTest.java#L404 "retainsLegalMovementWhileRestoringTheLogicalCentre") | `GameSession.advanceTick` | Left SHRINK; move down for 50 ms; expire effect | Left y=184 and height 110 | Pass · y=184, h=110 |

</details>

<details>
<summary>Controls, timing and opponents (82)</summary>

| Test class | Cases | Shared setup and notation |
| --- | --- | --- |
| [`PongGameFlowTest`](pong/test/org/comp2059/pong/control/PongGameFlowTest.java) | A218–221 | One 790 × 419 game flow. A controlled clock drives timed transitions. |
| [`PongOptionsTest`](pong/test/org/comp2059/pong/control/PongOptionsTest.java) | A222–225 | Fresh 790 × 419 session, navigation or flow. Changes to a menu selection apply to the next game. |
| [`PongSessionControllerTest`](pong/test/org/comp2059/pong/control/PongSessionControllerTest.java) | A226–235 | 790 × 419 with controlled clock. For the first point, hold both paddles up for 350 ms after the opening serve, then release. |
| [`PongSessionControllerMovementTest`](pong/test/org/comp2059/pong/control/PongSessionControllerMovementTest.java) | A236–249 | Local game, 790 × 419, no opening delay. Both paddle tops start at y=154. Pulses every 10 ms unless specified. |
| [`PongSessionCountdownTest`](pong/test/org/comp2059/pong/control/PongSessionCountdownTest.java) | A250–262 | 790 × 419, clock starts at zero. Timed point checks move both paddles up for 350 ms after serve. Forced misses place the ball at (782,70) or (8,70) moving outward. |
| [`ComputerOpponentTest`](pong/test/org/comp2059/pong/control/ComputerOpponentTest.java) | A263–273 | 790 × 419 court. Default incoming ball for tracking checks: (395,80), velocity (3,−3). Paddle y denotes its top; target y is the desired centre. |
| [`PickupSteeringTest`](pong/test/org/comp2059/pong/control/PickupSteeringTest.java) | A274–290 | Hard with items on, 790 × 419. Unless stated: right paddle, ball at (700,209) moving left at 3 per tick, target 209, speed 520 px/s, delay 180 ms. |
| [`PongPreviewControllerTest`](pong/test/org/comp2059/pong/control/PongPreviewControllerTest.java) | A291–299 | Classic previews use a 790 × 419 court, controlled clock and 10 ms ticks. The plain and item variants own separate sessions. |

| `PongGameFlowTest` | Method under test | Input | Expected result | Actual result |
| --- | --- | --- | --- | --- |
| [A218](pong/test/org/comp2059/pong/control/PongGameFlowTest.java#L18 "replacementRejectsRetiredScoreSubscriptions") | `PongGameFlow.openGame` | Register same observer twice; replace and reset, retry old registration, subscribe anew and reset | One initial 0:0; closed controller rejects registration; fresh registration and reset add two 0:0 events | Pass · 3 events total |
| [A219](pong/test/org/comp2059/pong/control/PongGameFlowTest.java#L38 "leaveDuringServeStartsCleanGame") | `PongGameFlow.leaveGame` | Move paddles up for 350 ms; leave after first point with left down held, reopen | Old game stops; new 0:0 ball at (395,209), no stale input, fresh press works after 3 s | Pass · fresh 0:0 |
| [A220](pong/test/org/comp2059/pong/control/PongGameFlowTest.java#L87 "replacementDisposesPreviousGame") | `PongGameFlow.openGame` | After opening wait, move right down for 10 ms to y=160; replace game | Old controller stops, rejects input and reset; fresh one idle at y=154 | Pass · idle at 154 |
| [A221](pong/test/org/comp2059/pong/control/PongGameFlowTest.java#L109 "closePreventsReopening") | `PongGameFlow.close` | Start, close flow twice, leave, try to open again | Game stopped, input rejected; reopening throws `IllegalStateException` | Pass · reopen rejected |

| `PongOptionsTest` | Method under test | Input | Expected result | Actual result |
| --- | --- | --- | --- | --- |
| [A222](pong/test/org/comp2059/pong/control/PongOptionsTest.java#L15 "preservesLocalDefaults") | `GameSession.reset` | Reset a default game | Local, no items or winner, ball x=395, right paddle height 110 | Pass · local, no items |
| [A223](pong/test/org/comp2059/pong/control/PongOptionsTest.java#L27 "capturesSelectionWithoutChangingTheCurrentGame") | `PongNavigation.selectOptions` | Open Hard with items, save snapshot, select defaults, reopen | Active game and snapshot retain Hard; replacement is local, old start rejected | Pass · Hard retained |
| [A224](pong/test/org/comp2059/pong/control/PongOptionsTest.java#L46 "retainsSetupAcrossReplacement") | `PongNavigation.navigate` | Open Easy with items, start, reopen, reset, return to main menu | Old game stops, new left score 0; selection survives replacement, reset and menu return | Pass · selection retained |
| [A225](pong/test/org/comp2059/pong/control/PongOptionsTest.java#L65 "rejectsMissingConfigurationWithoutRetiringCurrentGame") | `PongGameFlow.openGame` | Null mode, difficulty, session options or replacement options | Each throws `NullPointerException`; original game can still start | Pass · null rejected |

| `PongSessionControllerTest` | Method under test | Input | Expected result | Actual result |
| --- | --- | --- | --- | --- |
| [A226](pong/test/org/comp2059/pong/control/PongSessionControllerTest.java#L25 "keepsRenderingStateReadOnlyAndSessionsIndependent") | `PongSessionController.snapshot` | Save snapshot; move left down and right up for 10 ms; reset second 400 × 200 game | Live y=160/148; saved left y=154, ball (395,209), score 0:0; first right bound stays 787 | Pass · saved y=154 |
| [A227](pong/test/org/comp2059/pong/control/PongSessionControllerTest.java#L55 "respectsBallAndInputDeadlines") | `PongSessionController.pulse` | Pulse at 2,999 and 3,000 ms; left down 110 ms with repeat, reverse 10 ms, clear | Ball centred then moves 3 px per axis; left y=214 at 100 ms, then 220, then holds 214 | Pass · 214 at 100 ms |
| [A228](pong/test/org/comp2059/pong/control/PongSessionControllerTest.java#L82 "keepsInputActiveDuringTheFullServeWait") | `PongSessionController.pulse` | After first point hold left down; check at 250, 2,999 and 3,000 ms | Paddle moves by 250 ms; ball centred until 3 s, then moves 3 px per axis, total score 1 | Pass · one point |
| [A229](pong/test/org/comp2059/pong/control/PongSessionControllerTest.java#L103 "resetAndCloseCancelPendingWork") | `PongSessionController.close` | Reset during point wait; start again after 2 s, close with right down held | Reset clears score and wait; fresh serve after 3 s; close freezes positions and rejects input and restart | Pass · reset; close stops play |
| [A230](pong/test/org/comp2059/pong/control/PongSessionControllerTest.java#L133 "repeatedStartPreservesPendingServe") | `PongSessionController.start` | Start again during post-point wait; pulse after 2,999 and 3,000 ms | Ball centred through 2,999 ms; wait ends at 3 s, total score still 1 | Pass · 3 s, one point |
| [A231](pong/test/org/comp2059/pong/control/PongSessionControllerTest.java#L149 "restartAfterPendingServeSchedulesFreshPoint") | `PongSessionController.reset` | Reset during first wait, advance 2 s, restart and score again | Old wait cleared, score reset; new point starts a separate 3 s wait | Pass · new 3 s wait |
| [A232](pong/test/org/comp2059/pong/control/PongSessionControllerTest.java#L168 "closingSecondControllerPreservesFirst [1]") | `PongSessionController.close` | First holds left down, second (400 × 200) holds LEFT_UP; close second after 10 ms, advance 10 ms | First moves 6 px more; second frozen with no serve wait and input rejected | Pass · only first moved |
| [A233](pong/test/org/comp2059/pong/control/PongSessionControllerTest.java#L168 "closingSecondControllerPreservesFirst [2]") | `PongSessionController.close` | First holds left down, second (400 × 200) holds LEFT_DOWN; close second after 10 ms, advance 10 ms | First moves 6 px more; second frozen with no serve wait and input rejected | Pass · only first moved |
| [A234](pong/test/org/comp2059/pong/control/PongSessionControllerTest.java#L168 "closingSecondControllerPreservesFirst [3]") | `PongSessionController.close` | First holds left down, second (400 × 200) holds RIGHT_UP; close second after 10 ms, advance 10 ms | First moves 6 px more; second frozen with no serve wait and input rejected | Pass · only first moved |
| [A235](pong/test/org/comp2059/pong/control/PongSessionControllerTest.java#L168 "closingSecondControllerPreservesFirst [4]") | `PongSessionController.close` | First holds left down, second (400 × 200) holds RIGHT_DOWN; close second after 10 ms, advance 10 ms | First moves 6 px more; second frozen with no serve wait and input rejected | Pass · only first moved |

| `PongSessionControllerMovementTest` | Method under test | Input | Expected result | Actual result |
| --- | --- | --- | --- | --- |
| [A236](pong/test/org/comp2059/pong/control/PongSessionControllerMovementTest.java#L27 "startsWithoutJumpOrRepeatDelay") | `PongSessionController.pulse` | Hold left down; sample on press and after 10, 20 and 100 ms | Left y=154, 160, 166, 214 | Pass · 154 → 214 |
| [A237](pong/test/org/comp2059/pong/control/PongSessionControllerMovementTest.java#L41 "matchesDistanceAcrossPulseIntervals") | `PongSessionController.pulse` | Hold left down for 200 ms at pulse intervals of 5, 7, 10, 13, 20 or 40 ms | Left y=274 in all six runs | Pass · 274 in all six |
| [A238](pong/test/org/comp2059/pong/control/PongSessionControllerMovementTest.java#L61 "ignoresRepeatedPresses") | `PongSessionController.press` | Hold left down; repeat twice at 100 ms, continue to 200 ms | Both repeats rejected at y=214; final y=274 | Pass · 274, repeats ignored |
| [A239](pong/test/org/comp2059/pong/control/PongSessionControllerMovementTest.java#L75 "keepsPlayersIndependentWhenOpposed") | `PongSessionController.pulse` | Left down and right up; add left up, release left down; repeat with right opposed after reset | Only opposed side stops; left resumes to y=154, right resumes to y=214 after reset | Pass · 154 and 214 |
| [A240](pong/test/org/comp2059/pong/control/PongSessionControllerMovementTest.java#L112 "clearsMovementOnFocusLoss") | `PongSessionController.clearHeldControls` | Left down and right up 100 ms; clear, wait 300 ms, press left down for 10 ms | Left/right stay at 214/94 until new press, then 220/94 | Pass · 220/94 |
| [A241](pong/test/org/comp2059/pong/control/PongSessionControllerMovementTest.java#L131 "boundsCatchUpAndReversesAtLimit") | `PongSessionController.pulse` | Left down with single 500 ms gap; reset, hold to bottom, then up for 10 ms | Gap gives y=184; boundary y=306, then 300 | Pass · 306 → 300 |
| [A242](pong/test/org/comp2059/pong/control/PongSessionControllerMovementTest.java#L150 "gatesEachDirectionAndMovesOnlyItsPaddle [1]") | `PongSessionController.press` | Press LEFT_UP before start, during play for 10 ms, and after reset | Only active press accepted; left/right y=148/154 through release, geometry otherwise fixed | Pass · 148/154 |
| [A243](pong/test/org/comp2059/pong/control/PongSessionControllerMovementTest.java#L150 "gatesEachDirectionAndMovesOnlyItsPaddle [2]") | `PongSessionController.press` | Press LEFT_DOWN before start, during play for 10 ms, and after reset | Only active press accepted; left/right y=160/154 through release, geometry otherwise fixed | Pass · 160/154 |
| [A244](pong/test/org/comp2059/pong/control/PongSessionControllerMovementTest.java#L150 "gatesEachDirectionAndMovesOnlyItsPaddle [3]") | `PongSessionController.press` | Press RIGHT_UP before start, during play for 10 ms, and after reset | Only active press accepted; left/right y=154/148 through release, geometry otherwise fixed | Pass · 154/148 |
| [A245](pong/test/org/comp2059/pong/control/PongSessionControllerMovementTest.java#L150 "gatesEachDirectionAndMovesOnlyItsPaddle [4]") | `PongSessionController.press` | Press RIGHT_DOWN before start, during play for 10 ms, and after reset | Only active press accepted; left/right y=154/160 through release, geometry otherwise fixed | Pass · 154/160 |
| [A246](pong/test/org/comp2059/pong/control/PongSessionControllerMovementTest.java#L190 "releasingOtherPlayerPreservesHeldMovement [1]") | `PongSessionController.release` | Left up, right up; repeat and release right at 10 ms, run to 20 ms | Left/right y=148/148 then 142/148; repeat ignored | Pass · 142/148 |
| [A247](pong/test/org/comp2059/pong/control/PongSessionControllerMovementTest.java#L190 "releasingOtherPlayerPreservesHeldMovement [2]") | `PongSessionController.release` | Left up, right down; repeat and release right at 10 ms, run to 20 ms | Left/right y=148/160 then 142/160; repeat ignored | Pass · 142/160 |
| [A248](pong/test/org/comp2059/pong/control/PongSessionControllerMovementTest.java#L190 "releasingOtherPlayerPreservesHeldMovement [3]") | `PongSessionController.release` | Left down, right up; repeat and release right at 10 ms, run to 20 ms | Left/right y=160/148 then 166/148; repeat ignored | Pass · 166/148 |
| [A249](pong/test/org/comp2059/pong/control/PongSessionControllerMovementTest.java#L190 "releasingOtherPlayerPreservesHeldMovement [4]") | `PongSessionController.release` | Left down, right down; repeat and release right at 10 ms, run to 20 ms | Left/right y=160/160 then 166/160; repeat ignored | Pass · 166/160 |

| `PongSessionCountdownTest` | Method under test | Input | Expected result | Actual result |
| --- | --- | --- | --- | --- |
| [A250](pong/test/org/comp2059/pong/control/PongSessionCountdownTest.java#L23 "openingWaitAndRepeatedStart") | `PongSessionController.pulse` | Start, advance 2,999 ms, start again and pulse at 3,000 ms | Countdown falls from 3 to 1 with centred ball; ball moves at 3 s | Pass · moved at 3 s |
| [A251](pong/test/org/comp2059/pong/control/PongSessionCountdownTest.java#L38 "openingLocksPaddlesUntilFreshInput") | `PongSessionController.press` | Press all directions during countdown, then left down and right up after serve; reset and repeat opening | Early input rejected, y=154/154 until fresh presses give 160/148; reset restores lock | Pass · 160/148 |
| [A252](pong/test/org/comp2059/pong/control/PongSessionCountdownTest.java#L69 "pointWaitUsesOneInterval") | `PongSessionController.pulse` | After first point, pulse at +2,999 and +3,000 ms | Centred through 2,999 ms; serve starts at 3 s without a second wait | Pass · one 3 s wait |
| [A253](pong/test/org/comp2059/pong/control/PongSessionCountdownTest.java#L81 "presentationMustWithdrawBeforeServe") | `PongSessionController.completeServePresentation` | Hold serve for SCORE; acknowledge early, then at +5 s with stale and current tokens | Only current token at +5 s releases serve; first horizontal change at most 6 px | Pass · released at +5 s |
| [A254](pong/test/org/comp2059/pong/control/PongSessionCountdownTest.java#L100 "resetCancelsOldPresentation") | `PongSessionController.completeServePresentation` | Hold opening, reset, restart at 6 s; acknowledge old then new token at 9 s | Old token rejected, ball centred; new token releases ball | Pass · old token rejected |
| [A255](pong/test/org/comp2059/pong/control/PongSessionCountdownTest.java#L119 "closeIsFinal") | `PongSessionController.close` | Subscribe, hold serve, close, acknowledge at 10 s, force miss and try to subscribe again | No serve, stale token rejected, no result delivered; new subscription throws `IllegalStateException` | Pass · no late serve |
| [A256](pong/test/org/comp2059/pong/control/PongSessionCountdownTest.java#L137 "singleGameMatchRequiresFreshRestart") | `PongSessionController.reset` | Force 11 straight points for each side in separate games; try start, then reset and start | 11:0 or 0:11 final at round 11; only reset permits fresh 0:0 countdown, prior winner retained in snapshot | Pass · final at 11 |
| [A257](pong/test/org/comp2059/pong/control/PongSessionCountdownTest.java#L168 "previewContinuesWithoutHumanResultActions") | `PongPreviewController.pulse` | Force two 11:0 demo wins, pulse after each | Demo automatically returns to 0:0 without winner or result; playable left score stays 0 | Pass · demo reset |
| [A258](pong/test/org/comp2059/pong/control/PongSessionCountdownTest.java#L193 "controllerPublishesOnlyToCurrentSubscribers") | `PongSessionController.addRoundObserver` | Subscribe same round observer twice, force miss, detach and force opposite miss | Duplicate rejected, exactly one result received | Pass · one result |
| [A259](pong/test/org/comp2059/pong/control/PongSessionCountdownTest.java#L207 "menuPauseFreezesOpeningDeadline") | `PongSessionController.pause` | Pause twice at 1 s, resume at 11 s; pulse at 12,999 and 13,000 ms | 2 s remain during pause, controls blocked; serve at 13 s | Pass · serve at 13 s |
| [A260](pong/test/org/comp2059/pong/control/PongSessionCountdownTest.java#L226 "menuPauseStopsBallAndDiscardsHeldInput") | `PongSessionController.resume` | Hold left down; pause at 3,010 ms until 20 s, resume twice and advance 10 ms | Ball x and paddle y freeze; no catch-up, only ball moves after 10 ms | Pass · no catch-up |
| [A261](pong/test/org/comp2059/pong/control/PongSessionCountdownTest.java#L248 "menuPausePreservesPointWait") | `PongSessionController.completeServePresentation` | Hold SCORE, pause 1 s after point for 10 s; acknowledge during pause, +12,999 and +13,000 ms | 2 s remain on pause; only +13,000 ms accepted, next pulse starts serve | Pass · accepted at 13 s |
| [A262](pong/test/org/comp2059/pong/control/PongSessionCountdownTest.java#L270 "resetAndCloseCancelMenuPause") | `PongSessionController.close` | Pause, reset and start at 10 s, pause again after serve and close | Fresh serve at 13 s; pause and resume after close throw `IllegalStateException` | Pass · closed calls rejected |

| `ComputerOpponentTest` | Method under test | Input | Expected result | Actual result |
| --- | --- | --- | --- | --- |
| [A263](pong/test/org/comp2059/pong/control/ComputerOpponentTest.java#L23 "delaysTheFirstDecision [1]") | `ComputerOpponent.update` | Easy: fixed sample 0.5; compare 50 ms travel before and at the 110 ms deadline | Speed limit 600 px/s; right y=154 then 124, left y=154 | Pass · right y=124 |
| [A264](pong/test/org/comp2059/pong/control/ComputerOpponentTest.java#L23 "delaysTheFirstDecision [2]") | `ComputerOpponent.update` | Hard: fixed sample 0.5; compare 50 ms travel before and at the 110 ms deadline | Speed limit 600 px/s; right y=154 then 184, left y=154 | Pass · right y=184 |
| [A265](pong/test/org/comp2059/pong/control/ComputerOpponentTest.java#L44 "keepsAimErrorStableDuringAnIncomingFlight") | `ComputerOpponent.update` | Hard: fixed samples 0 and 0.75 on identical flights; two 110 ms updates for sample 0 | Sample 0 targets y=222 twice; sample 0.75 targets 312 | Pass · 222, 222, 312 |
| [A266](pong/test/org/comp2059/pong/control/ComputerOpponentTest.java#L62 "includesBoundedOccasionalMistakes") | `ComputerOpponent.update` | Hard, seed 101: reset on each of 400 flights, observe after 110 ms and 20 ms later | 25 to 55 errors of 90 to under 130 px; others zero, target stable per flight | Pass · within range; stable aim |
| [A267](pong/test/org/comp2059/pong/control/ComputerOpponentTest.java#L87 "easyDoesNotUseHardMisjudgements") | `ComputerOpponent.update` | Easy: fixed samples 0 and 0.75, delay 110 ms | Both target y=80 | Pass · both at 80 |
| [A268](pong/test/org/comp2059/pong/control/ComputerOpponentTest.java#L100 "cannotInstantlyReadAChangedTrajectory") | `ComputerOpponent.update` | Hard: switch to (400,350), velocity (3,3); sample after 10 ms, then wait 110 ms | Target stays 312 through 109,999,999 ns after resampling, then becomes 101 | Pass · 312 → 101 |
| [A269](pong/test/org/comp2059/pong/control/ComputerOpponentTest.java#L119 "preservesHumanSpeedAndBoundsComputerTravel [1]") | `GameSession.advanceHeldControls` | Easy, stationary ball: hold both paddles down for 50 ms, then 100 more such steps | Both reach y=184 after 50 ms and stop at 306 | Pass · 184 → 306 |
| [A270](pong/test/org/comp2059/pong/control/ComputerOpponentTest.java#L119 "preservesHumanSpeedAndBoundsComputerTravel [2]") | `GameSession.advanceHeldControls` | Hard, stationary ball: hold both paddles down for 50 ms, then 100 more such steps | Both reach y=184 after 50 ms and stop at 306 | Pass · 184 → 306 |
| [A271](pong/test/org/comp2059/pong/control/ComputerOpponentTest.java#L134 "separatesHumanAndComputerInput") | `PongSessionController.press` | Hard, no countdown: press both right directions and left down, run 50 ms, clear and pause for 10 s | Right commands rejected, left accepted; left y=184, right stays 154 | Pass · left only |
| [A272](pong/test/org/comp2059/pong/control/ComputerOpponentTest.java#L159 "freezesAndClearsEffectsWithControllerLifetime") | `PongSessionController.close` | Local: left Grow and right Fast; pause 10 s, resume and close | Grow timer frozen; close restores height 110, clears Fast and blocks input | Pass · height 110 |
| [A273](pong/test/org/comp2059/pong/control/ComputerOpponentTest.java#L185 "delaysPickupDecisionsAndDistinguishesTheirEffects") | `ComputerOpponent.update` | Hard, outgoing ball: Grow at (650,300) or Shrink at (650,209) | Target 209.5 before 110 ms, then 300 for Grow or at least 79 px from Shrink | Pass · delayed retarget |

| `PickupSteeringTest` | Method under test | Input | Expected result | Actual result |
| --- | --- | --- | --- | --- |
| [A274](pong/test/org/comp2059/pong/control/PickupSteeringTest.java#L20 "leavesTheBallTargetAloneWithoutAnItem") | `PickupSteering.target` | No item; target 250 | Target stays 250 | Pass · y=250 |
| [A275](pong/test/org/comp2059/pong/control/PickupSteeringTest.java#L27 "ignoresItemsTravellingTowardsTheOtherPlayer [1]") | `PickupSteering.target` | Left paddle targets 250; Grow at (650,300) moving right | Target stays 250 | Pass · y=250 |
| [A276](pong/test/org/comp2059/pong/control/PickupSteeringTest.java#L27 "ignoresItemsTravellingTowardsTheOtherPlayer [2]") | `PickupSteering.target` | Right paddle targets 250; Grow at (140,300) moving left | Target stays 250 | Pass · y=250 |
| [A277](pong/test/org/comp2059/pong/control/PickupSteeringTest.java#L35 "followsReachableBuffsWithTimeToReturn [1]") | `PickupSteering.target` | Grow at (650,300) | Target moves to 300 | Pass · y=300 |
| [A278](pong/test/org/comp2059/pong/control/PickupSteeringTest.java#L35 "followsReachableBuffsWithTimeToReturn [2]") | `PickupSteering.target` | Fast at (650,300) | Target moves to 300 | Pass · y=300 |
| [A279](pong/test/org/comp2059/pong/control/PickupSteeringTest.java#L43 "doesNotChaseAnUnreachableBuff [1]") | `PickupSteering.target` | Grow at (760,30) | Target stays 209 | Pass · y=209 |
| [A280](pong/test/org/comp2059/pong/control/PickupSteeringTest.java#L43 "doesNotChaseAnUnreachableBuff [2]") | `PickupSteering.target` | Fast at (760,30) | Target stays 209 | Pass · y=209 |
| [A281](pong/test/org/comp2059/pong/control/PickupSteeringTest.java#L50 "rejectsABuffWhenTheBallIsAlreadyAnImmediateThreat") | `PickupSteering.target` | Ball vx=6 towards right; Grow at (650,300) | Target stays 209 | Pass · y=209 |
| [A282](pong/test/org/comp2059/pong/control/PickupSteeringTest.java#L60 "safelyAvoidsEitherDebuffWithLegalPaddleTravel [1]") | `PickupSteering.target` | Shrink at (650,209) | Target between 58 and 361, at least 79 px from 209 | Pass · gap ≥79 px |
| [A283](pong/test/org/comp2059/pong/control/PickupSteeringTest.java#L60 "safelyAvoidsEitherDebuffWithLegalPaddleTravel [2]") | `PickupSteering.target` | Slow at (650,209) | Target between 58 and 361, at least 79 px from 209 | Pass · gap ≥79 px |
| [A284](pong/test/org/comp2059/pong/control/PickupSteeringTest.java#L70 "acceptsADebuffRatherThanAbandonAnUrgentBall [1]") | `PickupSteering.target` | Ball vx=6 towards right; Shrink at (650,209) | Target stays 209 | Pass · y=209 |
| [A285](pong/test/org/comp2059/pong/control/PickupSteeringTest.java#L70 "acceptsADebuffRatherThanAbandonAnUrgentBall [2]") | `PickupSteering.target` | Ball vx=6 towards right; Slow at (650,209) | Target stays 209 | Pass · y=209 |
| [A286](pong/test/org/comp2059/pong/control/PickupSteeringTest.java#L79 "choosesTheLegalSideOfAnEdgePickup") | `PickupSteering.target` | Ball at (80,100), vx=3; target 100, Shrink at (650,15) | Target stays 100, already clear of item | Pass · y=100 |
| [A287](pong/test/org/comp2059/pong/control/PickupSteeringTest.java#L89 "doesNotAttemptALateImpossibleDodge") | `PickupSteering.target` | Slow at (760,209) | Target stays 209 | Pass · y=209 |
| [A288](pong/test/org/comp2059/pong/control/PickupSteeringTest.java#L96 "releasesAvoidanceOnlyAfterTheItemHasClearedThePaddle") | `PickupSteering.target` | Stationary ball, paddle up 150 ms; Slow at y=209, x=780 then 798, no delay | Target 119 until item clears, then 209 | Pass · 119 → 209 |
| [A289](pong/test/org/comp2059/pong/control/PickupSteeringTest.java#L109 "doesNotCrossADebuffOnTheWayToAnOtherwiseSafeTarget") | `PickupSteering.target` | Stationary ball, shrunken paddle down 300 ms, Slow at (780,300), no delay | Target stays at current paddle centre | Pass · centre retained |
| [A290](pong/test/org/comp2059/pong/control/PickupSteeringTest.java#L123 "usesTheSameRulesForTheLeftPreviewPlayer") | `PickupSteering.target` | Left, 600 px/s, no delay; ball (80,209), vx=3; Grow (140,300) then Slow (140,209) | Target 300 for Grow, at least 79 px from Slow | Pass · buff and hazard distinguished |

| `PongPreviewControllerTest` | Method under test | Input | Expected result | Actual result |
| --- | --- | --- | --- | --- |
| [A291](pong/test/org/comp2059/pong/control/PongPreviewControllerTest.java#L22 "rotatesAtTheExactDeadline") | `PongPreviewController.pulse` | Start again 1 ns before 20 s; sample at 20 s and 40 s | Plain until 20 s, items at 20 s, plain at 40 s, still running | Pass · 20 s switches |
| [A292](pong/test/org/comp2059/pong/control/PongPreviewControllerTest.java#L41 "preservesPausedVariantState") | `PongPreviewController.pulse` | Stationary ball, random spawns disabled; give left Grow just before hiding at 40 s, resume at 60 s | Same session; timer frozen while hidden, then only 10 ms consumed | Pass · 10 ms used |
| [A293](pong/test/org/comp2059/pong/control/PongPreviewControllerTest.java#L75 "usesTheCompletePickupAndReboundRules") | `PongPreviewController.pulse` | Items, seed 1: force spawn at once, set y=209, wait 330 ticks, hit with horizontal speed 3 | Fast caught without changing vx=0; next hit gives horizontal speed 4.95 and spends charge | Pass · 4.95 on hit |
| [A294](pong/test/org/comp2059/pong/control/PongPreviewControllerTest.java#L109 "allowsAnIncidentalMovingDebuff") | `PongPreviewController.pulse` | Stationary ball; Slow towards right from (650,209), 150 ticks | Item gone, right paddle holds Slow | Pass · Slow armed |
| [A295](pong/test/org/comp2059/pong/control/PongPreviewControllerTest.java#L135 "closesBothOwnedGames") | `PongPreviewController.close` | Switch to items at 20 s, close twice, try to restart all controllers | Both variants stopped, no item or left charge; all starts rejected | Pass · both stopped |
| [A296](pong/test/org/comp2059/pong/control/PongPreviewControllerTest.java#L157 "manualSelectionAndHiddenCourtPreserveTheVisibleClock") | `PongPreviewController.selectVariant` | Hide powered preview after 10 ms, select plain and show at 20 s | Active time frozen while hidden; plain until 40 s, then powered | Pass · powered at 40 s |
| [A297](pong/test/org/comp2059/pong/control/PongPreviewControllerTest.java#L173 "offPathUsefulItemsDoNotChangeTracking") | `PongPreviewController.pulse` | Stationary ball; Grow towards right from (650,70), 100 ticks | Right paddle stays at original y without a size effect | Pass · no detour |
| [A298](pong/test/org/comp2059/pong/control/PongPreviewControllerTest.java#L190 "liveDemonstrationsUseMovingPaddleResponse [1]") | `PongPreviewController.pulse` | Plain: ball at (80,180), then (22,180), velocity (−3,0), one tick each | Rebound to right with vy=−1.5 | Pass · vy=−1.5 |
| [A299](pong/test/org/comp2059/pong/control/PongPreviewControllerTest.java#L190 "liveDemonstrationsUseMovingPaddleResponse [2]") | `PongPreviewController.pulse` | Powered: ball at (80,180), then (22,180), velocity (−3,0), one tick each | Rebound to right with vy=−1.5 | Pass · vy=−1.5 |

</details>

<details>
<summary>Breakout, cooperation and Boss (65)</summary>

| Test class | Cases | Shared setup and notation |
| --- | --- | --- |
| [`BreakoutControllerTest`](pong/test/org/comp2059/pong/breakout/BreakoutControllerTest.java) | A300–304 | Timed pulses drive a fresh encounter with items. Paddle centres start at y=209.5. |
| [`BreakoutSessionTest`](pong/test/org/comp2059/pong/breakout/BreakoutSessionTest.java) | A305–357 | 790 × 419 court, three shared lives, items on except the second game in A332 and A335, and the boundary check A357. Timed loops use 10 ms steps. Paddle y is the centre. |
| [`BreakoutPreviewControllerTest`](pong/test/org/comp2059/pong/breakout/BreakoutPreviewControllerTest.java) | A358–364 | Isolated home previews use the encounter model. Times are explicit frame timestamps. |

| `BreakoutControllerTest` | Method under test | Input | Expected result | Actual result |
| --- | --- | --- | --- | --- |
| [A300](pong/test/org/comp2059/pong/breakout/BreakoutControllerTest.java#L13 "heldInput") | `BreakoutController.pulse` | Co-op: hold both rear directions and front down for 100 ms; release both downs for 10 ms, then all keys | Rear/front y=209.5/239.5, then 203.5/239.5; rear stays put after release | Pass · 203.5/239.5 |
| [A301](pong/test/org/comp2059/pong/breakout/BreakoutControllerTest.java#L39 "pause") | `BreakoutController.pulse` | Pause at 10 ms; pulse at 10 s; resume and pulse at 20 s and 20.01 s | Countdown unchanged through first resumed pulse, then 10 ms shorter | Pass · 10 ms elapsed |
| [A302](pong/test/org/comp2059/pong/breakout/BreakoutControllerTest.java#L59 "disposal") | `BreakoutController.close` | Close twice, send input, pulse and resume | CLOSED, rear y=209.5, no result | Pass · closed, no result |
| [A303](pong/test/org/comp2059/pong/breakout/BreakoutControllerTest.java#L78 "monotonic") | `BreakoutController.pulse` | Hold rear down; pulse at 100, 90 and 110 ms | Only 10 ms of travel: rear y=215.5 | Pass · y=215.5 |
| [A304](pong/test/org/comp2059/pong/breakout/BreakoutControllerTest.java#L93 "serveClearsInput") | `BreakoutController.pulse` | Press down during countdown; later hold down through a miss at x=−5 and resume play | First input leaves y=209.5; miss starts serve and clears held movement | Pass · held input cleared |

| `BreakoutSessionTest` | Method under test | Input | Expected result | Actual result |
| --- | --- | --- | --- | --- |
| [A305](pong/test/org/comp2059/pong/breakout/BreakoutSessionTest.java#L22 "opening") | `BreakoutSession.advance` | Co-op: hold rear down and front up for 2.99 s, then 10 ms | 24 bricks, 3 lives, 20 HP; ball x and rear y fixed until play starts at 3 s | Pass · starts at 3 s |
| [A306](pong/test/org/comp2059/pong/breakout/BreakoutSessionTest.java#L39 "cooperativeMovement") | `BreakoutSession.advance` | Rear down and front up for 50 ms, then 2 s | Paddles at x=30/80 reach y=239.5/179.5 at 50 ms and stay inside court | Pass · 239.5/179.5 |
| [A307](pong/test/org/comp2059/pong/breakout/BreakoutSessionTest.java#L57 "miss") | `BreakoutSession.advance` | Co-op: miss left at (−5,10) with Grow, Fast, a projectile and a pickup | 2 lives, SERVING; effects, projectile and pickup cleared; speed scale 1 | Pass · 2 lives, clean serve |
| [A308](pong/test/org/comp2059/pong/breakout/BreakoutSessionTest.java#L80 "progression [1]") | `BreakoutSession.advance` | Solo: start with 2 lives and Grow; leave one brick per shield and hit it | Phase 2: 22 bricks, 10 points, 3 lives, Grow cleared; phase 3: 20 points, 20 HP, no bricks, SERVING | Pass · 20 points, 20 HP |
| [A309](pong/test/org/comp2059/pong/breakout/BreakoutSessionTest.java#L80 "progression [2]") | `BreakoutSession.advance` | Co-op: start with 2 lives and Grow; leave one brick per shield and hit it | Phase 2: 22 bricks, 10 points, 3 lives, Grow cleared; phase 3: 20 points, 20 HP, no bricks, SERVING | Pass · 20 points, 20 HP |
| [A310](pong/test/org/comp2059/pong/breakout/BreakoutSessionTest.java#L102 "shieldedBoss") | `BreakoutSession.advance` | Hit shielded core at 420 px/s | Rebound to left, health stays at 20 | Pass · 20 HP retained |
| [A311](pong/test/org/comp2059/pong/breakout/BreakoutSessionTest.java#L113 "coreDamage [1]") | `BreakoutSession.advance` | Exposed core at 20 HP; hit at 0.5× speed | 19 HP after one hit | Pass · 19 HP |
| [A312](pong/test/org/comp2059/pong/breakout/BreakoutSessionTest.java#L113 "coreDamage [2]") | `BreakoutSession.advance` | Exposed core at 20 HP; hit at 1× speed | 19 HP after one hit | Pass · 19 HP |
| [A313](pong/test/org/comp2059/pong/breakout/BreakoutSessionTest.java#L113 "coreDamage [3]") | `BreakoutSession.advance` | Exposed core at 20 HP; hit at 1.5× speed | 18 HP after one hit | Pass · 18 HP |
| [A314](pong/test/org/comp2059/pong/breakout/BreakoutSessionTest.java#L125 "victory") | `BreakoutSession.advance` | Hit 1 HP core at 460 points; update for 1 s and close twice | WON at 0 HP; same 460-point victory result survives cleanup | Pass · won, 460 points |
| [A315](pong/test/org/comp2059/pong/breakout/BreakoutSessionTest.java#L147 "lossAndAbandonment") | `BreakoutSession.advance` | Miss at (−5,10) three times; close a separate new session | Lives fall 3 to 0; LOST with defeat result; abandoned game has no result | Pass · lost at 0 lives |
| [A316](pong/test/org/comp2059/pong/breakout/BreakoutSessionTest.java#L168 "telegraph") | `BreakoutSession.advance` | Phase 2: stationary ball, run 3.8 s, pause 3 s, resume for 990 ms then 10 ms | Warning lane freezes; no shot at 990 ms, one at 1 s and warning clears | Pass · one shot at 1 s |
| [A317](pong/test/org/comp2059/pong/breakout/BreakoutSessionTest.java#L192 "hazards [1]") | `BreakoutSession.advance` | Two projectiles 1 px beyond rear paddle; advance 50 ms | 2 shared lives; both projectiles cleared | Pass · 2 lives |
| [A318](pong/test/org/comp2059/pong/breakout/BreakoutSessionTest.java#L192 "hazards [2]") | `BreakoutSession.advance` | Two projectiles 1 px beyond front paddle; advance 50 ms | 2 shared lives; both projectiles cleared | Pass · 2 lives |
| [A319](pong/test/org/comp2059/pong/breakout/BreakoutSessionTest.java#L208 "collector [1]") | `BreakoutSession.advance` | Co-op: Grow at front paddle edge, y=290; paddle centres 90/300 | Grow on front; pickup removed, rear unaffected | Pass · front grew |
| [A320](pong/test/org/comp2059/pong/breakout/BreakoutSessionTest.java#L208 "collector [2]") | `BreakoutSession.advance` | Co-op: Shrink at front paddle edge, y=290; paddle centres 90/300 | Shrink on front; pickup removed, rear unaffected | Pass · front shrank |
| [A321](pong/test/org/comp2059/pong/breakout/BreakoutSessionTest.java#L208 "collector [3]") | `BreakoutSession.advance` | Co-op: Fast at front paddle edge, y=290; paddle centres 90/300 | Front rebound spends Fast at 1.5×; pickup removed, rear unaffected | Pass · front 1.5× |
| [A322](pong/test/org/comp2059/pong/breakout/BreakoutSessionTest.java#L208 "collector [4]") | `BreakoutSession.advance` | Co-op: Slow at front paddle edge, y=290; paddle centres 90/300 | Front rebound spends Slow at 0.5×; pickup removed, rear unaffected | Pass · front 0.5× |
| [A323](pong/test/org/comp2059/pong/breakout/BreakoutSessionTest.java#L230 "fastBudget") | `BreakoutSession.advance` | Fast from (100,210) towards bricks at x=110,130,150,600; advance 10 then 40 ms | 10 then 20 points; two impacts, bricks at 150 and 600 remain, vx=−420, flight ends | Pass · 20 points |
| [A324](pong/test/org/comp2059/pong/breakout/BreakoutSessionTest.java#L263 "fastReturnBudget [1]") | `BreakoutSession.advance` | Fast breaks one brick; rear returns without charge before next bricks at x=130 and 150 | Timer loses 10 ms; 20 points, two bricks left; vx=−420, flight ends | Pass · 20 points |
| [A325](pong/test/org/comp2059/pong/breakout/BreakoutSessionTest.java#L263 "fastReturnBudget [2]") | `BreakoutSession.advance` | Fast breaks one brick; front returns without charge before next bricks at x=130 and 150 | Timer loses 10 ms; 20 points, two bricks left; vx=−420, flight ends | Pass · 20 points |
| [A326](pong/test/org/comp2059/pong/breakout/BreakoutSessionTest.java#L263 "fastReturnBudget [3]") | `BreakoutSession.advance` | Fast breaks one brick; rear returns with fresh Fast before next bricks at x=130 and 150 | Timer resets to 6 s; 30 points, one brick left; vx=−420, flight ends | Pass · 30 points |
| [A327](pong/test/org/comp2059/pong/breakout/BreakoutSessionTest.java#L263 "fastReturnBudget [4]") | `BreakoutSession.advance` | Fast breaks one brick; front returns with fresh Fast before next bricks at x=130 and 150 | Timer resets to 6 s; 30 points, one brick left; vx=−420, flight ends | Pass · 30 points |
| [A328](pong/test/org/comp2059/pong/breakout/BreakoutSessionTest.java#L302 "slowBrickContact") | `BreakoutSession.advance` | Slow at (592,125), vx=210; strike lone brick at x=600 | No destruction, points or drop; stay in phase 1, vx=−420, flight ends | Pass · 0 points |
| [A329](pong/test/org/comp2059/pong/breakout/BreakoutSessionTest.java#L326 "flightExpiry [1]") | `BreakoutSession.advance` | Vertical flight at 0.5× for 5.99 s; pause 2 s, resume for 10 ms | 10 ms left throughout pause; expires at 6 active seconds, speed 420, direction retained | Pass · speed 420 at 6 s |
| [A330](pong/test/org/comp2059/pong/breakout/BreakoutSessionTest.java#L326 "flightExpiry [2]") | `BreakoutSession.advance` | Vertical flight at 1.5× for 5.99 s; pause 2 s, resume for 10 ms | 10 ms left throughout pause; expires at 6 active seconds, speed 420, direction retained | Pass · speed 420 at 6 s |
| [A331](pong/test/org/comp2059/pong/breakout/BreakoutSessionTest.java#L350 "flightPersists") | `BreakoutSession.advance` | Fast flight with 2 s left; return without another charge | Still 1.5×; more than 1.9 s but less than 2 s left | Pass · 1.5× retained |
| [A332](pong/test/org/comp2059/pong/breakout/BreakoutSessionTest.java#L363 "isolation") | `BreakoutSession.snapshot` | Save co-op snapshot, grow rear and move; try clearing saved bricks; open solo game | Saved rear top y=155.5, no size effect, bricks read-only; solo has 1 paddle, 24 bricks, score 0 | Pass · snapshot unchanged |
| [A333](pong/test/org/comp2059/pong/breakout/BreakoutSessionTest.java#L381 "bounded") | `BreakoutSession.advance` | Stationary at (678,50); move down for `Long.MAX_VALUE` ns, then pass −1 ns | Under 1 s, y=239.5, finite ball x; negative time throws `IllegalArgumentException` | Pass · bounded, negative rejected |
| [A334](pong/test/org/comp2059/pong/breakout/BreakoutSessionTest.java#L396 "roundedCorner") | `BreakoutContact.Sweep.against` | Radius 6 vs 40 × 20 brick at (100,100): approach from (93,94) and (90,96); retreat from (94,100) | Miss, then hit with both normal components negative, then miss | Pass · miss, hit, miss |
| [A335](pong/test/org/comp2059/pong/breakout/BreakoutSessionTest.java#L414 "corePickups") | `BreakoutSession.advance` | Phase 3, stationary ball, clear hazards; items on for 4 × 6 s, then off in a fresh game for 6 s | Grow, Shrink, Fast, Slow in sequence; no pickup with items off | Pass · 4 types, none when off |
| [A336](pong/test/org/comp2059/pong/breakout/BreakoutSessionTest.java#L446 "phaseLifeReward [1]") | `BreakoutSession.advance` | Solo and co-op: phase 1, 1 life; break the only brick, pause and resume | Serving in phase 2, 10 points; shared lives settle at 2 once | Pass · 2 lives |
| [A337](pong/test/org/comp2059/pong/breakout/BreakoutSessionTest.java#L446 "phaseLifeReward [2]") | `BreakoutSession.advance` | Solo and co-op: phase 1, 2 lives; break the only brick, pause and resume | Serving in phase 2, 10 points; shared lives settle at 3 once | Pass · 3 lives |
| [A338](pong/test/org/comp2059/pong/breakout/BreakoutSessionTest.java#L446 "phaseLifeReward [3]") | `BreakoutSession.advance` | Solo and co-op: phase 1, 3 lives; break the only brick, pause and resume | Serving in phase 2, 10 points; shared lives settle at 3 once | Pass · 3 lives |
| [A339](pong/test/org/comp2059/pong/breakout/BreakoutSessionTest.java#L446 "phaseLifeReward [4]") | `BreakoutSession.advance` | Solo and co-op: phase 2, 1 life; break the only brick, pause and resume | Serving in phase 3, 10 points; shared lives settle at 2 once | Pass · 2 lives |
| [A340](pong/test/org/comp2059/pong/breakout/BreakoutSessionTest.java#L446 "phaseLifeReward [5]") | `BreakoutSession.advance` | Solo and co-op: phase 2, 2 lives; break the only brick, pause and resume | Serving in phase 3, 10 points; shared lives settle at 3 once | Pass · 3 lives |
| [A341](pong/test/org/comp2059/pong/breakout/BreakoutSessionTest.java#L446 "phaseLifeReward [6]") | `BreakoutSession.advance` | Solo and co-op: phase 2, 3 lives; break the only brick, pause and resume | Serving in phase 3, 10 points; shared lives settle at 3 once | Pass · 3 lives |
| [A342](pong/test/org/comp2059/pong/breakout/BreakoutSessionTest.java#L446 "phaseLifeReward [7]") | `BreakoutSession.advance` | Solo and co-op: phase 3, 1 life; defeat 1 HP core, pause and resume | Win record retains 1 even after close; shared lives settle at 2 once | Pass · 1 recorded, 2 live |
| [A343](pong/test/org/comp2059/pong/breakout/BreakoutSessionTest.java#L446 "phaseLifeReward [8]") | `BreakoutSession.advance` | Solo and co-op: phase 3, 2 lives; defeat 1 HP core, pause and resume | Win record retains 2 even after close; shared lives settle at 3 once | Pass · 2 recorded, 3 live |
| [A344](pong/test/org/comp2059/pong/breakout/BreakoutSessionTest.java#L446 "phaseLifeReward [9]") | `BreakoutSession.advance` | Solo and co-op: phase 3, 3 lives; defeat 1 HP core, pause and resume | Win record retains 3 even after close; shared lives settle at 3 once | Pass · 3 recorded, 3 live |
| [A345](pong/test/org/comp2059/pong/breakout/BreakoutSessionTest.java#L485 "missAndRightWall [1]") | `BreakoutSession.advance` | Co-op: (−5,10), vx=−420; 50 ms | 2 lives, SERVING | Pass · 2 lives |
| [A346](pong/test/org/comp2059/pong/breakout/BreakoutSessionTest.java#L485 "missAndRightWall [2]") | `BreakoutSession.advance` | Co-op: (783,10), vx=420; 50 ms | 3 lives, PLAYING, vx negative | Pass · 3 lives |
| [A347](pong/test/org/comp2059/pong/breakout/BreakoutSessionTest.java#L500 "alternatingAttacks") | `BreakoutSession.advance` | Phase 2 co-op: paddles at y=100/300, stationary ball; two 3.8 s waits plus 1 s warnings | Targets y=100 then 300, one left-moving projectile each time | Pass · 100 → 300 |
| [A348](pong/test/org/comp2059/pong/breakout/BreakoutSessionTest.java#L525 "rightReturnPassesFront") | `BreakoutSession.advance` | Co-op: start between paddles at x=60, vx=420, vy=0; two 50 ms steps | x exceeds 90, vx remains 420, 3 lives | Pass · vx=420 |
| [A349](pong/test/org/comp2059/pong/breakout/BreakoutSessionTest.java#L574 "movingPaddleDeflectsInEveryEncounter [1]") | `BreakoutSession.advance` | Solo phase 1: rear moves up 6 px vs stationary, hit 20 px below centre | vy decreases; vx positive, speed at most 420, score unchanged | Pass · vy fell |
| [A350](pong/test/org/comp2059/pong/breakout/BreakoutSessionTest.java#L574 "movingPaddleDeflectsInEveryEncounter [2]") | `BreakoutSession.advance` | Solo phase 2: rear moves down 6 px vs stationary, hit 20 px below centre | vy increases; vx positive, speed at most 420, score unchanged | Pass · vy rose |
| [A351](pong/test/org/comp2059/pong/breakout/BreakoutSessionTest.java#L574 "movingPaddleDeflectsInEveryEncounter [3]") | `BreakoutSession.advance` | Solo phase 3: rear moves up 6 px vs stationary, hit 20 px below centre | vy decreases; vx positive, speed at most 420, score unchanged | Pass · vy fell |
| [A352](pong/test/org/comp2059/pong/breakout/BreakoutSessionTest.java#L574 "movingPaddleDeflectsInEveryEncounter [4]") | `BreakoutSession.advance` | Co-op phase 1: rear moves down 6 px vs stationary, hit 20 px below centre | vy increases; vx positive, speed at most 420, score unchanged | Pass · vy rose |
| [A353](pong/test/org/comp2059/pong/breakout/BreakoutSessionTest.java#L574 "movingPaddleDeflectsInEveryEncounter [5]") | `BreakoutSession.advance` | Co-op phase 1: front moves up 6 px vs stationary, hit 20 px below centre | vy decreases; vx positive, speed at most 420, score unchanged | Pass · vy fell |
| [A354](pong/test/org/comp2059/pong/breakout/BreakoutSessionTest.java#L574 "movingPaddleDeflectsInEveryEncounter [6]") | `BreakoutSession.advance` | Co-op phase 3: front moves down 6 px vs stationary, hit 20 px below centre | vy increases; vx positive, speed at most 420, score unchanged | Pass · vy rose |
| [A355](pong/test/org/comp2059/pong/breakout/BreakoutSessionTest.java#L584 "encounterCarryRetainsShotScaling [1]") | `BreakoutSession.advance` | Solo phase 3: Fast return, rear moves up 6 px vs stationary at same impact point | Change in vy=−225, multiplier 1.5×, speed at most 630, score unchanged | Pass · Δvy=−225 |
| [A356](pong/test/org/comp2059/pong/breakout/BreakoutSessionTest.java#L584 "encounterCarryRetainsShotScaling [2]") | `BreakoutSession.advance` | Solo phase 3: Slow return, rear moves up 6 px vs stationary at same impact point | Change in vy=−75, multiplier 0.5×, speed at most 210, score unchanged | Pass · Δvy=−75 |
| [A357](pong/test/org/comp2059/pong/breakout/BreakoutSessionTest.java#L592 "pressingAgainstEncounterBoundaryAddsNoMotion") | `BreakoutSession.advance` | Paddle centre y=54, ball (47,74) moving left; hold up vs idle for 10 ms | Both velocity components match the stationary return | Pass · no extra motion |

| `BreakoutPreviewControllerTest` | Method under test | Input | Expected result | Actual result |
| --- | --- | --- | --- | --- |
| [A358](pong/test/org/comp2059/pong/breakout/BreakoutPreviewControllerTest.java#L13 "coreSlideUsesRealCoreAndOnlyTheVisibleModelAdvances") | `BreakoutPreviewController.pulse` | Expose solo core, run 20 ms, hide until 50 s, show at 60 s | Phase 3, no bricks, 20 HP; hidden ball x and clock freeze, no catch-up | Pass · 20 HP, no catch-up |
| [A359](pong/test/org/comp2059/pong/breakout/BreakoutPreviewControllerTest.java#L26 "shieldModesHaveThePlayableFormationAndCooperativePaddles") | `BreakoutPreviewController.snapshot` | Open solo and co-op shield demos; close co-op | Solo: 24 bricks, one paddle; co-op: two at x=30 and 80, then CLOSED | Pass · one vs two paddles |
| [A360](pong/test/org/comp2059/pong/breakout/BreakoutPreviewControllerTest.java#L35 "autopilotDodgesWarningAndApproachingBulletButDoesNotChaseItems") | `BreakoutPreviewController.target` | Target centre; add off-path Grow, then a warning or projectile at centre | Target shifts by at least 71 px for warning or incoming projectile only | Pass · shift ≥71 px |
| [A361](pong/test/org/comp2059/pong/breakout/BreakoutPreviewControllerTest.java#L54 "actualPickupHasAStableCollectionSequence") | `BreakoutSession.advance` | Solo: Grow at (35,197); two 10 ms updates | Grow on rear; both snapshots retain pickup sequence 1 | Pass · sequence 1 |
| [A362](pong/test/org/comp2059/pong/breakout/BreakoutPreviewControllerTest.java#L67 "liveEncounterDemonstrationsUseActualPaddleMotion [1]") | `BreakoutPreviewController.pulse` | Solo shield: ball (47,180), velocity (−420,0); pulse after 10 ms | Rightward rebound with lower vertical velocity than a stationary hit | Pass · lower vy |
| [A363](pong/test/org/comp2059/pong/breakout/BreakoutPreviewControllerTest.java#L67 "liveEncounterDemonstrationsUseActualPaddleMotion [2]") | `BreakoutPreviewController.pulse` | Co-op shield: ball (47,180), velocity (−420,0); pulse after 10 ms | Rightward rebound with lower vertical velocity than a stationary hit | Pass · lower vy |
| [A364](pong/test/org/comp2059/pong/breakout/BreakoutPreviewControllerTest.java#L67 "liveEncounterDemonstrationsUseActualPaddleMotion [3]") | `BreakoutPreviewController.pulse` | Solo core: ball (47,180), velocity (−420,0); pulse after 10 ms | Rightward rebound with lower vertical velocity than a stationary hit | Pass · lower vy |

</details>

<details>
<summary>JavaFX, menus and sound (37)</summary>

| Test class | Cases | Shared setup and notation |
| --- | --- | --- |
| [`FxInputAdapterTest`](pong/test/org/comp2059/pong/fx/FxInputAdapterTest.java) | A365–372 | Synthetic JavaFX key events feed a recording paddle input and a refresh counter. |
| [`BackgroundSettingsTest`](pong/test/org/comp2059/pong/fx/BackgroundSettingsTest.java) | A373–374 | Each test uses a temporary `settings.properties` file. |
| [`PresentationSettingsTest`](pong/test/org/comp2059/pong/fx/PresentationSettingsTest.java) | A375–378 | Each case starts with a separate temporary preferences file. |
| [`BackgroundContrastTest`](pong/test/org/comp2059/pong/fx/BackgroundContrastTest.java) | A379 | Compute relative luminance from theme and menu colours, independently of screen rendering. |
| [`UiTextTest`](pong/test/org/comp2059/pong/fx/UiTextTest.java) | A380–383 | Translate fixed labels and messages with dynamic values using the language flag. |
| [`PongArtworkTest`](pong/test/org/comp2059/pong/fx/PongArtworkTest.java) | A384–389 | Transform a 790 × 419 Classic court. Compare the centre, opposite corners and outer paddle gaps to a tolerance of 1e-9. |
| [`CourtEffectsTest`](pong/test/org/comp2059/pong/fx/CourtEffectsTest.java) | A390–392 | A fresh effects object receives ball positions, contact snapshots and simulated time. |
| [`GameSoundsTest`](pong/test/org/comp2059/pong/fx/GameSoundsTest.java) | A393–397 | A list records requested cues from snapshots without using an audio device. |
| [`SoundPlayerTest`](pong/test/org/comp2059/pong/fx/SoundPlayerTest.java) | A398–399 | A recording sink captures requested gains. The asset test reads the bundled WAV files directly. |
| [`LocalRecordsTest`](pong/test/org/comp2059/pong/fx/LocalRecordsTest.java) | A400–401 | A solo session with items enabled runs without paddle input until a loss. History uses a temporary directory. |

| `FxInputAdapterTest` | Method under test | Input | Expected result | Actual result |
| --- | --- | --- | --- | --- |
| [A365](pong/test/org/comp2059/pong/fx/FxInputAdapterTest.java#L25 "convertsPressAndRelease [1]") | `FxInputAdapter.handle` | Press and release Q | LEFT_UP: one press, one release; both events consumed, one refresh | Pass · left up |
| [A366](pong/test/org/comp2059/pong/fx/FxInputAdapterTest.java#L25 "convertsPressAndRelease [2]") | `FxInputAdapter.handle` | Press and release A | LEFT_DOWN: one press, one release; both events consumed, one refresh | Pass · left down |
| [A367](pong/test/org/comp2059/pong/fx/FxInputAdapterTest.java#L25 "convertsPressAndRelease [3]") | `FxInputAdapter.handle` | Press and release Up | RIGHT_UP: one press, one release; both events consumed, one refresh | Pass · right up |
| [A368](pong/test/org/comp2059/pong/fx/FxInputAdapterTest.java#L25 "convertsPressAndRelease [4]") | `FxInputAdapter.handle` | Press and release Down | RIGHT_DOWN: one press, one release; both events consumed, one refresh | Pass · right down |
| [A369](pong/test/org/comp2059/pong/fx/FxInputAdapterTest.java#L38 "unrelatedAndTypedEventsAreNotConsumed") | `FxInputAdapter.handle` | Press and release X, then send a typed event | Events remain unconsumed; no press, release or refresh | Pass · events ignored |
| [A370](pong/test/org/comp2059/pong/fx/FxInputAdapterTest.java#L54 "mapsIndependentAndOppositeKeysWithoutInventingMovement") | `FxInputAdapter.handle` | Press Q, A and Down in order; release A | Presses LEFT_UP, LEFT_DOWN, RIGHT_DOWN; only LEFT_DOWN released | Pass · one release |
| [A371](pong/test/org/comp2059/pong/fx/FxInputAdapterTest.java#L64 "focusLossAndCloseClearInputAndRetiredEventsAreIgnored") | `FxInputAdapter.close` | Gain and lose focus, close twice, lose focus again and press Q | Two clears in total; Q unconsumed, no press or refresh | Pass · 2 clears |
| [A372](pong/test/org/comp2059/pong/fx/FxInputAdapterTest.java#L81 "configuredKeysReplaceDefaultsAndStillClearHeldInput") | `FxInputAdapter.handle` | Remap Q to W, press Q, press and release W, lose focus and close | Q ignored; one LEFT_UP press and release; two clears | Pass · W replaced Q |

| `BackgroundSettingsTest` | Method under test | Input | Expected result | Actual result |
| --- | --- | --- | --- | --- |
| [A373](pong/test/org/comp2059/pong/fx/BackgroundSettingsTest.java#L15 "eightDistinctBackgroundsPersistAcrossRestart") | `BackgroundSettings.select` | Select each theme and recreate the settings object after every save | Each choice reloads correctly; eight distinct court colours | Pass · 8 colours |
| [A374](pong/test/org/comp2059/pong/fx/BackgroundSettingsTest.java#L24 "malformedAndUnwritablePreferencesKeepTheApplicationUsable") | `BackgroundSettings.select` | Read NOT_A_THEME, then select Plum with a file blocking the parent directory | Slate with a warning on load; Plum remains active with a save warning | Pass · warnings shown |

| `PresentationSettingsTest` | Method under test | Input | Expected result | Actual result |
| --- | --- | --- | --- | --- |
| [A375](pong/test/org/comp2059/pong/fx/PresentationSettingsTest.java#L14 "persistsEveryPreferenceWithoutReplacingHistory") | `BackgroundSettings.select` | Save Chinese, full screen, reduced motion, muted sound, 0.82 volume, core off, W and Cocoa; reload | All choices restored; history bytes 1, 2, 3 unchanged | Pass · history intact |
| [A376](pong/test/org/comp2059/pong/fx/PresentationSettingsTest.java#L27 "duplicateReservedAndModifiedBindingsDoNotReplaceValidKeys") | `BackgroundSettings.remap` | Try A, Escape, Enter, Tab and Shift for slot 0; then assign Space to slots 0 and 1 | First five attempts leave Q intact; only slot 0 accepts Space | Pass · Space in slot 0 |
| [A377](pong/test/org/comp2059/pong/fx/PresentationSettingsTest.java#L35 "defaultsAffectOnlyTheCurrentCategory") | `BackgroundSettings.defaults` | Set Chinese, Plum, volume 0.3 and no cues; reset Audio, then Display | Audio restores 0.6 and all cues, leaving Chinese and Plum; Display restores English but keeps Plum | Pass · other settings intact |
| [A378](pong/test/org/comp2059/pong/fx/PresentationSettingsTest.java#L43 "malformedIndependentFieldsKeepValidPreferences") | `BackgroundSettings(Path)` | Load Forest, Chinese, NaN volume, duplicate A binding and core cue off | Forest, Chinese and core off survive; volume defaults to 0.6 and first key to Q | Pass · 0.6 and Q |

| `BackgroundContrastTest` | Method under test | Input | Expected result | Actual result |
| --- | --- | --- | --- | --- |
| [A379](pong/test/org/comp2059/pong/fx/BackgroundContrastTest.java#L8 "normalTextAndSemanticActorsStayReadableOnAllEightBackgrounds") | `BackgroundTheme.values` | Eight themes: page and control text, selected label, court edge and five actor colours | Text and selected label contrast ≥ 4.5:1; edge and actors ≥ 3:1 | Pass · 8 themes met targets |

| `UiTextTest` | Method under test | Input | Expected result | Actual result |
| --- | --- | --- | --- | --- |
| [A380](pong/test/org/comp2059/pong/fx/UiTextTest.java#L7 "englishIsDefaultAndChineseCoversCountdownResultsAndFailureCopy") | `UiText.translate` | Request New Game in both languages; translate next serve in 2, 12:10 result, save failure and Pong | English stays intact; Chinese text preserves the numbers and Pong | Pass · Pong retained |
| [A381](pong/test/org/comp2059/pong/fx/UiTextTest.java#L15 "pendingCountAndCompositeConfigurationAreLocalizedWithoutChangingNumbers") | `UiText.translate` | Translate two unsaved results, Classic Hard with items and the Boss status | Chinese text retains Pong, count 2, phase 2/3, one life and score 240 | Pass · phase 2/3, score 240 |
| [A382](pong/test/org/comp2059/pong/fx/UiTextTest.java#L20 "paddleAndChargedShotDescriptionsAreLocalized") | `UiText.translate` | Translate four item labels and the Q/A short paddle 5s and charged Fast status | Chinese labels and charge status retain Q/A and 5s | Pass · Q/A and 5s |
| [A383](pong/test/org/comp2059/pong/fx/UiTextTest.java#L29 "dataDirectoryCopyWorksForDevelopmentAndPackagedGames") | `UiText.translate` | Translate the history permission error and storage explanation | Chinese messages preserve both filenames and distinguish pong/data from packaged user storage | Pass · paths distinguished |

| `PongArtworkTest` | Method under test | Input | Expected result | Actual result |
| --- | --- | --- | --- | --- |
| [A384](pong/test/org/comp2059/pong/fx/PongArtworkTest.java#L16 "mapsModelCentreAndMirroredPaddlesIntoTheCurrentCanvas [1]") | `PongArtwork.previewTransform` | Canvas 615.6 × 326.8 | Centre (307.8, 163.4); symmetric bounds and equal paddle gaps | Pass · (307.8, 163.4) |
| [A385](pong/test/org/comp2059/pong/fx/PongArtworkTest.java#L16 "mapsModelCentreAndMirroredPaddlesIntoTheCurrentCanvas [2]") | `PongArtwork.previewTransform` | Canvas 615.6 × 263.1 | Centre (307.8, 131.55); symmetric bounds and equal paddle gaps | Pass · (307.8, 131.55) |
| [A386](pong/test/org/comp2059/pong/fx/PongArtworkTest.java#L16 "mapsModelCentreAndMirroredPaddlesIntoTheCurrentCanvas [3]") | `PongArtwork.previewTransform` | Canvas 543.2 × 263.1 | Centre (271.6, 131.55); symmetric bounds and equal paddle gaps | Pass · (271.6, 131.55) |
| [A387](pong/test/org/comp2059/pong/fx/PongArtworkTest.java#L16 "mapsModelCentreAndMirroredPaddlesIntoTheCurrentCanvas [4]") | `PongArtwork.previewTransform` | Canvas 500 × 280 | Centre (250, 140); symmetric bounds and equal paddle gaps | Pass · (250, 140) |
| [A388](pong/test/org/comp2059/pong/fx/PongArtworkTest.java#L16 "mapsModelCentreAndMirroredPaddlesIntoTheCurrentCanvas [5]") | `PongArtwork.previewTransform` | Canvas 326 × 158 | Centre (163, 79); symmetric bounds and equal paddle gaps | Pass · (163, 79) |
| [A389](pong/test/org/comp2059/pong/fx/PongArtworkTest.java#L16 "mapsModelCentreAndMirroredPaddlesIntoTheCurrentCanvas [6]") | `PongArtwork.previewTransform` | Canvas 760 × 360 | Centre (380, 180); symmetric bounds and equal paddle gaps | Pass · (380, 180) |

| `CourtEffectsTest` | Method under test | Input | Expected result | Actual result |
| --- | --- | --- | --- | --- |
| [A390](pong/test/org/comp2059/pong/fx/CourtEffectsTest.java#L14 "repeatedRendersDoNotReplayContactsAndFrozenTimeDoesNotExpireRipples") | `CourtEffects.update` | One contact, movement from (36,40) to (42,40), 100 redraws at 10 ms, then 300 ms | One ripple and one trail dot at 10 ms; neither remains at 300 ms | Pass · gone by 300 ms |
| [A391](pong/test/org/comp2059/pong/fx/CourtEffectsTest.java#L31 "rapidContactsAndMovementStayBounded") | `CourtEffects.update` | 100 contacts and 12 frames with steps of 6 px every 10 ms | Eight ripples and six trail dots | Pass · 8 and 6 |
| [A392](pong/test/org/comp2059/pong/fx/CourtEffectsTest.java#L43 "clearingPreventsAnOldTraceConnectingToANewBall") | `CourtEffects.clear` | Clear after x=50→56, restart at (600,300), then move to (606,300) | No trail or ripple on restart; one new dot after movement | Pass · one fresh dot |

| `GameSoundsTest` | Method under test | Input | Expected result | Actual result |
| --- | --- | --- | --- | --- |
| [A393](pong/test/org/comp2059/pong/fx/GameSoundsTest.java#L11 "resolvedContactsMapToDistinctCuesAndRepeatedSnapshotsStaySilent") | `GameSounds.contacts` | Read all five contact kinds twice, clear history and add a wall contact | Paddle, wall, brick, shield and core once each, then a sixth cue | Pass · 6 cues |
| [A394](pong/test/org/comp2059/pong/fx/GameSoundsTest.java#L20 "computerLossCuePlaysOnlyWhenTheHumanMisses") | `GameSounds.classic` | Easy computer misses, then human misses; repeat final snapshot | No cue for the computer miss; one LOST cue for the human miss | Pass · human miss only |
| [A395](pong/test/org/comp2059/pong/fx/GameSoundsTest.java#L30 "localMatchLossCueStillCoversEitherPaddle") | `GameSounds.classic` | Award one local point to each side | Two LOST cues | Pass · 2 loss cues |
| [A396](pong/test/org/comp2059/pong/fx/GameSoundsTest.java#L36 "actualPickupCollectionsSoundOnceEvenWhenTheSameTypeIsCollectedAgain") | `GameSounds.classic` | Catch FAST twice at (12,209); repeat each snapshot, score after each catch, then reset | One PICKUP per catch; scoring preserves the sequence, reset returns it to zero | Pass · one per catch |
| [A397](pong/test/org/comp2059/pong/fx/GameSoundsTest.java#L54 "bossPickupSequenceIsConsumedOncePerCollection") | `GameSounds.boss` | Supply Boss pickup sequence numbers 1, 1, 2 | One PICKUP after the first two snapshots, two in total | Pass · 2 pickups |

| `SoundPlayerTest` | Method under test | Input | Expected result | Actual result |
| --- | --- | --- | --- | --- |
| [A398](pong/test/org/comp2059/pong/fx/SoundPlayerTest.java#L10 "masterVolumeAndIndividualSelectionGateTheSameSink") | `SoundPlayer.play` | Request button, muted paddle, zero-volume core, disabled button, wall at 0.9, then victory after two closes | Only button at 0.6 and wall at 0.9 reach the sink | Pass · gains 0.6 and 0.9 |
| [A399](pong/test/org/comp2059/pong/fx/SoundPlayerTest.java#L22 "allOriginalEffectsAreDistinctValidShortPcmAssets") | `UiResources.open` | Decode and fingerprint the WAV file for each of the nine cues | Nine distinct fingerprints; each file decodes at 22,050 Hz with 1,001 to 22,049 frames | Pass · 9 distinct clips |

| `LocalRecordsTest` | Method under test | Input | Expected result | Actual result |
| --- | --- | --- | --- | --- |
| [A400](pong/test/org/comp2059/pong/fx/LocalRecordsTest.java#L18 "repeatedBossTerminalUpdatesWriteOneCompletion") | `LocalRecords.Capture.boss` | Pass null, then report the same loss five times and retry | Null writes nothing; one loss with zero lives and no pending message | Pass · one loss saved |
| [A401](pong/test/org/comp2059/pong/fx/LocalRecordsTest.java#L34 "failedCompletionSurvivesPageReplacementAndRetainsDate") | `LocalRecords.retry` | Block the save directory, finish a game, create a new capture, unblock and retry twice | One saved row; pending message clears and the old capture reports success | Pass · one row, no warning |

</details>

<details>
<summary>History, storage and rankings (32)</summary>

| Test class | Cases | Shared setup and notation |
| --- | --- | --- |
| [`CompletionRecorderTest`](pong/test/org/comp2059/pong/history/CompletionRecorderTest.java) | A402–405 | Each sample is an 11:5 win against Easy at 12:00 UTC on 9 December 2026, with a fresh game ID and temporary storage. |
| [`HistoryStoreTest`](pong/test/org/comp2059/pong/history/HistoryStoreTest.java) | A406–409 | Use a temporary UTF-8 history file. Invalid inputs are checked separately from valid round trips. |
| [`DataFilesTest`](pong/test/org/comp2059/pong/history/DataFilesTest.java) | A410–430 | Clear and restore launch properties around each case. Simulated system paths use a temporary directory. |
| [`RankingsTest`](pong/test/org/comp2059/pong/history/RankingsTest.java) | A431–433 | Compare completed records with distinct IDs. Durations are active simulation times in nanoseconds. |

| `CompletionRecorderTest` | Method under test | Input | Expected result | Actual result |
| --- | --- | --- | --- | --- |
| [A402](pong/test/org/comp2059/pong/history/CompletionRecorderTest.java#L17 "repeatedCallbacksNavigationAndReloadSaveOneRow") | `CompletionRecorder.complete` | Send five terminal callbacks, retry, then save the same ID through a new store | One capture and one row; duplicate save returns false | Pass · one row |
| [A403](pong/test/org/comp2059/pong/history/CompletionRecorderTest.java#L31 "incompleteAndAbandonedGamesNeverCapture") | `CompletionRecorder.complete` | Send a nonterminal callback and retry | No capture, history row or file | Pass · no file |
| [A404](pong/test/org/comp2059/pong/history/CompletionRecorderTest.java#L41 "retryAfterFailureRetainsFirstIdentityAndCompletionDate") | `CompletionRecorder.retry` | Block the parent directory, attempt completion, unblock, repeat the callback and retry | First write throws `IOException`; one capture, original ID and completion instant retained | Pass · same ID and time |
| [A405](pong/test/org/comp2059/pong/history/CompletionRecorderTest.java#L58 "twoGamesWithIdenticalPerformanceStillSaveTwoRows") | `CompletionRecorder.complete` | Complete two games with equal scores and times but distinct IDs | Two history rows | Pass · 2 rows |

| `HistoryStoreTest` | Method under test | Input | Expected result | Actual result |
| --- | --- | --- | --- | --- |
| [A406](pong/test/org/comp2059/pong/history/HistoryStoreTest.java#L19 "quotesUnicodeCommasAndDoubleQuotesWithoutChangingNames") | `HistoryStore.read` | Save and reload a local 11:5 result for 张, 三 and Lee "Q"; try clearing the returned list | Both names and ID preserved; clear throws `UnsupportedOperationException` | Pass · names intact |
| [A407](pong/test/org/comp2059/pong/history/HistoryStoreTest.java#L34 "damagedRowsRemainOnDiskAndValidRowsRemainVisible") | `HistoryStore.load` | Append a broken row, an unclosed quote and an invalid date to one valid result; try saving | One visible result and a warning; save throws `IOException` without changing the file | Pass · 1 row, warning |
| [A408](pong/test/org/comp2059/pong/history/HistoryStoreTest.java#L48 "emptyFileCanBeInitializedButForeignHeaderIsNeverOverwritten") | `HistoryStore.save` | Save to an empty file, replace its header with unrecognized-format and save again | First save succeeds; second throws `IOException` and preserves all bytes | Pass · all bytes retained |
| [A409](pong/test/org/comp2059/pong/history/HistoryStoreTest.java#L61 "rejectsUnsupportedRulesAndInvalidBooleans") | `RecordCsv.read` | Parse future-rules and a boolean of maybe separately; construct a player name with a newline | Each input raises `IllegalArgumentException` | Pass · all rejected |

| `DataFilesTest` | Method under test | Input | Expected result | Actual result |
| --- | --- | --- | --- | --- |
| [A410](pong/test/org/comp2059/pong/history/DataFilesTest.java#L33 "explicitRelativeDirectoryOverridesPackagedMode") | `DataFiles.directory` | Set `pong.dataDir`=chosen/../override-data and `pong.packaged`=true | Normalised absolute override-data path | Pass · override won |
| [A411](pong/test/org/comp2059/pong/history/DataFilesTest.java#L40 "developmentStillUsesTheLoadedMavenProject") | `DataFiles.directory` | Launch with neither property set | Absolute data directory beside the loaded project’s `pom.xml` | Pass · project data |
| [A412](pong/test/org/comp2059/pong/history/DataFilesTest.java#L49 "onlyAnEnabledPackagedFlagChangesTheDefault [1]") | `DataFiles.directory` | Set `pong.packaged`=false | Same directory as the development launch | Pass · development path |
| [A413](pong/test/org/comp2059/pong/history/DataFilesTest.java#L49 "onlyAnEnabledPackagedFlagChangesTheDefault [2]") | `DataFiles.directory` | Set `pong.packaged`=not-true | Same directory as the development launch | Pass · development path |
| [A414](pong/test/org/comp2059/pong/history/DataFilesTest.java#L55 "packagedFlagDoesNotUseTheDevelopmentProject") | `DataFiles.directory` | Set `pong.packaged`=true on the host system | Windows or macOS uses user storage distinct from project data; other systems throw `IllegalStateException` | Pass · macOS user path |
| [A415](pong/test/org/comp2059/pong/history/DataFilesTest.java#L69 "windowsPrefersAnAbsoluteLocalAppDataWithoutNeedingHome") | `DataFiles.userDirectory` | Windows 11, null home, absolute local path ending in cache/../Local | Resolve Local/Pong without creating it | Pass · path only |
| [A416](pong/test/org/comp2059/pong/history/DataFilesTest.java#L79 "windowsFallsBackToHomeWhenLocalAppDataIsNotAbsolute [1]") | `DataFiles.userDirectory` | Windows 10, absolute home, LOCALAPPDATA=null | Use AppData/Local/Pong under home | Pass · home fallback |
| [A417](pong/test/org/comp2059/pong/history/DataFilesTest.java#L79 "windowsFallsBackToHomeWhenLocalAppDataIsNotAbsolute [2]") | `DataFiles.userDirectory` | Windows 10, absolute home, LOCALAPPDATA=empty | Use AppData/Local/Pong under home | Pass · home fallback |
| [A418](pong/test/org/comp2059/pong/history/DataFilesTest.java#L79 "windowsFallsBackToHomeWhenLocalAppDataIsNotAbsolute [3]") | `DataFiles.userDirectory` | Windows 10, absolute home, LOCALAPPDATA=one space | Use AppData/Local/Pong under home | Pass · home fallback |
| [A419](pong/test/org/comp2059/pong/history/DataFilesTest.java#L79 "windowsFallsBackToHomeWhenLocalAppDataIsNotAbsolute [4]") | `DataFiles.userDirectory` | Windows 10, absolute home, LOCALAPPDATA=relative-cache | Use AppData/Local/Pong under home | Pass · home fallback |
| [A420](pong/test/org/comp2059/pong/history/DataFilesTest.java#L87 "macUsesApplicationSupportAndIgnoresWindowsEnvironment [1]") | `DataFiles.userDirectory` | Mac OS X, absolute home and absolute Windows cache path | Use Library/Application Support/Pong under home | Pass · Application Support |
| [A421](pong/test/org/comp2059/pong/history/DataFilesTest.java#L87 "macUsesApplicationSupportAndIgnoresWindowsEnvironment [2]") | `DataFiles.userDirectory` | macOS, absolute home and absolute Windows cache path | Use Library/Application Support/Pong under home | Pass · Application Support |
| [A422](pong/test/org/comp2059/pong/history/DataFilesTest.java#L96 "missingOrRelativeHomeCannotSilentlyUseTheWorkingDirectory [1]") | `DataFiles.userDirectory` | macOS and Windows 11, home=null, no local app data | `IllegalStateException` on both platforms | Pass · home rejected |
| [A423](pong/test/org/comp2059/pong/history/DataFilesTest.java#L96 "missingOrRelativeHomeCannotSilentlyUseTheWorkingDirectory [2]") | `DataFiles.userDirectory` | macOS and Windows 11, home=empty, no local app data | `IllegalStateException` on both platforms | Pass · home rejected |
| [A424](pong/test/org/comp2059/pong/history/DataFilesTest.java#L96 "missingOrRelativeHomeCannotSilentlyUseTheWorkingDirectory [3]") | `DataFiles.userDirectory` | macOS and Windows 11, home=relative-home, no local app data | `IllegalStateException` on both platforms | Pass · home rejected |
| [A425](pong/test/org/comp2059/pong/history/DataFilesTest.java#L103 "unsupportedPackagedPlatformsFailInsteadOfSelectingWindowsStorage [1]") | `DataFiles.userDirectory` | Linux, absolute home and local app data paths | `IllegalStateException` | Pass · OS rejected |
| [A426](pong/test/org/comp2059/pong/history/DataFilesTest.java#L103 "unsupportedPackagedPlatformsFailInsteadOfSelectingWindowsStorage [2]") | `DataFiles.userDirectory` | Darwin, absolute home and local app data paths | `IllegalStateException` | Pass · OS rejected |
| [A427](pong/test/org/comp2059/pong/history/DataFilesTest.java#L109 "developmentChoosesTheNearestEnclosingMavenProject") | `DataFiles.projectDirectory` | Search from nested/target/classes with a `pom.xml` at both root and nested levels | Select nested/data | Pass · nested/data |
| [A428](pong/test/org/comp2059/pong/history/DataFilesTest.java#L116 "repositoryRootCanLocateThePongModule") | `DataFiles.projectDirectory` | Start at repository/out/classes with repository/pong/`pom.xml` | Select repository/pong/data | Pass · repository/pong/data |
| [A429](pong/test/org/comp2059/pong/history/DataFilesTest.java#L123 "missingDevelopmentProjectHasAnExplicitFailure") | `DataFiles.projectDirectory` | Start at app/game.jar with no enclosing Maven project | `IllegalStateException` | Pass · missing root rejected |
| [A430](pong/test/org/comp2059/pong/history/DataFilesTest.java#L129 "savingCreatesUserStorageWithoutMigratingOrReplacingDevelopmentHistory") | `HistoryStore.save` | Save a development result, open fresh macOS user storage and save a second result there | User history starts empty and reloads the new ID; development bytes and original ID unchanged | Pass · stores isolated |

| `RankingsTest` | Method under test | Input | Expected result | Actual result |
| --- | --- | --- | --- | --- |
| [A431](pong/test/org/comp2059/pong/history/RankingsTest.java#L13 "groupsExcludeLossesLocalAndDifferentDifficultyOrItems") | `Rankings.select` | Easy win without items, Hard win, item-enabled win, loss and local win | Only the Easy win without items qualifies for that group; history retains all five | Pass · 1 ranked, 5 saved |
| [A432](pong/test/org/comp2059/pong/history/RankingsTest.java#L24 "marginThenTimeOrdersClassicAndEqualPerformanceSharesRank") | `Rankings.select` | Easy wins 11:5 in 10 ns, 11:1 in 40 and 30 ns; compare a second 11:1 in 30 ns | 11:1 in 30 ns first, then 11:1 in 40 ns, then 11:5; equal results compare as zero | Pass · 30 ns first |
| [A433](pong/test/org/comp2059/pong/history/RankingsTest.java#L35 "bossUsesCapturedLivesThenTime") | `Rankings.select` | Solo victories at 460 points: (lives, time) = (2,20), (2,10), (3,40) | Order: (3,40), (2,10), (2,20) | Pass · 3 lives first |

</details>

### Desktop and cross-platform checks

| Run | Procedure | Expected result | Actual result |
| --- | --- | --- | --- |
| A · Controlled JavaFX | Open all ten mode/item combinations. Change language, palette and controls. Exercise full screen, preview rotation and cues. | Correct views, persistent preferences and playable sound resources. | 240 states passed. Full screen returned to windowed mode, the preview rotated after 20 seconds and nine clips received playback requests. Playback requests do not assess sound quality. |
| A · Restart | Reopen production views after writing isolated fixtures. Try a duplicate ID. | Retain six results, names, preferences and file contents. | All six appeared, including quoted and Unicode names. The duplicate left the files unchanged. |
| B · Persistence | Save one result, quit and relaunch. Check settings and history. | No lost settings or duplicate records. | One record remained. Both files were byte-identical. Unchanged gameplay uses the [11 December observations](Plan/test-plan.md#p121-independent-windows-verification-11-december-2026). |
| C · Physical play | Extract the ZIP on a lab desktop. Run Classic and Boss with items off/on. Switch focus, complete games and restart. | Controls recover, play pauses, results survive restart and only eligible victories rank. | Zihui observed normal play, completion, rankings and restart. Maven was missing from PATH; calling portable Maven by its full path resolved this before compilation. |

## References

| Source | Application |
| --- | --- |
| 1. Gamma, E., Helm, R., Johnson, R. and Vlissides, J. (1994). [*Design Patterns: Elements of Reusable Object-Oriented Software*][patterns]. Addison-Wesley. | Roles and collaborations of the five patterns. |
| 2. Fowler, M. (2018). [*Refactoring: Improving the Design of Existing Code*][refactoring], 2nd ed. Addison-Wesley. | Extract Class, Extract Method and behaviour preservation. |
| 3. Ericson, C. (2005). [*Real-Time Collision Detection*, §§5.2–5.5][collision]. Morgan Kaufmann. | Geometry behind swept contact tests. |
| 4. Reynolds, C. W. (1999). [*Steering Behaviors for Autonomous Characters*][steering]. Game Developers Conference. | Pursuit and interception, not our difficulty parameters. |
| 5. Shafranovich, Y. (2005). [RFC 4180, section 2][csv]. | [`CsvRows`](pong/src/org/comp2059/pong/history/CsvRows.java) quotes fields and doubles embedded quotes. Our records use one physical line and exclude multiline names. |
| 6. Oracle. Java SE 26 API: [`Files.move`][java-files], [`FileChannel`][java-channel], [`Properties`][java-properties]. | Atomic replacement, file locking and preferences. |
| 7. OpenJFX. [JavaFX 26: `AudioClip`][audio]. | Short event sounds in [`SoundPlayer`](pong/src/org/comp2059/pong/fx/SoundPlayer.java). |
| 8. Oracle. [JDK 26 Packaging Tool User's Guide][packaging]. | Bundled runtime images. |
| 9. Microsoft, [*KNOWNFOLDERID*][windows-data]; Apple, [*File System Programming Guide*][mac-data]. | Per-user application data. |
| 10. JUnit Team. [*JUnit 5 User Guide*, 5.13.4][junit]. | Parameterised invocations and temporary directories. |
| 11. Parnas, D. L. (1972). [On the Criteria To Be Used in Decomposing Systems into Modules][parnas]. *Communications of the ACM*, 15(12), 1053–1058. | Hide mutable session state behind a small interface. |
| 12. Krasner, G. E. and Pope, S. T. (1988). [A Cookbook for Using the Model-View-Controller User Interface Paradigm in Smalltalk-80][mvc]. *Journal of Object-Oriented Programming*, 1(3), 26–49. | Division of responsibilities. Our JavaFX views read snapshots. |
| 13. Fowler, M. (2023). [Test Driven Development][tdd]. | Red, green and refactoring stages. |
| 14. W3C. [WCAG 2.2, §§1.4.3 and 1.4.11][wcag]. | Relative luminance and contrast targets for selected colours, not a full accessibility audit. |
| 15. Campbell, G. A. (2023). [*Cognitive Complexity*][sonar]. SonarSource. | Method complexity metric. Scores and thresholds come from the P07.5 scan. |

Online sources accessed 12–13 December 2026.

[patterns]: https://www.informit.com/store/design-patterns-elements-of-reusable-object-oriented-9780201633610
[refactoring]: https://martinfowler.com/books/refactoring.html
[collision]: https://realtimecollisiondetection.net/books/rtcd/toc/
[steering]: https://www.red3d.com/cwr/steer/gdc99/
[csv]: https://www.rfc-editor.org/rfc/rfc4180
[java-files]: https://docs.oracle.com/en/java/javase/26/docs/api/java.base/java/nio/file/Files.html#move(java.nio.file.Path,java.nio.file.Path,java.nio.file.CopyOption...)
[java-channel]: https://docs.oracle.com/en/java/javase/26/docs/api/java.base/java/nio/channels/FileChannel.html
[java-properties]: https://docs.oracle.com/en/java/javase/26/docs/api/java.base/java/util/Properties.html
[audio]: https://openjfx.io/javadoc/26/javafx.media/javafx/scene/media/AudioClip.html
[packaging]: https://docs.oracle.com/en/java/javase/26/jpackage/packaging-overview.html
[windows-data]: https://learn.microsoft.com/en-us/windows/win32/shell/knownfolderid#folderid_localappdata
[mac-data]: https://developer.apple.com/library/archive/documentation/FileManagement/Conceptual/FileSystemProgrammingGuide/AccessingFilesandDirectories/AccessingFilesandDirectories.html
[junit]: https://docs.junit.org/5.13.4/user-guide/
[parnas]: https://www.cs.lafayette.edu/~gexia/cs301/resources/parnas.html
[mvc]: https://files.ifi.uzh.ch/rerg/amadeus/teaching/courses/ase_fs10/KrasnerPope1988.pdf
[tdd]: https://martinfowler.com/bliki/TestDrivenDevelopment.html
[wcag]: https://www.w3.org/TR/WCAG22/
[sonar]: https://www.sonarsource.com/docs/CognitiveComplexity.pdf
