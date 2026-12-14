package com.intelligentvmplacement.simulation;

import com.intelligentvmplacement.algorithms.AdaptiveBeeColonyAlgorithm;
import com.intelligentvmplacement.models.HostMachine;
import com.intelligentvmplacement.models.VirtualMachine;
import com.intelligentvmplacement.ui.AllocationDashboard;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import javax.swing.SwingUtilities;

public class LocalAllocationDemo {

    public static void main(String[] args) {

        List<HostMachine> hosts = createHosts();
        List<VirtualMachine> vms = createVms();

        AdaptiveBeeColonyAlgorithm algorithm = new AdaptiveBeeColonyAlgorithm();
        Map<VirtualMachine, HostMachine> placement = algorithm.allocate(vms, hosts);

        System.out.println("========== Local ABC Placement ==========");

        for (VirtualMachine vm : vms) {
            HostMachine host = placement.get(vm);
            String hostLabel = host == null ? "No Host" : "Host-" + host.getId();
            System.out.println("VM-" + vm.getId() + " -> " + hostLabel);
        }

        SwingUtilities.invokeLater(() -> {
            AllocationDashboard dashboard = new AllocationDashboard(vms, hosts, placement);
            dashboard.showDashboard();
        });
    }

    private static List<HostMachine> createHosts() {

        List<HostMachine> hosts = new ArrayList<>();

        hosts.add(new HostMachine(0, 16, 32768, 500_000, 12.0, 0.80));
        hosts.add(new HostMachine(1, 16, 32768, 500_000, 12.0, 0.80));
        hosts.add(new HostMachine(2, 16, 32768, 500_000, 12.0, 0.80));
        hosts.add(new HostMachine(3, 16, 32768, 500_000, 12.0, 0.80));

        return hosts;
    }

    private static List<VirtualMachine> createVms() {

        List<VirtualMachine> vms = new ArrayList<>();

        vms.add(new VirtualMachine(0, 4, 4096, 50_000, 2.1, 0.65));
        vms.add(new VirtualMachine(1, 2, 2048, 25_000, 1.2, 0.35));
        vms.add(new VirtualMachine(2, 6, 8192, 75_000, 3.5, 0.80));
        vms.add(new VirtualMachine(3, 4, 4096, 50_000, 2.4, 0.55));
        vms.add(new VirtualMachine(4, 2, 2048, 25_000, 1.0, 0.25));
        vms.add(new VirtualMachine(5, 6, 8192, 75_000, 3.2, 0.75));

        return vms;
    }
}