#!/usr/bin/env python3
"""Antigravity PreToolUse hook for the TDD Multi-Agent Workflow.

Enforces command safety guardrails for the TDD workflow:
- Hard-denies `git push` ("Never push" rule).
- Prompts (`ask`) before `git commit`, `sudo`, package manager installs,
  Gradle wrapper mutations, and destructive DB / Docker volume commands.
"""

import json
import re
import sys

DENY_PATTERNS = [
    (re.compile(r"(?:^|[;&|\n]\s*)git\s+(?:-[^\s]+\s+)*push(?:\s|$)"), "TDD workflow rule: agents never run `git push`."),
]

ASK_PATTERNS = [
    (re.compile(r"(?:^|[;&|\n]\s*)git\s+(?:-[^\s]+\s+)*commit(?:\s|$)"), "Confirm end-of-subtask `git commit`."),
    (re.compile(r"(?:^|[;&|\n]\s*)sudo(?:\s|$)"), "Command uses `sudo`; confirm or run manually."),
    (re.compile(r"(?:^|[;&|\n]\s*)(?:python3?\s+-m\s+)?pip3?\s+install(?:\s|$)"), "Package install (`pip install`) requires approval."),
    (re.compile(r"(?:^|[;&|\n]\s*)uv\s+(?:add|pip\s+install)(?:\s|$)"), "Package install (`uv`) requires approval."),
    (re.compile(r"(?:^|[;&|\n]\s*)poetry\s+add(?:\s|$)"), "Package install (`poetry add`) requires approval."),
    (re.compile(r"(?:^|[;&|\n]\s*)npm\s+(?:install|i|add)(?:\s|$)"), "Package install (`npm`) requires approval."),
    (re.compile(r"(?:^|[;&|\n]\s*)(?:pnpm|yarn)\s+add(?:\s|$)"), "Package install (`pnpm`/`yarn`) requires approval."),
    (re.compile(r"(?:^|[;&|\n]\s*)cargo\s+(?:add|install)(?:\s|$)"), "Package install (`cargo`) requires approval."),
    (re.compile(r"(?:^|[;&|\n]\s*)go\s+(?:get|install|mod\s+tidy)(?:\s|$)"), "Go module/package install requires approval."),
    (re.compile(r"(?:^|[;&|\n]\s*)(?:apt|apt-get|dnf|brew|choco|winget|vcpkg|conan|gem)\s+install(?:\s|$)"), "System/package install requires approval."),
    (re.compile(r"(?:^|[;&|\n]\s*)(?:npx\s+)?ng\s+add(?:\s|$)"), "Angular package install (`ng add`) requires approval."),
    (re.compile(r"(?:^|[;&|\n]\s*)npx\s+playwright\s+install(?:\s|$)"), "Playwright browser install requires approval."),
    (re.compile(r"(?:^|[;&|\n]\s*)(?:psql|dropdb)(?:\s|$)"), "Direct PostgreSQL CLI (`psql`/`dropdb`) requires confirmation."),
    (re.compile(r"(?:^|[;&|\n]\s*)docker\s+volume\s+rm(?:\s|$)"), "Removing Docker volumes requires confirmation."),
    (re.compile(r"(?:^|[;&|\n]\s*)docker\s+compose\s+down\s+[^\n;|&]*-v(?:\s|$)"), "`docker compose down -v` deletes volumes; requires confirmation."),
    (re.compile(r"(?:^|[;&|\n]\s*)(?:\./)?gradlew?\s+wrapper(?:\s|$)"), "Modifying the Gradle wrapper requires an approved install request."),
]


def evaluate(command_line: str) -> dict:
    for pattern, reason in DENY_PATTERNS:
        if pattern.search(command_line):
            return {"decision": "deny", "reason": reason}
    for pattern, reason in ASK_PATTERNS:
        if pattern.search(command_line):
            return {"decision": "ask", "reason": reason}
    return {"decision": "allow"}


def main() -> None:
    try:
        payload = json.load(sys.stdin)
    except Exception:
        print(json.dumps({"decision": "allow"}))
        return

    tool_call = payload.get("toolCall") or {}
    if tool_call.get("name") != "run_command":
        print(json.dumps({"decision": "allow"}))
        return

    args = tool_call.get("args") or {}
    command_line = args.get("CommandLine") or ""
    if not isinstance(command_line, str):
        command_line = ""

    print(json.dumps(evaluate(command_line)))


if __name__ == "__main__":
    main()
