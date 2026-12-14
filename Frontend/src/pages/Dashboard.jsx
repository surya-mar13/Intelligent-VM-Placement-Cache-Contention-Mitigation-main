import React, { useState, useEffect } from 'react';
import { 
  Server, 
  Cpu, 
  HardDrive, 
  Zap, 
  ArrowRightLeft, 
  Clock, 
  Activity, 
  ShieldCheck,
  CheckCircle2,
  AlertTriangle
} from 'lucide-react';
import { 
  AreaChart, 
  Area, 
  XAxis, 
  YAxis, 
  CartesianGrid, 
  Tooltip, 
  ResponsiveContainer,
  PieChart,
  Pie,
  Cell,
  Legend
} from 'recharts';
import StatCard from '../components/StatCard';
import { fetchDashboard, runSimulation } from '../services/api';

export default function Dashboard() {
  const [data, setData] = useState(null);
  const [loading, setLoading] = useState(true);
  const [running, setRunning] = useState(false);

  useEffect(() => {
    loadData();
  }, []);

  const loadData = async () => {
    setLoading(true);
    const res = await fetchDashboard();
    setData(res);
    setLoading(false);
  };

  const handleQuickRun = async () => {
    setRunning(true);
    await runSimulation('Adaptive ABC');
    await loadData();
    setRunning(false);
  };

  if (loading || !data) {
    return (
      <div style={{ display: 'flex', alignItems: 'center', justifyContent: 'center', height: '60vh' }}>
        <div style={{ color: 'var(--text-muted)', fontSize: '14px' }}>Loading cluster telemetry...</div>
      </div>
    );
  }

  return (
    <div style={{ display: 'flex', flexDirection: 'column', gap: '24px' }}>
      {/* 5 Primary Summary Cards as required */}
      <div style={{
        display: 'grid',
        gridTemplateColumns: 'repeat(auto-fit, minmax(210px, 1fr))',
        gap: '16px'
      }}>
        <StatCard 
          title="Total VMs"
          value={data.totalVms}
          subtitle="Active Workloads"
          icon={Server}
          color="#6366f1"
          progress={100}
          badgeText="Workload"
          badgeColor="badge-indigo"
        />
        <StatCard 
          title="Physical Hosts"
          value={data.physicalHosts}
          subtitle="Enterprise Datacenter"
          icon={Cpu}
          color="#06b6d4"
          progress={100}
          badgeText="Online"
          badgeColor="badge-cyan"
        />
        <StatCard 
          title="Cache Contention"
          value={data.cacheContentionEvents}
          subtitle="Threshold Breached"
          icon={Zap}
          color="#f43f5e"
          progress={(data.cacheContentionEvents / data.physicalHosts) * 100}
          badgeText={data.cacheContentionEvents > 0 ? "Alert" : "Clean"}
          badgeColor={data.cacheContentionEvents > 0 ? "badge-rose" : "badge-emerald"}
        />
        <StatCard 
          title="Live Migrations"
          value={data.migrations}
          subtitle="Contention Relief"
          icon={ArrowRightLeft}
          color="#f59e0b"
          progress={75}
          badgeText="Active"
          badgeColor="badge-amber"
        />
        <StatCard 
          title="Execution Time"
          value={data.executionTimeMs}
          unit="ms"
          subtitle={data.selectedAlgorithm}
          icon={Clock}
          color="#10b981"
          progress={data.executionTimeMs < 50 ? 90 : 60}
          badgeText="Optimal"
          badgeColor="badge-emerald"
        />
      </div>

      {/* Telemetry Charts Row */}
      <div style={{
        display: 'grid',
        gridTemplateColumns: '2fr 1fr',
        gap: '20px'
      }}>
        {/* Resource Telemetry Area Chart */}
        <div className="card">
          <div className="card-header">
            <div>
              <div className="card-title">
                <Activity size={16} color="#818cf8" />
                Resource Telemetry & Cache Traffic
              </div>
              <div className="card-subtitle">
                CPU %, RAM %, and Cache MB/s allocation over time
              </div>
            </div>
            <div style={{ display: 'flex', gap: '8px' }}>
              <span className="badge badge-indigo">● CPU</span>
              <span className="badge badge-cyan">● RAM</span>
              <span className="badge badge-amber">● Cache</span>
            </div>
          </div>

          <div style={{ height: '260px', width: '100%', marginTop: '10px' }}>
            <ResponsiveContainer width="100%" height="100%">
              <AreaChart data={data.trafficTimeline}>
                <defs>
                  <linearGradient id="colorCpu" x1="0" y1="0" x2="0" y2="1">
                    <stop offset="5%" stopColor="#6366f1" stopOpacity={0.4}/>
                    <stop offset="95%" stopColor="#6366f1" stopOpacity={0}/>
                  </linearGradient>
                  <linearGradient id="colorRam" x1="0" y1="0" x2="0" y2="1">
                    <stop offset="5%" stopColor="#06b6d4" stopOpacity={0.4}/>
                    <stop offset="95%" stopColor="#06b6d4" stopOpacity={0}/>
                  </linearGradient>
                  <linearGradient id="colorCache" x1="0" y1="0" x2="0" y2="1">
                    <stop offset="5%" stopColor="#f59e0b" stopOpacity={0.3}/>
                    <stop offset="95%" stopColor="#f59e0b" stopOpacity={0}/>
                  </linearGradient>
                </defs>
                <CartesianGrid strokeDasharray="3 3" stroke="#1e293b" />
                <XAxis dataKey="time" stroke="#64748b" fontSize={11} />
                <YAxis stroke="#64748b" fontSize={11} domain={[0, 100]} />
                <Tooltip 
                  contentStyle={{ 
                    backgroundColor: '#131d31', 
                    borderColor: '#2d3b55', 
                    borderRadius: '8px', 
                    fontSize: '12px',
                    color: '#f8fafc' 
                  }} 
                />
                <Area type="monotone" dataKey="cpu" stroke="#6366f1" strokeWidth={2} fillOpacity={1} fill="url(#colorCpu)" name="CPU %" />
                <Area type="monotone" dataKey="ram" stroke="#06b6d4" strokeWidth={2} fillOpacity={1} fill="url(#colorRam)" name="RAM %" />
                <Area type="monotone" dataKey="cache" stroke="#f59e0b" strokeWidth={2} fillOpacity={1} fill="url(#colorCache)" name="Cache MB" />
              </AreaChart>
            </ResponsiveContainer>
          </div>
        </div>

        {/* Workload Status Donut Chart */}
        <div className="card">
          <div className="card-header">
            <div>
              <div className="card-title">
                <ShieldCheck size={16} color="#34d399" />
                Cluster Distribution
              </div>
              <div className="card-subtitle">
                Placement & Health Breakdown
              </div>
            </div>
          </div>

          <div style={{ height: '220px', width: '100%', position: 'relative' }}>
            <ResponsiveContainer width="100%" height="100%">
              <PieChart>
                <Pie
                  data={data.distribution}
                  cx="50%"
                  cy="50%"
                  innerRadius={60}
                  outerRadius={85}
                  paddingAngle={4}
                  dataKey="value"
                >
                  {data.distribution.map((entry, index) => (
                    <Cell key={`cell-${index}`} fill={entry.color} />
                  ))}
                </Pie>
                <Tooltip 
                  contentStyle={{ 
                    backgroundColor: '#131d31', 
                    borderColor: '#2d3b55', 
                    borderRadius: '8px', 
                    fontSize: '12px',
                    color: '#f8fafc' 
                  }} 
                />
              </PieChart>
            </ResponsiveContainer>
            <div style={{
              position: 'absolute',
              top: '50%',
              left: '50%',
              transform: 'translate(-50%, -50%)',
              textAlign: 'center',
              pointerEvents: 'none'
            }}>
              <div style={{ fontSize: '20px', fontWeight: 800, color: 'var(--text-primary)' }}>
                {data.totalVms}
              </div>
              <div style={{ fontSize: '10px', color: 'var(--text-muted)', textTransform: 'uppercase' }}>
                Total VMs
              </div>
            </div>
          </div>

          <div style={{ display: 'grid', gridTemplateColumns: '1fr 1fr', gap: '8px', marginTop: '10px' }}>
            {data.distribution.map((d, i) => (
              <div key={i} style={{ display: 'flex', alignItems: 'center', gap: '6px', fontSize: '11px', color: 'var(--text-secondary)' }}>
                <span style={{ width: '8px', height: '8px', borderRadius: '50%', backgroundColor: d.color }} />
                <span>{d.name}:</span>
                <strong style={{ color: 'var(--text-primary)' }}>{d.value}</strong>
              </div>
            ))}
          </div>
        </div>
      </div>

      {/* Cluster Node Telemetry & Activity Row */}
      <div style={{
        display: 'grid',
        gridTemplateColumns: '1fr 1fr',
        gap: '20px'
      }}>
        {/* Node Health Cards */}
        <div className="card">
          <div className="card-header">
            <div>
              <div className="card-title">
                <Server size={16} color="#818cf8" />
                Physical Host Allocation Racks
              </div>
              <div className="card-subtitle">
                Core infrastructure status and utilization
              </div>
            </div>
            <span className="badge badge-emerald">4/4 Nodes Up</span>
          </div>

          <div style={{ display: 'grid', gridTemplateColumns: '1fr 1fr', gap: '12px' }}>
            <div style={{ backgroundColor: 'var(--bg-secondary)', padding: '14px', borderRadius: '8px', border: '1px solid var(--border-color)' }}>
              <div style={{ display: 'flex', justifyContent: 'space-between', fontSize: '12px', fontWeight: 600 }}>
                <span>Host-0 (Compute)</span>
                <span style={{ color: '#34d399' }}>50% CPU</span>
              </div>
              <div className="progress-bar-container">
                <div className="progress-bar-fill" style={{ width: '50%', backgroundColor: '#6366f1' }} />
              </div>
              <div style={{ fontSize: '11px', color: 'var(--text-muted)', marginTop: '8px', display: 'flex', justifyContent: 'space-between' }}>
                <span>RAM: 32 / 64 GB</span>
                <span>Cache: 9.2 MB</span>
              </div>
            </div>

            <div style={{ backgroundColor: 'var(--bg-secondary)', padding: '14px', borderRadius: '8px', border: '1px solid var(--border-color)' }}>
              <div style={{ display: 'flex', justifyContent: 'space-between', fontSize: '12px', fontWeight: 600 }}>
                <span>Host-1 (Memory-Opt)</span>
                <span style={{ color: '#34d399' }}>25% CPU</span>
              </div>
              <div className="progress-bar-container">
                <div className="progress-bar-fill" style={{ width: '25%', backgroundColor: '#06b6d4' }} />
              </div>
              <div style={{ fontSize: '11px', color: 'var(--text-muted)', marginTop: '8px', display: 'flex', justifyContent: 'space-between' }}>
                <span>RAM: 16 / 64 GB</span>
                <span>Cache: 7.5 MB</span>
              </div>
            </div>

            <div style={{ backgroundColor: 'var(--bg-secondary)', padding: '14px', borderRadius: '8px', border: '1px solid var(--border-color)' }}>
              <div style={{ display: 'flex', justifyContent: 'space-between', fontSize: '12px', fontWeight: 600 }}>
                <span>Host-2 (General)</span>
                <span style={{ color: '#34d399' }}>31% CPU</span>
              </div>
              <div className="progress-bar-container">
                <div className="progress-bar-fill" style={{ width: '31%', backgroundColor: '#a855f7' }} />
              </div>
              <div style={{ fontSize: '11px', color: 'var(--text-muted)', marginTop: '8px', display: 'flex', justifyContent: 'space-between' }}>
                <span>RAM: 20 / 64 GB</span>
                <span>Cache: 8.8 MB</span>
              </div>
            </div>

            <div style={{ backgroundColor: 'var(--bg-secondary)', padding: '14px', borderRadius: '8px', border: '1px solid var(--border-color)' }}>
              <div style={{ display: 'flex', justifyContent: 'space-between', fontSize: '12px', fontWeight: 600 }}>
                <span>Host-3 (High-Cache)</span>
                <span style={{ color: '#34d399' }}>19% CPU</span>
              </div>
              <div className="progress-bar-container">
                <div className="progress-bar-fill" style={{ width: '19%', backgroundColor: '#10b981' }} />
              </div>
              <div style={{ fontSize: '11px', color: 'var(--text-muted)', marginTop: '8px', display: 'flex', justifyContent: 'space-between' }}>
                <span>RAM: 12 / 64 GB</span>
                <span>Cache: 6.0 MB</span>
              </div>
            </div>
          </div>
        </div>

        {/* Real-time Activity Logs */}
        <div className="card">
          <div className="card-header">
            <div>
              <div className="card-title">
                <Clock size={16} color="#f59e0b" />
                Live Cluster Activity Stream
              </div>
              <div className="card-subtitle">
                Placement decisions and contention resolution events
              </div>
            </div>
            <button onClick={loadData} className="btn btn-secondary btn-sm">
              Sync
            </button>
          </div>

          <div style={{ display: 'flex', flexDirection: 'column', gap: '10px' }}>
            {data.recentActivity && data.recentActivity.map((log, index) => (
              <div 
                key={index} 
                style={{
                  display: 'flex',
                  alignItems: 'flex-start',
                  gap: '10px',
                  padding: '10px 12px',
                  backgroundColor: 'var(--bg-secondary)',
                  borderRadius: '6px',
                  borderLeft: index === 0 ? '3px solid #6366f1' : '3px solid #334155',
                  fontSize: '12px'
                }}
              >
                <div style={{ color: index === 0 ? '#818cf8' : 'var(--text-muted)', marginTop: '1px' }}>
                  <CheckCircle2 size={14} />
                </div>
                <div style={{ flex: 1 }}>
                  <div style={{ color: 'var(--text-primary)', fontWeight: index === 0 ? 600 : 400 }}>
                    {log.message}
                  </div>
                  <div style={{ fontSize: '10px', color: 'var(--text-muted)', marginTop: '2px' }}>
                    {new Date(log.timestamp).toLocaleTimeString()} · Automated Orchestrator
                  </div>
                </div>
              </div>
            ))}
          </div>
        </div>
      </div>
    </div>
  );
}
