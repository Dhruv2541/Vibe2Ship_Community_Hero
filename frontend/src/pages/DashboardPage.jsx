import { useState, useEffect } from 'react';
import {
  BarChart, Bar, AreaChart, Area, XAxis, YAxis, CartesianGrid,
  Tooltip, ResponsiveContainer, Cell, PieChart, Pie,
} from 'recharts';
import {
  AlertTriangle, CheckCircle2, Clock, TrendingUp, Users,
  ArrowBigUp, Activity, Shield, Sparkles,
} from 'lucide-react';
import issueService from '../services/issueService';
import { CATEGORIES, STATUS_CONFIG } from '../context/AppContext';
import '../components/Dashboard/Dashboard.css';

const CHART_COLORS = ['#3b82f6', '#10b981', '#f59e0b', '#ef4444', '#8b5cf6', '#06b6d4', '#ec4899', '#f97316'];

export default function DashboardPage() {
  const [metrics, setMetrics] = useState(null);
  const [loading, setLoading] = useState(true);

  useEffect(() => {
    loadMetrics();
  }, []);

  const loadMetrics = async () => {
    try {
      const data = await issueService.getDashboardMetrics();
      setMetrics(data);
    } catch (error) {
      console.error('Failed to load metrics:', error);
      // Use demo data for showcase
      setMetrics(getDemoMetrics());
    } finally {
      setLoading(false);
    }
  };

  if (loading) {
    return (
      <div className="dashboard-loading">
        <div className="dashboard-loading-spinner" />
        <p>Loading civic metrics...</p>
      </div>
    );
  }

  if (!metrics) return null;

  const categoryChartData = metrics.issuesByCategory
    ? Object.entries(metrics.issuesByCategory).map(([key, value]) => {
        const cat = CATEGORIES.find((c) => c.value === key);
        return { name: cat ? cat.label : key, value, icon: cat?.icon || '📋', color: cat?.color || '#94a3b8' };
      })
    : [];

  const trendData = metrics.monthlyTrends || [];

  return (
    <div className="dashboard animate-fade-in">
      {/* Header */}
      <header className="dashboard-header">
        <div>
          <h1 className="dashboard-title">
            <span className="text-gradient">Impact Dashboard</span>
          </h1>
          <p className="dashboard-subtitle">
            Real-time civic metrics for your community
          </p>
        </div>
        <button className="btn btn-ghost" onClick={loadMetrics} id="refresh-dashboard">
          <Activity size={16} /> Refresh
        </button>
      </header>

      {/* Stats Cards */}
      <div className="dashboard-stats">
        <StatCard
          icon={AlertTriangle}
          label="Total Issues"
          value={metrics.totalIssues}
          gradient="var(--gradient-primary)"
          delay={1}
        />
        <StatCard
          icon={Clock}
          label="Open Issues"
          value={metrics.openIssues}
          color="#60a5fa"
          delay={2}
        />
        <StatCard
          icon={Shield}
          label="Verified"
          value={metrics.verifiedIssues}
          color="#34d399"
          delay={3}
        />
        <StatCard
          icon={CheckCircle2}
          label="Resolved"
          value={metrics.resolvedIssues}
          color="#10b981"
          delay={4}
        />
        <StatCard
          icon={ArrowBigUp}
          label="Total Upvotes"
          value={metrics.totalUpvotes}
          color="#8b5cf6"
          delay={5}
        />
        <StatCard
          icon={TrendingUp}
          label="Avg Resolution"
          value={metrics.avgResolutionTimeHours ? `${Math.round(metrics.avgResolutionTimeHours)}h` : 'N/A'}
          color="#f59e0b"
          delay={5}
        />
      </div>

      {/* Charts Row */}
      <div className="dashboard-charts">
        {/* Issues by Category */}
        <div className="glass-card-static dashboard-chart-card animate-slide-up delay-2">
          <h3 className="chart-title">
            <Sparkles size={16} className="text-gradient" />
            Issues by Category
          </h3>
          <div className="chart-container">
            <ResponsiveContainer width="100%" height={300}>
              <BarChart data={categoryChartData} layout="vertical" barCategoryGap={8}>
                <CartesianGrid strokeDasharray="3 3" stroke="rgba(148,163,184,0.1)" />
                <XAxis type="number" stroke="#64748b" fontSize={12} />
                <YAxis
                  type="category"
                  dataKey="name"
                  width={120}
                  stroke="#64748b"
                  fontSize={12}
                  tick={{ fill: '#94a3b8' }}
                />
                <Tooltip
                  contentStyle={{
                    background: '#1e293b',
                    border: '1px solid rgba(148,163,184,0.15)',
                    borderRadius: '8px',
                    color: '#f1f5f9',
                  }}
                />
                <Bar dataKey="value" radius={[0, 6, 6, 0]} maxBarSize={28}>
                  {categoryChartData.map((entry, idx) => (
                    <Cell key={idx} fill={entry.color} />
                  ))}
                </Bar>
              </BarChart>
            </ResponsiveContainer>
          </div>
        </div>

        {/* Monthly Trend */}
        <div className="glass-card-static dashboard-chart-card animate-slide-up delay-3">
          <h3 className="chart-title">
            <TrendingUp size={16} />
            Monthly Trend
          </h3>
          <div className="chart-container">
            <ResponsiveContainer width="100%" height={300}>
              <AreaChart data={trendData}>
                <defs>
                  <linearGradient id="gradReported" x1="0" y1="0" x2="0" y2="1">
                    <stop offset="5%" stopColor="#3b82f6" stopOpacity={0.3} />
                    <stop offset="95%" stopColor="#3b82f6" stopOpacity={0} />
                  </linearGradient>
                  <linearGradient id="gradResolved" x1="0" y1="0" x2="0" y2="1">
                    <stop offset="5%" stopColor="#10b981" stopOpacity={0.3} />
                    <stop offset="95%" stopColor="#10b981" stopOpacity={0} />
                  </linearGradient>
                </defs>
                <CartesianGrid strokeDasharray="3 3" stroke="rgba(148,163,184,0.1)" />
                <XAxis dataKey="month" stroke="#64748b" fontSize={12} tick={{ fill: '#94a3b8' }} />
                <YAxis stroke="#64748b" fontSize={12} tick={{ fill: '#94a3b8' }} />
                <Tooltip
                  contentStyle={{
                    background: '#1e293b',
                    border: '1px solid rgba(148,163,184,0.15)',
                    borderRadius: '8px',
                    color: '#f1f5f9',
                  }}
                />
                <Area
                  type="monotone"
                  dataKey="reported"
                  stroke="#3b82f6"
                  fillOpacity={1}
                  fill="url(#gradReported)"
                  strokeWidth={2}
                  dot={{ r: 4, fill: '#3b82f6' }}
                  name="Reported"
                />
                <Area
                  type="monotone"
                  dataKey="resolved"
                  stroke="#10b981"
                  fillOpacity={1}
                  fill="url(#gradResolved)"
                  strokeWidth={2}
                  dot={{ r: 4, fill: '#10b981' }}
                  name="Resolved"
                />
              </AreaChart>
            </ResponsiveContainer>
          </div>
        </div>
      </div>

      {/* Activity Feed */}
      {metrics.recentActivity && metrics.recentActivity.length > 0 && (
        <div className="glass-card-static dashboard-activity animate-slide-up delay-4">
          <h3 className="chart-title">
            <Activity size={16} />
            Recent Activity
          </h3>
          <div className="activity-feed">
            {metrics.recentActivity.slice(0, 10).map((entry, idx) => {
              const cat = CATEGORIES.find((c) => c.value === entry.category);
              return (
                <div key={idx} className="activity-item">
                  <div className="activity-icon" style={{ background: cat ? `${cat.color}20` : undefined }}>
                    {cat ? cat.icon : '📋'}
                  </div>
                  <div className="activity-content">
                    <p className="activity-title">{entry.title}</p>
                    <span className="activity-meta">
                      <span className={`badge ${entry.action === 'RESOLVED' ? 'badge-accent' : 'badge-primary'}`}>
                        {entry.action}
                      </span>
                      {entry.timestamp && new Date(entry.timestamp).toLocaleDateString()}
                    </span>
                  </div>
                </div>
              );
            })}
          </div>
        </div>
      )}
    </div>
  );
}

