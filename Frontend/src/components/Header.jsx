import React from 'react';
import { useNavigate } from 'react-router-dom';
import { RefreshCw, Play, Shield, Server, ArrowLeft, LogOut } from 'lucide-react';
import { getCurrentUser, logout } from '../services/api';

export default function Header({ 
  title = 'Dashboard', 
  subtitle = 'Cluster overview and live resource telemetry', 
  onRefresh, 
  onRunSimulation,
  isRefreshing = false 
}) {
  const navigate = useNavigate();
  const currentUser = getCurrentUser();
  const isAdmin = currentUser?.role === 'ADMIN';

  const handleLogout = () => {
    logout();
    navigate('/login');
  };

  return (
    <header style={{
      height: '68px',
      padding: '0 32px',
      borderBottom: '1px solid var(--border-color)',
      backgroundColor: 'var(--bg-secondary)',
      display: 'flex',
      alignItems: 'center',
      justifyContent: 'space-between',
      position: 'sticky',
      top: 0,
      zIndex: 10
    }}>
      <div>
        <div style={{ display: 'flex', alignItems: 'center', gap: '10px' }}>
          <h1 style={{ fontSize: '18px', fontWeight: 700, color: 'var(--text-primary)' }}>
            {title}
          </h1>
          <span style={{
            fontSize: '11px',
            padding: '2px 8px',
            borderRadius: '12px',
            backgroundColor: 'rgba(99, 102, 241, 0.15)',
            color: '#818cf8',
            border: '1px solid rgba(99, 102, 241, 0.3)',
            fontWeight: 600
          }}>
            cluster-us-east-1
          </span>
        </div>
        <div style={{ fontSize: '12px', color: 'var(--text-muted)' }}>
          {subtitle}
        </div>
      </div>

      <div style={{ display: 'flex', alignItems: 'center', gap: '12px' }}>
        {isAdmin && (
          <button
            onClick={() => navigate('/admin')}
            className="btn btn-secondary"
            style={{ fontSize: '12px', padding: '7px 14px', borderColor: 'rgba(99, 102, 241, 0.4)', color: '#818cf8' }}
          >
            <ArrowLeft size={13} />
            Admin Console
          </button>
        )}

        {onRunSimulation && (
          <button 
            onClick={onRunSimulation}
            className="btn btn-primary"
            style={{ fontSize: '12px', padding: '7px 14px' }}
          >
            <Play size={14} fill="#ffffff" />
            Run Simulation
          </button>
        )}

        {onRefresh && (
          <button 
            onClick={onRefresh}
            className="btn btn-secondary"
            style={{ fontSize: '12px', padding: '7px 14px' }}
            disabled={isRefreshing}
          >
            <RefreshCw size={14} className={isRefreshing ? 'animate-spin' : ''} />
            Refresh
          </button>
        )}

        <div style={{
          height: '24px',
          width: '1px',
          backgroundColor: 'var(--border-color)',
          margin: '0 4px'
        }}></div>

        <div style={{
          display: 'flex',
          alignItems: 'center',
          gap: '10px',
          padding: '4px 8px',
          borderRadius: '8px',
          backgroundColor: 'var(--bg-card)',
          border: '1px solid var(--border-color)'
        }}>
          <div style={{
            width: '28px',
            height: '28px',
            borderRadius: '50%',
            backgroundColor: isAdmin ? '#8b5cf6' : '#10b981',
            color: '#ffffff',
            fontWeight: 700,
            fontSize: '12px',
            display: 'flex',
            alignItems: 'center',
            justifyContent: 'center'
          }}>
            {currentUser?.fullName?.charAt(0) || 'U'}
          </div>
          <div style={{ fontSize: '12px' }}>
            <div style={{ fontWeight: 600, color: 'var(--text-primary)' }}>
              {currentUser?.username || 'user'}
            </div>
            <div style={{ fontSize: '10px', color: 'var(--text-muted)' }}>
              {currentUser?.role === 'ADMIN' ? 'Cluster Manager' : 'Portal User'}
            </div>
          </div>
        </div>

        <button
          onClick={handleLogout}
          className="btn btn-secondary btn-sm"
          style={{ padding: '7px 10px' }}
          title="Logout"
        >
          <LogOut size={13} />
        </button>
      </div>
    </header>
  );
}
