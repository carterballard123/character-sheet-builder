# CLAUDE.md

Guidance for Claude Code in this repository. Read it before every task.

## Project

Character Sheet Builder is a character builder and sheet generator for fifth
edition (2024 rules): create a character step by step, then view the finished
sheet and export it as a PDF. This is the v2 rebuild of an earlier version,
developed as a public portfolio repo, so code quality and clear history matter
as much as features.

## Two repos (most important rule)

- **This repo is public.** It holds code, config, tests, docs, the SRD 5.2.1
  pack (CC-BY-4.0) and the pack schema.
- **Book content lives ONLY in the private sibling repo**
  `../character-sheet-builder-content`: anything from commercial sourcebooks.
  The app loads it at runtime via `CONTENT_REPO_PATH` and `DATA_PACKS` (see
  `.env.example`).
- **Never copy book content into this repo**: not in code, tests, fixtures,
  comments, examples, docs or commit messages. Never read from or write to the
  private repo folder.
- Tests and CI use SRD data only.

## Stack and layout

| Path | What | Status |
| --- | --- | --- |
| `backend/` | Spring Boot (Java, Maven), Spring Data JPA, Spring Security, Flyway, PostgreSQL | planned |
| `frontend/` | React 19, Vite, React Router 7, Tailwind v4 (npm) | planned |
| `data/srd/` | SRD 5.2.1 content pack (CC-BY-4.0) | planned |
| `data/schema/` | Content pack schema | planned |
| `docs/` | Project documentation | exists |
| Docker Compose | Local PostgreSQL | planned |
| GitHub Actions | CI | planned |
| `.env.example` | Environment variable names (no values) | exists |

## Working rules

- **Git is done by the owner.** Never run git commands that change the repo:
  add, commit, push, stash, checkout, reset, merge, rebase, branch changes,
  tags. Read-only commands are fine, e.g. `git status`, `diff`, `log` and
  `check-ignore`.
- **Secrets:** never print, echo or copy values from `.env`. Never commit
  `.env`. Keep `.env.example` names-only and update it whenever you add a
  variable.
- **Data:** don't modify or delete seeded or real data in tests; create
  temporary data and clean it up afterwards. Stop only servers you started.
- **Test tools:** the project's own test dependencies (e.g. JUnit,
  Testcontainers, Playwright) belong in `pom.xml` (test scope) or
  `package.json` (devDependencies). Tools used only for a one-off check go in
  a temp folder and are never added to either file.
- **Small steps:** each prompt is one commit of an issue. Don't touch files
  outside the stated scope.
- **Explain as you go:** explain choices and new concepts while doing the
  work, not only in the summary at the end.

## How to finish every task that changes files

Read-only tasks, such as reviews, end with their findings instead.

1. Explain what was built using the actual code (file and line).
2. List files created, changed and deleted.
3. Give exact `git add` commands by file name (never `git add .` or `-A`) and
   a commit message ending in `(#N)` (the issue number), with no
   Co-Authored-By trailer.

## Code style

- Comments explain what and WHY, kept short.
- Cite where a pattern comes from (official docs) when it isn't obvious.
- The owner must be able to explain every line: prefer plain, readable code
  over clever code.

## Security basics

The server enforces everything; the frontend is never trusted.

- Auth and ownership checks on every route that reads or changes private data,
  not only writes.
- Allow-listed request fields (no binding of arbitrary input to entities).
- Validate and length-cap all input.
- One consistent error response shape, with no stack traces.
- No secrets in frontend code.
- Never render user text as raw HTML.

## Accessibility

Target WCAG 2.2 AA: labelled form fields, full keyboard use, visible focus,
sufficient contrast, alt text for images.

## Commands

None yet. Build, test and lint commands will be added here by the backend and
frontend skeleton issues.
