package com.intelligentvmplacement.service;

import com.intelligentvmplacement.algorithms.AdaptiveBeeColonyAlgorithm;
import com.intelligentvmplacement.models.HostMachine;
import com.intelligentvmplacement.models.UserAccount;
import com.intelligentvmplacement.models.VMRequest;
import com.intelligentvmplacement.models.VirtualMachine;
import com.intelligentvmplacement.persistence.DatabaseConfig;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.sql.Timestamp;
import java.sql.Types;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class RequestManager {

    private static final String PENDING = "PENDING";
    private static final String APPROVED = "APPROVED";
    private static final String TERMINATED = "TERMINATED";

    private final DatabaseConfig databaseConfig;
    private final List<UserAccount> users = new ArrayList<>();
    private final Map<Integer, UserAccount> usersById = new HashMap<>();
    private final Map<String, UserAccount> usersByUsername = new HashMap<>();
    private final List<VMRequest> requests = new ArrayList<>();
    private final Map<Integer, List<VMRequest>> userRequests = new HashMap<>();
    private final List<HostMachine> hosts = new ArrayList<>();
    private int nextRequestId = 1;

    public RequestManager() {
        this.databaseConfig = DatabaseConfig.load();
        initializeDatabase();
        loadStateFromDatabase();
    }

    private void initializeDatabase() {
        try (Connection connection = databaseConfig.openConnection(); Statement statement = connection.createStatement()) {
            statement.executeUpdate("""
                    CREATE TABLE IF NOT EXISTS users (
                        id INTEGER PRIMARY KEY,
                        username VARCHAR(100) UNIQUE NOT NULL,
                        password VARCHAR(200) NOT NULL,
                        role VARCHAR(20) NOT NULL,
                        full_name VARCHAR(200) NOT NULL
                    )
                    """);

            statement.executeUpdate("""
                    CREATE TABLE IF NOT EXISTS hosts (
                        id INTEGER PRIMARY KEY,
                        name VARCHAR(100) NOT NULL,
                        total_cpu INTEGER NOT NULL,
                        total_ram INTEGER NOT NULL,
                        total_storage INTEGER NOT NULL,
                        cache_capacity DOUBLE PRECISION NOT NULL,
                        cache_threshold DOUBLE PRECISION NOT NULL
                    )
                    """);

            statement.executeUpdate("""
                    CREATE TABLE IF NOT EXISTS vm_requests (
                        request_id INTEGER PRIMARY KEY,
                        user_id INTEGER NOT NULL,
                        username VARCHAR(100) NOT NULL,
                        request_title VARCHAR(200) NOT NULL,
                        cpu_cores DOUBLE PRECISION NOT NULL,
                        ram_gb DOUBLE PRECISION NOT NULL,
                        storage_gb DOUBLE PRECISION NOT NULL,
                        cache_mb DOUBLE PRECISION NOT NULL,
                        status VARCHAR(20) NOT NULL,
                        created_at TIMESTAMP NOT NULL,
                        admin_notes TEXT,
                        assigned_host_id INTEGER,
                        assigned_vm_name VARCHAR(100),
                        assigned_vm_cpu INTEGER,
                        assigned_vm_ram INTEGER,
                        assigned_vm_storage INTEGER,
                        assigned_vm_cache DOUBLE PRECISION,
                        assigned_vm_frequency DOUBLE PRECISION
                    )
                    """);

            seedDefaultsIfNeeded(connection);
        } catch (SQLException ex) {
            throw new IllegalStateException("Unable to initialize database.", ex);
        }
    }

    private void seedDefaultsIfNeeded(Connection connection) throws SQLException {
        if (isTableEmpty(connection, "hosts")) {
            try (PreparedStatement statement = connection.prepareStatement(
                    "INSERT INTO hosts (id, name, total_cpu, total_ram, total_storage, cache_capacity, cache_threshold) VALUES (?, ?, ?, ?, ?, ?, ?)")) {
                insertHost(statement, 1, "Host-01", 16, 64, 2000, 1200, 0.92);
                insertHost(statement, 2, "Host-02", 12, 32, 1500, 900, 0.85);
                insertHost(statement, 3, "Host-03", 20, 80, 2500, 1500, 0.90);
            }
        }
    }

    private boolean isTableEmpty(Connection connection, String tableName) throws SQLException {
        try (Statement statement = connection.createStatement();
             ResultSet resultSet = statement.executeQuery("SELECT COUNT(*) FROM " + tableName)) {
            return resultSet.next() && resultSet.getInt(1) == 0;
        }
    }

    private void insertUser(PreparedStatement statement, int id, String username, String password, String role, String fullName) throws SQLException {
        statement.setInt(1, id);
        statement.setString(2, username);
        statement.setString(3, password);
        statement.setString(4, role);
        statement.setString(5, fullName);
        statement.executeUpdate();
    }

    private void insertHost(PreparedStatement statement, int id, String name, int totalCpu, int totalRam,
                            int totalStorage, double cacheCapacity, double cacheThreshold) throws SQLException {
        statement.setInt(1, id);
        statement.setString(2, name);
        statement.setInt(3, totalCpu);
        statement.setInt(4, totalRam);
        statement.setInt(5, totalStorage);
        statement.setDouble(6, cacheCapacity);
        statement.setDouble(7, cacheThreshold);
        statement.executeUpdate();
    }

    private void loadStateFromDatabase() {
        users.clear();
        usersById.clear();
        usersByUsername.clear();
        hosts.clear();
        requests.clear();
        userRequests.clear();

        try (Connection connection = databaseConfig.openConnection()) {
            loadUsers(connection);
            loadHosts(connection);
            loadRequests(connection);
            restoreHostAllocations();
            nextRequestId = requests.stream().mapToInt(VMRequest::getRequestId).max().orElse(0) + 1;
        } catch (SQLException ex) {
            throw new IllegalStateException("Unable to load application data.", ex);
        }
    }

    private void loadUsers(Connection connection) throws SQLException {
        try (Statement statement = connection.createStatement();
             ResultSet resultSet = statement.executeQuery("SELECT id, username, password, role, full_name FROM users ORDER BY id")) {
            while (resultSet.next()) {
                UserAccount user = new UserAccount(
                        resultSet.getInt("id"),
                        resultSet.getString("username"),
                        resultSet.getString("password"),
                        resultSet.getString("role"),
                        resultSet.getString("full_name"));
                users.add(user);
                usersById.put(user.getId(), user);
                usersByUsername.put(user.getUsername(), user);
            }
        }
    }

    private void loadHosts(Connection connection) throws SQLException {
        try (Statement statement = connection.createStatement();
             ResultSet resultSet = statement.executeQuery("SELECT id, name, total_cpu, total_ram, total_storage, cache_capacity, cache_threshold FROM hosts ORDER BY id")) {
            while (resultSet.next()) {
                hosts.add(new HostMachine(
                        resultSet.getInt("id"),
                        resultSet.getString("name"),
                        resultSet.getInt("total_cpu"),
                        resultSet.getInt("total_ram"),
                        resultSet.getInt("total_storage"),
                        resultSet.getDouble("cache_capacity"),
                        resultSet.getDouble("cache_threshold")));
            }
        }
    }

    private void loadRequests(Connection connection) throws SQLException {
        Map<Integer, HostMachine> hostsById = new HashMap<>();
        for (HostMachine host : hosts) {
            hostsById.put(host.getId(), host);
        }

        try (Statement statement = connection.createStatement();
             ResultSet resultSet = statement.executeQuery("SELECT * FROM vm_requests ORDER BY request_id")) {
            while (resultSet.next()) {
                VMRequest request = new VMRequest(
                        resultSet.getInt("request_id"),
                        resultSet.getInt("user_id"),
                        resultSet.getString("username"),
                        resultSet.getString("request_title"),
                        resultSet.getDouble("cpu_cores"),
                        resultSet.getDouble("ram_gb"),
                        resultSet.getDouble("storage_gb"),
                        resultSet.getDouble("cache_mb"),
                        resultSet.getString("status"),
                        resultSet.getTimestamp("created_at").toLocalDateTime());
                request.setAdminNotes(resultSet.getString("admin_notes"));

                int assignedHostId = resultSet.getInt("assigned_host_id");
                if (!resultSet.wasNull()) {
                    request.setAssignedHost(hostsById.get(assignedHostId));
                }

                String assignedVmName = resultSet.getString("assigned_vm_name");
                if (assignedVmName != null) {
                    request.setAssignedVm(new VirtualMachine(
                            request.getRequestId(),
                            assignedVmName,
                            resultSet.getInt("assigned_vm_cpu"),
                            resultSet.getInt("assigned_vm_ram"),
                            resultSet.getInt("assigned_vm_storage"),
                            resultSet.getDouble("assigned_vm_cache"),
                            resultSet.getDouble("assigned_vm_frequency")));
                }

                requests.add(request);
                userRequests.computeIfAbsent(request.getUserId(), key -> new ArrayList<>()).add(request);
            }
        }
    }

    private void restoreHostAllocations() {
        requests.stream()
                .filter(request -> APPROVED.equalsIgnoreCase(request.getStatus()))
                .sorted(Comparator.comparingInt(VMRequest::getRequestId))
                .forEach(request -> {
                    if (request.getAssignedHost() != null && request.getAssignedVm() != null) {
                        request.getAssignedHost().allocateVm(request.getAssignedVm());
                    }
                });
    }

    public UserAccount authenticate(String username, String password) {
        UserAccount user = usersByUsername.get(username);
        if (user != null && user.getPassword().equals(password)) {
            return user;
        }
        return null;
    }

    public UserAccount createNewUser(String username, String password, String fullName) {
        // Check if username already exists
        if (usersByUsername.containsKey(username)) {
            return null; // Username already exists
        }

        try (Connection connection = databaseConfig.openConnection()) {
            // Get the next ID
            int nextId;
            try (Statement statement = connection.createStatement();
                 ResultSet resultSet = statement.executeQuery("SELECT COALESCE(MAX(id), 0) + 1 FROM users")) {
                nextId = resultSet.next() ? resultSet.getInt(1) : 1;
            }

            // Insert new user
            try (PreparedStatement statement = connection.prepareStatement(
                    "INSERT INTO users (id, username, password, role, full_name) VALUES (?, ?, ?, ?, ?)")) {
                statement.setInt(1, nextId);
                statement.setString(2, username);
                statement.setString(3, password);
                statement.setString(4, "USER");
                statement.setString(5, fullName);
                statement.executeUpdate();
            }

            // Create UserAccount object and add to in-memory cache
            UserAccount newUser = new UserAccount(nextId, username, password, "USER", fullName);
            users.add(newUser);
            usersById.put(nextId, newUser);
            usersByUsername.put(username, newUser);

            return newUser;
        } catch (SQLException ex) {
            throw new IllegalStateException("Unable to create new user.", ex);
        }
    }

    public UserAccount getUserByUsername(String username) {
        return usersByUsername.get(username);
    }

    public List<UserAccount> getUsers() {
        return List.copyOf(users);
    }

    public List<HostMachine> getHosts() {
        return List.copyOf(hosts);
    }

    public List<VMRequest> getRequests() {
        return List.copyOf(requests);
    }

    public List<VMRequest> getRequestsForUser(int userId) {
        return List.copyOf(userRequests.getOrDefault(userId, new ArrayList<>()));
    }

    public VMRequest createRequest(int userId, String username, String title,
                                   double cpuCores, double ramGb, double storageGb, double cacheMb) {
        UserAccount user = usersById.get(userId);
        if (user == null) {
            throw new IllegalArgumentException("User not found.");
        }

        try (Connection connection = databaseConfig.openConnection();
             PreparedStatement statement = connection.prepareStatement(
                     "INSERT INTO vm_requests (request_id, user_id, username, request_title, cpu_cores, ram_gb, storage_gb, cache_mb, status, created_at) VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?, ?)");
             Statement maxStatement = connection.createStatement();
             ResultSet resultSet = maxStatement.executeQuery("SELECT COALESCE(MAX(request_id), 0) + 1 FROM vm_requests")) {

            int requestId = 1;
            if (resultSet.next()) {
                requestId = resultSet.getInt(1);
            }

            VMRequest request = new VMRequest(requestId, userId, username, title,
                    cpuCores, ramGb, storageGb, cacheMb, PENDING, LocalDateTime.now());
            insertRequest(statement, request);
            requests.add(request);
            userRequests.computeIfAbsent(userId, key -> new ArrayList<>()).add(request);
            nextRequestId = requestId + 1;
            return request;
        } catch (SQLException ex) {
            throw new IllegalStateException("Unable to create request.", ex);
        }
    }

    private void insertRequest(PreparedStatement statement, VMRequest request) throws SQLException {
        statement.setInt(1, request.getRequestId());
        statement.setInt(2, request.getUserId());
        statement.setString(3, request.getUsername());
        statement.setString(4, request.getRequestTitle());
        statement.setDouble(5, request.getCpuCores());
        statement.setDouble(6, request.getRamGb());
        statement.setDouble(7, request.getStorageGb());
        statement.setDouble(8, request.getCacheMb());
        statement.setString(9, request.getStatus());
        statement.setTimestamp(10, Timestamp.valueOf(request.getCreatedAt()));
        statement.executeUpdate();
    }

    public List<VMRequest> getPendingRequests() {
        List<VMRequest> pending = new ArrayList<>();
        for (VMRequest request : requests) {
            if (PENDING.equalsIgnoreCase(request.getStatus())) {
                pending.add(request);
            }
        }
        return pending;
    }

    public VMRequest approveRequest(int requestId, String notes) {
        for (VMRequest request : requests) {
            if (request.getRequestId() == requestId && PENDING.equalsIgnoreCase(request.getStatus())) {
                request.setAdminNotes(notes);
                VirtualMachine assignedVm = allocateVmForRequest(request);
                request.setAssignedVm(assignedVm);
                request.setStatus(APPROVED);
                updateApprovedRequest(request);
                return request;
            }
        }
        return null;
    }

    public boolean terminateRequest(int requestId) {
        for (VMRequest request : requests) {
            if (request.getRequestId() != requestId || !APPROVED.equalsIgnoreCase(request.getStatus())) {
                continue;
            }

            try (Connection connection = databaseConfig.openConnection();
                 PreparedStatement statement = connection.prepareStatement(
                         """
                         UPDATE vm_requests
                         SET status = ?, assigned_host_id = NULL, assigned_vm_name = NULL,
                             assigned_vm_cpu = NULL, assigned_vm_ram = NULL,
                             assigned_vm_storage = NULL, assigned_vm_cache = NULL,
                             assigned_vm_frequency = NULL
                         WHERE request_id = ? AND status = ?
                         """)) {
                statement.setString(1, TERMINATED);
                statement.setInt(2, requestId);
                statement.setString(3, APPROVED);
                if (statement.executeUpdate() == 0) {
                    return false;
                }
            } catch (SQLException ex) {
                throw new IllegalStateException("Unable to terminate VM request.", ex);
            }

            if (request.getAssignedHost() != null && request.getAssignedVm() != null) {
                request.getAssignedHost().deallocateVm(request.getAssignedVm());
            }
            request.setStatus(TERMINATED);
            request.setAssignedHost(null);
            request.setAssignedVm(null);
            return true;
        }
        return false;
    }

    public boolean deleteRequest(int requestId) {
        VMRequest requestToDelete = requests.stream()
                .filter(request -> request.getRequestId() == requestId)
                .findFirst()
                .orElse(null);
        if (requestToDelete == null) {
            return false;
        }

        try (Connection connection = databaseConfig.openConnection();
             PreparedStatement statement = connection.prepareStatement(
                     "DELETE FROM vm_requests WHERE request_id = ?")) {
            statement.setInt(1, requestId);
            if (statement.executeUpdate() == 0) {
                return false;
            }
        } catch (SQLException ex) {
            throw new IllegalStateException("Unable to delete VM request.", ex);
        }

        if (APPROVED.equalsIgnoreCase(requestToDelete.getStatus())
                && requestToDelete.getAssignedHost() != null
                && requestToDelete.getAssignedVm() != null) {
            requestToDelete.getAssignedHost().deallocateVm(requestToDelete.getAssignedVm());
        }
        requests.remove(requestToDelete);
        List<VMRequest> requestsForUser = userRequests.get(requestToDelete.getUserId());
        if (requestsForUser != null) {
            requestsForUser.remove(requestToDelete);
            if (requestsForUser.isEmpty()) {
                userRequests.remove(requestToDelete.getUserId());
            }
        }
        return true;
    }

    private VirtualMachine createVirtualMachineFromRequest(VMRequest request) {
        return new VirtualMachine(
                request.getRequestId(),
                request.getRequestTitle(),
                (int) Math.round(request.getCpuCores()),
                (int) Math.round(request.getRamGb()),
                (int) Math.round(request.getStorageGb()),
                request.getCacheMb(),
                0.7);
    }

    private VirtualMachine allocateVmForRequest(VMRequest request) {
        List<HostMachine> activeHosts = new ArrayList<>(hosts);
        List<VirtualMachine> activeVms = new ArrayList<>();
        activeVms.add(createVirtualMachineFromRequest(request));

        AdaptiveBeeColonyAlgorithm allocator = new AdaptiveBeeColonyAlgorithm();
        Map<VirtualMachine, HostMachine> placements = allocator.allocate(activeVms, activeHosts);

        for (Map.Entry<VirtualMachine, HostMachine> entry : placements.entrySet()) {
            if (entry.getKey().getId() == request.getRequestId()) {
                request.setAssignedHost(entry.getValue());
                if (entry.getValue() != null) {
                    entry.getValue().allocateVm(entry.getKey());
                }
                return entry.getKey();
            }
        }

        if (!activeHosts.isEmpty()) {
            request.setAssignedHost(activeHosts.get(0));
            activeHosts.get(0).allocateVm(activeVms.get(0));
        }
        return activeVms.get(0);
    }

    private void updateApprovedRequest(VMRequest request) {
        try (Connection connection = databaseConfig.openConnection();
             PreparedStatement statement = connection.prepareStatement("""
                     UPDATE vm_requests
                     SET status = ?, admin_notes = ?, assigned_host_id = ?, assigned_vm_name = ?, assigned_vm_cpu = ?, assigned_vm_ram = ?, assigned_vm_storage = ?, assigned_vm_cache = ?, assigned_vm_frequency = ?
                     WHERE request_id = ?
                     """)) {
            statement.setString(1, request.getStatus());
            statement.setString(2, request.getAdminNotes());
            if (request.getAssignedHost() != null) {
                statement.setInt(3, request.getAssignedHost().getId());
            } else {
                statement.setNull(3, Types.INTEGER);
            }
            if (request.getAssignedVm() != null) {
                statement.setString(4, request.getAssignedVm().getName());
                statement.setInt(5, request.getAssignedVm().getCpu());
                statement.setInt(6, request.getAssignedVm().getRam());
                statement.setInt(7, request.getAssignedVm().getStorage());
                statement.setDouble(8, request.getAssignedVm().getCacheRequirement());
                statement.setDouble(9, request.getAssignedVm().getCacheAccessFrequency());
            } else {
                statement.setNull(4, Types.VARCHAR);
                statement.setNull(5, Types.INTEGER);
                statement.setNull(6, Types.INTEGER);
                statement.setNull(7, Types.INTEGER);
                statement.setNull(8, Types.DOUBLE);
                statement.setNull(9, Types.DOUBLE);
            }
            statement.setInt(10, request.getRequestId());
            statement.executeUpdate();
        } catch (SQLException ex) {
            throw new IllegalStateException("Unable to save request approval.", ex);
        }
    }

    public String getUserSummary(int userId) {
        StringBuilder summary = new StringBuilder();
        List<VMRequest> userHistory = getRequestsForUser(userId);
        if (userHistory.isEmpty()) {
            return "No requests found.";
        }
        for (VMRequest request : userHistory) {
            summary.append("Request #")
                    .append(request.getRequestId())
                    .append(" - ")
                    .append(request.getStatus())
                    .append(" - Host: ")
                    .append(request.getAssignedHost() != null ? request.getAssignedHost().getName() : "Not assigned")
                    .append("\n");
        }
        return summary.toString();
    }
}
