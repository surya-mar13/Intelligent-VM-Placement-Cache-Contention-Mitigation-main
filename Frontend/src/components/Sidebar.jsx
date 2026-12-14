import React from 'react';
import { NavLink, useNavigate } from 'react-router-dom';
import { 
  LayoutDashboard, 
  Server, 
  Cpu, 
  BarChart3, 
  Layers, 
  ShieldCheck, 
  RefreshCw,
  Activity,
  Zap,
  ArrowLeft,
  LogOut,
  User
} from 'lucide-react';
import { getCurrentUser, logout } from '../services/api';

export default function Sidebar({ systemHealth = '99.97%', activeAlgorithm = 'Adaptive ABC' }) {
  const navigate = useNavigate();
  const currentUser = getCurrentUser();
  const isAdmin = currentUser?.role === 'ADMIN';

  const navItems = [
    { to: '/dashboard', label: 'Dashboard', icon: LayoutDashboard },
    { to: '/placement', label: 'VM Placement', icon: Server },
    { to: '/contention', label: 'Cache & Migration', icon: Zap },
    { to: '/results', label: 'Simulation Results', icon: BarChart3 },
  ];

  const handleLogout = () => {
    logout();
    navigate('/login');
  };

  return (
    <aside style={{
      width: '260px',
      backgroundColor: 'var(--bg-secondary)',
      borderRight: '1px solid var(--border-color)',
      display: 'flex',
      flexDirection: 'column',
      height: '100vh',
      position: 'sticky',
      top: 0,
      flexShrink: 0
    }}>
      {/* Brand Header */}
      <div style={{
        padding: '20px',
        borderBottom: '1px solid var(--border-color)',
        display: 'flex',
        alignItems: 'center',
        gap: '12px'
      }}>
        <div style={{
          width: '38px',
          height: '38px',
          borderRadius: '10px',
          background: 'linear-gradient(135deg, #6366f1 0%, #a855f7 100%)',
          display: 'flex',
          alignItems: 'center',
          justifyContent: 'center',
          boxShadow: '0 4px 12px rgba(99, 102, 241, 0.4)'
        }}>
          <Layers size={20} color="#ffffff" />
        </div>
        <div>
          <div style={{ fontWeight: 700, fontSize: '15px', letterSpacing: '-0.3px', color: '#f8fafc' }}>
            Nexus<span style={{ color: '#818cf8' }}>VM</span> Placement
          </div>
          <div style={{ fontSize: '11px', color: 'var(--text-muted)' }}>
            CloudSim Plus 8.5.0
          </div>
        </div>
      </div>

      {/* Return to Admin Console / User Portal Banner */}
      <div style={{ padding: '12px 14px 4px' }}>
        {isAdmin ? (
          <button
            onClick={() => navigate('/admin')}
            style={{
              width: '100%',
              display: 'flex',
              alignItems: 'center',
              gap: '8px',
              padding: '9px 12px',
              borderRadius: '8px',
              backgroundColor: 'rgba(99, 102, 241, 0.15)',
              border: '1px solid rgba(99, 102, 241, 0.3)',
              color: '#818cf8',
              fontSize: '12px',
              fontWeight: 700,
              cursor: 'pointer',
              transition: 'all 0.2s'
            }}
          >
            <ArrowLeft size={14} />
            <span>← Admin Console</span>
          </button>
        ) : (
          <button
            onClick={() => navigate('/user')}
            style={{
              width: '100%',
              display: 'flex',
              alignItems: 'center',
              gap: '8px',
              padding: '9px 12px',
              borderRadius: '8px',
              backgroundColor: 'rgba(16, 185, 129, 0.15)',
              border: '1px solid rgba(16, 185, 129, 0.3)',
              color: '#34d399',
              fontSize: '12px',
              fontWeight: 700,
              cursor: 'pointer',
              transition: 'all 0.2s'
            }}
          >
            <ArrowLeft size={14} />
            <span>← User Portal</span>
          </button>
        )}
      </div>

      {/* Navigation Links */}
      <div style={{ padding: '16px 14px', flex: 1, display: 'flex', flexDirection: 'column', gap: '6px' }}>
        <div style={{ 
          fontSize: '11px', 
          fontWeight: 600, 
          color: 'var(--text-muted)', 
          textTransform: 'uppercase', 
          letterSpacing: '0.8px',
          padding: '0 10px 8px'
        }}>
          Simulation Modules
        </div>

        {navItems.map((item) => {
          const Icon = item.icon;
          return (
            <NavLink
              key={item.to}
              to={item.to}
              style={({ isActive }) => ({
                display: 'flex',
                alignItems: 'center',
                gap: '12px',
                padding: '10px 14px',
                borderRadius: '8px',
                textDecoration: 'none',
                fontSize: '13px',
                fontWeight: isActive ? 600 : 500,
                color: isActive ? '#ffffff' : 'var(--text-secondary)',
                backgroundColor: isActive ? 'var(--bg-card)' : 'transparent',
                border: isActive ? '1px solid var(--border-subtle)' : '1px solid transparent',
                boxShadow: isActive ? 'var(--shadow-sm)' : 'none',
                transition: 'all 0.15s ease'
              })}
            >
              {({ isActive }) => (
                <>
                  <Icon size={18} color={isActive ? '#818cf8' : 'var(--text-muted)'} />
                  <span>{item.label}</span>
                  {item.to === '/contention' && (
                    <span style={{
                      marginLeft: 'auto',
                      fontSize: '10px',
                      padding: '2px 6px',
                      borderRadius: '4px',
                      backgroundColor: 'rgba(244, 63, 94, 0.2)',
                      color: '#fb7185',
                      fontWeight: 700
                    }}>
                      L3
                    </span>
                  )}
                </>
              )}
            </NavLink>
          );
        })}

        <div style={{ 
          marginTop: '20px',
          fontSize: '11px', 
          fontWeight: 600, 
          color: 'var(--text-muted)', 
          textTransform: 'uppercase', 
          letterSpacing: '0.8px',
          padding: '0 10px 8px'
        }}>
          Active Optimizer
        </div>

        <div style={{
          backgroundColor: 'var(--bg-card)',
          borderRadius: '8px',
          padding: '12px 14px',
          border: '1px solid var(--border-color)',
          fontSize: '12px'
        }}>
          <div style={{ color: 'var(--text-muted)', fontSize: '11px', marginBottom: '4px' }}>Placement Heuristic</div>
          <div style={{ fontWeight: 600, color: '#818cf8', display: 'flex', alignItems: 'center', gap: '6px' }}>
            <Activity size={14} color="#818cf8" />
            {activeAlgorithm}
          </div>
        </div>
      </div>

      {/* User Footer & Logout */}
      <div style={{
        padding: '14px 18px',
        borderTop: '1px solid var(--border-color)',
        backgroundColor: 'rgba(15, 23, 42, 0.6)'
      }}>
        <div style={{ display: 'flex', alignItems: 'center', justifyContent: 'space-between', marginBottom: '8px' }}>
          <div style={{ display: 'flex', alignItems: 'center', gap: '8px' }}>
            <div style={{
              width: '24px',
              height: '24px',
              borderRadius: '50%',
              backgroundColor: isAdmin ? '#8b5cf6' : '#10b981',
              color: '#ffffff',
              fontWeight: 700,
              fontSize: '11px',
              display: 'flex',
              alignItems: 'center',
              justifyContent: 'center'
            }}>
              {currentUser?.fullName?.charAt(0) || 'U'}
            </div>
            <div>
              <div style={{ fontSize: '12px', fontWeight: 600, color: 'var(--text-primary)' }}>
                {currentUser?.fullName || 'User'}
              </div>
              <div style={{ fontSize: '10px', color: 'var(--text-muted)' }}>
                {currentUser?.role || 'Guest'}
              </div>
            </div>
          </div>

          <button
            onClick={handleLogout}
            style={{
              background: 'none',
              border: 'none',
              color: 'var(--text-muted)',
              cursor: 'pointer',
              padding: '4px'
            }}
            title="Logout"
          >
            <LogOut size={14} />
          </button>
        </div>

        <div style={{ display: 'flex', alignItems: 'center', justifyContent: 'space-between', fontSize: '11px' }}>
          <span style={{ color: 'var(--text-muted)' }}>Health:</span>
          <span style={{ fontWeight: 700, color: '#34d399' }}>{systemHealth}</span>
        </div>
      </div>
    </aside>
  );
}
