package com.intelligentvmplacement.algorithms;

import org.cloudsimplus.allocationpolicies.VmAllocationPolicyAbstract;
import org.cloudsimplus.hosts.Host;
import org.cloudsimplus.vms.Vm;

import java.util.Map;
import java.util.Optional;

public class ABCAllocationPolicy extends VmAllocationPolicyAbstract {

    private final Map<Vm, Host> placementMap;

    public ABCAllocationPolicy(Map<Vm, Host> placementMap) {
        this.placementMap = placementMap;
    }

    @Override
    protected Optional<Host> defaultFindHostForVm(Vm vm) {

        /*
         * First try the host selected by ABC.
         */
        Host preferredHost = placementMap.get(vm);

        if (preferredHost != null
                && preferredHost.isSuitableForVm(vm)) {

            return Optional.of(preferredHost);
        }

        /*
         * If the ABC-selected host is no longer suitable,
         * find another suitable host.
         *
         * This prevents the DatacenterBroker from retrying
         * VM creation indefinitely.
         */
        return getHostList()
                .stream()
                .filter(host -> host.isSuitableForVm(vm))
                .findFirst();
    }
}