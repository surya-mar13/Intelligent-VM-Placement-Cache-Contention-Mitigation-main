const API_BASE = 'http://localhost:8080/api';

// Initial Mock Requests and Existing Admin Account
const INITIAL_USERS = [
  { id: 1, username: 'sneha', password: 'sneha', role: 'ADMIN', fullName: 'Sneha' }
];

const INITIAL_REQUESTS = [
  {
    requestId: 101,
    userId: 1,
    username: 'sneha',
    requestTitle: 'Microservices API Gateway',
    cpuCores: 4.0,
    ramGb: 8.0,
    storageGb: 50.0,
    cacheMb: 4.2,
    status: 'APPROVED',
    createdAt: new Date(Date.now() - 3600000).toISOString(),
    adminNotes: 'Approved with high-priority placement.',
    assignedHostId: 0,
    assignedHostName: 'Host-0 (Compute)',
    assignedVmName: 'VM-Req-101 (Microservices API)'
  },
  {
    requestId: 102,
    userId: 1,
    username: 'sneha',
    requestTitle: 'Data Pipeline ETL Worker',
    cpuCores: 8.0,
    ramGb: 16.0,
    storageGb: 120.0,
    cacheMb: 6.5,
    status: 'PENDING',
    createdAt: new Date(Date.now() - 1800000).toISOString(),
    adminNotes: '',
    assignedHostId: null,
    assignedHostName: 'Not assigned',
    assignedVmName: 'Not allocated'
  },
  {
    requestId: 103,
    userId: 1,
    username: 'sneha',
    requestTitle: 'Redis Cache Node',
    cpuCores: 4.0,
    ramGb: 8.0,
    storageGb: 40.0,
    cacheMb: 5.0,
    status: 'PENDING',
    createdAt: new Date(Date.now() - 600000).toISOString(),
    adminNotes: '',
    assignedHostId: null,
    assignedHostName: 'Not assigned',
    assignedVmName: 'Not allocated'
  }
];

// Helper to get local requests cache
function getLocalRequests() {
  const stored = localStorage.getItem('nexus_vm_requests');
  if (stored) {
    try { return JSON.parse(stored); } catch (e) {}
  }
  localStorage.setItem('nexus_vm_requests', JSON.stringify(INITIAL_REQUESTS));
  return INITIAL_REQUESTS;
}

function saveLocalRequests(reqs) {
  localStorage.setItem('nexus_vm_requests', JSON.stringify(reqs));
}

function getLocalUsers() {
  const stored = localStorage.getItem('nexus_vm_users');
  if (stored) {
    try {
      const parsed = JSON.parse(stored);
      // Remove any stale dummy accounts created previously
      const cleaned = parsed.filter(u => u.username !== 'admin' && u.username !== 'user');
      if (!cleaned.some(u => u.username.toLowerCase() === 'sneha')) {
        cleaned.unshift(INITIAL_USERS[0]);
      }
      localStorage.setItem('nexus_vm_users', JSON.stringify(cleaned));
      return cleaned;
    } catch (e) {}
  }
  localStorage.setItem('nexus_vm_users', JSON.stringify(INITIAL_USERS));
  return INITIAL_USERS;
}

function saveLocalUsers(users) {
  localStorage.setItem('nexus_vm_users', JSON.stringify(users));
}

// ----------------- AUTHENTICATION -----------------

export async function login(username, password) {
  try {
    const res = await fetch(`${API_BASE}/auth/login`, {
      method: 'POST',
      headers: { 'Content-Type': 'application/json' },
      body: JSON.stringify({ username, password })
    });
    if (res.ok) {
      const user = await res.json();
      setCurrentUser(user);
      return user;
    }
    const err = await res.json();
    throw new Error(err.error || 'Invalid credentials');
  } catch (e) {
    if (e.message !== 'Invalid credentials' && !e.message.includes('Invalid')) {
      // Offline fallback: check local user storage
      const users = getLocalUsers();
      const found = users.find(
        u => u.username.toLowerCase() === username.trim().toLowerCase() && u.password === password.trim()
      );
      if (found) {
        const userObj = { id: found.id, username: found.username, role: found.role, fullName: found.fullName };
        setCurrentUser(userObj);
        return userObj;
      }
      throw new Error('Invalid username or password.');
    }
    throw e;
  }
}

