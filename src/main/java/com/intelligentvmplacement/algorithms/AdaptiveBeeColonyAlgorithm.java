package com.intelligentvmplacement.algorithms;

import com.intelligentvmplacement.models.HostMachine;
import com.intelligentvmplacement.models.VirtualMachine;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Random;

public class AdaptiveBeeColonyAlgorithm {

    private static final int FOOD_SOURCE_COUNT = 10;

    private static final int MAX_ITERATIONS = 50;

    private static final int LIMIT = 6;

    private final Random random = new Random();

    public Map<VirtualMachine, HostMachine> allocate(
            List<VirtualMachine> vms,
            List<HostMachine> hosts) {

        if (vms == null || vms.isEmpty()) {
            return Map.of();
        }

        if (hosts == null || hosts.isEmpty()) {
            throw new IllegalArgumentException("At least one host is required.");
        }

        List<Candidate> population = new ArrayList<>();

        Candidate globalBest = null;

        for (int i = 0; i < FOOD_SOURCE_COUNT; i++) {

            Candidate candidate = createRandomCandidate(vms, hosts);

            if (candidate == null) {
                continue;
            }

            evaluate(candidate, vms, hosts);

            population.add(candidate);

            if (globalBest == null || candidate.fitness < globalBest.fitness) {
                globalBest = candidate.copy();
            }
        }

        if (globalBest == null) {
            throw new IllegalStateException("No feasible placement could be generated.");
        }

        for (int iteration = 0; iteration < MAX_ITERATIONS; iteration++) {

            for (int i = 0; i < population.size(); i++) {

                Candidate neighbour = exploreNeighbour(population.get(i), vms, hosts);

                if (neighbour == null) {
                    continue;
                }

                evaluate(neighbour, vms, hosts);

                if (neighbour.fitness < population.get(i).fitness) {
                    population.set(i, neighbour);
                    population.get(i).trials = 0;
                } else {
                    population.get(i).trials++;
                }

                if (population.get(i).fitness < globalBest.fitness) {
                    globalBest = population.get(i).copy();
                }
            }

            double totalQuality = 0.0;
            for (Candidate candidate : population) {
                totalQuality += quality(candidate.fitness);
            }

            int onlookerMoves = Math.max(1, population.size());

            for (int move = 0; move < onlookerMoves; move++) {

                Candidate selected = selectCandidate(population, totalQuality);

                Candidate neighbour = exploreNeighbour(selected, vms, hosts);

                if (neighbour == null) {
                    continue;
                }

                evaluate(neighbour, vms, hosts);

                if (neighbour.fitness < selected.fitness) {
                    int index = population.indexOf(selected);
                    if (index >= 0) {
                        population.set(index, neighbour);
                        population.get(index).trials = 0;
                        if (population.get(index).fitness < globalBest.fitness) {
                            globalBest = population.get(index).copy();
                        }
                    }
                } else {
                    selected.trials++;
                }
            }

            for (int i = 0; i < population.size(); i++) {

                if (population.get(i).trials >= LIMIT) {
                    Candidate scout = createRandomCandidate(vms, hosts);

                    if (scout == null) {
                        continue;
                    }

                    evaluate(scout, vms, hosts);
                    population.set(i, scout);

                    if (population.get(i).fitness < globalBest.fitness) {
                        globalBest = population.get(i).copy();
                    }
                }
            }
        }

        return toPlacementMap(globalBest, vms, hosts);
    }

