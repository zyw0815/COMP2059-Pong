# Pong handoff and collaboration guide

## Scope and language

This directory is the private GitHub workspace for the COMP2059 legacy Pong project. The assistant may change files here and operate on `zyw0815/COMP2059-Pong`. Yiwei Zhang manages the school's GitLab separately. Provide manual instructions for that repository and keep its write operations with the students.

**Use English for every project artifact and every GitHub or GitLab operation that creates project text.** This includes issue titles, descriptions and discussions, milestone titles and descriptions, labels, branch names, commit messages, PRs and MRs, reviews, release notes, documentation, code comments, Javadocs and verification records. Preserve original course materials and identifiers. Conversation with Yiwei Zhang may follow his preferred language. Write any project text supplied for entry on either platform in English.

On handoff, read this guide, the [two-person plan](Plan/Two-Person-Plan.md) and the four original files in `Requirement/`. Check the actual working tree, remote and task state. Consult the lecture index for design questions. Course specifications and official announcements take precedence over summaries. Distinguish observed results from plans and report the next task with a named owner and acceptance criteria.

## Team and handoff

| Member | Responsibility | Cross-review |
| --- | --- | --- |
| Yiwei Zhang (`zyw0815`) | Coordinates planning and integration. Leads domain state, collision, scoring, gameplay rules and related tests | Reviews Zihui Zeng's build, UI, persistence and documentation work |
| Zihui Zeng (`xinguangjun`) | Leads toolchain, JavaFX views and controllers, assets, leaderboard and statistics. Raises interface and integration needs early | Reviews Yiwei Zhang's model, gameplay, tests and documentation |

Both members implement, verify, document and explain their own work. They are available to arrange work throughout the week. Zihui Zeng has GitHub write access. After cloning, report the current implementation, open verification gaps, the next assigned task and shared interfaces that need a decision.

Agree on read-only game state, available actions, scoring events and lifecycle before parallel work. Document event order, boundaries and error behaviour. Give shared interfaces and build entry points one owner at a time. At each joint check, record the commit, passing cases, blockers and next handoff.

## Repository layout

```text
Private GitHub/
├── .gitignore
├── README.md
├── AGENTS.md
├── Plan/Two-Person-Plan.md
├── Requirement/
└── pong/
    ├── src/org/comp2059/pong/
    ├── build.xml
    ├── manifest.mf
    ├── nbproject/
    ├── build/classes/
    └── out/production/
```

The school GitLab root contains `.gitignore`, `README.md`, and `pong/`. Put the final PDF class diagram in `diagram/`, the IDE-generated Javadocs in `javadocs/`, and the MP4 in `video/`. Empty directories appear in the remote tree when they contain tracked files. Keep eligible coursework files at the same relative paths on both platforms. GitHub's README is the internal entry point. Students maintain the formal GitLab README.

`AGENTS.md`, `Plan/`, `Requirement/` and other AI handoff materials are private GitHub material. Keep the two repositories' Git metadata, local caches and IntelliJ settings separate. Both root ignore files cover macOS and Windows metadata and IDEA configuration. If IDEA files are already tracked, remove them from the index while retaining the working copies. The original import includes NetBeans markers and compiled classes. Review those in the build task before changing their tracking. Build and launch from source without relying on those files or on paths in `nbproject/private/`.

## Baseline and verification

The original baseline is GitHub commit `608f5a3` and school GitLab local baseline `0b5cc8f`. GitHub `main` and `develop` started from the same verified baseline. Nine Java files under `pong/src/org/comp2059/pong/` implement Swing/AWT Pong without third-party dependencies. `Main.main()` calls `PongGame.run()`, which opens `GameFrame`. `PongTable` combines state, input, timing, collision and drawing. `Ball` and `Paddle` combine state and drawing, and `GameFrame` and `ScorePanel` use static cross-component access. The original Ant/NetBeans project targets Java 8 and UTF-8. There are no baseline test sources.

All nine sources compiled using JDK 26.0.2.1 on macOS arm64 with `--release 8`. The original Swing window was observed. Full gameplay, the second computer and the lab desktop remain pending. Both members use IntelliJ IDEA. JavaFX 26.0.1 is a candidate for the migration, pending the target JDK, OS and architecture checks.

From the repository root, compile the baseline into a temporary directory and launch its actual entry point.

```sh
pong_check_dir=$(mktemp -d)
javac --release 8 -encoding UTF-8 -d "$pong_check_dir" pong/src/org/comp2059/pong/*.java &&
  java -cp "$pong_check_dir" org.comp2059.pong.Main
```

