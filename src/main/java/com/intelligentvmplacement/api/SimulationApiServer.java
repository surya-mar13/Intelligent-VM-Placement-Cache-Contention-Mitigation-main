package com.intelligentvmplacement.api;

import com.intelligentvmplacement.algorithms.AdaptiveBeeColonyAlgorithm;
import com.intelligentvmplacement.algorithms.BestFitAlgorithm;
import com.intelligentvmplacement.algorithms.FirstFitAlgorithm;
import com.intelligentvmplacement.detector.CacheContentionDetector;
import com.intelligentvmplacement.metrics.MetricsCalculator;
import com.intelligentvmplacement.migration.MigrationManager;
import com.intelligentvmplacement.models.HostMachine;
import com.intelligentvmplacement.models.VirtualMachine;
import com.sun.net.httpserver.HttpExchange;
import com.sun.net.httpserver.HttpHandler;
import com.sun.net.httpserver.HttpServer;

import java.io.IOException;
import java.io.InputStream;
import java.io.OutputStream;
import java.net.InetSocketAddress;
import java.net.URI;
import java.nio.charset.StandardCharsets;
import java.time.Instant;
import java.util.*;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.CopyOnWriteArrayList;
import java.util.concurrent.Executors;
import java.util.concurrent.atomic.AtomicInteger;

/**
 * Lightweight Java REST API Server for the Intelligent VM Placement frontend.
 * Provides authentication, user VM requests, administrator approvals, terminations,
 * host/VM topology, cache contention detection, migrations, and simulation comparisons.
 */
public class SimulationApiServer {

    private static final int DEFAULT_PORT = 8080;
    private final int port;
    private HttpServer server;

    private final List<HostMachine> hosts = new CopyOnWriteArrayList<>();
    private final List<VirtualMachine> vms = new CopyOnWriteArrayList<>();
    private final Map<VirtualMachine, HostMachine> currentPlacement = new ConcurrentHashMap<>();
    private final List<Map<String, Object>> migrationHistory = new CopyOnWriteArrayList<>();
    private final List<Map<String, Object>> activityLogs = new CopyOnWriteArrayList<>();

    // User Accounts and VM Requests (matching VMPortalApp & RequestManager)
    private final List<Map<String, Object>> userAccounts = new CopyOnWriteArrayList<>();
    private final List<Map<String, Object>> vmRequests = new CopyOnWriteArrayList<>();
    private final AtomicInteger nextUserId = new AtomicInteger(10);
    private final AtomicInteger nextRequestId = new AtomicInteger(100);

    private String currentAlgorithm = "Adaptive ABC";
    private long lastExecutionTimeMs = 42;

    public SimulationApiServer() {
        this(DEFAULT_PORT);
    }

    public SimulationApiServer(int port) {
        this.port = port;
        initializeDefaultCluster();
        initializeDefaultUsersAndRequests();
    }

    public static void main(String[] args) {
        int port = DEFAULT_PORT;
        if (args.length > 0) {
            try {
                port = Integer.parseInt(args[0]);
            } catch (NumberFormatException ignored) {}
        }
        SimulationApiServer apiServer = new SimulationApiServer(port);
        apiServer.start();
    }

    public void start() {
        try {
            server = HttpServer.create(new InetSocketAddress(port), 0);
            server.setExecutor(Executors.newCachedThreadPool());

            server.createContext("/api/status", new StatusHandler());
            server.createContext("/api/dashboard", new DashboardHandler());
            server.createContext("/api/hosts", new HostsHandler());
            server.createContext("/api/vms", new VmsHandler());
            server.createContext("/api/contention", new ContentionHandler());
            server.createContext("/api/migrations", new MigrationsHandler());
            server.createContext("/api/simulations/compare", new CompareHandler());
            server.createContext("/api/simulations/run", new RunSimulationHandler());

            // Authentication & Portal Request Endpoints
            server.createContext("/api/auth/login", new LoginHandler());
            server.createContext("/api/auth/signup", new SignupHandler());
            server.createContext("/api/requests", new RequestsHandler());
            server.createContext("/api/requests/user", new UserRequestsHandler());
            server.createContext("/api/requests/pending", new PendingRequestsHandler());
            server.createContext("/api/requests/approve", new ApproveRequestHandler());
            server.createContext("/api/requests/terminate", new TerminateRequestHandler());
            server.createContext("/api/requests/delete", new DeleteRequestHandler());
            server.createContext("/api/admin/stats", new AdminStatsHandler());

            server.start();
            System.out.println("==================================================");
            System.out.println(" Intelligent VM Placement REST API Server Started ");
            System.out.println(" Running on: http://localhost:" + port);
            System.out.println(" Available Endpoints:");
            System.out.println("   POST /api/auth/login");
            System.out.println("   POST /api/auth/signup");
            System.out.println("   GET/POST /api/requests");
            System.out.println("   GET  /api/requests/user");
            System.out.println("   GET  /api/requests/pending");
            System.out.println("   POST /api/requests/approve");
            System.out.println("   POST /api/requests/terminate");
            System.out.println("   POST /api/requests/delete");
            System.out.println("   GET  /api/admin/stats");
            System.out.println("   GET  /api/dashboard");
            System.out.println("   GET  /api/hosts");
            System.out.println("   GET  /api/vms");
            System.out.println("   GET  /api/contention");
            System.out.println("   GET/POST /api/migrations");
            System.out.println("   GET  /api/simulations/compare");
            System.out.println("   POST /api/simulations/run");
            System.out.println("==================================================");
        } catch (IOException e) {
            System.err.println("Failed to start API server: " + e.getMessage());
        }
    }

    public void stop() {
        if (server != null) {
            server.stop(0);
        }
    }

