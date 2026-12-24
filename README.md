# Character Sheet Builder

The goal: build a fifth edition (2024 rules) character step by step, get a
fully calculated character sheet, and export it as a PDF.

## Status

Early development. The backend skeleton runs: it connects to PostgreSQL and
answers a health check. There are no character features yet. Progress is
tracked in the
[Issues](https://github.com/carterballard123/character-sheet-builder/issues)
and [Milestones](https://github.com/carterballard123/character-sheet-builder/milestones).

## Planned features

None of these exist yet.

- **Guided builder** for characters from level 1 to 5.
- **Rules engine** that calculates the sheet on the server.
- **Accounts** with private saved characters.
- **PDF export** of the finished sheet.

## Tech stack

| Area | In use | Planned |
| --- | --- | --- |
| Backend | Java 25, Spring Boot 4.2, Spring Data JPA, Flyway, PostgreSQL 18 | Spring Security |
| Frontend | | React 19, Vite, React Router 7, Tailwind CSS v4 |
| Infrastructure | Docker Compose | GitHub Actions |
| Tests | JUnit, Testcontainers, JaCoCo | |

## Repo layout

```
backend/        Spring Boot API
compose.yaml    Local PostgreSQL database
.env.example    Settings to copy into .env
docs/           Project documentation
frontend/       React app                   (planned)
data/srd/       SRD 5.2.1 content pack      (planned)
data/schema/    Content pack schema         (planned)
```

## Run it locally

You need:

- [Git](https://git-scm.com/downloads)
- Java 25 JDK, for example [Eclipse Temurin](https://adoptium.net/). Check with
  `java -version`.
- [Docker Desktop](https://docs.docker.com/get-started/get-docker/), running

You don't need to install Maven or PostgreSQL. The commands are for macOS and
Linux.

**1. Get the code and create your settings file**

```bash
git clone https://github.com/carterballard123/character-sheet-builder.git
cd character-sheet-builder
cp .env.example .env
```

Open `.env` and fill in the four `POSTGRES_` values. You choose them: for
example port `5432`, and a long password of letters and digits only. Leave the
others empty.

**2. Start the database** (from the repo root)

```bash
docker compose up -d --wait
```

The database keeps the name, user and password from its first start, so
changing them in `.env` later has no effect on it.

**3. Start the backend**

```bash
cd backend
./mvnw spring-boot:run
```

It is ready when the log says `Started CharacterSheetBuilderApplication`. If
port 8080 is taken, use `SERVER_PORT=8081 ./mvnw spring-boot:run`.

**4. Check that it works** (in a second terminal)

```bash
curl http://localhost:8080/actuator/health
```

The answer should contain `"status":"UP"`.

**5. Stop everything**

Press `Ctrl+C` in the backend's terminal, then run this from the repo root:

```bash
docker compose down
```

Your data is kept for the next start.

## Tests

The tests need Docker running, but not `.env` or the database from step 2: they
start their own temporary PostgreSQL.

```bash
cd backend
./mvnw clean verify
```

This also creates a coverage report. Open `backend/target/site/jacoco/index.html`
in a browser to see which lines the tests ran.

## Game content

This public repo will only include content from the System Reference Document
5.2.1 (SRD 5.2.1), which is available under
[CC-BY-4.0](https://creativecommons.org/licenses/by/4.0/). The app will load game
content as separate packs chosen by configuration.

Additional content packs live in a separate private repo and are not
distributed. The app will load them from the folder set in `CONTENT_REPO_PATH`.
Without it, the app will run on the SRD pack alone.

## Configuration

Settings live in `.env`, a copy of [`.env.example`](.env.example). It is
gitignored and must never be committed.

| Variable | Purpose |
| --- | --- |
| `POSTGRES_DB` | Name of the local PostgreSQL database |
| `POSTGRES_USER` | Database user the app connects as |
| `POSTGRES_PASSWORD` | Password for that database user |
| `POSTGRES_PORT` | Host port for PostgreSQL (bound to localhost only) |
| `CONTENT_REPO_PATH` | Folder with additional content packs; leave empty for SRD only (not used yet) |
| `DATA_PACKS` | Comma-separated list of content packs to load (not used yet) |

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
