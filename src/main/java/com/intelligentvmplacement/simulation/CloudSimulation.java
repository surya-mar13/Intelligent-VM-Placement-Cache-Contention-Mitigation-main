package com.intelligentvmplacement.simulation;

import com.intelligentvmplacement.algorithms.AdaptiveABCAlgorithm;
import com.intelligentvmplacement.models.PlacementResult;
import com.intelligentvmplacement.models.WorkloadRecord;
import com.intelligentvmplacement.reader.CSVReader;

import org.cloudsimplus.brokers.DatacenterBroker;
import org.cloudsimplus.brokers.DatacenterBrokerSimple;
import org.cloudsimplus.cloudlets.Cloudlet;
import org.cloudsimplus.cloudlets.CloudletSimple;
import org.cloudsimplus.core.CloudSimPlus;
import org.cloudsimplus.datacenters.Datacenter;
import org.cloudsimplus.datacenters.DatacenterSimple;
import org.cloudsimplus.hosts.Host;
import org.cloudsimplus.hosts.HostSimple;
import org.cloudsimplus.resources.Pe;
import org.cloudsimplus.resources.PeSimple;
import org.cloudsimplus.schedulers.cloudlet.CloudletSchedulerSpaceShared;
import org.cloudsimplus.utilizationmodels.UtilizationModelDynamic;
import org.cloudsimplus.vms.Vm;
import org.cloudsimplus.vms.VmSimple;

import java.util.ArrayList;
import java.util.List;

public class CloudSimulation {

    private final CloudSimPlus simulation;

    private Datacenter datacenter;

    private DatacenterBroker broker;

    private List<Vm> vmList;

    private List<Cloudlet> cloudletList;

    private List<WorkloadRecord> workload;

    public CloudSimulation() {

        /*
         * Create CloudSim simulation first.
         */
        simulation = new CloudSimPlus();

        /*
         * Create the datacenter.
         */
        datacenter = createDatacenter();

        /*
         * Safety check.
         */
        if (datacenter == null) {
            throw new IllegalStateException(
                    "Datacenter creation failed."
            );
        }

        /*
         * Create broker.
         */
        broker =
                new DatacenterBrokerSimple(simulation);

        /*
         * Read workload CSV.
         */
        CSVReader csvReader =
                new CSVReader();

        workload =
                csvReader.readWorkload(
                        "src/main/resources/workload.csv"
                );

        /*
         * Display workload.
         */
        System.out.println(
                "\n========== Workload Loaded =========="
        );

        for (WorkloadRecord record : workload) {

            System.out.println(
                    "VM " + record.getVmId() +
                            " | Length: " +
                            record.getCloudletLength() +
                            " | RAM: " +
                            record.getRam() +
                            " | CPU Utilization: " +
                            record.getCpuUtilization() +
                            " | Cache: " +
                            record.getCacheRequirement()
            );
        }

        System.out.println();

        /*
         * Create VMs.
         */
        vmList = createVms();

        /*
         * Run Adaptive ABC placement.
         */
        AdaptiveABCAlgorithm abc =
                new AdaptiveABCAlgorithm();

        PlacementResult result =
                abc.findBestPlacement(
                        vmList,
                        datacenter.getHostList(),
                        workload
                );

        /*
         * Display ABC placement.
         */
        System.out.println(
                "\n========== ABC Placement =========="
        );

        for (Vm vm : vmList) {

            Host host =
                    result
                            .getPlacementMap()
                            .get(vm);

            if (host != null) {

                System.out.println(
                        "VM " + vm.getId() +
                                " -> Host " + host.getId()
                );

            } else {

                System.out.println(
                        "VM " + vm.getId() +
                                " -> No Host"
                );
            }
        }

        System.out.println(
                "ABC Fitness = " +
                        result.getFitness()
        );

        /*
         * Submit VMs to CloudSim.
         */
        broker.submitVmList(vmList);

        /*
         * Create and submit Cloudlets.
         */
        cloudletList =
                createCloudlets();

        broker.submitCloudletList(
                cloudletList
        );
    }