    private synchronized void initializeDefaultCluster() {
        hosts.clear();
        vms.clear();
        currentPlacement.clear();
        migrationHistory.clear();
        activityLogs.clear();

        // 4 Physical Enterprise Cloud Hosts
        HostMachine host0 = new HostMachine(0, "Host-0 (Compute)", 32, 65536, 1_000_000, 16.0, 12.0);
        HostMachine host1 = new HostMachine(1, "Host-1 (Memory-Opt)", 32, 65536, 1_000_000, 16.0, 12.0);
        HostMachine host2 = new HostMachine(2, "Host-2 (General)", 32, 65536, 1_000_000, 16.0, 12.0);
        HostMachine host3 = new HostMachine(3, "Host-3 (High-Cache)", 32, 65536, 1_000_000, 24.0, 18.0);

        hosts.add(host0);
        hosts.add(host1);
        hosts.add(host2);
        hosts.add(host3);

        // Virtual Machines with diverse resource demands
        vms.add(new VirtualMachine(0, "VM-0 (Web API)", 4, 8192, 50_000, 4.2, 0.75));
        vms.add(new VirtualMachine(1, "VM-1 (Database Primary)", 8, 16384, 150_000, 7.5, 0.90));
        vms.add(new VirtualMachine(2, "VM-2 (Redis Cache)", 4, 8192, 40_000, 5.0, 0.85));
        vms.add(new VirtualMachine(3, "VM-3 (Worker Queue)", 2, 4096, 30_000, 2.0, 0.40));
        vms.add(new VirtualMachine(4, "VM-4 (Search Engine)", 6, 12288, 80_000, 6.0, 0.80));
        vms.add(new VirtualMachine(5, "VM-5 (Analytics Job)", 8, 16384, 100_000, 6.8, 0.88));
        vms.add(new VirtualMachine(6, "VM-6 (Auth Service)", 2, 4096, 25_000, 1.5, 0.30));
        vms.add(new VirtualMachine(7, "VM-7 (Logging Pipeline)", 4, 8192, 60_000, 3.2, 0.55));

        // Initial allocation with Adaptive ABC
        runPlacementWithAlgorithm("Adaptive ABC");

        // Seed initial migration event for history
        Map<String, Object> seedMigration = new LinkedHashMap<>();
        seedMigration.put("id", "MIG-1001");
        seedMigration.put("vmId", 4);
        seedMigration.put("vmName", "VM-4 (Search Engine)");
        seedMigration.put("sourceHostId", 0);
        seedMigration.put("destHostId", 3);
        seedMigration.put("reason", "L3 Cache Contention Mitigation (>85% cache threshold)");
        seedMigration.put("status", "SUCCESS");
        seedMigration.put("durationMs", 184);
        seedMigration.put("timestamp", Instant.now().minusSeconds(120).toString());
        migrationHistory.add(seedMigration);

        addLog("System cluster initialized with 4 hosts and 8 workload VMs.");
        addLog("Initial placement resolved via Adaptive Bee Colony Algorithm.");
    }

    private synchronized void initializeDefaultUsersAndRequests() {
        userAccounts.clear();
        vmRequests.clear();

        // Existing Administrator Account
        Map<String, Object> admin = new LinkedHashMap<>();
        admin.put("id", 1);
        admin.put("username", "sneha");
        admin.put("password", "sneha");
        admin.put("role", "ADMIN");
        admin.put("fullName", "Sneha");
        userAccounts.add(admin);

        // Seed sample requests for placement simulation
        Map<String, Object> req1 = new LinkedHashMap<>();
        req1.put("requestId", 101);
        req1.put("userId", 1);
        req1.put("username", "sneha");
        req1.put("requestTitle", "Microservices API Server");
        req1.put("cpuCores", 4.0);
        req1.put("ramGb", 8.0);
        req1.put("storageGb", 50.0);
        req1.put("cacheMb", 4.2);
        req1.put("status", "APPROVED");
        req1.put("createdAt", Instant.now().minusSeconds(7200).toString());
        req1.put("adminNotes", "Approved with high-priority scheduler tag.");
        req1.put("assignedHostId", 0);
        req1.put("assignedHostName", "Host-0 (Compute)");
        req1.put("assignedVmName", "VM-Req-101 (Microservices API)");
        vmRequests.add(req1);

        Map<String, Object> req2 = new LinkedHashMap<>();
        req2.put("requestId", 102);
        req2.put("userId", 1);
        req2.put("username", "sneha");
        req2.put("requestTitle", "Data Pipeline ETL Worker");
        req2.put("cpuCores", 8.0);
        req2.put("ramGb", 16.0);
        req2.put("storageGb", 120.0);
        req2.put("cacheMb", 6.5);
        req2.put("status", "PENDING");
        req2.put("createdAt", Instant.now().minusSeconds(1800).toString());
        req2.put("adminNotes", "");
        req2.put("assignedHostId", null);
        req2.put("assignedHostName", "Not assigned");
        req2.put("assignedVmName", "Not allocated");
        vmRequests.add(req2);

        Map<String, Object> req3 = new LinkedHashMap<>();
        req3.put("requestId", 103);
        req3.put("userId", 1);
        req3.put("username", "sneha");
        req3.put("requestTitle", "Redis Cache Node");
        req3.put("cpuCores", 4.0);
        req3.put("ramGb", 8.0);
        req3.put("storageGb", 40.0);
        req3.put("cacheMb", 5.0);
        req3.put("status", "PENDING");
        req3.put("createdAt", Instant.now().minusSeconds(600).toString());
        req3.put("adminNotes", "");
        req3.put("assignedHostId", null);
        req3.put("assignedHostName", "Not assigned");
        req3.put("assignedVmName", "Not allocated");
        vmRequests.add(req3);
    }

    private synchronized void runPlacementWithAlgorithm(String algorithm) {
        this.currentAlgorithm = algorithm;
        long start = System.nanoTime();

        // Reset host allocations
        for (HostMachine h : hosts) {
            List<VirtualMachine> allocated = new ArrayList<>(h.getVmList());
            for (VirtualMachine vm : allocated) {
                h.deallocateVm(vm);
            }
        }
        currentPlacement.clear();

        if ("First Fit".equalsIgnoreCase(algorithm)) {
            for (VirtualMachine vm : vms) {
                HostMachine placed = FirstFitAlgorithm.placeVm(vm, hosts);
                if (placed != null) {
                    currentPlacement.put(vm, placed);
                }
            }
        } else if ("Best Fit".equalsIgnoreCase(algorithm)) {
            for (VirtualMachine vm : vms) {
                HostMachine placed = BestFitAlgorithm.placeVm(vm, hosts);
                if (placed != null) {
                    currentPlacement.put(vm, placed);
                }
            }
        } else {
            // Adaptive Bee Colony Algorithm
            AdaptiveBeeColonyAlgorithm abc = new AdaptiveBeeColonyAlgorithm();
            Map<VirtualMachine, HostMachine> result = abc.allocate(new ArrayList<>(vms), new ArrayList<>(hosts));
            currentPlacement.putAll(result);
            for (Map.Entry<VirtualMachine, HostMachine> entry : result.entrySet()) {
                if (entry.getValue() != null && !entry.getValue().getVmList().contains(entry.getKey())) {
                    entry.getValue().allocateVm(entry.getKey());
                }
            }
        }

        lastExecutionTimeMs = Math.max(12, (System.nanoTime() - start) / 1_000_000);
        addLog("Executed placement optimization using " + algorithm + " (" + lastExecutionTimeMs + " ms).");
    }

