# COMP2059 Pong

## Overview

The supplied Swing Pong was maintained and migrated to JavaFX, retaining playable local two-player Pong. The original implementation remains in Git history. Production code, tests and resources are in [`pong/src/`](pong/src/), [`pong/test/`](pong/test/) and [`pong/resources/`](pong/resources/). The [project plan](Plan/plan.md) records responsibilities and milestone acceptance.

## Build, test and play

Use **JDK 26** and Maven **3.9.16**, with dependencies downloaded on the first build. Import [`pong/pom.xml`](pong/pom.xml) in IntelliJ IDEA; set both Project SDK and Maven Runner JRE to JDK 26. Maven resolves JavaFX **26.0.2** and JUnit Jupiter **5.13.4**.

From the repository root:

```sh
cd pong
mvn -B "-Djava.awt.headless=true" "-DfailIfNoTests=true" clean test
mvn javafx:run
```

Alternatively, use IDEA's Maven **Lifecycle → clean/test**, then **Plugins → javafx → javafx:run**. The entry point is `org.comp2059.pong.fx.FxPongApplication`. The compiler's Java 8 target does not make JavaFX runnable on JDK 8.

Default movement is **W/S** for Player 1 and **↑/↓** for Player 2; menus use **↑/↓**, **Enter** and **Esc**. Esc pauses play; losing focus also pauses. Classic is first to 11, winning by two. INFO explains every mode and item.

Portable ZIPs bundle Java/JavaFX using [`jpackage`][packaging]. Extract the whole Windows x64 archive and open `Pong/Pong.exe`, keeping adjacent directories; on macOS choose Apple Silicon or Intel and open `Pong.app`. Packages are unsigned/not notarized.

## Maintenance and design

Maintenance corrected right-paddle placement, serve centring and missed corner contacts. Encapsulated session state, extracted collision queries and smaller controller/page responsibilities replace shared mutable state and long mixed-purpose methods. Behaviour-preserving changes follow Fowler's refactoring approach [2](#ref-2); rule changes have separate regression evidence.

**MVC is separate from the five OO patterns.** `GameSession` and `BreakoutSession` own rules/state; `PongSessionController` and `BreakoutController` coordinate input and time; JavaFX pages/views render snapshots. Models do not depend on JavaFX. This improves headless testing at the cost of explicit snapshot and lifecycle plumbing.

All five patterns below are course-taught; their terminology follows Gamma et al. [1](#ref-1).

| Pattern | Actual participants and collaboration | Reason and trade-off |
| --- | --- | --- |
| Strategy | `Ball.advanceTick` calls `ContactQuery.find`; `WallContactQuery` and `PaddleContactQuery` supply different contact algorithms. | Isolates collision queries without changing earliest-contact resolution; introduces small per-tick query objects. |
| Observer | `GameSession` explicitly registers/removes `ScoreObserver` subscribers and notifies after the complete score/reset state is ready. | Decouples score consumers from model mutation; subscriptions must be released on departure. |
| Adapter | `FxInputAdapter` converts JavaFX key events into `PaddleInput.press/release/clearHeldControls`. | Keeps toolkit events outside game control; focus loss and disposal require explicit cleanup. |
| Factory Method | `FxPongApplication.ScreenCreator` calls overridden `createPage(Stage)` methods in concrete creators, returning `FxPage` products. | Centralises replacement/disposal while varying page construction; adds creator classes. |
| Template Method | Final `FxPage.show` and `close` fix the lifecycle, delegating page-specific work to `bind` and `release`. | Prevents inconsistent scene setup and repeated release; pages follow a single-use lifecycle. |

## First five additions

1. **Computer opponent:** Easy tracks delayed observations; Hard predicts wall-reflected arrivals with occasional stable aiming errors.
2. **Same-side cooperation:** independently controlled rear/front paddles share lives and progress in Breakout/Boss.
3. **Four temporary items:** long/short paddles and fast/slow next-hit charges, with expiry and reset rules.
4. **Brick challenge:** clear formations of 24 and 22 shield bricks.
5. **Three-phase Boss:** visible shielded Boss, moving shields with red warnings/bullets, then an exposed moving 20-HP core.

Supporting features include eight palettes, English/Chinese, remapping, nine selectable sound cues, history and configuration-specific rankings. Local two-player results are history-only; demos and abandoned games are excluded.

### Techniques beyond the lectures

Swept circle contacts use geometric intersection principles [3](#ref-3). Predictive interception has related background in Reynolds's pursuit [4](#ref-4); our wall-reflection calculation, AI tuning, 25% moving-paddle carry and gameplay rules are team design choices.

`CsvRows` uses RFC 4180's quote/doubled-quote conventions [5](#ref-5), but rejects multiline names. `HistoryStore` uses file locking and atomic replacement; settings load through `Properties` [6](#ref-6). Unsupported atomic moves fail visibly rather than silently overwriting history. `SoundPlayer` uses `AudioClip` [7](#ref-7). References document underlying techniques/API contracts, not authorship of project-specific code.

## Local data and limitations

Packaged history/preferences use `%LOCALAPPDATA%/Pong` (user-home fallback) on Windows or `~/Library/Application Support/Pong` on macOS, following per-user directory conventions [9](#ref-9). Development uses `pong/data`; `-Dpong.dataDir=...` overrides either route. Existing saves are not migrated automatically. Rankings are local, not networked; Linux packages are not provided.

Fonts are Barlow and Chakra Petch; their bundled [Barlow OFL](pong/resources/org/comp2059/pong/fx/fonts/Barlow-OFL.txt) and [Chakra Petch OFL](pong/resources/org/comp2059/pong/fx/fonts/ChakraPetch-OFL.txt) identify authors and redistribution terms.

## Verification

JUnit Jupiter [10](#ref-10) tests protect geometry, scoring, effects, controller timing, lifecycle and persistence using controlled clocks/randomness and temporary files. Unit, integration, regression and desktop checks are distinguished in the [test plan](Plan/test-plan.md).

P13.1's **12 December 2026** source-ZIP runs passed **433 tests each**, with zero failures/errors/skips, on macOS arm64, personal Windows x64 and a laboratory Windows desktop, using JDK 26/Maven 3.9.16/JavaFX 26.0.2. [Detailed evidence](Plan/test-plan.md#p131-source-zip-verification-12-december-2026) separates controlled GUI/audio requests from physical observations and preserves earlier gameplay dates. The table summarises existing successful assertions from that regression, not a new execution.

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
| Yiwei Zhang | [scyyz45@nottingham.edu.cn](mailto:scyyz45@nottingham.edu.cn) | Coordination/integration; domain rules, physics, scoring, computer/items, records/settings and final documentation; macOS verification. |
| Zihui Zeng | [scyzz22@nottingham.edu.cn](mailto:scyzz22@nottingham.edu.cn) | Toolchain; JavaFX navigation, solo/cooperative challenge and Boss; Windows/laboratory verification and documentation review. |

Both members contribute tests, documentation and cross-review; task ownership and dated verification are recorded in the linked plans.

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
