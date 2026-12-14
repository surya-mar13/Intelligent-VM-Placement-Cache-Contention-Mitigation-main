package com.intelligentvmplacement.models;

import java.util.ArrayList;
import java.util.List;

public class HostMachine {

    private final int id;
    private final String name;
    private final int totalCpu;
    private final int totalRam;
    private final int totalStorage;

    private int availableCpu;
    private int availableRam;
    private int availableStorage;

    private final double cacheCapacity;
    private double cacheUsed;
    private final double cacheThreshold;

    private final List<VirtualMachine> vmList;

    public HostMachine(int id, int totalCpu, int totalRam, int totalStorage,
                       double cacheCapacity, double cacheThreshold) {
        this(id, "Host-" + id, totalCpu, totalRam, totalStorage, cacheCapacity, cacheThreshold);
    }

    public HostMachine(int id, String name, int totalCpu, int totalRam, int totalStorage,
                       double cacheCapacity, double cacheThreshold) {
        this.id = id;
        this.name = name;
        this.totalCpu = totalCpu;
        this.totalRam = totalRam;
        this.totalStorage = totalStorage;
        this.availableCpu = totalCpu;
        this.availableRam = totalRam;
        this.availableStorage = totalStorage;
        this.cacheCapacity = cacheCapacity;
        this.cacheThreshold = cacheThreshold;
        this.cacheUsed = 0;
        this.vmList = new ArrayList<>();
    }

    public boolean canHost(VirtualMachine vm) {
        return availableCpu >= vm.getCpu()
                && availableRam >= vm.getRam()
                && availableStorage >= vm.getStorage();
    }

    public boolean canHost(double cpu, double ram, double storage, double cacheRequirement) {
        return availableCpu >= Math.round(cpu)
                && availableRam >= Math.round(ram)
                && availableStorage >= Math.round(storage)
                && (cacheCapacity - cacheUsed) >= cacheRequirement;
    }

    public void allocateVm(VirtualMachine vm) {
        availableCpu -= vm.getCpu();
        availableRam -= vm.getRam();
        availableStorage -= vm.getStorage();
        cacheUsed += vm.getCacheRequirement();
        vmList.add(vm);
    }

    public int getId() {
        return id;
    }

    public String getName() {
        return name;
    }

    public int getTotalCpu() {
        return totalCpu;
    }

    public int getTotalRam() {
        return totalRam;
    }

    public int getTotalStorage() {
        return totalStorage;
    }

    public int getAvailableCpu() {
        return availableCpu;
    }

    public int getAvailableRam() {
        return availableRam;
    }

    public int getAvailableStorage() {
        return availableStorage;
    }

    public double getCacheCapacity() {
        return cacheCapacity;
    }

    public double getCacheUsed() {
        return cacheUsed;
    }

    public double getCacheThreshold() {
        return cacheThreshold;
    }

    public List<VirtualMachine> getVmList() {
        return vmList;
    }

    @Override
    public String toString() {
        return "HostMachine{"
                + "id=" + id
                + ", name='" + name + '\''
                + ", cpu=" + availableCpu
                + ", ram=" + availableRam
                + ", storage=" + availableStorage
                + ", cacheUsed=" + cacheUsed
                + "/" + cacheCapacity
                + '}';
    }

    public void deallocateVm(VirtualMachine vm) {
        availableCpu += vm.getCpu();
        availableRam += vm.getRam();
        availableStorage += vm.getStorage();
        cacheUsed -= vm.getCacheRequirement();
        vmList.remove(vm);
    }
}