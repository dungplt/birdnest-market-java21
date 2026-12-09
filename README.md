# birdnest-market-java21

Backend of Birdnest Market, a marketplace for swiftlet nest (yến) trade.
This repo is the Java 21 version. It is migrated from `birdnest-market-java8`, one ticket at a time.
Each difference from the Java 8 code is in [migration-log.md](migration-log.md).

Stack: Java 21, Spring Boot 4.1.3, PostgreSQL 16, Flyway, Maven, Checkstyle, Testcontainers 2.

## 1. Prerequisites

You need these tools on Ubuntu or on WSL2 (Ubuntu):

| Tool | Version | Check |
| --- | --- | --- |
| Docker Engine and the Compose plugin | Docker 29 or later | `docker run --rm hello-world` and `docker compose version` |
| Temurin JDK | 21 (`jdk-21.0.13.1+2`) | `$HOME/.jdks/jdk-21.0.13.1+2/bin/java -version` |
| Maven | 3.9 | `mvn -v` |
| git | any recent version | `git --version` |

Notes:

- Your user must be in the `docker` group, so that Docker and the tests run without `sudo`.
  Run `sudo usermod -aG docker $USER`, then start a new shell (on WSL: `wsl --shutdown` from
  Windows, then open WSL again).
- The JDK can be in another folder. Then use your own path in place of
  `$HOME/.jdks/jdk-21.0.13.1+2` in each command below.

## 2. First run

```bash
git clone git@github.com:dungplt/birdnest-market-java21.git
cd birdnest-market-java21
export JAVA_HOME=$HOME/.jdks/jdk-21.0.13.1+2
```

Start the database (PostgreSQL 16 in Docker, port 5432):

```bash
docker compose up -d
```

Build the jar. This also runs Checkstyle and all tests, so Docker must be running:

```bash
mvn -q package
```

Start the app with the `dev` profile:

```bash
scripts/run.sh dev
```

A longer step-by-step guide, with how to find `JAVA_HOME`, is in
[scripts/README.md](scripts/README.md).

Open <http://localhost:8080/actuator/health>. The page must show `"status":"UP"` and
`"db":{"status":"UP"...}`. Stop the app with `Ctrl+C`.

Stop the database when you are done:

```bash
docker compose down
```

`docker compose down` keeps the data in the volume `birdnest-pgdata`. To delete the data too, use
`docker compose down -v`.

## 3. Profiles

| | `dev` | `prod` |
| --- | --- | --- |
| When | Local work. The default when no profile is set. | A server. |
| Database | `DB_URL`, `DB_USERNAME`, `DB_PASSWORD`. Each has a local default (`birdnest` database, user and password on `localhost:5432`). | The same variables, with no default. The app does not start without them. |
| Health details | Shown (`db` status and more) | Hidden. Only `status` is shown. |
| Log level of `com.birdnest.market` | `DEBUG` | `INFO` |

Run `prod` on a local machine against the Docker database:

```bash
export DB_URL=jdbc:postgresql://localhost:5432/birdnest
export DB_USERNAME=birdnest
export DB_PASSWORD=birdnest
scripts/run.sh prod
```

On a server, always start the app with `scripts/run.sh prod`. A plain `java -jar` starts the
`dev` profile, with the local default password and `DEBUG` logs.

## 4. JVM settings

`scripts/run.sh <profile>` reads the JVM flags from `config/jvm/<profile>.options`, one flag on
each line. Lines that start with `#` are comments. The sizes are for a machine with 8 GB of RAM.

| | `dev` | `prod` |
| --- | --- | --- |
| Heap | 256 MB at start, 1 GB maximum | 2 GB, fixed |
| Metaspace maximum | 256 MB | 384 MB |
| Garbage collector | G1 | G1, pause target 200 ms |
| Other | Faster start (`TieredStopAtLevel=1`) | GC log in `logs/gc.log` (`-Xlog:gc*`), stop on out of memory |
| Out of memory | Heap dump in `logs/` | Heap dump in `logs/` |

Why these sizes:

- `dev`: the same machine also runs VS Code, the Java language server, PostgreSQL in Docker, and
  the Maven test JVMs. So the app heap stops at 1 GB.
- `prod`: the JVM uses about 3 GB (2 GB heap and about 1 GB for metaspace, threads and code).
  PostgreSQL uses 1 to 2 GB and the OS about 1 GB. This leaves 2 to 3 GB free.

