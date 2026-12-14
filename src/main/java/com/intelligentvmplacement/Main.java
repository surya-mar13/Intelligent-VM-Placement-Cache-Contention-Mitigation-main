package com.intelligentvmplacement;

import com.intelligentvmplacement.api.SimulationApiServer;
import com.intelligentvmplacement.simulation.CloudSimulation;
import com.intelligentvmplacement.simulation.LocalAllocationDemo;
import com.intelligentvmplacement.ui.VMPortalApp;

public class Main {

    public static void main(String[] args) {

        if (args.length > 0 && ("server".equalsIgnoreCase(args[0]) || "api".equalsIgnoreCase(args[0]))) {
            SimulationApiServer.main(args);
            return;
        }

        if (args.length > 0 && "cloud".equalsIgnoreCase(args[0])) {
            CloudSimulation simulation = new CloudSimulation();
            simulation.run();
            return;
        }

        if (args.length > 0 && "portal".equalsIgnoreCase(args[0])) {
            new VMPortalApp().start();
            return;
        }

        LocalAllocationDemo.main(args);
    }
}