package com.intelligentvmplacement.models;

public class WorkloadRecord {

    private int vmId;
    private long cloudletLength;
    private int pes;
    private int ram;
    private long bandwidth;
    private long storage;
    private double cpuUtilization;
    private double cacheRequirement;

    public WorkloadRecord() {
    }

    public int getVmId() {
        return vmId;
    }

    public void setVmId(int vmId) {
        this.vmId = vmId;
    }

    public long getCloudletLength() {
        return cloudletLength;
    }

    public void setCloudletLength(long cloudletLength) {
        this.cloudletLength = cloudletLength;
    }

    public int getPes() {
        return pes;
    }

    public void setPes(int pes) {
        this.pes = pes;
    }

    public int getRam() {
        return ram;
    }

    public void setRam(int ram) {
        this.ram = ram;
    }

    public long getBandwidth() {
        return bandwidth;
    }

    public void setBandwidth(long bandwidth) {
        this.bandwidth = bandwidth;
    }

    public long getStorage() {
        return storage;
    }

    public void setStorage(long storage) {
        this.storage = storage;
    }

    public double getCpuUtilization() {
        return cpuUtilization;
    }

    public void setCpuUtilization(double cpuUtilization) {
        this.cpuUtilization = cpuUtilization;
    }

    public double getCacheRequirement() {
        return cacheRequirement;
    }

    public void setCacheRequirement(double cacheRequirement) {
        this.cacheRequirement = cacheRequirement;
    }
}