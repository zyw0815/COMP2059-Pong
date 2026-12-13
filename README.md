# AE2DMS-CW-20721596-20721430

[1. How we work](#1-how-we-work) · [2. Bug fixes](#2-bug-fixes) · [3. Refactoring](#3-refactoring) · [3.3 Design patterns](#33-design-patterns) · [4. Additions](#4-additions) · [5. Testing](#5-testing) · [6. References](#6-references)

Play Classic Pong head-to-head or team up in Breakout.

[Class diagram (PDF)](diagram/Pong-High-Level-Design.pdf) · [Javadocs](javadocs/index.html)

## 1. How we work

### 1.1 Who did what

| Contributor | Main work | Independent checks |
| --- | --- | --- |
| **Yiwei Zhang**<br>[scyyz45@nottingham.edu.cn](mailto:scyyz45@nottingham.edu.cn) | Session model, collisions, scoring, computer opponent, items, records, settings, integration and documentation | Repeated Zihui's JavaFX and Boss checks on macOS, including [four solo/cooperative configurations](Plan/test-plan.md#p111-macos-four-configuration-completion-repeat-reported-on-9-december). |
| **Zihui Zeng**<br>[scyzz22@nottingham.edu.cn](mailto:scyzz22@nottingham.edu.cn) | Maven setup, input and window fixes, JavaFX migration, navigation, Breakout, Boss encounters and three-environment test coordination | Reviewed the [five pattern changes](Plan/test-plan.md#p091-windows-verification-and-independent-review) that Yiwei integrated and repeated the page replacement and scoring checks on Windows. |

### 1.2 Planning the work

Our [milestones and issues](Plan/plan.md) set goals, checks, owners and reviewers. We branched from `develop` and committed tests, fixes and refactoring separately. We agreed [session interfaces](Plan/plan.md#m04-behaviour-preserving-refactoring-and-javafx-mvc) and [game rules](Plan/plan.md#p094-rules-and-delivery-agreed-on-7-december) before dependent work. In M05, computer/items came first, then Breakout/Boss, then records/UI, to avoid conflicting edits.

### 1.3 Review and merging

We reviewed each other's MRs and repeated affected checks on the other operating system. The [test plan](Plan/test-plan.md) records testers, systems and results. A [Fast-shot test](Plan/test-plan.md#p111-fast-budget-across-uncharged-returns-9-december-2026) showed that an uncharged return wrongly renewed the two-brick allowance. Zihui fixed it; Yiwei [repeated the four cases on macOS](Plan/test-plan.md#p111-macos-fast-boundary-follow-up-reported-on-9-december).

Reviewed work went into `develop` for CI. We merged accepted milestone versions into `main` and kept assessment branches. [ZIP checks](Plan/test-plan.md#p131-source-zip-verification-12-december-2026) on macOS, Windows and a lab desktop tested the game outside our own setups.

## 2. Bug fixes

The [right paddle was invisible](Plan/m01-baseline.md#observed-behaviour), but [key tests](Plan/test-plan.md#p054-evidence-review) showed it moved. The ball scored before contact, so we checked the paddle's position, not the drawing code.

Both computers passed [94 of 118 baseline checks](Plan/plan.md#m02-reproducible-build-and-legacy-tests). We reran failing cases after each fix and added tests. Once the expanded suite passed [all 143 checks](Plan/plan.md#m03-confirmed-legacy-defect-fixes), we [added regression testing to CI](Plan/plan.md#m04-behaviour-preserving-refactoring-and-javafx-mvc).

Older fixes are from M03; the Fast-shot bug is from P11.1.

| Bug and test input | Before | Cause and fix | Same input after repair |
| --- | --- | --- | --- |
| [TC-006.33](Plan/test-plan.md#wall-and-paddle-collisions) · (764,188), velocity (6,6) | Right paddle at x=790. Left scored on tick four. | `PongTable.resetPaddles` subtracted the inset, gap and paddle width. | Ball rebounded left at 0:0. Paddle visible at x=775 (TC-008.2). |
| [TC-005.20](Plan/test-plan.md#ball-movement-serve-direction-and-speed) · Serve inside x=3…787, y=3…416 | Centre (392,206) | `Ball` added the origin to each half-span. | Centre (395,209) |
| [TC-005.13](Plan/test-plan.md#ball-movement-serve-direction-and-speed) · x=100, velocity −7, limit 6 | x=93 | `Ball.speedLimitCheck` capped velocity in both directions. | x=94. Zero and exact limits still passed. |
| [TC-006.7](Plan/test-plan.md#wall-and-paddle-collisions) · Leave the wall from (100,7) at (3,4) | Overlap loop exceeded two seconds. | `Ball.advanceTick` limited the number of contact attempts and let a ball moving away from the wall escape the overlap. | Cleared the wall within two seconds, vertical speed +4. |
| [TC-006.34](Plan/test-plan.md#wall-and-paddle-collisions) · Radius-six ball passes the corner at (15,150).<br>Start: (22,149) → midpoint: (19,146) → unchecked end: (16,143). | Endpoints were 7.07 px from the corner, so endpoint checks missed the contact. No rebound; tick two: (10,137). | The midpoint was only **5.66 px** away, inside the radius. We checked the [swept path][collision] between ticks. | P06.5: (18,137). After speed tuning, M05: (19,134). Both 0:0. |
| [TC-007.9](Plan/test-plan.md#scoring-serve-timing-and-reset) · Left miss at (−4,70), moving right at +6 | 1:0 | `PongTable.scoreSequence` used the crossed line rather than the ball's direction. | 0:1, one replacement ball. |
| [TC-010.7](Plan/test-plan.md#keyboard-input-and-window-lifecycle) · Close during play on Windows | 46 callbacks in 500 ms | `PongTable.removeNotify` stopped the timer and cleared input. | Zero callbacks in 500 ms. Normal exit. |
| [TC-009.3](Plan/test-plan.md#keyboard-input-and-window-lifecycle) · Hold Q, tap X twice | First tap stopped movement. Second added a step. | `PongTable.keyPressed` ignored unrelated keys. | Continuous movement on Windows and in the controlled macOS repeat. |
| [TC-004.15 and .17](Plan/test-plan.md#p068-regression-checks) · Oversized paddle; four-pixel paddle in six pixels | First moved from y=20 to 15. Second stuck at 21. | `Paddle.move` checked whether there was room to move before clamping the position. | First stayed at 20. Second reached 20 or 22. |
| [TC-018.12](Plan/test-plan.md#p111-fast-budget-across-uncharged-returns-9-december-2026) · After one brick, return from either cooperative paddle.<br>No fresh Fast charge: expect 20 points total. Fresh charge: expect 30. | Both paddles gave 30 points without a fresh charge, exceeding the two-brick limit. Fresh-charge controls gave the expected 30. | Every return renewed the allowance. Zihui changed [`BreakoutSession.chargeFlight`](pong/src/org/comp2059/pong/breakout/BreakoutSession.java) so only a fresh charge resets it. | No fresh charge: 20. Fresh charge: 30, with either paddle. Yiwei [repeated all four inputs on macOS](Plan/test-plan.md#p111-macos-fast-boundary-follow-up-reported-on-9-december). All 320 checks passed on each platform. |

## 3. Refactoring

The Swing code mixed rules, drawing and timers. We separated game state to add modes and test without a window.

### 3.1 Model refactoring

We used [Extract Class, Extract Method and Encapsulate Field][refactoring] to split the rules into smaller classes. [Information hiding][parnas] keeps each game's geometry and score separate.

| Original problem | Refactoring and reason | Cost or constraint | Verification |
| --- | --- | --- | --- |
| **Shared mutable state.** `Ball` and `Paddle` stored static edges. Resetting a smaller court changed the first ball's boundary checks without moving it. | We gave each [`GameSession`](pong/src/org/comp2059/pong/GameSession.java) its own immutable [`PlayfieldBounds`](pong/src/org/comp2059/pong/PlayfieldBounds.java). Only that game's ball and paddles use those bounds, so creating or resetting another game cannot change them. | We now have to pass the right bounds when constructing or resetting a game. Its ball and paddles must all use that same session. | [TC-015.1](Plan/test-plan.md#session-isolation): resetting a 400 × 200 court previously changed both checks from false to true at (395,209) in the 790 × 419 court. Both now remain false. |
| **Too many responsibilities.** `PongTable` painted the court, handled keys, ran timers, moved the ball and awarded points. Testing a rule also required a Swing component. | We moved rules and scores into `GameSession`. [`Ball.advanceTick`](pong/src/org/comp2059/pong/Ball.java) reports when the ball crosses a scoring line; the session updates the score; [`PongSessionController`](pong/src/org/comp2059/pong/control/PongSessionController.java) handles the next serve. The game receives movement actions instead of window callbacks. | There are more objects to connect. We must keep game-rule changes in the model and timing changes in the controller. | [`GameSessionTest`](pong/test/org/comp2059/pong/GameSessionTest.java) checks scoring, resets and isolation without a GUI. [`PongSessionCountdownTest`](pong/test/org/comp2059/pong/control/PongSessionCountdownTest.java) supplies time and checks pending serves separately. |
| **Overexposed geometry.** `Paddle extends Rectangle` exposed mutable fields and geometry operations unrelated to legal paddle movement. | We used composition and private coordinates in [`Paddle`](pong/src/org/comp2059/pong/Paddle.java). `move` keeps movement within the allowed bounds, and `getBounds` gives drawing code a copy of the rectangle. Other classes can read the geometry without changing the paddle's fields. | Callers now use methods to read the geometry. `setLocation` is still available for layout and controlled setup, but gameplay must use movement that stays within the bounds. | [`PaddleTest`](pong/test/org/comp2059/pong/PaddleTest.java): exact limits, outward movement at an edge, an oversized paddle and a short court with room for one-pixel movement. |
| **Long, branch-heavy methods.** [Cognitive complexity][sonar] was 20 for `Ball.advanceTick` and 38 for `BallContact.sweptPaddle`, above the existing limit of 15. | We moved scoring decisions into smaller methods and put the swept collision calculations in [`BallContact.PaddleSweep`](pong/src/org/comp2059/pong/BallContact.java). Those helpers return contact results; `Ball` still decides whether a collision happens before the ball crosses the scoring line. | This adds helper methods and a geometry type. Lowering the metric is not enough: ties must choose the same contact, overlaps must still be cleared, and the ball must not use more than one tick's allowed movement. | The [P07.5 follow-up scan](Plan/test-plan.md#p075-cleanup-and-static-analysis-checks) found no method above 15 without raising the threshold. [Collision regressions](Plan/test-plan.md#wall-and-paddle-collisions) retain a valid save at a simultaneous scoring-line crossing. |
| **Global component lookup.** `ScorePanel.updateScore` read scores through `GameFrame`, and static labels could be replaced by another window. | We draw a snapshot (a read-only copy of game state) from the game being shown. [`PongGameFlow`](pong/src/org/comp2059/pong/control/PongGameFlow.java) closes its old controller before replacing it, so a new page does not change a global “current game”. | Each page must know which resources it owns, and repeated close calls must be safe. When replacing a page, we must remove its input handlers and listeners as well as stop its animation. | [`PongGameFlowTest`](pong/test/org/comp2059/pong/control/PongGameFlowTest.java): retired subscriptions receive no updates, old input is rejected, a pending serve is cancelled and repeated close is safe. |

We treated continuous paddle movement as a rule change, not refactoring. [Six pulse schedules](Plan/test-plan.md#continuous-javafx-paddle-input) each moved the paddle 120 pixels in 200 ms.

### 3.2 JavaFX and MVC

Yiwei separated the rules; Zihui connected JavaFX to the same model. We [compared both UIs before removing Swing](Plan/test-plan.md#p075-swing-retirement-and-coverage-migration). [MVC][mvc] separates rules, input and drawing and is counted separately from the five OO patterns.

| Layer | Classes and data flow | Why this boundary matters |
| --- | --- | --- |
| **Model** | `GameSession`, [`MatchScore`](pong/src/org/comp2059/pong/MatchScore.java) and [`BreakoutSession`](pong/src/org/comp2059/pong/breakout/BreakoutSession.java) hold positions, scores and completion rules. They expose snapshots rather than JavaFX components. | The same rules can run in a desktop game or a controlled test. Resetting or repainting a page does not decide who scores. For moving-paddle hits, the shared rule adds 25% of actual paddle velocity to the ball's vertical component. It limits the rebound angle to 65° from horizontal before reapplying any shot-speed multiplier. We used a simple rule rather than a full physics model. |
| **Controller** | [`FxPongController`](pong/src/org/comp2059/pong/fx/FxPongController.java) translates scene input and [`AnimationTimer`][fx-timer] pulses into `PongSessionController` actions. [`BreakoutController`](pong/src/org/comp2059/pong/breakout/BreakoutController.java) coordinates the challenge session. | [Bounded time steps][timestep] stop a stalled frame from starting a long catch-up loop. Classic uses 10 ms ball ticks, with at most five catch-up ticks and 50 ms of input; the challenge caps elapsed movement at 50 ms. We chose these limits for this game. Passing a [monotonic clock][java-clock] into the controller lets tests supply times instead of waiting in real time. |
| **View** | [`PongView`](pong/src/org/comp2059/pong/fx/PongView.java) and [`BreakoutPage`](pong/src/org/comp2059/pong/fx/BreakoutPage.java) draw snapshots using [`Canvas`][fx-canvas] and [`GraphicsContext`][fx-graphics]. [`LogicalViewport`](pong/src/org/comp2059/pong/fx/LogicalViewport.java) uses [node transforms][fx-node] to scale a fixed logical court uniformly. | Resizing changes how the court looks, not its collision coordinates. Drawing the same snapshot twice cannot award another point. Each concrete page owns its scene handlers and animation resources and must release them when it closes. |

At [11:10](Plan/test-plan.md#p094-scoring-countdown-and-ball-feel-checks), `MatchScore` keeps play going because a two-point lead is needed. If play continues, the controller serves after three seconds have passed and SCORE has closed. The view only shows the scores.

### 3.3 Design patterns

These [five patterns][patterns] separate collision checks, notifications, input, page creation and page opening/closing, so we can change each part separately.

| Pattern | Why this pattern fits | Actual participants and collaboration | Trade-off and verification |
| --- | --- | --- | --- |
| <a id="331-strategy"></a>**3.3.1 Strategy** | A wall hit and a paddle hit need different geometry calculations. We needed both to return contact times that the ball could compare. These calculations depend on the obstacle, not the score or the game lifecycle. | [`WallContactQuery`](pong/src/org/comp2059/pong/WallContactQuery.java) and [`PaddleContactQuery`](pong/src/org/comp2059/pong/PaddleContactQuery.java) both implement [`ContactQuery.find`](pong/src/org/comp2059/pong/ContactQuery.java). `Ball.advanceTick` asks them for possible contacts, then decides the contact order and whether a collision takes priority over scoring. | This creates three query objects on each moving tick. [`ContactQueryTest`](pong/test/org/comp2059/pong/ContactQueryTest.java) checks times, overlap and corners; [TC-017.1](Plan/test-plan.md#p091-pattern-refactoring-checks) also compares the collision results with the earlier implementation. |
| <a id="332-observer"></a>**3.3.2 Observer** | `GameSession` should be able to report score changes and completed rallies without calling a particular view class. We kept these as separate events because Reset changes the score but does not finish a rally. | We wrote the code in `GameSession` that adds observers, removes them and calls them. [`ScoreObserver`](pong/src/org/comp2059/pong/ScoreObserver.java) receives the current scores when added and when scores change. [`RoundObserver`](pong/src/org/comp2059/pong/RoundObserver.java) receives completed rallies. Live scores come from snapshots. Our `RoundObserver` callbacks show SCORE and record completed games. `GamePage.release` removes its recording observer. | Subscribers must be removed when their page closes. [`ScoreObserverTest`](pong/test/org/comp2059/pong/ScoreObserverTest.java) and [`RallyObserverTest`](pong/test/org/comp2059/pong/RallyObserverTest.java) check duplicate registration, reset, removal during a callback, later removal and one completion per rally. |
| <a id="333-adapter"></a>**3.3.3 Adapter** | The model needs paddle actions, not JavaFX events. Changing a key mapping should not change how a paddle moves. | [`FxInputAdapter`](pong/src/org/comp2059/pong/fx/FxInputAdapter.java) turns `KeyEvent` presses and releases into [`PaddleInput`](pong/src/org/comp2059/pong/control/PaddleInput.java) actions. Losing focus or closing the adapter clears held actions through that same input interface. | The adapter must also decide which events to consume and clear held input when needed. [`FxInputAdapterTest`](pong/test/org/comp2059/pong/fx/FxInputAdapterTest.java) checks remapping, unrelated keys, simultaneous actions, focus loss and ignored events after close. |
| <a id="334-factory-method"></a>**3.3.4 Factory Method** | Different screens need different page classes and constructor arguments. We used creator subclasses so page creation can change without rewriting the steps for replacing a page. | In [`FxPongApplication`](pong/src/org/comp2059/pong/fx/FxPongApplication.java), `ScreenCreator.show` closes the old page and calls `createPage(Stage)`. `GameScreenCreator` and `NavigationScreenCreator` override it to return [`GamePage`](pong/src/org/comp2059/pong/fx/GamePage.java) and [`NavigationPage`](pong/src/org/comp2059/pong/fx/NavigationPage.java). | This adds a creator for each destination. [P09.1](Plan/test-plan.md#p091-macos-refactoring-checks) checked that the creators returned the right pages and passed 30 page-replacement cycles. [P09.2](Plan/test-plan.md#p092-verification-records) checked the later MAIN navigation. |
| <a id="335-template-method"></a>**3.3.5 Template Method** | Pages bind their controls and release resources differently, but need the same open/close order. Factory Method chooses the page; Template Method keeps these shared steps in one place. | Final [`FxPage.show`](pong/src/org/comp2059/pong/fx/FxPage.java) and `close` keep that order fixed. Concrete pages supply `bind` and `release`. A page can only be shown once and cannot reopen after closing; release runs once. | We must create a new page rather than reuse a closed one, and each subclass must still release its own resources. The [recording-page check](Plan/test-plan.md#p091-macos-refactoring-checks) checked binding order, rejected reuse and one release after repeated close (TC-017.5). |

### 3.4 Behaviour-preservation checks

[132 existing and 23 new tests passed](Plan/test-plan.md#p091-macos-refactoring-checks) after the pattern changes. We reran 30,000 starting states for two ticks each. All 60,000 tick results matched the old version's ball position, velocity and scoring line. Zihui [reviewed the five patterns and checked Windows](Plan/test-plan.md#p091-windows-verification-and-independent-review); Yiwei recorded the macOS comparison and page-cleanup checks.

## 4. Additions

Classic still supports local two-player games without power-ups. Automated results use the [12 December M05 runs](#53-environment-and-results); earlier desktop and controlled-input checks keep their original dates.

| Addition | Why we added it | Implementation and design choices | Verification and recorded result |
| --- | --- | --- | --- |
| <a id="41-computer-opponent"></a>**4.1 Computer opponent** | Make Classic playable without a second person. Hard should predict shots better, not move faster or read a changed ball direction immediately. | [`ComputerOpponent`](pong/src/org/comp2059/pong/control/ComputerOpponent.java) chooses paddle actions from delayed observations. Both levels have a 110 ms delay and 600 px/s limit. Easy follows the last observed ball height; Hard predicts where the ball will arrive after wall reflections. Its 10% chance of misjudgement is sampled once per approach, so its deliberate aiming error stays the same during that approach. [Reynolds][steering] describes interception; we chose the reflection calculation and tuning for this game. [`PickupSteering`](pong/src/org/comp2059/pong/control/PickupSteering.java) only sends the paddle towards a useful item when it still has time to return and defend. | [`ComputerOpponentTest`](pong/test/org/comp2059/pong/control/ComputerOpponentTest.java) passed delayed-decision, prediction, seeded-error, speed/bounds and separate-input checks. The paddle did not move before the observation deadline and its chosen error stayed fixed within a flight. [`PickupSteeringTest`](pong/test/org/comp2059/pong/control/PickupSteeringTest.java) passed reachable-pickup and urgent-return cases, including rejecting a detour that would concede the ball. |
| <a id="42-same-side-cooperation"></a>**4.2 Same-side cooperation** | Give two local players a shared goal. The front paddle can intercept the ball while the rear paddle defends, but a good rear return should not be blocked by the teammate in front. | [`BreakoutController`](pong/src/org/comp2059/pong/breakout/BreakoutController.java) handles rear Q/A and forward ↑/↓ separately. [`BreakoutSession`](pong/src/org/comp2059/pong/breakout/BreakoutSession.java) places both paddles on the left. A rear return moving right passes through the forward paddle. Three lives are shared; a miss or projectile hit costs one. We clear hazards before the next serve so simultaneous hits cannot take several lives. | [`cooperativeMovement`](pong/test/org/comp2059/pong/breakout/BreakoutSessionTest.java#L39) passed opposite-direction movement and boundary checks. [`rightReturnPassesFront`](pong/test/org/comp2059/pong/breakout/BreakoutSessionTest.java#L525) preserved an outgoing shot and all three lives. In [`hazards`](pong/test/org/comp2059/pong/breakout/BreakoutSessionTest.java#L192), two projectiles hitting either paddle reduced lives from three to two, then both hazards were cleared. |
| <a id="43-power-ups"></a>**4.3 Power-ups** | Change rallies without permanently changing the game. Paddle size and shot speed are stored separately, so a player can use Grow and Fast together instead of one pickup cancelling the other. | Shared [`PowerUpEffects`](pong/src/org/comp2059/pong/PowerUpEffects.java) stores size effects and one-hit charges for the paddle that collected the item. Grow/Shrink set length to 1.5×/0.5×; Fast/Slow apply 1.5×/0.5× speed on that paddle's next valid hit, not when the item is collected. Size effects and unused charges expire after six active seconds. Repeated pickups restart the relevant timer rather than multiply the effect again. After a charged hit, the ball keeps its speed effect for at most six seconds of active play; pauses do not count. In Classic, the opponent's valid return ends the current effect before applying any new charge. Classic and the challenge reuse this code and clear their effects at reset or a new serve. | [`PowerUpEffectsTest`](pong/test/org/comp2059/pong/PowerUpEffectsTest.java) passed coexistence, ownership, non-stacking refresh and exact-deadline expiry checks. [`GameSessionPowerUpTest`](pong/test/org/comp2059/pong/GameSessionPowerUpTest.java) confirmed unchanged velocity on collection, one charge consumed only by its owner's valid hit, and cleanup after points, stop and reset. [Controller lifetime checks](pong/test/org/comp2059/pong/control/ComputerOpponentTest.java#L159) passed pause/resume and effect cleanup. |
| <a id="44-brick-challenge"></a>**4.4 Brick challenge** | Give players targets to clear while returning the ball. Gaps in the second formation make different shot angles useful, rather than repeating the same wall. Charged shots change which targets can be cleared, not just ball speed. | `BreakoutSession.formation` creates 24 bricks, then 22 with two gaps. `brickContact` gives ten points for each destroyed brick. Normal shots break one; Fast can break two per charge before rebounding; Slow rebounds without destroying a brick. Clearing a formation restores one life, capped at three, and clears temporary effects before the next serve. Only a new Fast charge resets this two-brick limit. | [`progression`](pong/test/org/comp2059/pong/breakout/BreakoutSessionTest.java#L80) passed both solo/cooperative transitions through the 22-brick shield to the exposed core. [`fastBudget`](pong/test/org/comp2059/pong/breakout/BreakoutSessionTest.java#L230) stopped at two destroyed bricks and 20 points; [`slowBrickContact`](pong/test/org/comp2059/pong/breakout/BreakoutSessionTest.java#L302) left the brick intact. [`fastReturnBudget`](pong/test/org/comp2059/pong/breakout/BreakoutSessionTest.java#L263) retained the limit across uncharged returns; [`phaseLifeReward`](pong/test/org/comp2059/pong/breakout/BreakoutSessionTest.java#L446) verified the life cap and no repeated reward. |
| <a id="45-three-phase-boss"></a>**4.5 Three-phase Boss** | Make the fight harder as players clear the shields. Players must return the ball while dodging a moving target's shots. Showing the attack lane before firing gives them time to react. | The Boss stays still behind its shield in phase one, moves and fires in phase two, then exposes a moving 20 HP core in phase three. `BreakoutSession.updateAttack` shows a red warning for one second, or 0.7 seconds in the final phase. In cooperation it targets the two paddles in turn. Normal/Slow/Fast core hits deal 1/1/2 damage; a win is recorded with the lives left before the final life reward. That reward cannot raise the life count in completion records or rankings. | [`shieldedBoss`](pong/test/org/comp2059/pong/breakout/BreakoutSessionTest.java#L102) retained all 20 HP before exposure. [`coreDamage`](pong/test/org/comp2059/pong/breakout/BreakoutSessionTest.java#L113) passed all three damage inputs. [`telegraph`](pong/test/org/comp2059/pong/breakout/BreakoutSessionTest.java#L168) preserved the warning through pause and fired only after the remaining delay. [`victory`](pong/test/org/comp2059/pong/breakout/BreakoutSessionTest.java#L125) passed terminal-state and retained-result checks. |

Yiwei's [9 December macOS automated-input run](Plan/test-plan.md#p111-macos-four-configuration-completion-repeat-reported-on-9-december) passed 96 assertions. It completed all four combinations of solo/cooperative play and items off/on with 460 points; item-enabled runs collected all four types. Zihui's [manual Windows checks](Plan/test-plan.md#p111-windows-physical-acceptance-9-december-2026) covered progression, victory, loss/Retry, items, both players' controls and pause/restart.

## 5. Testing

### 5.1 Testing strategy

Our [JUnit Jupiter 5.13.4][junit] unit tests check collisions and scoring; integration tests check rallies and saved data. The [test plan](Plan/test-plan.md) lists goals and environments.

| Test approach | Why we use it and its limits |
| --- | --- |
| **Repeatable test setup** | We control clocks and random seeds to repeat timing and AI checks. [`CollisionFixtures`](pong/test/org/comp2059/pong/CollisionFixtures.java) uses [reflection][java-field] to read private collision state without adding production getters. [Parameterized tests and temporary directories][junit] let us repeat checks with different inputs and keep test files separate. |
| **Collision timeout checks** | [`BallCollisionTerminationTest`](pong/test/org/comp2059/pong/BallCollisionTerminationTest.java) uses [`ProcessBuilder`][java-process-builder] to run collision checks in a separate Java process. Timing starts after its ready signal; the check fails if it does not finish within two seconds. A [`FutureTask`][java-future] limits startup waiting. [`Process`][java-process] cleanup forcibly stops any process still running, so an infinite loop cannot hang the suite. |
| **School GitLab CI** | The [custom configuration][gitlab-config] in `ci/maven-build.yml` uses [workflow rules][gitlab-workflow] to run on MRs targeting `develop` or `main` and on pushes to either branch. The `maven:3.9.16-eclipse-temurin-26` job prints its tool versions, then runs `mvn -B -Djava.awt.headless=true -DfailIfNoTests=true -f pong/pom.xml clean test`. A Maven failure or [no discovered tests][surefire] fails the job. We record [CI results](Plan/test-plan.md#p101-develop-ci-verification) separately from desktop checks, which are still needed to assess playability and sound. |

### 5.2 Test-driven development (TDD)

We used [TDD][tdd] for selected core rules. For example, our scoring test required play to continue at 11:10 because neither player leads by two points.

| Rule and evidence | Red | Green | Refactoring or regression |
| --- | --- | --- | --- |
| [P09.4 · 8 Dec](Plan/test-plan.md#p094-final-contract-verification) · [`MatchScoreTest`](pong/test/org/comp2059/pong/MatchScoreTest.java) | One of two checks failed. The game ended at 11:10. | Require a two-point lead. Both passed. | 157 passed. The current test also continues through 40:40 and rejects points after 42:40. |
| P09.4 · [`RallyObserverTest`](pong/test/org/comp2059/pong/RallyObserverTest.java) | The tests could not compile because methods for adding and removing observers were missing. JUnit did not run. | Notify observers with one `RoundResult` after each rally. All five observer checks passed. | We separated the snapshot code and all 169 tests still passed. |
| [P10.1 · 8 Dec](Plan/test-plan.md#p101-final-rule-development-checks) · effects and collection | The effect tests could not compile before the effect API was added. The session tests also failed to compile before the integration methods were added. | 13 effect checks passed, followed by 26 session checks. | Clean suites grew from 190 to 203 and then 229 passes. We tested the computer opponent and UI after implementing them. |
| [P12.1 · 11 Dec](Plan/test-plan.md#p121-macos-verification-11-december-2026) · save once | We reran the saved version with the tests added but before the fix: three of the four tests that could run failed their assertions. | The same four passed with atomic save and retry. | 411 passed. Rerunning the saved versions repeated the earlier failing and passing results. |

### 5.3 Environment and results

[M05 source ZIP, 12 December 2026](Plan/test-plan.md#p131-source-zip-verification-12-december-2026): no failures, errors or skips.

| Run | Executor | System and JDK | Clean suite | Exit codes: MAIN / title bar |
| --- | --- | --- | --- | --- |
| A | Yiwei Zhang | macOS 27.2.1 arm64, Oracle 26.0.2.1 | 433/433 | 0 / 0 |
| B | Zihui Zeng | Windows 11 x64, Temurin 26.0.2.1 | 433/433 | 0 / 0 |
| C | Zihui Zeng | Laboratory Windows 11 Education x64, Oracle 26.0.1 | 433/433 | 0 / 0 |

### 5.4 Automated test cases

Run A: 40 classes, 326 methods, 433 tests including parameterized cases. We used the [test plan’s TC IDs](Plan/test-plan.md); repeated IDs cover different checks or inputs for the same behaviour. Links open test methods.

<details>
<summary>5.4.1 Core: ball, contacts and paddles (125)</summary>

| Test class | Test-plan cases | Shared setup and notation |
| --- | --- | --- |
| [`BallMovementTest`](pong/test/org/comp2059/pong/BallMovementTest.java) | TC-005.2–TC-005.22 | Standalone radius-6 ball, starting at (100,100) except for centring checks. Velocity components are in pixels per tick. |
| [`BallRallySpeedTest`](pong/test/org/comp2059/pong/BallRallySpeedTest.java) | TC-012.4.10 | Ball from a 790×419 session. Speed is the magnitude in pixels per tick. |
| [`BallCollisionTest`](pong/test/org/comp2059/pong/BallCollisionTest.java) | TC-006.1–TC-006.6; TC-006.11–TC-006.13; TC-006.16–TC-006.24 | Radius 6; walls at y=3 and 416; 10×110 paddles at (5,150) and (775,150). Pairs give centre and velocity. |
| [`BallCollisionTerminationTest`](pong/test/org/comp2059/pong/BallCollisionTerminationTest.java) | TC-006.7–TC-006.10; TC-006.25 | Each radius-6 ball is checked in a separate Java process. After startup, the check must return a result and the process must exit normally within 2 s. Pairs give centre and velocity. |
| [`ContactQueryTest`](pong/test/org/comp2059/pong/ContactQueryTest.java) | TC-017.1 | Bounds x=3..787, y=3..416. Radius 6, one tick available unless stated. Paddles measure 10×110 at y=150. |
| [`GameSessionCollisionTest`](pong/test/org/comp2059/pong/GameSessionCollisionTest.java) | TC-006.14; TC-006.15; TC-006.26–TC-006.39 | 790×419 session. Paddles at (5,150) and (775,150) unless stated. Pairs give ball centre and incoming velocity. A rebound keeps the same ball and leaves the score at 0:0. |
| [`PaddleTest`](pong/test/org/comp2059/pong/PaddleTest.java) | TC-003; TC-004.1–TC-004.9; TC-004.14; TC-004.15; TC-004.17 | Unless stated, a 12×45 paddle starts at (40,100) in a field spanning y=20..300. Positive distances move down. |
| [`PaddleDeflectionTest`](pong/test/org/comp2059/pong/PaddleDeflectionTest.java) | TC-019.18 | Direct helper calls use (vx, vy, paddle velocity) in one common time unit; positive vertical values point down. Session comparisons use matched paddle positions and incoming (±3,1) px/tick after 10 ms of input. |

| `BallMovementTest` | Method under test | Input | Expected result | Actual result |
| --- | --- | --- | --- | --- |
| [TC-005.2](pong/test/org/comp2059/pong/BallMovementTest.java#L24 "movesDownRightAtSpeedLimit") | `Ball.advanceTick` | Velocity (6,6) | Initial direction (1,1); centre (106,106) after one tick | Pass · (106,106) |
| [TC-005.3](pong/test/org/comp2059/pong/BallMovementTest.java#L29 "movesUpRightAtSpeedLimit") | `Ball.advanceTick` | Velocity (6,-6) | Initial direction (1,-1); centre (106,94) after one tick | Pass · (106,94) |
| [TC-005.4](pong/test/org/comp2059/pong/BallMovementTest.java#L34 "movesDownLeftAtSpeedLimit") | `Ball.advanceTick` | Velocity (-6,6) | Initial direction (-1,1); centre (94,106) after one tick | Pass · (94,106) |
| [TC-005.5](pong/test/org/comp2059/pong/BallMovementTest.java#L39 "movesUpLeftAtSpeedLimit") | `Ball.advanceTick` | Velocity (-6,-6) | Initial direction (-1,-1); centre (94,94) after one tick | Pass · (94,94) |
| [TC-005.6](pong/test/org/comp2059/pong/BallMovementTest.java#L44 "keepsPositiveXAndNegativeYBelowSpeedLimit") | `Ball.advanceTick` | Velocity (4,-3) | Centre (104,97) after one tick | Pass · (104,97) |
| [TC-005.7](pong/test/org/comp2059/pong/BallMovementTest.java#L49 "keepsNegativeXAndPositiveYBelowSpeedLimit") | `Ball.advanceTick` | Velocity (-4,3) | Centre (96,103) after one tick | Pass · (96,103) |
| [TC-005.8](pong/test/org/comp2059/pong/BallMovementTest.java#L54 "keepsXUnchangedAtZeroHorizontalSpeed") | `Ball.advanceTick` | Velocity (0,-3) | Initial direction (0,-1); centre (100,97) after one tick | Pass · (100,97) |
| [TC-005.9](pong/test/org/comp2059/pong/BallMovementTest.java#L59 "keepsYUnchangedAtZeroVerticalSpeed") | `Ball.advanceTick` | Velocity (4,0) | Initial direction (1,0); centre (104,100) after one tick | Pass · (104,100) |
| [TC-005.10](pong/test/org/comp2059/pong/BallMovementTest.java#L64 "staysInPlaceAtZeroSpeed") | `Ball.advanceTick` | Velocity (0,0) | Initial direction (0,0); centre (100,100) after one tick | Pass · (100,100) |
| [TC-005.11](pong/test/org/comp2059/pong/BallMovementTest.java#L69 "clampsHorizontalSpeedJustAbovePositiveLimit") | `Ball.advanceTick` | Velocity (7,0) | Centre (106,100) after one tick | Pass · (106,100) |
| [TC-005.12](pong/test/org/comp2059/pong/BallMovementTest.java#L74 "clampsVerticalSpeedJustAbovePositiveLimit") | `Ball.advanceTick` | Velocity (0,7) | Centre (100,106) after one tick | Pass · (100,106) |
| [TC-005.13](pong/test/org/comp2059/pong/BallMovementTest.java#L79 "clampsHorizontalSpeedJustBeyondNegativeLimit") | `Ball.advanceTick` | Velocity (-7,0) | Centre (94,100) after one tick | Pass · (94,100) |
| [TC-005.14](pong/test/org/comp2059/pong/BallMovementTest.java#L84 "clampsVerticalSpeedJustBeyondNegativeLimit") | `Ball.advanceTick` | Velocity (0,-7) | Centre (100,94) after one tick | Pass · (100,94) |
| [TC-005.15](pong/test/org/comp2059/pong/BallMovementTest.java#L89 "clampsBothPositiveSpeedComponents") | `Ball.advanceTick` | Velocity (20,20) | Centre (106,106) after one tick | Pass · (106,106) |
| [TC-005.16](pong/test/org/comp2059/pong/BallMovementTest.java#L94 "clampsPositiveXAndNegativeY") | `Ball.advanceTick` | Velocity (20,-20) | Centre (106,94) after one tick | Pass · (106,94) |
| [TC-005.17](pong/test/org/comp2059/pong/BallMovementTest.java#L99 "clampsNegativeXAndPositiveY") | `Ball.advanceTick` | Velocity (-20,20) | Centre (94,106) after one tick | Pass · (94,106) |
| [TC-005.18](pong/test/org/comp2059/pong/BallMovementTest.java#L104 "clampsBothNegativeSpeedComponents") | `Ball.advanceTick` | Velocity (-20,-20) | Centre (94,94) after one tick | Pass · (94,94) |
| [TC-005.19](pong/test/org/comp2059/pong/BallMovementTest.java#L109 "centresServeBallInOddSizedField") | `Ball(PlayfieldBounds, int, int, int)` | Bounds x=0..201, y=0..161 | Centre (100,80) | Pass · (100,80) |
| [TC-005.20](pong/test/org/comp2059/pong/BallMovementTest.java#L114 "centresServeBallWithinInsetBounds") | `Ball(PlayfieldBounds, int, int, int)` | Bounds x=3..787, y=3..416 | Centre (395,209) | Pass · (395,209) |
| [TC-005.21](pong/test/org/comp2059/pong/BallMovementTest.java#L125 "samplesRandomizedServeDirectionsAndMagnitudes") | `Ball.randomizeStartDirection` | 128 randomised serves from (3,4) velocity | All four diagonal directions appear | Pass · all four diagonals |
| [TC-005.22](pong/test/org/comp2059/pong/BallMovementTest.java#L147 "checksSpeedBeforeAndAfterMovingOnServe") | `Ball.advanceTick` | Randomise (20,20) up to 64 times; sample both signs per axis | Each axis moves at most 6 px per tick | Pass · steps (6,−6), (−6,6) |

| `BallRallySpeedTest` | Method under test | Input | Expected result | Actual result |
| --- | --- | --- | --- | --- |
| [TC-012.4.10](pong/test/org/comp2059/pong/BallRallySpeedTest.java#L12 "serveUsesTheSlowerCandidateSpeed") | `GameSession.reset` | Reset a new session | Serve speed √18 px/tick; its px/s equivalent is below 600 | Pass · √18 |
| [TC-012.4.10](pong/test/org/comp2059/pong/BallRallySpeedTest.java#L19 "validPaddleReboundAddsOneSmallIncrement") | `Ball.advanceTick` | Left hit at (20,200), velocity (-3,0) | Travels right at speed 3.3 | Pass · 3.3 right |
| [TC-012.4.10](pong/test/org/comp2059/pong/BallRallySpeedTest.java#L29 "wallReboundDoesNotChangeSpeed") | `Ball.advanceTick` | At (395,8), velocity (0,-3) | Travels down at speed 3 | Pass · 3 down |
| [TC-012.4.10](pong/test/org/comp2059/pong/BallRallySpeedTest.java#L39 "cornerReboundDoesNotLoseMagnitudeThroughComponentClipping") | `Ball.advanceTick` | At (21,146), velocity (-6,6); left corner | Travels right at speed 7.8 | Pass · 7.8 right |
| [TC-012.4.10](pong/test/org/comp2059/pong/BallRallySpeedTest.java#L50 "repeatedPaddleHitsCannotExceedTheTotalSpeedCap") | `Ball.advanceTick` | 100 left hits, each at (20,200) with (-8,0) | Speed 7.8 after each hit | Pass · 7.8 after every hit |
| [TC-012.4.10](pong/test/org/comp2059/pong/BallRallySpeedTest.java#L61 "separatingPaddleContactDoesNotAccelerate") | `Ball.advanceTick` | At (20,200), velocity (3,0); leaving left paddle | Speed stays at 3 | Pass · 3 throughout |
| [TC-012.4.10](pong/test/org/comp2059/pong/BallRallySpeedTest.java#L70 "replacementServeRestoresInitialSpeed") | `GameSession.advanceTick` | Hit left paddle at (-6,0), then miss on right | Speed rises above √18, then returns to √18 | Pass · back to √18 |
| [TC-012.4.10](pong/test/org/comp2059/pong/BallRallySpeedTest.java#L81 "totalSpeedLimitPreservesVelocityDirection") | `Ball.advanceTick` | At (395,209), velocity (20,-20) | Speed 7.8; equal and opposite components, up-right | Pass · 7.8 up-right |

| `BallCollisionTest` | Method under test | Input | Expected result | Actual result |
| --- | --- | --- | --- | --- |
| [TC-006.1](pong/test/org/comp2059/pong/BallCollisionTest.java#L16 "leavesBallUnchangedBeforeTopWall") | `Ball.collidesWithBoundaryHorizontal` | (100,10), (3,-4) | No contact; centre and velocity unchanged | Pass · no contact |
| [TC-006.2](pong/test/org/comp2059/pong/BallCollisionTest.java#L22 "leavesBallUnchangedBeforeBottomWall") | `Ball.collidesWithBoundaryHorizontal` | (100,409), (3,4) | No contact; centre and velocity unchanged | Pass · no contact |
| [TC-006.3](pong/test/org/comp2059/pong/BallCollisionTest.java#L28 "reflectsAtTopWall") | `Ball.advanceTick` | (100,9), (3,-4) | Clears wall with velocity (3,4) | Pass · (3,4) |
| [TC-006.4](pong/test/org/comp2059/pong/BallCollisionTest.java#L34 "reflectsAtBottomWall") | `Ball.advanceTick` | (100,410), (3,4) | Clears wall with velocity (3,-4) | Pass · (3,−4) |
| [TC-006.5](pong/test/org/comp2059/pong/BallCollisionTest.java#L40 "resolvesTopWallOverlapOnce") | `Ball.advanceTick` | (100,7), (3,-4); two ticks | Clears wall on first tick; keeps (3,4) on second | Pass · (3,4) retained |
| [TC-006.6](pong/test/org/comp2059/pong/BallCollisionTest.java#L46 "resolvesBottomWallOverlapOnce") | `Ball.advanceTick` | (100,412), (3,4); two ticks | Clears wall on first tick; keeps (3,-4) on second | Pass · (3,−4) retained |
| [TC-006.11](pong/test/org/comp2059/pong/BallCollisionTest.java#L52 "reflectsFromLeftPaddleFront") | `Ball.advanceTick` | Left paddle, (20,200), (-6,2) | Clears paddle with velocity (6,2) | Pass · (6,2) |
| [TC-006.12](pong/test/org/comp2059/pong/BallCollisionTest.java#L59 "reflectsFromRightPaddleFront") | `Ball.advanceTick` | Right paddle, (770,200), (6,-2) | Clears paddle with velocity (-6,-2) | Pass · (−6,−2) |
| [TC-006.13](pong/test/org/comp2059/pong/BallCollisionTest.java#L66 "leavesBallUnchangedBeforePaddle") | `Ball.collidesWithPaddle` | Left paddle, (22,200), (-6,0) | No contact; centre and velocity unchanged | Pass · no contact |
| [TC-006.16](pong/test/org/comp2059/pong/BallCollisionTest.java#L72 "clearsTopOfPaddle") | `Ball.collidesWithPaddle` | Left paddle, (20,143), (-6,0) | No contact; centre and velocity unchanged | Pass · no contact |
| [TC-006.17](pong/test/org/comp2059/pong/BallCollisionTest.java#L78 "clearsBottomOfPaddle") | `Ball.collidesWithPaddle` | Left paddle, (20,267), (-6,0) | No contact; centre and velocity unchanged | Pass · no contact |
| [TC-006.18](pong/test/org/comp2059/pong/BallCollisionTest.java#L84 "observesTopFaceContact") | `Ball.advanceTick` | Left paddle, (10,145), (0,4) | Starts in contact; clears short face in one tick | Pass · (10,140) |
| [TC-006.19](pong/test/org/comp2059/pong/BallCollisionTest.java#L90 "observesBottomFaceContact") | `Ball.advanceTick` | Left paddle, (10,265), (0,-4) | Starts in contact; clears short face in one tick | Pass · (10,269) |
| [TC-006.20](pong/test/org/comp2059/pong/BallCollisionTest.java#L96 "detectsTruePaddleCornerContact") | `Ball.advanceTick` | Left corner, (19,146), (-3,4) | Overlap detected and cleared in one tick | Pass · (23,142) |
| [TC-006.21](pong/test/org/comp2059/pong/BallCollisionTest.java#L109 "avoidsFalseCornerRebound") | `Ball.collidesWithPaddle` | Left paddle, (20,145), (-4,-4) | No contact; centre and velocity unchanged | Pass · corner clear |
| [TC-006.22](pong/test/org/comp2059/pong/BallCollisionTest.java#L115 "preservesMotionAwayFromLeftPaddle") | `Ball.advanceTick` | Left paddle, (20,200), (6,0) | Moves right; clear on court side by tick 2 | Pass · right by tick 2 |
| [TC-006.23](pong/test/org/comp2059/pong/BallCollisionTest.java#L121 "preservesMotionAwayFromRightPaddle") | `Ball.advanceTick` | Right paddle, (770,200), (-6,0) | Moves left; clear on court side by tick 2 | Pass · left by tick 2 |
| [TC-006.24](pong/test/org/comp2059/pong/BallCollisionTest.java#L127 "clearsDeepOverlapAcrossBoundedTicks") | `Ball.advanceTick` | Inside left paddle, (10,200), (-3,1) | Clear at x≥21 within 8 ticks; next tick continues right at same velocity | Pass · 11 px horizontal separation |

| `BallCollisionTerminationTest` | Method under test | Input | Expected result | Actual result |
| --- | --- | --- | --- | --- |
| [TC-006.7](pong/test/org/comp2059/pong/BallCollisionTerminationTest.java#L26 "doesNotStallWhenLeavingTopWall") | `Ball.advanceTick` | (100,7), (3,4); top wall | Returns moving down, clear of wall | Pass · (102,11) |
| [TC-006.8](pong/test/org/comp2059/pong/BallCollisionTerminationTest.java#L35 "doesNotStallWhenLeavingBottomWall") | `Ball.advanceTick` | (100,412), (3,-4); bottom wall | Returns moving up, clear of wall | Pass · (102,407) |
| [TC-006.9](pong/test/org/comp2059/pong/BallCollisionTerminationTest.java#L44 "doesNotStallWithZeroVerticalSpeed") | `Ball.advanceTick` | (100,7), (3,0); top wall overlap | Returns within 2 s | Pass · (102,9) |
| [TC-006.10](pong/test/org/comp2059/pong/BallCollisionTerminationTest.java#L50 "doesNotStallBetweenWalls") | `Ball.advanceTick` | (100,6), (3,4); walls at y=0 and 12 | Returns within 2 s | Pass · (100,6) |
| [TC-006.25](pong/test/org/comp2059/pong/BallCollisionTerminationTest.java#L56 "doesNotStallOnStationaryPaddleOverlap") | `Ball.advanceTick` | (20,200), (0,0); left paddle overlap | Returns within 2 s | Pass · (21,200) |

| `ContactQueryTest` | Method under test | Input | Expected result | Actual result |
| --- | --- | --- | --- | --- |
| [TC-017.1](pong/test/org/comp2059/pong/ContactQueryTest.java#L15 "queriesWallPlane [1]") | `WallContactQuery.find` | At (100,10), velocity (0,-6) | Contact at 1/6 tick, normal (0,1), depth 0 | Pass · 1/6, ny=+1 |
| [TC-017.1](pong/test/org/comp2059/pong/ContactQueryTest.java#L15 "queriesWallPlane [2]") | `WallContactQuery.find` | At (100,409), velocity (0,6) | Contact at 1/6 tick, normal (0,-1), depth 0 | Pass · 1/6, ny=−1 |
| [TC-017.1](pong/test/org/comp2059/pong/ContactQueryTest.java#L27 "queriesInitialWallOverlap [1]") | `WallContactQuery.find` | Stationary at (100,5) | Contact at time 0, depth 4, vertical normal 1 | Pass · depth 4 |
| [TC-017.1](pong/test/org/comp2059/pong/ContactQueryTest.java#L27 "queriesInitialWallOverlap [2]") | `WallContactQuery.find` | Stationary at (100,415) | Contact at time 0, depth 5, vertical normal -1 | Pass · depth 5 |
| [TC-017.1](pong/test/org/comp2059/pong/ContactQueryTest.java#L37 "rejectsWallOutsideRemainingTime") | `WallContactQuery.find` | y=10, vy=-6 for 0.1 tick; then stationary at y=200 | Neither query returns a hit | Pass · two misses |
| [TC-017.1](pong/test/org/comp2059/pong/ContactQueryTest.java#L45 "queriesPaddleFrontFace [1]") | `PaddleContactQuery.find` | Paddle x=5; ball (22,200), velocity (-6,0) | Contact at 1/6 tick, normal (1,0); paddle stays at x=5 | Pass · 1/6, nx=1 |
| [TC-017.1](pong/test/org/comp2059/pong/ContactQueryTest.java#L45 "queriesPaddleFrontFace [2]") | `PaddleContactQuery.find` | Paddle x=775; ball (768,200), velocity (6,0) | Contact at 1/6 tick, normal (-1,0); paddle stays at x=775 | Pass · 1/6, nx=−1 |
| [TC-017.1](pong/test/org/comp2059/pong/ContactQueryTest.java#L57 "delegatesCornerGeometryWithoutChangingIt") | `PaddleContactQuery.find` | Paddle x=5; ball (22,144), velocity (-6,6) | Time, normal and depth match `BallContact.sweptPaddle` | Pass · same geometry |
| [TC-017.1](pong/test/org/comp2059/pong/ContactQueryTest.java#L71 "overlapPrecedesSweepAndEmptyPaddlesDoNotContact") | `PaddleContactQuery.find` | Paddle x=5; ball (18,200), velocity (6,0); then empty paddle at origin | Initial contact at time 0, depth 3; empty paddle returns no hit | Pass · depth 3; then miss |

| `GameSessionCollisionTest` | Method under test | Input | Expected result | Actual result |
| --- | --- | --- | --- | --- |
| [TC-006.14](pong/test/org/comp2059/pong/GameSessionCollisionTest.java#L21 "reboundsOnceAtLeftFace") | `GameSession.advanceTick` | (21,200), (-6,2) | Clear and moving right by tick 2; still moving right on tick 3 | Pass · tick 2: (33,204) |
| [TC-006.15](pong/test/org/comp2059/pong/GameSessionCollisionTest.java#L27 "reboundsOnceAtRightFace") | `GameSession.advanceTick` | (769,200), (6,-2) | Clear and moving left by tick 2; still moving left on tick 3 | Pass · tick 2: (756,195) |
| [TC-006.26](pong/test/org/comp2059/pong/GameSessionCollisionTest.java#L33 "recordsDisplacementAfterWallRebound") | `GameSession.advanceTick` | (100,9), (3,-4) | Clears top wall moving down | Pass · (103,13) |
| [TC-006.27](pong/test/org/comp2059/pong/GameSessionCollisionTest.java#L44 "recordsDisplacementAfterPaddleRebound") | `GameSession.advanceTick` | (20,200), (-6,2) | Clears left paddle moving right | Pass · (26,201) |
| [TC-006.28](pong/test/org/comp2059/pong/GameSessionCollisionTest.java#L55 "resolvesTopWallAndLeftPaddleContact") | `GameSession.advanceTick` | (20,8), (-3,-4); left paddle (5,3) | Clears both surfaces moving down-right in one tick | Pass · (23,11) |
| [TC-006.29](pong/test/org/comp2059/pong/GameSessionCollisionTest.java#L65 "resolvesBottomWallAndRightPaddleContact") | `GameSession.advanceTick` | (770,411), (3,4); right paddle (775,306) | Clears both surfaces moving up-left in one tick | Pass · (766,407) |
| [TC-006.30](pong/test/org/comp2059/pong/GameSessionCollisionTest.java#L75 "leftPaddleHitDoesNotScore") | `GameSession.advanceTick` | (8,200), (-6,0); left paddle (5,154) | Rebounds right despite scoring-line overlap | Pass · (14,200) |
| [TC-006.31](pong/test/org/comp2059/pong/GameSessionCollisionTest.java#L84 "rightPaddleHitClearingLineDoesNotScore") | `GameSession.advanceTick` | (786,200), (6,0); right paddle (790,154) | Rebounds left despite scoring-line overlap | Pass · (779,200) |
| [TC-006.32](pong/test/org/comp2059/pong/GameSessionCollisionTest.java#L93 "rightPaddleHitNearScoringLineDoesNotScore") | `GameSession.advanceTick` | (788,200), (6,0); right paddle (790,154) | Rebounds left despite scoring-line overlap | Pass · (781,200) |
| [TC-006.33](pong/test/org/comp2059/pong/GameSessionCollisionTest.java#L102 "alignedBallCanReachDefaultRightPaddle") | `GameSession.advanceTick` | (764,188), (6,6); default paddles | Rebounds left within 4 ticks | Pass · (768,193) |
| [TC-006.34](pong/test/org/comp2059/pong/GameSessionCollisionTest.java#L111 "detectsCornerCrossingWithinSpeedLimit") | `GameSession.advanceTick` | (22,149), (-6,-6); two ticks | Nonzero velocity along or away from corner; centre on court side within rounding tolerance | Pass · (19,134) |
| [TC-006.35](pong/test/org/comp2059/pong/GameSessionCollisionTest.java#L141 "overspeedBallReboundsBeforeScoring") | `GameSession.advanceTick` | (30,200), (-40,0) | Rebounds right within 12 ticks | Pass · (27,200) |
| [TC-006.36](pong/test/org/comp2059/pong/GameSessionCollisionTest.java#L147 "resolvesTopContactReachedDuringTick") | `GameSession.advanceTick` | (100,13), (3,-6) | Clear of wall and moving down by tick 2 | Pass · (106,17) |
| [TC-006.37](pong/test/org/comp2059/pong/GameSessionCollisionTest.java#L153 "resolvesBottomContactReachedDuringTick") | `GameSession.advanceTick` | (100,406), (3,6) | Clear of wall and moving up by tick 2 | Pass · (106,402) |
| [TC-006.38](pong/test/org/comp2059/pong/GameSessionCollisionTest.java#L164 "awardsOnePointWhenWallReboundReachesScoringLine [1]") | `GameSession.advanceTick` | (10,9), (-6,-6); three ticks | At line on tick 1; one replacement and 0:1 on tick 2; unchanged on tick 3 | Pass · tick 2: 0:1 |
| [TC-006.38](pong/test/org/comp2059/pong/GameSessionCollisionTest.java#L164 "awardsOnePointWhenWallReboundReachesScoringLine [2]") | `GameSession.advanceTick` | (780,9), (6,-6); three ticks | At line on tick 1; one replacement and 1:0 on tick 2; unchanged on tick 3 | Pass · tick 2: 1:0 |
| [TC-006.38](pong/test/org/comp2059/pong/GameSessionCollisionTest.java#L164 "awardsOnePointWhenWallReboundReachesScoringLine [3]") | `GameSession.advanceTick` | (10,410), (-6,6); three ticks | At line on tick 1; one replacement and 0:1 on tick 2; unchanged on tick 3 | Pass · tick 2: 0:1 |
| [TC-006.38](pong/test/org/comp2059/pong/GameSessionCollisionTest.java#L164 "awardsOnePointWhenWallReboundReachesScoringLine [4]") | `GameSession.advanceTick` | (780,410), (6,6); three ticks | At line on tick 1; one replacement and 1:0 on tick 2; unchanged on tick 3 | Pass · tick 2: 1:0 |
| [TC-006.39](pong/test/org/comp2059/pong/GameSessionCollisionTest.java#L199 "continuesAfterWallAndPaddleCornerContact") | `GameSession.advanceTick` | (19,9), (-6,-6); left paddle (5,11) | Six ticks within 2 s; still moving clear of paddle on tick 6 | Pass · (47,25) |

| `PaddleTest` | Method under test | Input | Expected result | Actual result |
| --- | --- | --- | --- | --- |
| [TC-003](pong/test/org/comp2059/pong/PaddleTest.java#L19 "constructorSetsPositionAndSize") | `Paddle(int, int, int, int)` | Width 12, height 45, x=20, y=30 | Bounds (20,30,12,45) | Pass · (20,30,12,45) |
| [TC-004.1](pong/test/org/comp2059/pong/PaddleTest.java#L25 "movesByRequestedDistanceWithinBounds") | `Paddle.move` | Move +15 | Bounds (40,115,12,45) | Pass · y=115 |
| [TC-004.2](pong/test/org/comp2059/pong/PaddleTest.java#L32 "clampsTopEdgeAtUpperBoundary") | `Paddle.move` | Move -100 | Top y=20 | Pass · y=20 |
| [TC-004.3](pong/test/org/comp2059/pong/PaddleTest.java#L39 "clampsBottomEdgeAtLowerBoundary") | `Paddle.move` | Move +200 | Top y=255, bottom y=300 | Pass · y=255 |
| [TC-004.4](pong/test/org/comp2059/pong/PaddleTest.java#L48 "movesUpByRequestedDistanceWithinBounds") | `Paddle.move` | Move -15 | Bounds (40,85,12,45) | Pass · y=85 |
| [TC-004.5](pong/test/org/comp2059/pong/PaddleTest.java#L55 "reachesUpperBoundaryExactly") | `Paddle.move` | Move -80 | Top y=20 | Pass · y=20 |
| [TC-004.6](pong/test/org/comp2059/pong/PaddleTest.java#L62 "reachesLowerBoundaryExactly") | `Paddle.move` | Move +155 | Top y=255, bottom y=300 | Pass · y=255 |
| [TC-004.7](pong/test/org/comp2059/pong/PaddleTest.java#L71 "staysAtUpperBoundaryWhenMovedFurtherUp") | `Paddle.move` | Start y=20, move -15 twice | Top stays at y=20 after each move | Pass · held at 20 |
| [TC-004.8](pong/test/org/comp2059/pong/PaddleTest.java#L82 "staysAtLowerBoundaryWhenMovedFurtherDown") | `Paddle.move` | Start y=255, move +15 twice | Top stays at y=255 after each move | Pass · held at 255 |
| [TC-004.9](pong/test/org/comp2059/pong/PaddleTest.java#L93 "staysInPlaceWhenDisabled") | `Paddle.move` | Disable; move +15 | Bounds unchanged | Pass · unchanged |
| [TC-004.14](pong/test/org/comp2059/pong/PaddleTest.java#L102 "staysInPlaceWhenPaddleExactlyFitsBounds") | `Paddle.move` | Field y=20..65; start y=20; move -15 then +15 | Bounds stay (40,20,12,45) | Pass · y=20 |
| [TC-004.15](pong/test/org/comp2059/pong/PaddleTest.java#L115 "clampsBothDirectionsWithOversizedPaddle") | `Paddle.move` | Field y=20..60; start y=20; move +15, -15, +15 | Bounds stay (40,20,12,45) | Pass · y=20 |
| [TC-004.17](pong/test/org/comp2059/pong/PaddleTest.java#L131 "movesInRequestedDirectionWhenShortTableHasRoom") | `Paddle.move` | Field y=20..26; two 12×4 paddles at y=21; move -1 and +1 | Top edges reach y=20 and y=22 respectively | Pass · 20 and 22 |

| `PaddleDeflectionTest` | Method under test | Input | Expected result | Actual result |
| --- | --- | --- | --- | --- |
| [TC-019.18](pong/test/org/comp2059/pong/PaddleDeflectionTest.java#L18 "carriesOneQuarterOfActualVerticalMovement [1]") | `PaddleDeflection.vertical` | (300,100,600) | Outgoing vy=250 | Pass · vy=250 |
| [TC-019.18](pong/test/org/comp2059/pong/PaddleDeflectionTest.java#L18 "carriesOneQuarterOfActualVerticalMovement [2]") | `PaddleDeflection.vertical` | (300,100,-600) | Outgoing vy=-50 | Pass · vy=-50 |
| [TC-019.18](pong/test/org/comp2059/pong/PaddleDeflectionTest.java#L18 "carriesOneQuarterOfActualVerticalMovement [3]") | `PaddleDeflection.vertical` | (300,-100,600) | Outgoing vy=50 | Pass · vy=50 |
| [TC-019.18](pong/test/org/comp2059/pong/PaddleDeflectionTest.java#L18 "carriesOneQuarterOfActualVerticalMovement [4]") | `PaddleDeflection.vertical` | (-300,-100,-600) | Outgoing vy=-250 | Pass · vy=-250 |
| [TC-019.18](pong/test/org/comp2059/pong/PaddleDeflectionTest.java#L18 "carriesOneQuarterOfActualVerticalMovement [5]") | `PaddleDeflection.vertical` | (300,100,0) | Outgoing vy=100 | Pass · vy=100 |
| [TC-019.18](pong/test/org/comp2059/pong/PaddleDeflectionTest.java#L18 "carriesOneQuarterOfActualVerticalMovement [6]") | `PaddleDeflection.vertical` | (0,420,600) | Outgoing vy=420 | Pass · vy=420 |
| [TC-019.18](pong/test/org/comp2059/pong/PaddleDeflectionTest.java#L18 "carriesOneQuarterOfActualVerticalMovement [7]") | `PaddleDeflection.vertical` | (300,0,600) | Outgoing vy=150 | Pass · vy=150 |
| [TC-019.18](pong/test/org/comp2059/pong/PaddleDeflectionTest.java#L24 "boundsMovingReboundAngle [1]") | `PaddleDeflection.vertical` | (300,10000,600) | Absolute rebound angle 65° from horizontal | Pass · 65° |
| [TC-019.18](pong/test/org/comp2059/pong/PaddleDeflectionTest.java#L24 "boundsMovingReboundAngle [2]") | `PaddleDeflection.vertical` | (-300,-10000,-600) | Absolute rebound angle 65° from horizontal | Pass · 65° |
| [TC-019.18](pong/test/org/comp2059/pong/PaddleDeflectionTest.java#L30 "angleLimitingDoesNotCollapseTheSpeedOfASteepReturn") | `PaddleDeflection.horizontal` | (1,400,600) | Angle 65°, vx above 200; speed equals hypot(1,550) | Pass · 65°, speed retained |
| [TC-019.18](pong/test/org/comp2059/pong/PaddleDeflectionTest.java#L38 "rejectsNonFiniteInputs") | `PaddleDeflection.vertical` | Replace each entry of (1,1,1) in turn with NaN, +∞ and -∞ | `IllegalArgumentException` in all nine cases | Pass · 9 rejections |
| [TC-019.18](pong/test/org/comp2059/pong/PaddleDeflectionTest.java#L48 "actualLocalAndComputerPaddlesTransferTheirMovement [1]") | `GameSession.advanceTick` | Local, hold LEFT_DOWN | vy differs from stationary by +1.5; ball goes right; no point | Pass · Δvy=+1.5 |
| [TC-019.18](pong/test/org/comp2059/pong/PaddleDeflectionTest.java#L48 "actualLocalAndComputerPaddlesTransferTheirMovement [2]") | `GameSession.advanceTick` | Local, hold LEFT_UP | vy differs from stationary by -1.5; ball goes right; no point | Pass · Δvy=−1.5 |
| [TC-019.18](pong/test/org/comp2059/pong/PaddleDeflectionTest.java#L48 "actualLocalAndComputerPaddlesTransferTheirMovement [3]") | `GameSession.advanceTick` | Computer, hold RIGHT_DOWN | vy differs from stationary by +1.5; ball goes left; no point | Pass · Δvy=+1.5 |
| [TC-019.18](pong/test/org/comp2059/pong/PaddleDeflectionTest.java#L48 "actualLocalAndComputerPaddlesTransferTheirMovement [4]") | `GameSession.advanceTick` | Computer, hold RIGHT_UP | vy differs from stationary by -1.5; ball goes left; no point | Pass · Δvy=−1.5 |
| [TC-019.18](pong/test/org/comp2059/pong/PaddleDeflectionTest.java#L60 "effectScalingDoesNotChangeTheUnderlyingCarry [1]") | `GameSession.advanceTick` | Left GROW; hold LEFT_DOWN | vy difference +1.5; flight multiplier 1 | Pass · Δvy=+1.5 |
| [TC-019.18](pong/test/org/comp2059/pong/PaddleDeflectionTest.java#L60 "effectScalingDoesNotChangeTheUnderlyingCarry [2]") | `GameSession.advanceTick` | Left SHRINK; hold LEFT_DOWN | vy difference +1.5; flight multiplier 1 | Pass · Δvy=+1.5 |
| [TC-019.18](pong/test/org/comp2059/pong/PaddleDeflectionTest.java#L60 "effectScalingDoesNotChangeTheUnderlyingCarry [3]") | `GameSession.advanceTick` | Left FAST; hold LEFT_DOWN | vy difference +2.25; flight multiplier 1.5 | Pass · Δvy=+2.25 |
| [TC-019.18](pong/test/org/comp2059/pong/PaddleDeflectionTest.java#L60 "effectScalingDoesNotChangeTheUnderlyingCarry [4]") | `GameSession.advanceTick` | Left SLOW; hold LEFT_DOWN | vy difference +0.75; flight multiplier 0.5 | Pass · Δvy=+0.75 |
| [TC-019.18](pong/test/org/comp2059/pong/PaddleDeflectionTest.java#L73 "aHeldKeyAtTheBoundaryProducesNoCarry [1]") | `GameSession.advanceTick` | Hold LEFT_UP at top boundary | Outgoing vy matches the comparison with a stationary paddle | Pass · Δvy=0 |
| [TC-019.18](pong/test/org/comp2059/pong/PaddleDeflectionTest.java#L73 "aHeldKeyAtTheBoundaryProducesNoCarry [2]") | `GameSession.advanceTick` | Hold LEFT_DOWN at bottom boundary | Outgoing vy matches the comparison with a stationary paddle | Pass · Δvy=0 |
| [TC-019.18](pong/test/org/comp2059/pong/PaddleDeflectionTest.java#L73 "aHeldKeyAtTheBoundaryProducesNoCarry [3]") | `GameSession.advanceTick` | Hold RIGHT_UP at top boundary | Outgoing vy matches the comparison with a stationary paddle | Pass · Δvy=0 |
| [TC-019.18](pong/test/org/comp2059/pong/PaddleDeflectionTest.java#L73 "aHeldKeyAtTheBoundaryProducesNoCarry [4]") | `GameSession.advanceTick` | Hold RIGHT_DOWN at bottom boundary | Outgoing vy matches the comparison with a stationary paddle | Pass · Δvy=0 |
| [TC-019.18](pong/test/org/comp2059/pong/PaddleDeflectionTest.java#L85 "clearingInputDoesNotLeaveAnOldImpulse [1]") | `GameSession.advanceTick` | LEFT_DOWN then release | Outgoing vy matches the comparison with a stationary paddle | Pass · Δvy=0 |
| [TC-019.18](pong/test/org/comp2059/pong/PaddleDeflectionTest.java#L85 "clearingInputDoesNotLeaveAnOldImpulse [2]") | `GameSession.advanceTick` | LEFT_DOWN then clear holds | Outgoing vy matches the comparison with a stationary paddle | Pass · Δvy=0 |
| [TC-019.18](pong/test/org/comp2059/pong/PaddleDeflectionTest.java#L85 "clearingInputDoesNotLeaveAnOldImpulse [3]") | `GameSession.advanceTick` | LEFT_DOWN then stop and restart | Outgoing vy matches the comparison with a stationary paddle | Pass · Δvy=0 |
| [TC-019.18](pong/test/org/comp2059/pong/PaddleDeflectionTest.java#L85 "clearingInputDoesNotLeaveAnOldImpulse [4]") | `GameSession.advanceTick` | LEFT_DOWN then reset and restart | Outgoing vy matches the comparison with a stationary paddle | Pass · Δvy=0 |
| [TC-019.18](pong/test/org/comp2059/pong/PaddleDeflectionTest.java#L85 "clearingInputDoesNotLeaveAnOldImpulse [5]") | `GameSession.advanceTick` | LEFT_DOWN then also hold LEFT_UP for 10 ms | Outgoing vy matches the comparison with a stationary paddle | Pass · Δvy=0 |
| [TC-019.18](pong/test/org/comp2059/pong/PaddleDeflectionTest.java#L102 "carryStillRespectsOrdinaryAndChargedSpeedCaps [1]") | `GameSession.advanceTick` | LEFT_DOWN, uncharged, ball (22,209) at (-12,6) | Speed 7.8; absolute rebound angle at most 65° | Pass · speed 7.8 |
| [TC-019.18](pong/test/org/comp2059/pong/PaddleDeflectionTest.java#L102 "carryStillRespectsOrdinaryAndChargedSpeedCaps [2]") | `GameSession.advanceTick` | LEFT_DOWN, FAST, ball (22,209) at (-12,6) | Speed 11.7; absolute rebound angle at most 65° | Pass · speed 11.7 |
| [TC-019.18](pong/test/org/comp2059/pong/PaddleDeflectionTest.java#L114 "simultaneousWallContactNeverReceivesAnInwardImpulse") | `Ball.advanceTick` | Ball (20,8) at (-3,-4); left paddle (5,3) moving at -600 | Within 1 s: finite vx positive, vy nonnegative, centre y≥9 | Pass · clear within 1 s |
| [TC-019.18](pong/test/org/comp2059/pong/PaddleDeflectionTest.java#L124 "seededMovingContactsRemainFiniteAndWithinTravelAndSpeedBudgets") | `GameSession.advanceTick` | Seed 20591210; 128 trials, both sides, four effects, 10–50 ms movement | Returns head into the court with finite velocity; speed stays within the effect cap, travel ≤max(7.8, cap), y=9..410; no point | Pass · no limit exceeded |

</details>

<details>
<summary>5.4.2 Core: sessions, scores and effects (92)</summary>

| Test class | Test-plan cases | Shared setup and notation |
| --- | --- | --- |
| [`GameSessionTest`](pong/test/org/comp2059/pong/GameSessionTest.java) | TC-005.1; TC-007.1–TC-007.16; TC-007.18–TC-007.20; TC-007.23–TC-007.25; TC-007.30; TC-012.4.10; TC-015.1–TC-015.3 | New 790×419 session. Misses use y=70, vy=0; standard left/right misses start at x=8/782 with vx=-6/+6. Scores read left:right. |
| [`MatchScoreTest`](pong/test/org/comp2059/pong/MatchScoreTest.java) | TC-012.4.1–TC-012.4.5 | Fresh score starting at 0:0. Scores read left:right; winners 1 and 2 denote left and right. |
| [`ScoreObserverTest`](pong/test/org/comp2059/pong/ScoreObserverTest.java) | TC-017.2 | Start with a fresh session. Scoring cases use a 790×419 field, y=70 and horizontal velocity ±6. |
| [`RallyObserverTest`](pong/test/org/comp2059/pong/RallyObserverTest.java) | TC-012.4.5 | Fresh 790×419 session. Force a miss at (8,70) or (782,70), velocity (-6,0) or (6,0), respectively. |
| [`ImpactHistoryTest`](pong/test/org/comp2059/pong/ImpactHistoryTest.java) | TC-018.31 | Use a new history or a started 790×419 session. Impact positions describe contact surfaces, not ball centres. |
| [`PowerUpEffectsTest`](pong/test/org/comp2059/pong/PowerUpEffectsTest.java) | TC-012.7.1; TC-012.7.2; TC-012.7.4 | Start with no size effect or charged shot on either paddle. Player indices 0 and 1 mean left and right. Time advances only during play. |
| [`GameSessionPowerUpTest`](pong/test/org/comp2059/pong/GameSessionPowerUpTest.java) | TC-012.7.1–TC-012.7.5; TC-018.41; TC-018.44 | 790×419 local game with items enabled unless stated. Left and right hits start at (22,209) and (768,209). Speeds are in pixels per 10 ms tick. |

| `GameSessionTest` | Method under test | Input | Expected result | Actual result |
| --- | --- | --- | --- | --- |
| [TC-007.1](pong/test/org/comp2059/pong/GameSessionTest.java#L30 "scoresOnTickAfterCrossing [1]") | `GameSession.advanceTick` | x=10, vx=-6; two ticks | x=4, 0:0 on first; new ball and 0:1 on second | Pass · 0:0 → 0:1 |
| [TC-007.2](pong/test/org/comp2059/pong/GameSessionTest.java#L30 "scoresOnTickAfterCrossing [2]") | `GameSession.advanceTick` | x=780, vx=6; two ticks | x=786, 0:0 on first; new ball and 1:0 on second | Pass · 0:0 → 1:0 |
| [TC-007.3](pong/test/org/comp2059/pong/GameSessionTest.java#L55 "awardsPointToOpponentOfMiss [1]") | `GameSession.advanceTick` | x=9, vx=-6; one tick | New ball and 0:1 | Pass · 0:1 |
| [TC-007.4](pong/test/org/comp2059/pong/GameSessionTest.java#L55 "awardsPointToOpponentOfMiss [2]") | `GameSession.advanceTick` | x=781, vx=6; one tick | New ball and 1:0 | Pass · 1:0 |
| [TC-007.5](pong/test/org/comp2059/pong/GameSessionTest.java#L55 "awardsPointToOpponentOfMiss [3]") | `GameSession.advanceTick` | x=8, vx=-6; one tick | New ball and 0:1 | Pass · 0:1 |
| [TC-007.6](pong/test/org/comp2059/pong/GameSessionTest.java#L55 "awardsPointToOpponentOfMiss [4]") | `GameSession.advanceTick` | x=782, vx=6; one tick | New ball and 1:0 | Pass · 1:0 |
| [TC-007.7](pong/test/org/comp2059/pong/GameSessionTest.java#L55 "awardsPointToOpponentOfMiss [5]") | `GameSession.advanceTick` | x=-4, vx=-6; one tick | New ball and 0:1 | Pass · 0:1 |
| [TC-007.8](pong/test/org/comp2059/pong/GameSessionTest.java#L55 "awardsPointToOpponentOfMiss [6]") | `GameSession.advanceTick` | x=794, vx=6; one tick | New ball and 1:0 | Pass · 1:0 |
| [TC-007.9](pong/test/org/comp2059/pong/GameSessionTest.java#L55 "awardsPointToOpponentOfMiss [7]") | `GameSession.advanceTick` | x=-4, vx=6; one tick | New ball and 0:1 | Pass · 0:1 |
| [TC-007.10](pong/test/org/comp2059/pong/GameSessionTest.java#L55 "awardsPointToOpponentOfMiss [8]") | `GameSession.advanceTick` | x=794, vx=-6; one tick | New ball and 1:0 | Pass · 1:0 |
| [TC-007.11](pong/test/org/comp2059/pong/GameSessionTest.java#L55 "awardsPointToOpponentOfMiss [9]") | `GameSession.advanceTick` | x=-4, vx=0; one tick | New ball and 0:1 | Pass · 0:1 |
| [TC-007.12](pong/test/org/comp2059/pong/GameSessionTest.java#L55 "awardsPointToOpponentOfMiss [10]") | `GameSession.advanceTick` | x=794, vx=0; one tick | New ball and 1:0 | Pass · 1:0 |
| [TC-007.13](pong/test/org/comp2059/pong/GameSessionTest.java#L63 "accumulatesLeftScore") | `GameSession.advanceTick` | Two right misses | 1:0 then 2:0; new ball each time | Pass · 2:0 |
| [TC-007.14](pong/test/org/comp2059/pong/GameSessionTest.java#L70 "accumulatesRightScore") | `GameSession.advanceTick` | Two left misses | 0:1 then 0:2; new ball each time | Pass · 0:2 |
| [TC-007.15](pong/test/org/comp2059/pong/GameSessionTest.java#L77 "accumulatesScoresIndependently") | `GameSession.advanceTick` | Right, left, right misses | 1:0, 1:1, 2:1; new ball each time | Pass · 2:1 |
| [TC-007.16](pong/test/org/comp2059/pong/GameSessionTest.java#L83 "doesNotCountSameMissTwice") | `GameSession.advanceTick` | Right miss, then three further ticks | Same replacement ball and 1:0 throughout | Pass · one point only |
| [TC-007.18](pong/test/org/comp2059/pong/GameSessionTest.java#L95 "createsBallWithNormalServeSpeed") | `GameSession.advanceTick` | Right miss | 1:0; new radius-6 ball with both velocity components ±3 | Pass · 1:0, fresh serve |
| [TC-007.19](pong/test/org/comp2059/pong/GameSessionTest.java#L108 "keepsPaddlePositionsAndEnabledStates") | `GameSession.advanceTick` | Move left +12, right -12; disable right; right miss | 1:0; both bounds preserved; only left enabled | Pass · bounds retained |
| [TC-007.20](pong/test/org/comp2059/pong/GameSessionTest.java#L127 "keepsReplacementCentredInScoringTick") | `GameSession.advanceTick` | Right miss; inspect end of scoring tick | 1:0; replacement at original centre | Pass · centred at 1:0 |
| [TC-007.23 / TC-007.24](pong/test/org/comp2059/pong/GameSessionTest.java#L135 "resetRestoresScoresBallAndPaddles") | `GameSession.reset` | Move both paddles, reach 2:1 and reset | 0:0, initial paddle positions, centred ball; input disabled | Pass · 0:0, stopped |
| [TC-007.25](pong/test/org/comp2059/pong/GameSessionTest.java#L154 "resetClearsEveryHeldDirection [1]") | `GameSession.reset` | Hold LEFT_UP, reset, restart and advance controls 10 ms | All holds clear; both y=154; fresh press accepted only after restart | Pass · both at 154 |
| [TC-007.25](pong/test/org/comp2059/pong/GameSessionTest.java#L154 "resetClearsEveryHeldDirection [2]") | `GameSession.reset` | Hold LEFT_DOWN, reset, restart and advance controls 10 ms | All holds clear; both y=154; fresh press accepted only after restart | Pass · both at 154 |
| [TC-007.25](pong/test/org/comp2059/pong/GameSessionTest.java#L154 "resetClearsEveryHeldDirection [3]") | `GameSession.reset` | Hold RIGHT_UP, reset, restart and advance controls 10 ms | All holds clear; both y=154; fresh press accepted only after restart | Pass · both at 154 |
| [TC-007.25](pong/test/org/comp2059/pong/GameSessionTest.java#L154 "resetClearsEveryHeldDirection [4]") | `GameSession.reset` | Hold RIGHT_DOWN, reset, restart and advance controls 10 ms | All holds clear; both y=154; fresh press accepted only after restart | Pass · both at 154 |
| [TC-007.30](pong/test/org/comp2059/pong/GameSessionTest.java#L172 "initializesPlayableLayout") | `GameSession.reset` | Reset to 790×419 | 0:0; radius 6 at (395,209), clear of walls; 10×110 paddles at (5,154) and (775,154) | Pass · centre (395,209) |
| [TC-005.1 / TC-012.4.10](pong/test/org/comp2059/pong/GameSessionTest.java#L186 "firstServeMovesThreePixelsOnBothAxes") | `GameSession.advanceTick` | First tick after reset | 3 px on each axis; no point | Pass · 3 px per axis |
| [TC-015.1](pong/test/org/comp2059/pong/GameSessionTest.java#L196 "resettingSecondSessionPreservesFirst") | `GameSession.reset` | Reset second session to 400×200 | First ball remains at (395,209), clear of walls; right bounds 787 and 397 | Pass · first unaffected |
| [TC-015.2](pong/test/org/comp2059/pong/GameSessionTest.java#L212 "inputStaysLocalToEachSession") | `GameSession.advanceHeldControls` | In two sessions, hold LEFT_DOWN for 10 ms each in turn | Only the active left paddle moves 6 px per step | Pass · left only |
| [TC-015.3](pong/test/org/comp2059/pong/GameSessionTest.java#L234 "scoresAndResetStayLocalToEachSession") | `GameSession.reset` | First game 0:1; second game 1:0; reset second | First retains 0:1, ball and position; second returns to 0:0 | Pass · 0:1 and 0:0 |

| `MatchScoreTest` | Method under test | Input | Expected result | Actual result |
| --- | --- | --- | --- | --- |
| [TC-012.4.1 / TC-012.4.3](pong/test/org/comp2059/pong/MatchScoreTest.java#L10 "completesOnlyAtElevenWithTwoPointLead") | `MatchScore.awardPoint` | 11 left points then one attempted right point | Game continues after the first 10 points; player 1 wins 11:0; later point refused | Pass · 11:0 final |
| [TC-012.4.1](pong/test/org/comp2059/pong/MatchScoreTest.java#L25 "rightPlayerCanWin") | `MatchScore.awardPoint` | 11 right points then one attempted left point | Player 2 wins 0:11; later point refused | Pass · 0:11 final |
| [TC-012.4.2](pong/test/org/comp2059/pong/MatchScoreTest.java#L37 "deuceContinuesUntilTwoPointLead") | `MatchScore.awardPoint` | Alternate points to 40:40; left scores twice | Continues through 41:40; ends 42:40; later point refused | Pass · 42:40 |
| [TC-012.4.4](pong/test/org/comp2059/pong/MatchScoreTest.java#L54 "resetClearsWholeMatch") | `MatchScore.reset` | Right wins 0:11; reset; left scores | Reset yields 0:0 with no winner or last result; the first subsequent result is numbered 1 | Pass · 0:0, rally 1 |
| [TC-012.4.5](pong/test/org/comp2059/pong/MatchScoreTest.java#L67 "publishesOneResultPerRallyIncludingTerminalPoint") | `MatchScore.awardPoint` | One right point, 11 left points, 20 extra attempts and reset | Results 1 and 12 preserve 0:1 and 11:1; extra attempts return null | Pass · both results intact |

| `ScoreObserverTest` | Method under test | Input | Expected result | Actual result |
| --- | --- | --- | --- | --- |
| [TC-017.2](pong/test/org/comp2059/pong/ScoreObserverTest.java#L16 "registersOnceAndPublishesCompletedPointAndReset") | `GameSession.addScoreObserver` | Subscribe twice; right miss, left miss, reset | 0:0, 1:0, 1:1, 0:0; snapshot matches and ball centred at each callback | Pass · 4 callbacks |
| [TC-017.2](pong/test/org/comp2059/pong/ScoreObserverTest.java#L36 "ordinaryMovementDoesNotPublishScores") | `GameSession.advanceTick` | Subscribe; start, move left down 10 ms, tick, snapshot and stop | Only the initial 0:0 notification | Pass · 1 callback |
| [TC-017.2](pong/test/org/comp2059/pong/ScoreObserverTest.java#L50 "removalAndDisposalStopUpdates") | `GameSession.removeScoreObserver` | Subscribe, remove twice and reset; resubscribe, clear twice and score | Only the two registration events at 0:0 | Pass · 2 registrations |
| [TC-017.2](pong/test/org/comp2059/pong/ScoreObserverTest.java#L67 "cancellationDuringNotificationPreservesOrder") | `GameSession.removeScoreObserver` | Register three listeners, clear initial notifications; first removes second when left scores | First then third receive the point | Pass · first → third |
| [TC-017.2](pong/test/org/comp2059/pong/ScoreObserverTest.java#L85 "sessionsKeepSubscriptionsIndependent") | `GameSession.addScoreObserver` | Observe A; reset B, clear A, subscribe to B, score in A | Only initial events for A and B | Pass · initial only |
| [TC-017.2](pong/test/org/comp2059/pong/ScoreObserverTest.java#L99 "rejectsNullObserver") | `GameSession.addScoreObserver` | Register null | `NullPointerException` | Pass · null rejected |

| `RallyObserverTest` | Method under test | Input | Expected result | Actual result |
| --- | --- | --- | --- | --- |
| [TC-012.4.5](pong/test/org/comp2059/pong/RallyObserverTest.java#L12 "duplicateRegistrationDoesNotDuplicateCompletions") | `GameSession.addRoundObserver` | Register same observer twice; right miss, extra tick and snapshot | Second registration rejected; no initial event; one result with left score 1, ball x=395 | Pass · one result |
| [TC-012.4.5](pong/test/org/comp2059/pong/RallyObserverTest.java#L29 "winningPointPublishesOnceAndStopsFurtherScoring") | `GameSession.advanceTick` | 11 right misses; force another miss, advance 20 ticks; start and hold LEFT_DOWN | 11 events, last complete; left remains at 11; further input refused | Pass · 11 events |
| [TC-012.4.5](pong/test/org/comp2059/pong/RallyObserverTest.java#L46 "resetAndRemovalDoNotInventCompletions") | `GameSession.removeRoundObserver` | Reset, left miss, reset, remove twice, right miss | Only one event; saved score remains 0:1 | Pass · 0:1 retained |
| [TC-012.4.5](pong/test/org/comp2059/pong/RallyObserverTest.java#L66 "subscriptionsCanCancelDuringNotification") | `GameSession.removeRoundObserver` | Register three listeners; first removes second on left miss; clear all observers before right miss | Only first and third run, in order, once | Pass · first → third |
| [TC-012.4.5](pong/test/org/comp2059/pong/RallyObserverTest.java#L84 "separateSessionsAndNullValidation") | `GameSession.addRoundObserver` | Subscribe to one game; force right miss in another; register null | No cross-session event; null raises `NullPointerException` | Pass · isolated |

| `ImpactHistoryTest` | Method under test | Input | Expected result | Actual result |
| --- | --- | --- | --- | --- |
| [TC-018.31](pong/test/org/comp2059/pong/ImpactHistoryTest.java#L13 "historyIsBoundedImmutableAndNeverReusesClearedIds") | `ImpactHistory.snapshot` | Add 100 contacts, snapshot, clear and add (200,40) | 32 entries with IDs 69 to 100; new ID 101; saved list still has 32 | Pass · 32 retained |
| [TC-018.31](pong/test/org/comp2059/pong/ImpactHistoryTest.java#L27 "actualWallReboundPublishesItsSurfacePointWithoutChangingScoring") | `GameSession.advanceTick` | One pixel below top contact, x=200, vy=-6 | One WALL impact at top edge, ball moves down; no score | Pass · 1 wall hit |
| [TC-018.31](pong/test/org/comp2059/pong/ImpactHistoryTest.java#L43 "approachingPaddlePublishesThePaddleFace") | `GameSession.advanceTick` | One pixel short of left paddle, vx=-6 | One PADDLE impact at right face; ball moves right; no score | Pass · 1 paddle hit |
| [TC-018.31](pong/test/org/comp2059/pong/ImpactHistoryTest.java#L58 "departingPaddleOverlapDoesNotInventAnImpact") | `GameSession.advanceTick` | One pixel inside left paddle contact, vx=6 | No impact; ball continues right | Pass · no impact |

| `PowerUpEffectsTest` | Method under test | Input | Expected result | Actual result |
| --- | --- | --- | --- | --- |
| [TC-012.7.1](pong/test/org/comp2059/pong/PowerUpEffectsTest.java#L16 "activatesOnlyTheSelectedChannel [1]") | `PowerUpEffects.activate` | Activate GROW for index 0 | Left size ×1.5; no charge; right paddle unaffected | Pass · 1.5× length |
| [TC-012.7.1](pong/test/org/comp2059/pong/PowerUpEffectsTest.java#L16 "activatesOnlyTheSelectedChannel [2]") | `PowerUpEffects.activate` | Activate SHRINK for index 0 | Left size ×0.5; no charge; right paddle unaffected | Pass · 0.5× length |
| [TC-012.7.1](pong/test/org/comp2059/pong/PowerUpEffectsTest.java#L16 "activatesOnlyTheSelectedChannel [3]") | `PowerUpEffects.activate` | Activate FAST for index 0 | Left FAST ×1.5 for 6 s; size unchanged; right paddle unaffected | Pass · Fast armed |
| [TC-012.7.1](pong/test/org/comp2059/pong/PowerUpEffectsTest.java#L16 "activatesOnlyTheSelectedChannel [4]") | `PowerUpEffects.activate` | Activate SLOW for index 0 | Left SLOW ×0.5 for 6 s; size unchanged; right paddle unaffected | Pass · Slow armed |
| [TC-012.7.1](pong/test/org/comp2059/pong/PowerUpEffectsTest.java#L36 "consumesAShotOnce [1]") | `PowerUpEffects.takeShotMultiplier` | Activate FAST on right; consume left, right, right | Multipliers 1, 1.5, 1; right charge cleared | Pass · 1 → 1.5 → 1 |
| [TC-012.7.1](pong/test/org/comp2059/pong/PowerUpEffectsTest.java#L36 "consumesAShotOnce [2]") | `PowerUpEffects.takeShotMultiplier` | Activate SLOW on right; consume left, right, right | Multipliers 1, 0.5, 1; right charge cleared | Pass · 1 → 0.5 → 1 |
| [TC-012.7.2](pong/test/org/comp2059/pong/PowerUpEffectsTest.java#L47 "expiresSizeAtTheExactDeadline") | `PowerUpEffects.advance` | Left GROW; advance 5,999,999,999 ns then 1 ns | Size ×1.5 with 1 ns left; then ×1 and no size effect | Pass · size restored |
| [TC-012.7.2](pong/test/org/comp2059/pong/PowerUpEffectsTest.java#L59 "expiresAnUnusedCharge") | `PowerUpEffects.advance` | Left SLOW; advance 5,999,999,999 ns then 1 ns | Charge present before deadline; next shot ×1 at 6 s | Pass · expired at 6 s |
| [TC-012.7.2](pong/test/org/comp2059/pong/PowerUpEffectsTest.java#L69 "refreshesWithoutStacking") | `PowerUpEffects.activate` | Left GROW at 0 and 5 s; inspect at 10 and 11 s | Size ×1.5 at 10 s and ×1 at 11 s | Pass · expired at 11 s |
| [TC-012.7.2](pong/test/org/comp2059/pong/PowerUpEffectsTest.java#L81 "replacesOppositesWithoutLosingOtherEffects") | `PowerUpEffects.activate` | Both GROW, left FAST; apply left SHRINK then SLOW | Left size and shot ×0.5; right size ×1.5 | Pass · 0.5× and 1.5× |
| [TC-012.7.4](pong/test/org/comp2059/pong/PowerUpEffectsTest.java#L94 "clearsAllFourChannelsIdempotently") | `PowerUpEffects.clear` | Left GROW and FAST; right SHRINK and SLOW; clear twice | Both sizes and shots ×1; types cleared and size timers zero | Pass · all reset |
| [TC-012.7.2](pong/test/org/comp2059/pong/PowerUpEffectsTest.java#L111 "snapshotsStayIndependentOfLaterExpiryAndPickups") | `PowerUpEffects.snapshot` | Save a snapshot with left FAST; advance by `Long.MAX_VALUE` ns; apply GROW | Saved FAST still has 6 s and no size effect; the current state has no charge | Pass · snapshot intact |
| [TC-012.7.1 / TC-012.7.2](pong/test/org/comp2059/pong/PowerUpEffectsTest.java#L123 "rejectsInvalidInputWithoutChangingActiveState") | `PowerUpEffects.activate` | Left GROW; try -1 ns, players 2 and -1, null type; advance 0 | Argument, index and null exceptions; left size still ×1.5 | Pass · invalid calls rejected |

| `GameSessionPowerUpTest` | Method under test | Input | Expected result | Actual result |
| --- | --- | --- | --- | --- |
| [TC-012.7.1](pong/test/org/comp2059/pong/GameSessionPowerUpTest.java#L17 "armsWithoutChangingVelocity") | `GameSession.advanceTick` | Left FAST; ball velocity (3,0), no hit | vx remains 3; left charge still FAST | Pass · vx=3 |
| [TC-012.7.3](pong/test/org/comp2059/pong/GameSessionPowerUpTest.java#L27 "appliesTheChargeOnlyOnTheOwnersValidHit") | `GameSession.advanceTick` | Left FAST hit at vx=-3, then another tick | vx=4.95 on both ticks; left charge spent | Pass · vx=4.95 |
| [TC-012.7.1](pong/test/org/comp2059/pong/GameSessionPowerUpTest.java#L39 "slowsAReboundAfterItsNormalAcceleration") | `GameSession.advanceTick` | Left SLOW hit at vx=-3 | vx=1.65 | Pass · vx=1.65 |
| [TC-012.7.3](pong/test/org/comp2059/pong/GameSessionPowerUpTest.java#L49 "limitsTheChargedFlightToOneAndAHalfTimesTheOrdinaryCap") | `GameSession.advanceTick` | Left FAST hit at vx=-12, then another tick | vx=11.7 on both ticks | Pass · vx=11.7 |
| [TC-012.7.3](pong/test/org/comp2059/pong/GameSessionPowerUpTest.java#L61 "restoresOrdinarySpeedOnTheOpponentsReturn") | `GameSession.advanceTick` | Left FAST hit at vx=-3, then right return | vx=4.95 then -3.6 | Pass · 4.95 → −3.6 |
| [TC-012.7.3](pong/test/org/comp2059/pong/GameSessionPowerUpTest.java#L71 "preservesFastFlightThroughWallContact") | `GameSession.advanceTick` | Left FAST hit at (-6,-6); top bounce from (395,10) | Speed 11.7 before and after bounce; outgoing vy positive | Pass · 11.7 retained |
| [TC-012.7.3](pong/test/org/comp2059/pong/GameSessionPowerUpTest.java#L86 "opposingFastChargesReplaceInsteadOfCompoundingTheFlightBoost") | `GameSession.advanceTick` | Both FAST; hit left at vx=-3, then right, then left | vx=-5.4 on right return, then 3.9 | Pass · −5.4 → 3.9 |
| [TC-012.7.3](pong/test/org/comp2059/pong/GameSessionPowerUpTest.java#L98 "anOpposingSlowChargeAppliesAfterRestoringOrdinarySpeed") | `GameSession.advanceTick` | Left FAST hit at vx=-3; right SLOW return | vx=-1.8 on return | Pass · vx=−1.8 |
| [TC-012.7.4](pong/test/org/comp2059/pong/GameSessionPowerUpTest.java#L107 "clearsTheFastFlightAtAPoint") | `GameSession.advanceTick` | Left FAST hit at vx=-12; right miss; repeat hit uncharged | Point awarded; serve vx=±3; next rebound vx=7.8 | Pass · fresh serve |
| [TC-012.7.4](pong/test/org/comp2059/pong/GameSessionPowerUpTest.java#L119 "clearsTheFastFlightOnStopAndReset") | `GameSession.stop` | Left FAST hit at vx=-3; stop, reset, hit at vx=-12 | vx=3.3 on stop and 7.8 after new hit | Pass · 3.3 then 7.8 |
| [TC-012.7.3](pong/test/org/comp2059/pong/GameSessionPowerUpTest.java#L132 "restoresOrdinarySpeedAfterASlowFlight") | `GameSession.advanceTick` | Left SLOW hit at vx=-3, then right return | vx=1.65 then -3.6 | Pass · 1.65 → −3.6 |
| [TC-012.7.3](pong/test/org/comp2059/pong/GameSessionPowerUpTest.java#L141 "preservesSlowFlightThroughWallsButNotTheOpponentReturn") | `GameSession.advanceTick` | Left SLOW hit at (-6,-6); top bounce from (395,10); right return | Speed 3.9 through bounce, 7.8 after return | Pass · 3.9 then 7.8 |
| [TC-012.7.3](pong/test/org/comp2059/pong/GameSessionPowerUpTest.java#L160 "opposingSlowChargesDoNotCompoundTheFlightMultiplier") | `GameSession.advanceTick` | Both SLOW; hit left at vx=-3, then right, then left | vx=-1.8 on right return, then 3.9 | Pass · −1.8 → 3.9 |
| [TC-012.7.3](pong/test/org/comp2059/pong/GameSessionPowerUpTest.java#L172 "anOpposingFastChargeReplacesTheSlowFlight") | `GameSession.advanceTick` | Left SLOW hit at vx=-3; right FAST return | vx=-5.4 on return | Pass · vx=−5.4 |
| [TC-012.7.4](pong/test/org/comp2059/pong/GameSessionPowerUpTest.java#L181 "clearsSlowFlightOnStopResetAndPoint") | `GameSession.advanceTick` | Left SLOW hit at vx=-3; stop, reset, repeat, score, hit at vx=-12 | vx=3.3 on stop; serve vx=±3; next rebound vx=7.8 | Pass · normal speed restored |
| [TC-018.41](pong/test/org/comp2059/pong/GameSessionPowerUpTest.java#L199 "flightExpires [1]") | `GameSession.advanceTick` | Left FAST hit at vx=-3; keep ball central for 600 ticks; right return | vx=4.95 at tick 599, 3.3 at 600 with multiplier 1, then -3.6 | Pass · 3.3 at tick 600 |
| [TC-018.41](pong/test/org/comp2059/pong/GameSessionPowerUpTest.java#L199 "flightExpires [2]") | `GameSession.advanceTick` | Left SLOW hit at vx=-3; keep ball central for 600 ticks; right return | vx=1.65 at tick 599, 3.3 at 600 with multiplier 1, then -3.6 | Pass · 3.3 at tick 600 |
| [TC-018.44](pong/test/org/comp2059/pong/GameSessionPowerUpTest.java#L222 "capturesActiveFlightForPresentation [1]") | `GameSession.snapshot` | Charge left FAST, hit at vx=-3, return; repeat hit and stop | Saved snapshots keep multipliers 1 then 1.5; charge used; current multiplier is 1 after return or stop | Pass · 1.5× captured |
| [TC-018.44](pong/test/org/comp2059/pong/GameSessionPowerUpTest.java#L222 "capturesActiveFlightForPresentation [2]") | `GameSession.snapshot` | Charge left SLOW, hit at vx=-3, return; repeat hit and stop | Saved snapshots keep multipliers 1 then 0.5; charge used; current multiplier is 1 after return or stop | Pass · 0.5× captured |
| [TC-012.7.1](pong/test/org/comp2059/pong/GameSessionPowerUpTest.java#L260 "wallHitsDoNotConsumePaddleCharges") | `GameSession.advanceTick` | Left FAST; ball at (395,11) with (3,-3) | vy positive; left charge still FAST | Pass · charge kept |
| [TC-012.7.3](pong/test/org/comp2059/pong/GameSessionPowerUpTest.java#L271 "resizesAndRestoresWithinThePlayfield") | `GameSession.advanceTick` | Stationary ball; left y=306; GROW for 600 ticks; SHRINK twice | Height 165 within bounds at 599, 110 at 600, then 55 after each SHRINK | Pass · 165 → 110 → 55 |
| [TC-012.7.4](pong/test/org/comp2059/pong/GameSessionPowerUpTest.java#L290 "clearsEverythingAtAPoint") | `GameSession.advanceTick` | Left GROW, right FAST; right miss at (782,70) | Left height 110; no right charge or item; serve vx=±3 | Pass · 110, no charge |
| [TC-012.7.4](pong/test/org/comp2059/pong/GameSessionPowerUpTest.java#L303 "stopsAndResetsWithoutLeavingChargesOrDimensionsBehind") | `GameSession.stop` | Left GROW, right SLOW; tick, capture, stop and reset | Left height 110, charge cleared, no item; old snapshot retains 165 and SLOW | Pass · snapshot intact |
| [TC-012.7.5](pong/test/org/comp2059/pong/GameSessionPowerUpTest.java#L319 "spawnsMovesAndCollectsOneItem") | `GameSession.advanceTick` | Stationary ball; force centre spawn moving right; run 810 ticks | No item at 499; centre (395,209) at 500; gone at 810 with GROW only on right for under 6 s | Pass · right only |
| [TC-012.7.5](pong/test/org/comp2059/pong/GameSessionPowerUpTest.java#L337 "disabledItemsNeverSpawn") | `GameSession.advanceTick` | Disable items; stationary ball for 2,000 ticks | No item in final snapshot | Pass · no item |
| [TC-012.7.1](pong/test/org/comp2059/pong/GameSessionPowerUpTest.java#L345 "aDifferentPaddleCannotConsumeTheOwnersCharge") | `GameSession.advanceTick` | Left FAST; right hit at vx=3 | vx=-3.3; left keeps FAST | Pass · left still armed |
| [TC-012.7.2](pong/test/org/comp2059/pong/GameSessionPowerUpTest.java#L355 "expiryBeforeAContactPreventsALateChargedHit") | `GameSession.advanceTick` | Stationary ball; left FAST; wait 599 ticks, then hit at vx=-3 on tick 600 | Armed at 599; vx=3.3 and charge gone at 600 | Pass · expired before hit |
| [TC-012.7.5](pong/test/org/comp2059/pong/GameSessionPowerUpTest.java#L368 "aMissedPickupLeavesTheFieldWithoutActivatingAnEffect") | `GameSession.advanceTick` | Force low y spawn with stationary ball; run 500 then 350 ticks | Item at y=15 then gone; neither paddle has a size effect | Pass · no size change |
| [TC-012.7.3](pong/test/org/comp2059/pong/GameSessionPowerUpTest.java#L390 "restoresTheCentreWithoutRepeatedRoundingDrift") | `GameSession.advanceTick` | Six left SHRINK and expiry cycles, ball stationary | Each SHRINK reduces height to 55; expiry restores the original y | Pass · no drift |
| [TC-012.7.3](pong/test/org/comp2059/pong/GameSessionPowerUpTest.java#L404 "retainsLegalMovementWhileRestoringTheLogicalCentre") | `GameSession.advanceTick` | Left SHRINK; move down for 50 ms; expire effect | Left y=184 and height 110 | Pass · y=184, h=110 |

</details>

<details>
<summary>5.4.3 Controls, timing and opponents (82)</summary>

| Test class | Test-plan cases | Shared setup and notation |
| --- | --- | --- |
| [`PongGameFlowTest`](pong/test/org/comp2059/pong/control/PongGameFlowTest.java) | TC-011.1–TC-011.3; TC-017.2 | One 790 × 419 game flow. A controlled clock drives timed transitions. |
| [`PongOptionsTest`](pong/test/org/comp2059/pong/control/PongOptionsTest.java) | TC-012.5.1; TC-012.5.4 | Fresh 790 × 419 session, navigation or flow. Changes to a menu selection apply to the next game. |
| [`PongSessionControllerTest`](pong/test/org/comp2059/pong/control/PongSessionControllerTest.java) | TC-007.27–TC-007.29; TC-012.4.7; TC-015.4; TC-016.1–TC-016.4 | 790 × 419 with controlled clock. For the first point, hold both paddles up for 350 ms after the opening serve, then release. |
| [`PongSessionControllerMovementTest`](pong/test/org/comp2059/pong/control/PongSessionControllerMovementTest.java) | TC-008.4; TC-009.10; TC-009.12; TC-009.13; TC-009.15; TC-016.7–TC-016.12 | Local game, 790 × 419, no opening delay. Both paddle tops start at y=154. Pulses every 10 ms unless specified. |
| [`PongSessionCountdownTest`](pong/test/org/comp2059/pong/control/PongSessionCountdownTest.java) | TC-012.4.3–TC-012.4.9; TC-012.4.11; TC-012.4.13 | 790 × 419, clock starts at zero. Timed point checks move both paddles up for 350 ms after serve. Forced misses place the ball at (782,70) or (8,70) moving outward. |
| [`ComputerOpponentTest`](pong/test/org/comp2059/pong/control/ComputerOpponentTest.java) | TC-012.5.2; TC-012.5.3; TC-012.5.5; TC-012.7.4 | 790 × 419 court. Default incoming ball for tracking checks: (395,80), velocity (3,−3). Paddle y denotes its top; target y is the desired centre. |
| [`PickupSteeringTest`](pong/test/org/comp2059/pong/control/PickupSteeringTest.java) | TC-012.5.5 | Hard with items on, 790 × 419. Unless stated: right paddle, ball at (700,209) moving left at 3 per tick, target 209, speed 520 px/s, delay 180 ms. |
| [`PongPreviewControllerTest`](pong/test/org/comp2059/pong/control/PongPreviewControllerTest.java) | TC-012.8.2; TC-012.8.3; TC-019.15; TC-019.18 | Classic previews use a 790 × 419 court, controlled clock and 10 ms ticks. The plain and item variants own separate sessions. |

| `PongGameFlowTest` | Method under test | Input | Expected result | Actual result |
| --- | --- | --- | --- | --- |
| [TC-017.2](pong/test/org/comp2059/pong/control/PongGameFlowTest.java#L18 "replacementRejectsRetiredScoreSubscriptions") | `PongGameFlow.openGame` | Register same observer twice; replace and reset, retry old registration, subscribe anew and reset | One initial 0:0; closed controller rejects registration; fresh registration and reset add two 0:0 events | Pass · 3 events total |
| [TC-011.1](pong/test/org/comp2059/pong/control/PongGameFlowTest.java#L38 "leaveDuringServeStartsCleanGame") | `PongGameFlow.leaveGame` | Move paddles up for 350 ms; leave after first point with left down held, reopen | Old game stops; new 0:0 ball at (395,209), no stale input, fresh press works after 3 s | Pass · fresh 0:0 |
| [TC-011.2](pong/test/org/comp2059/pong/control/PongGameFlowTest.java#L87 "replacementDisposesPreviousGame") | `PongGameFlow.openGame` | After opening wait, move right down for 10 ms to y=160; replace game | Old controller stops, rejects input and reset; fresh one idle at y=154 | Pass · idle at 154 |
| [TC-011.3](pong/test/org/comp2059/pong/control/PongGameFlowTest.java#L109 "closePreventsReopening") | `PongGameFlow.close` | Start, close flow twice, leave, try to open again | Game stopped, input rejected; reopening throws `IllegalStateException` | Pass · reopen rejected |

| `PongOptionsTest` | Method under test | Input | Expected result | Actual result |
| --- | --- | --- | --- | --- |
| [TC-012.5.1](pong/test/org/comp2059/pong/control/PongOptionsTest.java#L15 "preservesLocalDefaults") | `GameSession.reset` | Reset a default game | Local, no items or winner, ball x=395, right paddle height 110 | Pass · local, no items |
| [TC-012.5.1](pong/test/org/comp2059/pong/control/PongOptionsTest.java#L27 "capturesSelectionWithoutChangingTheCurrentGame") | `PongNavigation.selectOptions` | Open Hard with items, save snapshot, select defaults, reopen | Active game and snapshot retain Hard; replacement is local, old start rejected | Pass · Hard retained |
| [TC-012.5.4](pong/test/org/comp2059/pong/control/PongOptionsTest.java#L46 "retainsSetupAcrossReplacement") | `PongNavigation.navigate` | Open Easy with items, start, reopen, reset, return to main menu | Old game stops, new left score 0; selection survives replacement, reset and menu return | Pass · selection retained |
| [TC-012.5.1](pong/test/org/comp2059/pong/control/PongOptionsTest.java#L65 "rejectsMissingConfigurationWithoutRetiringCurrentGame") | `PongGameFlow.openGame` | Null mode, difficulty, session options or replacement options | Each throws `NullPointerException`; original game can still start | Pass · null rejected |

| `PongSessionControllerTest` | Method under test | Input | Expected result | Actual result |
| --- | --- | --- | --- | --- |
| [TC-016.1](pong/test/org/comp2059/pong/control/PongSessionControllerTest.java#L25 "keepsRenderingStateReadOnlyAndSessionsIndependent") | `PongSessionController.snapshot` | Save snapshot; move left down and right up for 10 ms; reset second 400 × 200 game | Live y=160/148; saved left y=154, ball (395,209), score 0:0; first right bound stays 787 | Pass · saved y=154 |
| [TC-016.2](pong/test/org/comp2059/pong/control/PongSessionControllerTest.java#L55 "respectsBallAndInputDeadlines") | `PongSessionController.pulse` | Pulse at 2,999 and 3,000 ms; left down 110 ms with repeat, reverse 10 ms, clear | Ball centred then moves 3 px per axis; left y=214 after 100 ms held, then 220, then holds 214 | Pass · 214 at 100 ms |
| [TC-016.3 / TC-012.4.7](pong/test/org/comp2059/pong/control/PongSessionControllerTest.java#L82 "keepsInputActiveDuringTheFullServeWait") | `PongSessionController.pulse` | After first point hold left down; check at 250, 2,999 and 3,000 ms | Paddle moves by 250 ms; ball centred until 3 s, then moves 3 px per axis, total score 1 | Pass · one point |
| [TC-016.4](pong/test/org/comp2059/pong/control/PongSessionControllerTest.java#L103 "resetAndCloseCancelPendingWork") | `PongSessionController.close` | Reset during point wait; start again after 2 s, close with right down held | Reset clears score and wait; fresh serve after 3 s; close freezes positions and rejects input and restart | Pass · reset; close stops play |
| [TC-007.29](pong/test/org/comp2059/pong/control/PongSessionControllerTest.java#L133 "repeatedStartPreservesPendingServe") | `PongSessionController.start` | Start again during post-point wait; pulse after 2,999 and 3,000 ms | Ball centred through 2,999 ms; wait ends at 3 s, total score still 1 | Pass · 3 s, one point |
| [TC-007.27 / TC-007.28](pong/test/org/comp2059/pong/control/PongSessionControllerTest.java#L149 "restartAfterPendingServeSchedulesFreshPoint") | `PongSessionController.reset` | Reset during first wait, advance 2 s, restart and score again | Old wait cleared, score reset; new point starts a separate 3 s wait | Pass · new 3 s wait |
| [TC-015.4](pong/test/org/comp2059/pong/control/PongSessionControllerTest.java#L168 "closingSecondControllerPreservesFirst [1]") | `PongSessionController.close` | First holds left down, second (400 × 200) holds LEFT_UP; close second after 10 ms, advance 10 ms | First moves 6 px more; second frozen with no serve wait and input rejected | Pass · only first moved |
| [TC-015.4](pong/test/org/comp2059/pong/control/PongSessionControllerTest.java#L168 "closingSecondControllerPreservesFirst [2]") | `PongSessionController.close` | First holds left down, second (400 × 200) holds LEFT_DOWN; close second after 10 ms, advance 10 ms | First moves 6 px more; second frozen with no serve wait and input rejected | Pass · only first moved |
| [TC-015.4](pong/test/org/comp2059/pong/control/PongSessionControllerTest.java#L168 "closingSecondControllerPreservesFirst [3]") | `PongSessionController.close` | First holds left down, second (400 × 200) holds RIGHT_UP; close second after 10 ms, advance 10 ms | First moves 6 px more; second frozen with no serve wait and input rejected | Pass · only first moved |
| [TC-015.4](pong/test/org/comp2059/pong/control/PongSessionControllerTest.java#L168 "closingSecondControllerPreservesFirst [4]") | `PongSessionController.close` | First holds left down, second (400 × 200) holds RIGHT_DOWN; close second after 10 ms, advance 10 ms | First moves 6 px more; second frozen with no serve wait and input rejected | Pass · only first moved |

| `PongSessionControllerMovementTest` | Method under test | Input | Expected result | Actual result |
| --- | --- | --- | --- | --- |
| [TC-016.7](pong/test/org/comp2059/pong/control/PongSessionControllerMovementTest.java#L27 "startsWithoutJumpOrRepeatDelay") | `PongSessionController.pulse` | Hold left down; sample on press and after 10, 20 and 100 ms | Left y=154, 160, 166, 214 | Pass · 154 → 214 |
| [TC-016.8](pong/test/org/comp2059/pong/control/PongSessionControllerMovementTest.java#L41 "matchesDistanceAcrossPulseIntervals") | `PongSessionController.pulse` | Hold left down for 200 ms at pulse intervals of 5, 7, 10, 13, 20 or 40 ms | Left y=274 in all six runs | Pass · 274 in all six |
| [TC-016.9](pong/test/org/comp2059/pong/control/PongSessionControllerMovementTest.java#L61 "ignoresRepeatedPresses") | `PongSessionController.press` | Hold left down; repeat twice at 100 ms, continue to 200 ms | Both repeats rejected at y=214; final y=274 | Pass · 274, repeats ignored |
| [TC-016.10](pong/test/org/comp2059/pong/control/PongSessionControllerMovementTest.java#L75 "keepsPlayersIndependentWhenOpposed") | `PongSessionController.pulse` | Use 100 ms phases: left down/right up, add left up, release left down; reset and repeat with right opposed | Only opposed side stops; left resumes to y=154, right resumes to y=214 after reset | Pass · 154 and 214 |
| [TC-016.11](pong/test/org/comp2059/pong/control/PongSessionControllerMovementTest.java#L112 "clearsMovementOnFocusLoss") | `PongSessionController.clearHeldControls` | Left down and right up 100 ms; clear, wait 300 ms, press left down for 10 ms | Left/right stay at 214/94 until new press, then 220/94 | Pass · 220/94 |
| [TC-016.12](pong/test/org/comp2059/pong/control/PongSessionControllerMovementTest.java#L131 "boundsCatchUpAndReversesAtLimit") | `PongSessionController.pulse` | Left down with single 500 ms gap; reset, hold to bottom, then up for 10 ms | Gap gives y=184; boundary y=306, then 300 | Pass · 306 → 300 |
| [TC-008.4 / TC-009.13](pong/test/org/comp2059/pong/control/PongSessionControllerMovementTest.java#L150 "gatesEachDirectionAndMovesOnlyItsPaddle [1]") | `PongSessionController.press` | Press LEFT_UP before start, during play for 10 ms, and after reset | Only active press accepted; left/right y=148/154 through release, other positions and sizes unchanged | Pass · 148/154 |
| [TC-008.4 / TC-009.13](pong/test/org/comp2059/pong/control/PongSessionControllerMovementTest.java#L150 "gatesEachDirectionAndMovesOnlyItsPaddle [2]") | `PongSessionController.press` | Press LEFT_DOWN before start, during play for 10 ms, and after reset | Only active press accepted; left/right y=160/154 through release, other positions and sizes unchanged | Pass · 160/154 |
| [TC-008.4 / TC-009.13](pong/test/org/comp2059/pong/control/PongSessionControllerMovementTest.java#L150 "gatesEachDirectionAndMovesOnlyItsPaddle [3]") | `PongSessionController.press` | Press RIGHT_UP before start, during play for 10 ms, and after reset | Only active press accepted; left/right y=154/148 through release, other positions and sizes unchanged | Pass · 154/148 |
| [TC-008.4 / TC-009.13](pong/test/org/comp2059/pong/control/PongSessionControllerMovementTest.java#L150 "gatesEachDirectionAndMovesOnlyItsPaddle [4]") | `PongSessionController.press` | Press RIGHT_DOWN before start, during play for 10 ms, and after reset | Only active press accepted; left/right y=154/160 through release, other positions and sizes unchanged | Pass · 154/160 |
| [TC-009.10 / TC-009.12 / TC-009.15](pong/test/org/comp2059/pong/control/PongSessionControllerMovementTest.java#L190 "releasingOtherPlayerPreservesHeldMovement [1]") | `PongSessionController.release` | Left up, right up; repeat and release right at 10 ms, run to 20 ms | Left/right y=148/148 then 142/148; repeat ignored | Pass · 142/148 |
| [TC-009.10 / TC-009.12 / TC-009.15](pong/test/org/comp2059/pong/control/PongSessionControllerMovementTest.java#L190 "releasingOtherPlayerPreservesHeldMovement [2]") | `PongSessionController.release` | Left up, right down; repeat and release right at 10 ms, run to 20 ms | Left/right y=148/160 then 142/160; repeat ignored | Pass · 142/160 |
| [TC-009.10 / TC-009.12 / TC-009.15](pong/test/org/comp2059/pong/control/PongSessionControllerMovementTest.java#L190 "releasingOtherPlayerPreservesHeldMovement [3]") | `PongSessionController.release` | Left down, right up; repeat and release right at 10 ms, run to 20 ms | Left/right y=160/148 then 166/148; repeat ignored | Pass · 166/148 |
| [TC-009.10 / TC-009.12 / TC-009.15](pong/test/org/comp2059/pong/control/PongSessionControllerMovementTest.java#L190 "releasingOtherPlayerPreservesHeldMovement [4]") | `PongSessionController.release` | Left down, right down; repeat and release right at 10 ms, run to 20 ms | Left/right y=160/160 then 166/160; repeat ignored | Pass · 166/160 |

| `PongSessionCountdownTest` | Method under test | Input | Expected result | Actual result |
| --- | --- | --- | --- | --- |
| [TC-012.4.6](pong/test/org/comp2059/pong/control/PongSessionCountdownTest.java#L23 "openingWaitAndRepeatedStart") | `PongSessionController.pulse` | Start, advance 2,999 ms, start again and pulse at 3,000 ms | Countdown falls from 3 to 1 with centred ball; ball moves at 3 s | Pass · moved at 3 s |
| [TC-012.4.6 / TC-012.4.11](pong/test/org/comp2059/pong/control/PongSessionCountdownTest.java#L38 "openingLocksPaddlesUntilFreshInput") | `PongSessionController.press` | Press all directions during countdown, then left down and right up after serve; reset and repeat opening | Early input rejected, y=154/154 until fresh presses give 160/148; reset restores lock | Pass · 160/148 |
| [TC-012.4.7](pong/test/org/comp2059/pong/control/PongSessionCountdownTest.java#L69 "pointWaitUsesOneInterval") | `PongSessionController.pulse` | After first point, pulse at +2,999 and +3,000 ms | Centred through 2,999 ms; serve starts at 3 s without a second wait | Pass · one 3 s wait |
| [TC-012.4.8](pong/test/org/comp2059/pong/control/PongSessionCountdownTest.java#L81 "presentationMustWithdrawBeforeServe") | `PongSessionController.completeServePresentation` | Hold serve for SCORE; acknowledge early, then at +5 s with stale and current tokens | Only current token at +5 s releases serve; first horizontal change at most 6 px | Pass · released at +5 s |
| [TC-012.4.9](pong/test/org/comp2059/pong/control/PongSessionCountdownTest.java#L100 "resetCancelsOldPresentation") | `PongSessionController.completeServePresentation` | Hold opening, reset, restart at 6 s; acknowledge old then new token at 9 s | Old token rejected, ball centred; new token releases ball | Pass · old token rejected |
| [TC-012.4.9](pong/test/org/comp2059/pong/control/PongSessionCountdownTest.java#L119 "closeIsFinal") | `PongSessionController.close` | Subscribe, hold serve, close, acknowledge at 10 s, force miss and try to subscribe again | No serve, stale token rejected, no result delivered; new subscription throws `IllegalStateException` | Pass · no late serve |
| [TC-012.4.3 / TC-012.4.4](pong/test/org/comp2059/pong/control/PongSessionCountdownTest.java#L137 "singleGameMatchRequiresFreshRestart") | `PongSessionController.reset` | Force 11 straight points for each side in separate games; try start, then reset and start | 11:0 or 0:11 final at round 11; only reset permits fresh 0:0 countdown, prior winner retained in snapshot | Pass · final at 11 |
| [TC-012.4.9](pong/test/org/comp2059/pong/control/PongSessionCountdownTest.java#L168 "previewContinuesWithoutHumanResultActions") | `PongPreviewController.pulse` | Force two 11:0 demo wins, pulse after each | Demo automatically returns to 0:0 without winner or result; playable left score stays 0 | Pass · demo reset |
| [TC-012.4.5](pong/test/org/comp2059/pong/control/PongSessionCountdownTest.java#L193 "controllerPublishesOnlyToCurrentSubscribers") | `PongSessionController.addRoundObserver` | Subscribe same round observer twice, force miss, detach and force opposite miss | Duplicate rejected, exactly one result received | Pass · one result |
| [TC-012.4.13](pong/test/org/comp2059/pong/control/PongSessionCountdownTest.java#L207 "menuPauseFreezesOpeningDeadline") | `PongSessionController.pause` | Pause twice at 1 s, resume at 11 s; pulse at 12,999 and 13,000 ms | 2 s remain during pause, controls blocked; serve at 13 s | Pass · serve at 13 s |
| [TC-012.4.13](pong/test/org/comp2059/pong/control/PongSessionCountdownTest.java#L226 "menuPauseStopsBallAndDiscardsHeldInput") | `PongSessionController.resume` | Hold left down; pause at 3,010 ms until 20 s, resume twice and advance 10 ms | Ball x and paddle y freeze; no catch-up, only ball moves after 10 ms | Pass · no catch-up |
| [TC-012.4.13](pong/test/org/comp2059/pong/control/PongSessionCountdownTest.java#L248 "menuPausePreservesPointWait") | `PongSessionController.completeServePresentation` | Hold SCORE, pause 1 s after point for 10 s; acknowledge during pause, +12,999 and +13,000 ms | 2 s remain on pause; only +13,000 ms accepted, next pulse starts serve | Pass · accepted at 13 s |
| [TC-012.4.13](pong/test/org/comp2059/pong/control/PongSessionCountdownTest.java#L270 "resetAndCloseCancelMenuPause") | `PongSessionController.close` | Pause, reset and start at 10 s, pause again after serve and close | Fresh serve at 13 s; pause and resume after close throw `IllegalStateException` | Pass · closed calls rejected |

| `ComputerOpponentTest` | Method under test | Input | Expected result | Actual result |
| --- | --- | --- | --- | --- |
| [TC-012.5.2](pong/test/org/comp2059/pong/control/ComputerOpponentTest.java#L23 "delaysTheFirstDecision [1]") | `ComputerOpponent.update` | Easy: fixed sample 0.5; compare 50 ms travel before and at the 110 ms deadline | Speed limit 600 px/s; right y=154 then 124, left y=154 | Pass · right y=124 |
| [TC-012.5.2](pong/test/org/comp2059/pong/control/ComputerOpponentTest.java#L23 "delaysTheFirstDecision [2]") | `ComputerOpponent.update` | Hard: fixed sample 0.5; compare 50 ms travel before and at the 110 ms deadline | Speed limit 600 px/s; right y=154 then 184, left y=154 | Pass · right y=184 |
| [TC-012.5.2](pong/test/org/comp2059/pong/control/ComputerOpponentTest.java#L44 "keepsAimErrorStableDuringAnIncomingFlight") | `ComputerOpponent.update` | Hard: fixed samples 0 and 0.75 on identical flights; two 110 ms updates for sample 0 | Sample 0 targets y=222 twice; sample 0.75 targets 312 | Pass · 222, 222, 312 |
| [TC-012.5.2](pong/test/org/comp2059/pong/control/ComputerOpponentTest.java#L62 "includesBoundedOccasionalMistakes") | `ComputerOpponent.update` | Hard, seed 101: reset on each of 400 flights, observe after 110 ms and 20 ms later | 25 to 55 errors of 90 to under 130 px; others zero, target stable per flight | Pass · within range; stable aim |
| [TC-012.5.2](pong/test/org/comp2059/pong/control/ComputerOpponentTest.java#L87 "easyDoesNotUseHardMisjudgements") | `ComputerOpponent.update` | Easy: fixed samples 0 and 0.75, delay 110 ms | Both target y=80 | Pass · both at 80 |
| [TC-012.5.2](pong/test/org/comp2059/pong/control/ComputerOpponentTest.java#L100 "cannotInstantlyReadAChangedTrajectory") | `ComputerOpponent.update` | Hard: switch to (400,350), velocity (3,3); sample after 10 ms, then wait 110 ms | Target stays 312 for 109,999,999 ns after the new observation, then becomes 101 | Pass · 312 → 101 |
| [TC-012.5.2](pong/test/org/comp2059/pong/control/ComputerOpponentTest.java#L119 "preservesHumanSpeedAndBoundsComputerTravel [1]") | `GameSession.advanceHeldControls` | Easy, stationary ball: hold both paddles down for 50 ms, then 100 more such steps | Both reach y=184 after 50 ms and stop at 306 | Pass · 184 → 306 |
| [TC-012.5.2](pong/test/org/comp2059/pong/control/ComputerOpponentTest.java#L119 "preservesHumanSpeedAndBoundsComputerTravel [2]") | `GameSession.advanceHeldControls` | Hard, stationary ball: hold both paddles down for 50 ms, then 100 more such steps | Both reach y=184 after 50 ms and stop at 306 | Pass · 184 → 306 |
| [TC-012.5.3](pong/test/org/comp2059/pong/control/ComputerOpponentTest.java#L134 "separatesHumanAndComputerInput") | `PongSessionController.press` | Hard, no countdown: press both right directions and left down, run 50 ms, clear and pause for 10 s | Right commands rejected, left accepted; left y=184, right stays 154 | Pass · left only |
| [TC-012.7.4](pong/test/org/comp2059/pong/control/ComputerOpponentTest.java#L159 "freezesAndClearsEffectsWithControllerLifetime") | `PongSessionController.close` | Local: left Grow and right Fast; pause 10 s, resume and close | Grow timer frozen; close restores height 110, clears Fast and blocks input | Pass · height 110 |
| [TC-012.5.5](pong/test/org/comp2059/pong/control/ComputerOpponentTest.java#L185 "delaysPickupDecisionsAndDistinguishesTheirEffects") | `ComputerOpponent.update` | Hard, outgoing ball: Grow at (650,300) or Shrink at (650,209) | Target 209.5 before 110 ms, then 300 for Grow or at least 79 px from Shrink | Pass · delayed retarget |

| `PickupSteeringTest` | Method under test | Input | Expected result | Actual result |
| --- | --- | --- | --- | --- |
| [TC-012.5.5](pong/test/org/comp2059/pong/control/PickupSteeringTest.java#L20 "leavesTheBallTargetAloneWithoutAnItem") | `PickupSteering.target` | No item; target 250 | Target stays 250 | Pass · y=250 |
| [TC-012.5.5](pong/test/org/comp2059/pong/control/PickupSteeringTest.java#L27 "ignoresItemsTravellingTowardsTheOtherPlayer [1]") | `PickupSteering.target` | Left paddle targets 250; Grow at (650,300) moving right | Target stays 250 | Pass · y=250 |
| [TC-012.5.5](pong/test/org/comp2059/pong/control/PickupSteeringTest.java#L27 "ignoresItemsTravellingTowardsTheOtherPlayer [2]") | `PickupSteering.target` | Right paddle targets 250; Grow at (140,300) moving left | Target stays 250 | Pass · y=250 |
| [TC-012.5.5](pong/test/org/comp2059/pong/control/PickupSteeringTest.java#L35 "followsReachableBuffsWithTimeToReturn [1]") | `PickupSteering.target` | Grow at (650,300) | Target moves to 300 | Pass · y=300 |
| [TC-012.5.5](pong/test/org/comp2059/pong/control/PickupSteeringTest.java#L35 "followsReachableBuffsWithTimeToReturn [2]") | `PickupSteering.target` | Fast at (650,300) | Target moves to 300 | Pass · y=300 |
| [TC-012.5.5](pong/test/org/comp2059/pong/control/PickupSteeringTest.java#L43 "doesNotChaseAnUnreachableBuff [1]") | `PickupSteering.target` | Grow at (760,30) | Target stays 209 | Pass · y=209 |
| [TC-012.5.5](pong/test/org/comp2059/pong/control/PickupSteeringTest.java#L43 "doesNotChaseAnUnreachableBuff [2]") | `PickupSteering.target` | Fast at (760,30) | Target stays 209 | Pass · y=209 |
| [TC-012.5.5](pong/test/org/comp2059/pong/control/PickupSteeringTest.java#L50 "rejectsABuffWhenTheBallIsAlreadyAnImmediateThreat") | `PickupSteering.target` | Ball vx=6 towards right; Grow at (650,300) | Target stays 209 | Pass · y=209 |
| [TC-012.5.5](pong/test/org/comp2059/pong/control/PickupSteeringTest.java#L60 "safelyAvoidsEitherDebuffWithLegalPaddleTravel [1]") | `PickupSteering.target` | Shrink at (650,209) | Target between 58 and 361, at least 79 px from 209 | Pass · gap ≥79 px |
| [TC-012.5.5](pong/test/org/comp2059/pong/control/PickupSteeringTest.java#L60 "safelyAvoidsEitherDebuffWithLegalPaddleTravel [2]") | `PickupSteering.target` | Slow at (650,209) | Target between 58 and 361, at least 79 px from 209 | Pass · gap ≥79 px |
| [TC-012.5.5](pong/test/org/comp2059/pong/control/PickupSteeringTest.java#L70 "acceptsADebuffRatherThanAbandonAnUrgentBall [1]") | `PickupSteering.target` | Ball vx=6 towards right; Shrink at (650,209) | Target stays 209 | Pass · y=209 |
| [TC-012.5.5](pong/test/org/comp2059/pong/control/PickupSteeringTest.java#L70 "acceptsADebuffRatherThanAbandonAnUrgentBall [2]") | `PickupSteering.target` | Ball vx=6 towards right; Slow at (650,209) | Target stays 209 | Pass · y=209 |
| [TC-012.5.5](pong/test/org/comp2059/pong/control/PickupSteeringTest.java#L79 "choosesTheLegalSideOfAnEdgePickup") | `PickupSteering.target` | Ball at (80,100), vx=3; target 100, Shrink at (650,15) | Target stays 100, already clear of item | Pass · y=100 |
| [TC-012.5.5](pong/test/org/comp2059/pong/control/PickupSteeringTest.java#L89 "doesNotAttemptALateImpossibleDodge") | `PickupSteering.target` | Slow at (760,209) | Target stays 209 | Pass · y=209 |
| [TC-012.5.5](pong/test/org/comp2059/pong/control/PickupSteeringTest.java#L96 "releasesAvoidanceOnlyAfterTheItemHasClearedThePaddle") | `PickupSteering.target` | Stationary ball, paddle up 150 ms; Slow at y=209, x=780 then 798, no delay | Target 119 until item clears, then 209 | Pass · 119 → 209 |
| [TC-012.5.5](pong/test/org/comp2059/pong/control/PickupSteeringTest.java#L109 "doesNotCrossADebuffOnTheWayToAnOtherwiseSafeTarget") | `PickupSteering.target` | Stationary ball, shrunken paddle down 300 ms, Slow at (780,300), no delay | Target stays at current paddle centre | Pass · centre retained |
| [TC-012.5.5](pong/test/org/comp2059/pong/control/PickupSteeringTest.java#L123 "usesTheSameRulesForTheLeftPreviewPlayer") | `PickupSteering.target` | Left, 600 px/s, no delay; ball (80,209), vx=3; Grow (140,300) then Slow (140,209) | Target 300 for Grow, at least 79 px from Slow | Pass · buff and hazard distinguished |

| `PongPreviewControllerTest` | Method under test | Input | Expected result | Actual result |
| --- | --- | --- | --- | --- |
| [TC-012.8.2](pong/test/org/comp2059/pong/control/PongPreviewControllerTest.java#L22 "rotatesAtTheExactDeadline") | `PongPreviewController.pulse` | Start again 1 ns before 20 s; sample at 20 s and 40 s | Plain until 20 s, items at 20 s, plain at 40 s, still running | Pass · 20 s switches |
| [TC-012.8.2](pong/test/org/comp2059/pong/control/PongPreviewControllerTest.java#L41 "preservesPausedVariantState") | `PongPreviewController.pulse` | Stationary ball, random spawns disabled; give left Grow just before hiding at 40 s, resume at 60 s | Same session; timer stays unchanged while hidden, then decreases by only 10 ms | Pass · 10 ms used |
| [TC-012.8.2](pong/test/org/comp2059/pong/control/PongPreviewControllerTest.java#L75 "usesTheCompletePickupAndReboundRules") | `PongPreviewController.pulse` | Items, seed 1: stationary ball; force a spawn, set item y=209, wait 330 ticks, then hit with horizontal speed 3 | Fast caught without changing vx=0; next hit gives horizontal speed 4.95 and spends charge | Pass · 4.95 on hit |
| [TC-019.15](pong/test/org/comp2059/pong/control/PongPreviewControllerTest.java#L109 "allowsAnIncidentalMovingDebuff") | `PongPreviewController.pulse` | Stationary ball; Slow towards right from (650,209), 150 ticks | Item gone, right paddle holds Slow | Pass · Slow armed |
| [TC-012.8.3](pong/test/org/comp2059/pong/control/PongPreviewControllerTest.java#L135 "closesBothOwnedGames") | `PongPreviewController.close` | Switch to items at 20 s, close twice, try to restart all controllers | Both variants stopped, no item or left charge; all starts rejected | Pass · both stopped |
| [TC-019.15](pong/test/org/comp2059/pong/control/PongPreviewControllerTest.java#L157 "manualSelectionAndHiddenCourtPreserveTheVisibleClock") | `PongPreviewController.selectVariant` | Hide powered preview after 10 ms, select plain and show at 20 s | Active time frozen while hidden; plain until 40 s, then powered | Pass · powered at 40 s |
| [TC-019.15](pong/test/org/comp2059/pong/control/PongPreviewControllerTest.java#L173 "offPathUsefulItemsDoNotChangeTracking") | `PongPreviewController.pulse` | Stationary ball; Grow towards right from (650,70), 100 ticks | Right paddle stays at original y without a size effect | Pass · no detour |
| [TC-019.18](pong/test/org/comp2059/pong/control/PongPreviewControllerTest.java#L190 "liveDemonstrationsUseMovingPaddleResponse [1]") | `PongPreviewController.pulse` | Plain: ball at (80,180), then (22,180), velocity (−3,0), one tick each | Rebound to right with vy=−1.5 | Pass · vy=−1.5 |
| [TC-019.18](pong/test/org/comp2059/pong/control/PongPreviewControllerTest.java#L190 "liveDemonstrationsUseMovingPaddleResponse [2]") | `PongPreviewController.pulse` | Powered: ball at (80,180), then (22,180), velocity (−3,0), one tick each | Rebound to right with vy=−1.5 | Pass · vy=−1.5 |

</details>

<details>
<summary>5.4.4 Breakout, cooperation and Boss (65)</summary>

| Test class | Test-plan cases | Shared setup and notation |
| --- | --- | --- |
| [`BreakoutControllerTest`](pong/test/org/comp2059/pong/breakout/BreakoutControllerTest.java) | TC-018.18–TC-018.21; TC-018.23 | Each test starts a new encounter with items enabled and advances it at set times. Paddle centres start at y=209.5. |
| [`BreakoutSessionTest`](pong/test/org/comp2059/pong/breakout/BreakoutSessionTest.java) | TC-018.1–TC-018.17; TC-018.22; TC-018.28–TC-018.30; TC-018.40; TC-018.42; TC-019.18 | 790 × 419 court, three shared lives, items on except the second game in `isolation` and `corePickups`, and the boundary check `pressingAgainstEncounterBoundaryAddsNoMotion`. Timed loops use 10 ms steps. Paddle y is the centre; ball velocities are in pixels per second. |
| [`BreakoutPreviewControllerTest`](pong/test/org/comp2059/pong/breakout/BreakoutPreviewControllerTest.java) | TC-019.15; TC-019.18 | Each home preview has its own encounter model. Tests supply the frame times. |

| `BreakoutControllerTest` | Method under test | Input | Expected result | Actual result |
| --- | --- | --- | --- | --- |
| [TC-018.18](pong/test/org/comp2059/pong/breakout/BreakoutControllerTest.java#L13 "heldInput") | `BreakoutController.pulse` | Co-op: hold both rear directions and front down for 100 ms; release both downs for 10 ms, then all keys | Rear/front y=209.5/239.5, then 203.5/239.5; rear stays put after release | Pass · 203.5/239.5 |
| [TC-018.19](pong/test/org/comp2059/pong/breakout/BreakoutControllerTest.java#L39 "pause") | `BreakoutController.pulse` | Pause at 10 ms; pulse at 10 s; resume and pulse at 20 s and 20.01 s | Countdown unchanged through first resumed pulse, then 10 ms shorter | Pass · 10 ms elapsed |
| [TC-018.20](pong/test/org/comp2059/pong/breakout/BreakoutControllerTest.java#L59 "disposal") | `BreakoutController.close` | Close twice, send input, pulse and resume | CLOSED, rear y=209.5, no result | Pass · closed, no result |
| [TC-018.21](pong/test/org/comp2059/pong/breakout/BreakoutControllerTest.java#L78 "monotonic") | `BreakoutController.pulse` | Hold rear down; pulse at 100, 90 and 110 ms | Only 10 ms of travel: rear y=215.5 | Pass · y=215.5 |
| [TC-018.23](pong/test/org/comp2059/pong/breakout/BreakoutControllerTest.java#L93 "serveClearsInput") | `BreakoutController.pulse` | Press down during countdown; later hold down through a miss at x=−5 and resume play | First input leaves y=209.5; miss starts serve and clears held movement | Pass · held input cleared |

| `BreakoutSessionTest` | Method under test | Input | Expected result | Actual result |
| --- | --- | --- | --- | --- |
| [TC-018.1](pong/test/org/comp2059/pong/breakout/BreakoutSessionTest.java#L22 "opening") | `BreakoutSession.advance` | Co-op: hold rear down and front up for 2.99 s, then 10 ms | 24 bricks, 3 lives, 20 HP; ball x and rear y fixed until play starts at 3 s | Pass · starts at 3 s |
| [TC-018.2](pong/test/org/comp2059/pong/breakout/BreakoutSessionTest.java#L39 "cooperativeMovement") | `BreakoutSession.advance` | Rear down and front up for 50 ms, then 2 s | Paddles at x=30/80 reach y=239.5/179.5 at 50 ms and stay inside court | Pass · 239.5/179.5 |
| [TC-018.3](pong/test/org/comp2059/pong/breakout/BreakoutSessionTest.java#L57 "miss") | `BreakoutSession.advance` | Co-op: miss left at (−5,10) with Grow, Fast, a projectile and a pickup | 2 lives, SERVING; effects, projectile and pickup cleared; speed scale 1 | Pass · 2 lives, clean serve |
| [TC-018.4](pong/test/org/comp2059/pong/breakout/BreakoutSessionTest.java#L80 "progression [1]") | `BreakoutSession.advance` | Solo: start with 2 lives and Grow; leave one brick per shield and hit it | Phase 2: 22 bricks, 10 points, 3 lives, Grow cleared; phase 3: 20 points, 20 HP, no bricks, SERVING | Pass · 20 points, 20 HP |
| [TC-018.4](pong/test/org/comp2059/pong/breakout/BreakoutSessionTest.java#L80 "progression [2]") | `BreakoutSession.advance` | Co-op: start with 2 lives and Grow; leave one brick per shield and hit it | Phase 2: 22 bricks, 10 points, 3 lives, Grow cleared; phase 3: 20 points, 20 HP, no bricks, SERVING | Pass · 20 points, 20 HP |
| [TC-018.5](pong/test/org/comp2059/pong/breakout/BreakoutSessionTest.java#L102 "shieldedBoss") | `BreakoutSession.advance` | Hit shielded core at 420 px/s | Rebound to left, health stays at 20 | Pass · 20 HP retained |
| [TC-018.6](pong/test/org/comp2059/pong/breakout/BreakoutSessionTest.java#L113 "coreDamage [1]") | `BreakoutSession.advance` | Exposed core at 20 HP; hit at 0.5× speed | 19 HP after one hit | Pass · 19 HP |
| [TC-018.6](pong/test/org/comp2059/pong/breakout/BreakoutSessionTest.java#L113 "coreDamage [2]") | `BreakoutSession.advance` | Exposed core at 20 HP; hit at 1× speed | 19 HP after one hit | Pass · 19 HP |
| [TC-018.6](pong/test/org/comp2059/pong/breakout/BreakoutSessionTest.java#L113 "coreDamage [3]") | `BreakoutSession.advance` | Exposed core at 20 HP; hit at 1.5× speed | 18 HP after one hit | Pass · 18 HP |
| [TC-018.7](pong/test/org/comp2059/pong/breakout/BreakoutSessionTest.java#L125 "victory") | `BreakoutSession.advance` | Hit 1 HP core at 460 points; update for 1 s and close twice | WON at 0 HP; same 460-point victory result survives cleanup | Pass · won, 460 points |
| [TC-018.8](pong/test/org/comp2059/pong/breakout/BreakoutSessionTest.java#L147 "lossAndAbandonment") | `BreakoutSession.advance` | Miss at (−5,10) three times; close a separate new session | Lives fall 3 to 0; LOST with defeat result; abandoned game has no result | Pass · lost at 0 lives |
| [TC-018.9](pong/test/org/comp2059/pong/breakout/BreakoutSessionTest.java#L168 "telegraph") | `BreakoutSession.advance` | Phase 2: stationary ball, run 3.8 s, pause 3 s, resume for 990 ms then 10 ms | Warning lane freezes; no shot at 990 ms, one at 1 s and warning clears | Pass · one shot at 1 s |
| [TC-018.10](pong/test/org/comp2059/pong/breakout/BreakoutSessionTest.java#L192 "hazards [1]") | `BreakoutSession.advance` | Two projectiles 1 px beyond rear paddle; advance 50 ms | 2 shared lives; both projectiles cleared | Pass · 2 lives |
| [TC-018.10](pong/test/org/comp2059/pong/breakout/BreakoutSessionTest.java#L192 "hazards [2]") | `BreakoutSession.advance` | Two projectiles 1 px beyond front paddle; advance 50 ms | 2 shared lives; both projectiles cleared | Pass · 2 lives |
| [TC-018.11](pong/test/org/comp2059/pong/breakout/BreakoutSessionTest.java#L208 "collector [1]") | `BreakoutSession.advance` | Co-op: Grow at front paddle edge, y=290; paddle centres 90/300 | Grow on front; pickup removed, rear unaffected | Pass · front grew |
| [TC-018.11](pong/test/org/comp2059/pong/breakout/BreakoutSessionTest.java#L208 "collector [2]") | `BreakoutSession.advance` | Co-op: Shrink at front paddle edge, y=290; paddle centres 90/300 | Shrink on front; pickup removed, rear unaffected | Pass · front shrank |
| [TC-018.11](pong/test/org/comp2059/pong/breakout/BreakoutSessionTest.java#L208 "collector [3]") | `BreakoutSession.advance` | Co-op: Fast at front paddle edge, y=290; paddle centres 90/300 | Front rebound spends Fast at 1.5×; pickup removed, rear unaffected | Pass · front 1.5× |
| [TC-018.11](pong/test/org/comp2059/pong/breakout/BreakoutSessionTest.java#L208 "collector [4]") | `BreakoutSession.advance` | Co-op: Slow at front paddle edge, y=290; paddle centres 90/300 | Front rebound spends Slow at 0.5×; pickup removed, rear unaffected | Pass · front 0.5× |
| [TC-018.12](pong/test/org/comp2059/pong/breakout/BreakoutSessionTest.java#L230 "fastBudget") | `BreakoutSession.advance` | Fast from (100,210) towards bricks at x=110,130,150,600; advance 10 then 40 ms | 10 then 20 points; two impacts, bricks at 150 and 600 remain, vx=−420, the shot effect ends | Pass · 20 points |
| [TC-018.12](pong/test/org/comp2059/pong/breakout/BreakoutSessionTest.java#L263 "fastReturnBudget [1]") | `BreakoutSession.advance` | A Fast shot breaks one brick; the rear paddle returns the ball without a new charge before it reaches bricks at x=130 and 150 | The Fast flight timer loses 10 ms; 20 points, two bricks left; vx=−420, the shot effect ends | Pass · 20 points |
| [TC-018.12](pong/test/org/comp2059/pong/breakout/BreakoutSessionTest.java#L263 "fastReturnBudget [2]") | `BreakoutSession.advance` | A Fast shot breaks one brick; the front paddle returns the ball without a new charge before it reaches bricks at x=130 and 150 | The Fast flight timer loses 10 ms; 20 points, two bricks left; vx=−420, the shot effect ends | Pass · 20 points |
| [TC-018.12](pong/test/org/comp2059/pong/breakout/BreakoutSessionTest.java#L263 "fastReturnBudget [3]") | `BreakoutSession.advance` | A Fast shot breaks one brick; the rear paddle returns the ball with a fresh Fast charge before it reaches bricks at x=130 and 150 | The Fast flight timer resets to 6 s; 30 points, one brick left; vx=−420, the shot effect ends | Pass · 30 points |
| [TC-018.12](pong/test/org/comp2059/pong/breakout/BreakoutSessionTest.java#L263 "fastReturnBudget [4]") | `BreakoutSession.advance` | A Fast shot breaks one brick; the front paddle returns the ball with a fresh Fast charge before it reaches bricks at x=130 and 150 | The Fast flight timer resets to 6 s; 30 points, one brick left; vx=−420, the shot effect ends | Pass · 30 points |
| [TC-018.13](pong/test/org/comp2059/pong/breakout/BreakoutSessionTest.java#L302 "slowBrickContact") | `BreakoutSession.advance` | Slow at (592,125), vx=210; strike lone brick at x=600 | No destruction, points or drop; stay in phase 1, vx=−420, the shot effect ends | Pass · 0 points |
| [TC-018.40](pong/test/org/comp2059/pong/breakout/BreakoutSessionTest.java#L326 "flightExpiry [1]") | `BreakoutSession.advance` | Vertical flight at 0.5× for 5.99 s; pause 2 s, resume for 10 ms | 10 ms left throughout pause; expires at 6 active seconds, speed 420, direction retained | Pass · speed 420 at 6 s |
| [TC-018.40](pong/test/org/comp2059/pong/breakout/BreakoutSessionTest.java#L326 "flightExpiry [2]") | `BreakoutSession.advance` | Vertical flight at 1.5× for 5.99 s; pause 2 s, resume for 10 ms | 10 ms left throughout pause; expires at 6 active seconds, speed 420, direction retained | Pass · speed 420 at 6 s |
| [TC-018.14](pong/test/org/comp2059/pong/breakout/BreakoutSessionTest.java#L350 "flightPersists") | `BreakoutSession.advance` | Fast flight with 2 s left; the rear paddle returns the ball without a new charge | Still 1.5×; more than 1.9 s but less than 2 s left | Pass · 1.5× retained |
| [TC-018.15](pong/test/org/comp2059/pong/breakout/BreakoutSessionTest.java#L363 "isolation") | `BreakoutSession.snapshot` | Save co-op snapshot, grow rear and move; try clearing saved bricks; open solo game | Saved rear top y=155.5, no size effect, bricks read-only; solo has 1 paddle, 24 bricks, score 0 | Pass · snapshot unchanged |
| [TC-018.16](pong/test/org/comp2059/pong/breakout/BreakoutSessionTest.java#L381 "bounded") | `BreakoutSession.advance` | Stationary at (678,50); move down for `Long.MAX_VALUE` ns, then pass −1 ns | The call finishes within 1 s, y=239.5 and ball x stays finite; negative time throws `IllegalArgumentException` | Pass · bounded, negative rejected |
| [TC-018.17](pong/test/org/comp2059/pong/breakout/BreakoutSessionTest.java#L396 "roundedCorner") | `BreakoutContact.Sweep.against` | Radius 6 vs 40 × 20 brick at (100,100): approach from (93,94) and (90,96); retreat from (94,100) | Miss, then hit with both normal components negative, then miss | Pass · miss, hit, miss |
| [TC-018.22](pong/test/org/comp2059/pong/breakout/BreakoutSessionTest.java#L414 "corePickups") | `BreakoutSession.advance` | Phase 3, stationary ball, clear hazards; items on for 4 × 6 s, then off in a fresh game for 6 s | Grow, Shrink, Fast, Slow in sequence; no pickup with items off | Pass · 4 types, none when off |
| [TC-018.42](pong/test/org/comp2059/pong/breakout/BreakoutSessionTest.java#L446 "phaseLifeReward [1]") | `BreakoutSession.advance` | Solo and co-op: phase 1, 1 life; break the only brick, pause and resume | Serving in phase 2, 10 points; shared lives settle at 2 once | Pass · 2 lives |
| [TC-018.42](pong/test/org/comp2059/pong/breakout/BreakoutSessionTest.java#L446 "phaseLifeReward [2]") | `BreakoutSession.advance` | Solo and co-op: phase 1, 2 lives; break the only brick, pause and resume | Serving in phase 2, 10 points; shared lives settle at 3 once | Pass · 3 lives |
| [TC-018.42](pong/test/org/comp2059/pong/breakout/BreakoutSessionTest.java#L446 "phaseLifeReward [3]") | `BreakoutSession.advance` | Solo and co-op: phase 1, 3 lives; break the only brick, pause and resume | Serving in phase 2, 10 points; shared lives settle at 3 once | Pass · 3 lives |
| [TC-018.42](pong/test/org/comp2059/pong/breakout/BreakoutSessionTest.java#L446 "phaseLifeReward [4]") | `BreakoutSession.advance` | Solo and co-op: phase 2, 1 life; break the only brick, pause and resume | Serving in phase 3, 10 points; shared lives settle at 2 once | Pass · 2 lives |
| [TC-018.42](pong/test/org/comp2059/pong/breakout/BreakoutSessionTest.java#L446 "phaseLifeReward [5]") | `BreakoutSession.advance` | Solo and co-op: phase 2, 2 lives; break the only brick, pause and resume | Serving in phase 3, 10 points; shared lives settle at 3 once | Pass · 3 lives |
| [TC-018.42](pong/test/org/comp2059/pong/breakout/BreakoutSessionTest.java#L446 "phaseLifeReward [6]") | `BreakoutSession.advance` | Solo and co-op: phase 2, 3 lives; break the only brick, pause and resume | Serving in phase 3, 10 points; shared lives settle at 3 once | Pass · 3 lives |
| [TC-018.42](pong/test/org/comp2059/pong/breakout/BreakoutSessionTest.java#L446 "phaseLifeReward [7]") | `BreakoutSession.advance` | Solo and co-op: phase 3, 1 life; defeat 1 HP core, pause and resume | Capture the win with 1 life before the single phase-clear reward raises shared lives to 2; closing preserves the recorded value | Pass · 1 recorded, 2 live |
| [TC-018.42](pong/test/org/comp2059/pong/breakout/BreakoutSessionTest.java#L446 "phaseLifeReward [8]") | `BreakoutSession.advance` | Solo and co-op: phase 3, 2 lives; defeat 1 HP core, pause and resume | Capture the win with 2 lives before the single phase-clear reward raises shared lives to 3; closing preserves the recorded value | Pass · 2 recorded, 3 live |
| [TC-018.42](pong/test/org/comp2059/pong/breakout/BreakoutSessionTest.java#L446 "phaseLifeReward [9]") | `BreakoutSession.advance` | Solo and co-op: phase 3, 3 lives; defeat 1 HP core, pause and resume | Capture the win with 3 lives before the single phase-clear reward leaves shared lives at 3; closing preserves the recorded value | Pass · 3 recorded, 3 live |
| [TC-018.29](pong/test/org/comp2059/pong/breakout/BreakoutSessionTest.java#L485 "missAndRightWall [1]") | `BreakoutSession.advance` | Co-op: (−5,10), vx=−420; 50 ms | 2 lives, SERVING | Pass · 2 lives |
| [TC-018.29](pong/test/org/comp2059/pong/breakout/BreakoutSessionTest.java#L485 "missAndRightWall [2]") | `BreakoutSession.advance` | Co-op: (783,10), vx=420; 50 ms | 3 lives, PLAYING, vx negative | Pass · 3 lives |
| [TC-018.30](pong/test/org/comp2059/pong/breakout/BreakoutSessionTest.java#L500 "alternatingAttacks") | `BreakoutSession.advance` | Phase 2 co-op: paddles at y=100/300, stationary ball; two 3.8 s waits plus 1 s warnings | Targets y=100 then 300, one left-moving projectile each time | Pass · 100 → 300 |
| [TC-018.28](pong/test/org/comp2059/pong/breakout/BreakoutSessionTest.java#L525 "rightReturnPassesFront") | `BreakoutSession.advance` | Co-op: start between paddles at x=60, vx=420, vy=0; two 50 ms steps | x exceeds 90, vx remains 420, 3 lives | Pass · vx=420 |
| [TC-019.18](pong/test/org/comp2059/pong/breakout/BreakoutSessionTest.java#L574 "movingPaddleDeflectsInEveryEncounter [1]") | `BreakoutSession.advance` | Solo phase 1: rear moves up 6 px vs stationary, hit 20 px below centre | vy decreases; vx positive, speed at most 420, score unchanged | Pass · vy fell |
| [TC-019.18](pong/test/org/comp2059/pong/breakout/BreakoutSessionTest.java#L574 "movingPaddleDeflectsInEveryEncounter [2]") | `BreakoutSession.advance` | Solo phase 2: rear moves down 6 px vs stationary, hit 20 px below centre | vy increases; vx positive, speed at most 420, score unchanged | Pass · vy rose |
| [TC-019.18](pong/test/org/comp2059/pong/breakout/BreakoutSessionTest.java#L574 "movingPaddleDeflectsInEveryEncounter [3]") | `BreakoutSession.advance` | Solo phase 3: rear moves up 6 px vs stationary, hit 20 px below centre | vy decreases; vx positive, speed at most 420, score unchanged | Pass · vy fell |
| [TC-019.18](pong/test/org/comp2059/pong/breakout/BreakoutSessionTest.java#L574 "movingPaddleDeflectsInEveryEncounter [4]") | `BreakoutSession.advance` | Co-op phase 1: rear moves down 6 px vs stationary, hit 20 px below centre | vy increases; vx positive, speed at most 420, score unchanged | Pass · vy rose |
| [TC-019.18](pong/test/org/comp2059/pong/breakout/BreakoutSessionTest.java#L574 "movingPaddleDeflectsInEveryEncounter [5]") | `BreakoutSession.advance` | Co-op phase 1: front moves up 6 px vs stationary, hit 20 px below centre | vy decreases; vx positive, speed at most 420, score unchanged | Pass · vy fell |
| [TC-019.18](pong/test/org/comp2059/pong/breakout/BreakoutSessionTest.java#L574 "movingPaddleDeflectsInEveryEncounter [6]") | `BreakoutSession.advance` | Co-op phase 3: front moves down 6 px vs stationary, hit 20 px below centre | vy increases; vx positive, speed at most 420, score unchanged | Pass · vy rose |
| [TC-019.18](pong/test/org/comp2059/pong/breakout/BreakoutSessionTest.java#L584 "encounterCarryRetainsShotScaling [1]") | `BreakoutSession.advance` | Solo phase 3: Fast return, rear moves up 6 px vs stationary at same impact point | Change in vy=−225, multiplier 1.5×, speed at most 630, score unchanged | Pass · Δvy=−225 |
| [TC-019.18](pong/test/org/comp2059/pong/breakout/BreakoutSessionTest.java#L584 "encounterCarryRetainsShotScaling [2]") | `BreakoutSession.advance` | Solo phase 3: Slow return, rear moves up 6 px vs stationary at same impact point | Change in vy=−75, multiplier 0.5×, speed at most 210, score unchanged | Pass · Δvy=−75 |
| [TC-019.18](pong/test/org/comp2059/pong/breakout/BreakoutSessionTest.java#L592 "pressingAgainstEncounterBoundaryAddsNoMotion") | `BreakoutSession.advance` | Paddle centre y=54, ball (47,74) moving left; hold up vs idle for 10 ms | Both velocity components match the stationary return | Pass · no extra motion |

| `BreakoutPreviewControllerTest` | Method under test | Input | Expected result | Actual result |
| --- | --- | --- | --- | --- |
| [TC-019.15](pong/test/org/comp2059/pong/breakout/BreakoutPreviewControllerTest.java#L13 "coreSlideUsesRealCoreAndOnlyTheVisibleModelAdvances") | `BreakoutPreviewController.pulse` | Expose solo core, run 20 ms, hide until 50 s, show at 60 s | Phase 3, no bricks, 20 HP; hidden ball x and clock freeze, no catch-up | Pass · 20 HP, no catch-up |
| [TC-019.15](pong/test/org/comp2059/pong/breakout/BreakoutPreviewControllerTest.java#L26 "shieldModesHaveThePlayableFormationAndCooperativePaddles") | `BreakoutPreviewController.snapshot` | Open solo and co-op shield demos; close co-op | Solo: 24 bricks, one paddle; co-op: two at x=30 and 80, then CLOSED | Pass · one vs two paddles |
| [TC-019.15](pong/test/org/comp2059/pong/breakout/BreakoutPreviewControllerTest.java#L35 "autopilotDodgesWarningAndApproachingBulletButDoesNotChaseItems") | `BreakoutPreviewController.target` | Set the ball-tracking target to the paddle centre; add off-path Grow, then a warning or projectile at that height | Target shifts by at least 71 px for warning or incoming projectile only | Pass · shift ≥71 px |
| [TC-019.15](pong/test/org/comp2059/pong/breakout/BreakoutPreviewControllerTest.java#L54 "actualPickupHasAStableCollectionSequence") | `BreakoutSession.advance` | Solo: Grow at (35,197); two 10 ms updates | Grow on rear; both snapshots retain pickup sequence 1 | Pass · sequence 1 |
| [TC-019.18](pong/test/org/comp2059/pong/breakout/BreakoutPreviewControllerTest.java#L67 "liveEncounterDemonstrationsUseActualPaddleMotion [1]") | `BreakoutPreviewController.pulse` | Solo shield: ball (47,180), velocity (−420,0); pulse after 10 ms | Rightward rebound with lower vertical velocity than a stationary hit | Pass · lower vy |
| [TC-019.18](pong/test/org/comp2059/pong/breakout/BreakoutPreviewControllerTest.java#L67 "liveEncounterDemonstrationsUseActualPaddleMotion [2]") | `BreakoutPreviewController.pulse` | Co-op shield: ball (47,180), velocity (−420,0); pulse after 10 ms | Rightward rebound with lower vertical velocity than a stationary hit | Pass · lower vy |
| [TC-019.18](pong/test/org/comp2059/pong/breakout/BreakoutPreviewControllerTest.java#L67 "liveEncounterDemonstrationsUseActualPaddleMotion [3]") | `BreakoutPreviewController.pulse` | Solo core: ball (47,180), velocity (−420,0); pulse after 10 ms | Rightward rebound with lower vertical velocity than a stationary hit | Pass · lower vy |

</details>

<details>
<summary>5.4.5 JavaFX, menus and sound (37)</summary>

| Test class | Test-plan cases | Shared setup and notation |
| --- | --- | --- |
| [`FxInputAdapterTest`](pong/test/org/comp2059/pong/fx/FxInputAdapterTest.java) | TC-017.3; TC-019.13 | Tests send generated JavaFX key events to a test input object and count its input calls and refreshes. |
| [`BackgroundSettingsTest`](pong/test/org/comp2059/pong/fx/BackgroundSettingsTest.java) | TC-019.6; TC-019.8 | Each test uses a temporary `settings.properties` file. |
| [`PresentationSettingsTest`](pong/test/org/comp2059/pong/fx/PresentationSettingsTest.java) | TC-019.8; TC-019.13 | Each case starts with a separate temporary preferences file. |
| [`BackgroundContrastTest`](pong/test/org/comp2059/pong/fx/BackgroundContrastTest.java) | TC-019.9 | Compute relative luminance from theme and menu colours, independently of screen rendering. |
| [`UiTextTest`](pong/test/org/comp2059/pong/fx/UiTextTest.java) | TC-019.11; TC-020.1 | Translate fixed labels and messages containing changing values, using the language setting. |
| [`PongArtworkTest`](pong/test/org/comp2059/pong/fx/PongArtworkTest.java) | TC-019.15 | Transform a 790 × 419 Classic court. Compare the centre, opposite corners and outer paddle gaps to a tolerance of 1e-9. |
| [`CourtEffectsTest`](pong/test/org/comp2059/pong/fx/CourtEffectsTest.java) | TC-018.32 | A fresh effects object receives ball positions, contact snapshots and simulated time. |
| [`GameSoundsTest`](pong/test/org/comp2059/pong/fx/GameSoundsTest.java) | TC-019.14 | A list records requested cues from snapshots without using an audio device. Pickup sequence numbers count completed item collections. |
| [`SoundPlayerTest`](pong/test/org/comp2059/pong/fx/SoundPlayerTest.java) | TC-019.14 | A test output records the requested volume levels. The WAV test reads the bundled files directly. |
| [`LocalRecordsTest`](pong/test/org/comp2059/pong/fx/LocalRecordsTest.java) | TC-019.2; TC-019.5 | A solo session with items enabled runs without paddle input until a loss. History uses a temporary directory. |

| `FxInputAdapterTest` | Method under test | Input | Expected result | Actual result |
| --- | --- | --- | --- | --- |
| [TC-017.3](pong/test/org/comp2059/pong/fx/FxInputAdapterTest.java#L25 "convertsPressAndRelease [1]") | `FxInputAdapter.handle` | Press and release Q | LEFT_UP: one press, one release; both events consumed, one refresh | Pass · left up |
| [TC-017.3](pong/test/org/comp2059/pong/fx/FxInputAdapterTest.java#L25 "convertsPressAndRelease [2]") | `FxInputAdapter.handle` | Press and release A | LEFT_DOWN: one press, one release; both events consumed, one refresh | Pass · left down |
| [TC-017.3](pong/test/org/comp2059/pong/fx/FxInputAdapterTest.java#L25 "convertsPressAndRelease [3]") | `FxInputAdapter.handle` | Press and release Up | RIGHT_UP: one press, one release; both events consumed, one refresh | Pass · right up |
| [TC-017.3](pong/test/org/comp2059/pong/fx/FxInputAdapterTest.java#L25 "convertsPressAndRelease [4]") | `FxInputAdapter.handle` | Press and release Down | RIGHT_DOWN: one press, one release; both events consumed, one refresh | Pass · right down |
| [TC-017.3](pong/test/org/comp2059/pong/fx/FxInputAdapterTest.java#L38 "unrelatedAndTypedEventsAreNotConsumed") | `FxInputAdapter.handle` | Press and release X, then send a typed event | Events remain unconsumed; no press, release or refresh | Pass · events ignored |
| [TC-017.3](pong/test/org/comp2059/pong/fx/FxInputAdapterTest.java#L54 "mapsIndependentAndOppositeKeysWithoutInventingMovement") | `FxInputAdapter.handle` | Press Q, A and Down in order; release A | Presses LEFT_UP, LEFT_DOWN, RIGHT_DOWN; only LEFT_DOWN released | Pass · one release |
| [TC-017.3](pong/test/org/comp2059/pong/fx/FxInputAdapterTest.java#L64 "focusLossAndCloseClearInputAndRetiredEventsAreIgnored") | `FxInputAdapter.close` | Gain and lose focus, close twice, lose focus again and press Q | Two clears in total; Q unconsumed, no press or refresh | Pass · 2 clears |
| [TC-019.13](pong/test/org/comp2059/pong/fx/FxInputAdapterTest.java#L81 "configuredKeysReplaceDefaultsAndStillClearHeldInput") | `FxInputAdapter.handle` | Remap Q to W, press Q, press and release W, lose focus and close | Q ignored; one LEFT_UP press and release; two clears | Pass · W replaced Q |

| `BackgroundSettingsTest` | Method under test | Input | Expected result | Actual result |
| --- | --- | --- | --- | --- |
| [TC-019.6](pong/test/org/comp2059/pong/fx/BackgroundSettingsTest.java#L15 "eightDistinctBackgroundsPersistAcrossRestart") | `BackgroundSettings.select` | Select each theme and recreate the settings object after every save | Each choice reloads correctly; eight distinct court colours | Pass · 8 colours |
| [TC-019.8](pong/test/org/comp2059/pong/fx/BackgroundSettingsTest.java#L24 "malformedAndUnwritablePreferencesKeepTheApplicationUsable") | `BackgroundSettings.select` | Read NOT_A_THEME, then select Plum with a file blocking the parent directory | Slate with a warning on load; Plum remains active with a save warning | Pass · warnings shown |

| `PresentationSettingsTest` | Method under test | Input | Expected result | Actual result |
| --- | --- | --- | --- | --- |
| [TC-019.8](pong/test/org/comp2059/pong/fx/PresentationSettingsTest.java#L14 "persistsEveryPreferenceWithoutReplacingHistory") | `BackgroundSettings.remap`, `BackgroundSettings.select`, `BackgroundSettings(...)` | Set Chinese, full screen, reduced motion, muted sound, volume 0.82 and the CORE sound cue off; remap player-one Up to W, select Cocoa and reload | All choices restored; history bytes 1, 2, 3 unchanged | Pass · history intact |
| [TC-019.13](pong/test/org/comp2059/pong/fx/PresentationSettingsTest.java#L27 "duplicateReservedAndModifiedBindingsDoNotReplaceValidKeys") | `BackgroundSettings.remap` | Try A, Escape, Enter, Tab and Shift for slot 0; then assign Space to slots 0 and 1 | First five attempts leave Q intact; only slot 0 accepts Space | Pass · Space in slot 0 |
| [TC-019.8](pong/test/org/comp2059/pong/fx/PresentationSettingsTest.java#L35 "defaultsAffectOnlyTheCurrentCategory") | `BackgroundSettings.defaults` | Set Chinese, Plum, volume 0.3 and no cues; reset Audio, then Display | Audio restores 0.6 and all cues, leaving Chinese and Plum; Display restores English but keeps Plum | Pass · other settings intact |
| [TC-019.8](pong/test/org/comp2059/pong/fx/PresentationSettingsTest.java#L43 "malformedIndependentFieldsKeepValidPreferences") | `BackgroundSettings(Path)` | Load Forest, Chinese, NaN volume, duplicate A binding and core cue off | Forest, Chinese and core off survive; volume defaults to 0.6 and first key to Q | Pass · 0.6 and Q |

| `BackgroundContrastTest` | Method under test | Input | Expected result | Actual result |
| --- | --- | --- | --- | --- |
| [TC-019.9](pong/test/org/comp2059/pong/fx/BackgroundContrastTest.java#L8 "normalTextAndSemanticActorsStayReadableOnAllEightBackgrounds") | `BackgroundTheme.values` | Eight themes: page and control text, selected label, court edge and five actor colours | Text and selected label contrast ≥ 4.5:1; edge and actors ≥ 3:1 | Pass · 8 themes met targets |

| `UiTextTest` | Method under test | Input | Expected result | Actual result |
| --- | --- | --- | --- | --- |
| [TC-019.11](pong/test/org/comp2059/pong/fx/UiTextTest.java#L7 "englishIsDefaultAndChineseCoversCountdownResultsAndFailureCopy") | `UiText.translate` | Request New Game in both languages; translate next serve in 2, 12:10 result, save failure and Pong | English stays intact; Chinese text preserves the numbers and Pong | Pass · Pong retained |
| [TC-019.11](pong/test/org/comp2059/pong/fx/UiTextTest.java#L15 "pendingCountAndCompositeConfigurationAreLocalizedWithoutChangingNumbers") | `UiText.translate` | Translate two unsaved results, Classic Hard with items and the Boss status | Chinese text retains Pong, count 2, phase 2/3, one life and score 240 | Pass · phase 2/3, score 240 |
| [TC-019.11](pong/test/org/comp2059/pong/fx/UiTextTest.java#L20 "paddleAndChargedShotDescriptionsAreLocalized") | `UiText.translate` | Translate four item labels and the Q/A short paddle 5s and charged Fast status | Chinese labels and charge status retain Q/A and 5s | Pass · Q/A and 5s |
| [TC-020.1](pong/test/org/comp2059/pong/fx/UiTextTest.java#L29 "dataDirectoryCopyWorksForDevelopmentAndPackagedGames") | `UiText.translate` | Translate the history permission error and storage explanation | Chinese messages preserve both filenames and distinguish pong/data from packaged user storage | Pass · paths distinguished |

| `PongArtworkTest` | Method under test | Input | Expected result | Actual result |
| --- | --- | --- | --- | --- |
| [TC-019.15](pong/test/org/comp2059/pong/fx/PongArtworkTest.java#L16 "mapsModelCentreAndMirroredPaddlesIntoTheCurrentCanvas [1]") | `PongArtwork.previewTransform` | Canvas 615.6 × 326.8 | Centre (307.8, 163.4); symmetric bounds and equal paddle gaps | Pass · (307.8, 163.4) |
| [TC-019.15](pong/test/org/comp2059/pong/fx/PongArtworkTest.java#L16 "mapsModelCentreAndMirroredPaddlesIntoTheCurrentCanvas [2]") | `PongArtwork.previewTransform` | Canvas 615.6 × 263.1 | Centre (307.8, 131.55); symmetric bounds and equal paddle gaps | Pass · (307.8, 131.55) |
| [TC-019.15](pong/test/org/comp2059/pong/fx/PongArtworkTest.java#L16 "mapsModelCentreAndMirroredPaddlesIntoTheCurrentCanvas [3]") | `PongArtwork.previewTransform` | Canvas 543.2 × 263.1 | Centre (271.6, 131.55); symmetric bounds and equal paddle gaps | Pass · (271.6, 131.55) |
| [TC-019.15](pong/test/org/comp2059/pong/fx/PongArtworkTest.java#L16 "mapsModelCentreAndMirroredPaddlesIntoTheCurrentCanvas [4]") | `PongArtwork.previewTransform` | Canvas 500 × 280 | Centre (250, 140); symmetric bounds and equal paddle gaps | Pass · (250, 140) |
| [TC-019.15](pong/test/org/comp2059/pong/fx/PongArtworkTest.java#L16 "mapsModelCentreAndMirroredPaddlesIntoTheCurrentCanvas [5]") | `PongArtwork.previewTransform` | Canvas 326 × 158 | Centre (163, 79); symmetric bounds and equal paddle gaps | Pass · (163, 79) |
| [TC-019.15](pong/test/org/comp2059/pong/fx/PongArtworkTest.java#L16 "mapsModelCentreAndMirroredPaddlesIntoTheCurrentCanvas [6]") | `PongArtwork.previewTransform` | Canvas 760 × 360 | Centre (380, 180); symmetric bounds and equal paddle gaps | Pass · (380, 180) |

| `CourtEffectsTest` | Method under test | Input | Expected result | Actual result |
| --- | --- | --- | --- | --- |
| [TC-018.32](pong/test/org/comp2059/pong/fx/CourtEffectsTest.java#L14 "repeatedRendersDoNotReplayContactsAndFrozenTimeDoesNotExpireRipples") | `CourtEffects.update` | One contact, movement from (36,40) to (42,40), 100 redraws at 10 ms, then 300 ms | One ripple and one trail dot at 10 ms; neither remains at 300 ms | Pass · gone by 300 ms |
| [TC-018.32](pong/test/org/comp2059/pong/fx/CourtEffectsTest.java#L31 "rapidContactsAndMovementStayBounded") | `CourtEffects.update` | 100 contacts and 12 frames with steps of 6 px every 10 ms | Eight ripples and six trail dots | Pass · 8 and 6 |
| [TC-018.32](pong/test/org/comp2059/pong/fx/CourtEffectsTest.java#L43 "clearingPreventsAnOldTraceConnectingToANewBall") | `CourtEffects.clear` | Clear after x=50→56, restart at (600,300), then move to (606,300) | No trail or ripple on restart; one new dot after movement | Pass · one fresh dot |

| `GameSoundsTest` | Method under test | Input | Expected result | Actual result |
| --- | --- | --- | --- | --- |
| [TC-019.14](pong/test/org/comp2059/pong/fx/GameSoundsTest.java#L11 "resolvedContactsMapToDistinctCuesAndRepeatedSnapshotsStaySilent") | `GameSounds.contacts` | Read all five contact kinds twice, clear history and add a wall contact | Paddle, wall, brick, shield and core once each, then a sixth cue | Pass · 6 cues |
| [TC-019.14](pong/test/org/comp2059/pong/fx/GameSoundsTest.java#L20 "computerLossCuePlaysOnlyWhenTheHumanMisses") | `GameSounds.classic` | Easy computer misses, then human misses; repeat final snapshot | No cue for the computer miss; one LOST cue for the human miss | Pass · human miss only |
| [TC-019.14](pong/test/org/comp2059/pong/fx/GameSoundsTest.java#L30 "localMatchLossCueStillCoversEitherPaddle") | `GameSounds.classic` | Award one local point to each side | Two LOST cues | Pass · 2 loss cues |
| [TC-019.14](pong/test/org/comp2059/pong/fx/GameSoundsTest.java#L36 "actualPickupCollectionsSoundOnceEvenWhenTheSameTypeIsCollectedAgain") | `GameSounds.classic` | Catch FAST twice at (12,209); repeat each snapshot, score after each catch, then reset | One PICKUP per catch; scoring preserves the sequence, reset returns it to zero | Pass · one per catch |
| [TC-019.14](pong/test/org/comp2059/pong/fx/GameSoundsTest.java#L54 "bossPickupSequenceIsConsumedOncePerCollection") | `GameSounds.boss` | Supply Boss pickup sequence numbers 1, 1, 2 | One PICKUP after the first two snapshots, two in total | Pass · 2 pickups |

| `SoundPlayerTest` | Method under test | Input | Expected result | Actual result |
| --- | --- | --- | --- | --- |
| [TC-019.14](pong/test/org/comp2059/pong/fx/SoundPlayerTest.java#L10 "masterVolumeAndIndividualSelectionGateTheSameSink") | `SoundPlayer.play` | Request button, muted paddle, zero-volume core, disabled button, wall at 0.9, then victory after two closes | The test output receives only button at 0.6 and wall at 0.9 | Pass · volume levels 0.6 and 0.9 |
| [TC-019.14](pong/test/org/comp2059/pong/fx/SoundPlayerTest.java#L22 "allOriginalEffectsAreDistinctValidShortPcmAssets") | `UiResources.open` | Decode the WAV file for each of the nine cues and compare their hashes | Nine different hashes; each file decodes at 22,050 Hz with 1,001 to 22,049 frames | Pass · 9 distinct clips |

| `LocalRecordsTest` | Method under test | Input | Expected result | Actual result |
| --- | --- | --- | --- | --- |
| [TC-019.5](pong/test/org/comp2059/pong/fx/LocalRecordsTest.java#L18 "repeatedBossTerminalUpdatesWriteOneCompletion") | `LocalRecords.Capture.boss` | Pass null, then report the same loss five times and retry | Null writes nothing; one loss with zero lives and no pending message | Pass · one loss saved |
| [TC-019.2](pong/test/org/comp2059/pong/fx/LocalRecordsTest.java#L34 "failedCompletionSurvivesPageReplacementAndRetainsDate") | `LocalRecords.retry` | Block the save directory, finish a game, create a new capture, unblock and retry twice | One saved row; pending message clears and the old capture reports success | Pass · one row, no warning |

</details>

<details>
<summary>5.4.6 History, storage and rankings (32)</summary>

| Test class | Test-plan cases | Shared setup and notation |
| --- | --- | --- |
| [`CompletionRecorderTest`](pong/test/org/comp2059/pong/history/CompletionRecorderTest.java) | TC-019.1; TC-019.2 | Each sample is an 11:5 win against Easy at 12:00 UTC on 9 December 2026, with a fresh game ID and temporary storage. |
| [`HistoryStoreTest`](pong/test/org/comp2059/pong/history/HistoryStoreTest.java) | TC-019.3 | Use a temporary UTF-8 history file. Check invalid inputs separately from valid save-and-reload cases. |
| [`DataFilesTest`](pong/test/org/comp2059/pong/history/DataFilesTest.java) | TC-020.1 | Clear and restore launch properties around each case. Simulated system paths use a temporary directory. |
| [`RankingsTest`](pong/test/org/comp2059/pong/history/RankingsTest.java) | TC-019.4 | Compare completed records with different IDs. Durations count active play time, in nanoseconds. |

| `CompletionRecorderTest` | Method under test | Input | Expected result | Actual result |
| --- | --- | --- | --- | --- |
| [TC-019.1](pong/test/org/comp2059/pong/history/CompletionRecorderTest.java#L17 "repeatedCallbacksNavigationAndReloadSaveOneRow") | `CompletionRecorder.complete` | Report the same completed game five times, retry, then save the same ID through a new store | Create the result once and save one row; saving the same ID again returns false | Pass · one row |
| [TC-019.2](pong/test/org/comp2059/pong/history/CompletionRecorderTest.java#L31 "incompleteAndAbandonedGamesNeverCapture") | `CompletionRecorder.complete` | Report an unfinished game and retry | No capture, history row or file | Pass · no file |
| [TC-019.2](pong/test/org/comp2059/pong/history/CompletionRecorderTest.java#L41 "retryAfterFailureRetainsFirstIdentityAndCompletionDate") | `CompletionRecorder.retry` | Block the parent directory, attempt completion, unblock, repeat the callback and retry | The first write throws `IOException`; create the result once and keep its original ID and completion time | Pass · same ID and time |
| [TC-019.1](pong/test/org/comp2059/pong/history/CompletionRecorderTest.java#L58 "twoGamesWithIdenticalPerformanceStillSaveTwoRows") | `CompletionRecorder.complete` | Complete two games with equal scores and times but distinct IDs | Two history rows | Pass · 2 rows |

| `HistoryStoreTest` | Method under test | Input | Expected result | Actual result |
| --- | --- | --- | --- | --- |
| [TC-019.3](pong/test/org/comp2059/pong/history/HistoryStoreTest.java#L19 "quotesUnicodeCommasAndDoubleQuotesWithoutChangingNames") | `HistoryStore.read` | Save and reload a local 11:5 result for players `张, 三` and `Lee "Q"`; try clearing the returned list | Both names and ID preserved; clear throws `UnsupportedOperationException` | Pass · names intact |
| [TC-019.3](pong/test/org/comp2059/pong/history/HistoryStoreTest.java#L34 "damagedRowsRemainOnDiskAndValidRowsRemainVisible") | `HistoryStore.load` | Append a broken row, an unclosed quote and an invalid date to one valid result; try saving | One visible result and a warning; save throws `IOException` without changing the file | Pass · 1 row, warning |
| [TC-019.3](pong/test/org/comp2059/pong/history/HistoryStoreTest.java#L48 "emptyFileCanBeInitializedButForeignHeaderIsNeverOverwritten") | `HistoryStore.save` | Save to an empty file, replace its header with unrecognized-format and save again | First save succeeds; second throws `IOException` and preserves all bytes | Pass · all bytes retained |
| [TC-019.3](pong/test/org/comp2059/pong/history/HistoryStoreTest.java#L61 "rejectsUnsupportedRulesAndInvalidBooleans") | `RecordCsv.read`; `MatchIdentity(...)` | Parse rows containing `future-rules` and the boolean text `maybe` separately; then construct a `MatchIdentity` with a newline in a player name | Each input raises `IllegalArgumentException` | Pass · all rejected |

| `DataFilesTest` | Method under test | Input | Expected result | Actual result |
| --- | --- | --- | --- | --- |
| [TC-020.1](pong/test/org/comp2059/pong/history/DataFilesTest.java#L33 "explicitRelativeDirectoryOverridesPackagedMode") | `DataFiles.directory` | Set `pong.dataDir`=chosen/../override-data and `pong.packaged`=true | Normalised absolute override-data path | Pass · override won |
| [TC-020.1](pong/test/org/comp2059/pong/history/DataFilesTest.java#L40 "developmentStillUsesTheLoadedMavenProject") | `DataFiles.directory` | Launch with neither property set | Absolute data directory beside the loaded project’s `pom.xml` | Pass · project data |
| [TC-020.1](pong/test/org/comp2059/pong/history/DataFilesTest.java#L49 "onlyAnEnabledPackagedFlagChangesTheDefault [1]") | `DataFiles.directory` | Set `pong.packaged`=false | Same directory as the development launch | Pass · development path |
| [TC-020.1](pong/test/org/comp2059/pong/history/DataFilesTest.java#L49 "onlyAnEnabledPackagedFlagChangesTheDefault [2]") | `DataFiles.directory` | Set `pong.packaged`=not-true | Same directory as the development launch | Pass · development path |
| [TC-020.1](pong/test/org/comp2059/pong/history/DataFilesTest.java#L55 "packagedFlagDoesNotUseTheDevelopmentProject") | `DataFiles.directory` | Set `pong.packaged`=true on the host system | Windows or macOS uses user storage distinct from project data; other systems throw `IllegalStateException` | Pass · macOS user path |
| [TC-020.1](pong/test/org/comp2059/pong/history/DataFilesTest.java#L69 "windowsPrefersAnAbsoluteLocalAppDataWithoutNeedingHome") | `DataFiles.userDirectory` | Windows 11, null home, absolute local path ending in cache/../Local | Resolve Local/Pong without creating it | Pass · path only |
| [TC-020.1](pong/test/org/comp2059/pong/history/DataFilesTest.java#L79 "windowsFallsBackToHomeWhenLocalAppDataIsNotAbsolute [1]") | `DataFiles.userDirectory` | Windows 10, absolute home, LOCALAPPDATA=null | Use AppData/Local/Pong under home | Pass · home fallback |
| [TC-020.1](pong/test/org/comp2059/pong/history/DataFilesTest.java#L79 "windowsFallsBackToHomeWhenLocalAppDataIsNotAbsolute [2]") | `DataFiles.userDirectory` | Windows 10, absolute home, LOCALAPPDATA=empty | Use AppData/Local/Pong under home | Pass · home fallback |
| [TC-020.1](pong/test/org/comp2059/pong/history/DataFilesTest.java#L79 "windowsFallsBackToHomeWhenLocalAppDataIsNotAbsolute [3]") | `DataFiles.userDirectory` | Windows 10, absolute home, LOCALAPPDATA=one space | Use AppData/Local/Pong under home | Pass · home fallback |
| [TC-020.1](pong/test/org/comp2059/pong/history/DataFilesTest.java#L79 "windowsFallsBackToHomeWhenLocalAppDataIsNotAbsolute [4]") | `DataFiles.userDirectory` | Windows 10, absolute home, LOCALAPPDATA=relative-cache | Use AppData/Local/Pong under home | Pass · home fallback |
| [TC-020.1](pong/test/org/comp2059/pong/history/DataFilesTest.java#L87 "macUsesApplicationSupportAndIgnoresWindowsEnvironment [1]") | `DataFiles.userDirectory` | Mac OS X, absolute home and absolute Windows cache path | Use Library/Application Support/Pong under home | Pass · Application Support |
| [TC-020.1](pong/test/org/comp2059/pong/history/DataFilesTest.java#L87 "macUsesApplicationSupportAndIgnoresWindowsEnvironment [2]") | `DataFiles.userDirectory` | macOS, absolute home and absolute Windows cache path | Use Library/Application Support/Pong under home | Pass · Application Support |
| [TC-020.1](pong/test/org/comp2059/pong/history/DataFilesTest.java#L96 "missingOrRelativeHomeCannotSilentlyUseTheWorkingDirectory [1]") | `DataFiles.userDirectory` | macOS and Windows 11, home=null, no local app data | `IllegalStateException` on both platforms | Pass · home rejected |
| [TC-020.1](pong/test/org/comp2059/pong/history/DataFilesTest.java#L96 "missingOrRelativeHomeCannotSilentlyUseTheWorkingDirectory [2]") | `DataFiles.userDirectory` | macOS and Windows 11, home=empty, no local app data | `IllegalStateException` on both platforms | Pass · home rejected |
| [TC-020.1](pong/test/org/comp2059/pong/history/DataFilesTest.java#L96 "missingOrRelativeHomeCannotSilentlyUseTheWorkingDirectory [3]") | `DataFiles.userDirectory` | macOS and Windows 11, home=relative-home, no local app data | `IllegalStateException` on both platforms | Pass · home rejected |
| [TC-020.1](pong/test/org/comp2059/pong/history/DataFilesTest.java#L103 "unsupportedPackagedPlatformsFailInsteadOfSelectingWindowsStorage [1]") | `DataFiles.userDirectory` | Linux, absolute home and local app data paths | `IllegalStateException` | Pass · OS rejected |
| [TC-020.1](pong/test/org/comp2059/pong/history/DataFilesTest.java#L103 "unsupportedPackagedPlatformsFailInsteadOfSelectingWindowsStorage [2]") | `DataFiles.userDirectory` | Darwin, absolute home and local app data paths | `IllegalStateException` | Pass · OS rejected |
| [TC-020.1](pong/test/org/comp2059/pong/history/DataFilesTest.java#L109 "developmentChoosesTheNearestEnclosingMavenProject") | `DataFiles.projectDirectory` | Search from nested/target/classes with a `pom.xml` at both root and nested levels | Select nested/data | Pass · nested/data |
| [TC-020.1](pong/test/org/comp2059/pong/history/DataFilesTest.java#L116 "repositoryRootCanLocateThePongModule") | `DataFiles.projectDirectory` | Start at repository/out/classes with repository/pong/`pom.xml` | Select repository/pong/data | Pass · repository/pong/data |
| [TC-020.1](pong/test/org/comp2059/pong/history/DataFilesTest.java#L123 "missingDevelopmentProjectHasAnExplicitFailure") | `DataFiles.projectDirectory` | Start at app/game.jar with no enclosing Maven project | `IllegalStateException` | Pass · missing root rejected |
| [TC-020.1](pong/test/org/comp2059/pong/history/DataFilesTest.java#L129 "savingCreatesUserStorageWithoutMigratingOrReplacingDevelopmentHistory") | `HistoryStore.save` | Save a development result, open fresh macOS user storage and save a second result there | User history starts empty and reloads the new ID; development bytes and original ID unchanged | Pass · stores isolated |

| `RankingsTest` | Method under test | Input | Expected result | Actual result |
| --- | --- | --- | --- | --- |
| [TC-019.4](pong/test/org/comp2059/pong/history/RankingsTest.java#L13 "groupsExcludeLossesLocalAndDifferentDifficultyOrItems") | `Rankings.select` | Easy win without items, Hard win, item-enabled win, loss and local win | Only the Easy win without items qualifies for that group; history retains all five | Pass · 1 ranked, 5 saved |
| [TC-019.4](pong/test/org/comp2059/pong/history/RankingsTest.java#L24 "marginThenTimeOrdersClassicAndEqualPerformanceSharesRank") | `Rankings.select` | Easy wins 11:5 in 10 ns, 11:1 in 40 and 30 ns; compare a second 11:1 in 30 ns | 11:1 in 30 ns first, then 11:1 in 40 ns, then 11:5; equal results compare as zero | Pass · 30 ns first |
| [TC-019.4](pong/test/org/comp2059/pong/history/RankingsTest.java#L35 "bossUsesCapturedLivesThenTime") | `Rankings.select` | Solo victories at 460 points: (lives, time) = (2,20), (2,10), (3,40) | Order: (3,40), (2,10), (2,20) | Pass · 3 lives first |

</details>

### 5.5 Desktop and cross-platform checks

| Run | Procedure | Expected result | Actual result |
| --- | --- | --- | --- |
| A · macOS controlled JavaFX | Open all ten mode/item combinations. Change the language, colour theme and controls. Check full screen, preview changes and sound requests. | Correct screens and saved settings; enabled sound files load and receive playback requests. | 240 states passed. The game returned from full screen to windowed mode. The preview changed after 20 seconds, and playback was requested for nine clips. Audio quality was not checked. |
| A · macOS restart | Reopen the game pages using separate saved test data. Try saving a duplicate ID. | Retain six results, names, preferences and file contents. | All six appeared, including quoted and Unicode names. The duplicate left the files unchanged. |
| B · Windows persistence | Save one result, quit and relaunch. Check settings and history. | No lost settings or duplicate records. | One history record remained. The settings and history files were byte-identical before and after restart. Unchanged gameplay uses the [11 December observations](Plan/test-plan.md#p121-independent-windows-verification-11-december-2026). |
| C · Laboratory Windows physical play | Extract the ZIP on a lab desktop. Run Classic and Boss with items off/on. Switch focus, complete games and restart. | Controls recover, play pauses, results remain after restart and only eligible wins appear in rankings. | Zihui observed normal play, completion, rankings and restart. Maven was not on PATH, so Zihui used the full path to portable Maven before compiling. |

## 6. References

### 6.1 Design rationale

1. Gamma et al. (1994). [*Design Patterns*][patterns].
2. Fowler (2018). [*Refactoring*][refactoring], 2nd ed.
3. Ericson (2005). [*Real-Time Collision Detection*, §§5.2–5.5][collision].
4. Reynolds (1999). [*Steering Behaviors for Autonomous Characters*][steering].
5. Shafranovich (2005). [RFC 4180, §2][csv].
6. Parnas (1972). [On the Criteria To Be Used in Decomposing Systems into Modules][parnas].
7. Krasner and Pope (1988). [A Cookbook for Using the Model-View-Controller User Interface Paradigm in Smalltalk-80][mvc].
8. Fowler (2023). [Test Driven Development][tdd].
9. W3C. [WCAG 2.2, §§1.4.3 and 1.4.11][wcag].
10. Campbell (2023). [*Cognitive Complexity*][sonar].
11. Fiedler (2004). [*Fix Your Timestep!*][timestep].

### 6.2 API and tool documentation

12. Oracle. Java SE 26: [`Files.move`][java-files], [`FileChannel`][java-channel], [`Properties`][java-properties].
13. OpenJFX. [JavaFX 26: `AudioClip`][audio].
14. Oracle. [JDK 26 Packaging Tool User's Guide][packaging].
15. Microsoft. [*KNOWNFOLDERID*][windows-data]. Apple. [*File System Programming Guide*][mac-data].
16. JUnit Team. [*JUnit 5 User Guide*, 5.13.4][junit].
17. OpenJFX. JavaFX 26: [`AnimationTimer`][fx-timer], [`Canvas`][fx-canvas], [`GraphicsContext`][fx-graphics], [`Node`][fx-node], [`Scene`][fx-scene], [`Platform`][fx-platform], [`Stage`][fx-stage].
18. Oracle. Java SE 26: [`UTF_8`][utf8], [`String.replaceFirst`][java-string], [`DateTimeFormatter`][java-date].
19. Oracle. Java SE 26: [`System.nanoTime`][java-clock], [`Field`][java-field], [`ProcessBuilder`][java-process-builder], [`Process`][java-process], [`FutureTask`][java-future].
20. GitLab. [*workflow*][gitlab-workflow]; [*Custom CI/CD configuration*][gitlab-config].
21. Apache Maven. [*Surefire 3.5.4: failIfNoTests*][surefire].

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
[timestep]: https://gafferongames.com/post/fix_your_timestep/
[fx-timer]: https://openjfx.io/javadoc/26/javafx.graphics/javafx/animation/AnimationTimer.html
[fx-canvas]: https://openjfx.io/javadoc/26/javafx.graphics/javafx/scene/canvas/Canvas.html
[fx-graphics]: https://openjfx.io/javadoc/26/javafx.graphics/javafx/scene/canvas/GraphicsContext.html
[fx-node]: https://openjfx.io/javadoc/26/javafx.graphics/javafx/scene/Node.html
[fx-scene]: https://openjfx.io/javadoc/26/javafx.graphics/javafx/scene/Scene.html
[fx-platform]: https://openjfx.io/javadoc/26/javafx.graphics/javafx/application/Platform.html
[fx-stage]: https://openjfx.io/javadoc/26/javafx.graphics/javafx/stage/Stage.html#setFullScreen(boolean)
[utf8]: https://docs.oracle.com/en/java/javase/26/docs/api/java.base/java/nio/charset/StandardCharsets.html#UTF_8
[java-string]: https://docs.oracle.com/en/java/javase/26/docs/api/java.base/java/lang/String.html#replaceFirst(java.lang.String,java.lang.String)
[java-date]: https://docs.oracle.com/en/java/javase/26/docs/api/java.base/java/time/format/DateTimeFormatter.html#ofPattern(java.lang.String,java.util.Locale)
[java-clock]: https://docs.oracle.com/en/java/javase/26/docs/api/java.base/java/lang/System.html#nanoTime()
[java-field]: https://docs.oracle.com/en/java/javase/26/docs/api/java.base/java/lang/reflect/Field.html
[java-process-builder]: https://docs.oracle.com/en/java/javase/26/docs/api/java.base/java/lang/ProcessBuilder.html
[java-process]: https://docs.oracle.com/en/java/javase/26/docs/api/java.base/java/lang/Process.html
[java-future]: https://docs.oracle.com/en/java/javase/26/docs/api/java.base/java/util/concurrent/FutureTask.html
[gitlab-workflow]: https://docs.gitlab.com/ci/yaml/workflow/
[gitlab-config]: https://docs.gitlab.com/ci/pipelines/settings/#specify-a-custom-cicd-configuration-file
[surefire]: https://maven.apache.org/surefire-archives/surefire-3.5.4/maven-surefire-plugin/test-mojo.html#failIfNoTests
