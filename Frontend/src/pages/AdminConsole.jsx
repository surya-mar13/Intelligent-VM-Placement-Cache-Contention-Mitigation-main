import React, { useState, useEffect } from 'react';
import { useNavigate } from 'react-router-dom';
import { 
  ShieldCheck, 
  LayoutDashboard, 
  LogOut, 
  RefreshCw, 
  CheckCircle2, 
  Trash2, 
  PowerOff, 
  Clock, 
  Layers,
  AlertTriangle,
  Server,
  X,
  Check
} from 'lucide-react';
import { 
  getCurrentUser, 
  logout, 
  fetchPendingRequests, 
  fetchAllRequests, 
  fetchAdminStats, 
  approveRequest, 
  terminateRequest, 
  deleteRequest 
} from '../services/api';

export default function AdminConsole() {
  const navigate = useNavigate();
  const [currentUser, setCurrentUser] = useState(null);
  const [activeTab, setActiveTab] = useState('pending'); // 'pending' | 'all'

  const [pendingRequests, setPendingRequests] = useState([]);
  const [allRequests, setAllRequests] = useState([]);
  const [stats, setStats] = useState({ pending: 0, approved: 0, totalUsers: 0 });

  const [selectedPendingId, setSelectedPendingId] = useState(null);
  const [selectedAllId, setSelectedAllId] = useState(null);

  const [loading, setLoading] = useState(true);
  const [refreshing, setRefreshing] = useState(false);
  const [actionMessage, setActionMessage] = useState(null);

  // Approval modal state
  const [showApproveModal, setShowApproveModal] = useState(false);
  const [approvalNote, setApprovalNote] = useState('Approved with optimal host placement.');

  useEffect(() => {
    const user = getCurrentUser();
    if (!user) {
      navigate('/login');
      return;
    }
    if (user.role !== 'ADMIN') {
      navigate('/user');
      return;
    }
    setCurrentUser(user);
    loadAllData();
  }, [navigate]);

  const loadAllData = async () => {
    setRefreshing(true);
    try {
      const [pending, all, st] = await Promise.all([
        fetchPendingRequests(),
        fetchAllRequests(),
        fetchAdminStats()
      ]);
      setPendingRequests(pending);
      setAllRequests(all);
      setStats(st);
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

  const handleOpenApproveModal = () => {
    if (!selectedPendingId) {
      alert('Please select a pending request first.');
      return;
    }
    setApprovalNote('Approved via Administrator Console.');
    setShowApproveModal(true);
  };

  const handleConfirmApproval = async () => {
    if (!selectedPendingId) return;
    try {
      await approveRequest(selectedPendingId, approvalNote);
      setActionMessage({ text: `Request #${selectedPendingId} has been successfully approved and allocated!`, type: 'success' });
      setShowApproveModal(false);
      setSelectedPendingId(null);
      await loadAllData();
    } catch (err) {
      alert(err.message || 'Approval failed.');
    }
  };

  const handleTerminateSelected = async () => {
    if (!selectedAllId) {
      alert('Select a request in the All User Request Details table first.');
      return;
    }

    const targetReq = allRequests.find(r => r.requestId === selectedAllId);
    if (!targetReq || (targetReq.status || '').toUpperCase() !== 'APPROVED') {
      alert('Only an approved running VM request can be terminated.');
      return;
    }

    if (!window.confirm(`Terminate the VM for request #${selectedAllId}? Its host resources will be released.`)) {
      return;
    }

    try {
      await terminateRequest(selectedAllId);
      setActionMessage({ text: `VM for request #${selectedAllId} terminated and resources freed.`, type: 'success' });
      setSelectedAllId(null);
      await loadAllData();
    } catch (err) {
      alert(err.message || 'Termination failed.');
    }
  };

  const handleDeleteSelected = async () => {
    if (!selectedAllId) {
      alert('Select a request in the All User Request Details table first.');
      return;
    }

    if (!window.confirm(`Permanently delete request #${selectedAllId}? This cannot be undone.`)) {
      return;
    }

    try {
      await deleteRequest(selectedAllId);
      setActionMessage({ text: `Request #${selectedAllId} deleted successfully.`, type: 'success' });
      setSelectedAllId(null);
      await loadAllData();
    } catch (err) {
      alert(err.message || 'Delete failed.');
    }
  };

  if (loading) {
    return (
      <div style={{ display: 'flex', alignItems: 'center', justifyContent: 'center', height: '100vh', backgroundColor: 'var(--bg-primary)' }}>
        <div style={{ color: 'var(--text-muted)', fontSize: '14px' }}>Loading administrator console...</div>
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
              Administrator Management & Approval Console
            </div>
          </div>
        </div>

        {/* Top Right Action Buttons: View Dashboard & Logout */}
        <div style={{ display: 'flex', alignItems: 'center', gap: '12px' }}>
          {/* VIEW DASHBOARD BUTTON */}
          <button
            onClick={() => navigate('/dashboard')}
            className="btn btn-primary"
            style={{
              padding: '8px 16px',
              fontSize: '13px',
              fontWeight: 700,
              boxShadow: '0 4px 14px rgba(99, 102, 241, 0.4)'
            }}
            title="Open placement telemetry, host topology, contention charts, and benchmarks"
          >
            <LayoutDashboard size={15} />
            View Dashboard
          </button>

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
              backgroundColor: '#8b5cf6',
              color: '#ffffff',
              fontWeight: 700,
              fontSize: '11px',
              display: 'flex',
              alignItems: 'center',
              justifyContent: 'center'
            }}>
              A
            </div>
            <div style={{ fontSize: '12px' }}>
              <span style={{ fontWeight: 600, color: 'var(--text-primary)' }}>admin</span>
              <span style={{ color: '#818cf8', marginLeft: '6px', fontSize: '11px', fontWeight: 600 }}>Administrator</span>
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
        {/* Administrator Console Banner matching Swing UI */}
        <div className="card" style={{
          display: 'flex',
          alignItems: 'center',
          justifyContent: 'space-between',
          flexWrap: 'wrap',
          gap: '14px',
          background: 'linear-gradient(135deg, #131d31 0%, #17243d 100%)',
          border: '1px solid #2d3b55'
        }}>
          <div>
            <div style={{ fontSize: '22px', fontWeight: 800, color: 'var(--text-primary)' }}>
              Administrator console
            </div>
            <div style={{ fontSize: '13px', color: 'var(--text-secondary)', marginTop: '2px' }}>
              Pending: <strong style={{ color: '#fbbf24' }}>{stats.pending}</strong> · 
              Approved: <strong style={{ color: '#34d399' }}>{stats.approved}</strong> · 
              Total users: <strong style={{ color: '#818cf8' }}>{stats.totalUsers}</strong>
            </div>
          </div>

          <div style={{ display: 'flex', alignItems: 'center', gap: '10px' }}>
            <button
              onClick={() => navigate('/dashboard')}
              className="btn btn-secondary"
              style={{ fontSize: '12px', padding: '7px 14px' }}
            >
              <Server size={14} color="#818cf8" />
              Placement Topology
            </button>
            <button
              onClick={loadAllData}
              disabled={refreshing}
              className="btn btn-secondary"
              style={{ fontSize: '12px', padding: '7px 14px' }}
            >
              <RefreshCw size={14} className={refreshing ? 'animate-spin' : ''} />
              Refresh
            </button>
          </div>
        </div>

        {/* Action alert */}
        {actionMessage && (
          <div style={{
            display: 'flex',
            alignItems: 'center',
            justifyContent: 'space-between',
            padding: '12px 16px',
            borderRadius: '8px',
            backgroundColor: 'rgba(16, 185, 129, 0.15)',
            border: '1px solid rgba(16, 185, 129, 0.3)',
            color: '#34d399',
            fontSize: '13px'
          }}>
            <div style={{ display: 'flex', alignItems: 'center', gap: '10px' }}>
              <CheckCircle2 size={16} />
              <span>{actionMessage.text}</span>
            </div>
            <button 
              onClick={() => setActionMessage(null)} 
              style={{ background: 'none', border: 'none', color: '#34d399', cursor: 'pointer' }}
            >
              <X size={14} />
            </button>
          </div>
        )}

        {/* Main Tabbed Console Card matching Swing JTabbedPane */}
        <div className="card" style={{ padding: '24px' }}>
          {/* Tab Headers */}
          <div style={{
            display: 'flex',
            gap: '8px',
            borderBottom: '1px solid var(--border-color)',
            paddingBottom: '14px',
            marginBottom: '20px'
          }}>
            <button
              type="button"
              onClick={() => setActiveTab('pending')}
              style={{
                padding: '8px 18px',
                borderRadius: '8px',
                fontSize: '13px',
                fontWeight: 700,
                cursor: 'pointer',
                border: 'none',
                backgroundColor: activeTab === 'pending' ? 'var(--accent-primary)' : 'var(--bg-secondary)',
                color: activeTab === 'pending' ? '#ffffff' : 'var(--text-secondary)',
                display: 'flex',
                alignItems: 'center',
                gap: '8px'
              }}
            >
              Pending Requests
              {pendingRequests.length > 0 && (
                <span style={{
                  padding: '1px 6px',
                  borderRadius: '10px',
                  backgroundColor: activeTab === 'pending' ? 'rgba(255,255,255,0.25)' : 'rgba(245, 158, 11, 0.2)',
                  color: activeTab === 'pending' ? '#ffffff' : '#fbbf24',
                  fontSize: '11px',
                  fontWeight: 800
                }}>
                  {pendingRequests.length}
                </span>
              )}
            </button>

            <button
              type="button"
              onClick={() => setActiveTab('all')}
              style={{
                padding: '8px 18px',
                borderRadius: '8px',
                fontSize: '13px',
                fontWeight: 700,
                cursor: 'pointer',
                border: 'none',
                backgroundColor: activeTab === 'all' ? 'var(--accent-primary)' : 'var(--bg-secondary)',
                color: activeTab === 'all' ? '#ffffff' : 'var(--text-secondary)',
                display: 'flex',
                alignItems: 'center',
                gap: '8px'
              }}
            >
              All User Request Details
              <span style={{
                padding: '1px 6px',
                borderRadius: '10px',
                backgroundColor: activeTab === 'all' ? 'rgba(255,255,255,0.25)' : 'rgba(99, 102, 241, 0.2)',
                color: activeTab === 'all' ? '#ffffff' : '#818cf8',
                fontSize: '11px',
                fontWeight: 800
              }}>
                {allRequests.length}
              </span>
            </button>
          </div>

          {/* TAB 1: PENDING REQUESTS PANEL */}
          {activeTab === 'pending' ? (
            <div>
              <div style={{ display: 'flex', alignItems: 'center', justifyContent: 'space-between', marginBottom: '16px' }}>
                <div>
                  <div style={{ fontSize: '16px', fontWeight: 700, color: 'var(--text-primary)' }}>
                    Pending requests awaiting approval
                  </div>
                  <div style={{ fontSize: '12px', color: 'var(--text-muted)' }}>
                    Select a request row and click Approve Selected to place the VM onto physical hosts.
                  </div>
                </div>

                <div style={{ display: 'flex', gap: '8px' }}>
                  <button
                    onClick={loadAllData}
                    disabled={refreshing}
                    className="btn btn-secondary btn-sm"
                  >
                    <RefreshCw size={13} className={refreshing ? 'animate-spin' : ''} />
                    Refresh
                  </button>
                  <button
                    onClick={handleOpenApproveModal}
                    disabled={!selectedPendingId}
                    className="btn btn-primary btn-sm"
                    style={{
                      opacity: selectedPendingId ? 1 : 0.5,
                      cursor: selectedPendingId ? 'pointer' : 'not-allowed'
                    }}
                  >
                    <CheckCircle2 size={14} />
                    Approve Selected
                  </button>
                </div>
              </div>

              <div className="table-container">
                <table className="data-table">
                  <thead>
                    <tr>
                      <th style={{ width: '40px', textAlign: 'center' }}>Select</th>
                      <th>ID</th>
                      <th>User</th>
                      <th>Title</th>
                      <th>CPU</th>
                      <th>RAM</th>
                      <th>Storage</th>
                      <th>Cache</th>
                      <th>Status</th>
                    </tr>
                  </thead>
                  <tbody>
                    {pendingRequests.length === 0 ? (
                      <tr>
                        <td colSpan="9" style={{ textAlign: 'center', padding: '24px', color: 'var(--text-muted)' }}>
                          No pending requests awaiting approval. All requests have been processed.
                        </td>
                      </tr>
                    ) : (
                      pendingRequests.map((r) => {
                        const isSelected = selectedPendingId === r.requestId;
                        return (
                          <tr 
                            key={r.requestId}
                            onClick={() => setSelectedPendingId(r.requestId)}
                            style={{
                              backgroundColor: isSelected ? 'rgba(99, 102, 241, 0.15)' : 'transparent',
                              cursor: 'pointer'
                            }}
                          >
                            <td style={{ textAlign: 'center' }}>
                              <input
                                type="radio"
                                name="selectedPending"
                                checked={isSelected}
                                onChange={() => setSelectedPendingId(r.requestId)}
                              />
                            </td>
                            <td style={{ fontFamily: 'var(--font-mono)', fontWeight: 600, color: '#818cf8' }}>
                              #{r.requestId}
                            </td>
                            <td style={{ fontWeight: 600, color: 'var(--text-primary)' }}>
                              {r.username}
                            </td>
                            <td style={{ fontWeight: 600 }}>
                              {r.requestTitle}
                            </td>
                            <td>{r.cpuCores} cores</td>
                            <td>{r.ramGb} GB</td>
                            <td>{r.storageGb} GB</td>
                            <td>{r.cacheMb} MB</td>
                            <td>
                              <span className="badge badge-amber">
                                PENDING
                              </span>
                            </td>
                          </tr>
                        );
                      })
                    )}
                  </tbody>
                </table>
              </div>
            </div>
          ) : (
            /* TAB 2: ALL USER REQUEST DETAILS PANEL */
            <div>
              <div style={{ display: 'flex', alignItems: 'center', justifyContent: 'space-between', marginBottom: '16px' }}>
                <div>
                  <div style={{ fontSize: '16px', fontWeight: 700, color: 'var(--text-primary)' }}>
                    All user request details
                  </div>
                  <div style={{ fontSize: '12px', color: 'var(--text-muted)' }}>
                    Monitor every request status, allocated host, and terminate or delete instances.
                  </div>
                </div>

                <div style={{ display: 'flex', gap: '8px' }}>
                  <button
                    onClick={loadAllData}
                    disabled={refreshing}
                    className="btn btn-secondary btn-sm"
                  >
                    <RefreshCw size={13} className={refreshing ? 'animate-spin' : ''} />
                    Refresh
                  </button>
                  <button
                    onClick={handleTerminateSelected}
                    disabled={!selectedAllId}
                    className="btn btn-secondary btn-sm"
                    style={{
                      opacity: selectedAllId ? 1 : 0.5,
                      cursor: selectedAllId ? 'pointer' : 'not-allowed',
                      color: '#fb7185'
                    }}
                  >
                    <PowerOff size={14} />
                    Terminate VM
                  </button>
                  <button
                    onClick={handleDeleteSelected}
                    disabled={!selectedAllId}
                    className="btn btn-secondary btn-sm"
                    style={{
                      opacity: selectedAllId ? 1 : 0.5,
                      cursor: selectedAllId ? 'pointer' : 'not-allowed',
                      color: '#f43f5e'
                    }}
                  >
                    <Trash2 size={14} />
                    Delete Request
                  </button>
                </div>
              </div>

              <div className="table-container">
                <table className="data-table">
                  <thead>
                    <tr>
                      <th style={{ width: '40px', textAlign: 'center' }}>Select</th>
                      <th>User</th>
                      <th>Request ID</th>
                      <th>Title</th>
                      <th>Status</th>
                      <th>Assigned Host</th>
                      <th>Allocated VM</th>
                    </tr>
                  </thead>
                  <tbody>
                    {allRequests.length === 0 ? (
                      <tr>
                        <td colSpan="7" style={{ textAlign: 'center', padding: '24px', color: 'var(--text-muted)' }}>
                          No request records found.
                        </td>
                      </tr>
                    ) : (
                      allRequests.map((r) => {
                        const isSelected = selectedAllId === r.requestId;
                        const status = (r.status || '').toUpperCase();
                        const badgeClass = status === 'APPROVED' ? 'badge-emerald' : (status === 'PENDING' ? 'badge-amber' : 'badge-rose');
                        return (
                          <tr 
                            key={r.requestId}
                            onClick={() => setSelectedAllId(r.requestId)}
                            style={{
                              backgroundColor: isSelected ? 'rgba(99, 102, 241, 0.15)' : 'transparent',
                              cursor: 'pointer'
                            }}
                          >
                            <td style={{ textAlign: 'center' }}>
                              <input
                                type="radio"
                                name="selectedAll"
                                checked={isSelected}
                                onChange={() => setSelectedAllId(r.requestId)}
                              />
                            </td>
                            <td style={{ fontWeight: 600, color: 'var(--text-primary)' }}>
                              {r.username}
                            </td>
                            <td style={{ fontFamily: 'var(--font-mono)', fontWeight: 600, color: '#818cf8' }}>
                              #{r.requestId}
                            </td>
                            <td style={{ fontWeight: 600 }}>
                              {r.requestTitle}
                            </td>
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
          )}
        </div>
      </div>

      {/* Approve Modal */}
      {showApproveModal && (
        <div style={{
          position: 'fixed',
          top: 0,
          left: 0,
          right: 0,
          bottom: 0,
          backgroundColor: 'rgba(0,0,0,0.7)',
          display: 'flex',
          alignItems: 'center',
          justifyContent: 'center',
          zIndex: 999
        }}>
          <div className="card" style={{ width: '420px', padding: '24px' }}>
            <div style={{ display: 'flex', justifyContent: 'space-between', alignItems: 'center', marginBottom: '14px' }}>
              <div style={{ fontSize: '16px', fontWeight: 700, color: 'var(--text-primary)' }}>
                Approve Request #{selectedPendingId}
              </div>
              <button 
                onClick={() => setShowApproveModal(false)}
                style={{ background: 'none', border: 'none', color: 'var(--text-muted)', cursor: 'pointer' }}
              >
                <X size={16} />
              </button>
            </div>

            <div style={{ fontSize: '12px', color: 'var(--text-secondary)', marginBottom: '14px' }}>
              Approval note / policy assignment:
            </div>

            <input
              type="text"
              value={approvalNote}
              onChange={(e) => setApprovalNote(e.target.value)}
              placeholder="e.g. Approved with optimal cache reservation."
              style={{
                width: '100%',
                padding: '9px 12px',
                borderRadius: '8px',
                backgroundColor: 'var(--bg-secondary)',
                border: '1px solid var(--border-color)',
                color: 'var(--text-primary)',
                fontSize: '13px',
                outline: 'none',
                marginBottom: '18px'
              }}
            />

            <div style={{ display: 'flex', justifyContent: 'flex-end', gap: '8px' }}>
              <button
                onClick={() => setShowApproveModal(false)}
                className="btn btn-secondary btn-sm"
              >
                Cancel
              </button>
              <button
                onClick={handleConfirmApproval}
                className="btn btn-primary btn-sm"
              >
                <Check size={14} />
                Confirm Approval
              </button>
            </div>
          </div>
        </div>
      )}
    </div>
  );
}
