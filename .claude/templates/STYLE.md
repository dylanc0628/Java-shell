# Style Reference: <project>

Every agent follows this file. Where it's silent, follow the **base guide**. Where the two conflict, this file wins.
Tool configs must match this file; the developer keeps them in sync.

## Base guide
<e.g. C++ Core Guidelines + Google C++ Style | LLVM | PEP 8 + Google Python | Airbnb JS | Effective Go + Google Go Style Guide | Angular style guide | typescript-eslint recommended + Prettier (React)>

## Formatting
| Rule | Value |
|---|---|
| Indent | <4 spaces> |
| Line length | <100> |
| Braces | <Allman / K&R / attached> |
| Pointer/ref alignment | <`int* p` / `int *p`> |
| Trailing whitespace / final newline | <none / yes> |
| Enforced by | <`.clang-format` / `ruff format` / prettier> |

## Naming
| Kind | Convention | Example |
|---|---|---|
| Types (class/struct/enum) | <PascalCase> | `LinkedList` |
| Functions / methods | <camelCase / snake_case> | `pushBack` |
| Variables / params | <camelCase / snake_case> | `nodeCount` |
| Member variables | <`m_` prefix / trailing `_`> | `m_head` |
| Constants / constexpr | <kPascalCase / UPPER_SNAKE> | `kDefaultCapacity` |
| Enum values | | |
| Macros | <UPPER_SNAKE, avoid> | |
| Namespaces / modules | <lowercase> | `dsa` |
| Template params | <PascalCase, `T` for single> | |
| Files | <snake_case.hpp / .cpp> | `linked_list.hpp` |

## Files & layout
- Directory layout: <`include/<proj>/`, `src/`, `tests/`, `docs/`>
- Header guards: <`#pragma once` / `PROJ_PATH_H`>
- Include order: <own header, std, third-party, project; blank line between groups>
- One <class / module> per file: <yes / no>
- Header-only templates: <yes / `.tpp` split>

## Language rules
<For C++, e.g.:>
- Standard: <C++17>; no compiler extensions
- RAII for all resources; no raw `new`/`delete` outside low-level containers (document why when you use them)
- Rule of 0 by default; when you need rule of 5, implement all of them
- `const` correctness; `noexcept` on moves and swaps where valid
- Errors: <exceptions for contract violations / `std::optional` / error codes>; never fail silently
- `auto`: <only when the type is obvious or unutterable>
- No `using namespace` in headers
- Casts: C++ casts only; no C-style casts
- Prefer `std::size_t` for sizes/indices

## Error messages & logging
- <format, levels, when to log>

## Tests
- Framework: <Catch2 / pytest / Jest>
- Layout: `tests/unit/`, `tests/integration/`, `tests/e2e/`
- File naming: <`tests/unit/test_<module>.cpp`>
- Test naming: <`"<Unit>: <behavior> when <condition>"`>
- Structure: Arrange / Act / Assert; one behavior per test case
- Tags/markers: <`[unit]`, `[integration]`, `[e2e]`, `[edge]`, `[perf]`> so each level can run on its own
- Use `SECTION`s/fixtures for shared setup, not copy-paste

## Documentation
- Tool: <Doxygen / Sphinx / TSDoc>
- Comment style: <`/** ... */` with `@brief`, `@param`, `@return`, `@throws`>
- Required on: <all public API>
- State complexity for algorithms: <yes, Big-O for time and space>
- Comments explain *why*, not *what*

## Commits
Human-managed; agents don't commit.

## Approved: <date>
