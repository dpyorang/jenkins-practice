package practice.shipping;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;

class ShippingFeeCalculatorTest {
    private final ShippingFeeCalculator calculator = new ShippingFeeCalculator();

    @Test
    void chargesShippingBelowThreshold() {
        assertEquals(3_000, calculator.calculate(29_999));
    }

    @Test
    void shipsFreeAtThreshold() {
        assertEquals(0, calculator.calculate(30_000));
    }

    @Test
    void shipsFreeAboveThreshold() {
        assertEquals(0, calculator.calculate(30_001));
    }
}
