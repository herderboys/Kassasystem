package checkout;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

import java.util.stream.Stream;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;

public class VATTest {
    @Test
    void calculatesVatFromSmallNetPrice() {
        VAT vat = new VAT25();
        assertEquals(new Money(25), vat.calculateVatFromNetPrice(new Money(100)));
        assertEquals(new Money(1), vat.calculateVatFromNetPrice(new Money(3)));
    }

    @Test
    void priceExcludingVatCannotBeNull() {
        VAT vat = new VAT25();
        assertThrows(IllegalArgumentException.class, () -> vat.calculateVatFromNetPrice(null));
    }

    @Test
    void calculatesVatFromPriceExcludingVat() {
        VAT vat = new VAT25();
        Money priceExcludingVat = new Money(10000);

        assertEquals(new Money(2500), vat.calculateVatFromNetPrice(priceExcludingVat));

        VAT twelvePercentVat = new VAT12();
        assertEquals(new Money(1200), twelvePercentVat.calculateVatFromNetPrice(priceExcludingVat));

        VAT sixPercentVat = new VAT6();
        assertEquals(new Money(600), sixPercentVat.calculateVatFromNetPrice(priceExcludingVat));

        VAT zeroPercentVat = new VAT0();
        assertEquals(new Money(0), zeroPercentVat.calculateVatFromNetPrice(priceExcludingVat));
        assertEquals(new Money(0), zeroPercentVat.calculateVatFromNetPrice(new Money(100)));
    }

    @ParameterizedTest
    @MethodSource("vatRates")
    void vatReturnsItsVatRate(VAT vat, int expectedVatRate) {
        assertEquals(expectedVatRate, vat.getVatRate());
    }

    static Stream<Arguments> vatRates() {
        return Stream.of(
                Arguments.of(new VAT0(), 0),
                Arguments.of(new VAT6(), 6),
                Arguments.of(new VAT12(), 12),
                Arguments.of(new VAT25(), 25)
        );
    }
}
