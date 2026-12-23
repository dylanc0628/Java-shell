package shell;

import java.io.File;
import java.io.IOException;
import java.nio.file.Path;
import java.util.List;
import java.util.Scanner;
import shell.command.Command;
import shell.command.EchoCommand;
import shell.command.ExitCommand;
import shell.command.PwdCommand;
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
            Command exitCommand = new ExitCommand();
            Command echoCommand = new EchoCommand();
            Command pwdCommand = new PwdCommand();

            while (!state.exitRequested()) {
                System.out.print("$ ");

                List<String> arguments = Tokenizer.tokenize(scanner.nextLine());
                // System.err.println(arguments);

                switch (arguments.get(0)) {
                    case "exit" -> exitCommand.run(arguments, state, io);

                    case "echo" -> echoCommand.run(arguments, state, io);

                    case "type" -> {
                        if (arguments.get(1).equals("echo")
                                || arguments.get(1).equals("exit")
                                || arguments.get(1).equals("type")
                                || arguments.get(1).equals("pwd")
                                || arguments.get(1).equals("cd")) {
                            System.out.println(arguments.get(1) + " is a shell builtin");
                        } else {
                            System.out.println(arguments.get(1)
                                    + new PathResolver(System.getenv("PATH"))
                                            .find(arguments.get(1))
                                            .map(path -> " is " + path)
                                            .orElse(": not found"));
                        }
                    }
                    case "pwd" -> pwdCommand.run(arguments, state, io);

                    case "cd" -> {
                        if (arguments.get(1).equals("~")) {
                            arguments.set(1, System.getenv("HOME"));
                        } else if (arguments.get(1).startsWith("~/")) {
                            arguments.set(
                                    1, System.getenv("HOME") + arguments.get(1).substring(1));
                        }
                        File file = new File(arguments.get(1));
                        if (!file.isAbsolute()) {
                            file = new File(state.currentDir().toFile(), arguments.get(1));
                        }
                        try {
                            if (file.isDirectory()) {
                                state.changeDir(Path.of(file.getCanonicalPath()));
                            } else {
                                System.out.println("cd: " + arguments.get(1) + ": No such file or directory");
                            }
                        } catch (IOException e) {
                            System.out.println(arguments.get(1) + " failed to execute");
                        }
                    }
                    default -> {
                        if (new PathResolver(System.getenv("PATH"))
                                .find(arguments.get(0))
                                .isPresent()) {
                            try {
                                ProcessBuilder pb = new ProcessBuilder(arguments);
                                pb.directory(state.currentDir().toFile());
                                pb.inheritIO();
                                pb.start().waitFor();
                            } catch (IOException e) {
                                System.out.println(arguments.get(0) + ": failed to execute");
                            } catch (InterruptedException e) {
                                Thread.currentThread().interrupt();
                            }
                        } else {
                            System.out.println(arguments.get(0) + ": command not found");
                        }
                    }
                }
            }
        }
    }
}
