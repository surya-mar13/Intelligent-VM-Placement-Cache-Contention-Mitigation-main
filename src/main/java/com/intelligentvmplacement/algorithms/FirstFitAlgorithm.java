package com.intelligentvmplacement.algorithms;

import com.intelligentvmplacement.models.HostMachine;
import com.intelligentvmplacement.models.VirtualMachine;

import java.util.List;

public class FirstFitAlgorithm {

    public static HostMachine placeVm(VirtualMachine vm, List<HostMachine> hosts) {

        for (HostMachine host : hosts) {

            if (host.canHost(vm)) {
                host.allocateVm(vm);
                return host;
            }
        }

        return null;
    }
}