# Project Plan

## [M01] Legacy Pong baseline and environment

**Planned dates:** 6–10 November 2026

### Goal

Establish a reproducible baseline for the original Pong game before refactoring.

### Planned work

- Yiwei Zhang will verify repository access, instructor roles, branches and ignore rules. After setup, he will record the original controls, collisions, scoring, reset and exit behaviour.
- Zihui Zeng will review the setup, run the same baseline independently and record the operating system, JDK and launch method. He will record any toolchain blockers.

### Tasks and issues

A task is a planned unit of work identified by a P number. Each row tracks one issue. A task can appear in several rows when its issues can be assigned and verified separately.

| Task | Issue | Scope | Assignment and review |
| --- | --- | --- | --- |
| P01 | Verify repository setup and development workflow | Check access, branches and tracked files. Initialise the README and project plan. | **Assignee:** Yiwei Zhang sets up the repository and documentation. **Reviewer:** Zihui Zeng independently verifies the acceptance checklist. |
| P02 | Record the original Pong gameplay baseline | Run the same baseline on both computers. Record controls, boundaries, collisions, scoring, reset and exit behaviour. | **Assignees:** Yiwei Zhang runs the checks and consolidates the results. Zihui Zeng runs the same checks independently and reports differences. |
| P03 | Verify the development and lab environments | Record each computer's environment, check lab availability and identify build or JavaFX blockers. | **Assignees:** Zihui Zeng leads the toolchain and lab assessment. Yiwei Zhang records his own environment and reviews the combined findings. |

P02 and P03 can proceed in parallel after P01 is verified and development starts.

### Exit criteria

- Both members can launch the original game from the same baseline commit and have recorded their results.
- The team has compared gameplay observations and agreed on what counts as a round and a match.
- Reproducible defects and environment blockers have their own issues.

## Maintaining this plan

Add issues under the relevant milestone when they are opened. Log changes to scope, responsibilities or dates with the reason and the associated issue. At the end of each milestone, record the verified outcome and carry any unfinished work forward explicitly. Append the next milestone and its confirmed tasks as work is planned.
