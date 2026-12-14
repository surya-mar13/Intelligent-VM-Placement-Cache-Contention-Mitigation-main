import React from 'react';
import { BrowserRouter, Routes, Route, Navigate, useLocation, Outlet } from 'react-router-dom';
import Sidebar from './components/Sidebar';
import Header from './components/Header';
import Dashboard from './pages/Dashboard';
import VMPlacement from './pages/VMPlacement';
import CacheContention from './pages/CacheContention';
import SimulationResults from './pages/SimulationResults';
import Login from './pages/Login';
import UserPortal from './pages/UserPortal';
import AdminConsole from './pages/AdminConsole';
import { getCurrentUser } from './services/api';

// Protected Simulation Layout Shell (includes Sidebar, Header, and Outlet)
function SimulationLayout() {
  const location = useLocation();
  const currentUser = getCurrentUser();

  if (!currentUser) {
    return <Navigate to="/login" replace />;
  }

  const getHeaderInfo = () => {
    switch (location.pathname) {
      case '/placement':
        return {
          title: 'VM Placement Topology',
          subtitle: 'Physical host rack topology, allocated workloads, and heuristic policy selection'
        };
      case '/contention':
        return {
          title: 'Cache Contention & Live Migration',
          subtitle: 'Real-time L3 cache pressure detection, affected instances, and autonomous migration console'
        };
      case '/results':
        return {
          title: 'Simulation Results & Benchmarks',
          subtitle: 'Quantitative algorithm comparisons (Adaptive ABC vs Best Fit vs First Fit), selectable tables, and CSV export'
        };
      case '/dashboard':
      default:
        return {
          title: 'Cluster Overview & Dashboard',
          subtitle: 'Live CloudSim telemetry, summary KPIs, and resource distribution breakdown'
        };
    }
  };

  const headerInfo = getHeaderInfo();

  return (
    <div className="app-container">
      <Sidebar />
      <div className="main-content">
        <Header 
          title={headerInfo.title} 
          subtitle={headerInfo.subtitle} 
        />
        <main className="page-wrapper">
          <Outlet />
        </main>
      </div>
    </div>
  );
}

// Root Dispatcher based on Login Role
function RootRedirect() {
  const currentUser = getCurrentUser();
  if (!currentUser) {
    return <Navigate to="/login" replace />;
  }
  if (currentUser.role === 'ADMIN') {
    return <Navigate to="/admin" replace />;
  }
  return <Navigate to="/user" replace />;
}

export default function App() {
  return (
    <BrowserRouter>
      <Routes>
        {/* Authentication */}
        <Route path="/login" element={<Login />} />

        {/* User Portal (Request a new VM & My Requests) */}
        <Route path="/user" element={<UserPortal />} />

        {/* Administrator Console (Pending Requests, All User Requests, Terminate, Approve, View Dashboard) */}
        <Route path="/admin" element={<AdminConsole />} />

        {/* Simulation & Placement Dashboard Pages */}
        <Route element={<SimulationLayout />}>
          <Route path="/dashboard" element={<Dashboard />} />
          <Route path="/placement" element={<VMPlacement />} />
          <Route path="/contention" element={<CacheContention />} />
          <Route path="/results" element={<SimulationResults />} />
        </Route>

        {/* Default Landing & Fallbacks */}
        <Route path="/" element={<RootRedirect />} />
        <Route path="*" element={<Navigate to="/" replace />} />
      </Routes>
    </BrowserRouter>
  );
}
