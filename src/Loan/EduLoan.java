package Loan;

import rate.RatePolicy;

public class EduLoan extends Loan {

    public EduLoan(double principal, double annualRate, int tenureMonths, RatePolicy ratePolicy) {
        super(principal, annualRate, tenureMonths, ratePolicy);
    }

    // Example: could override hooks to add moratorium logic later.
}
