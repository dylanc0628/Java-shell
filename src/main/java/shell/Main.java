package shell;

import java.io.IOException;
import java.nio.file.Path;
import java.util.List;
import java.util.Optional;
import java.util.Scanner;
import shell.command.Builtins;
import shell.command.Command;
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
            Builtins builtins = new Builtins();

            while (!state.exitRequested()) {
                System.out.print("$ ");

                List<String> arguments = Tokenizer.tokenize(scanner.nextLine());
                // System.err.println(arguments);

                String commandName = arguments.get(0);
                Optional<Command> builtin = builtins.lookup(commandName);
                if (builtin.isPresent()) {
                    builtin.get().run(arguments, state, io);
                } else if (new PathResolver(System.getenv("PATH"))
                        .find(commandName)
                        .isPresent()) {
                    try {
                        ProcessBuilder pb = new ProcessBuilder(arguments);
                        pb.directory(state.currentDir().toFile());
                        pb.inheritIO();
                        pb.start().waitFor();
                    } catch (IOException e) {
                        System.out.println(commandName + ": failed to execute");
                    } catch (InterruptedException e) {
                        Thread.currentThread().interrupt();
                    }
                } else {
                    System.out.println(commandName + ": command not found");
                }
            }
        }
    }
}
