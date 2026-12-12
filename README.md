# COMP2059 Pong

## Overview

This project updates the supplied Swing Pong game to JavaFX and retains local two-player play. The original implementation remains in Git history. Production code, tests and resources are in [`pong/src/`](pong/src/), [`pong/test/`](pong/test/) and [`pong/resources/`](pong/resources/). The [project plan](Plan/plan.md) records team responsibilities and milestone acceptance.

## Build, test and play

Build with **JDK 26** and Maven **3.9.16**. Maven downloads dependencies on the first build. Import [`pong/pom.xml`](pong/pom.xml) in IntelliJ IDEA, and set both Project SDK and Maven Runner JRE to JDK 26. Maven resolves JavaFX **26.0.2** and JUnit Jupiter **5.13.4**.

From the repository root:

```sh
cd pong
mvn -B "-Djava.awt.headless=true" "-DfailIfNoTests=true" clean test
mvn javafx:run
```

In IDEA, the same steps are available under Maven **Lifecycle → clean/test** and **Plugins → javafx → javafx:run**. The entry point is `org.comp2059.pong.fx.FxPongApplication`. Although the compiler targets Java 8, the JavaFX application cannot run on JDK 8.

Default movement keys are **Q/A** (up/down) for Player 1 and **↑/↓** for Player 2. Change them under **OPTION → Controls**; the same bindings apply to Classic and Breakout/Boss. Navigate menus with **↑/↓**, **Enter** and **Esc**. Esc pauses play, as does switching focus to another application. Classic is first to 11, winning by two. INFO explains every mode and item.

Portable ZIPs use [`jpackage`][packaging] to bundle Java and JavaFX. On Windows x64, extract the whole archive and open `Pong/Pong.exe`. Keep its adjacent directories. On macOS, choose the Apple Silicon or Intel build and open `Pong.app`. Packages are unsigned and not notarized.

## Maintenance and design

The fixes address right-paddle placement, serve centring and missed corner contacts. Session objects now encapsulate mutable game state. Collision queries, controllers and pages have separate responsibilities, replacing shared state and long methods that mixed these tasks. Behaviour-preserving changes follow Fowler's refactoring approach [2](#ref-2). Changes to game rules have separate regression records.

**MVC is separate from the five OO patterns.** `GameSession` and `BreakoutSession` hold game state and apply the rules. `PongSessionController` and `BreakoutController` coordinate input and time. JavaFX pages and views render snapshots. Models do not depend on JavaFX, so model tests can run headlessly. This separation requires explicit snapshots and page lifecycle management.