    private Candidate createRandomCandidate(
            List<VirtualMachine> vms,
            List<HostMachine> hosts) {

        int vmCount = vms.size();
        int hostCount = hosts.size();

        int[] order = sortedVmOrder(vms);
        int[] vmToHost = new int[vmCount];
        Arrays.fill(vmToHost, -1);

        long[] remainingCpu = new long[hostCount];
        long[] remainingRam = new long[hostCount];
        long[] remainingStorage = new long[hostCount];
        double[] remainingCache = new double[hostCount];

        for (int i = 0; i < hostCount; i++) {
            remainingCpu[i] = hosts.get(i).getTotalCpu();
            remainingRam[i] = hosts.get(i).getTotalRam();
            remainingStorage[i] = hosts.get(i).getTotalStorage();
            remainingCache[i] = hosts.get(i).getCacheCapacity();
        }

        for (int vmIndex : order) {

            VirtualMachine vm = vms.get(vmIndex);

            List<Integer> feasibleHosts = new ArrayList<>();

            for (int hostIndex = 0; hostIndex < hostCount; hostIndex++) {

                if (remainingCpu[hostIndex] >= vm.getCpu()
                        && remainingRam[hostIndex] >= vm.getRam()
                        && remainingStorage[hostIndex] >= vm.getStorage()
                        && remainingCache[hostIndex] >= vm.getCacheRequirement()) {

                    feasibleHosts.add(hostIndex);
                }
            }

            if (feasibleHosts.isEmpty()) {
                return null;
            }

            int selectedHost = chooseAdaptiveHost(feasibleHosts, remainingCpu, remainingRam,
                    remainingStorage, remainingCache, hosts, vm);

            vmToHost[vmIndex] = selectedHost;
            remainingCpu[selectedHost] -= vm.getCpu();
            remainingRam[selectedHost] -= vm.getRam();
            remainingStorage[selectedHost] -= vm.getStorage();
            remainingCache[selectedHost] -= vm.getCacheRequirement();
        }

        return new Candidate(vmToHost);
    }

    private Candidate exploreNeighbour(
            Candidate source,
            List<VirtualMachine> vms,
            List<HostMachine> hosts) {

        Candidate neighbour = source.copy();

        int vmIndex = random.nextInt(vms.size());
        VirtualMachine vm = vms.get(vmIndex);
        int currentHost = neighbour.vmToHost[vmIndex];

        ResourceState state = calculateResourceState(neighbour, vms, hosts);

        List<Integer> feasibleHosts = new ArrayList<>();

        for (int hostIndex = 0; hostIndex < hosts.size(); hostIndex++) {

            if (hostIndex == currentHost) {
                continue;
            }

            if (state.remainingCpu[hostIndex] >= vm.getCpu()
                    && state.remainingRam[hostIndex] >= vm.getRam()
                    && state.remainingStorage[hostIndex] >= vm.getStorage()
                    && state.remainingCache[hostIndex] >= vm.getCacheRequirement()) {

                feasibleHosts.add(hostIndex);
            }
        }

        if (feasibleHosts.isEmpty()) {
            return null;
        }

        int selectedHost = chooseAdaptiveHost(feasibleHosts, state.remainingCpu, state.remainingRam,
                state.remainingStorage, state.remainingCache, hosts, vm);

        neighbour.vmToHost[vmIndex] = selectedHost;
        return neighbour;
    }

    private Candidate selectCandidate(List<Candidate> population, double totalQuality) {

        if (population.size() == 1) {
            return population.get(0);
        }

        double threshold = random.nextDouble() * Math.max(totalQuality, 0.0001);
        double running = 0.0;

        for (Candidate candidate : population) {
            running += quality(candidate.fitness);
            if (running >= threshold) {
                return candidate;
            }
        }

        return population.get(population.size() - 1);
    }

    private double quality(double fitness) {
        return 1.0 / (1.0 + Math.max(0.0, fitness));
    }

