Spec snippet to write first (repo structure spec, 5–10 lines):

Monorepo with two top-level folders: /backend (Spring Boot + Gradle) and /frontend (React + Vite). Single Git repository, single main branch for the PoC (branching strategy: short-lived feature branches per step, e.g. step-5-backend-core, merged via PR/fast-forward to main; no release branches needed for a PoC). Root .gitignore covers both Java/Gradle artifacts and Node/Vite artifacts, plus any .env files holding the DIAL API key.

Sub-tasks:

Create root folder, git init
Create /backend and /frontend subfolders
Root .gitignore including at minimum: build/, .gradle/, *.class, node_modules/, dist/, .env, *.log, IDE folders (.idea/, .vscode/)
Root README.md stub (title, one-paragraph purpose, links to /backend/README.md and /frontend/README.md to be filled in later steps)
Initial commit: "chore: initialize repo structure"
Confirm git log shows the commit and git status is clean
Definition of Done:

Repo exists with /backend, /frontend, .gitignore, README.md, one clean initial commit.
No secrets committed (verify with git log -p spot check or git secrets-style scan if available).