The course covers all five patterns below. Their terminology follows Gamma et al. [1](#ref-1).

| Pattern | Participants and collaboration | Reason and trade-off |
| --- | --- | --- |
| Strategy | `Ball.advanceTick` calls `ContactQuery.find`. `WallContactQuery` and `PaddleContactQuery` supply different contact algorithms. | Separates collision queries without changing earliest-contact resolution; creates small query objects each tick. |
| Observer | `GameSession` registers and removes `ScoreObserver` subscribers. It notifies them after score updates and resets are complete. | Score consumers receive completed updates without controlling model mutation; subscriptions need cleanup when leaving a page. |
| Adapter | `FxInputAdapter` translates JavaFX key events into `PaddleInput.press/release/clearHeldControls`. | Game controls remain independent of toolkit events; focus loss and disposal require input cleanup. |
| Factory Method | `FxPongApplication.ScreenCreator` calls overridden `createPage(Stage)` methods in concrete creators. These return `FxPage` products. | Shares page replacement and disposal code while allowing different page construction; adds creator classes. |
| Template Method | Final `FxPage.show` and `close` set the lifecycle order. Page-specific work is handled by `bind` and `release`. | Reuses scene setup and releases resources once; each page is single-use. |

## First five additions

1. **Computer opponent:** Easy tracks delayed ball observations. Hard predicts wall-reflected arrivals and occasionally makes stable aiming errors.
2. **Same-side cooperation:** players independently control rear and front paddles and share lives and progress in Breakout/Boss.
3. **Four temporary items:** long and short paddles, plus fast and slow next-hit charges, follow the game's expiry and reset rules.
4. **Brick challenge:** clear formations of 24 and 22 shield bricks.
5. **Three-phase Boss:** a visible shielded Boss, moving shields with red warning lines and bullets, then an exposed moving 20-HP core.

Supporting features include eight palettes, English and Chinese, remapping, nine selectable sound cues, history and configuration-specific rankings. Local two-player results appear only in history. Demos and abandoned games are excluded.

### Techniques beyond the lectures

Swept circle contacts use geometric intersection principles [3](#ref-3). Reynolds's pursuit provides background for predictive interception [4](#ref-4). The wall-reflection calculation, AI tuning, 25% moving-paddle carry and gameplay rules are team design choices.

`CsvRows` quotes fields and doubles embedded quotation marks, as described in RFC 4180 [5](#ref-5). It rejects multiline names. `HistoryStore` uses file locking and atomic replacement; settings load through `Properties` [6](#ref-6). If atomic replacement is unsupported, saving reports an error and leaves the existing history file in place. `SoundPlayer` uses `AudioClip` [7](#ref-7). These references describe techniques and API contracts rather than identify the authors of project-specific code.

## Local data and limitations

Packaged games store history and preferences in `%LOCALAPPDATA%/Pong` (user-home fallback) on Windows or `~/Library/Application Support/Pong` on macOS. These paths follow per-user directory conventions [9](#ref-9). Development uses `pong/data`; `-Dpong.dataDir=...` overrides either route. Existing saves are not migrated automatically. Rankings are local, not networked; Linux packages are not provided.

The interface uses Barlow and Chakra Petch. The bundled [Barlow OFL](pong/resources/org/comp2059/pong/fx/fonts/Barlow-OFL.txt) and [Chakra Petch OFL](pong/resources/org/comp2059/pong/fx/fonts/ChakraPetch-OFL.txt) identify the font authors and set out the redistribution terms.

## Verification

JUnit Jupiter [10](#ref-10) tests cover geometry, scoring, effects, controller timing, lifecycle and persistence. Test clocks and random inputs are controlled; file tests use temporary files. The [test plan](Plan/test-plan.md) distinguishes unit, integration, regression and desktop checks.

On **12 December 2026**, P13.1 source-ZIP runs passed **433 tests each**, with zero failures, errors or skips. The environments were macOS arm64, personal Windows x64 and a laboratory Windows desktop, using JDK 26, Maven 3.9.16 and JavaFX 26.0.2. [Detailed evidence](Plan/test-plan.md#p131-source-zip-verification-12-december-2026) distinguishes controlled GUI checks and audio playback requests from physical observations. It retains the original dates of earlier gameplay checks. The table reports successful assertions from that regression, rather than a new execution.

| Case | Test class / test method | Method under test | Inputs | Expected result | Actual result |
| --- | --- | --- | --- | --- | --- |
| TC-006.3 | [`BallCollisionTest`](pong/test/org/comp2059/pong/BallCollisionTest.java), `reflectsAtTopWall` | `Ball.advanceTick` | Ball `(100,9)`, velocity `(3,-4)`, exact top contact. | Rebound velocity `(3,4)`, separate inside court. | Pass; expected rebound asserted. |
| TC-012.4.2 | [`MatchScoreTest`](pong/test/org/comp2059/pong/MatchScoreTest.java), `deuceContinuesUntilTwoPointLead` | `MatchScore.awardPoint` | Alternate points to 40–40, then two left points. | 41–40 continues; 42–40 completes once. | Pass; completion and terminal rejection asserted. |
| TC-017.2 | [`ScoreObserverTest`](pong/test/org/comp2059/pong/ScoreObserverTest.java), `registersOnceAndPublishesCompletedPointAndReset` | `GameSession.addScoreObserver`, `advanceTick`, `reset` | Register the same observer twice; right miss, left miss, reset. | One registration; notifications `0:0`, `1:0`, `1:1`, `0:0`, with centred replacement ball. | Pass; sequence and ready state asserted. |
| TC-012.5.2 | [`ComputerOpponentTest`](pong/test/org/comp2059/pong/control/ComputerOpponentTest.java), `delaysTheFirstDecision` | `ComputerOpponent.update`, `GameSession.advanceHeldControls` | Both difficulties; ball `(395,80)`, velocity `(3,-3)`; advance to just before/at 110 ms, then 50 ms movement. | Right paddle stays at y=154 before deadline; afterwards Easy y=124, Hard y=184; human unchanged. | Pass for both difficulties. |
| TC-012.7.1 | [`PowerUpEffectsTest`](pong/test/org/comp2059/pong/PowerUpEffectsTest.java), `activatesOnlyTheSelectedChannel` | `PowerUpEffects.activate`, `snapshot` | Activate each of four item types for Player 1. | Size ×1.5/×0.5 or matching six-second shot charge; Player 2 unchanged. | Pass for all four types. |
| TC-018.4 | [`BreakoutSessionTest`](pong/test/org/comp2059/pong/breakout/BreakoutSessionTest.java), `progression` | `BreakoutSession.advance` | Solo/co-op; destroy each formation's last brick, initially two lives and an active size effect. | Phase 2 has 22 bricks; phase 3 exposes 20-HP core; score retained, effect cleared, life restored to three. | Pass for solo and co-op. |
| TC-018.6 | [`BreakoutSessionTest`](pong/test/org/comp2059/pong/breakout/BreakoutSessionTest.java), `coreDamage` | `BreakoutSession.advance` | Exposed core at 20 HP; flight multipliers 0.5, 1, 1.5. | Remaining HP 19, 19, 18 respectively. | Pass for all three multipliers. |
| TC-019.18 | [`PaddleDeflectionTest`](pong/test/org/comp2059/pong/PaddleDeflectionTest.java), `carriesOneQuarterOfActualVerticalMovement` | `PaddleDeflection.vertical` | `(vx,vy)=(300,100)`; actual paddle velocity 600, −600 or 0, in matching units. | Outgoing vy 250, −50 or 100 respectively. | Pass; numeric carry assertions passed. |
| TC-019.1 | [`CompletionRecorderTest`](pong/test/org/comp2059/pong/history/CompletionRecorderTest.java), `repeatedCallbacksNavigationAndReloadSaveOneRow` | `CompletionRecorder.complete/retry`, `HistoryStore.save/read` | Five completion callbacks, retry, reopen store, save same ID. | Capture once; exactly one row after reload; duplicate save rejected. | Pass; capture/row counts and rejection asserted. |
| TC-019.3 | [`HistoryStoreTest`](pong/test/org/comp2059/pong/history/HistoryStoreTest.java), `quotesUnicodeCommasAndDoubleQuotesWithoutChangingNames` | `HistoryStore.save/read` | Names `张, 三` and `Lee "Q"`; save and reload. | Original names/ID retained; returned list immutable. | Pass; round-trip and immutability asserted. |

## Team

| Name | University email | Main responsibilities |
| --- | --- | --- |
| Yiwei Zhang | [scyyz45@nottingham.edu.cn](mailto:scyyz45@nottingham.edu.cn) | Project coordination and integration; domain rules, physics, scoring, computer opponents and items, records and settings, final documentation; macOS verification. |
| Zihui Zeng | [scyzz22@nottingham.edu.cn](mailto:scyzz22@nottingham.edu.cn) | Toolchain and JavaFX navigation; solo and cooperative challenge, Boss; Windows and laboratory verification; documentation review. |

Both members contribute tests, documentation and cross-review. The linked plans record task ownership and dated verification.

## References

1. <a id="ref-1"></a>Gamma, E., Helm, R., Johnson, R. and Vlissides, J. (1994). [*Design Patterns: Elements of Reusable Object-Oriented Software*][patterns]. Addison-Wesley.
2. <a id="ref-2"></a>Fowler, M. (2018). [*Refactoring: Improving the Design of Existing Code*][refactoring], 2nd ed. Addison-Wesley.
3. <a id="ref-3"></a>Ericson, C. (2005). [*Real-Time Collision Detection*, §§5.2–5.5][collision]. Morgan Kaufmann. Geometric background.
4. <a id="ref-4"></a>Reynolds, C. W. (1999). [*Steering Behaviors for Autonomous Characters*][steering]. Game Developers Conference; pursuit/evasion.
5. <a id="ref-5"></a>Shafranovich, Y. (2005). [RFC 4180, §2][csv]. Informational CSV format.
6. <a id="ref-6"></a>Oracle. *Java SE 26 API*: [`Files.move`][java-files], [`FileChannel`][java-channel], [`Properties`][java-properties].
7. <a id="ref-7"></a>OpenJFX. [*JavaFX 26 API: `AudioClip`*][audio].
8. <a id="ref-8"></a>Oracle. [*JDK 26 Packaging Tool User's Guide: Packaging Overview*][packaging].
9. <a id="ref-9"></a>Microsoft, [*KNOWNFOLDERID: LocalAppData*][windows-data]; Apple, [*File System Programming Guide: App-Specific Files*][mac-data].
10. <a id="ref-10"></a>JUnit Team. [*JUnit 5 User Guide*, 5.13.4][junit]; parameterized tests and temporary directories.

Online references accessed 12 December 2026.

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
