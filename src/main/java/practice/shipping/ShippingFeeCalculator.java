package practice.shipping;

public class ShippingFeeCalculator {
    public int calculate(int orderAmount) {
        if (orderAmount >= 30_000) {
            return 0;
        }
        return 3_000;
    }
}
