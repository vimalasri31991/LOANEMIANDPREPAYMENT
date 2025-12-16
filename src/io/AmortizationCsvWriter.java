package io;

import java.io.FileWriter;
import java.io.IOException;
import java.io.PrintWriter;
import java.util.List;

import Loan.Installment;

public class AmortizationCsvWriter {

    public void write(String fileName, List<Installment> schedule) throws IOException {
        try (PrintWriter pw = new PrintWriter(new FileWriter(fileName))) {
            pw.println("month,emi,interest,principal,balance");
            for (Installment i : schedule) {
                pw.println(i.toCsvRow());
            }
        }
    }
}
