# P07.5 Cleanup Review

## Scope and baseline

This review covers production and test code after P07.6. Cleanup preserves the supported Swing entry point, JavaFX flow, whole-pixel centring, collision and scoring order, 600 px/s continuous input and the 50 ms input-recovery limit. Historical results remain in the [test plan](test-plan.md).

The checks below ran on 3 December 2026, macOS 27.2.1 arm64, Oracle JDK 26.0.2.1 and Maven 3.9.16. The baseline is the integrated P08.2 and accepted P07.6 build before P07.5 source cleanup. The cleanup build includes the caller cleanup, serialization contract, collision extraction and shared test fixtures described below.

| Check | Baseline | Cleanup result |
| --- | --- | --- |
| Installed Sonar Java analyzer | 38 findings; all 17 production and 16 test files included, with zero test findings | Zero findings across all 17 production and 17 test files; same 608 enabled rules and default thresholds; analysis exit 0 |
| Strict production Javadoc | 57 warnings; warning-as-error check failed | Zero warnings; doclint and warning-as-error check exited 0 |
| Clean full Maven suite | 161 passed; zero failures, errors or skips | 161 passed; zero failures, errors or skips; exit 0 |
| IDEA project inspections | Full baseline inspection pending | Full repeat pending; no complete IDEA result is claimed |
| Controlled Swing lifecycle | Two cycles passed against the original compiled baseline | Two cycles passed against freshly compiled cleanup classes; probe process exited 0 |
| macOS JavaFX desktop | Historical P07.6 acceptance retained | Cleanup-version physical controls, focus, rendering and normal launcher exit not run |
| Windows verification | Historical P07.6 acceptance retained | Cleanup-version verification not run |

## Analysis settings and outstanding scan

The installed IDE is IntelliJ IDEA 2026.3.0.1, build 263.7307.353. SonarQube for IDE is 13.3.0.95473, using Sonar Java 8.46.0.59609. Both standalone scans invoked this installed Java analyzer and its bundled 608-rule Sonar way profile, default parameters and resolved Maven dependencies. Test files were classified as tests. Only the complete `pong/src/` and `pong/test/` roots were included, excluding generated output. The local Sonar configuration has no custom rule overrides. These results are analyzer runs, not a completed native IDE inspection or an in-window plugin scan.

The project uses its existing Project Default IDEA inspection profile; its pre-existing `PackageWithTooFewClasses` setting was not changed. No rule was disabled, complexity threshold raised, application/test file excluded, or blanket suppression added during this cleanup. Sonar S3776 retains its default maximum cognitive complexity of 15. The baseline reported 20 for `Ball.advanceTick()` and 38 for `BallContact.sweptPaddle()`; neither these methods nor their extracted methods exceed that threshold in the final analyzer run.

The workstation was locked when native IDEA interaction was attempted. An isolated offline inspection also stopped because it could not resolve the configured SDK named `26`; a preliminary empty output was rejected rather than treated as a clean scan. After unlocking, run the full production and test inspection with the same Project Default profile, record all results, deduplicate overlap with Sonar by rule and location, and resolve or explain remaining findings before acceptance. The current compiler, Sonar and Javadoc results do not complete that IDEA check.

### Sonar findings resolved

| Baseline rule | Count | Disposition |
| --- | --- | --- |
| S2184 numeric conversion | 12 | Make floating-point drawing arithmetic explicit; compute and name the integral midpoint half-span before converting, preserving odd-span truncation |
| S1659 multiple declarations | 7 | Separate declarations; remove unused acceleration state |
| S9438 final fields | 3 | Finalize button references; make constructor-only layout state local |
| S1186 empty bodies | 3 | Explain JavaFX construction, session construction and the intentionally ignored typed-key callback |
| S1948 Swing serialization | 3 | Explicitly reject saving/restoring a live table; use the standard private serialization hooks rather than serializing clocks or creating unusable transient state |
| S2140 ineffective random integers | 2 | Remove additions that always evaluate to zero; retain the independent random direction signs and legacy cap |
| S3776 complexity | 2 | Extract tick decisions and a private paddle-sweep calculation with face and corner queries |
| S1126, S135, S3252, S5411, S9435, S3358 | 6 | Simplify the boolean return, use early returns inside the extracted corner query, reference the declaring window constant, handle the boxed focus value explicitly, and replace the nested status ternary |

Counts above cover the analyzer baseline only; IDEA findings must still be counted separately. The analyzer's own JDK reflective-access warning is a tool-runtime warning, not a finding in the game sources.

## Caller review and retained contracts

Production, test and launch/configuration searches were checked before removal. Public framework entry points and supported lifecycle operations were not classified as dead code merely because they lacked a normal Java caller.

| Area | Decision and reason |
| --- | --- |
| `Ball` acceleration fields and saved acceleration | Remove write-only state: movement and collision calculations never read it |
| `Ball.reverseDirection()` and `collisionBoundaryVertical()` | Remove uncalled paths; live scoring and replacement remain in the session/tick sequence rather than a second direct-reset route |
| `Paddle.setSizePaddle()` and mutable static default dimensions | Remove the unused setter/state; constructors retain the same default dimensions and placeholder placement |
| Two-argument `PongSessionController` constructor | Remove the unused alternate creation path; `PongGameFlow` constructs real sessions through the clock-aware constructor |
| `GameFrame` getters and help forwarding | Remove unused accessors/help paths and their duplicate references; assembly uses local table, score and layout references |
| `Main.main()` and `FxPongApplication` construction/main/start/stop | Retain supported launch and framework lifecycle entry points; JavaFX remains configured in the Maven plugin |
| `PongGame.run/reset/close()` and `GameFrame.reset/close()` | Retain the external Swing lifecycle facade, including programmatic Reset and closure; the controlled native-peer check exercises them |
| Swing panels and `SwingGameTimers` | Retain the playable Swing path and its regression coverage; JavaFX migration alone is not a reason to remove supported code |

