package util;

public class CurrencyConverter {

    private static final double LKR_TO_USD = 0.0032;
    private static final double LKR_TO_EUR = 0.0029;
    private static final double LKR_TO_GBP = 0.0025;

    public static double convertFromLKR(double amountLKR, String targetCurrency) {
        switch (targetCurrency.toUpperCase()) {
            case "USD":
                return amountLKR * LKR_TO_USD;
            case "EUR":
                return amountLKR * LKR_TO_EUR;
            case "GBP":
                return amountLKR * LKR_TO_GBP;
            case "LKR":
                return amountLKR;
            default:
                throw new IllegalArgumentException("Unsupported currency: " + targetCurrency);
        }
    }
}