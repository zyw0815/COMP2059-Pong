# COMP2059 Pong

## Project Overview

This coursework project refactors the provided two-player Swing Pong game into JavaFX. Active source is in `pong/`; the original implementation and its verified behaviour remain in the project history as the refactoring baseline.

## Build and Test

Import `pong/pom.xml` in IntelliJ IDEA and select JDK 26 for the project and Maven runner. In the Maven panel, run **Lifecycle → clean**, then **test** to compile Pong and run the JUnit suite. To play the JavaFX game, run **Maven → Plugins → javafx → javafx:run**, or run `mvn javafx:run` from `pong/`.

The [test plan](Plan/test-plan.md) gives the build and launch steps and records the test cases and results.

## Playing

Choose **Start**, then **Two players** or **Vs Computer**. Computer difficulty and optional power-ups are selected before Play; New Game keeps that setup. Q/A moves the left paddle; Up/Down moves the right paddle in local play. Easy tracks observations delayed by 130 ms at 600 px/s; Hard predicts with a 130 ms delay at 600 px/s. Hard adds a stable random target error on 10% of incoming flights; the other 90% have no added error. Esc pauses and opens Resume, New Game and Exit to Main Menu.

A game ends at 11 points with a two-point lead. Play opens with a three-second countdown; each point shows SCORE before the next serve. Optional centre-line items travel towards paddles: long/short changes paddle length by x1.5/x0.5 for six active seconds, while fast/slow arms the next hit with the same multipliers within six active seconds. Speed changes only on that hit. A fast flight can reach 1170 px/s. Both fast and slow flight effects end on the opponent's return before normal acceleration. Buff icons are blue, debuffs yellow; speed charges highlight only the paddle outline. A point clears all items and effects. INFO explains the rules and controls. The home preview alternates ordinary Pong and power-up Pong every twenty seconds, using independent automatic games. Computers prioritise the ball, pursue reachable blue buffs only with time to recover, and avoid yellow debuffs only when that does not compromise a return.

## Team

| Name | University email | Main responsibilities |
| --- | --- | --- |
| Yiwei Zhang | [scyyz45@nottingham.edu.cn](mailto:scyyz45@nottingham.edu.cn) | Project coordination, Pong rules, computer opposition, power-ups, rankings/settings and acceptance |
| Zihui Zeng | [scyzz22@nottingham.edu.cn](mailto:scyzz22@nottingham.edu.cn) | Build environment, home/navigation, solo/cooperative Breakout, boss gameplay and cross-machine verification |

## Project Plan

See the [project plan](Plan/plan.md) for milestone goals, planned work, acceptance criteria and the issues tracked in each phase.
