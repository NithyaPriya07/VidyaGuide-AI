import React, { useEffect, useState } from 'react';
import { Link } from 'react-router-dom';
import {
  TrendingUp,
  CheckCircle2,
  Clock,
  RefreshCw,
  UserCircle,
  Sparkles,
  Activity,
} from 'lucide-react';
import {
  BarChart,
  Bar,
  XAxis,
  YAxis,
  Tooltip,
  ResponsiveContainer,
  CartesianGrid,
  PieChart,
  Pie,
  Cell,
  Legend,
} from 'recharts';
import axiosClient from '../api/axiosClient';

const COLORS = ['#10B981', '#2563EB', '#94A3B8'];

export default function ProgressTrackerPage() {
  const [data, setData] = useState(null);
  const [loading, setLoading] = useState(true);
  const [regenerating, setRegenerating] = useState(false);
  const [message, setMessage] = useState('');

  const loadData = async () => {
    try {
      const res = await axiosClient.get('/dashboard');
      setData(res.data.data);
    } finally {
      setLoading(false);
    }
  };

  useEffect(() => {
    loadData();
  }, []);

  const handleRegenerateAll = async () => {
    setRegenerating(true);
    setMessage('');
    try {
      await axiosClient.post('/career-goals/analyze-skill-gap');
      await axiosClient.post('/roadmaps/generate', { targetRole: data?.targetCareer });
      await loadData();
      setMessage('Skill gap and personalized roadmap regenerated from your latest profile!');
    } catch (err) {
      setMessage(err.response?.data?.message || 'Ensure you have an active career goal and GEMINI_API_KEY configured.');
    } finally {
      setRegenerating(false);
    }
  };

  if (loading) {
    return <div className="p-8 text-center text-sm text-slate-500">Loading Progress Tracker...</div>;
  }

  const milestones = data?.activeRoadmap?.milestones || [];
  const completedMilestones = milestones.filter((m) => m.status === 'COMPLETED');
  const pendingMilestones = milestones.filter((m) => m.status !== 'COMPLETED');

  return (
    <div className="space-y-6">
      <div className="glass-card flex flex-wrap items-center justify-between gap-4 p-6">
        <div>
          <h1 className="text-2xl font-bold text-navy-900">Career Progress Tracker</h1>
          <p className="text-sm text-slate-500">
            Monitor completed and pending milestones, skill growth, and recent career activity.
          </p>
        </div>

        <div className="flex flex-wrap gap-2.5">
          <Link
            to="/profile"
            className="inline-flex items-center gap-2 rounded-xl border border-slate-200 bg-white px-4 py-2.5 text-sm font-semibold text-navy-900 hover:border-royal-500"
          >
            <UserCircle className="h-4 w-4" /> Update Profile
          </Link>
          <button
            type="button"
            disabled={regenerating}
            onClick={handleRegenerateAll}
            className="gradient-navy inline-flex items-center gap-2 rounded-xl px-4 py-2.5 text-sm font-semibold text-white shadow hover:opacity-95 disabled:opacity-60"
          >
            <RefreshCw className={`h-4 w-4 ${regenerating ? 'animate-spin' : ''}`} />
            {regenerating ? 'Regenerating...' : 'Regenerate AI Recommendations'}
          </button>
        </div>
      </div>

      {message && (
        <div className="rounded-xl border border-indigo-200 bg-ice-100 px-4 py-3 text-sm font-medium text-navy-900">
          {message}
        </div>
      )}

      {/* Progress Overview */}
      <div className="glass-card p-6">
        <div className="flex flex-wrap items-center justify-between gap-4">
          <div>
            <h2 className="flex items-center gap-2 text-lg font-bold text-navy-900">
              <TrendingUp className="h-5 w-5 text-royal-600" /> Roadmap Completion: {data?.roadmapCompletionPercentage ?? 0}%
            </h2>
            <p className="text-xs text-slate-500">
              Target Role: {data?.targetCareer} &middot; {completedMilestones.length} completed, {pendingMilestones.length} remaining
            </p>
          </div>
          <span className="inline-flex items-center gap-1 rounded-full bg-accent-soft px-3 py-1 text-xs font-bold text-accent-purple">
            <Sparkles className="h-3.5 w-3.5" /> Profile {data?.profileCompletion ?? 0}% Complete
          </span>
        </div>
        <div className="mt-4 h-3 w-full overflow-hidden rounded-full bg-slate-200">
          <div
            className="h-full rounded-full bg-gradient-to-r from-royal-600 via-indigo-600 to-accent-purple transition-all"
            style={{ width: `${data?.roadmapCompletionPercentage ?? 0}%` }}
          />
        </div>
      </div>

      {/* Charts */}
      <div className="grid gap-6 lg:grid-cols-2">
        <div className="glass-card p-6">
          <h3 className="text-base font-bold text-navy-900">Milestone Status Overview</h3>
          <div className="mt-4 h-64 w-full">
            <ResponsiveContainer width="100%" height="100%">
              <PieChart>
                <Pie data={data?.milestoneStats || []} dataKey="value" nameKey="name" innerRadius={48} outerRadius={80} paddingAngle={4}>
                  {(data?.milestoneStats || []).map((_, idx) => (
                    <Cell key={idx} fill={COLORS[idx % COLORS.length]} />
                  ))}
                </Pie>
                <Tooltip />
                <Legend />
              </PieChart>
            </ResponsiveContainer>
          </div>
        </div>

        <div className="glass-card p-6">
          <h3 className="text-base font-bold text-navy-900">Skill Development Tracker</h3>
          <div className="mt-4 h-64 w-full">
            <ResponsiveContainer width="100%" height="100%">
              <BarChart data={data?.skillDistribution || []}>
                <CartesianGrid strokeDasharray="3 3" stroke="#e2e8f0" />
                <XAxis dataKey="level" />
                <YAxis allowDecimals={false} />
                <Tooltip />
                <Bar dataKey="count" name="Skills" fill="#4F46E5" radius={[8, 8, 0, 0]} />
              </BarChart>
            </ResponsiveContainer>
          </div>
        </div>
      </div>

      {/* Completed vs Pending Milestones */}
      <div className="grid gap-6 lg:grid-cols-2">
        <div className="glass-card p-6">
          <h3 className="flex items-center gap-2 text-base font-bold text-navy-900">
            <CheckCircle2 className="h-5 w-5 text-emerald-600" /> Completed Milestones ({completedMilestones.length})
          </h3>
          <div className="mt-4 space-y-2.5">
            {completedMilestones.length === 0 ? (
              <p className="text-sm text-slate-400">No milestones marked completed yet.</p>
            ) : (
              completedMilestones.map((m) => (
                <div key={m.id} className="rounded-xl border border-emerald-200 bg-emerald-50/50 p-3.5">
                  <p className="text-xs font-bold text-emerald-700">{m.weekLabel}</p>
                  <p className="text-sm font-bold text-navy-900">{m.title}</p>
                </div>
              ))
            )}
          </div>
        </div>

        <div className="glass-card p-6">
          <h3 className="flex items-center gap-2 text-base font-bold text-navy-900">
            <Clock className="h-5 w-5 text-royal-600" /> Pending &amp; In-Progress Milestones ({pendingMilestones.length})
          </h3>
          <div className="mt-4 space-y-2.5">
            {pendingMilestones.length === 0 ? (
              <p className="text-sm text-slate-400">All milestones completed or no active roadmap yet.</p>
            ) : (
              pendingMilestones.map((m) => (
                <div key={m.id} className="flex items-center justify-between rounded-xl border border-slate-200 bg-white p-3.5">
                  <div>
                    <p className="text-xs font-bold text-indigo-600">{m.weekLabel}</p>
                    <p className="text-sm font-bold text-navy-900">{m.title}</p>
                  </div>
                  <span className="rounded-full bg-ice-100 px-2.5 py-0.5 text-[10px] font-bold text-royal-600">
                    {m.status}
                  </span>
                </div>
              ))
            )}
          </div>
        </div>
      </div>

      {/* Full Activity History */}
      <div className="glass-card p-6">
        <h3 className="flex items-center gap-2 text-base font-bold text-navy-900">
          <Activity className="h-5 w-5 text-accent-purple" /> Activity History
        </h3>
        <div className="mt-4 space-y-2">
          {(data?.recentActivities || []).map((act) => (
            <div key={act.id} className="flex flex-wrap items-center justify-between gap-2 rounded-xl bg-ice-50 px-4 py-3 text-sm">
              <div>
                <span className="mr-2 rounded bg-white px-2 py-0.5 text-[10px] font-bold text-indigo-600 border border-indigo-100">
                  {act.activityType}
                </span>
                <span className="font-semibold text-navy-900">{act.title}</span>
                {act.details && <span className="ml-2 text-xs text-slate-500">— {act.details}</span>}
              </div>
              <span className="text-xs text-slate-400">{new Date(act.createdAt).toLocaleString()}</span>
            </div>
          ))}
        </div>
      </div>
    </div>
  );
}
