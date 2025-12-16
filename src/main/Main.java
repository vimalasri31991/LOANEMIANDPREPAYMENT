package main;

import java.io.IOException;
import java.util.List;
import java.util.Scanner;

import exceptions.InvalidTenorException;
import io.AmortizationCsvWriter;
import io.ConfigLoader;
import io.PrepaymentCsvReader;
import io.SavingsWriter;
import Loan.HomeLoan;
import Loan.Installment;
import Loan.Loan;
import Loan.Prepayment;
import rate.FixedRatePolicy;
import rate.FloatingRatePolicy;
import rate.RatePolicy;
import Services.LoanSavings;
import Services.ScheduleService;
import Services.SavingsReportBuilder;

public class Main {

    private Loan loanWithPrepay;   // planned loan including prepayments
    private Loan baseLoan;         // same loan without prepayments
    private final ScheduleService scheduleService = new ScheduleService();

    public static void main(String[] args) {
        new Main().run();
    }

    private void run() {
        Scanner sc = new Scanner(System.in);

        System.out.println("Loan EMI & Prepayment Simulator");
        System.out.println("Prepayments can be loaded from CSV and added manually.");
        System.out.println();

        int choice = -1;
        while (choice != 4) {
            showMenu();
            String input = sc.nextLine().trim();
            try {
                choice = Integer.parseInt(input);
                switch (choice) {
                    case 1 -> handlePlanInteractive(sc);
                    case 2 -> handleAddPrepaymentInteractive(sc);
                    case 3 -> handleExport();
                    case 4 -> System.out.println("Exiting simulator. Goodbye!");
                    default -> System.out.println("Invalid choice, please try again.");
                }
            } catch (NumberFormatException e) {
                System.out.println("Please enter a number (1‑4).");
            } catch (Exception e) {
                System.out.println("Error: " + e.getMessage());
            }
            System.out.println();
        }
        sc.close();
    }

    // ---------- MENU ----------

    private void showMenu() {
        System.out.println("=== LOAN MENU ===");
        System.out.println("1. Plan Loan");
        System.out.println("2. Add Prepayment");
        System.out.println("3. Export Reports");
        System.out.println("4. Exit");
        System.out.print("Enter choice: ");
    }

    // ---------- OPTION 1: PLAN LOAN ----------

    private void handlePlanInteractive(Scanner sc) throws IOException {
        System.out.print("Enter principal: ");
        double amount = Double.parseDouble(sc.nextLine().trim());

        System.out.print("Enter annual rate (%): ");
        double rate = Double.parseDouble(sc.nextLine().trim());

        System.out.print("Enter tenure in months: ");
        int months = Integer.parseInt(sc.nextLine().trim());

        if (months <= 0) {
            throw new InvalidTenorException("Tenure must be positive");
        }

        // Load config for rate policy and prepayment file
        ConfigLoader cfg = new ConfigLoader("loan.cfg");
        String policyType = cfg.getString("rate_policy", "fixed");

        RatePolicy policy;
        if ("floating".equalsIgnoreCase(policyType)) {
            double stepPercent = cfg.getDouble("floating_step_percent", 0.25);
            int stepMonths = cfg.getInt("floating_step_months", 12);
            policy = new FloatingRatePolicy(stepPercent, stepMonths);
        } else {
            policy = new FixedRatePolicy();
        }

        // Base loan (no prepayments)
        baseLoan = new HomeLoan(amount, rate, months, policy);

        // Loan with prepayments
        loanWithPrepay = new HomeLoan(amount, rate, months, policy);

        // Load prepayments from CSV if present
        String prepayFile = cfg.getString("prepayment_file", "prepayments.csv");
        List<Prepayment> fromFile = new PrepaymentCsvReader().read(prepayFile);
        for (Prepayment p : fromFile) {
            loanWithPrepay.addPrepayment(p);
        }

        System.out.printf("Loan planned: %.2f at %.2f%% for %d months%n",
                amount, rate, months);
        System.out.printf("Prepayments loaded from %s: %d entries%n",
                prepayFile, fromFile.size());
    }

    // ---------- OPTION 2: ADD PREPAYMENT ----------

    private void handleAddPrepaymentInteractive(Scanner sc) {
        if (loanWithPrepay == null) {
            System.out.println("Plan a loan first (option 1).");
            return;
        }

        System.out.print("Enter prepayment month: ");
        int month = Integer.parseInt(sc.nextLine().trim());

        System.out.print("Enter prepayment amount: ");
        double amount = Double.parseDouble(sc.nextLine().trim());

        loanWithPrepay.addPrepayment(new Prepayment(month, amount));
        System.out.printf("Added prepayment: month %d, amount %.2f%n", month, amount);
    }

    // ---------- OPTION 3: EXPORT REPORTS ----------

    private void handleExport() throws IOException {
        if (loanWithPrepay == null || baseLoan == null) {
            System.out.println("Plan a loan first (option 1).");
            return;
        }

        // schedules with and without prepayments
        List<Installment> withPrepay =
                scheduleService.scheduleWithPrepayments(loanWithPrepay);
        List<Installment> base =
                scheduleService.scheduleWithoutPrepayments(baseLoan);

        // 1) Create amortization.csv (schedule with prepayments)
        AmortizationCsvWriter amortWriter = new AmortizationCsvWriter();
        amortWriter.write("amortization.csv", withPrepay);

        // 2) Build savings report text
        LoanSavings savings = scheduleService.calculateSavings(
                base, withPrepay, loanWithPrepay.getPrepayments());

        String reportText = new SavingsReportBuilder()
                .withInterestSaved(savings.getInterestSaved())
                .withMonthsReduced(savings.getMonthsReduced())
                .withTotalPrepayment(savings.getTotalPrepayment())
                .withPrepayments(loanWithPrepay.getPrepayments())
                .buildText();

        // 3) Create savings.txt
        SavingsWriter savingsWriter = new SavingsWriter();
        savingsWriter.write("savings.txt", reportText);

        System.out.println("Reports exported: amortization.csv, savings.txt");
    }
}
