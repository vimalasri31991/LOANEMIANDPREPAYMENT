package rate;

// Strategy for interest rate behaviour.[web:8]
public interface RatePolicy {
    double monthlyRate(double annualRatePercent, int monthNumber);
}
