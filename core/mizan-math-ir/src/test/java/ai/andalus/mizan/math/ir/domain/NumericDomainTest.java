package ai.andalus.mizan.math.ir.domain;

import static org.junit.jupiter.api.Assertions.*;

import ai.andalus.mizan.math.ir.type.ScalarType;
import org.junit.jupiter.api.Test;

class NumericDomainTest {

    @Test
    void domainsFollowMathematicalInclusionOrder() {
        assertTrue(NumericDomain.NATURAL.isSubsetOf(NumericDomain.INTEGER));
        assertTrue(NumericDomain.INTEGER.isSubsetOf(NumericDomain.REAL));
        assertFalse(NumericDomain.REAL.isSubsetOf(NumericDomain.RATIONAL));
    }

    @Test
    void joinReturnsLeastCommonListedDomain() {
        assertEquals(NumericDomain.REAL,
                NumericDomain.INTEGER.join(NumericDomain.REAL));
        assertEquals(NumericDomain.COMPLEX,
                NumericDomain.RATIONAL.join(NumericDomain.COMPLEX));
    }

    @Test
    void domainsExposeTheirCarrierScalarType() {
        assertEquals(ScalarType.INTEGER, NumericDomain.NATURAL.scalarType());
        assertEquals(ScalarType.COMPLEX, NumericDomain.COMPLEX.scalarType());
    }
}
