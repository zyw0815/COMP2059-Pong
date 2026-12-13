# COMP2059 — AE2DMS Coursework Specification Sheet

**Updated:** September 2026

**Module convenors:**

- BOON GIIN LEE — boon-giin.lee@nottingham.edu.cn
- Nazia Anwar — nazia.anwar@nottingham.edu.cn

Sections 1–4 follow the supplied September 2026 specification text, with spacing, line breaks and Markdown formatting normalised.

## Introduction

This coursework focuses on maintaining and expanding a reimagined version of the classic arcade game, "PONG". More information on the original game and its history can be found in [Wikipedia](http://taggedwiki.zubiaga.org/new_content/719599c92d0a9546df5512e23f0cbc63).

Even though the current implementation works, the code is imperfect and lacks maintainability. The aim of this coursework is to refactor the code based on the design principles and patterns for maintainable software.

- **Issue date:** 05 October 2026
- **Submission date:** 14 December 2026 (Monday, 12 noon)
- **Late policy:** Standard Policy
- **Feedback date:** 11 January 2027 (subject to change)
- **Feedback method:** Moodle
- **Format:** Team-based, with **TWO students per team**.

## Setup

1. Create a remote git repository on the school's [GITLAB SERVER](https://csprojects2.nottingham.edu.cn/). Ensure that the **"Initialise repository with a README"** option is selected. Use this naming convention for the remote repository, **AE2DMS-CW-ID1-ID2** (e.g. AE2DMS-CW-20511035-20512059).
2. Set the repository visibility level to **PRIVATE**.
3. Refer to "[Add Users to Group](https://csprojects2.nottingham.edu.cn/help/user/group/index.md)" instructions to add two members, **z2019017** (Bryan) and **z2025091** (Nazia Anwar), as **"Maintainers"** in your repository.
4. Use `git clone` to clone the remote repository to your local machine (local repository).
5. Download the legacy code from the Coursework section on Moodle ([HERE](https://moodle.nottingham.ac.uk/mod/resource/view.php?id=9184938)).
6. Extract the compressed file to obtain the **"pong"** folder. Move this folder to your local repository.
7. Launch IntelliJ IDEA IDE and open the **"pong"** folder as a project. Configure the SDK and ensure that the game runs successfully.
8. Create three additional folders in your local repository, including **"diagram"**, **"javadocs"**, and **"video"**.
9. Push (`git add`, `git commit` and `git push`) your changes to the remote repository.
10. Verify that your remote repository has been successfully updated. Note that the folders **"diagram"**, **"javadocs"**, and **"video"** will only appear in the remote repository if they contain files.

## Assessment/Grading

The grading criteria for this coursework are assigned as follows (see the marking rubric for details), total of 100%:

| Criterion | Description |
| --- | --- |
| 01 GIT USE - 30% (Bryan) | Expert Git usage that includes (1) clear descriptive commit messages (2) effective push and merge, (3) branching proficiency use, (4) high-quality use of issues, labels and milestones, (5) suitable `.gitignore` file. |
| 02 REFACTORING - 40% (Nazia) | Code refactoring that shows effective codebase improvements. |
| 03 ADDITION - 10% (Nazia) | Innovative game additions. |
| 04 DOCUMENTATION - 10% (Bryan) | Comprehensive documentation includes concise `README.md`, well-documented Javadocs, and high-quality high-level class diagram. |
| 05 VIDEO - 10% (Bryan) | Descriptive video that highlights the work done, in MP4 format. |

**Note:** Bryan is responsible for the assessment of Git use, documentation and the video, while Nazia is responsible for refactoring and additions. If you have any questions, please email the relevant convenor and cc the other. For example, if your question concerns refactoring, please email Nazia and cc Bryan.

### To Pass (40%+)

- Create a **"PRIVATE"** git repository on the School server and actively use it for version control.
- Perform basic codebase maintenance including:
  - Informative `README.md` and Javadocs;
  - Organising source files into meaningful packages;
  - Restructuring large classes to follow design principles and patterns.
- Fix the game to function as expected.
- Add/modify the existing basic features, such as:
  - **MAIN** screen showing a game image with buttons for:
    - **START** that goes to the game screen;
    - **OPTION** that shows the screen with 8+ background colours option list;
    - **INFO** that displays the game instructions.
  - Pop-up **SCORE** screen that displays the round score after each round.
- Use Git in the basic manner, making meaningful commits with clear and descriptive commit messages.

### To Get Higher Mark

In addition to the tasks in "To Pass":

- Improve game code maintainability through refactoring using **design principles and patterns**.
- Implement **GUI design patterns** such as Model-View-Controller (MVC).
- Implement a **high-score board/history**, which shows each player's name, the date, and any other details. You can store this information in a file.
- Create meaningful **JUnit tests** (evaluated as part of the `README.md` test cases).
- Use **build files**, such as Maven or Gradle, to ensure successful project builds. Evaluate tests during refactoring.
- Add **innovative/creative game features**.
- Demonstrate **professional Git usage**, including branching, merging, clear commit messages, and repository features (label, milestone, issues). For assessment purposes, please **DO NOT DELETE the branches**.

## Deliverables

In your implementation, follow the software requirements outlined in Lab 1. To address path dependencies, test your project on different computers, particularly lab desktops, by downloading the ZIP file from your remote repository.

Your remote repository must include the following deliverables:

| No. | Deliverable | Format or limit |
| --- | --- | --- |
| 01 | Refactored source code | Project |
| 02 | High-level class diagram | Final project structure: classes, interfaces and relevant relationships |
| 03 | Javadocs | Meaningful and professional API documentation |
| 04 | `README.md` | Maximum 1,000 words, excluding test cases and tables |
| 05 | Screen-recorded video | Maximum 10 minutes; MP4 format |

### 01 Refactored source code

Submit the refactored source code for the Pong project.

### 02 High-level class diagram

Provide a high-level class diagram showing the **final project structure**, including **only classes and interfaces, together with their relevant relationships**.

### 03 Javadocs

Provide meaningful and professional Javadocs documentation.

### 04 README.md

The `README.md` must contain a **maximum of 1,000 words, excluding test cases and tables**.

It must provide a **detailed textual account of the project's development**. Do not substitute images or screenshots for written descriptions. Document all significant modifications, refactoring efforts, maintenance activities and added features implemented beyond the core requirements.

All code snippets, class names, method names and file references must be formatted correctly using **inline code blocks**.

#### Added game features

For **each added game feature**, provide:

- A clear explanation of what the feature is and its function within the game.
- A list of the classes and key methods where the feature is implemented, with all class and method names formatted using inline code blocks.

You may implement more than five additions, but **only the FIRST FIVE distinct features detailed in `README.md` will be assessed**. List them in the order you wish them to be evaluated.

#### Applied design patterns

Explicitly specify the applied design patterns, **excluding the GUI MVC pattern**. For **each pattern**, provide:

- The justification for applying it, such as addressing a specific problem, improving flexibility or reducing coupling.
- The classes and methods that implement it, with all class and method names formatted using inline code blocks.

You may implement more than five patterns, but **only the FIRST FIVE distinct patterns detailed in `README.md` will be assessed**. The five patterns should include **at least four patterns taught in this module**.

If you use the **Observer pattern**, you must implement your **own custom version**. Built-in event listeners, such as the JavaFX `InvalidationListener`, may not be used to satisfy this requirement.

Likewise, for **all design patterns**, hand-code the required classes rather than relying on implementations provided by existing libraries.

#### Software testing

If software testing is implemented, provide a **summary of the test strategy**. Detail the approach to ensuring software quality by including:

- The **testing framework** used, such as JUnit 5.
- A **standard test plan** outlining:
  - The testing objectives.
  - The types of testing performed, such as unit, integration or system testing.
  - A brief description of the testing environment.
- **Test cases for refactored or added classes and methods**. For each test case, provide all five items:
  1. **Test class**, e.g. `PlayerJumpTest`.
  2. **Method under test**, e.g. `PlayerJump.jumpHeight()`.
  3. **Input(s)**.
  4. **Expected result**.
  5. **Actual result**.

### 05 Screen-recorded video

Provide a **10-minute screen-recorded video**, in **MP4 format**, presenting a comprehensive overview of the game and its development journey.

You must **explicitly explain and demonstrate all key aspects that are subject to assessment**. Any implemented component, such as refactoring, design principles and patterns, Git usage or added game features, that is **not clearly presented and described will be excluded from the assessment**.

The video must cover the following items **in sequence**:

#### 1. Game demonstration

Begin with a detailed demonstration of the game, illustrating its:

- Gameplay.
- Core features.
- Mechanics.
- User interface.

#### 2. Git usage

Then:

- Showcase the Git history to demonstrate professional practice.
- Highlight how branches were used.
- Demonstrate the use of milestones, labels and issues for project management.
- Discuss meaningful commit messages that explain the rationale behind significant changes, including refactoring and new additions.

#### 3. Documentation, design and additions

Next:

- **Explain the high-level class diagram**, detailing how it illustrates the overall architecture of the game and the main design principles and patterns.
- **Showcase the Javadocs**, specifying content such as class descriptions, `@param` and `@return` tags for methods, in order to establish a clear API reference.
- **Clearly explain the applied design principles and design patterns listed in `README.md`**:
  - Explain **why** they are applied, including the rationale for their use.
  - Explain **where** they are applied, including the specific classes and methods involved.
- **Present the added game features**:
  - Describe each feature.
  - Show where it is implemented, including the classes and methods involved.

#### 4. Personal contributions

Finally, clearly highlight your personal contributions to:

- The codebase.
- Refactoring efforts.
- Documentation.
- Feature development.

## Penalties

*The penalty list below is retained from the previous local specification record. It was not included in the text supplied for this update.*

These penalties apply in addition to the standard late policy:

> **APPEAL ARE NOT ACCEPTED.**

| Item | Penalty | Condition |
| --- | --- | --- |
| Penalty 1 | -5 MARKS | Each incorrect document format, e.g., an MS Word file or an image instead of PDF. |
| Penalty 2 | -5 MARKS | Each incorrect media format, e.g., SWF or AVI instead of MP4. |
| Penalty 3 | -2 MARKS | Each incorrect file name. |
| Penalty 4 | -2 MARKS | Each incorrect folder name. |
| Penalty 5 | -2 MARKS | Each incorrect folder structure. |
| Penalty 6 | -1 MARK PER EXTRA WORD | `README.md` exceeding 1000 words. |
| Penalty 7 | -2 MARKS | Video duration exceeding 10 minutes, even by 0.1 seconds. |
| Penalty 8 | NO README.md | Delete/rename `README.md` will be treated as having no `README.md`. |
| Penalty 9 | ZERO MARKS FOR THE COURSEWORK | Not adding BRYAN and/or Nazia as "Maintainers". |
| Penalty 10 | ZERO MARKS FOR THE COURSEWORK | Creating a new game instead of using the code provided. |
| Penalty 11 | ZERO MARKS FOR THE COURSEWORK | The Git remote repository is PUBLIC. |
