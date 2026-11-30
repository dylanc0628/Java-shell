# M1-01 document — documentor

_Saved by the orchestrator from the documentor's hand-back._

Result: DONE. Docs only; Main.java untouched (AC3 diff still only the package line).

## Files
- `README.md` (new): overview, requirements (JDK 25), build/install, run (interactive and piped via start script), test, smoke script usage, known-bug note (four pinned crashes), layout.
- `CHANGELOG.md` (new): Unreleased — Added (Gradle build, unit suite, smoke script, README/CHANGELOG), Changed (package move), Known issues (four crashes, scheduled M4).

## Verified
- `./gradlew installDist` OK; piped `echo hi` smoke OK; `./gradlew test --rerun` OK; `baseline-smoke.sh` ALL PASS.

## Open notes
- `./gradlew run` fails with piped input (Gradle doesn't forward stdin to `run`; NoSuchElementException). README says `run` is for interactive use; interactive behavior UNVERIFIED (no TTY available).
- No Javadoc added (later subtask).

Simplicity notes: none. Install requests: none.
