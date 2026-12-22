# Project: <name>

**Mode:** new | adopted
**Stack profile:** java-gradle (`.agents/plugins/tdd-workflow/reference/stack-java-gradle.md`)
**Parts:** <e.g. backend `api/` (FastAPI), frontend `web/` (React)>

## Purpose
<one paragraph>

## Users / use cases
-

## Core features
-

## Non-goals
-

## Stack
| Area | Choice | Version | Reason |
|---|---|---|---|
| Language | | | |
| Build system | | | |
| Architecture style | | | |
| Database | PostgreSQL | <17+> | |
| DB access library | | | |
| Migration tool | | | |
| Frameworks / libraries | | | |
| Lint / static analysis | | | |
| Formatter / style guide | | | |
| Doc tool | | | |

## Test levels
| Level | Enabled | Framework | Folder | Command | Runs |
|---|---|---|---|---|---|
| Unit | yes | | `src/test/java/` | `./gradlew test` | per change |
| Integration | yes / no | | `src/integrationTest/java/` | `./gradlew integrationTest` | per change |
| E2E | yes / no | | `src/e2eTest/java/` | `./gradlew e2eTest` | end of every subtask (regression) + milestone gate + wrap-up |

## Environments / profiles
- <e.g. required env vars; services such as Postgres>

## Constraints
- Platforms:
- Performance:
- Security:

## Approved dependencies & tools
Anything not listed here needs an install request and human approval.
| Name | Version | Type (dep / dev tool) | Install command | Approved |
|---|---|---|---|---|

## Style
See `.agents/STYLE.md`.

## Commands
- Build: `<cmd>`
- Build, no tests (developer): `<cmd>`
- Test (per-change levels): `<cmd>`
- Test (all levels): `<cmd>`
- Lint: `<cmd>`
- Docs: `<cmd>`

## Approved: <date>
