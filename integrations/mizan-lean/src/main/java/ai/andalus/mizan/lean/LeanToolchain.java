package ai.andalus.mizan.lean;

import java.nio.file.Path;
import java.time.Duration;
import java.util.Objects;
import java.util.Optional;
import java.util.Set;

/**
 * Explicit Lean executable and execution policy.
 *
 * <p>The default axiom allowlist contains the standard Lean logical axioms.
 * Applications may extend it deliberately for a controlled project. A theorem
 * depending on an unapproved axiom is not reported as proved.</p>
 */
public record LeanToolchain(
        Path executable,
        Duration defaultTimeout,
        Optional<String> version,
        Set<String> allowedAxioms) {

    private static final Set<String> STANDARD_AXIOMS =
            Set.of("propext", "Classical.choice", "Quot.sound");

    public LeanToolchain {
        Objects.requireNonNull(executable, "executable");
        if (executable.toString().isBlank()) {
            throw new IllegalArgumentException("executable must not be blank");
        }
        if (!executable.isAbsolute() && executable.getNameCount() > 1) {
            executable = executable.toAbsolutePath().normalize();
        }
        Objects.requireNonNull(defaultTimeout, "defaultTimeout");
        if (defaultTimeout.isZero() || defaultTimeout.isNegative()) {
            throw new IllegalArgumentException("defaultTimeout must be positive");
        }
        version = Objects.requireNonNull(version, "version");
        version.ifPresent(value -> requireText(value, "version"));
        allowedAxioms = Set.copyOf(Objects.requireNonNull(allowedAxioms, "allowedAxioms"));
        allowedAxioms.forEach(value -> requireText(value, "allowedAxiom"));
    }

    public LeanToolchain(Path executable) {
        this(executable, Duration.ofSeconds(30), Optional.empty(), STANDARD_AXIOMS);
    }

    public LeanToolchain(Path executable, Duration defaultTimeout) {
        this(executable, defaultTimeout, Optional.empty(), STANDARD_AXIOMS);
    }

    public static Set<String> standardAxioms() {
        return STANDARD_AXIOMS;
    }

    private static String requireText(String value, String name) {
        Objects.requireNonNull(value, name);
        if (value.isBlank()) {
            throw new IllegalArgumentException(name + " must not be blank");
        }
        return value;
    }
}
