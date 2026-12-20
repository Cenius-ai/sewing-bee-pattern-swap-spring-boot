# Install and run — Sewing Bee Pattern Swap

## Prerequisites (installed on the machine, not by this project)

- **JDK 21** (the build targets Java 21; `java -version` should report 21.x)
- **Maven 3.9+** — optional. The repository ships the Maven wrapper (`./mvnw`), which downloads
  Maven 3.9.9 on first use. If the wrapper cannot bootstrap, the scripts fall back to the system `mvn`.
- No database, cache, mail server or internet access is needed at runtime.

## 1. Install project dependencies and build

```bash
sh install.sh
```

What it does, in order:

1. selects the Maven wrapper (falling back to the system `mvn`),
2. `package -DskipTests` — resolves the dependency tree and produces `target/sewingbee-1.0.0.jar`,
3. creates the `./data` directory for the embedded H2 database,
4. prints the start commands and exits (it never starts a server).

The script is idempotent and safe to re-run.

## 2. Run the app

```bash
sh start.sh
```

Open <http://localhost:8080>. The script rebuilds the jar only when it is missing, then runs
`java -jar target/sewingbee-1.0.0.jar` in the foreground on `0.0.0.0:${PORT:-8080}` and stays in the
foreground. Equivalent commands:

```bash
./mvnw spring-boot:run                            # dev run from sources
java -jar target/sewingbee-1.0.0.jar              # run the packaged jar
PORT=9000 sh start.sh                             # a different port
```

## 3. Seed data

Seeding is **automatic on the first boot** against an empty database: `SeedDataRunner` (a
`@PostConstruct` bean) inserts the demo members, patterns, fabric bundles, meetings, projects and swap
requests before the server accepts a request. It is guarded by a member count check, so restarting or
running it twice never duplicates a row. There is no separate seed command and no manual migration step:
Hibernate creates the schema (`ddl-auto=update`) and H2 creates the database file under `./data`.

To start over from a clean database, stop the app and delete `./data`.

## 4. Demo login

| Email | Password |
| --- | --- |
| cenius@cenius.ai | cenius |

The sign-in card shows the same credential and a one-click demo sign-in button. Other seeded members
(all with password `sewingbee`) are listed in `README.md` — use a second account in a private window to
watch a swap from both sides.

## 5. Tests

```bash
sh mvnw test
```

27 JUnit 5 + MockMvc integration tests run against an in-memory H2 database (`src/test/resources/
application.properties`): registration and sign-in, catalogue filtering, pattern CRUD and owner scoping,
the full request → accept / decline / withdraw lifecycle (including the automatic sibling decline), the
fabric-bundle handshake, and meeting projects. No network, no external services, no interactive prompts.

## Troubleshooting

| Symptom | Cause / fix |
| --- | --- |
| `Port 8080 already in use` | Another process owns the port. Stop it, or run `PORT=9000 sh start.sh`. |
| `Unable to access jarfile target/...jar` | Run `sh install.sh` (or `sh mvnw -DskipTests package`) first. |
| Database locked | Only one app instance may use the same `./data` directory. Stop the other process. |
| Old demo data after code changes | Stop the app, delete `./data`, start again — the seeder re-creates everything. |
