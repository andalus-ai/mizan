# Source Provenance

## Purpose

Source provenance records where a semantic artifact came from and which prior
artifacts contributed to it. It is metadata about origin and lineage, not part
of an expression's mathematical meaning.

The initial contracts live in
`ai.andalus.mizan.math.ir.provenance`:

- `SourceId` identifies a registered input source.
- `SourceDocument` describes that source by media type and optional locator
  and display name. It deliberately does not embed source content.
- `SourceSpan` is a zero-based, half-open range `[start, end)` with an
  explicit offset unit. The unit must match the source representation.
- `SourceReference` combines a source identity and span.
- `ArtifactId` identifies a semantic or generated artifact.
- `ArtifactProvenance` records direct source references and artifact parents.

## Separation of concerns

The application or workspace owns source-content retention, retrieval,
permissions, and lifecycle. Math IR stores source descriptors and references,
not file handles, parser objects, network clients, or storage implementations.
A locator is descriptive metadata; resolving it is outside the core IR.

Offsets are intentionally not assumed to be interchangeable. Java string
indices commonly use UTF-16 code units, while parsers and external formats may
use Unicode code points or bytes. Producers must declare the unit and use a
consistent source representation. Spans are half-open, so an empty range is
valid and adjacent ranges can meet without overlap.

## Artifact-level lineage first

Current expression and proposition records do not carry stable node identity.
This slice therefore records provenance against workspace-level artifact IDs
rather than changing every expression constructor or embedding metadata in
mathematical nodes.

An artifact can refer to one or more source spans, one or more parent artifacts,
or both. This supports parsed artifacts, interpreted propositions, generated
Lean source, and transformed expressions without coupling the IR to a specific
pipeline. The record rejects direct self-derivation; a workspace lineage store
must additionally detect indirect cycles and validate referenced IDs.

Node-level provenance, artifact revisions, transformation operation metadata,
and confidence/interpretation assessments require separate contracts. In
particular, confidence is not provenance, and neither is proof status.
Verification results and proof artifacts remain separate from source lineage.

## Deliberate limits

This contract does not parse LaTeX, resolve locators, retain original bytes,
assign IDs to expression nodes, define a provenance database, or claim that a
formal proof validates the correctness of an input's interpretation.
