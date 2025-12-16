package io;

import java.io.BufferedReader;
import java.io.FileReader;
import java.io.IOException;
import java.util.HashMap;
import java.util.Map;

// Simple key=value config loader.[web:19]
public class ConfigLoader {

    private final Map<String, String> props = new HashMap<>();

    public ConfigLoader(String fileName) throws IOException {
        try (BufferedReader br = new BufferedReader(new FileReader(fileName))) {
            String line;
            while ((line = br.readLine()) != null) {
                line = line.trim();
                if (line.isEmpty() || line.startsWith("#")) continue;
                String[] parts = line.split("=", 2);
                if (parts.length == 2) {
                    props.put(parts[0].trim(), parts[1].trim());
                }
            }
        }
    }

    public String getString(String key, String defVal) {
        return props.getOrDefault(key, defVal);
    }

    public double getDouble(String key, double defVal) {
        try {
            return Double.parseDouble(props.get(key));
        } catch (Exception e) {
            return defVal;
        }
    }

    public int getInt(String key, int defVal) {
        try {
            return Integer.parseInt(props.get(key));
        } catch (Exception e) {
            return defVal;
        }
    }
}