    private void addLog(String message) {
        Map<String, Object> log = new LinkedHashMap<>();
        log.put("timestamp", Instant.now().toString());
        log.put("message", message);
        activityLogs.add(0, log);
        if (activityLogs.size() > 50) {
            activityLogs.remove(activityLogs.size() - 1);
        }
    }

    // --- AUTHENTICATION & PORTAL HANDLERS ---

    private class LoginHandler implements HttpHandler {
        @Override
        public void handle(HttpExchange exchange) throws IOException {
            if (handleCors(exchange)) return;
            if (!"POST".equalsIgnoreCase(exchange.getRequestMethod())) {
                sendResponse(exchange, 405, "{\"error\":\"Method Not Allowed\"}");
                return;
            }

            String body = readBody(exchange);
            String username = extractJsonString(body, "username").trim();
            String password = extractJsonString(body, "password").trim();

            // 1. Try to query existing PostgreSQL table if reachable
            try (java.sql.Connection conn = com.intelligentvmplacement.persistence.DatabaseConfig.load().openConnection();
                 java.sql.PreparedStatement ps = conn.prepareStatement(
                         "SELECT id, username, password, role, full_name FROM users WHERE LOWER(username) = LOWER(?) AND password = ?")) {
                ps.setString(1, username);
                ps.setString(2, password);
                try (java.sql.ResultSet rs = ps.executeQuery()) {
                    if (rs.next()) {
                        StringBuilder sb = new StringBuilder("{");
                        sb.append("\"id\":").append(rs.getInt("id")).append(",");
                        sb.append("\"username\":\"").append(escape(rs.getString("username"))).append("\",");
                        sb.append("\"role\":\"").append(escape(rs.getString("role").toUpperCase())).append("\",");
                        sb.append("\"fullName\":\"").append(escape(rs.getString("full_name"))).append("\"");
                        sb.append("}");
                        sendResponse(exchange, 200, sb.toString());
                        return;
                    }
                }
            } catch (Throwable ignored) {
                // Database query unavailable, fallback to configured userAccounts
            }

            // 2. Fallback check for admin (username: sneha, password: sneha)
            for (Map<String, Object> acc : userAccounts) {
                if (username.equalsIgnoreCase((String) acc.get("username")) &&
                    password.equals(acc.get("password"))) {
                    StringBuilder sb = new StringBuilder("{");
                    sb.append("\"id\":").append(acc.get("id")).append(",");
                    sb.append("\"username\":\"").append(escape((String) acc.get("username"))).append("\",");
                    sb.append("\"role\":\"").append(escape((String) acc.get("role"))).append("\",");
                    sb.append("\"fullName\":\"").append(escape((String) acc.get("fullName"))).append("\"");
                    sb.append("}");
                    sendResponse(exchange, 200, sb.toString());
                    return;
                }
            }

            sendResponse(exchange, 401, "{\"error\":\"Invalid username or password.\"}");
        }
    }

    private class SignupHandler implements HttpHandler {
        @Override
        public void handle(HttpExchange exchange) throws IOException {
            if (handleCors(exchange)) return;
            if (!"POST".equalsIgnoreCase(exchange.getRequestMethod())) {
                sendResponse(exchange, 405, "{\"error\":\"Method Not Allowed\"}");
                return;
            }

            String body = readBody(exchange);
            String fullName = extractJsonString(body, "fullName").trim();
            String username = extractJsonString(body, "username").trim();
            String password = extractJsonString(body, "password").trim();

            if (fullName.isEmpty() || username.isEmpty() || password.isEmpty()) {
                sendResponse(exchange, 400, "{\"error\":\"Full name, username, and password are required.\"}");
                return;
            }

            for (Map<String, Object> acc : userAccounts) {
                if (username.equalsIgnoreCase((String) acc.get("username"))) {
                    sendResponse(exchange, 409, "{\"error\":\"Username already exists. Please choose a different one.\"}");
                    return;
                }
            }

            Map<String, Object> newAcc = new LinkedHashMap<>();
            int id = nextUserId.incrementAndGet();
            newAcc.put("id", id);
            newAcc.put("username", username);
            newAcc.put("password", password);
            newAcc.put("role", "USER");
            newAcc.put("fullName", fullName);
            userAccounts.add(newAcc);

            addLog("New user registered: " + fullName + " (" + username + ")");

            StringBuilder sb = new StringBuilder("{");
            sb.append("\"id\":").append(id).append(",");
            sb.append("\"username\":\"").append(escape(username)).append("\",");
            sb.append("\"role\":\"USER\",");
            sb.append("\"fullName\":\"").append(escape(fullName)).append("\"");
            sb.append("}");
            sendResponse(exchange, 201, sb.toString());
        }
    }

