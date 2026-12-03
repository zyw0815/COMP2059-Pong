# P07.5 Cleanup Review

## Scope and baseline

This review covers production and test code after P07.6. Cleanup preserves the supported Swing entry point, JavaFX flow, whole-pixel centring, collision and scoring order, 600 px/s continuous input and the 50 ms input-recovery limit. Historical results remain in the [test plan](test-plan.md).

On 3 December 2026, the baseline clean Maven run on macOS 27.2.1 arm64, Oracle JDK 26.0.2.1 and Maven 3.9.16 passed all 161 tests, with no failures, errors or skips.

| Check | Baseline | Cleanup result |
| --- | --- | --- |
| Sonar Java | 38 findings in 17 production files; no findings in 16 test files | Not run |
| Strict Javadoc | 57 warnings; warning-as-error check failed | Not run |
| Full Maven suite | 161 passed; zero failures, errors or skips | Not run |
| IDEA project inspections | Full baseline inspection pending | Not run |
| macOS desktop | Repeat after cleanup | Not run |
| Windows verification | Repeat after cleanup | Not run |

## Analysis settings

The installed IDE is IntelliJ IDEA 2026.3.0.1, build 263.7307.353. SonarQube for IDE is 13.3.0.95473, using Sonar Java 8.46.0.59609. The standalone baseline used this installed Java analyzer and its 608-rule Sonar way profile, default parameters and resolved Maven dependencies. All 33 Java files in the production and test roots were included; generated output was excluded. The local Sonar configuration has no custom rule overrides. The project uses the existing Project Default IDEA inspection profile. Record native IDEA inspection results separately from the standalone analyzer run.

Javadoc checks cover every production source with all doclint checks enabled and warnings treated as errors. Maven uses a clean headless test run with failure on an empty suite. Repeat the same checks and thresholds after cleanup. Record any unresolved finding by rule, location and reason rather than reporting a non-empty result as zero-warning.

## Planned caller review and refactoring

- Check source, tests, launch configuration and indirect uses before removing obsolete getters, forwarding methods, unused constructors, acceleration state or default-size setters. Retain supported lifecycle operations and framework entry points.
- Clarify field ownership, names, numeric conversions, intentional empty callbacks and public Javadoc. Preserve integer midpoint rounding and existing random serve magnitudes. Review serialization intent rather than making live model state or timers serializable just to silence an inspection.
- Extract coherent face and corner contact calculations and tick decisions from complex collision methods. Preserve candidate order, same-time contact priority, overlap separation and accumulated movement limits. This follows the behaviour-preserving Extract Method approach: expose meaningful steps while keeping their inputs, outputs and ordering.
- Review shared test setup alongside production callers. Retain effective assertions and TC IDs; record the replacement coverage for any removed test or helper.

## Verification to complete

Run affected tests after each focused change, then the full suite, strict Javadoc and full static analysis. Repeat JavaFX controls, focus loss, bounds, scoring, serve waiting, Reset, restart, Leave Game, New Game and closure on macOS and Windows. Also recheck the retained Swing launch and programmatic close contract. Record measured results and remaining work here and in the shared test plan before acceptance.
