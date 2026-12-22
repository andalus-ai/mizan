package ai.andalus.mizan.lean;

import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.io.InputStream;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.time.Duration;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.ExecutionException;
import java.util.concurrent.TimeUnit;

/**
 * Runs Lean directly (without a shell) in a fresh temporary directory.
 *
 * <p>Output is drained continuously but retained only up to one MiB. The
 * temporary source is removed after the process exits. This is process
 * isolation for workspace hygiene, not an operating-system security sandbox.</p>
 */
final class ProcessLeanRunner implements LeanProcessRunner {

    private static final int MAX_RETAINED_OUTPUT_BYTES = 1024 * 1024;

    @Override
    public LeanProcessResult run(Path executable, String source, Duration timeout)
            throws IOException, InterruptedException {
        var started = System.nanoTime();
        Path directory = Files.createTempDirectory("mizan-lean-");
        Process process = null;
        CompletableFuture<String> output = null;
        try {
            Path sourceFile = directory.resolve("Main.lean");
            Files.writeString(sourceFile, source, StandardCharsets.UTF_8);

            process = new ProcessBuilder(executable.toString(), sourceFile.toString())
                    .directory(directory.toFile())
                    .redirectErrorStream(true)
                    .start();

            Process runningProcess = process;
            output = CompletableFuture.supplyAsync(() -> readBoundedOutput(runningProcess.getInputStream()));

            boolean completed = process.waitFor(timeoutMillis(timeout), TimeUnit.MILLISECONDS);
            if (!completed) {
                terminate(process);
            }

            String captured = awaitOutput(output);
            return new LeanProcessResult(
                    completed ? process.exitValue() : -1,
                    captured,
                    !completed,
                    Duration.ofNanos(System.nanoTime() - started));
        } catch (InterruptedException exception) {
            if (process != null) {
                terminate(process);
            }
            if (output != null) {
                output.cancel(true);
            }
            Thread.currentThread().interrupt();
            throw exception;
        } finally {
            deleteTree(directory);
        }
    }

    private static long timeoutMillis(Duration timeout) {
        try {
            return Math.max(1L, timeout.toMillis());
        } catch (ArithmeticException exception) {
            return Long.MAX_VALUE;
        }
    }

    private static String readBoundedOutput(InputStream input) {
        try (input; var retained = new ByteArrayOutputStream()) {
            byte[] buffer = new byte[8192];
            int read;
            int remaining = MAX_RETAINED_OUTPUT_BYTES;
            boolean truncated = false;
            while ((read = input.read(buffer)) != -1) {
                int keep = Math.min(read, remaining);
                if (keep > 0) {
                    retained.write(buffer, 0, keep);
                    remaining -= keep;
                }
                if (keep < read) {
                    truncated = true;
                }
            }
            String value = retained.toString(StandardCharsets.UTF_8);
            if (truncated) {
                return value + System.lineSeparator() + "[Lean output truncated after 1 MiB]";
            }
            return value;
        } catch (IOException exception) {
            return "Unable to read Lean process output: " + exception.getMessage();
        }
    }

    private static String awaitOutput(CompletableFuture<String> output)
            throws IOException, InterruptedException {
        try {
            return output.get();
        } catch (ExecutionException exception) {
            throw new IOException("Unable to collect Lean process output", exception.getCause());
        }
    }

    private static void terminate(Process process) {
        process.descendants().forEach(ProcessHandle::destroyForcibly);
        process.destroyForcibly();
        try {
            process.waitFor(2, TimeUnit.SECONDS);
        } catch (InterruptedException exception) {
            Thread.currentThread().interrupt();
        }
    }

    private static void deleteTree(Path directory) {
        if (directory == null || !Files.exists(directory)) {
            return;
        }
        try (var paths = Files.walk(directory)) {
            paths.sorted(java.util.Comparator.reverseOrder()).forEach(path -> {
                try {
                    Files.deleteIfExists(path);
                } catch (IOException ignored) {
                    // Best-effort cleanup; process outcome remains the primary result.
                }
            });
        } catch (IOException ignored) {
            // Best-effort cleanup.
        }
    }
}
