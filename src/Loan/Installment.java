package Loan;

public class Installment {

    private final int month;
    private final double emi;
    private final double interest;
    private final double principal;
    private final double balance;

    public Installment(int month, double emi, double interest, double principal, double balance) {
        this.month = month;
        this.emi = emi;
        this.interest = interest;
        this.principal = principal;
        this.balance = balance;
    }

    public int getMonth() {
        return month;
    }

    public double getEmi() {
        return emi;
    }

    public double getInterest() {
        return interest;
    }

    public double getPrincipal() {
        return principal;
    }

    public double getBalance() {
        return balance;
    }

    public String toCsvRow() {
        return String.format("%d,%.2f,%.2f,%.2f,%.2f",
                month, emi, interest, principal, balance);
    }
}