    private void evaluate(
            Candidate candidate,
            List<VirtualMachine> vms,
            List<HostMachine> hosts) {

        ResourceState state = calculateResourceState(candidate, vms, hosts);

        double cachePressure = 0.0;
        double resourceImbalance = 0.0;
        double penalty = 0.0;

        double[] hostLoad = new double[hosts.size()];

        for (int i = 0; i < hosts.size(); i++) {

            HostMachine host = hosts.get(i);

            double normalizedCacheCapacity = Math.max(1.0, host.getCacheCapacity());
            double cacheThreshold = host.getCacheThreshold();

            if (cacheThreshold > 1.0) {
                cacheThreshold = cacheThreshold / normalizedCacheCapacity;
            }

            double normalizedCacheUsed = state.usedCache[i] / normalizedCacheCapacity;
            cachePressure += Math.max(0.0, normalizedCacheUsed - cacheThreshold);

            double cpuUtil = host.getTotalCpu() == 0 ? 0.0 : (double) state.usedCpu[i] / host.getTotalCpu();
            double ramUtil = host.getTotalRam() == 0 ? 0.0 : (double) state.usedRam[i] / host.getTotalRam();
            double storageUtil = host.getTotalStorage() == 0 ? 0.0 : (double) state.usedStorage[i] / host.getTotalStorage();

            hostLoad[i] = (cpuUtil + ramUtil + storageUtil) / 3.0;

            if (state.usedCpu[i] > host.getTotalCpu()) {
                penalty += state.usedCpu[i] - host.getTotalCpu();
            }

            if (state.usedRam[i] > host.getTotalRam()) {
                penalty += (state.usedRam[i] - host.getTotalRam()) / 1024.0;
            }

            if (state.usedStorage[i] > host.getTotalStorage()) {
                penalty += (state.usedStorage[i] - host.getTotalStorage()) / 1024.0;
            }

            if (state.usedCache[i] > host.getCacheCapacity()) {
                penalty += state.usedCache[i] - host.getCacheCapacity();
            }
        }

        double averageLoad = 0.0;

        for (double load : hostLoad) {
            averageLoad += load;
        }

        averageLoad = hostLoad.length == 0 ? 0.0 : averageLoad / hostLoad.length;

        for (double load : hostLoad) {
            resourceImbalance += Math.abs(load - averageLoad);
        }

        double cacheSignal = Math.min(1.0, cachePressure / Math.max(1, hosts.size()));
        double cacheWeight = 0.5 + (0.4 * cacheSignal);
        double resourceWeight = 1.0 - cacheWeight;

        candidate.fitness = (cacheWeight * cachePressure)
                + (resourceWeight * resourceImbalance)
                + (penalty * 10.0);
    }

    private ResourceState calculateResourceState(
            Candidate candidate,
            List<VirtualMachine> vms,
            List<HostMachine> hosts) {

        ResourceState state = new ResourceState(hosts.size());

        for (int i = 0; i < hosts.size(); i++) {
            state.remainingCpu[i] = hosts.get(i).getTotalCpu();
            state.remainingRam[i] = hosts.get(i).getTotalRam();
            state.remainingStorage[i] = hosts.get(i).getTotalStorage();
            state.remainingCache[i] = hosts.get(i).getCacheCapacity();
        }

        for (int vmIndex = 0; vmIndex < candidate.vmToHost.length; vmIndex++) {
            int hostIndex = candidate.vmToHost[vmIndex];

            if (hostIndex < 0 || hostIndex >= hosts.size()) {
                continue;
            }

            VirtualMachine vm = vms.get(vmIndex);

            state.usedCpu[hostIndex] += vm.getCpu();
            state.usedRam[hostIndex] += vm.getRam();
            state.usedStorage[hostIndex] += vm.getStorage();
            state.usedCache[hostIndex] += vm.getCacheRequirement();

            state.remainingCpu[hostIndex] -= vm.getCpu();
            state.remainingRam[hostIndex] -= vm.getRam();
            state.remainingStorage[hostIndex] -= vm.getStorage();
            state.remainingCache[hostIndex] -= vm.getCacheRequirement();
        }

        return state;
    }

    private int[] sortedVmOrder(List<VirtualMachine> vms) {

        Integer[] indices = new Integer[vms.size()];

        for (int i = 0; i < vms.size(); i++) {
            indices[i] = i;
        }

        Arrays.sort(indices, (left, right) -> {
            double leftScore = demandScore(vms.get(left));
            double rightScore = demandScore(vms.get(right));
            return Double.compare(rightScore, leftScore);
        });

        int[] order = new int[vms.size()];

        for (int i = 0; i < indices.length; i++) {
            order[i] = indices[i];
        }

        return order;
    }

