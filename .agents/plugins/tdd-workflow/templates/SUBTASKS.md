# Subtasks

Status values: `pending` → `characterize` → `red` → `green` → `refactor` → `analyze` → `audit` → `awaiting-approval` → `document` → `regression` → `done` | `blocked`
Type values: `unit` | `integration` | `e2e`
Kind values: `new` | `change` (starts with AC0 characterization) | `backfill` (characterization tests only) | `tooling` (build/lint/config wiring with no product behavior)

## Index
| ID | Title | Kind | Type | Milestone | Risk | Depends on | Status |
|---|---|---|---|---|---|---|---|
| T01 | | new | unit | M1 | normal | — | pending |
| M1-INT | M1 integration | new | integration | M1 | normal | T01… | pending |

## Milestone gates
| Milestone | Status (pending / passed / failed) | Unit | Integration | E2E |
|---|---|---|---|---|
| M1 | pending | | | |

## Regression runs
Full suite (all levels, cache bypassed) at the end of every subtask. Durations in seconds.

| Subtask | Date | Result | Unit | Integration | E2E | Unit (s) | Integration (s) | E2E (s) | Total wall clock (s) |
|---|---|---|---|---|---|---|---|---|---|

---

## T01: <title>
- **Kind:** new | change | backfill | tooling
- **Type:** unit | integration | e2e
- **Milestone:** M1
- **Risk:** normal | high (<reason>)
- **Depends on:** —
- **Files (expected):** `src/...`, `src/test/...`
- **Description:** <what and why>

**Acceptance criteria**
- [ ] AC0: current behavior of <scope> pinned by characterization tests (`change` only)
- [ ] AC1: <observable behavior>
- [ ] AC2:

**Notes / assumptions**
-

**Status:** pending
**Attempts (current red test):** 0/3

---

## Approved: <date>

## Changelog
-
