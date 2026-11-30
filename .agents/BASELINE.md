# Baseline: Java-shell

Captured during `/adopt`, before any framework work. Findings listed here are **pre-existing**: advisory for new subtasks, never blocking, unless a subtask's own changes make them worse.

## Build
- Command: `javac -Xlint:all -d <scratch>/baseline-out src/Main.java` (no Gradle build exists yet)
- Result: success (JDK 25.0.5)
- Warnings: 0 (`-Werror` also passes)

## Tests
| Level | Command | Passed | Failed | Skipped | Duration |
|---|---|---|---|---|---|
| Unit | none (no runner) | 0 | 0 | 0 | n/a |
| Integration | none (no runner) | 0 | 0 | 0 | n/a |
| E2E | none (no runner) | 0 | 0 | 0 | n/a |

### Pre-existing failures
No tests exist. A manual smoke run found these crashes (each prints a stack trace to stderr and exits 1):
| Input | Failure | Notes |
|---|---|---|
| empty line | `IndexOutOfBoundsException` at Main.java:25 | `arguments.get(0)` on an empty token list |
| `cd` with no argument | `IndexOutOfBoundsException` at Main.java:50 | |
| `type` with no argument | `IndexOutOfBoundsException` at Main.java:31 | |
| EOF without `exit` | `NoSuchElementException` from `Scanner.nextLine` at Main.java:22 | |

The happy paths (`echo` with quoting, `type`, `pwd`, `cd`, unknown command, `exit`) work. Handled error messages go to **stdout**.

Full details: `.agents/reports/baseline-tester.md`

## Static analysis
| Tool | Command | Blocking-class | Advisory | Notes |
|---|---|---|---|---|
| javac lint | `javac -Xlint:all -Werror` | 0 | 0 | passes |
| Manual review (bug patterns, STYLE.md) | n/a | 6 | 13 | the 4 crashes above plus an NPE when `HOME` is unset, and others |
| Ponytail (review only) | n/a | 0 | 4 | simplicity notes |
| Error Prone / Checkstyle / Spotless | n/a | n/a | n/a | not available yet; added with the Gradle subtask |

Advisory highlights: stray `src/Main.class` in the source tree, `package src`, trailing whitespace, a commented-out debug line, errors on stdout instead of stderr, and the builtin list duplicated between `type` and the `switch`.

Full findings: `.agents/reports/baseline-analyzer.md`

## Coverage (if available)
| Module | Line % | Notes |
|---|---|---|
| `src/Main.java` | 0 | no tests |

## Captured: 2026-11-29
