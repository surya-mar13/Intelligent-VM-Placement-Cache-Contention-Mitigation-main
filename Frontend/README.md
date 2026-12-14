# NexusVM - Intelligent Cloud VM Placement Portal & Simulation Suite

Full-stack Cloud Infrastructure Management and Heuristic Placement Engine built with **React**, **Vite**, **React Router**, **Recharts**, and integrated with the **Java 17 + CloudSim Plus 8.5.0** backend.

---

## 🔐 Credentials & Roles

| Role | Username | Password | Default Destination |
| :--- | :--- | :--- | :--- |
| **Administrator** | `admin` | `admin123` | **Administrator Console** (`/admin`) |
| **Standard User** | `user` | `user123` | **User Workload Portal** (`/user`) |

*Users can also register brand-new accounts directly through the **Register** tab on the Login page.*

---

## 🖥️ Portals & Workflows (Matching Java Swing UI)

### 1. Login & Registration (`/login`)
- **Sign In Tab**: Clean authentication card with credentials validation.
- **Register Tab**: Register new users with Full Name, Username, and Password. Auto-assigned role `USER`.
- **Role-based Redirection**:
  - `ADMIN` is redirected directly to the **Administrator Console** (`/admin`).
  - `USER` is redirected directly to the **User Workload Portal** (`/user`).

### 2. Administrator Console (`/admin`)
- **Header**: Displays `"Administrator console"` and live metrics: `Pending: X · Approved: Y · Total Users: Z`.
- **"View Dashboard" Button**: Seamlessly navigates to the live **Simulation & Placement Dashboard** (`/dashboard`).
- **Tab 1: "Pending Requests"**:
  - Table of submitted requests awaiting approval.
  - **"Approve Selected"** button: Prompts for an approval note, places the VM onto physical hosts, and updates status to `APPROVED`.
  - **"Refresh"** button.
- **Tab 2: "All User Request Details"**:
  - Table of all user request instances across the datacenter.
  - **"Terminate VM"** button: Releases host CPU, RAM, and Cache resources and marks request as `TERMINATED`.
  - **"Delete Request"** button: Permanently removes the request record.
  - **"Refresh"** button.

### 3. User Workload Portal (`/user`)
- **Header**: Personalized welcome banner (`"Welcome back, {fullName}"`) with request counts (`Requests: X · Approved: Y · Pending: Z`).
- **"Request a New VM" Form**: Specify Title, CPU cores, RAM (GB), Storage (GB), and Cache (MB). Submits request into the queue as `PENDING`.
- **"My Requests" Table**: Real-time tracking of request approval status, assigned physical host (`Host-01`), and allocated VM name (`VM-Req-101`).

### 4. Simulation & Placement Dashboard (`/dashboard`, `/placement`, `/contention`, `/results`)
- **Dashboard (`/dashboard`)**: 5 KPI summary cards (Total VMs, Physical Hosts, Cache-Contention Events, Migrations, Execution Time), Recharts telemetry area chart, and cluster distribution donut.
- **VM Placement (`/placement`)**: Interactive host racks displaying CPU, RAM, and Cache utilization with dynamic algorithm selection (**Adaptive ABC**, **Best Fit**, **First Fit**).
- **Cache Contention & Migration (`/contention`)**: L3 cache saturation matrix with color-coded risk alerts and an interactive **"Trigger Auto-Migration"** button.
- **Simulation Results (`/results`)**: Algorithm benchmark comparisons, searchable CloudSim cloudlet execution logs, copy-to-clipboard, and CSV export.
- **"← Admin Console" Button**: Easily switch back from the dashboard to the Administrator Console with one click.

---

## 🚀 How to Run

### Step 1: Start the Java REST API Backend
```powershell
# From the project root 'Intelligent-VM-Placement'
mvn compile
java -cp target/classes com.intelligentvmplacement.Main server
```
*API Server listens on `http://localhost:8080` with CORS enabled.*

### Step 2: Start the React Frontend
```powershell
# From the 'Frontend' directory
cd Frontend
npm run dev
```
*Open `http://localhost:5173` in your browser.*