Remove the temporary output after use. The Ant path has yet to be verified. Report compilation, automated tests, window launch, gameplay and cross-machine results separately. For the final build, test an archive downloaded from the remote on both computers and the lab desktop. Record the commit, OS, architecture, JDK, command, expected outcome and actual outcome.

## Git workflow

The coursework requires descriptive commits, effective branching and merges, useful issues, labels and milestones, an appropriate ignore file, and demonstrable history. The following branch rules are the team's convention.

1. Confirm the private remote, branch, worktree and task state. Open an issue before development. Give it an English title that describes the work, plus scope, owner, reviewer, dependencies and acceptance criteria. Use the platform-assigned issue number for links and branches. Plan references such as `P01` help match work across repositories and belong in the plan or issue body.
2. Use the latest `origin/develop` to create one short-lived branch per task, such as `codex/12-verify-repository-setup`. Keep `develop` long-lived. Keep `main` runnable as the baseline or release branch.
3. Commit small, coherent changes. Use an English imperative summary such as `docs(workflow): explain GitLab handoff`. Explain the reason and actual verification in the body when needed. Separate behaviour-preserving refactors from fixes and features.
4. Open a PR or MR targeting `develop`. Refer to the real issue number and report the changes, tests, remaining gaps and documentation impact. Use ordinary references when closing criteria still need to be checked.
5. The other team member reviews the diff and relevant verification. Record actual review and follow-up. Merge ordinary changes into `develop` after review, preferably preserving meaningful commits. Close the issue only when its acceptance criteria are met. Delete the merged task branch.
6. For a bug whose fix still needs Yiwei Zhang's test, keep the issue and branch open. Wait for confirmation before merging, closing or deleting.
7. Only release work merges `develop` into `main`. Review the release diff, run the release checks, and apply the agreed tag to the verified release commit when applicable. Preserve shared history.

Use English labels such as `type:chore`, `type:test`, `type:refactor`, `type:fix`, `type:feature`, `type:build` and `type:docs`. Use descriptive milestone names with dates and exit criteria. A PR or MR title describes the actual change. An AI check is distinct from the other student's review.

## Required GitLab handoff after every GitHub operation

After each GitHub action, tell Yiwei Zhang what actually happened and what he should do in GitLab next. Give the real GitHub link or commit and the branch when applicable. State whether the action has an eligible GitLab counterpart. For GitHub-only work, name the files or actions that stay private and identify the next eligible GitLab step.

For work that belongs in GitLab, provide ordered, concrete steps. Include the exact page or menu, English field values, role or assignee, source and target branches, commands to run in the **GitLab clone**, and what success looks like. Include prerequisites and stop conditions. Use the GitLab issue or MR number only after Yiwei Zhang has the real number. Explain what to replace in placeholders. Provide English titles and procedural fields as needed. The students write their own coursework discussion, reasoning, review and results.

| GitHub action | What to tell Yiwei Zhang to do in GitLab |
| --- | --- |
| Check project setup | Open the school project settings and verify Private visibility. Open project membership and confirm both instructors' Maintainer roles. Check the repository branches and baseline |
| Create a milestone or label | Open the project's milestones or labels page. Give the exact English name, date, description or colour used, and show how to verify it exists |
| Open or update an issue | Open Issues and create or update the corresponding task. Provide its English title, owner, reviewer, milestone, label, scope and acceptance criteria. Record the actual GitLab issue link |
| Create or push a task branch | Verify the GitLab remote, fetch `origin/develop`, and create a short-lived branch using the actual GitLab issue number. Provide the exact commands and tell the user to inspect the branch and diff before pushing |
| Commit an eligible change | List the eligible relative paths. Tell the user to implement and verify their own changes, stage those paths, inspect the staged diff, use an English commit summary, and push to the GitLab task branch |
| Open, review or merge a PR | In Merge Requests, choose the GitLab task branch and target `develop`. Use the real GitLab issue reference, add the other student as reviewer, and record their actual checks. Merge only after acceptance and review. Release MRs instead target `main` from `develop` |
| Close an issue, delete a branch, or publish a release | Give the correct GitLab item and the completion evidence. Close and delete only after the applicable acceptance checks. For a release, verify the target commit and agreed tag |
| Replace an issue or milestone | Identify the old and replacement items. Explain the impact on linked work. Delete existing GitLab items only with explicit direction and after checking for contributions or references that need preserving |

Start by checking the remote and working tree in the GitLab clone. For an eligible task on an existing `develop` branch, use the following sequence with the real school GitLab issue number and topic.

