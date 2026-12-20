package ai.andalus.mizan.verification;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

import ai.andalus.mizan.math.ir.assumption.AssumptionSet;
import ai.andalus.mizan.math.ir.proposition.TruthProposition;
import java.time.Duration;
import java.util.Optional;
import org.junit.jupiter.api.Test;

class VerificationRequestTest {

    @Test
    void defaultsToNoAssumptionsAndNoTimeout() {
        var request = new VerificationRequest(TruthProposition.TRUE);

        assertEquals(AssumptionSet.empty().assumptions(), request.assumptions().assumptions());
        assertEquals(Optional.empty(), request.timeout());
        assertEquals(Optional.empty(), request.provenance());
    }

    @Test
    void acceptsExplicitPositiveTimeout() {
        var request = new VerificationRequest(TruthProposition.TRUE)
                .withTimeout(Duration.ofSeconds(5));

        assertEquals(Optional.of(Duration.ofSeconds(5)), request.timeout());
    }

    @Test
    void rejectsNonPositiveTimeout() {
        assertThrows(IllegalArgumentException.class,
                () -> new VerificationRequest(
                        TruthProposition.TRUE, AssumptionSet.empty(),
                        Optional.empty(), Optional.of(Duration.ZERO)));
        assertThrows(IllegalArgumentException.class,
                () -> new VerificationRequest(TruthProposition.TRUE)
                        .withTimeout(Duration.ofSeconds(-1)));
    }
}