export async function signup(fullName, username, password) {
  try {
    const res = await fetch(`${API_BASE}/auth/signup`, {
      method: 'POST',
      headers: { 'Content-Type': 'application/json' },
      body: JSON.stringify({ fullName, username, password })
    });
    if (res.ok) {
      const user = await res.json();
      setCurrentUser(user);
      return user;
    }
    const err = await res.json();
    throw new Error(err.error || 'Failed to create account');
  } catch (e) {
    if (!e.message.includes('already exists')) {
      // Offline fallback: check local user storage
      const users = getLocalUsers();
      if (users.some(u => u.username.toLowerCase() === username.trim().toLowerCase())) {
        throw new Error('Username already exists. Please choose a different one.');
      }
      const newId = users.length + 10;
      const newUser = { id: newId, username: username.trim(), password: password.trim(), role: 'USER', fullName: fullName.trim() };
      users.push(newUser);
      saveLocalUsers(users);
      const userObj = { id: newUser.id, username: newUser.username, role: newUser.role, fullName: newUser.fullName };
      setCurrentUser(userObj);
      return userObj;
    }
    throw e;
  }
}

export function getCurrentUser() {
  const stored = localStorage.getItem('nexus_current_user');
  if (stored) {
    try { return JSON.parse(stored); } catch (e) {}
  }
  return null;
}

export function setCurrentUser(user) {
  if (user) {
    localStorage.setItem('nexus_current_user', JSON.stringify(user));
  } else {
    localStorage.removeItem('nexus_current_user');
  }
}

export function logout() {
  setCurrentUser(null);
}

// ----------------- USER REQUESTS -----------------

export async function fetchUserRequests(userId) {
  try {
    const res = await fetch(`${API_BASE}/requests/user?userId=${userId}`);
    if (res.ok) return await res.json();
  } catch (e) {}

  // Fallback to local storage
  const reqs = getLocalRequests();
  return reqs.filter(r => r.userId === userId || userId === undefined);
}

export async function createVMRequest(requestData) {
  try {
    const res = await fetch(`${API_BASE}/requests`, {
      method: 'POST',
      headers: { 'Content-Type': 'application/json' },
      body: JSON.stringify(requestData)
    });
    if (res.ok) return await res.json();
  } catch (e) {}

  // Local storage fallback
  const reqs = getLocalRequests();
  const newId = reqs.length > 0 ? Math.max(...reqs.map(r => r.requestId)) + 1 : 101;
  const newReq = {
    requestId: newId,
    userId: requestData.userId || 2,
    username: requestData.username || 'user',
    requestTitle: requestData.requestTitle,
    cpuCores: Number(requestData.cpuCores),
    ramGb: Number(requestData.ramGb),
    storageGb: Number(requestData.storageGb),
    cacheMb: Number(requestData.cacheMb),
    status: 'PENDING',
    createdAt: new Date().toISOString(),
    adminNotes: '',
    assignedHostId: null,
    assignedHostName: 'Not assigned',
    assignedVmName: 'Not allocated'
  };
  reqs.unshift(newReq);
  saveLocalRequests(reqs);
  return newReq;
}

// ----------------- ADMIN CONSOLE -----------------

export async function fetchPendingRequests() {
  try {
    const res = await fetch(`${API_BASE}/requests/pending`);
    if (res.ok) return await res.json();
  } catch (e) {}

  const reqs = getLocalRequests();
  return reqs.filter(r => r.status.toUpperCase() === 'PENDING');
}

export async function fetchAllRequests() {
  try {
    const res = await fetch(`${API_BASE}/requests`);
    if (res.ok) return await res.json();
  } catch (e) {}

  return getLocalRequests();
}

