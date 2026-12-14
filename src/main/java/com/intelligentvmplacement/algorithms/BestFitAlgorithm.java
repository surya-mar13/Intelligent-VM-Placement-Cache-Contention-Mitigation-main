package com.intelligentvmplacement.algorithms;

import com.intelligentvmplacement.models.HostMachine;
import com.intelligentvmplacement.models.VirtualMachine;

import java.util.List;

public class BestFitAlgorithm {

    public static HostMachine placeVm(VirtualMachine vm, List<HostMachine> hosts) {

        HostMachine bestHost = null;
        int minimumWaste = Integer.MAX_VALUE;

        for (HostMachine host : hosts) {

            if (host.canHost(vm)) {

                int waste =
                        (host.getAvailableCpu() - vm.getCpu()) +
                                (host.getAvailableRam() - vm.getRam()) +
                                (host.getAvailableStorage() - vm.getStorage());

                if (waste < minimumWaste) {
                    minimumWaste = waste;
                    bestHost = host;
                }
            }
        }

        if (bestHost != null) {
            bestHost.allocateVm(vm);
        }

        return bestHost;
    }
}