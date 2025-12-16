package rate;

public class FloatingRatePolicy implements RatePolicy {

    private final double annualStepPercent;
    private final int stepEveryMonths;

    public FloatingRatePolicy(double annualStepPercent, int stepEveryMonths) {
        this.annualStepPercent = annualStepPercent;
        this.stepEveryMonths = stepEveryMonths;
    }

    @Override
    public double monthlyRate(double annualRatePercent, int monthNumber) {
        int steps = (monthNumber - 1) / stepEveryMonths;
        double effectiveAnnual = annualRatePercent + steps * annualStepPercent;
        return (effectiveAnnual / 100.0) / 12.0;
    }
}
