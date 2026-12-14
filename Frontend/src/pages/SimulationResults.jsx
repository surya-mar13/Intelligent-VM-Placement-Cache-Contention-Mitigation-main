import React, { useState, useEffect } from 'react';
import { 
  BarChart3, 
  Search, 
  Copy, 
  Download, 
  Check, 
  Sparkles, 
  Award, 
  Clock, 
  Zap, 
  ShieldCheck,
  Server
} from 'lucide-react';
import { 
  BarChart, 
  Bar, 
  XAxis, 
  YAxis, 
  CartesianGrid, 
  Tooltip, 
  Legend, 
  ResponsiveContainer 
} from 'recharts';
import { fetchAlgorithmComparison } from '../services/api';

const CLOUDSIM_RESULTS = [
  { cloudletId: 101, vmId: 0, vmName: 'VM-0 (Web API)', hostId: 0, length: 10000, pes: 4, startTime: '0.00s', finishTime: '10.20s', execTime: '10.20s', status: 'SUCCESS' },
  { cloudletId: 102, vmId: 1, vmName: 'VM-1 (Database Primary)', hostId: 1, length: 25000, pes: 8, startTime: '0.00s', finishTime: '24.80s', execTime: '24.80s', status: 'SUCCESS' },
  { cloudletId: 103, vmId: 2, vmName: 'VM-2 (Redis Cache)', hostId: 0, length: 12000, pes: 4, startTime: '0.50s', finishTime: '12.40s', execTime: '11.90s', status: 'SUCCESS' },
  { cloudletId: 104, vmId: 3, vmName: 'VM-3 (Worker Queue)', hostId: 2, length: 8000, pes: 2, startTime: '0.00s', finishTime: '8.10s', execTime: '8.10s', status: 'SUCCESS' },
  { cloudletId: 105, vmId: 4, vmName: 'VM-4 (Search Engine)', hostId: 3, length: 18000, pes: 6, startTime: '1.20s', finishTime: '18.90s', execTime: '17.70s', status: 'SUCCESS' },
  { cloudletId: 106, vmId: 5, vmName: 'VM-5 (Analytics Job)', hostId: 2, length: 22000, pes: 8, startTime: '0.00s', finishTime: '21.50s', execTime: '21.50s', status: 'SUCCESS' },
  { cloudletId: 107, vmId: 6, vmName: 'VM-6 (Auth Service)', hostId: 0, length: 6000, pes: 2, startTime: '0.00s', finishTime: '6.00s', execTime: '6.00s', status: 'SUCCESS' },
  { cloudletId: 108, vmId: 7, vmName: 'VM-7 (Logging Pipeline)', hostId: 0, length: 14000, pes: 4, startTime: '0.80s', finishTime: '14.60s', execTime: '13.80s', status: 'SUCCESS' },
];

