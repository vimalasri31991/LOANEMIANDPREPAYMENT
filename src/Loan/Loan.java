package Loan;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.stream.Collectors;

import exceptions.InvalidTenorException;
import exceptions.PrepaymentExceedsBalanceException;
import rate.RatePolicy;

public abstract class Loan {

    protected final double principal;
    protected final double annualRate;      // in percent, e.g. 8.5
    protected final int tenureMonths;
    protected final RatePolicy ratePolicy;
    protected final List<Prepayment> prepayments = new ArrayList<>();

    protected Loan(double principal, double annualRate, int tenureMonths, RatePolicy ratePolicy) {
        if (tenureMonths <= 0) {
            throw new InvalidTenorException("Tenure must be positive");
        }
        if (principal <= 0) {
            throw new IllegalArgumentException("Principal must be positive");
        }
        this.principal = principal;
        this.annualRate = annualRate;
        this.tenureMonths = tenureMonths;
        this.ratePolicy = ratePolicy;
    }


    public void addPrepayment(Prepayment p) {
        prepayments.add(p);
    }

    public List<Prepayment> getPrepayments() {
        return new ArrayList<>(prepayments);
    }

    public double getPrincipal() {
        return principal;
    }

    public int getTenureMonths() {
        return tenureMonths;
    }

    public double getAnnualRate() {
        return annualRate;
    }

    // EMI formula using constant EMI and monthly compounding.[web:2]
    public double calculateBaseEmi() {
        double monthlyRate = (annualRate / 100.0) / 12.0;
        int n = tenureMonths;
        double factor = Math.pow(1 + monthlyRate, n);
        return principal * monthlyRate * factor / (factor - 1);
    }

    // Template method: final so subclasses share core schedule logic.
    public final List<Installment> schedule() {
        List<Installment> schedule = new ArrayList<>();

        double balance = principal;
        double baseEmi = calculateBaseEmi();

        List<Prepayment> sorted = prepayments.stream()
                .sorted(Comparator.comparingInt(Prepayment::getMonth))
                .collect(Collectors.toList());

        int prepayIndex = 0;

        for (int month = 1; month <= tenureMonths && balance > 0.01; month++) {
            double monthlyRate = ratePolicy.monthlyRate(annualRate, month);
            double interest = balance * monthlyRate;
            double principalPart = Math.min(baseEmi - interest, balance);
            double emiPaid = principalPart + interest;

            // Apply scheduled prepayments in this month
            while (prepayIndex < sorted.size()
                    && sorted.get(prepayIndex).getMonth() == month) {

                double amt = sorted.get(prepayIndex).getAmount();
                if (amt > balance - principalPart + 0.01) {
                    throw new PrepaymentExceedsBalanceException(
                            "Prepayment " + amt + " exceeds remaining balance");
                }
                balance -= amt;
                onPrepaymentApplied(month, amt, balance);
                prepayIndex++;
            }

            balance -= principalPart;
            if (balance < 0) {
                balance = 0;
            }

            Installment inst = new Installment(month, emiPaid, interest, principalPart, balance);
            schedule.add(inst);
            onInstallmentCreated(inst);

            if (balance <= 0.01) {
                break; // tenor reduced
            }
        }
        return schedule;
    }

    // Hooks for subclasses (Template pattern)
    protected void onInstallmentCreated(Installment installment) {
        // default no-op
    }

    protected void onPrepaymentApplied(int month, double amount, double newBalance) {
        // default no-op
    }


	public RatePolicy getRatePolicy() {
		
		return ratePolicy;
	}
}