    public void run() {

        System.out.println(
                "======================================"
        );

        System.out.println(
                " Intelligent VM Placement Simulation"
        );

        System.out.println(
                "======================================"
        );

        /*
         * Start CloudSim simulation.
         */
        simulation.start();

        /*
         * Display simulation results.
         */
        System.out.println(
                "\n========== Simulation Results ==========\n"
        );

        printSimulationResults();

        System.out.println(
                "\nSimulation Finished Successfully."
        );
    }

    /*
     * Creates the cloud datacenter.
     */
    private Datacenter createDatacenter() {

        List<Host> hostList =
                new ArrayList<>();

        /*
         * Create 4 physical hosts.
         */
        for (int i = 0; i < 4; i++) {

            hostList.add(
                    createHost()
            );
        }

        /*
         * IMPORTANT:
         * Return the actual DatacenterSimple.
         */
        return new DatacenterSimple(
                simulation,
                hostList
        );
    }

    /*
     * Creates one physical host.
     */
    private Host createHost() {

        List<Pe> peList =
                new ArrayList<>();

        /*
         * Each host has 4 CPU cores.
         */
        for (int i = 0; i < 4; i++) {

            peList.add(
                    new PeSimple(1000)
            );
        }

        /*
         * Host resources.
         */
        long ram = 8192;

        long bw = 10000;

        long storage = 1000000;

        return new HostSimple(
                ram,
                bw,
                storage,
                peList
        );
    }

    /*
     * Creates VMs from workload.csv.
     */
    private List<Vm> createVms() {

        List<Vm> vmList =
                new ArrayList<>();

        for (WorkloadRecord record :
                workload) {

            Vm vm =
                    new VmSimple(
                            1000,
                            record.getPes()
                    );

            vm.setId(record.getVmId());

            vm.setRam(
                            record.getRam()
                    )
                    .setBw(
                            record.getBandwidth()
                    )
                    .setSize(
                            record.getStorage()
                    )
                    .setCloudletScheduler(
                            new CloudletSchedulerSpaceShared()
                    );

            vmList.add(vm);
        }

        return vmList;
    }

    /*
     * Creates Cloudlets from workload.csv.
     */
    private List<Cloudlet> createCloudlets() {

        List<Cloudlet> cloudletList =
                new ArrayList<>();

        for (WorkloadRecord record :
                workload) {

            UtilizationModelDynamic utilization =
                    new UtilizationModelDynamic(
                            record.getCpuUtilization()
                    );

            Cloudlet cloudlet =
                    new CloudletSimple(
                            record.getCloudletLength(),
                            record.getPes(),
                            utilization
                    );

            cloudlet.setSizes(1024);

            cloudletList.add(cloudlet);
        }

        return cloudletList;
    }

    /*
     * Prints final CloudSim results.
     */
    private void printSimulationResults() {

        System.out.printf(
                "%-12s %-10s %-8s %-8s %-12s %-12s %-12s%n",
                "Cloudlet",
                "Status",
                "VM",
                "Host",
                "Start",
                "Finish",
                "Exec Time"
        );

        System.out.println(
                "-------------------------------------------------------------------------------"
        );

        for (Cloudlet cloudlet :
                broker.getCloudletFinishedList()) {

            System.out.printf(
                    "%-12d %-10s %-8d %-8d %-12.2f %-12.2f %-12.2f%n",
                    cloudlet.getId(),
                    cloudlet.getStatus(),
                    cloudlet.getVm().getId(),
                    cloudlet.getVm().getHost().getId(),
                    cloudlet.getStartTime(),
                    cloudlet.getFinishTime(),
                    cloudlet.getFinishTime()
                            - cloudlet.getStartTime()
            );
        }
    }
}