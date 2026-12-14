package com.intelligentvmplacement.algorithms;

import com.intelligentvmplacement.models.PlacementResult;
import com.intelligentvmplacement.models.WorkloadRecord;

import org.cloudsimplus.hosts.Host;
import org.cloudsimplus.vms.Vm;

import java.util.ArrayList;
import java.util.Collections;
import java.util.Comparator;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Random;

public class AdaptiveABCAlgorithm {

    private static final int FOOD_SOURCE_COUNT = 10;

    /*
     * Weight given to cache contention.
     * Higher value means cache contention
     * has more influence on the fitness.
     */
    private static final double CACHE_WEIGHT = 0.7;

    /*
     * Weight given to resource imbalance.
     */
    private static final double RESOURCE_WEIGHT = 0.3;

    private final Random random = new Random();

    public PlacementResult findBestPlacement(
            List<Vm> vms,
            List<Host> hosts,
            List<WorkloadRecord> workload) {

        PlacementResult bestPlacement = null;

        double bestFitness = Double.MAX_VALUE;

        /*
         * Generate multiple candidate placements.
         */
        for (int i = 0; i < FOOD_SOURCE_COUNT; i++) {

            PlacementResult candidate =
                    generateRandomPlacement(vms, hosts);

            if (candidate == null) {
                continue;
            }

            double fitness =
                    calculateFitness(
                            candidate,
                            vms,
                            workload
                    );

            candidate.setFitness(fitness);

            if (fitness < bestFitness) {

                bestFitness = fitness;

                bestPlacement = candidate;
            }
        }

        if (bestPlacement == null) {

            throw new IllegalStateException(
                    "ABC could not generate a feasible VM placement."
            );
        }

        System.out.println(
                "Best Cache-Aware Fitness = "
                        + bestFitness
        );

        return bestPlacement;
    }


    /*
     * Generates one feasible VM placement.
     */
    private PlacementResult generateRandomPlacement(
            List<Vm> vms,
            List<Host> hosts) {

        PlacementResult result =
                new PlacementResult();

        /*
         * Store the actual VM object together
         * with the selected Host.
         *
         * We use Vm as the key because CloudSim
         * assigns VM IDs only later.
         */
        Map<Vm, Host> placement =
                new HashMap<>();

        /*
         * Track RAM already assigned
         * to every host.
         */
        Map<Host, Long> usedRam =
                new HashMap<>();

        /*
         * Track CPU cores already assigned
         * to every host.
         */
        Map<Host, Long> usedPes =
                new HashMap<>();

        for (Host host : hosts) {

            usedRam.put(host, 0L);

            usedPes.put(host, 0L);
        }

        /*
         * Place larger VMs first.
         */
        List<Vm> sortedVms =
                new ArrayList<>(vms);

        sortedVms.sort(
                Comparator.comparingLong(
                        (Vm vm) ->
                                vm.getRam()
                                        .getCapacity()
                ).reversed()
        );

        /*
         * Generate the placement.
         */
        for (Vm vm : sortedVms) {

            List<Host> feasibleHosts =
                    new ArrayList<>();

            for (Host host : hosts) {

                long currentRam =
                        usedRam.get(host);

                long currentPes =
                        usedPes.get(host);

                long requiredRam =
                        vm.getRam()
                                .getCapacity();

                long requiredPes =
                        vm.getPesNumber();

                long availableRam =
                        host.getRam()
                                .getCapacity()
                                - currentRam;

                long availablePes =
                        host.getPesNumber()
                                - currentPes;

                /*
                 * Check whether the VM fits
                 * into this host.
                 */
                if (requiredRam <= availableRam
                        && requiredPes <= availablePes) {

                    feasibleHosts.add(host);
                }
            }

            /*
             * No host can accommodate
             * this VM.
             */
            if (feasibleHosts.isEmpty()) {

                return null;
            }

            /*
             * Randomize the feasible hosts
             * so different candidate placements
             * can be generated.
             */
            Collections.shuffle(
                    feasibleHosts,
                    random
            );

            Host selectedHost =
                    feasibleHosts.get(0);

            /*
             * Store the actual VM object.
             *
             * Do NOT use vm.getId() here because
             * CloudSim IDs are -1 at this stage.
             */
            placement.put(
                    vm,
                    selectedHost
            );

            /*
             * Update resource usage.
             */
            usedRam.put(
                    selectedHost,
                    usedRam.get(selectedHost)
                            + vm.getRam()
                            .getCapacity()
            );

            usedPes.put(
                    selectedHost,
                    usedPes.get(selectedHost)
                            + vm.getPesNumber()
            );
        }

        result.setPlacementMap(placement);

        return result;
    }
    /*
     * Calculates the cache-aware fitness
     * of a placement.
     *
     * Lower fitness = better placement.
     */
    private double calculateFitness(
            PlacementResult placement,
            List<Vm> vms,
            List<WorkloadRecord> workload) {

        double cacheContention =
                calculateCacheContention(
                        placement,
                        vms,
                        workload
                );

        double resourceImbalance =
                calculateResourceImbalance(
                        placement,
                        vms,
                        workload
                );

        /*
         * Cache contention has a higher
         * weight because it is the main
         * objective of this project.
         */
        return
                CACHE_WEIGHT * cacheContention
                        +
                        RESOURCE_WEIGHT * resourceImbalance;
    }