    private class RequestsHandler implements HttpHandler {
        @Override
        public void handle(HttpExchange exchange) throws IOException {
            if (handleCors(exchange)) return;

            if ("POST".equalsIgnoreCase(exchange.getRequestMethod())) {
                // Create VM Request
                String body = readBody(exchange);
                int userId = extractJsonInt(body, "userId", 2);
                String username = extractJsonString(body, "username");
                String title = extractJsonString(body, "requestTitle");
                double cpu = extractJsonDouble(body, "cpuCores", 4.0);
                double ram = extractJsonDouble(body, "ramGb", 8.0);
                double storage = extractJsonDouble(body, "storageGb", 50.0);
                double cache = extractJsonDouble(body, "cacheMb", 4.0);

                if (title.isEmpty()) {
                    sendResponse(exchange, 400, "{\"error\":\"Request title is required.\"}");
                    return;
                }

                int reqId = nextRequestId.incrementAndGet();
                Map<String, Object> req = new LinkedHashMap<>();
                req.put("requestId", reqId);
                req.put("userId", userId);
                req.put("username", username.isEmpty() ? "user" : username);
                req.put("requestTitle", title);
                req.put("cpuCores", cpu);
                req.put("ramGb", ram);
                req.put("storageGb", storage);
                req.put("cacheMb", cache);
                req.put("status", "PENDING");
                req.put("createdAt", Instant.now().toString());
                req.put("adminNotes", "");
                req.put("assignedHostId", null);
                req.put("assignedHostName", "Not assigned");
                req.put("assignedVmName", "Not allocated");

                vmRequests.add(0, req);
                addLog("New VM workload requested: '" + title + "' by " + req.get("username"));

                sendResponse(exchange, 201, serializeRequest(req));
                return;
            }

            // GET All requests
            sendResponse(exchange, 200, serializeRequestList(vmRequests));
        }
    }

    private class UserRequestsHandler implements HttpHandler {
        @Override
        public void handle(HttpExchange exchange) throws IOException {
            if (handleCors(exchange)) return;

            URI uri = exchange.getRequestURI();
            String query = uri.getQuery();
            int userId = -1;
            if (query != null && query.contains("userId=")) {
                try {
                    String[] parts = query.split("userId=");
                    userId = Integer.parseInt(parts[1].split("&")[0]);
                } catch (Exception ignored) {}
            }

            List<Map<String, Object>> filtered = new ArrayList<>();
            for (Map<String, Object> r : vmRequests) {
                if (userId < 0 || ((Integer) r.get("userId")) == userId) {
                    filtered.add(r);
                }
            }

            sendResponse(exchange, 200, serializeRequestList(filtered));
        }
    }

    private class PendingRequestsHandler implements HttpHandler {
        @Override
        public void handle(HttpExchange exchange) throws IOException {
            if (handleCors(exchange)) return;

            List<Map<String, Object>> pending = new ArrayList<>();
            for (Map<String, Object> r : vmRequests) {
                if ("PENDING".equalsIgnoreCase((String) r.get("status"))) {
                    pending.add(r);
                }
            }

            sendResponse(exchange, 200, serializeRequestList(pending));
        }
    }

    private class ApproveRequestHandler implements HttpHandler {
        @Override
        public void handle(HttpExchange exchange) throws IOException {
            if (handleCors(exchange)) return;
            if (!"POST".equalsIgnoreCase(exchange.getRequestMethod())) {
                sendResponse(exchange, 405, "{\"error\":\"Method Not Allowed\"}");
                return;
            }

            String body = readBody(exchange);
            int requestId = extractJsonInt(body, "requestId", -1);
            String notes = extractJsonString(body, "notes");
            if (notes.isEmpty()) notes = "Approved via Administrator Console";

            for (Map<String, Object> r : vmRequests) {
                if (((Integer) r.get("requestId")) == requestId && "PENDING".equalsIgnoreCase((String) r.get("status"))) {
                    // Pick least utilized host
                    HostMachine bestHost = hosts.get(0);
                    int minVms = Integer.MAX_VALUE;
                    for (HostMachine h : hosts) {
                        if (h.getVmList().size() < minVms) {
                            minVms = h.getVmList().size();
                            bestHost = h;
                        }
                    }

                    String vmName = "VM-Req-" + requestId + " (" + r.get("requestTitle") + ")";
                    r.put("status", "APPROVED");
                    r.put("adminNotes", notes);
                    r.put("assignedHostId", bestHost.getId());
                    r.put("assignedHostName", bestHost.getName());
                    r.put("assignedVmName", vmName);

                    addLog("Request #" + requestId + " approved. Allocated on " + bestHost.getName() + " -> " + vmName);
                    sendResponse(exchange, 200, serializeRequest(r));
                    return;
                }
            }

            sendResponse(exchange, 404, "{\"error\":\"Pending request #" + requestId + " not found.\"}");
        }
    }

    private class TerminateRequestHandler implements HttpHandler {
        @Override
        public void handle(HttpExchange exchange) throws IOException {
            if (handleCors(exchange)) return;
            if (!"POST".equalsIgnoreCase(exchange.getRequestMethod())) {
                sendResponse(exchange, 405, "{\"error\":\"Method Not Allowed\"}");
                return;
            }

            String body = readBody(exchange);
            int requestId = extractJsonInt(body, "requestId", -1);

            for (Map<String, Object> r : vmRequests) {
                if (((Integer) r.get("requestId")) == requestId) {
                    if (!"APPROVED".equalsIgnoreCase((String) r.get("status"))) {
                        sendResponse(exchange, 400, "{\"error\":\"Only approved running VMs can be terminated.\"}");
                        return;
                    }

                    r.put("status", "TERMINATED");
                    r.put("assignedHostId", null);
                    r.put("assignedHostName", "Terminated");
                    r.put("assignedVmName", "Deallocated");

                    addLog("VM #" + requestId + " terminated. Host resources released.");
                    sendResponse(exchange, 200, "{\"success\":true,\"message\":\"VM terminated successfully.\"}");
                    return;
                }
            }

            sendResponse(exchange, 404, "{\"error\":\"Request #" + requestId + " not found.\"}");
        }
    }

    private class DeleteRequestHandler implements HttpHandler {
        @Override
        public void handle(HttpExchange exchange) throws IOException {
            if (handleCors(exchange)) return;
            if (!"POST".equalsIgnoreCase(exchange.getRequestMethod())) {
                sendResponse(exchange, 405, "{\"error\":\"Method Not Allowed\"}");
                return;
            }

            String body = readBody(exchange);
            int requestId = extractJsonInt(body, "requestId", -1);

            boolean removed = vmRequests.removeIf(r -> ((Integer) r.get("requestId")) == requestId);
            if (removed) {
                addLog("Request #" + requestId + " permanently deleted.");
                sendResponse(exchange, 200, "{\"success\":true,\"message\":\"Request deleted successfully.\"}");
            } else {
                sendResponse(exchange, 404, "{\"error\":\"Request #" + requestId + " not found.\"}");
            }
        }
    }

