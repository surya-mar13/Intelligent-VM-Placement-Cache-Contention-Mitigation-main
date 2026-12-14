package com.intelligentvmplacement.migration;

import com.intelligentvmplacement.models.HostMachine;
import com.intelligentvmplacement.models.VirtualMachine;

public class MigrationManager {

    public static void migrateVm(
            VirtualMachine vm,
            HostMachine sourceHost,
            HostMachine destinationHost) {

        if (destinationHost == null) {
            return;
        }

        sourceHost.deallocateVm(vm);

        destinationHost.allocateVm(vm);

        System.out.println("Migrated VM " + vm.getId()
                + " from Host "
                + sourceHost.getId()
                + " to Host "
                + destinationHost.getId());
    }
}