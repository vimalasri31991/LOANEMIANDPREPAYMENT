package Loan;

public class Prepayment {

    private final int month;
    private final double amount;

    public Prepayment(int month, double amount) {
        this.month = month;
        this.amount = amount;
    }

    public int getMonth() {
        return month;
    }

    public double getAmount() {
        return amount;
    }
}
