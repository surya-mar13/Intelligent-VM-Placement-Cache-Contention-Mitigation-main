package com.intelligentvmplacement.detector;

import com.intelligentvmplacement.models.HostMachine;

import java.util.ArrayList;
import java.util.List;

public class CacheContentionDetector {

    /**
     * Checks whether a single host is experiencing cache contention.
     */
    public static boolean hasCacheContention(HostMachine host) {
        return host.getCacheUsed() > host.getCacheThreshold();
    }

    /**
     * Returns all hosts that are experiencing cache contention.
     */
    public static List<HostMachine> findContendedHosts(List<HostMachine> hosts) {

        List<HostMachine> contendedHosts = new ArrayList<>();

        for (HostMachine host : hosts) {
            if (hasCacheContention(host)) {
                contendedHosts.add(host);
            }
        }

        return contendedHosts;
    }
}