package com.intelligentvmplacement.utils;

import java.io.FileWriter;
import java.io.IOException;

public class CSVWriter {

    public static void writeHeader(String filename) throws IOException {

        FileWriter writer = new FileWriter(filename);

        writer.append("Algorithm");
        writer.append(",");
        writer.append("ExecutionTime(ms)");
        writer.append(",");
        writer.append("CPUUtilization");
        writer.append(",");
        writer.append("RAMUtilization");
        writer.append(",");
        writer.append("PowerConsumption");
        writer.append(",");
        writer.append("SLA");
        writer.append("\n");

        writer.close();
    }

    public static void appendResult(
            String filename,
            String algorithm,
            double executionTime,
            double cpuUtilization,
            double ramUtilization,
            double powerConsumption,
            double sla) throws IOException {

        FileWriter writer = new FileWriter(filename, true);

        writer.append(algorithm).append(",");
        writer.append(String.valueOf(executionTime)).append(",");
        writer.append(String.valueOf(cpuUtilization)).append(",");
        writer.append(String.valueOf(ramUtilization)).append(",");
        writer.append(String.valueOf(powerConsumption)).append(",");
        writer.append(String.valueOf(sla)).append("\n");

        writer.close();
    }
}