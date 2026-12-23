package shell;

import java.io.InputStream;
import java.io.PrintStream;

/**
 * Standard input, output, and error streams passed to shell commands so stream I/O stays injectable and testable
 * without touching {@code System.in}, {@code System.out}, or {@code System.err} directly.
 *
 * @param in the standard input stream
 * @param out the standard output stream
 * @param err the standard error stream
 */
public record Io(InputStream in, PrintStream out, PrintStream err) {}
