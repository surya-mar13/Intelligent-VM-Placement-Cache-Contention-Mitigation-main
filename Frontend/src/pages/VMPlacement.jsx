import React, { useState, useEffect } from 'react';
import { 
  Server, 
  Cpu, 
  HardDrive, 
  Zap, 
  Layers, 
  Play, 
  CheckCircle2, 
  AlertCircle,
  Database,
  ArrowRight
} from 'lucide-react';
import { fetchHosts, fetchVms, runSimulation } from '../services/api';

export default function VMPlacement() {
  const [hosts, setHosts] = useState([]);
  const [vms, setVms] = useState([]);
  const [selectedAlgorithm, setSelectedAlgorithm] = useState('Adaptive ABC');
  const [loading, setLoading] = useState(true);
  const [running, setRunning] = useState(false);

  useEffect(() => {
    loadPlacementData();
  }, []);

  const loadPlacementData = async () => {
    setLoading(true);
    const [h, v] = await Promise.all([fetchHosts(), fetchVms()]);
    setHosts(h);
    setVms(v);
    setLoading(false);
  };

  const handleAlgorithmChange = async (algo) => {
    setSelectedAlgorithm(algo);
    setRunning(true);
    await runSimulation(algo);
    await loadPlacementData();
    setRunning(false);
  };

  if (loading) {
    return (
      <div style={{ display: 'flex', alignItems: 'center', justifyContent: 'center', height: '60vh' }}>
        <div style={{ color: 'var(--text-muted)', fontSize: '14px' }}>Loading VM placement topology...</div>
      </div>
    );
  }

  return (
    <div style={{ display: 'flex', flexDirection: 'column', gap: '24px' }}>
      {/* Placement Algorithm Selector Panel */}
      <div className="card" style={{
        display: 'flex',
        alignItems: 'center',
        justifyContent: 'space-between',
        flexWrap: 'wrap',
        gap: '16px',
        background: 'linear-gradient(135deg, #131d31 0%, #17243d 100%)',
        border: '1px solid #2d3b55'
      }}>
        <div>
          <div style={{ fontSize: '12px', fontWeight: 600, color: '#818cf8', textTransform: 'uppercase', letterSpacing: '0.8px' }}>
            Placement Policy Engine
          </div>
          <div style={{ fontSize: '18px', fontWeight: 700, color: 'var(--text-primary)', marginTop: '2px' }}>
            Multi-Objective Cloud Host Allocation
          </div>
          <div style={{ fontSize: '12px', color: 'var(--text-secondary)', marginTop: '2px' }}>
            Select an algorithm to dynamically simulate VM provisioning across physical hardware racks.
          </div>
        </div>

        {/* Algorithm Buttons */}
        <div style={{
          display: 'flex',
          gap: '8px',
          backgroundColor: 'var(--bg-secondary)',
          padding: '4px',
          borderRadius: '10px',
          border: '1px solid var(--border-color)'
        }}>
          {['Adaptive ABC', 'Best Fit', 'First Fit'].map((algo) => (
            <button
              key={algo}
              onClick={() => handleAlgorithmChange(algo)}
              disabled={running}
              style={{
                padding: '8px 16px',
                borderRadius: '8px',
                fontSize: '12px',
                fontWeight: selectedAlgorithm === algo ? 700 : 500,
                color: selectedAlgorithm === algo ? '#ffffff' : 'var(--text-secondary)',
                backgroundColor: selectedAlgorithm === algo ? 'var(--accent-primary)' : 'transparent',
                border: 'none',
                cursor: 'pointer',
                transition: 'all 0.2s ease',
                display: 'flex',
                alignItems: 'center',
                gap: '6px'
              }}
            >
              {selectedAlgorithm === algo && <CheckCircle2 size={13} />}
              {algo}
            </button>
          ))}
        </div>
      </div>

      {/* Racks Grid */}
      <div style={{
        display: 'grid',
        gridTemplateColumns: 'repeat(auto-fit, minmax(480px, 1fr))',
        gap: '20px'
      }}>
        {hosts.map((host) => {
          const usedCpu = host.totalCpu - host.availableCpu;
          const cpuPercent = Math.round((usedCpu / host.totalCpu) * 100);
          const usedRamGb = Math.round((host.totalRam - host.availableRam) / 1024);
          const totalRamGb = Math.round(host.totalRam / 1024);
          const ramPercent = Math.round((usedRamGb / totalRamGb) * 100);
          const cachePercent = Math.round((host.cacheUsed / host.cacheCapacity) * 100);

          return (
            <div key={host.id} className="card" style={{ display: 'flex', flexDirection: 'column', gap: '16px' }}>
              {/* Host Header */}
              <div style={{ display: 'flex', alignItems: 'center', justifyContent: 'space-between' }}>
                <div style={{ display: 'flex', alignItems: 'center', gap: '10px' }}>
                  <div style={{
                    width: '36px',
                    height: '36px',
                    borderRadius: '8px',
                    backgroundColor: 'rgba(99, 102, 241, 0.15)',
                    border: '1px solid rgba(99, 102, 241, 0.3)',
                    display: 'flex',
                    alignItems: 'center',
                    justifyContent: 'center',
                    color: '#818cf8'
                  }}>
                    <Server size={18} />
                  </div>
                  <div>
                    <div style={{ fontSize: '15px', fontWeight: 700, color: 'var(--text-primary)' }}>
                      {host.name}
                    </div>
                    <div style={{ fontSize: '11px', color: 'var(--text-muted)' }}>
                      ID: host-{host.id} · 32 Cores · 64GB RAM · {host.cacheCapacity}MB Cache
                    </div>
                  </div>
                </div>

                <div style={{ display: 'flex', alignItems: 'center', gap: '8px' }}>
                  {host.isContended ? (
                    <span className="badge badge-rose">Contended</span>
                  ) : (
                    <span className="badge badge-emerald">Optimal</span>
                  )}
                  <span className="badge badge-indigo">{host.assignedVms.length} VMs</span>
                </div>
              </div>

              {/* Resource Utilization Gauges */}
              <div style={{
                display: 'grid',
                gridTemplateColumns: '1fr 1fr 1fr',
                gap: '12px',
                backgroundColor: 'var(--bg-secondary)',
                padding: '12px 14px',
                borderRadius: '8px',
                border: '1px solid var(--border-color)'
              }}>
                {/* CPU */}
                <div>
                  <div style={{ display: 'flex', justifyContent: 'space-between', fontSize: '11px', fontWeight: 600 }}>
                    <span style={{ color: 'var(--text-muted)' }}>CPU</span>
                    <span style={{ color: cpuPercent > 80 ? '#fb7185' : '#818cf8' }}>{cpuPercent}%</span>
                  </div>
                  <div className="progress-bar-container">
                    <div 
                      className="progress-bar-fill" 
                      style={{ 
                        width: `${cpuPercent}%`, 
                        backgroundColor: cpuPercent > 80 ? '#f43f5e' : '#6366f1' 
                      }} 
                    />
                  </div>
                  <div style={{ fontSize: '10px', color: 'var(--text-muted)', marginTop: '4px' }}>
                    {usedCpu} / {host.totalCpu} Cores
                  </div>
                </div>

                {/* RAM */}
                <div>
                  <div style={{ display: 'flex', justifyContent: 'space-between', fontSize: '11px', fontWeight: 600 }}>
                    <span style={{ color: 'var(--text-muted)' }}>RAM</span>
                    <span style={{ color: ramPercent > 80 ? '#fb7185' : '#22d3ee' }}>{ramPercent}%</span>
                  </div>
                  <div className="progress-bar-container">
                    <div 
                      className="progress-bar-fill" 
                      style={{ 
                        width: `${ramPercent}%`, 
                        backgroundColor: ramPercent > 80 ? '#f43f5e' : '#06b6d4' 
                      }} 
                    />
                  </div>
                  <div style={{ fontSize: '10px', color: 'var(--text-muted)', marginTop: '4px' }}>
                    {usedRamGb} / {totalRamGb} GB
                  </div>
                </div>

                {/* Shared Cache */}
                <div>
                  <div style={{ display: 'flex', justifyContent: 'space-between', fontSize: '11px', fontWeight: 600 }}>
                    <span style={{ color: 'var(--text-muted)' }}>L3 Cache</span>
                    <span style={{ color: cachePercent > 75 ? '#fbbf24' : '#34d399' }}>{cachePercent}%</span>
                  </div>
                  <div className="progress-bar-container">
                    <div 
                      className="progress-bar-fill" 
                      style={{ 
                        width: `${cachePercent}%`, 
                        backgroundColor: cachePercent > 75 ? '#f59e0b' : '#10b981' 
                      }} 
                    />
                  </div>
                  <div style={{ fontSize: '10px', color: 'var(--text-muted)', marginTop: '4px' }}>
                    {host.cacheUsed} / {host.cacheCapacity} MB
                  </div>
                </div>
              </div>

              {/* Assigned VMs Table within Host */}
              <div>
                <div style={{ fontSize: '12px', fontWeight: 600, color: 'var(--text-secondary)', marginBottom: '8px' }}>
                  Assigned Workload Instances ({host.assignedVms.length})
                </div>

                {host.assignedVms.length === 0 ? (
                  <div style={{
                    padding: '20px',
                    textAlign: 'center',
                    backgroundColor: 'var(--bg-secondary)',
                    borderRadius: '8px',
                    color: 'var(--text-muted)',
                    fontSize: '12px'
                  }}>
                    No virtual machines placed on this host. Ready for idle standby.
                  </div>
                ) : (
                  <div className="table-container">
                    <table className="data-table">
                      <thead>
                        <tr>
                          <th>VM Instance</th>
                          <th>vCPU</th>
                          <th>RAM (MB)</th>
                          <th>Cache Demand</th>
                          <th>Status</th>
                        </tr>
                      </thead>
                      <tbody>
                        {host.assignedVms.map((vm) => (
                          <tr key={vm.id}>
                            <td style={{ fontWeight: 600, color: 'var(--text-primary)' }}>
                              {vm.name}
                            </td>
                            <td>{vm.cpu} cores</td>
                            <td>{vm.ram} MB</td>
                            <td>
                              <span style={{ color: '#fbbf24', fontWeight: 600 }}>
                                {vm.cache} MB
                              </span>
                            </td>
                            <td>
                              <span className="badge badge-emerald">Running</span>
                            </td>
                          </tr>
                        ))}
                      </tbody>
                    </table>
                  </div>
                )}
              </div>
            </div>
          );
        })}
      </div>
    </div>
  );
}
