# Pong two-person plan

The plan starts on 6 November 2026. The coursework deadline is 12:00 on Monday, 14 December 2026. All dates and meeting times use Asia/Shanghai. This plan is private to GitHub. The students maintain the school GitLab and its own project records.

## 1 Roles and time

| Member | Lead work | Shared work and review |
| --- | --- | --- |
| Yiwei Zhang (20721596, `zyw0815`) | Coordinates planning and integration. Leads domain state, collision, scoring, gameplay and model extraction | Writes domain tests, contributes to additions and the diagram, and reviews UI, build, persistence and documentation |
| Zihui Zeng (20721430, `xinguangjun`) | Leads build, JavaFX views and controllers, assets and persistent records | Writes relevant tests, contributes to shared interfaces and Javadocs, and reviews model and gameplay changes |
| Both | Agree on interfaces, test on both machines and verify delivery | Use their own accounts and document their own contributions. Each person's work receives review from the other |

Both members are available to arrange work throughout the week. The suggested schedule is Tuesday 20:00–22:00 for integration and interfaces, Thursday 20:00–22:00 for implementation and review, and Sunday 15:00–18:00 for regression, integration and planning. Allow another one to three hours each for individual work. Reserve one joint check each week and adjust the schedule as needed.

## 2 Requirements and acceptance

| Reference | Required result | Source |
| --- | --- | --- |
| R01 | Run the original Pong and record startup, keys, paddles, collisions, scoring, reset and exit | Specification §§1–2, 6 and Lecture 04 pp. 22–24 |
| R02 | Main screen shows a game image, START, OPTION and INFO. OPTION offers at least eight background colours. INFO explains controls | Specification §3, Note 1 |
| R03 | Display SCORE after each round. Verify consecutive rounds, reset and consistent scoring. Agree on round semantics before implementation | Specification §3, Note 1 |
| R04 | Introduce meaningful packages, encapsulation and responsibilities. Preserve working gameplay and reproduce defects before fixing them | Specification §3 and Lectures 01, 03 and 04 |
| R05 | Show ongoing work through meaningful issues, labels, milestones, branches, commits, pushes and merges | Specification §§3–4 and marking rubric |
| R06 | Deliver the final root README, PDF diagram, IDE-generated Javadocs, MP4 and signed declaration PDF through the correct channels | Issue sheet, specification §§4 and 6 and declaration form |

| Reference | Higher-mark target |
| --- | --- |
| H01 | JavaFX MVC with separate model, view and controller responsibilities, a runnable UI and domain tests independent of the UI |
| H02 | Up to five distinct OO patterns, with at least four taught in the module for the five-pattern target. Explain the concrete participants, problem, rationale, interactions, tradeoffs and sources. MVC is assessed separately |
| H03 | Leaderboard or history with names, dates and scores. Verify first launch, persistence after restarting, ordering and invalid data |
| H04 | Reproducible Maven or Gradle build, meaningful JUnit assertions and verification from the remote ZIP on both computers and the lab desktop |
| H05 | Five distinct additions with evidence and explanations. Order the final README by the additions the team wants assessed |
| H06 | Accurate academic reasoning, consistent README, class diagram, Javadocs and tests, and clear video coverage of the assessed work |

Git accounts for 30%, refactoring 40%, additions 10%, documentation 10% and video 10%. The coursework is 75% of the module. Prioritise correctness, maintainability and genuine verification evidence.

## 3 Milestones

Use the English titles and milestone end dates below. Each milestone closes after its exit criteria have been checked by both members.

