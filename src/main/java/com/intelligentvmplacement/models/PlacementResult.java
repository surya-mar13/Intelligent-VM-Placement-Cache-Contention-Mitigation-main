package com.intelligentvmplacement.models;

import org.cloudsimplus.hosts.Host;
import org.cloudsimplus.vms.Vm;

import java.util.Map;

public class PlacementResult {

    private Map<Vm, Host> placementMap;

    private double fitness;

    public Map<Vm, Host> getPlacementMap() {
        return placementMap;
    }

    public void setPlacementMap(Map<Vm, Host> placementMap) {
        this.placementMap = placementMap;
    }

    public double getFitness() {
        return fitness;
    }

    public void setFitness(double fitness) {
        this.fitness = fitness;
    }
}