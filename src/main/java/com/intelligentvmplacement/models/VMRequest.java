package com.intelligentvmplacement.models;

import java.time.LocalDateTime;

public class VMRequest {

    private final int requestId;
    private final int userId;
    private final String username;
    private final String requestTitle;
    private final double cpuCores;
    private final double ramGb;
    private final double storageGb;
    private final double cacheMb;
    private String status;
    private final LocalDateTime createdAt;
    private String adminNotes;
    private HostMachine assignedHost;
    private VirtualMachine assignedVm;

    public VMRequest(int requestId, int userId, String username, String requestTitle,
                    double cpuCores, double ramGb, double storageGb, double cacheMb,
                    String status, LocalDateTime createdAt) {
        this.requestId = requestId;
        this.userId = userId;
        this.username = username;
        this.requestTitle = requestTitle;
        this.cpuCores = cpuCores;
        this.ramGb = ramGb;
        this.storageGb = storageGb;
        this.cacheMb = cacheMb;
        this.status = status;
        this.createdAt = createdAt;
    }

    public int getRequestId() {
        return requestId;
    }

    public int getUserId() {
        return userId;
    }

    public String getUsername() {
        return username;
    }

    public String getRequestTitle() {
        return requestTitle;
    }

    public double getCpuCores() {
        return cpuCores;
    }

    public double getRamGb() {
        return ramGb;
    }

    public double getStorageGb() {
        return storageGb;
    }

    public double getCacheMb() {
        return cacheMb;
    }

    public String getStatus() {
        return status;
    }

    public void setStatus(String status) {
        this.status = status;
    }

    public LocalDateTime getCreatedAt() {
        return createdAt;
    }

    public String getAdminNotes() {
        return adminNotes;
    }

    public void setAdminNotes(String adminNotes) {
        this.adminNotes = adminNotes;
    }

    public HostMachine getAssignedHost() {
        return assignedHost;
    }

    public void setAssignedHost(HostMachine assignedHost) {
        this.assignedHost = assignedHost;
    }

    public VirtualMachine getAssignedVm() {
        return assignedVm;
    }

    public void setAssignedVm(VirtualMachine assignedVm) {
        this.assignedVm = assignedVm;
    }
}
 