# COMP2059 Pong

## Project Overview

This coursework project refactors the provided two-player Swing Pong game into JavaFX. Active source is in `pong/`; the original implementation and its verified behaviour remain in the project history as the refactoring baseline.

## Build and Test

Import `pong/pom.xml` in IntelliJ IDEA and select JDK 26 for the project and Maven runner. In the Maven panel, run **Lifecycle → clean**, then **test** to compile Pong and run the JUnit suite. To play the JavaFX game, run **Maven → Plugins → javafx → javafx:run**, or run `mvn javafx:run` from `pong/`.

The [test plan](Plan/test-plan.md) gives the build and launch steps and records the test cases and results.

## Packaged Game

Portable game ZIPs include Java and JavaFX. On Windows x64, extract the whole ZIP and open `Pong/Pong.exe`; keep its adjacent directories. On macOS, choose the Apple Silicon or Intel build, extract it and open `Pong.app`. These packages are not developer-signed/notarized, so OS security confirmation may be required.

Packaged history and preferences are stored in `%LOCALAPPDATA%/Pong` on Windows (with a user-home fallback) or `~/Library/Application Support/Pong` on macOS. Development launches still use `pong/data`; existing development saves are not migrated automatically.

## Team

| Name | University email | Main responsibilities |
| --- | --- | --- |
| Yiwei Zhang | [scyyz45@nottingham.edu.cn](mailto:scyyz45@nottingham.edu.cn) | Project coordination, game rules, collisions, scoring and regression checks |
| Zihui Zeng | [scyzz22@nottingham.edu.cn](mailto:scyzz22@nottingham.edu.cn) | Build environment, user interface, assets and cross-machine verification |

## Project Plan

See the [project plan](Plan/plan.md) for milestone goals, planned work, acceptance criteria and the issues tracked in each phase.
