# COMP2059 Pong

## Project Overview

This coursework project starts from the provided two-player Pong game, written in Java with Swing. The original source is in `pong/`. The team will first record the game's behaviour, then use that baseline to verify changes as the code is refactored and extended.

## Build and Test

Import `pong/pom.xml` in IntelliJ IDEA and select JDK 26 for the project and Maven runner. In the Maven panel, run **Lifecycle → clean**, then **test** to compile Pong and run the JUnit suite. To play JavaFX Pong, run `mvn javafx:run` from `pong/` using JDK 26. Click **Start Game** to play. **Reset** stops play and clears the score; **Leave Game** disposes the current session, and **New Game** opens a fresh table. Q/A controls the left paddle and Up/Down controls the right paddle.

The original Swing entry point `org.comp2059.pong.Main` remains available for regression checks until the legacy-path review.

The [test plan](Plan/test-plan.md) gives the build and launch steps and records the test cases and results.

## Team

| Name | University email | Main responsibilities |
| --- | --- | --- |
| Yiwei Zhang | [scyyz45@nottingham.edu.cn](mailto:scyyz45@nottingham.edu.cn) | Project coordination, game rules, collisions, scoring and regression checks |
| Zihui Zeng | [scyzz22@nottingham.edu.cn](mailto:scyzz22@nottingham.edu.cn) | Build environment, user interface, assets and cross-machine verification |

## Project Plan

See the [project plan](Plan/plan.md) for milestone goals, planned work, acceptance criteria and the issues tracked in each phase.