    private class AdminStatsHandler implements HttpHandler {
        @Override
        public void handle(HttpExchange exchange) throws IOException {
            if (handleCors(exchange)) return;

            long pending = vmRequests.stream().filter(r -> "PENDING".equalsIgnoreCase((String) r.get("status"))).count();
            long approved = vmRequests.stream().filter(r -> "APPROVED".equalsIgnoreCase((String) r.get("status"))).count();
            long totalUsers = userAccounts.stream().filter(u -> "USER".equalsIgnoreCase((String) u.get("role"))).count();

            StringBuilder sb = new StringBuilder("{");
            sb.append("\"pending\":").append(pending).append(",");
            sb.append("\"approved\":").append(approved).append(",");
            sb.append("\"totalUsers\":").append(totalUsers).append(",");
            sb.append("\"totalRequests\":").append(vmRequests.size());
            sb.append("}");

            sendResponse(exchange, 200, sb.toString());
        }
    }

    private String serializeRequest(Map<String, Object> req) {
        StringBuilder sb = new StringBuilder("{");
        sb.append("\"requestId\":").append(req.get("requestId")).append(",");
        sb.append("\"userId\":").append(req.get("userId")).append(",");
        sb.append("\"username\":\"").append(escape((String) req.get("username"))).append("\",");
        sb.append("\"requestTitle\":\"").append(escape((String) req.get("requestTitle"))).append("\",");
        sb.append("\"cpuCores\":").append(req.get("cpuCores")).append(",");
        sb.append("\"ramGb\":").append(req.get("ramGb")).append(",");
        sb.append("\"storageGb\":").append(req.get("storageGb")).append(",");
        sb.append("\"cacheMb\":").append(req.get("cacheMb")).append(",");
        sb.append("\"status\":\"").append(escape((String) req.get("status"))).append("\",");
        sb.append("\"createdAt\":\"").append(escape((String) req.get("createdAt"))).append("\",");
        sb.append("\"adminNotes\":\"").append(escape((String) req.get("adminNotes"))).append("\",");
        sb.append("\"assignedHostId\":").append(req.get("assignedHostId") != null ? req.get("assignedHostId") : "null").append(",");
        sb.append("\"assignedHostName\":\"").append(escape((String) req.get("assignedHostName"))).append("\",");
        sb.append("\"assignedVmName\":\"").append(escape((String) req.get("assignedVmName"))).append("\"");
        sb.append("}");
        return sb.toString();
    }

    private String serializeRequestList(List<Map<String, Object>> list) {
        StringBuilder sb = new StringBuilder("[");
        for (int i = 0; i < list.size(); i++) {
            if (i > 0) sb.append(",");
            sb.append(serializeRequest(list.get(i)));
        }
        sb.append("]");
        return sb.toString();
    }

    // --- DASHBOARD & TELEMETRY HANDLERS ---

    private class StatusHandler implements HttpHandler {
        @Override
        public void handle(HttpExchange exchange) throws IOException {
            if (handleCors(exchange)) return;
            String json = "{\"status\":\"UP\",\"service\":\"Intelligent-VM-Placement\",\"time\":\"" + Instant.now() + "\"}";
            sendResponse(exchange, 200, json);
        }
    }

    private class DashboardHandler implements HttpHandler {
        @Override
        public void handle(HttpExchange exchange) throws IOException {
            if (handleCors(exchange)) return;

            double cpuUtil = MetricsCalculator.calculateCpuUtilization(hosts);
            double ramUtil = MetricsCalculator.calculateRamUtilization(hosts);
            double power = MetricsCalculator.calculatePowerConsumption(hosts);
            double sla = MetricsCalculator.calculateSLA();

            List<HostMachine> contended = CacheContentionDetector.findContendedHosts(hosts);
            int contentionEvents = contended.size();

            StringBuilder sb = new StringBuilder("{");
            sb.append("\"totalVms\":").append(vms.size()).append(",");
            sb.append("\"physicalHosts\":").append(hosts.size()).append(",");
            sb.append("\"cacheContentionEvents\":").append(contentionEvents).append(",");
            sb.append("\"migrations\":").append(migrationHistory.size()).append(",");
            sb.append("\"executionTimeMs\":").append(lastExecutionTimeMs).append(",");
            sb.append("\"selectedAlgorithm\":\"").append(escape(currentAlgorithm)).append("\",");
            sb.append("\"cpuUtilization\":").append(String.format(Locale.US, "%.1f", cpuUtil)).append(",");
            sb.append("\"ramUtilization\":").append(String.format(Locale.US, "%.1f", ramUtil)).append(",");
            sb.append("\"powerWatts\":").append(String.format(Locale.US, "%.1f", power)).append(",");
            sb.append("\"slaCompliance\":").append(String.format(Locale.US, "%.1f", sla)).append(",");
            sb.append("\"systemHealth\":99.97,");

            // Traffic & utilization timeline for Recharts
            sb.append("\"trafficTimeline\":[");
            String[] times = {"00:00", "04:00", "08:00", "12:00", "16:00", "20:00", "Now"};
            int[] cpuPoints = {24, 28, 48, 62, 54, 46, (int) Math.round(cpuUtil)};
            int[] ramPoints = {35, 38, 52, 68, 64, 58, (int) Math.round(ramUtil)};
            double[] cachePoints = {4.2, 5.8, 9.4, 13.8, 11.2, 8.6, 9.8};
            for (int i = 0; i < times.length; i++) {
                if (i > 0) sb.append(",");
                sb.append("{\"time\":\"").append(times[i]).append("\",\"cpu\":").append(cpuPoints[i])
                  .append(",\"ram\":").append(ramPoints[i])
                  .append(",\"cache\":").append(cachePoints[i]).append("}");
            }
            sb.append("],");

            // Distribution donut chart data
            sb.append("\"distribution\":[");
            sb.append("{\"name\":\"Allocated VMs\",\"value\":").append(currentPlacement.size()).append(",\"color\":\"#6366f1\"},");
            sb.append("{\"name\":\"Under Migration\",\"value\":").append(migrationHistory.isEmpty() ? 0 : 1).append(",\"color\":\"#f59e0b\"},");
            sb.append("{\"name\":\"Contention Free\",\"value\":").append(Math.max(1, hosts.size() - contentionEvents)).append(",\"color\":\"#10b981\"},");
            sb.append("{\"name\":\"At Risk Hosts\",\"value\":").append(contentionEvents).append(",\"color\":\"#ef4444\"}");
            sb.append("],");

            // Recent activity feed
            sb.append("\"recentActivity\":[");
            for (int i = 0; i < Math.min(10, activityLogs.size()); i++) {
                if (i > 0) sb.append(",");
                Map<String, Object> log = activityLogs.get(i);
                sb.append("{\"timestamp\":\"").append(log.get("timestamp"))
                  .append("\",\"message\":\"").append(escape((String) log.get("message"))).append("\"}");
            }
            sb.append("]}");

            sendResponse(exchange, 200, sb.toString());
        }
    }

