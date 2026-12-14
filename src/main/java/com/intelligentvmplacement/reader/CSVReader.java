package com.intelligentvmplacement.reader;

import com.intelligentvmplacement.models.WorkloadRecord;

import java.io.BufferedReader;
import java.io.FileReader;
import java.io.IOException;
import java.util.ArrayList;
import java.util.List;

public class CSVReader {

    public List<WorkloadRecord> readWorkload(String filePath) {

        List<WorkloadRecord> workload = new ArrayList<>();

        try (BufferedReader br = new BufferedReader(new FileReader(filePath))) {

            String line;

            br.readLine(); // Skip header

            while ((line = br.readLine()) != null) {

                String[] values = line.split(",");

                WorkloadRecord record = new WorkloadRecord();

                record.setVmId(Integer.parseInt(values[0]));
                record.setCloudletLength(Long.parseLong(values[1]));
                record.setPes(Integer.parseInt(values[2]));
                record.setRam(Integer.parseInt(values[3]));
                record.setBandwidth(Long.parseLong(values[4]));
                record.setStorage(Long.parseLong(values[5]));
                record.setCpuUtilization(Double.parseDouble(values[6]));
                record.setCacheRequirement(Double.parseDouble(values[7]));

                workload.add(record);
            }

        } catch (IOException e) {
            e.printStackTrace();
        }

        return workload;
    }
}