    /*
     * Calculates cache contention.
     *
     * VMs sharing the same physical host
     * compete for cache resources.
     */
    private double calculateCacheContention(
            PlacementResult placement,
            List<Vm> vms,
            List<WorkloadRecord> workload) {

        /*
         * Store total cache demand
         * for every host.
         */
        Map<Host, Double> hostCacheDemand =
                new HashMap<>();

        /*
         * Initialize all hosts.
         */
        for (Host host :
                placement.getPlacementMap().values()) {

            hostCacheDemand.putIfAbsent(
                    host,
                    0.0
            );
        }

        /*
         * Add the cache requirement of
         * every VM to its assigned host.
         */
        for (Map.Entry<Vm, Host> entry :
                placement.getPlacementMap()
                        .entrySet()) {

            Vm vm = entry.getKey();

            Host host =
                    entry.getValue();

            int vmIndex = vms.indexOf(vm);

            if (vmIndex < 0
                    || vmIndex >= workload.size()) {

                continue;
            }

            double cacheRequirement =
                    workload
                            .get(vmIndex)
                            .getCacheRequirement();

            hostCacheDemand.put(
                    host,
                    hostCacheDemand.get(host)
                            + cacheRequirement
            );
        }

        /*
         * Calculate contention.
         *
         * A host with cache demand <= 1
         * is considered within its normalized
         * cache capacity.
         *
         * Any demand above 1 produces
         * contention.
         */
        double totalContention = 0.0;

        for (double demand :
                hostCacheDemand.values()) {

            if (demand > 1.0) {

                double contention =
                        demand - 1.0;

                totalContention += contention;
            }
        }

        return totalContention;
    }


    /*
     * Calculates how unevenly resources
     * are distributed among hosts.
     */
    private double calculateResourceImbalance(
            PlacementResult placement,
            List<Vm> vms,
            List<WorkloadRecord> workload) {

        Map<Host, Double> hostLoad =
                new HashMap<>();

        /*
         * Calculate normalized CPU load
         * for every host.
         */
        for (Map.Entry<Vm, Host> entry :
                placement.getPlacementMap()
                        .entrySet()) {

            Vm vm = entry.getKey();

            Host host =
                    entry.getValue();

            int vmIndex = vms.indexOf(vm);

            if (vmIndex < 0
                    || vmIndex >= workload.size()) {

                continue;
            }

            double cpu =
                    workload
                            .get((int) vmIndex)
                            .getCpuUtilization();

            hostLoad.put(
                    host,
                    hostLoad.getOrDefault(
                            host,
                            0.0
                    ) + cpu
            );
        }

        if (hostLoad.isEmpty()) {

            return 0.0;
        }

        /*
         * Calculate average host load.
         */
        double totalLoad = 0.0;

        for (double load :
                hostLoad.values()) {

            totalLoad += load;
        }

        double averageLoad =
                totalLoad / hostLoad.size();

        /*
         * Calculate deviation from
         * the average.
         */
        double imbalance = 0.0;

        for (double load :
                hostLoad.values()) {

            imbalance +=
                    Math.abs(
                            load - averageLoad
                    );
        }

        return imbalance;
    }
}