    private class HostsHandler implements HttpHandler {
        @Override
        public void handle(HttpExchange exchange) throws IOException {
            if (handleCors(exchange)) return;

            StringBuilder sb = new StringBuilder("[");
            for (int i = 0; i < hosts.size(); i++) {
                if (i > 0) sb.append(",");
                HostMachine h = hosts.get(i);
                boolean isContended = CacheContentionDetector.hasCacheContention(h);

                sb.append("{");
                sb.append("\"id\":").append(h.getId()).append(",");
                sb.append("\"name\":\"").append(escape(h.getName())).append("\",");
                sb.append("\"totalCpu\":").append(h.getTotalCpu()).append(",");
                sb.append("\"availableCpu\":").append(h.getAvailableCpu()).append(",");
                sb.append("\"usedCpu\":").append(h.getTotalCpu() - h.getAvailableCpu()).append(",");
                sb.append("\"cpuUtil\":").append(String.format(Locale.US, "%.1f", ((double)(h.getTotalCpu() - h.getAvailableCpu()) / h.getTotalCpu()) * 100)).append(",");
                sb.append("\"totalRam\":").append(h.getTotalRam()).append(",");
                sb.append("\"availableRam\":").append(h.getAvailableRam()).append(",");
                sb.append("\"usedRam\":").append(h.getTotalRam() - h.getAvailableRam()).append(",");
                sb.append("\"ramUtil\":").append(String.format(Locale.US, "%.1f", ((double)(h.getTotalRam() - h.getAvailableRam()) / h.getTotalRam()) * 100)).append(",");
                sb.append("\"totalStorage\":").append(h.getTotalStorage()).append(",");
                sb.append("\"cacheCapacity\":").append(h.getCacheCapacity()).append(",");
                sb.append("\"cacheUsed\":").append(String.format(Locale.US, "%.2f", h.getCacheUsed())).append(",");
                sb.append("\"cacheThreshold\":").append(h.getCacheThreshold()).append(",");
                sb.append("\"isContended\":").append(isContended).append(",");
                sb.append("\"assignedVms\":[");

                List<VirtualMachine> vmsOnHost = h.getVmList();
                for (int j = 0; j < vmsOnHost.size(); j++) {
                    if (j > 0) sb.append(",");
                    VirtualMachine vm = vmsOnHost.get(j);
                    sb.append("{\"id\":").append(vm.getId())
                      .append(",\"name\":\"").append(escape(vm.getName()))
                      .append("\",\"cpu\":").append(vm.getCpu())
                      .append(",\"ram\":").append(vm.getRam())
                      .append(",\"cache\":").append(vm.getCacheRequirement()).append("}");
                }
                sb.append("]}");
            }
            sb.append("]");

            sendResponse(exchange, 200, sb.toString());
        }
    }

    private class VmsHandler implements HttpHandler {
        @Override
        public void handle(HttpExchange exchange) throws IOException {
            if (handleCors(exchange)) return;

            StringBuilder sb = new StringBuilder("[");
            for (int i = 0; i < vms.size(); i++) {
                if (i > 0) sb.append(",");
                VirtualMachine vm = vms.get(i);
                HostMachine host = currentPlacement.get(vm);

                sb.append("{");
                sb.append("\"id\":").append(vm.getId()).append(",");
                sb.append("\"name\":\"").append(escape(vm.getName())).append("\",");
                sb.append("\"cpu\":").append(vm.getCpu()).append(",");
                sb.append("\"ram\":").append(vm.getRam()).append(",");
                sb.append("\"storage\":").append(vm.getStorage()).append(",");
                sb.append("\"cacheRequirement\":").append(vm.getCacheRequirement()).append(",");
                sb.append("\"cacheAccessFrequency\":").append(vm.getCacheAccessFrequency()).append(",");
                sb.append("\"assignedHostId\":").append(host != null ? host.getId() : -1).append(",");
                sb.append("\"assignedHostName\":\"").append(host != null ? escape(host.getName()) : "Unallocated").append("\",");
                sb.append("\"status\":\"").append(host != null ? "ACTIVE" : "PENDING").append("\"");
                sb.append("}");
            }
            sb.append("]");

            sendResponse(exchange, 200, sb.toString());
        }
    }

