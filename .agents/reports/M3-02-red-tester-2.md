# M3-02 red tester (2)

Targets: AC3 (null PATH returns Optional.empty()). Level: unit.

AC2: already satisfied. PathResolver.find checks isFile() && canExecute() and falls through to Optional.empty(); a test for non-executable files, directories, or no match would pass immediately. No test added for AC2.

Test added: PathResolverTest.find_nullPath_returnsEmpty (`new PathResolver(null).find("tool")` is empty).

Result: FAILS for the right reason. NullPointerException at PathResolverTest.java:42, thrown from pathValue.split(...) on a null PATH in PathResolver.find. Suggested fix: guard a null pathValue and return Optional.empty().

Not covered yet: empty PATH ("") half of AC3. "".split(":") yields [""] and resolves against "/", which is likely harmless but not yet pinned.
