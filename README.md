# Character Sheet Builder

The goal: build a fifth edition (2024 rules) character step by step, get a
fully calculated character sheet, and export it as a PDF.

## Status

Early development. The project is at the setup stage and there is nothing to
run yet. Progress is tracked in the
[Issues](https://github.com/carterballard123/character-sheet-builder/issues)
and [Milestones](https://github.com/carterballard123/character-sheet-builder/milestones).

## Planned features

None of these exist yet.

- **Guided builder** for characters from level 1 to 5.
- **Rules engine** that calculates the sheet on the server.
- **Accounts** with private saved characters.
- **PDF export** of the finished sheet.

## Tech stack

Versions are pinned when each part is added.

| Area | Technologies |
| --- | --- |
| Backend | Java, Spring Boot, Spring Data JPA, Spring Security, Flyway, PostgreSQL |
| Frontend | React 19, Vite, React Router 7, Tailwind CSS v4 |
| Infrastructure | Docker Compose, GitHub Actions |

## Repo layout

```
backend/        Spring Boot API             (planned)
frontend/       React app                   (planned)
data/srd/       SRD 5.2.1 content pack      (planned)
data/schema/    Content pack schema         (planned)
docs/           Project documentation
```

## Game content

This public repo will only include content from the System Reference Document
5.2.1 (SRD 5.2.1), which is available under
[CC-BY-4.0](https://creativecommons.org/licenses/by/4.0/). The app will load game
content as separate packs chosen by configuration.

Additional content packs live in a separate private repo and are not
distributed. The app will load them from the folder set in `CONTENT_REPO_PATH`.
Without it, the app will run on the SRD pack alone.

## Configuration

Copy [`.env.example`](.env.example) to `.env` and fill in your own values.
`.env` is gitignored and must never be committed.

| Variable | Purpose |
| --- | --- |
| `POSTGRES_DB` | Name of the local PostgreSQL database |
| `POSTGRES_USER` | Database user the app connects as |
| `POSTGRES_PASSWORD` | Password for that database user |
| `POSTGRES_PORT` | Host port for PostgreSQL (bound to localhost only) |
| `CONTENT_REPO_PATH` | Folder with additional content packs; leave empty for SRD only |
| `DATA_PACKS` | Comma-separated list of content packs to load |

## Development workflow

- One issue per piece of work, using the repo's task template.
- One branch per issue.
- Small commits, each referencing its issue.
- A pull request, reviewed before merging.

AI coding tools are used in development. The owner reviews every change. The
rules these tools follow are in [CLAUDE.md](CLAUDE.md).

## License

The code is released under the [MIT License](LICENSE). SRD content will carry
its own CC-BY-4.0 attribution when it is added.

## Disclaimer

This is an unofficial project. It is not affiliated with, endorsed or
sponsored by Wizards of the Coast.