export default function SimulationResults() {
  const [comparison, setComparison] = useState(null);
  const [searchQuery, setSearchQuery] = useState('');
  const [copied, setCopied] = useState(false);
  const [loading, setLoading] = useState(true);

  useEffect(() => {
    loadComparison();
  }, []);

  const loadComparison = async () => {
    setLoading(true);
    const data = await fetchAlgorithmComparison();
    setComparison(data);
    setLoading(false);
  };

  const filteredResults = CLOUDSIM_RESULTS.filter((item) => {
    const q = searchQuery.toLowerCase();
    return (
      item.cloudletId.toString().includes(q) ||
      item.vmName.toLowerCase().includes(q) ||
      `host-${item.hostId}`.includes(q) ||
      item.status.toLowerCase().includes(q)
    );
  });

  const handleCopy = () => {
    const textData = JSON.stringify(filteredResults, null, 2);
    navigator.clipboard.writeText(textData);
    setCopied(true);
    setTimeout(() => setCopied(false), 2000);
  };

  const handleExportCsv = () => {
    const headers = ['Cloudlet ID', 'VM Name', 'Host ID', 'Length (MI)', 'PEs', 'Start Time', 'Finish Time', 'Exec Time', 'Status'];
    const rows = filteredResults.map(r => [
      r.cloudletId,
      `"${r.vmName}"`,
      r.hostId,
      r.length,
      r.pes,
      r.startTime,
      r.finishTime,
      r.execTime,
      r.status
    ]);

    const csvContent = 'data:text/csv;charset=utf-8,' + [headers.join(','), ...rows.map(e => e.join(','))].join('\n');
    const encodedUri = encodeURI(csvContent);
    const link = document.createElement('a');
    link.setAttribute('href', encodedUri);
    link.setAttribute('download', `cloudsim_simulation_results_${Date.now()}.csv`);
    document.body.appendChild(link);
    link.click();
    document.body.removeChild(link);
  };

  if (loading || !comparison) {
    return (
      <div style={{ display: 'flex', alignItems: 'center', justifyContent: 'center', height: '60vh' }}>
        <div style={{ color: 'var(--text-muted)', fontSize: '14px' }}>Loading simulation benchmarks...</div>
      </div>
    );
  }

  const chartData = comparison.algorithms.map(a => ({
    name: a.name,
    'CPU Util %': a.cpuUtilization,
    'RAM Util %': a.ramUtilization,
    'SLA Compliance %': a.slaCompliance,
    'Contention Events': a.contentionEvents * 10
  }));

  return (
    <div style={{ display: 'flex', flexDirection: 'column', gap: '24px' }}>
      {/* Algorithm Comparison Header */}
      <div>
        <div style={{ fontSize: '12px', fontWeight: 600, color: '#818cf8', textTransform: 'uppercase', letterSpacing: '0.8px' }}>
          Benchmarking Suite
        </div>
        <div style={{ fontSize: '20px', fontWeight: 800, color: 'var(--text-primary)', marginTop: '2px' }}>
          Adaptive ABC vs Best Fit vs First Fit Comparison
        </div>
        <div style={{ fontSize: '13px', color: 'var(--text-secondary)', marginTop: '4px' }}>
          Quantitative validation of multi-objective bee colony heuristics versus traditional greedy placement algorithms.
        </div>
      </div>

      {/* 3 Algorithm Cards */}
      <div style={{
        display: 'grid',
        gridTemplateColumns: 'repeat(auto-fit, minmax(320px, 1fr))',
        gap: '20px'
      }}>
        {comparison.algorithms.map((algo, index) => {
          const isBest = algo.name === 'Adaptive ABC';
          return (
            <div 
              key={algo.name} 
              className="card"
              style={{
                position: 'relative',
                border: isBest ? '1px solid rgba(99, 102, 241, 0.6)' : '1px solid var(--border-color)',
                backgroundColor: isBest ? 'rgba(19, 29, 49, 0.95)' : 'var(--bg-card)',
                boxShadow: isBest ? '0 0 25px -5px rgba(99, 102, 241, 0.25)' : 'var(--shadow-sm)'
              }}
            >
              {isBest && (
                <div style={{
                  position: 'absolute',
                  top: '12px',
                  right: '12px',
                  display: 'flex',
                  alignItems: 'center',
                  gap: '4px',
                  backgroundColor: 'rgba(99, 102, 241, 0.2)',
                  color: '#818cf8',
                  padding: '3px 8px',
                  borderRadius: '12px',
                  fontSize: '11px',
                  fontWeight: 700
                }}>
                  <Award size={13} />
                  Optimal Score
                </div>
              )}

              <div style={{ marginBottom: '14px' }}>
                <div style={{ fontSize: '16px', fontWeight: 800, color: 'var(--text-primary)' }}>
                  {algo.name}
                </div>
                <div style={{ fontSize: '11px', color: 'var(--text-muted)' }}>
                  {algo.type}
                </div>
              </div>

              {/* Metrics Grid */}
              <div style={{
                display: 'grid',
                gridTemplateColumns: '1fr 1fr',
                gap: '10px',
                backgroundColor: 'var(--bg-secondary)',
                padding: '12px',
                borderRadius: '8px',
                marginBottom: '14px',
                fontSize: '12px'
              }}>
                <div>
                  <div style={{ color: 'var(--text-muted)', fontSize: '11px' }}>Execution Time</div>
                  <strong style={{ color: '#f8fafc', fontSize: '14px' }}>{algo.executionTimeMs} ms</strong>
                </div>
                <div>
                  <div style={{ color: 'var(--text-muted)', fontSize: '11px' }}>Fitness Score</div>
                  <strong style={{ color: '#818cf8', fontSize: '14px' }}>{algo.fitnessScore}</strong>
                </div>
                <div>
                  <div style={{ color: 'var(--text-muted)', fontSize: '11px' }}>Power Consumption</div>
                  <strong style={{ color: '#fbbf24', fontSize: '14px' }}>{algo.powerWatts} W</strong>
                </div>
                <div>
                  <div style={{ color: 'var(--text-muted)', fontSize: '11px' }}>SLA Compliance</div>
                  <strong style={{ color: '#34d399', fontSize: '14px' }}>{algo.slaCompliance}%</strong>
                </div>
                <div>
                  <div style={{ color: 'var(--text-muted)', fontSize: '11px' }}>Cache Contentions</div>
                  <strong style={{ color: algo.contentionEvents > 2 ? '#fb7185' : '#34d399', fontSize: '14px' }}>
                    {algo.contentionEvents} events
                  </strong>
                </div>
                <div>
                  <div style={{ color: 'var(--text-muted)', fontSize: '11px' }}>Migrations Needed</div>
                  <strong style={{ color: '#f8fafc', fontSize: '14px' }}>{algo.migrationsNeeded}</strong>
                </div>
              </div>

              <div style={{ fontSize: '11px', color: 'var(--text-secondary)' }}>
                <div style={{ color: '#34d399', marginBottom: '3px' }}><strong>+</strong> {algo.pros}</div>
                <div style={{ color: 'var(--text-muted)' }}><strong>-</strong> {algo.cons}</div>
              </div>
            </div>
          );
        })}
      </div>

      {/* Comparison Multi-Bar Chart */}
      <div className="card">
        <div className="card-header">
          <div>
            <div className="card-title">
              <BarChart3 size={16} color="#818cf8" />
              Algorithm Metrics Comparison Chart
            </div>
            <div className="card-subtitle">
              Visualizing SLA Compliance %, CPU Util %, and Cache Contention Factor
            </div>
          </div>
        </div>

        <div style={{ height: '240px', width: '100%' }}>
          <ResponsiveContainer width="100%" height="100%">
            <BarChart data={chartData}>
              <CartesianGrid strokeDasharray="3 3" stroke="#1e293b" />
              <XAxis dataKey="name" stroke="#64748b" fontSize={12} />
              <YAxis stroke="#64748b" fontSize={12} domain={[0, 100]} />
              <Tooltip 
                contentStyle={{ 
                  backgroundColor: '#131d31', 
                  borderColor: '#2d3b55', 
                  borderRadius: '8px', 
                  fontSize: '12px',
                  color: '#f8fafc' 
                }} 
              />
              <Legend wrapperStyle={{ fontSize: '12px', paddingTop: '10px' }} />
              <Bar dataKey="CPU Util %" fill="#6366f1" radius={[4, 4, 0, 0]} />
              <Bar dataKey="RAM Util %" fill="#06b6d4" radius={[4, 4, 0, 0]} />
              <Bar dataKey="SLA Compliance %" fill="#10b981" radius={[4, 4, 0, 0]} />
              <Bar dataKey="Contention Events" fill="#f43f5e" radius={[4, 4, 0, 0]} />
            </BarChart>
          </ResponsiveContainer>
        </div>
      </div>

      {/* Searchable Simulation Cloudlet Results Table */}
      <div className="card">
        <div className="card-header" style={{ flexWrap: 'wrap', gap: '14px' }}>
          <div>
            <div className="card-title">
              <Server size={16} color="#06b6d4" />
              CloudSim Plus Execution Logs & Workload Allocation
            </div>
            <div className="card-subtitle">
              Searchable, selectable records with one-click clipboard copy and CSV export
            </div>
          </div>

          <div style={{ display: 'flex', alignItems: 'center', gap: '10px' }}>
            {/* Search Input */}
            <div className="search-container" style={{ width: '220px' }}>
              <Search size={14} className="search-icon" />
              <input
                type="text"
                className="search-input"
                placeholder="Search VM, host, id..."
                value={searchQuery}
                onChange={(e) => setSearchQuery(e.target.value)}
              />
            </div>

            {/* Copy Button */}
            <button 
              onClick={handleCopy} 
              className="btn btn-secondary"
              title="Copy table data as JSON to clipboard"
            >
              {copied ? <Check size={14} color="#34d399" /> : <Copy size={14} />}
              {copied ? 'Copied!' : 'Copy'}
            </button>

            {/* Export CSV Button */}
            <button 
              onClick={handleExportCsv} 
              className="btn btn-primary"
              title="Export results table to CSV file"
            >
              <Download size={14} />
              Export CSV
            </button>
          </div>
        </div>

        {/* Table with Selectable Text */}
        <div className="table-container" style={{ userSelect: 'text' }}>
          <table className="data-table">
            <thead>
              <tr>
                <th>Cloudlet ID</th>
                <th>Workload Instance</th>
                <th>Physical Host</th>
                <th>Length (MI)</th>
                <th>vCPUs</th>
                <th>Start Time</th>
                <th>Finish Time</th>
                <th>Exec Time</th>
                <th>Status</th>
              </tr>
            </thead>
            <tbody>
              {filteredResults.length === 0 ? (
                <tr>
                  <td colSpan="9" style={{ textAlign: 'center', padding: '24px', color: 'var(--text-muted)' }}>
                    No simulation records match your search filter.
                  </td>
                </tr>
              ) : (
                filteredResults.map((item) => (
                  <tr key={item.cloudletId}>
                    <td style={{ fontFamily: 'var(--font-mono)', fontWeight: 600, color: '#818cf8' }}>
                      #{item.cloudletId}
                    </td>
                    <td style={{ fontWeight: 600, color: 'var(--text-primary)' }}>
                      {item.vmName}
                    </td>
                    <td>
                      <span className="badge badge-indigo">Host-{item.hostId}</span>
                    </td>
                    <td style={{ fontFamily: 'var(--font-mono)' }}>
                      {item.length.toLocaleString()}
                    </td>
                    <td>{item.pes} cores</td>
                    <td style={{ fontFamily: 'var(--font-mono)', color: 'var(--text-muted)' }}>
                      {item.startTime}
                    </td>
                    <td style={{ fontFamily: 'var(--font-mono)', color: 'var(--text-muted)' }}>
                      {item.finishTime}
                    </td>
                    <td style={{ fontFamily: 'var(--font-mono)', fontWeight: 600, color: '#34d399' }}>
                      {item.execTime}
                    </td>
                    <td>
                      <span className="badge badge-emerald">
                        {item.status}
                      </span>
                    </td>
                  </tr>
                ))
              )}
            </tbody>
          </table>
        </div>
      </div>
    </div>
  );
}
