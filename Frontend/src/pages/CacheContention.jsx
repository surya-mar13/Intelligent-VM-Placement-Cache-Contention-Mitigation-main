import React, { useState, useEffect } from 'react';
import { 
  Zap, 
  AlertTriangle, 
  ArrowRightLeft, 
  ShieldCheck, 
  Server, 
  Activity, 
  CheckCircle2, 
  RefreshCw,
  Clock,
  ArrowRight
} from 'lucide-react';
import { fetchContention, fetchMigrations, triggerMigration } from '../services/api';

export default function CacheContention() {
  const [contentionData, setContentionData] = useState(null);
  const [migrations, setMigrations] = useState([]);
  const [loading, setLoading] = useState(true);
  const [migrating, setMigrating] = useState(false);
  const [lastActionMessage, setLastActionMessage] = useState(null);

  useEffect(() => {
    loadData();
  }, []);

  const loadData = async () => {
    setLoading(true);
    const [c, m] = await Promise.all([fetchContention(), fetchMigrations()]);
    setContentionData(c);
    setMigrations(m);
    setLoading(false);
  };

  const handleTriggerMigration = async () => {
    setMigrating(true);
    setLastActionMessage('Initiating live VM transfer across cloud fabric...');
    
    try {
      const res = await triggerMigration();
      setLastActionMessage(`Migration ${res.migrationId} successfully resolved contention on Host-${res.sourceHostId} -> transferred to Host-${res.destHostId}!`);
      await loadData();
    } catch (e) {
      setLastActionMessage('Migration failed: ' + e.message);
    } finally {
      setMigrating(false);
    }
  };

  if (loading || !contentionData) {
    return (
      <div style={{ display: 'flex', alignItems: 'center', justifyContent: 'center', height: '60vh' }}>
        <div style={{ color: 'var(--text-muted)', fontSize: '14px' }}>Loading contention analysis...</div>
      </div>
    );
  }

  return (
    <div style={{ display: 'flex', flexDirection: 'column', gap: '24px' }}>
      {/* Contention Header & Migration Trigger */}
      <div className="card" style={{
        display: 'flex',
        alignItems: 'center',
        justifyContent: 'space-between',
        flexWrap: 'wrap',
        gap: '16px',
        background: 'linear-gradient(135deg, #1e1329 0%, #161f30 100%)',
        border: '1px solid rgba(244, 63, 94, 0.3)'
      }}>
        <div>
          <div style={{ display: 'flex', alignItems: 'center', gap: '8px' }}>
            <span className="badge badge-rose">Cache Contention Sentinel</span>
            <span style={{ fontSize: '12px', color: 'var(--text-muted)' }}>Real-Time L3 Interference Detector</span>
          </div>
          <div style={{ fontSize: '18px', fontWeight: 700, color: 'var(--text-primary)', marginTop: '4px' }}>
            Cache Pressure & Dynamic Live Migration Console
          </div>
          <div style={{ fontSize: '12px', color: 'var(--text-secondary)', marginTop: '2px' }}>
            Monitors shared CPU cache thresholds. High access frequencies induce memory latency; automated migrations restore SLA.
          </div>
        </div>

        <button 
          onClick={handleTriggerMigration}
          disabled={migrating}
          className="btn btn-primary"
          style={{
            backgroundColor: '#e11d48',
            boxShadow: '0 4px 14px rgba(225, 29, 72, 0.4)',
            padding: '10px 20px',
            fontSize: '13px',
            fontWeight: 700
          }}
        >
          <ArrowRightLeft size={16} className={migrating ? 'animate-spin' : ''} />
          {migrating ? 'Migrating Workload...' : 'Trigger Auto-Migration'}
        </button>
      </div>

      {lastActionMessage && (
        <div style={{
          backgroundColor: 'rgba(16, 185, 129, 0.15)',
          border: '1px solid rgba(16, 185, 129, 0.3)',
          borderRadius: '8px',
          padding: '12px 16px',
          fontSize: '13px',
          color: '#34d399',
          display: 'flex',
          alignItems: 'center',
          gap: '10px'
        }}>
          <CheckCircle2 size={16} />
          <span>{lastActionMessage}</span>
        </div>
      )}

      {/* Contention Status Cards per Host */}
      <div>
        <div style={{ fontSize: '14px', fontWeight: 700, color: 'var(--text-primary)', marginBottom: '12px', display: 'flex', alignItems: 'center', gap: '8px' }}>
          <Zap size={16} color="#fb7185" />
          Host L3 Cache Saturation Matrix
        </div>

        <div style={{
          display: 'grid',
          gridTemplateColumns: 'repeat(auto-fit, minmax(280px, 1fr))',
          gap: '16px'
        }}>
          {contentionData.detections.map((detection) => {
            const isContended = detection.isContended;
            const riskBadge = detection.riskLevel === 'CRITICAL' ? 'badge-rose' : (detection.riskLevel === 'WARNING' ? 'badge-amber' : 'badge-emerald');

            return (
              <div 
                key={detection.hostId} 
                className="card"
                style={{
                  borderColor: isContended ? 'rgba(244, 63, 94, 0.5)' : 'var(--border-color)',
                  backgroundColor: isContended ? 'rgba(30, 20, 35, 0.7)' : 'var(--bg-card)'
                }}
              >
                <div style={{ display: 'flex', justifyContent: 'space-between', alignItems: 'flex-start', marginBottom: '12px' }}>
                  <div>
                    <div style={{ fontSize: '14px', fontWeight: 700, color: 'var(--text-primary)' }}>
                      {detection.hostName}
                    </div>
                    <div style={{ fontSize: '11px', color: 'var(--text-muted)' }}>
                      Threshold: {detection.cacheThreshold} MB · Cap: {detection.cacheCapacity} MB
                    </div>
                  </div>
                  <span className={`badge ${riskBadge}`}>
                    {detection.riskLevel}
                  </span>
                </div>

                {/* Cache utilization bar */}
                <div style={{ marginBottom: '12px' }}>
                  <div style={{ display: 'flex', justifyContent: 'space-between', fontSize: '11px', fontWeight: 600 }}>
                    <span style={{ color: 'var(--text-muted)' }}>Cache Usage</span>
                    <span style={{ color: isContended ? '#fb7185' : '#34d399' }}>
                      {detection.cacheUsed} / {detection.cacheCapacity} MB ({detection.utilizationRatio}%)
                    </span>
                  </div>
                  <div className="progress-bar-container">
                    <div 
                      className="progress-bar-fill"
                      style={{
                        width: `${Math.min(100, detection.utilizationRatio)}%`,
                        backgroundColor: isContended ? '#f43f5e' : (detection.utilizationRatio > 70 ? '#f59e0b' : '#10b981')
                      }}
                    />
                  </div>
                </div>

                {/* Affected VMs on this Host */}
                <div style={{ borderTop: '1px solid var(--border-color)', paddingTop: '10px' }}>
                  <div style={{ fontSize: '11px', fontWeight: 600, color: 'var(--text-muted)', marginBottom: '6px' }}>
                    Co-Located Workloads ({detection.affectedVms.length})
                  </div>
                  <div style={{ display: 'flex', flexDirection: 'column', gap: '6px' }}>
                    {detection.affectedVms.map((vm) => (
                      <div 
                        key={vm.id}
                        style={{
                          display: 'flex',
                          alignItems: 'center',
                          justifyContent: 'space-between',
                          fontSize: '11px',
                          padding: '6px 8px',
                          backgroundColor: 'var(--bg-secondary)',
                          borderRadius: '6px'
                        }}
                      >
                        <span style={{ fontWeight: 600, color: 'var(--text-primary)' }}>{vm.name}</span>
                        <div style={{ display: 'flex', gap: '6px' }}>
                          <span style={{ color: '#fbbf24' }}>{vm.cacheReq}MB</span>
                          <span style={{ color: 'var(--text-muted)' }}>({Math.round(vm.frequency * 100)}% freq)</span>
                        </div>
                      </div>
                    ))}
                  </div>
                </div>
              </div>
            );
          })}
        </div>
      </div>

      {/* Migration History Table */}
      <div className="card">
        <div className="card-header">
          <div>
            <div className="card-title">
              <ArrowRightLeft size={16} color="#f59e0b" />
              Live & Historical VM Migration Log
            </div>
            <div className="card-subtitle">
              Audit trail of autonomous workload transfers relieving cache pressure
            </div>
          </div>
          <span className="badge badge-indigo">{migrations.length} Events Recorded</span>
        </div>

        <div className="table-container">
          <table className="data-table">
            <thead>
              <tr>
                <th>Migration ID</th>
                <th>Workload Instance</th>
                <th>Source Host</th>
                <th>Destination Host</th>
                <th>Trigger Rationale</th>
                <th>Latency</th>
                <th>Status</th>
                <th>Timestamp</th>
              </tr>
            </thead>
            <tbody>
              {migrations.map((mig) => (
                <tr key={mig.id}>
                  <td style={{ fontFamily: 'var(--font-mono)', fontWeight: 600, color: '#818cf8' }}>
                    {mig.id}
                  </td>
                  <td style={{ fontWeight: 600, color: 'var(--text-primary)' }}>
                    {mig.vmName}
                  </td>
                  <td>
                    <span className="badge badge-rose">Host-{mig.sourceHostId}</span>
                  </td>
                  <td>
                    <span className="badge badge-emerald">Host-{mig.destHostId}</span>
                  </td>
                  <td style={{ color: 'var(--text-secondary)' }}>
                    {mig.reason}
                  </td>
                  <td style={{ fontFamily: 'var(--font-mono)' }}>
                    {mig.durationMs} ms
                  </td>
                  <td>
                    <span className="badge badge-emerald">
                      {mig.status}
                    </span>
                  </td>
                  <td style={{ fontSize: '11px', color: 'var(--text-muted)' }}>
                    {new Date(mig.timestamp).toLocaleTimeString()}
                  </td>
                </tr>
              ))}
            </tbody>
          </table>
        </div>
      </div>
    </div>
  );
}
