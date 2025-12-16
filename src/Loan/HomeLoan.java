package Loan;

import rate.RatePolicy;

public class HomeLoan extends Loan {

    public HomeLoan(double principal, double annualRate, int tenureMonths, RatePolicy ratePolicy) {
        super(principal, annualRate, tenureMonths, ratePolicy);
    }

    // For now just inherits template behaviour; hooks kept for future rules.
}
