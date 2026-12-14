import React, { useState, useEffect } from 'react';
import { useNavigate } from 'react-router-dom';
import { 
  Server, 
  Cpu, 
  HardDrive, 
  Zap, 
  Send, 
  RefreshCw, 
  LogOut, 
  CheckCircle2, 
  Clock, 
  AlertCircle,
  Layers,
  Check
} from 'lucide-react';
import { getCurrentUser, logout, fetchUserRequests, createVMRequest } from '../services/api';

export default function UserPortal() {
  const navigate = useNavigate();
  const [currentUser, setCurrentUser] = useState(null);
  const [requests, setRequests] = useState([]);
  const [loading, setLoading] = useState(true);
  const [refreshing, setRefreshing] = useState(false);

  // VM Request form
  const [title, setTitle] = useState('');
  const [cpu, setCpu] = useState('4');
  const [ram, setRam] = useState('8');
  const [storage, setStorage] = useState('50');
  const [cache, setCache] = useState('4.0');
  const [submitting, setSubmitting] = useState(false);
  const [message, setMessage] = useState({ text: '', type: '' });

  useEffect(() => {
    const user = getCurrentUser();
    if (!user) {
      navigate('/login');
      return;
    }
    setCurrentUser(user);
    loadRequests(user.id);
  }, [navigate]);

  const loadRequests = async (userId) => {
    setRefreshing(true);
    try {
      const data = await fetchUserRequests(userId);
      setRequests(data);
    } catch (e) {
      console.error(e);
    } finally {
      setRefreshing(false);
      setLoading(false);
    }
  };

  const handleLogout = () => {
    logout();
    navigate('/login');
  };

  const handleSubmit = async (e) => {
    e.preventDefault();
    setMessage({ text: '', type: '' });

    if (!title.trim()) {
      setMessage({ text: 'Request title is required.', type: 'error' });
      return;
    }

    setSubmitting(true);
    try {
      await createVMRequest({
        userId: currentUser?.id,
        username: currentUser?.username,
        requestTitle: title.trim(),
        cpuCores: parseFloat(cpu) || 4,
        ramGb: parseFloat(ram) || 8,
        storageGb: parseFloat(storage) || 50,
        cacheMb: parseFloat(cache) || 4.0
      });

      setMessage({ text: 'Request submitted successfully! It is now pending administrator review.', type: 'success' });
      setTitle('');
      setCpu('4');
      setRam('8');
      setStorage('50');
      setCache('4.0');
      await loadRequests(currentUser?.id);
    } catch (err) {
      setMessage({ text: err.message || 'Error submitting request.', type: 'error' });
    } finally {
      setSubmitting(false);
    }
  };

  const approvedCount = requests.filter(r => (r.status || '').toUpperCase() === 'APPROVED').length;
  const pendingCount = requests.filter(r => (r.status || '').toUpperCase() === 'PENDING').length;

  if (loading) {
    return (
      <div style={{ display: 'flex', alignItems: 'center', justifyContent: 'center', height: '100vh', backgroundColor: 'var(--bg-primary)' }}>
        <div style={{ color: 'var(--text-muted)', fontSize: '14px' }}>Loading portal...</div>
      </div>
    );
  }

  return (
    <div style={{
      minHeight: '100vh',
      backgroundColor: 'var(--bg-primary)',
      display: 'flex',
      flexDirection: 'column'
    }}>
      {/* Top Header Bar matching VMPortalApp */}
      <header style={{
        height: '68px',
        padding: '0 32px',
        backgroundColor: 'var(--bg-secondary)',
        borderBottom: '1px solid var(--border-color)',
        display: 'flex',
        alignItems: 'center',
        justifyContent: 'space-between',
        position: 'sticky',
        top: 0,
        zIndex: 10
      }}>
        <div style={{ display: 'flex', alignItems: 'center', gap: '12px' }}>
          <div style={{
            width: '36px',
            height: '36px',
            borderRadius: '10px',
            background: 'linear-gradient(135deg, #6366f1 0%, #a855f7 100%)',
            display: 'flex',
            alignItems: 'center',
            justifyContent: 'center',
            boxShadow: '0 4px 12px rgba(99, 102, 241, 0.4)'
          }}>
            <Layers size={18} color="#ffffff" />
          </div>
          <div>
            <div style={{ fontSize: '16px', fontWeight: 700, color: 'var(--text-primary)' }}>
              Intelligent VM Placement Portal
            </div>
            <div style={{ fontSize: '11px', color: 'var(--text-muted)' }}>
              User Workload Request Console
            </div>
          </div>
        </div>

        <div style={{ display: 'flex', alignItems: 'center', gap: '14px' }}>
          <div style={{
            display: 'flex',
            alignItems: 'center',
            gap: '8px',
            padding: '4px 10px',
            borderRadius: '8px',
            backgroundColor: 'var(--bg-card)',
            border: '1px solid var(--border-color)'
          }}>
            <div style={{
              width: '26px',
              height: '26px',
              borderRadius: '50%',
              backgroundColor: '#10b981',
              color: '#ffffff',
              fontWeight: 700,
              fontSize: '11px',
              display: 'flex',
              alignItems: 'center',
              justifyContent: 'center'
            }}>
              {currentUser?.fullName?.charAt(0) || 'U'}
            </div>
            <div style={{ fontSize: '12px' }}>
              <span style={{ fontWeight: 600, color: 'var(--text-primary)' }}>{currentUser?.fullName}</span>
              <span style={{ color: 'var(--text-muted)', marginLeft: '6px', fontSize: '10px' }}>({currentUser?.username})</span>
            </div>
          </div>

          <button
            onClick={handleLogout}
            className="btn btn-secondary btn-sm"
            style={{ display: 'flex', alignItems: 'center', gap: '6px' }}
          >
            <LogOut size={13} />
            Logout
          </button>
        </div>
      </header>

      {/* Main Body */}
      <div style={{ padding: '24px 32px', flex: 1, display: 'flex', flexDirection: 'column', gap: '20px' }}>
        {/* Welcome Stat Banner */}
        <div className="card" style={{
          display: 'flex',
          alignItems: 'center',
          justifyContent: 'space-between',
          flexWrap: 'wrap',
          gap: '12px',
          background: 'linear-gradient(135deg, #131d31 0%, #17243d 100%)',
          border: '1px solid #2d3b55'
        }}>
          <div>
            <div style={{ fontSize: '20px', fontWeight: 800, color: 'var(--text-primary)' }}>
              Welcome back, {currentUser?.fullName}
            </div>
            <div style={{ fontSize: '13px', color: 'var(--text-secondary)', marginTop: '2px' }}>
              Requests: <strong style={{ color: '#818cf8' }}>{requests.length}</strong> · 
              Approved: <strong style={{ color: '#34d399' }}>{approvedCount}</strong> · 
              Pending: <strong style={{ color: '#fbbf24' }}>{pendingCount}</strong>
            </div>
          </div>

          <div style={{ display: 'flex', gap: '8px' }}>
            <span className="badge badge-emerald">Live Account</span>
            <span className="badge badge-indigo">Auto-Allocation Ready</span>
          </div>
        </div>

        {/* Two-Column Form & Table Layout matching Swing UI */}
        <div style={{
          display: 'grid',
          gridTemplateColumns: 'minmax(320px, 380px) 1fr',
          gap: '20px',
          alignItems: 'start'
        }}>
          {/* Left: Request a New VM Card */}
          <div className="card" style={{ padding: '24px' }}>
            <div style={{ marginBottom: '16px' }}>
              <div style={{ fontSize: '17px', fontWeight: 700, color: 'var(--text-primary)' }}>
                Request a New VM
              </div>
              <div style={{ fontSize: '12px', color: 'var(--text-muted)', marginTop: '2px' }}>
                Enter the resource requirements you need and submit.
              </div>
            </div>

            {message.text && (
              <div style={{
                display: 'flex',
                alignItems: 'center',
                gap: '8px',
                padding: '10px 12px',
                borderRadius: '8px',
                backgroundColor: message.type === 'success' ? 'rgba(16, 185, 129, 0.15)' : 'rgba(244, 63, 94, 0.15)',
                border: message.type === 'success' ? '1px solid rgba(16, 185, 129, 0.3)' : '1px solid rgba(244, 63, 94, 0.3)',
                color: message.type === 'success' ? '#34d399' : '#fb7185',
                fontSize: '12px',
                marginBottom: '16px'
              }}>
                {message.type === 'success' ? <CheckCircle2 size={15} /> : <AlertCircle size={15} />}
                <span>{message.text}</span>
              </div>
            )}

            <form onSubmit={handleSubmit} style={{ display: 'flex', flexDirection: 'column', gap: '14px' }}>
              <div>
                <label style={{ display: 'block', fontSize: '12px', fontWeight: 600, color: 'var(--text-secondary)', marginBottom: '4px' }}>
                  Workload / Title
                </label>
                <input
                  type="text"
                  placeholder="e.g. Microservices Backend"
                  value={title}
                  onChange={(e) => setTitle(e.target.value)}
                  style={{
                    width: '100%',
                    padding: '8px 12px',
                    borderRadius: '8px',
                    backgroundColor: 'var(--bg-secondary)',
                    border: '1px solid var(--border-color)',
                    color: 'var(--text-primary)',
                    fontSize: '13px',
                    outline: 'none'
                  }}
                />
              </div>

              <div style={{ display: 'grid', gridTemplateColumns: '1fr 1fr', gap: '12px' }}>
                <div>
                  <label style={{ display: 'block', fontSize: '12px', fontWeight: 600, color: 'var(--text-secondary)', marginBottom: '4px' }}>
                    CPU Cores
                  </label>
                  <input
                    type="number"
                    min="1"
                    max="64"
                    value={cpu}
                    onChange={(e) => setCpu(e.target.value)}
                    style={{
                      width: '100%',
                      padding: '8px 12px',
                      borderRadius: '8px',
                      backgroundColor: 'var(--bg-secondary)',
                      border: '1px solid var(--border-color)',
                      color: 'var(--text-primary)',
                      fontSize: '13px',
                      outline: 'none'
                    }}
                  />
                </div>

                <div>
                  <label style={{ display: 'block', fontSize: '12px', fontWeight: 600, color: 'var(--text-secondary)', marginBottom: '4px' }}>
                    RAM (GB)
                  </label>
                  <input
                    type="number"
                    min="1"
                    max="256"
                    value={ram}
                    onChange={(e) => setRam(e.target.value)}
                    style={{
                      width: '100%',
                      padding: '8px 12px',
                      borderRadius: '8px',
                      backgroundColor: 'var(--bg-secondary)',
                      border: '1px solid var(--border-color)',
                      color: 'var(--text-primary)',
                      fontSize: '13px',
                      outline: 'none'
                    }}
                  />
                </div>
              </div>

              <div style={{ display: 'grid', gridTemplateColumns: '1fr 1fr', gap: '12px' }}>
                <div>
                  <label style={{ display: 'block', fontSize: '12px', fontWeight: 600, color: 'var(--text-secondary)', marginBottom: '4px' }}>
                    Storage (GB)
                  </label>
                  <input
                    type="number"
                    min="1"
                    max="5000"
                    value={storage}
                    onChange={(e) => setStorage(e.target.value)}
                    style={{
                      width: '100%',
                      padding: '8px 12px',
                      borderRadius: '8px',
                      backgroundColor: 'var(--bg-secondary)',
                      border: '1px solid var(--border-color)',
                      color: 'var(--text-primary)',
                      fontSize: '13px',
                      outline: 'none'
                    }}
                  />
                </div>

                <div>
                  <label style={{ display: 'block', fontSize: '12px', fontWeight: 600, color: 'var(--text-secondary)', marginBottom: '4px' }}>
                    Cache (MB)
                  </label>
                  <input
                    type="number"
                    step="0.1"
                    min="0.1"
                    max="100"
                    value={cache}
                    onChange={(e) => setCache(e.target.value)}
                    style={{
                      width: '100%',
                      padding: '8px 12px',
                      borderRadius: '8px',
                      backgroundColor: 'var(--bg-secondary)',
                      border: '1px solid var(--border-color)',
                      color: 'var(--text-primary)',
                      fontSize: '13px',
                      outline: 'none'
                    }}
                  />
                </div>
              </div>

              <button
                type="submit"
                disabled={submitting}
                className="btn btn-primary"
                style={{
                  width: '100%',
                  padding: '10px',
                  fontWeight: 600,
                  marginTop: '8px'
                }}
              >
                <Send size={15} />
                {submitting ? 'Submitting...' : 'Submit Request'}
              </button>
            </form>
          </div>

          {/* Right: My Requests Table */}
          <div className="card" style={{ padding: '24px' }}>
            <div style={{ display: 'flex', alignItems: 'center', justifyContent: 'space-between', marginBottom: '16px' }}>
              <div>
                <div style={{ fontSize: '17px', fontWeight: 700, color: 'var(--text-primary)' }}>
                  My Requests
                </div>
                <div style={{ fontSize: '12px', color: 'var(--text-muted)' }}>
                  Live tracking of VM approvals and placement host allocations
                </div>
              </div>

              <button
                onClick={() => loadRequests(currentUser?.id)}
                disabled={refreshing}
                className="btn btn-secondary btn-sm"
              >
                <RefreshCw size={13} className={refreshing ? 'animate-spin' : ''} />
                Refresh
              </button>
            </div>

            <div className="table-container">
              <table className="data-table">
                <thead>
                  <tr>
                    <th>ID</th>
                    <th>Title</th>
                    <th>CPU</th>
                    <th>RAM</th>
                    <th>Storage</th>
                    <th>Cache</th>
                    <th>Status</th>
                    <th>Host</th>
                    <th>VM Instance</th>
                  </tr>
                </thead>
                <tbody>
                  {requests.length === 0 ? (
                    <tr>
                      <td colSpan="9" style={{ textAlign: 'center', padding: '24px', color: 'var(--text-muted)' }}>
                        You have not submitted any VM requests yet. Use the form on the left to submit one.
                      </td>
                    </tr>
                  ) : (
                    requests.map((r) => {
                      const status = (r.status || '').toUpperCase();
                      const badgeClass = status === 'APPROVED' ? 'badge-emerald' : (status === 'PENDING' ? 'badge-amber' : 'badge-rose');
                      return (
                        <tr key={r.requestId}>
                          <td style={{ fontFamily: 'var(--font-mono)', fontWeight: 600, color: '#818cf8' }}>
                            #{r.requestId}
                          </td>
                          <td style={{ fontWeight: 600, color: 'var(--text-primary)' }}>
                            {r.requestTitle}
                          </td>
                          <td>{r.cpuCores} cores</td>
                          <td>{r.ramGb} GB</td>
                          <td>{r.storageGb} GB</td>
                          <td>{r.cacheMb} MB</td>
                          <td>
                            <span className={`badge ${badgeClass}`}>
                              {status}
                            </span>
                          </td>
                          <td style={{ color: r.assignedHostName && r.assignedHostName !== 'Not assigned' ? '#22d3ee' : 'var(--text-muted)' }}>
                            {r.assignedHostName || 'Not assigned'}
                          </td>
                          <td style={{ color: r.assignedVmName && r.assignedVmName !== 'Not allocated' ? '#34d399' : 'var(--text-muted)' }}>
                            {r.assignedVmName || 'Not allocated'}
                          </td>
                        </tr>
                      );
                    })
                  )}
                </tbody>
              </table>
            </div>
          </div>
        </div>
      </div>
    </div>
  );
}
