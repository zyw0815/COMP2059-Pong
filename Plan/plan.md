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

## [M02] Reproducible build and legacy tests

**Planned dates:** 11–14 November 2026

### Goal

Establish a reproducible Maven build and a regression test baseline for the original Pong game before fixing legacy defects.

### Planned work

- Zihui Zeng will establish the Maven build and JUnit entry point, review tracked build output and machine-specific files, and check keyboard input and window lifecycle.
- Yiwei Zhang will establish the shared test plan, write regression tests for legacy gameplay, and consolidate the defect evidence. Both members will verify the build and tests on their own computers and review each other's results.


### Tasks and issues

| Task | Issue | Scope | Assignment and review |
| --- | --- | --- | --- |
| P04 | [P04.1] Verify a clean Maven build on both development machines | Verify that both computers can build and run the original Swing game from the same clean revision with Maven and JDK 26. | **Assignee:** Zihui Zeng records the shared build and Windows launch. **Reviewer:** Yiwei Zhang independently verifies the build and launch on macOS. |
| P04 | [P04.2] Establish a repeatable JUnit entry point | Establish a common Maven entry point for JUnit and verify test discovery, failure reporting and execution on both computers. | **Assignee:** Zihui Zeng sets up the test entry point and records the results. **Reviewer:** Yiwei Zhang repeats the checks on macOS and reviews the evidence. |
| P04 | [P04.3] Remove tracked build output and machine-specific metadata | Identify and remove tracked build output and local IDE metadata while retaining project sources, required build inputs and local settings. Repeat the clean build. | **Assignee:** Zihui Zeng reviews the tracked files and records the cleanup. **Reviewer:** Yiwei Zhang reviews the changes and verifies the clean checkout. |
| P05 | [P05.1] Establish the shared test plan | Create the shared test plan in `Plan/test-plan.md` and link it from this plan. Record objectives, environments, test case IDs, planned checks and actual results. | **Assignee:** Yiwei Zhang creates the shared test plan. **Reviewer:** Zihui Zeng reviews the coverage and environment details. |
| P05 | [P05.2] Characterise legacy movement, collision and scoring | Write repeatable checks for original movement, serves, collisions, scoring and reset. Record passing behaviour and defect reproductions separately. | **Assignee:** Yiwei Zhang writes the gameplay tests and consolidates the results. **Reviewer:** Zihui Zeng reviews the assertions and repeats relevant checks. |
| P05 | [P05.3] Reproduce legacy input and window lifecycle issues | Check keyboard input, focus, repeated start and reset, and window closure. Record reproducible issues and the environments used. | **Assignee:** Zihui Zeng consolidates input and lifecycle findings. **Reviewer:** Yiwei Zhang runs the corresponding macOS checks and reviews the evidence. |
| P05 | [P05.4] Review legacy defect evidence before starting fixes | Review gameplay and lifecycle evidence. Prioritise confirmed legacy defects and record the remaining verification needed for the next milestone. | **Assignee:** Yiwei Zhang consolidates the defect evidence and handoff. **Reviewer:** Zihui Zeng reviews the build, input and lifecycle evidence. |

The Pong Maven project is in `pong/`. The [shared test plan](test-plan.md) explains how to build and run it, and records the test cases, execution results and follow-up checks.

P04.1 comes first. P04.2, P04.3 and P05.1 can start once the clean build is verified. P05.2 and P05.3 can run in parallel after P04.2 and P05.1. P05.4 follows both and records the handoff to legacy defect fixes.

### Exit criteria

- Both members can build and run the original Swing game from the same clean revision using the same Maven entry point and JDK 26 on macOS arm64 and Windows x64.
- Both members can run the same JUnit suite and distinguish passing regression checks from documented defect reproductions.
- The shared test plan records test scope, planned checks and actual results. Reproducible defects have evidence for the next milestone, and unverified cases have clear follow-up checks.

## Maintaining this plan

Add issues under the relevant milestone when they are opened. Log changes to scope, responsibilities or dates with the reason and the associated issue. At the end of each milestone, record the verified outcome and carry any unfinished work forward explicitly. Append the next milestone and its confirmed tasks as work is planned.
