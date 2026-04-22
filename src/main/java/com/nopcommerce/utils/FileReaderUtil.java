package com.nopcommerce.utils;

import java.io.BufferedReader;
import java.io.FileReader;
import java.io.IOException;
import java.util.ArrayList;
import java.util.List;


public class FileReaderUtil {

    
    public static List<String> readLines(String filePath) {
        List<String> lines = new ArrayList<>();

        try (BufferedReader br = new BufferedReader(new FileReader(filePath))) {
            String line;
            while ((line = br.readLine()) != null) {
                line = line.trim();
                if (!line.isEmpty()) {
                    lines.add(line);
                }
            }
        } catch (IOException e) {
            throw new RuntimeException("Failed to read file: " + filePath, e);
        }

        return lines;
    }

    
    public static Object[][] readAsDataProvider(String filePath) {
        List<String> lines = readLines(filePath);
        Object[][] data = new Object[lines.size()][1];
        for (int i = 0; i < lines.size(); i++) {
            data[i][0] = lines.get(i);
        }
        return data;
    }
}