To change a value, edit the options file. Then make sure that the JVM accepts the file. This
command prints the values that the JVM uses and stops at once:

```bash
mkdir -p logs
"$JAVA_HOME/bin/java" $(grep -v -E '^\s*(#|$)' config/jvm/dev.options) \
    -XX:+PrintFlagsFinal -version | grep -E ' (InitialHeapSize|MaxHeapSize|UseG1GC) '
```

An unknown flag makes the command fail with `Unrecognized VM option`.

`mvn spring-boot:run` and the Run and Debug buttons of an IDE do not read the options files.
They use the JVM defaults.

## 5. Tests and checks

```bash
mvn -q test
```

- The tests start their own PostgreSQL container with Testcontainers. Docker must run. You do not
  need `docker compose up`.
- The first run downloads the `postgres:16-alpine` image (about 110 MB).
- Checkstyle runs in the `validate` phase of each build. A style problem stops the build. The
  rules are in `config/checkstyle/checkstyle.xml`.
- The compiler runs with `-Xlint:all -Werror`. A compiler warning stops the build.
- JaCoCo writes a coverage report after each `mvn -q test`: open `target/site/jacoco/index.html`. It is a report only. It does not stop the build.
- The test JVM prints `WARNING: A Java agent has been loaded dynamically (byte-buddy-agent ...)`.
  Mockito loads this agent on JDK 21. The warning does not stop the tests.

## 6. Configuration

Each setting has an environment variable or a property. `dev` has a default for each secret. `prod`
has none for `JWT_SECRET`, so the app does not start without it.

| Setting | Variable or property | `dev` default | `prod` |
| --- | --- | --- | --- |
| JWT signing key (HS256, 32 bytes or more) | `JWT_SECRET` | A fixed dev key | Required |
| First admin phone | `ADMIN_SEED_PHONE` | `+84900000001` | Optional. Set it with the password to create the first admin. |
| First admin password | `ADMIN_SEED_PASSWORD` | `Admin#12345` | Optional. Set it with the phone. |
| Access token life | `app.jwt.access-ttl` | `PT1H` (1 hour) | Same |
| Refresh token life | `app.jwt.refresh-ttl` | `P7D` (7 days) | Same |
| Reset code life | `app.reset-code.ttl` | `PT10M` | Same |
| Reset code wrong tries | `app.reset-code.max-attempts` | `5` | Same |
| BCrypt strength | `app.security.bcrypt-strength` | `10` | Same |

- The seed runs at start. It creates the admin only when no `ADMIN` user exists.
- In `dev`, the reset code is written to the app log (`Reset code for <phone> is <code>`). In
  `prod`, no SMS provider exists yet, so forgot password does not send a code.
- Never use the dev key or the dev admin password on a server.

## 7. Accounts and login (CR-2)

Log in as the dev admin: `POST /api/auth/login` with `{"phone":"+84900000001","password":"Admin#12345"}`.
The response has an `accessToken` and a `refreshToken`. Send the access token as
`Authorization: Bearer <accessToken>`.

| Endpoint | Who | Purpose |
| --- | --- | --- |
| `POST /api/accounts/register` | Anyone | Create a `USER` account. Phone `0xxxxxxxxx` or `+84xxxxxxxxx`, stored as `+84...`. Password 8 to 72 characters. |
| `GET /api/accounts/me`, `PUT /api/accounts/me` | Logged in | Read or change the own profile. |
| `PUT /api/accounts/me/password` | Logged in | Change the own password. All refresh tokens are revoked. |
| `POST /api/seller-requests` | Logged in | Ask to become a seller. |
| `POST /api/auth/login` | Anyone | Get an access token and a refresh token. |
| `POST /api/auth/refresh` | Anyone | Get a new access token with a refresh token. |
| `POST /api/auth/logout` | Logged in | Revoke the given refresh token. |
| `POST /api/auth/forgot-password` | Anyone | Send a reset code. Always returns 204. |
| `POST /api/auth/reset-password` | Anyone | Set a new password with the code. All refresh tokens are revoked. |
| `POST /api/admin/users/{id}/lock`, `/unlock` | `ADMIN` | Lock or unlock an account. |
| `PUT /api/admin/users/{id}/role` | `ADMIN` | Change a role. |
| `POST /api/admin/users/{id}/seller/revoke` | `ADMIN` | Remove the seller flag. |
| `POST /api/admin/seller-requests/{id}/approve`, `/reject` | `ADMIN` | Decide a seller request. |
| `GET /actuator/health` | Anyone | Health check. |