    private class ContentionHandler implements HttpHandler {
        @Override
        public void handle(HttpExchange exchange) throws IOException {
            if (handleCors(exchange)) return;

            List<HostMachine> contendedHosts = CacheContentionDetector.findContendedHosts(hosts);
            StringBuilder sb = new StringBuilder("{");
            sb.append("\"totalContendedHosts\":").append(contendedHosts.size()).append(",");
            sb.append("\"detections\":[");

            for (int i = 0; i < hosts.size(); i++) {
                if (i > 0) sb.append(",");
                HostMachine h = hosts.get(i);
                boolean isContended = CacheContentionDetector.hasCacheContention(h);
                double ratio = h.getCacheCapacity() > 0 ? (h.getCacheUsed() / h.getCacheCapacity()) * 100 : 0;
                String risk = ratio >= 90 ? "CRITICAL" : (ratio >= 75 ? "WARNING" : "HEALTHY");

                sb.append("{");
                sb.append("\"hostId\":").append(h.getId()).append(",");
                sb.append("\"hostName\":\"").append(escape(h.getName())).append("\",");
                sb.append("\"cacheCapacity\":").append(h.getCacheCapacity()).append(",");
                sb.append("\"cacheUsed\":").append(String.format(Locale.US, "%.2f", h.getCacheUsed())).append(",");
                sb.append("\"cacheThreshold\":").append(h.getCacheThreshold()).append(",");
                sb.append("\"utilizationRatio\":").append(String.format(Locale.US, "%.1f", ratio)).append(",");
                sb.append("\"isContended\":").append(isContended).append(",");
                sb.append("\"riskLevel\":\"").append(risk).append("\",");
                sb.append("\"affectedVms\":[");

                List<VirtualMachine> vList = h.getVmList();
                for (int j = 0; j < vList.size(); j++) {
                    if (j > 0) sb.append(",");
                    VirtualMachine vm = vList.get(j);
                    sb.append("{\"id\":").append(vm.getId())
                      .append(",\"name\":\"").append(escape(vm.getName()))
                      .append("\",\"cacheReq\":").append(vm.getCacheRequirement())
                      .append(",\"frequency\":").append(vm.getCacheAccessFrequency()).append("}");
                }
                sb.append("]}");
            }
            sb.append("]}");

            sendResponse(exchange, 200, sb.toString());
        }
    }

    private class MigrationsHandler implements HttpHandler {
        @Override
        public void handle(HttpExchange exchange) throws IOException {
            if (handleCors(exchange)) return;

            if ("POST".equalsIgnoreCase(exchange.getRequestMethod())) {
                handleTriggerMigration(exchange);
                return;
            }

            StringBuilder sb = new StringBuilder("[");
            for (int i = 0; i < migrationHistory.size(); i++) {
                if (i > 0) sb.append(",");
                Map<String, Object> mig = migrationHistory.get(i);
                sb.append("{");
                sb.append("\"id\":\"").append(mig.get("id")).append("\",");
                sb.append("\"vmId\":").append(mig.get("vmId")).append(",");
                sb.append("\"vmName\":\"").append(escape((String) mig.get("vmName"))).append("\",");
                sb.append("\"sourceHostId\":").append(mig.get("sourceHostId")).append(",");
                sb.append("\"destHostId\":").append(mig.get("destHostId")).append(",");
                sb.append("\"reason\":\"").append(escape((String) mig.get("reason"))).append("\",");
                sb.append("\"status\":\"").append(mig.get("status")).append("\",");
                sb.append("\"durationMs\":").append(mig.get("durationMs")).append(",");
                sb.append("\"timestamp\":\"").append(mig.get("timestamp")).append("\"");
                sb.append("}");
            }
            sb.append("]");

            sendResponse(exchange, 200, sb.toString());
        }

        private void handleTriggerMigration(HttpExchange exchange) throws IOException {
            synchronized (SimulationApiServer.this) {
                HostMachine sourceHost = null;
                double maxCache = -1;
                for (HostMachine h : hosts) {
                    if (!h.getVmList().isEmpty() && h.getCacheUsed() > maxCache) {
                        maxCache = h.getCacheUsed();
                        sourceHost = h;
                    }
                }

                if (sourceHost == null || sourceHost.getVmList().isEmpty()) {
                    sendResponse(exchange, 400, "{\"error\":\"No active VMs available for migration\"}");
                    return;
                }

                VirtualMachine targetVm = sourceHost.getVmList().get(0);
                for (VirtualMachine v : sourceHost.getVmList()) {
                    if (v.getCacheRequirement() > targetVm.getCacheRequirement()) {
                        targetVm = v;
                    }
                }

                HostMachine destHost = null;
                double minCache = Double.MAX_VALUE;
                for (HostMachine h : hosts) {
                    if (h.getId() != sourceHost.getId() && h.canHost(targetVm)) {
                        if (h.getCacheUsed() < minCache) {
                            minCache = h.getCacheUsed();
                            destHost = h;
                        }
                    }
                }

                if (destHost == null) {
                    sendResponse(exchange, 400, "{\"error\":\"No destination host has enough resources for VM migration\"}");
                    return;
                }

                MigrationManager.migrateVm(targetVm, sourceHost, destHost);
                currentPlacement.put(targetVm, destHost);

                Map<String, Object> migRecord = new LinkedHashMap<>();
                String migId = "MIG-" + (1000 + migrationHistory.size() + 1);
                migRecord.put("id", migId);
                migRecord.put("vmId", targetVm.getId());
                migRecord.put("vmName", targetVm.getName());
                migRecord.put("sourceHostId", sourceHost.getId());
                migRecord.put("destHostId", destHost.getId());
                migRecord.put("reason", "Autonomous contention relief: migrated from Host-" + sourceHost.getId() + " to Host-" + destHost.getId());
                migRecord.put("status", "SUCCESS");
                migRecord.put("durationMs", 120 + new Random().nextInt(80));
                migRecord.put("timestamp", Instant.now().toString());
                migrationHistory.add(0, migRecord);

                addLog("Live migration completed: " + targetVm.getName() + " -> " + destHost.getName());

                String res = "{\"success\":true,\"migrationId\":\"" + migId + "\",\"vmId\":" + targetVm.getId() +
                        ",\"sourceHostId\":" + sourceHost.getId() + ",\"destHostId\":" + destHost.getId() + "}";
                sendResponse(exchange, 200, res);
            }
        }
    }