Initial ball state now uses descriptive names. The zero-valued random additions were removed without introducing acceleration or varying the accepted serve magnitudes. The positive-only legacy cap in `randomSpeedChange()` remains separate from the signed six-pixel movement clamp. Live table serialization failed before cleanup and still fails explicitly with `NotSerializableException`; it is not a saved-game format.

## Refactoring strategy and trade-offs

This follows Lecture 04 pp.22–24 and Lecture 05 pp.19–20: identify a concrete maintenance problem, take a passing baseline, make focused behaviour-preserving changes, and rerun the affected checks.

- **Remove Dead Code / Encapsulate Field / Replace Field with Local Variable.** Remove unused routes only after caller review. Keep lifecycle facades that provide a useful external boundary instead of deleting every forwarding method. `PongGame` now owns its window privately.
- **Rename and clarify contracts.** Descriptive saved-state names, final references, explicit numeric intent and public Javadoc make ownership and rounding visible. Intentional no-op construction/callback bodies explain why they are empty.
- **Extract Method in the tick sequence.** Name scoring-line preparation, an already-missed line, the next possible miss and the protected crossing decision. The contact loop still owns its remaining travel budget and preserves the same event order.
- **Extract Class / Extract Method for a paddle sweep.** A private immutable `PaddleSweep` holds one trajectory and a snapshot of one paddle's bounds. Face and corner queries share that context without repeated long argument lists. The cost is a small per-query helper object; no public abstraction or reusable collision framework is introduced. Candidate ordering remains vertical face, horizontal face, then the same corner traversal, with strict earlier-time selection preserving ties. Inclusive validity guards also retain rejection of non-finite candidates.
- **Extract shared test fixture.** Move the helper out of `BallCollisionTest` into package-private `CollisionFixtures`, so unrelated tests no longer depend on a nested member of that test class. Remove two constant-only helper parameters and simplify one false assertion. No behavioural test or effective assertion was deleted; existing TC IDs and all 161 invocations remain.

## Verification performed

- **Clean regression:** from the repository root, `mvn -B -Djava.awt.headless=true -DfailIfNoTests=true -f pong/pom.xml clean test`. The final source run discovered and passed 161 invocations, with zero failures, errors or skips. This includes contact and next-tick scoring checks, isolated timeout child processes, session isolation, continuous-input timing, the 50 ms recovery bound and session replacement/cleanup. Existing TC-006, TC-007, TC-009, TC-010, TC-011, TC-015 and TC-016 mappings are retained.
- **Javadoc:** all production sources, resolved dependency classpath, `-Xdoclint:all -Werror -encoding UTF-8`; exit 0 and no warnings.
- **Independent tick comparison:** a deterministic local probe loaded original and cleanup classes independently. Across 30,000 controlled layouts/inputs and 90,000 successive ticks, ball position, velocity and scoring return matched exactly, including double representations. This is additional regression evidence, not a new JUnit suite or a proof for every possible state.
- **Independent contact comparison:** 50,000 direct sweep queries, including non-finite inputs, matched on null selection, time, normal and depth. The original inclusive face/corner guards and tie order were retained.
- **Serialization intent:** both original and cleanup live tables rejected serialization. Cleanup rejects explicitly for `PongTable`, rather than relying on a callback failing later in the object graph.
- **Controlled native Swing lifecycle:** a separate process created real window peers on the event-dispatch thread and invoked the production control/lifecycle APIs. In each of two cycles, Start succeeded, an injected right-line miss awarded `1:0`, facade Reset restored `0:0`, restart ran the ball clock, and facade close disposed the window, stopped both clocks and cleared held input. Both baseline and cleanup probe processes exited 0. This was a controlled API check, not physical-keyboard testing or the formal launcher's exit result.
- **Diff checks:** whitespace validation passed. README, Maven configuration, CI, accepted movement defaults and historical test results were not changed.

## Remaining verification before acceptance

1. Complete native IDEA inspections and record any justified exception by file/member, inspection and reason. Retained framework `main` methods and lifecycle facades need caller/entry-point recognition, not deletion just to remove an unused warning.
2. On the cleanup build, repeat the real JavaFX launch with `mvn javafx:run`: Q/A and Up/Down, independent and opposite input, release/focus loss, bounds, scoring and 1500 ms serve wait, input during the wait, Reset/start, Leave Game/New Game, Exit and title-bar closure. Confirm the accepted 600 px/s feel and normal launcher exit on macOS and Windows. Controlled-clock assertions already cover the 50 ms input-recovery limit; distinguish those assertions from visual feel.
3. Zihui Zeng reviews removed paths, fixture/assertion preservation and warning dispositions, runs the clean Windows Maven suite and both static scans, and records his desktop results. Preserve the historical P07.6 acceptance separately.
4. Keep P07.5 open until both platforms and the complete inspection record are reviewed. CI runs for a merge request into `develop`; a task-branch push alone does not trigger the existing workflow.