/**
 * Animated stat card with counter effect.
 */
function StatCard({ icon: Icon, label, value, color, gradient, delay }) {
  const [displayValue, setDisplayValue] = useState(0);
  const isNumeric = typeof value === 'number';

  useEffect(() => {
    if (!isNumeric) return;
    const duration = 1000;
    const steps = 30;
    const stepTime = duration / steps;
    const increment = value / steps;
    let current = 0;
    const timer = setInterval(() => {
      current += increment;
      if (current >= value) {
        setDisplayValue(value);
        clearInterval(timer);
      } else {
        setDisplayValue(Math.round(current));
      }
    }, stepTime);
    return () => clearInterval(timer);
  }, [value, isNumeric]);

  return (
    <div className={`stat-card glass-card animate-slide-up delay-${delay}`}>
      <div
        className="stat-icon"
        style={{
          background: gradient || `${color}15`,
          color: gradient ? 'white' : color,
        }}
      >
        <Icon size={20} />
      </div>
      <div className="stat-value">{isNumeric ? displayValue.toLocaleString() : value}</div>
      <div className="stat-label">{label}</div>
    </div>
  );
}

/**
 * Demo metrics for showcasing when the backend is not connected.
 */
function getDemoMetrics() {
  return {
    totalIssues: 247,
    openIssues: 89,
    resolvedIssues: 134,
    inProgressIssues: 18,
    verifiedIssues: 56,
    totalUpvotes: 1823,
    avgResolutionTimeHours: 72.5,
    issuesByCategory: {
      POTHOLE: 52,
      STREETLIGHT: 38,
      ILLEGAL_DUMPING: 31,
      WATER_LEAK: 24,
      ROAD_DAMAGE: 22,
      GRAFFITI: 18,
      BROKEN_SIDEWALK: 16,
      TRAFFIC_SIGNAL: 14,
      FALLEN_TREE: 12,
      DRAINAGE: 10,
      OTHER: 10,
    },
    issuesByStatus: { OPEN: 89, VERIFIED: 56, IN_PROGRESS: 18, RESOLVED: 134 },
    recentActivity: [
      { issueId: 1, title: 'Deep pothole on MG Road near Metro Station', action: 'REPORTED', category: 'POTHOLE', timestamp: '2026-06-29T10:30:00' },
      { issueId: 2, title: 'Broken streetlight on Park Avenue', action: 'RESOLVED', category: 'STREETLIGHT', timestamp: '2026-06-29T09:15:00' },
      { issueId: 3, title: 'Illegal dumping near Central Park', action: 'REPORTED', category: 'ILLEGAL_DUMPING', timestamp: '2026-06-28T18:45:00' },
      { issueId: 4, title: 'Water main leak at 5th Cross', action: 'REPORTED', category: 'WATER_LEAK', timestamp: '2026-06-28T14:20:00' },
      { issueId: 5, title: 'Road surface damage after construction', action: 'RESOLVED', category: 'ROAD_DAMAGE', timestamp: '2026-06-27T11:00:00' },
    ],
    monthlyTrends: [
      { month: '2026-01', reported: 28, resolved: 15 },
      { month: '2026-02', reported: 35, resolved: 22 },
      { month: '2026-03', reported: 42, resolved: 30 },
      { month: '2026-04', reported: 38, resolved: 28 },
      { month: '2026-05', reported: 55, resolved: 40 },
      { month: '2026-06', reported: 49, resolved: 34 },
    ],
  };
}
