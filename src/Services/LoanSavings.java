package Services;

public class LoanSavings {

    private final double interestSaved;
    private final int monthsReduced;
    private final double totalPrepayment;

    public LoanSavings(double interestSaved, int monthsReduced, double totalPrepayment) {
        this.interestSaved = interestSaved;
        this.monthsReduced = monthsReduced;
        this.totalPrepayment = totalPrepayment;
    }

    public double getInterestSaved() {
        return interestSaved;
    }

    public int getMonthsReduced() {
        return monthsReduced;
    }

    public double getTotalPrepayment() {
        return totalPrepayment;
    }
}
