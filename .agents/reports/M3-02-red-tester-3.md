# M3-02 red tester 3

Level: unit. Criterion: AC3, empty-string half (`new PathResolver("").find(cmd)` is `Optional.empty()`).

Test added: `PathResolverTest.find_emptyPath_returnsEmpty` in `/home/dylanchilders/src/Java-shell/src/test/java/shell/PathResolverTest.java`. It uses command `bin/sh`, which exists as `/bin/sh` if the empty entry is resolved against `/`.

Result: FAILS for the right reason (assertion failure at PathResolverTest.java:51). `"".split(":")` gives `[""]`, and `new File("", "bin/sh")` resolves to `/bin/sh`, so `find` returns `Optional[/bin/sh]`. The other 2 tests in the class pass (3 run, 1 failed).

Note for the developer: AC4 says empty entries inside a non-empty PATH (e.g. `":/x"`) must keep the M2-05 behavior of resolving against `/`. The fix must tell the two cases apart. Treat only the whole PATH value `""` as "no directories", for example with an early `isEmpty()` check next to the null check. Don't change how entries are split or resolved.

Environment assumption: `/bin/sh` exists on the test host (it does here).