| Milestone | Dates | Yiwei Zhang | Zihui Zeng | Exit criteria |
| --- | --- | --- | --- | --- |
| Legacy Pong baseline and environment | 6–10 Nov | Confirm repository setup, trace and run the original, record observed behaviour and candidate test cases | Reproduce the baseline and check candidate JDK, JavaFX, IDEA and Scene Builder environments | Setup checked, original runnable on both computers, behaviour recorded, round semantics and toolchain blockers documented |
| Regression tests and model boundary | 11–17 Nov | Protect movement, bounds, collisions, scoring and reset before extracting responsibilities | Verify the build and test entry point, agree on the UI-model interface and run a JavaFX slice | Checks pass, the old behaviour has a comparison record, and the slice exercises an agreed model interface |
| JavaFX MVC and core gameplay | 18–23 Nov | Integrate domain and control interfaces, verify collision and round events | Implement the game view, START, OPTION, INFO, eight colours and SCORE | Core acceptance checks pass and the complete flow runs on both computers |
| Leaderboard, difficulty and match rules | 24–29 Nov | Lead difficulty and model-level checks, review storage and match rules | Lead leaderboard and match settings, verify storage and UI | Each addition has its own acceptance evidence. Records survive restart and rules keep state isolated |
| Optional additions and design review | 30 Nov–3 Dec | Evaluate and implement eligible effects, review pattern evidence | Evaluate and implement eligible statistics, review UI and output | Review pattern use and freeze the implemented feature scope |
| Cross-platform verification and documentation | 4–8 Dec | Verify final diagram, design sources and test evidence | Verify Javadocs, launch instructions, assets and storage paths | Remote ZIP runs on both computers and the lab desktop. README and documentation match the source |
| Release candidate and demo | 9–11 Dec | Verify gameplay and personal contributions, work jointly on the video | Verify packaging and personal contributions, work jointly on the video | Freeze the candidate and verify the MP4, signed declaration and delivery contents |
| Delivery buffer | 12–13 Dec | Address delivery blockers and regressions | Verify remote permissions, files and downloads | Students confirm GitLab and individual Moodle submission states |
| Submission | 14 Dec | Aim to confirm submission by 10:00 | Keep 10:00–12:00 for resolving upload issues | Complete formal delivery by 12:00 |

If the JavaFX slice or build is blocked on 17 November, resolve the toolchain and interface first. If the core flow is incomplete on 23 November, trim F4 and F5 first. Freeze new scope on 3 December and retain the delivery buffer.

## 4 Task sequence

Plan references identify tasks across platforms. Issue titles describe the work in English. Use each platform's assigned number for branches and links. Reviewers are the other member unless the row is joint work.

| Plan ref | Task | Owner | Dependencies | Target | Completion evidence |
| --- | --- | --- | --- | --- | --- |
| P01 | Verify repository setup and development workflow | Yiwei Zhang | Baseline pushed | 10 Nov | Verify permissions, branches and ignore rules, review the private English handoff, and record the actual GitLab issue and milestone |
| P02 | Record legacy Pong behaviour | Yiwei Zhang | P01, working environments | 10 Nov | Two run records with commit, OS, JDK and gameplay results, reproducible defects, and a separate smell list |
| P03 | Select a repeatable build and test entry point | Zihui Zeng | P01, alongside P02 | 17 Nov | Check JDK, OS and architecture during the baseline milestone. Record a clean build and test run during the next milestone. Review original generated output and machine-specific NetBeans configuration |
| P04 | Protect domain behaviour and extract responsibilities | Yiwei Zhang | P02, P03 | 17 Nov | Verify movement, collision, scoring and reset before and after focused changes |
| P05 | Run a JavaFX slice through the model interface | Zihui Zeng | P02, P03 and an interface agreed with P04 | 17 Nov | Working slice and documented interface |
| P06 | Implement core menu, colours, instructions and score screen | Zihui Zeng | P04, P05 | 23 Nov | R02 and R03 checks and cross-computer results |
| P07 | Integrate model and controllers and verify gameplay fixes | Yiwei Zhang | P04, P05 and integration with P06 | 23 Nov | Reproductions, before-and-after results and confirmed fixes |
| P08 | Persist leaderboard and history | Zihui Zeng | P06, P07 | 29 Nov | Restart, ranking and error handling checks |
| P09 | Add difficulty and computer control strategies | Yiwei Zhang | P06, P07 | 29 Nov | Observable differences and deterministic rule checks |
| P10 | Make match rules configurable | Zihui Zeng | P06, P07 | 29 Nov | Rule changes, winner, scoring and restart checks |
| P11 | Evaluate composable temporary effects | Yiwei Zhang | P09 and a stable core | 3 Dec | Individual, combined, repeated, expired and reset cases |
| P12 | Evaluate match statistics and summary | Zihui Zeng | P07, P08 and agreed events | 3 Dec | Known event sequence, isolated resets and accurate summary |
| P13 | Verify pattern evidence, diagram, references and test table | Yiwei Zhang | Feature freeze | 8 Dec | Evidence matches implemented classes and behaviour |
| P14 | Verify Javadocs, README and remote ZIP | Zihui Zeng | Feature freeze and review with P13 | 8 Dec | Generated docs, word count and lab/computer results |
| P15 | Verify final regression, video, contributions and declaration | Both | P13, P14 | 11 Dec | Final checklist and verified video order and length |
| P16 | Confirm formal delivery | Both individually | P15 | 14 Dec, 10:00 target | GitLab contents and permissions and both individual Moodle receipts |