export async function approveRequest(requestId, notes = 'Approved by administrator') {
  try {
    const res = await fetch(`${API_BASE}/requests/approve`, {
      method: 'POST',
      headers: { 'Content-Type': 'application/json' },
      body: JSON.stringify({ requestId, notes })
    });
    if (res.ok) return await res.json();
  } catch (e) {}

  const reqs = getLocalRequests();
  const req = reqs.find(r => r.requestId === requestId);
  if (req) {
    req.status = 'APPROVED';
    req.adminNotes = notes;
    req.assignedHostId = 0;
    req.assignedHostName = 'Host-0 (Compute)';
    req.assignedVmName = `VM-Req-${requestId} (${req.requestTitle})`;
    saveLocalRequests(reqs);
    return req;
  }
  throw new Error('Request not found');
}

export async function terminateRequest(requestId) {
  try {
    const res = await fetch(`${API_BASE}/requests/terminate`, {
      method: 'POST',
      headers: { 'Content-Type': 'application/json' },
      body: JSON.stringify({ requestId })
    });
    if (res.ok) return await res.json();
  } catch (e) {}

  const reqs = getLocalRequests();
  const req = reqs.find(r => r.requestId === requestId);
  if (req) {
    req.status = 'TERMINATED';
    req.assignedHostId = null;
    req.assignedHostName = 'Terminated';
    req.assignedVmName = 'Deallocated';
    saveLocalRequests(reqs);
    return { success: true };
  }
  throw new Error('Request not found');
}

export async function deleteRequest(requestId) {
  try {
    const res = await fetch(`${API_BASE}/requests/delete`, {
      method: 'POST',
      headers: { 'Content-Type': 'application/json' },
      body: JSON.stringify({ requestId })
    });
    if (res.ok) return await res.json();
  } catch (e) {}

  let reqs = getLocalRequests();
  reqs = reqs.filter(r => r.requestId !== requestId);
  saveLocalRequests(reqs);
  return { success: true };
}

export async function fetchAdminStats() {
  try {
    const res = await fetch(`${API_BASE}/admin/stats`);
    if (res.ok) return await res.json();
  } catch (e) {}

  const reqs = getLocalRequests();
  const users = getLocalUsers();
  return {
    pending: reqs.filter(r => r.status.toUpperCase() === 'PENDING').length,
    approved: reqs.filter(r => r.status.toUpperCase() === 'APPROVED').length,
    totalUsers: users.filter(u => u.role.toUpperCase() === 'USER').length,
    totalRequests: reqs.length
  };
}

// ----------------- SIMULATION & TOPOLOGY -----------------

// Fallback mock dataset mirroring the CloudSim Plus and Adaptive ABC project models
const DEFAULT_HOSTS = [
  {
    id: 0,
    name: 'Host-0 (Compute)',
    totalCpu: 32,
    availableCpu: 16,
    usedCpu: 16,
    cpuUtil: 50.0,
    totalRam: 65536,
    availableRam: 32768,
    usedRam: 32768,
    ramUtil: 50.0,
    totalStorage: 1000000,
    cacheCapacity: 16.0,
    cacheUsed: 9.2,
    cacheThreshold: 12.0,
    isContended: false,
    assignedVms: [
      { id: 0, name: 'VM-0 (Web API)', cpu: 4, ram: 8192, cache: 4.2 },
      { id: 2, name: 'VM-2 (Redis Cache)', cpu: 4, ram: 8192, cache: 5.0 },
      { id: 6, name: 'VM-6 (Auth Service)', cpu: 2, ram: 4096, cache: 1.5 },
      { id: 7, name: 'VM-7 (Logging Pipeline)', cpu: 4, ram: 8192, cache: 3.2 }
    ]
  },
  {
    id: 1,
    name: 'Host-1 (Memory-Opt)',
    totalCpu: 32,
    availableCpu: 24,
    usedCpu: 8,
    cpuUtil: 25.0,
    totalRam: 65536,
    availableRam: 49152,
    usedRam: 16384,
    ramUtil: 25.0,
    totalStorage: 1000000,
    cacheCapacity: 16.0,
    cacheUsed: 7.5,
    cacheThreshold: 12.0,
    isContended: false,
    assignedVms: [
      { id: 1, name: 'VM-1 (Database Primary)', cpu: 8, ram: 16384, cache: 7.5 }
    ]
  },
  {
    id: 2,
    name: 'Host-2 (General)',
    totalCpu: 32,
    availableCpu: 22,
    usedCpu: 10,
    cpuUtil: 31.3,
    totalRam: 65536,
    availableRam: 45056,
    usedRam: 20480,
    ramUtil: 31.3,
    totalStorage: 1000000,
    cacheCapacity: 16.0,
    cacheUsed: 8.8,
    cacheThreshold: 12.0,
    isContended: false,
    assignedVms: [
      { id: 3, name: 'VM-3 (Worker Queue)', cpu: 2, ram: 4096, cache: 2.0 },
      { id: 5, name: 'VM-5 (Analytics Job)', cpu: 8, ram: 16384, cache: 6.8 }
    ]
  },
  {
    id: 3,
    name: 'Host-3 (High-Cache)',
    totalCpu: 32,
    availableCpu: 26,
    usedCpu: 6,
    cpuUtil: 18.8,
    totalRam: 65536,
    availableRam: 53248,
    usedRam: 12288,
    ramUtil: 18.8,
    totalStorage: 1000000,
    cacheCapacity: 24.0,
    cacheUsed: 6.0,
    cacheThreshold: 18.0,
    isContended: false,
    assignedVms: [
      { id: 4, name: 'VM-4 (Search Engine)', cpu: 6, ram: 12288, cache: 6.0 }
    ]
  }
];

