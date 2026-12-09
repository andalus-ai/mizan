package ai.andalus.mizan.math.ir.provenance;

/** Unit used by offsets in a source span. */
public enum OffsetUnit {
    /** UTF-16 code units, matching Java String indexing. */
    UTF16_CODE_UNIT,
    /** Unicode code points. */
    UNICODE_CODE_POINT,
    /** Bytes in the source representation. */
    BYTE
}
