package shell;

import static org.assertj.core.api.Assertions.assertThat;

import java.io.IOException;
import java.io.InputStream;
import java.io.OutputStream;
import java.io.UncheckedIOException;
import java.nio.charset.StandardCharsets;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.TimeUnit;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.Timeout;

class MainProcessIT {

    @Test
    @Timeout(30)
    void mainProcess_exitCommand_printsPromptAndExitsZero() throws Exception {
        String classpath = System.getProperty("shell.classpath");
        assertThat(classpath).as("system property shell.classpath").isNotBlank();
        String java = System.getProperty("java.home") + "/bin/java";

        Process process = new ProcessBuilder(java, "-cp", classpath, "shell.Main").start();
        CompletableFuture<String> out = drain(process.getInputStream());
        // stderr is drained but never read: draining keeps the child from blocking on a full pipe.
        @SuppressWarnings("UnusedVariable")
        CompletableFuture<String> err = drain(process.getErrorStream());
        try {
            try (OutputStream stdin = process.getOutputStream()) {
                stdin.write("exit\n".getBytes(StandardCharsets.UTF_8));
            }
            assertThat(process.waitFor(20, TimeUnit.SECONDS))
                    .as("process exited in time")
                    .isTrue();
            assertThat(process.exitValue()).isZero();
            assertThat(out.get(5, TimeUnit.SECONDS)).isEqualTo("$ ");
        } finally {
            if (process.isAlive()) {
                process.destroyForcibly();
            }
            process.getInputStream().close();
            process.getErrorStream().close();
        }
    }

    private static CompletableFuture<String> drain(InputStream in) {
        return CompletableFuture.supplyAsync(() -> {
            try {
                return new String(in.readAllBytes(), StandardCharsets.UTF_8);
            } catch (IOException e) {
                throw new UncheckedIOException(e);
            }
        });
    }
}