const DEFAULT_VMS = [
  { id: 0, name: 'VM-0 (Web API)', cpu: 4, ram: 8192, storage: 50000, cacheRequirement: 4.2, cacheAccessFrequency: 0.75, assignedHostId: 0, assignedHostName: 'Host-0 (Compute)', status: 'ACTIVE' },
  { id: 1, name: 'VM-1 (Database Primary)', cpu: 8, ram: 16384, storage: 150000, cacheRequirement: 7.5, cacheAccessFrequency: 0.90, assignedHostId: 1, assignedHostName: 'Host-1 (Memory-Opt)', status: 'ACTIVE' },
  { id: 2, name: 'VM-2 (Redis Cache)', cpu: 4, ram: 8192, storage: 40000, cacheRequirement: 5.0, cacheAccessFrequency: 0.85, assignedHostId: 0, assignedHostName: 'Host-0 (Compute)', status: 'ACTIVE' },
  { id: 3, name: 'VM-3 (Worker Queue)', cpu: 2, ram: 4096, storage: 30000, cacheRequirement: 2.0, cacheAccessFrequency: 0.40, assignedHostId: 2, assignedHostName: 'Host-2 (General)', status: 'ACTIVE' },
  { id: 4, name: 'VM-4 (Search Engine)', cpu: 6, ram: 12288, storage: 80000, cacheRequirement: 6.0, cacheAccessFrequency: 0.80, assignedHostId: 3, assignedHostName: 'Host-3 (High-Cache)', status: 'ACTIVE' },
  { id: 5, name: 'VM-5 (Analytics Job)', cpu: 8, ram: 16384, storage: 100000, cacheRequirement: 6.8, cacheAccessFrequency: 0.88, assignedHostId: 2, assignedHostName: 'Host-2 (General)', status: 'ACTIVE' },
  { id: 6, name: 'VM-6 (Auth Service)', cpu: 2, ram: 4096, storage: 25000, cacheRequirement: 1.5, cacheAccessFrequency: 0.30, assignedHostId: 0, assignedHostName: 'Host-0 (Compute)', status: 'ACTIVE' },
  { id: 7, name: 'VM-7 (Logging Pipeline)', cpu: 4, ram: 8192, storage: 60000, cacheRequirement: 3.2, cacheAccessFrequency: 0.55, assignedHostId: 0, assignedHostName: 'Host-0 (Compute)', status: 'ACTIVE' }
];