Known limits in this version:

- An access token stays valid until it expires (at most 1 hour), also after a password reset,
  a lock, or a role change. A refresh token stops at once.
- There is no limit on login or forgot password tries, and no phone check at register.
  Both are in the plan as later work.

Errors have the form `{"code":"...","message":"...","details":[...]}`. The codes are in the enum
`ErrorCode` (`common` package):

| Group | Codes |
| --- | --- |
| `COM` common | `COM-001` validation, `COM-002` malformed request, `COM-003` server error |
| `AUTH` login | `AUTH-001` not logged in, `AUTH-002` role not allowed, `AUTH-003` wrong phone or password, `AUTH-004` account locked, `AUTH-005` bad refresh token, `AUTH-006` bad reset code |
| `ACC` account | `ACC-001` phone taken, `ACC-002` old password wrong, `ACC-003` user not found, `ACC-004` cannot change self |
| `SEL` seller | `SEL-001` request pending, `SEL-002` already seller, `SEL-003` request not found, `SEL-004` request not pending, `SEL-005` not a seller |

## 7a. Differences from the Java 8 repo (CR-2)

The Java 21 code is the Java 8 code with the smallest change that builds and runs on Boot 4.1.3.
Each change has a row in [migration-log.md](migration-log.md) (68 rows for CR-2, all `REQUIRED`).
The behavior, the endpoints, the error codes, and the database are the same. These are the
changes:

| Area | Java 8 (Boot 2.7) | Java 21 (Boot 4.1) | Rows |
| --- | --- | --- | --- |
| Validation and servlet | `javax.validation`, `javax.servlet` | `jakarta.validation`, `jakarta.servlet` | 20 |
| Persistence | `javax.persistence` | `jakarta.persistence` | 4 |
| JSON | `com.fasterxml.jackson.databind` | `tools.jackson.databind` (Jackson 3). `@JsonInclude` stays in `com.fasterxml.jackson.annotation`. | 11 |
| JSON text | `JsonNode.asText()` | `JsonNode.asString()` (Jackson 3 deprecates `asText()`, and `-Werror` stops the build) | 11 |
| Security chain | `authorizeRequests()`, `antMatchers()` | Lambda DSL: `authorizeHttpRequests(...)`, `requestMatchers(...)` | 1 |
| Method security | `@EnableGlobalMethodSecurity` | `@EnableMethodSecurity` | 1 |
| Build | The four CR-2 starters | The same four starters. Boot 4.1.3 manages the versions. | 1 |
| Style | Checkstyle `CustomImportOrder` | The new imports sort in another place. The import blocks are sorted again. | the rest |

What did not change: the JWT code (Spring Security Nimbus), the Flyway file `V2__accounts.sql`,
BCrypt, the error code list, the smoke tests in `smoke/CR-2/`, and the performance test in
`perf/CR-2/`. The same smoke collections pass on both apps.

## 8. Troubleshooting

| Symptom | Cause | Fix |
| --- | --- | --- |
| `Cannot connect to the Docker daemon` | Docker is not running. | `sudo systemctl start docker` |
| `permission denied ... /var/run/docker.sock` | Your user is not in the `docker` group. | See section 1. Start a new shell after the change. |
| `Bind for 0.0.0.0:5432 failed: port is already allocated` | Another database uses port 5432, for example the `birdnest-market-java8` database. | Stop the other database: `docker compose down` in that repo. |
| `Port 8080 was already in use` | Another app uses port 8080. | Stop the other app. |
| `release version 21 not supported` or Java 11 in `mvn -v` | `JAVA_HOME` points to the system JDK 11. | `export JAVA_HOME=$HOME/.jdks/jdk-21.0.13.1+2` |
| `JAVA_HOME is not set` from `scripts/run.sh` | `JAVA_HOME` is empty in this shell. | Export it, as in section 2. |
| `No jar found in target/` | The jar is not built. | `mvn -q package` |
| `UnsupportedClassVersionError ... class file version 61.0` | The app runs on an older JDK, for example JDK 8. | Use JDK 21 in `JAVA_HOME`. |
| `prod` stops with `Failed to configure a DataSource` | A `DB_*` variable is missing. | Export `DB_URL`, `DB_USERNAME` and `DB_PASSWORD`. |
