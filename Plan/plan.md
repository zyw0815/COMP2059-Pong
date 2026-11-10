# Project Plan

## [M01] Legacy Pong baseline and environment

**Planned dates:** 6–10 November 2026

### Goal

Establish a reproducible baseline for the original Pong game before refactoring.

### Planned work

- Yiwei Zhang will verify repository access, instructor roles, branches and ignore rules. After setup, he will run the original game and consolidate both gameplay observations in the baseline record.
- Zihui Zeng will review the setup, run the same baseline independently and consolidate the development environment findings from both computers.

### Tasks and issues

A task is a planned unit of work identified by a P number. Each row tracks one issue. A task can appear in several rows when its issues can be assigned and verified separately.

| Task | Issue | Scope | Assignment and review |
| --- | --- | --- | --- |
| P01 | Verify repository setup and development workflow | Check access, branches and tracked files. Initialise the README and project plan. | **Assignee:** Yiwei Zhang sets up the repository and documentation. **Reviewer:** Zihui Zeng independently verifies the acceptance checklist. |
| P02 | Record the original Pong gameplay baseline | Run the same baseline on both computers and document controls, boundaries, collisions, scoring, reset and exit in the baseline record. | **Assignees:** Both run the checks independently. Yiwei Zhang consolidates the observations and Zihui Zeng reviews them. |
| P03 | Verify both development environments | Document both members' development environments and outstanding build or JavaFX checks in the baseline record. | **Assignees:** Both record their own environments. Zihui Zeng consolidates the findings. Yiwei Zhang reviews them. |

P02 and P03 can proceed in parallel after P01 is verified and development starts. Both issues contribute to the [M01 baseline record](m01-baseline.md).

### Exit criteria

- Both members can launch the original game from the same baseline commit and have recorded their results.
- The team has compared gameplay observations and reviewed the shared baseline record, including how the original game awards points and whether it defines any round or match end conditions.
- The baseline record identifies the tested environments and any outstanding build or JavaFX checks.
- Reproducible defects and environment blockers are documented and carried forward to the milestone where they will be addressed.

## Maintaining this plan

Add issues under the relevant milestone when they are opened. Log changes to scope, responsibilities or dates with the reason and the associated issue. At the end of each milestone, record the verified outcome and carry any unfinished work forward explicitly. Append the next milestone and its confirmed tasks as work is planned.
