package Services;

import java.util.List;

import Loan.Prepayment;

// Builder pattern for savings.txt text.[web:14]
public class SavingsReportBuilder {

    private double interestSaved;
    private int monthsReduced;
    private double totalPrepayment;
    private List<Prepayment> prepayments;

    public SavingsReportBuilder withInterestSaved(double v) {
        this.interestSaved = v;
        return this;
    }

    public SavingsReportBuilder withMonthsReduced(int m) {
        this.monthsReduced = m;
        return this;
    }

    public SavingsReportBuilder withTotalPrepayment(double v) {
        this.totalPrepayment = v;
        return this;
    }

    public SavingsReportBuilder withPrepayments(List<Prepayment> list) {
        this.prepayments = list;
        return this;
    }

    public String buildText() {
        StringBuilder sb = new StringBuilder();
        sb.append(String.format("Interest Saved: %.2f%n", interestSaved));
        sb.append(String.format("Tenor Reduced: %d months%n", monthsReduced));
        sb.append(String.format("Total Prepayment: %.2f%n", totalPrepayment));
        if (prepayments != null && !prepayments.isEmpty()) {
            sb.append("Prepayments (month, amount):").append(System.lineSeparator());
            for (Prepayment p : prepayments) {
                sb.append(String.format("%d, %.2f%n", p.getMonth(), p.getAmount()));
            }
        }
        return sb.toString();
    }
}
