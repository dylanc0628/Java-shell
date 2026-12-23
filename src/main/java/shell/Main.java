package shell;

import java.nio.file.Path;
import java.util.Scanner;
import shell.command.Builtins;
import shell.exec.Executor;
import shell.parse.Parser;
import shell.parse.Pipeline;
import shell.parse.Tokenizer;

// TODO: Redirection next
// TODO: Add testing
// TODO: Split Main into separate classes and a command interface

public class Main {
    // TODO(M3): DefaultCharset: Scanner(System.in) uses the platform charset; pinned behavior
    @SuppressWarnings("DefaultCharset")
    public static void main(String[] args) {
        try (Scanner scanner = new Scanner(System.in)) {
            ShellState state = new ShellState(Path.of(System.getProperty("user.dir")), System.getenv());
            Io io = new Io(System.in, System.out, System.err);
            Executor executor = new Executor(new Builtins());

            while (!state.exitRequested()) {
                System.out.print("$ ");

                Pipeline pipeline = Parser.parse(Tokenizer.tokenize(scanner.nextLine()));
                executor.execute(pipeline, state, io);
            }
        }
    }
}
