package io;

import java.io.FileWriter;
import java.io.IOException;
import java.io.PrintWriter;

public class SavingsWriter {

    public void write(String fileName, String text) throws IOException {
        try (PrintWriter pw = new PrintWriter(new FileWriter(fileName))) {
            pw.print(text);
        }
    }
}
