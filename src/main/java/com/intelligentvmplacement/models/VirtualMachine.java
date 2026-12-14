package com.intelligentvmplacement.models;

public class VirtualMachine {

    private final int id;
    private final String name;
    private final int cpu;
    private final int ram;
    private final int storage;
    private final double cacheRequirement;
    private final double cacheAccessFrequency;

    public VirtualMachine(int id, int cpu, int ram, int storage,
                          double cacheRequirement, double cacheAccessFrequency) {
        this(id, "VM-" + id, cpu, ram, storage, cacheRequirement, cacheAccessFrequency);
    }

    public VirtualMachine(int id, String name, int cpu, int ram, int storage,
                          double cacheRequirement, double cacheAccessFrequency) {
        this.id = id;
        this.name = name;
        this.cpu = cpu;
        this.ram = ram;
        this.storage = storage;
        this.cacheRequirement = cacheRequirement;
        this.cacheAccessFrequency = cacheAccessFrequency;
    }

    public int getId() {
        return id;
    }

    public String getName() {
        return name;
    }

    public int getCpu() {
        return cpu;
    }

    public int getRam() {
        return ram;
    }

    public int getStorage() {
        return storage;
    }

    public double getCacheRequirement() {
        return cacheRequirement;
    }

    public double getCacheAccessFrequency() {
        return cacheAccessFrequency;
    }

    @Override
    public String toString() {
        return "VM{" +
                "id=" + id +
                ", name='" + name + '\'' +
                ", cpu=" + cpu +
                ", ram=" + ram +
                ", storage=" + storage +
                ", cacheRequirement=" + cacheRequirement +
                ", cacheAccessFrequency=" + cacheAccessFrequency +
                '}';
    }
}