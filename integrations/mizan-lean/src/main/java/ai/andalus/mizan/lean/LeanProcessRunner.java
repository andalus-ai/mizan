package ai.andalus.mizan.lean;

import java.io.IOException;
import java.nio.file.Path;
import java.time.Duration;

/** Internal seam that keeps provider outcome tests independent of a Lean install. */
@FunctionalInterface
interface LeanProcessRunner {

    LeanProcessResult run(Path executable, String source, Duration timeout)
            throws IOException, InterruptedException;
}