export async function fetchDashboard() {
  try {
    const res = await fetch(`${API_BASE}/dashboard`);
    if (res.ok) return await res.json();
  } catch (e) {}

  return {
    totalVms: 8,
    physicalHosts: 4,
    cacheContentionEvents: 1,
    migrations: 1,
    executionTimeMs: 42,
    selectedAlgorithm: 'Adaptive ABC',
    cpuUtilization: 31.3,
    ramUtilization: 31.3,
    powerWatts: 1000.0,
    slaCompliance: 99.9,
    systemHealth: 99.97,
    trafficTimeline: [
      { time: '00:00', cpu: 24, ram: 35, cache: 4.2 },
      { time: '04:00', cpu: 28, ram: 38, cache: 5.8 },
      { time: '08:00', cpu: 48, ram: 52, cache: 9.4 },
      { time: '12:00', cpu: 62, ram: 68, cache: 13.8 },
      { time: '16:00', cpu: 54, ram: 64, cache: 11.2 },
      { time: '20:00', cpu: 46, ram: 58, cache: 8.6 },
      { time: 'Now', cpu: 34, ram: 48, cache: 7.9 }
    ],
    distribution: [
      { name: 'Allocated VMs', value: 8, color: '#6366f1' },
      { name: 'Under Migration', value: 1, color: '#f59e0b' },
      { name: 'Contention Free', value: 3, color: '#10b981' },
      { name: 'At Risk Hosts', value: 1, color: '#ef4444' }
    ],
    recentActivity: [
      { timestamp: new Date().toISOString(), message: 'System cluster initialized with 4 hosts and 8 workload VMs.' },
      { timestamp: new Date(Date.now() - 60000).toISOString(), message: 'Initial placement resolved via Adaptive Bee Colony Algorithm.' },
      { timestamp: new Date(Date.now() - 120000).toISOString(), message: 'Live migration completed: VM-4 (Search Engine) -> Host-3 (High-Cache).' }
    ]
  };
}

export async function fetchHosts() {
  try {
    const res = await fetch(`${API_BASE}/hosts`);
    if (res.ok) return await res.json();
  } catch (e) {}
  return DEFAULT_HOSTS;
}

export async function fetchVms() {
  try {
    const res = await fetch(`${API_BASE}/vms`);
    if (res.ok) return await res.json();
  } catch (e) {}
  return DEFAULT_VMS;
}

export async function fetchContention() {
  try {
    const res = await fetch(`${API_BASE}/contention`);
    if (res.ok) return await res.json();
  } catch (e) {}
  return {
    totalContendedHosts: 1,
    detections: [
      {
        hostId: 0,
        hostName: 'Host-0 (Compute)',
        cacheCapacity: 16.0,
        cacheUsed: 13.9,
        cacheThreshold: 12.0,
        utilizationRatio: 86.9,
        isContended: true,
        riskLevel: 'CRITICAL',
        affectedVms: [
          { id: 0, name: 'VM-0 (Web API)', cacheReq: 4.2, frequency: 0.75 },
          { id: 2, name: 'VM-2 (Redis Cache)', cacheReq: 5.0, frequency: 0.85 },
          { id: 6, name: 'VM-6 (Auth Service)', cacheReq: 1.5, frequency: 0.30 },
          { id: 7, name: 'VM-7 (Logging Pipeline)', cacheReq: 3.2, frequency: 0.55 }
        ]
      },
      {
        hostId: 1,
        hostName: 'Host-1 (Memory-Opt)',
        cacheCapacity: 16.0,
        cacheUsed: 7.5,
        cacheThreshold: 12.0,
        utilizationRatio: 46.9,
        isContended: false,
        riskLevel: 'HEALTHY',
        affectedVms: [
          { id: 1, name: 'VM-1 (Database Primary)', cacheReq: 7.5, frequency: 0.90 }
        ]
      },
      {
        hostId: 2,
        hostName: 'Host-2 (General)',
        cacheCapacity: 16.0,
        cacheUsed: 8.8,
        cacheThreshold: 12.0,
        utilizationRatio: 55.0,
        isContended: false,
        riskLevel: 'HEALTHY',
        affectedVms: [
          { id: 3, name: 'VM-3 (Worker Queue)', cacheReq: 2.0, frequency: 0.40 },
          { id: 5, name: 'VM-5 (Analytics Job)', cacheReq: 6.8, frequency: 0.88 }
        ]
      },
      {
        hostId: 3,
        hostName: 'Host-3 (High-Cache)',
        cacheCapacity: 24.0,
        cacheUsed: 6.0,
        cacheThreshold: 18.0,
        utilizationRatio: 25.0,
        isContended: false,
        riskLevel: 'HEALTHY',
        affectedVms: [
          { id: 4, name: 'VM-4 (Search Engine)', cacheReq: 6.0, frequency: 0.80 }
        ]
      }
    ]
  };
}