P04 and P05 can progress in parallel after the smallest shared interface is agreed. Give a shared file one active owner and integrate changes in the agreed order.

## 5 Candidate additions

| Ref | Candidate | Minimum verification |
| --- | --- | --- |
| F1 | Persistent leaderboard and player history | First launch works without a file. Records survive restart, tie rules are clear and invalid data is handled |
| F2 | Selectable computer opponent difficulty | At least two meaningfully different strategies. Switching and restarting clear irrelevant control state |
| F3 | Configurable match rules | Validate settings and verify scoring, winner and restart. Define the relationship between a point, round and match |
| F4 | Composable temporary effects | Verify single, combined, repeated and expired effects and reset. Collision and scoring remain correct |
| F5 | Match statistics and summary | Verify known events, session isolation and consistency between summary and actual state |

Core menu, colour, information and score features have their own requirements. Decide the value and independence of additions before counting them. Freeze the final selection after the design review and describe implemented features only.

## 6 Candidate patterns

| Pattern | Source and possible use | Adoption condition |
| --- | --- | --- |
| Strategy | Lecture 02 pp. 4–8. Computer controls or difficulty | Delegate through a clear behavioural contract and verify each strategy |
| Custom Observer | Lecture 03 pp. 17–21. Score, round or statistics notifications | Implement subscription, unsubscription and notification. Verify removal and duplicates |
| Decorator | Lecture 02 pp. 11–17. Composable effects | Use a shared component contract and delegate to the wrapped object |
| Factory Method | Lecture 03 pp. 4–9. Shared creation workflow with varied concrete creation | A creator and overridden creation operation solve a real problem. A switch-based Simple Factory is separate |
| Template Method | Lecture 04 pp. 18–22. Distinct summary output flows | Establish real shared steps and useful variation before adding a template |

Reassess candidates at design review. An Adapter is suitable when a real interface mismatch needs translation. For each implemented pattern, record its source, concrete location, problem, participants, tradeoffs and verification. Order the final README by the five patterns to be assessed.

## 7 Workflow and completion

Follow the [handoff guide](../AGENTS.md). Open an issue, branch from `develop`, make small verified commits, and request cross-review in a PR or MR targeting `develop`. Merge ordinary work into `develop`, close the issue when acceptance is met, and remove the merged branch. Release work alone targets `main` from `develop`. Keep unconfirmed bug fixes open and unmerged until Yiwei Zhang confirms the result.

Record actual checks, commands, interface impacts, reviewer feedback and follow-up. Include the GitLab steps after every GitHub operation, including the explicit treatment of private work. Use English for all project artifacts and platform text. Students keep formal coursework work and review within the course's §5 rules.

