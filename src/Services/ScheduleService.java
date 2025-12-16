package Services;

import java.util.List;

import Loan.EduLoan;
import Loan.HomeLoan;
import Loan.Installment;
import Loan.Loan;
import Loan.Prepayment;

/**
 * Generates schedules and compares with/without prepayments.
 */
public class ScheduleService {

    public List<Installment> scheduleWithPrepayments(Loan loan) {
        return loan.schedule();
    }

    public List<Installment> scheduleWithoutPrepayments(Loan loan) {
        Loan clone = LoanFactory.copyWithoutPrepayments(loan);
        return clone.schedule();
    }

    public LoanSavings calculateSavings(List<Installment> base,
                                        List<Installment> withPrepay,
                                        List<Prepayment> prepayments) {

        double interestBase = base.stream()
                .mapToDouble(Installment::getInterest)
                .sum();

        double interestWith = withPrepay.stream()
                .mapToDouble(Installment::getInterest)
                .sum();

        int tenorBase = base.isEmpty() ? 0 : base.get(base.size() - 1).getMonth();
        int tenorWith = withPrepay.isEmpty() ? 0 : withPrepay.get(withPrepay.size() - 1).getMonth();

        double totalPrepay = prepayments.stream()
                .mapToDouble(Prepayment::getAmount)
                .sum();

        return new LoanSavings(
                interestBase - interestWith,
                tenorBase - tenorWith,
                totalPrepay
        );
    }

    /**
     * Helper used only inside this service to clone a Loan
     * without any prepayments while keeping the same type
     * and RatePolicy.
     */
    static class LoanFactory {

        static Loan copyWithoutPrepayments(Loan original) {

            // IMPORTANT: use the getter, not "original.RatePolicy"
            // Make sure Loan has: public RatePolicy getRatePolicy() { return ratePolicy; }

            if (original instanceof HomeLoan) {
                return new HomeLoan(
                        original.getPrincipal(),
                        original.getAnnualRate(),
                        original.getTenureMonths(),
                        original.getRatePolicy()
                );
            } else if (original instanceof EduLoan) {
                return new EduLoan(
                        original.getPrincipal(),
                        original.getAnnualRate(),
                        original.getTenureMonths(),
                        original.getRatePolicy()
                );
            } else {
                // Fallback for any other Loan subclass you might add later
                return new HomeLoan(
                        original.getPrincipal(),
                        original.getAnnualRate(),
                        original.getTenureMonths(),
                        original.getRatePolicy()
                );
            }
        }
    }
}
