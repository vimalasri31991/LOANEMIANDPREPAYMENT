package rate;

public class FixedRatePolicy implements RatePolicy {

    @Override
    public double monthlyRate(double annualRatePercent, int monthNumber) {
        return (annualRatePercent / 100.0) / 12.0;
    }
}
