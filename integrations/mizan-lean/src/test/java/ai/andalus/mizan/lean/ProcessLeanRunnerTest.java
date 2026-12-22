package ai.andalus.mizan.lean;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.nio.file.Files;
import java.nio.file.Path;
import java.time.Duration;
import org.junit.jupiter.api.Assumptions;
import org.junit.jupiter.api.Test;

class ProcessLeanRunnerTest {

    @Test
    void invokesExecutableWithoutShellAndCapturesOutput() throws Exception {
        Assumptions.assumeFalse(System.getProperty("os.name").toLowerCase().contains("win"));

        Path executable = Files.createTempFile("fake-lean", ".sh");
        try {
            Files.writeString(executable, "#!/bin/sh\nprintf 'axioms: []\\n'\n");
            assertTrue(executable.toFile().setExecutable(true));

            var result = new ProcessLeanRunner().run(
                    executable, "theorem goal : True := by trivial",
                    Duration.ofSeconds(3));

            assertEquals(0, result.exitCode());
            assertFalse(result.timedOut());
            assertTrue(result.output().contains("axioms: []"));
        } finally {
            Files.deleteIfExists(executable);
        }
    }

    @Test
    void terminatesExecutableWhenTimeoutExpires() throws Exception {
        Assumptions.assumeFalse(System.getProperty("os.name").toLowerCase().contains("win"));

        Path executable = Files.createTempFile("fake-lean-slow", ".sh");
        try {
            Files.writeString(executable, "#!/bin/sh\nsleep 5\nprintf 'axioms: []\\n'\n");
            assertTrue(executable.toFile().setExecutable(true));

            var result = new ProcessLeanRunner().run(
                    executable, "theorem goal : True := by trivial",
                    Duration.ofMillis(50));

            assertTrue(result.timedOut());
        } finally {
            Files.deleteIfExists(executable);
        }
    }
}