export async function fetchMigrations() {
  try {
    const res = await fetch(`${API_BASE}/migrations`);
    if (res.ok) return await res.json();
  } catch (e) {}
  return [
    {
      id: 'MIG-1001',
      vmId: 4,
      vmName: 'VM-4 (Search Engine)',
      sourceHostId: 0,
      destHostId: 3,
      reason: 'L3 Cache Contention Mitigation (>85% cache threshold)',
      status: 'SUCCESS',
      durationMs: 184,
      timestamp: new Date(Date.now() - 180000).toISOString()
    },
    {
      id: 'MIG-1002',
      vmId: 2,
      vmName: 'VM-2 (Redis Cache)',
      sourceHostId: 0,
      destHostId: 1,
      reason: 'Shared cache bandwidth saturation prevention',
      status: 'SUCCESS',
      durationMs: 142,
      timestamp: new Date(Date.now() - 480000).toISOString()
    }
  ];
}

export async function triggerMigration() {
  try {
    const res = await fetch(`${API_BASE}/migrations`, { method: 'POST' });
    if (res.ok) return await res.json();
  } catch (e) {}

  return {
    success: true,
    migrationId: 'MIG-' + Math.floor(1000 + Math.random() * 9000),
    vmId: 2,
    sourceHostId: 0,
    destHostId: 3
  };
}

export async function fetchAlgorithmComparison() {
  try {
    const res = await fetch(`${API_BASE}/simulations/compare`);
    if (res.ok) return await res.json();
  } catch (e) {}

  return {
    algorithms: [
      {
        name: 'Adaptive ABC',
        type: 'Heuristic / Bio-Inspired',
        executionTimeMs: 42,
        cpuUtilization: 82.4,
        ramUtilization: 79.1,
        powerWatts: 920,
        slaCompliance: 99.9,
        contentionEvents: 1,
        migrationsNeeded: 1,
        fitnessScore: 0.184,
        pros: 'Intelligently avoids shared cache collisions; balanced multi-objective fitness',
        cons: 'Slightly higher initialization time than greedy heuristics'
      },
      {
        name: 'Best Fit',
        type: 'Greedy Heuristic',
        executionTimeMs: 18,
        cpuUtilization: 74.2,
        ramUtilization: 71.0,
        powerWatts: 1050,
        slaCompliance: 97.4,
        contentionEvents: 4,
        migrationsNeeded: 5,
        fitnessScore: 0.412,
        pros: 'Minimizes immediate resource fragmentation',
        cons: 'Frequently clusters memory-intensive VMs causing severe cache contention'
      },
      {
        name: 'First Fit',
        type: 'Naive Sequential',
        executionTimeMs: 9,
        cpuUtilization: 65.8,
        ramUtilization: 62.5,
        powerWatts: 1180,
        slaCompliance: 94.8,
        contentionEvents: 6,
        migrationsNeeded: 7,
        fitnessScore: 0.638,
        pros: 'Lowest compute latency (O(N) simple search)',
        cons: 'Severe load imbalance and frequent SLA degradation under heavy loads'
      }
    ]
  };
}

export async function runSimulation(algorithm) {
  try {
    const res = await fetch(`${API_BASE}/simulations/run`, {
      method: 'POST',
      headers: { 'Content-Type': 'application/json' },
      body: JSON.stringify({ algorithm })
    });
    if (res.ok) return await res.json();
  } catch (e) {}

  return {
    success: true,
    algorithm,
    executionTimeMs: algorithm === 'First Fit' ? 9 : (algorithm === 'Best Fit' ? 18 : 42),
    totalAllocated: 8
  };
}
