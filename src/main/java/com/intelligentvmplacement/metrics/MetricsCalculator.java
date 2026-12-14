package com.intelligentvmplacement.metrics;

import com.intelligentvmplacement.models.HostMachine;

import java.util.List;

public class MetricsCalculator {

    public static double calculateCpuUtilization(List<HostMachine> hosts) {

        double totalCpu = 0;
        double usedCpu = 0;

        for (HostMachine host : hosts) {

            totalCpu += host.getTotalCpu();
            usedCpu += host.getTotalCpu() - host.getAvailableCpu();
        }

        return totalCpu == 0 ? 0 : (usedCpu / totalCpu) * 100;
    }

    public static double calculateRamUtilization(List<HostMachine> hosts) {

        double totalRam = 0;
        double usedRam = 0;

        for (HostMachine host : hosts) {

            totalRam += host.getTotalRam();
            usedRam += host.getTotalRam() - host.getAvailableRam();
        }

        return totalRam == 0 ? 0 : (usedRam / totalRam) * 100;
    }

    public static double calculatePowerConsumption(List<HostMachine> hosts) {

        return hosts.size() * 250;
    }

    public static double calculateSLA() {

        return 99.9;
    }
}