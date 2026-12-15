package com.fitzone.oop;

import java.io.BufferedReader;
import java.io.BufferedWriter;
import java.io.FileReader;
import java.io.FileWriter;
import java.io.IOException;
import java.util.ArrayList;
import java.util.List;

/**
 * Demonstrates File I/O streams (FileWriter/BufferedWriter, FileReader/BufferedReader)
 * and checked IOException handling (BCSOO307 Part A-4 & Part B-3/6) for FITZONE audit records.
 */
public class GymRecordFileService {

    public void writeRecords(String filePath, List<String> records) throws IOException {
        try (BufferedWriter bw = new BufferedWriter(new FileWriter(filePath))) {
            for (String record : records) {
                bw.write(record);
                bw.newLine();
            }
        }
    }

    public List<String> readRecords(String filePath) throws IOException {
        List<String> lines = new ArrayList<>();
        try (BufferedReader br = new BufferedReader(new FileReader(filePath))) {
            String line;
            while ((line = br.readLine()) != null) {
                lines.add(line);
            }
        }
        return lines;
    }
}
