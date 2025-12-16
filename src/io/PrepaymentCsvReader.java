package io;

import java.io.BufferedReader;
import java.io.FileReader;
import java.io.IOException;
import java.util.ArrayList;
import java.util.List;

import Loan.Prepayment;

public class PrepaymentCsvReader {

    public List<Prepayment> read(String fileName) throws IOException {
        List<Prepayment> list = new ArrayList<>();
        try (BufferedReader br = new BufferedReader(new FileReader(fileName))) {
            String line;
            while ((line = br.readLine()) != null) {
                line = line.trim();
                if (line.isEmpty() || line.startsWith("#")) continue;
                String[] parts = line.split(",");
                if (parts.length >= 2) {
                    int month = Integer.parseInt(parts[0].trim());
                    double amount = Double.parseDouble(parts[1].trim());
                    list.add(new Prepayment(month, amount));
                }
            }
        }
        return list;
    }
}