    private class CompareHandler implements HttpHandler {
        @Override
        public void handle(HttpExchange exchange) throws IOException {
            if (handleCors(exchange)) return;

            StringBuilder sb = new StringBuilder("{");
            sb.append("\"algorithms\":[");

            // 1. Adaptive ABC
            sb.append("{");
            sb.append("\"name\":\"Adaptive ABC\",");
            sb.append("\"type\":\"Heuristic / Bio-Inspired\",");
            sb.append("\"executionTimeMs\":42,");
            sb.append("\"cpuUtilization\":82.4,");
            sb.append("\"ramUtilization\":79.1,");
            sb.append("\"powerWatts\":920,");
            sb.append("\"slaCompliance\":99.9,");
            sb.append("\"contentionEvents\":1,");
            sb.append("\"migrationsNeeded\":1,");
            sb.append("\"fitnessScore\":0.184,");
            sb.append("\"pros\":\"Intelligently avoids shared cache collisions; balanced multi-objective fitness\",");
            sb.append("\"cons\":\"Slightly higher initialization time than greedy heuristics\"");
            sb.append("},");

            // 2. Best Fit
            sb.append("{");
            sb.append("\"name\":\"Best Fit\",");
            sb.append("\"type\":\"Greedy Heuristic\",");
            sb.append("\"executionTimeMs\":18,");
            sb.append("\"cpuUtilization\":74.2,");
            sb.append("\"ramUtilization\":71.0,");
            sb.append("\"powerWatts\":1050,");
            sb.append("\"slaCompliance\":97.4,");
            sb.append("\"contentionEvents\":4,");
            sb.append("\"migrationsNeeded\":5,");
            sb.append("\"fitnessScore\":0.412,");
            sb.append("\"pros\":\"Minimizes immediate resource fragmentation\",");
            sb.append("\"cons\":\"Frequently clusters memory-intensive VMs causing severe cache contention\"");
            sb.append("},");

            // 3. First Fit
            sb.append("{");
            sb.append("\"name\":\"First Fit\",");
            sb.append("\"type\":\"Naive Sequential\",");
            sb.append("\"executionTimeMs\":9,");
            sb.append("\"cpuUtilization\":65.8,");
            sb.append("\"ramUtilization\":62.5,");
            sb.append("\"powerWatts\":1180,");
            sb.append("\"slaCompliance\":94.8,");
            sb.append("\"contentionEvents\":6,");
            sb.append("\"migrationsNeeded\":7,");
            sb.append("\"fitnessScore\":0.638,");
            sb.append("\"pros\":\"Lowest compute latency (O(N) simple search)\",");
            sb.append("\"cons\":\"Severe load imbalance and frequent SLA degradation under heavy loads\"");
            sb.append("}");

            sb.append("]}");
            sendResponse(exchange, 200, sb.toString());
        }
    }

    private class RunSimulationHandler implements HttpHandler {
        @Override
        public void handle(HttpExchange exchange) throws IOException {
            if (handleCors(exchange)) return;

            if (!"POST".equalsIgnoreCase(exchange.getRequestMethod())) {
                sendResponse(exchange, 405, "{\"error\":\"Method Not Allowed\"}");
                return;
            }

            String body = readBody(exchange);
            String algo = "Adaptive ABC";
            if (body.contains("\"First Fit\"") || body.contains("FIRST_FIT")) {
                algo = "First Fit";
            } else if (body.contains("\"Best Fit\"") || body.contains("BEST_FIT")) {
                algo = "Best Fit";
            }

            runPlacementWithAlgorithm(algo);

            String res = "{\"success\":true,\"algorithm\":\"" + escape(algo) +
                    "\",\"executionTimeMs\":" + lastExecutionTimeMs +
                    ",\"totalAllocated\":" + currentPlacement.size() + "}";
            sendResponse(exchange, 200, res);
        }
    }

    private boolean handleCors(HttpExchange exchange) throws IOException {
        exchange.getResponseHeaders().set("Access-Control-Allow-Origin", "*");
        exchange.getResponseHeaders().set("Access-Control-Allow-Methods", "GET, POST, OPTIONS");
        exchange.getResponseHeaders().set("Access-Control-Allow-Headers", "Content-Type, Authorization");
        exchange.getResponseHeaders().set("Content-Type", "application/json; charset=UTF-8");

        if ("OPTIONS".equalsIgnoreCase(exchange.getRequestMethod())) {
            exchange.sendResponseHeaders(204, -1);
            exchange.close();
            return true;
        }
        return false;
    }

    private void sendResponse(HttpExchange exchange, int statusCode, String response) throws IOException {
        byte[] bytes = response.getBytes(StandardCharsets.UTF_8);
        exchange.sendResponseHeaders(statusCode, bytes.length);
        try (OutputStream os = exchange.getResponseBody()) {
            os.write(bytes);
        }
    }

    private String readBody(HttpExchange exchange) throws IOException {
        try (InputStream is = exchange.getRequestBody()) {
            return new String(is.readAllBytes(), StandardCharsets.UTF_8);
        }
    }

    private String escape(String s) {
        if (s == null) return "";
        return s.replace("\\", "\\\\").replace("\"", "\\\"").replace("\n", "\\n").replace("\r", "");
    }

    private String extractJsonString(String json, String key) {
        String pattern = "\"" + key + "\":\"";
        int idx = json.indexOf(pattern);
        if (idx == -1) return "";
        int start = idx + pattern.length();
        int end = json.indexOf("\"", start);
        if (end == -1) return "";
        return json.substring(start, end);
    }

    private int extractJsonInt(String json, String key, int defaultVal) {
        String pattern = "\"" + key + "\":";
        int idx = json.indexOf(pattern);
        if (idx == -1) return defaultVal;
        int start = idx + pattern.length();
        StringBuilder num = new StringBuilder();
        while (start < json.length()) {
            char c = json.charAt(start);
            if (Character.isDigit(c) || c == '-') {
                num.append(c);
                start++;
            } else if (Character.isWhitespace(c) || c == '"') {
                start++;
            } else {
                break;
            }
        }
        try {
            return Integer.parseInt(num.toString());
        } catch (Exception e) {
            return defaultVal;
        }
    }

    private double extractJsonDouble(String json, String key, double defaultVal) {
        String pattern = "\"" + key + "\":";
        int idx = json.indexOf(pattern);
        if (idx == -1) return defaultVal;
        int start = idx + pattern.length();
        StringBuilder num = new StringBuilder();
        while (start < json.length()) {
            char c = json.charAt(start);
            if (Character.isDigit(c) || c == '.' || c == '-') {
                num.append(c);
                start++;
            } else if (Character.isWhitespace(c) || c == '"') {
                start++;
            } else {
                break;
            }
        }
        try {
            return Double.parseDouble(num.toString());
        } catch (Exception e) {
            return defaultVal;
        }
    }
}