```sh
git remote get-url origin
git status --short --branch
git fetch origin develop
git switch --no-track -c codex/GITLAB_ISSUE_NUMBER-topic origin/develop
```

Verify the remote is the school project and the working tree is clean before creating a branch. Report missing prerequisites before advancing. After each handoff, state what is still pending. Keep platform-specific issue numbers, commits and links separate. Record review, tests and discussion only after they actually occur. Private documentation and AI-generated analysis stay on GitHub. Students independently reproduce eligible operations and work in GitLab.

## School submission and GenAI

Create a private school GitLab project named `AE2DMS-CW-20721596-20721430` with a root README. Both `z2019017` and `z2025091` must be Maintainers. Clone the school repository, import the Moodle `pong/`, run it in IntelliJ IDEA, create the delivery folders, push, and verify the remote contents. School repository permissions and branch state must be verified by the students.

Follow coursework specification §5 on both platforms. Students write the assessed code, refactors, tests, build scripts and configuration. They also write their own reflective content, declaration and video content. The assistant can explain concepts, errors and verification methods and organise the private handoff. The specification allows assistance with documentation such as Javadocs and the high-level class diagram. Students verify any such assistance and declare it in their video and declaration. Both sign the same form, convert it to PDF and individually submit it on Moodle.

## Engineering and documentation principles

- Extend the provided Pong code. Observe existing behaviour and protect it with focused checks before changing structure. Record a smell, location, intended refactoring, rationale and verification as in Lecture 05. Treat reproducible defects separately.
- Use meaningful packages and explicit responsibilities. JavaFX MVC should separate model state and rules, rendering, and input coordination. Maintain a testable model and a repeatable build. Evaluate Maven or Gradle in the build task.
- Apply OO patterns where they solve a demonstrated problem. Explain the participants, interactions, alternatives, benefits, tradeoffs and evidence. MVC is separate from the extra OO patterns. A Simple Factory is distinct from Factory Method. The assessed Observer implementation must be custom.
- Write concise English comments explaining decisions, constraints and non-obvious rules. Use Javadoc for public responsibilities and contracts. Add applicable `@param`, `@return` and `@throws` tags, and update them when signatures or contracts change. Generate the final Javadocs in the IDE.
- Record the actual issue, implementation location, verification, documentation impact and reviewer. Use temporary directories for extraction, scripts and build checks and clean them up at the end.

## Assessment and deliverables

The coursework is 75% of the module. Its assessment is Git 30%, refactoring 40%, additions 10%, documentation 10% and video 10%. The deadline in the current specification is 12:00 on Monday, 14 December 2026 (Asia/Shanghai). Check official updates.

| Area | What to verify |
| --- | --- |
| Core game | Continue the legacy Pong game. Include a main screen with a game image, START, OPTION and INFO. OPTION offers at least eight background colours. Show a SCORE pop-up after each round. Agree on round semantics before implementation |
| Refactoring | Preserve expected behaviour, use meaningful responsibilities and support the result with tests and explanations. Higher bands require JavaFX MVC and progressively at least three, four and five distinct OO patterns, with accurate academic reasoning. At least four of the five must come from the module |
| Additions | Aim for up to five distinct and justified additions. A leaderboard with names, dates and persistent results is a specification example. Present only implemented additions that can be demonstrated |
| README and tests | Keep root `README.md` within 1,000 words, excluding test cases and tables. Use inline code for source references. Record framework, objective, test type, environment, tested method, input, expected and actual result |
| Diagram and Javadocs | Provide a high-level PDF class diagram of final classes, interfaces, packages and relationships. Publish IDE-generated Javadocs under `javadocs/` |
| Video | MP4, at most ten minutes. Show gameplay, then Git, then documentation, design and additions, then personal contributions. Use clear audio and captions |
| Declaration | Both students sign the same form and individually submit the PDF on Moodle. Keep role, contribution and AI disclosures factual |

Wrong document or media format costs five marks per item. Wrong file or folder names or structure costs two marks per item. The README incurs a mark per excess word. Exceeding the video limit costs two marks. The specification lists zero-mark conditions for a public repository, missing required Maintainers, replacing the original game, missing the signed declaration and prohibited GenAI use. Bryan handles Git, documentation and video, while Nazia handles refactoring and additions. Copy both when seeking an official clarification.

Lectures 01–03 cover maintainability, responsibility, composition, SOLID and patterns. Lecture 04 covers the running baseline and small, verified refactorings. Lecture 05 covers smell categories and the record of rationale and verification. See the [plan's source index](Plan/Two-Person-Plan.md#9-source-index) for page references.
