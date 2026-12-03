# Assignment 2 --- Git Fundamentals and Collaboration

## Project

**Student Marks Analysis System**\
A Java application that stores student records and demonstrates modern
Java features such as records, predicates, functions, consumers,
streams, optional values, text blocks, and switch expressions.

Repository:
[HCL_Training](https://github.com/GOKULPRASATH-S-G/HCL_Training)

Project location in the repository:

``` text
Assignment/assignment1/
├── .gitignore
├── pom.xml
├── output screenshot/
│   └── image.png
└── src/
    └── main/
        └── java/
            ├── Main.java
            └── Student.java
```

## Git Tasks Completed

### 1. Add the project and create the initial commit

The Assignment 1 project was added to the existing HCL Training Git
repository.

``` powershell
git add "Assignment/Assignment1/"
git commit -m "Add student marks analysis project"
```

Initial project commit:

``` text
37e1d9a Add student marks analysis project
```

### 2. Create a feature branch and commit a change

A feature branch was created for the student search functionality. The
search ID/message was updated and committed.

``` powershell
git switch -c feature/student-search
git add Assignment/assignment1/src/main/java/Main.java
git commit -m "Update student search feature"
```

Feature commit:

``` text
4b6beb9 Update student search feature
```

The feature branch was merged into `main`.

### 3. Demonstrate a merge conflict

A change was committed on `main`, then another branch was created to
edit the same student-search message differently. The first attempt used
a fast-forward merge, so separate branches were created from the same
base to demonstrate a real conflict.

Branches used:

-   `conflict-branch-a`
-   `conflict-branch-b`

Git reported:

``` text
CONFLICT (content): Merge conflict in Assignment/assignment1/src/main/java/Main.java
Automatic merge failed; fix conflicts and then commit the result.
```

The conflict markers were removed in `Main.java`, a final search message
was selected, and the resolved file was staged and committed.

Resolution commit:

``` text
efabe05 Resolve student search merge conflict
```

### 4. Add a Java `.gitignore`

The `.gitignore` file excludes generated output and IDE-specific files:

``` gitignore
target/
*.class
.idea/
.vscode/
```

### 5. Push and pull from the remote repository

The local `main` branch was pushed to GitHub:

``` powershell
git push origin main
```

Push result:

``` text
5056689..f68bd11  main -> main
```

The remote pull was then checked:

``` powershell
git pull origin main
```

Git reported:

``` text
Already up to date.
```

## Useful Git Commands

``` powershell
git status
git branch
git log --oneline --graph --all
git push origin main
git pull origin main
```

## Submission Evidence

Screenshots can be included for:

-   Branch list showing the feature branches
-   Commit graph showing the project and feature commits
-   Merge-conflict message in the terminal
-   Conflict markers before resolution and the resolved file
-   Successful `git push` and `git pull` outputs

## Important Note on the Current Repository State

The merge-conflict resolution commit `efabe05` was created on
`conflict-branch-b`. The transcript shows that `main` was pushed
successfully at commit `f68bd11`; the conflict-resolution branch was not
shown as merged into `main` or pushed. The conflict demonstration is
present in the local branch history.