    private double demandScore(VirtualMachine vm) {
        return (vm.getCpu() * 1.5)
                + (vm.getRam() / 1024.0)
                + (vm.getStorage() / 1024.0)
                + (vm.getCacheRequirement() * 2.0)
                + (vm.getCacheAccessFrequency() * 1.2);
    }

    private int chooseAdaptiveHost(
            List<Integer> feasibleHosts,
            long[] remainingCpu,
            long[] remainingRam,
            long[] remainingStorage,
            double[] remainingCache,
            List<HostMachine> hosts,
            VirtualMachine vm) {

        List<HostScore> scores = new ArrayList<>();

        for (int hostIndex : feasibleHosts) {

            HostMachine host = hosts.get(hostIndex);

            double cpuScore = host.getTotalCpu() == 0 ? 0.0 : (double) remainingCpu[hostIndex] / host.getTotalCpu();
            double ramScore = host.getTotalRam() == 0 ? 0.0 : (double) remainingRam[hostIndex] / host.getTotalRam();
            double storageScore = host.getTotalStorage() == 0 ? 0.0 : (double) remainingStorage[hostIndex] / host.getTotalStorage();

            double cacheScore = host.getCacheCapacity() == 0 ? 0.0 : remainingCache[hostIndex] / host.getCacheCapacity();
            double projectedCachePressure = Math.max(0.0,
                    (host.getCacheCapacity() == 0 ? 0.0 : (host.getCacheCapacity() - remainingCache[hostIndex] + vm.getCacheRequirement()) / host.getCacheCapacity())
                            - thresholdRatio(host));

            double score = (0.35 * cpuScore)
                    + (0.30 * ramScore)
                    + (0.20 * storageScore)
                    + (0.15 * cacheScore)
                    - (0.35 * projectedCachePressure);

            scores.add(new HostScore(hostIndex, score));
        }

        scores.sort((left, right) -> Double.compare(right.score, left.score));

        int topRange = Math.min(3, scores.size());
        return scores.get(random.nextInt(topRange)).hostIndex;
    }

    private double thresholdRatio(HostMachine host) {
        double threshold = host.getCacheThreshold();

        if (threshold <= 1.0) {
            return threshold;
        }

        double capacity = Math.max(1.0, host.getCacheCapacity());
        return threshold / capacity;
    }

    private Map<VirtualMachine, HostMachine> toPlacementMap(
            Candidate best,
            List<VirtualMachine> vms,
            List<HostMachine> hosts) {

        Map<VirtualMachine, HostMachine> placement = new LinkedHashMap<>();

        if (best == null) {
            return placement;
        }

        for (int vmIndex = 0; vmIndex < best.vmToHost.length; vmIndex++) {
            int hostIndex = best.vmToHost[vmIndex];
            if (hostIndex >= 0 && hostIndex < hosts.size()) {
                placement.put(vms.get(vmIndex), hosts.get(hostIndex));
            }
        }

        return placement;
    }

    private static final class Candidate {

        private final int[] vmToHost;

        private double fitness;

        private int trials;

        private Candidate(int[] vmToHost) {
            this.vmToHost = vmToHost;
        }

        private Candidate copy() {
            Candidate copy = new Candidate(vmToHost.clone());
            copy.fitness = fitness;
            copy.trials = trials;
            return copy;
        }
    }

    private static final class HostScore {

        private final int hostIndex;
        private final double score;

        private HostScore(int hostIndex, double score) {
            this.hostIndex = hostIndex;
            this.score = score;
        }
    }

    private static final class ResourceState {

        private final long[] usedCpu;
        private final long[] usedRam;
        private final long[] usedStorage;
        private final double[] usedCache;

        private final long[] remainingCpu;
        private final long[] remainingRam;
        private final long[] remainingStorage;
        private final double[] remainingCache;

        private ResourceState(int hostCount) {
            this.usedCpu = new long[hostCount];
            this.usedRam = new long[hostCount];
            this.usedStorage = new long[hostCount];
            this.usedCache = new double[hostCount];

            this.remainingCpu = new long[hostCount];
            this.remainingRam = new long[hostCount];
            this.remainingStorage = new long[hostCount];
            this.remainingCache = new double[hostCount];
        }
    }
}