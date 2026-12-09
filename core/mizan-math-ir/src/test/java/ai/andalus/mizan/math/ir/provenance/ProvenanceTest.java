package ai.andalus.mizan.math.ir.provenance;

import static org.junit.jupiter.api.Assertions.*;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import org.junit.jupiter.api.Test;

class ProvenanceTest {
    @Test
    void sourceSpanUsesExplicitHalfOpenOffsets() {
        var span = new SourceSpan(3, 8, OffsetUnit.UTF16_CODE_UNIT);
        assertEquals(3, span.start());
        assertEquals(8, span.end());
        assertThrows(IllegalArgumentException.class,
                () -> new SourceSpan(8, 3, OffsetUnit.UTF16_CODE_UNIT));
        assertThrows(IllegalArgumentException.class,
                () -> new SourceSpan(-1, 2, OffsetUnit.BYTE));
    }

    @Test
    void sourceDocumentKeepsContentOutsideTheIr() {
        var document = new SourceDocument(
                new SourceId("input-1"), "text/latex",
                Optional.of("file:///math/input.tex"), Optional.of("input.tex"));
        assertEquals("text/latex", document.mediaType());
        assertEquals("input.tex", document.displayName().orElseThrow());
    }

    @Test
    void provenanceDefensivelyCopiesLineage() {
        var parents = new ArrayList<ArtifactId>();
        parents.add(new ArtifactId("source-expression"));
        var provenance = new ArtifactProvenance(
                new ArtifactId("normalized-expression"), List.of(), parents);
        parents.clear();
        assertEquals(List.of(new ArtifactId("source-expression")), provenance.derivedFrom());
    }

    @Test
    void artifactCannotDirectlyDeriveFromItself() {
        var id = new ArtifactId("artifact");
        assertThrows(IllegalArgumentException.class,
                () -> new ArtifactProvenance(id, List.of(), List.of(id)));
    }

    @Test
    void identifiersRejectBlankValues() {
        assertThrows(IllegalArgumentException.class, () -> new SourceId(" "));
        assertThrows(IllegalArgumentException.class, () -> new ArtifactId(""));
    }
}