## 8 Final acceptance and open checks

- Download the real GitLab ZIP. Verify root `README.md`, `pong/`, final PDF under `diagram/`, generated Javadocs under `javadocs/`, and the MP4 under `video/`. Build and run from the archive on both computers and a lab desktop.
- Keep the README within 1,000 words, excluding test cases and tables. Record the test framework, objectives, types, environment and each test's class, method, input, expected and actual result.
- Verify the final diagram shows classes, interfaces, packages and relationships. Generate Javadocs from final source and check descriptions and applicable tags.
- Keep the MP4 at ten minutes or less. Show gameplay, Git, documentation/design/additions, and personal contributions in order.
- Confirm the project is private and that both specified teachers are Maintainers. Both students sign one declaration and separately upload the signed PDF to Moodle.

| Open check | Owner | When |
| --- | --- | --- |
| Both computers and lab OS, architecture and JDK. Candidate JavaFX 26.0.1 build and launch | Zihui Zeng, reviewed by Yiwei Zhang | Baseline toolchain check, JavaFX slice, then final ZIP |
| Round versus match semantics and the score pop-up | Both | Baseline milestone before implementing changes |
| Distinct additions and appropriate patterns | Both | Initial design and final scope review |
| Official announcements and deadline updates | Both | Weekly and before submission |

## 9 Source index

| Source | Relevant sections |
| --- | --- |
| `Requirement/specification_sheet.pdf` (5 pages) | §§1–6, setup, grading, deliverables, AI rules and penalties |
| `Requirement/issue_sheet.pdf` (1 page) | Coursework weight, delivery formats, deadline and Moodle |
| `Requirement/marking_rubric.pdf` (1 page) | Grade bands and evidence for each criterion |
| `Requirement/declaration_form.docx` | Shared declaration, signatures and individual submission |
| Lecture 01 - Export (13 pages) | pp. 1–2 and 8–12, maintainability and understanding the existing system |
| Lecture 02 - Export (19 pages) | pp. 4–8 and 11–17, Strategy, composition and Decorator |
| Lecture 03 - Design Principles and Patterns 2 (23 pages) | pp. 2–21, SOLID, Factory Method, Singleton, Adapter, Observer and MVC |
| Lecture 04 - Export (26 pages) | pp. 3–24, behaviour preservation, small verified refactorings, Template Method and Pong baseline |
| Lecture 05 - Refactoring Skills 2 (22 pages) | pp. 2–14 and 19–20, smell categories, inspections and verification records |

The lecture PDFs are available separately in the course materials. Use the original slides and latest official announcements when confirming requirements.

## 10 Current status and next step

| Item | Verified status or remaining action |
| --- | --- |
| GitHub | Private. Zihui Zeng has write access. Both long-lived branches start from verified baseline `608f5a3` |
| School GitLab | Local baseline `0b5cc8f` includes the root README and original Pong. At the last local check the worktree was clean, only `origin/main` was recorded, and `.idea/vcs.xml` and `pong/pong.iml` were still tracked. Yiwei Zhang verifies current remote permissions and branches |
| Original Swing app | Nine Java sources compiled on macOS arm64 with JDK 26.0.2.1 and `--release 8`. The Swing window was visible. Gameplay and the second machine are pending |
| P01 | [Verify repository setup and development workflow](https://github.com/zyw0815/COMP2059-Pong/issues/5) is open in [Legacy Pong baseline and environment](https://github.com/zyw0815/COMP2059-Pong/milestone/2). Yiwei Zhang owns setup and Zihui Zeng reviews. GitLab links and actual review are pending |
| Next | Complete P01 before opening P02. Yiwei Zhang records baseline behaviour, Zihui Zeng reproduces it independently and leads P03 after setup |

Record actual task links, verification, review and remaining work as each task progresses.
