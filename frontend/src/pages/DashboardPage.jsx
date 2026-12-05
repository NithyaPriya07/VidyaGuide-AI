import React, { useEffect, useState } from 'react';
import { Link } from 'react-router-dom';
import {
  UserCircle,
  Target,
  FileSearch,
  Compass,
  CheckCircle2,
  AlertTriangle,
  Sparkles,
  FileText,
  Bot,
  ArrowRight,
  Clock,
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

const MILESTONE_COLORS = ['#10B981', '#2563EB', '#CBD5E1'];

export default function DashboardPage() {
  const [data, setData] = useState(null);
  const [loading, setLoading] = useState(true);

  useEffect(() => {
    axiosClient
      .get('/dashboard')
      .then((res) => setData(res.data.data))
      .finally(() => setLoading(false));
  }, []);

  if (loading) {
    return <div className="p-8 text-center text-sm text-slate-500">Loading your personalized dashboard...</div>;
  }

  if (!data) {
    return <div className="glass-card p-8 text-center text-sm text-rose-600">Unable to load dashboard.</div>;
  }

  return (
    <div className="space-y-6">
      {/* Welcome Banner + Quick Actions */}
      <div className="gradient-navy rounded-2xl p-6 text-white shadow-lg sm:p-8">
        <div className="flex flex-col justify-between gap-6 lg:flex-row lg:items-center">
          <div>
            <span className="inline-flex items-center gap-1.5 rounded-full bg-white/15 px-3 py-1 text-xs font-semibold text-blue-100">
              <Sparkles className="h-3.5 w-3.5" /> Personalized Career Command Center
            </span>
            <h1 className="mt-3 text-2xl font-extrabold sm:text-3xl">
              Welcome back, {data.fullName}!
            </h1>
            <p className="mt-1.5 text-sm text-blue-100">
              Target Career: <span className="font-bold text-white">{data.targetCareer}</span>
            </p>
          </div>

          <div className="flex flex-wrap gap-2.5">
            <QuickAction to="/profile" icon={UserCircle} label="Update Profile" />
            <QuickAction to="/resume-builder" icon={FileText} label="Build Resume" />
            <QuickAction to="/resume-analyzer" icon={FileSearch} label="Analyze PDF" />
            <QuickAction to="/career-roadmap" icon={Compass} label="View Roadmap" />
            <QuickAction to="/mentor" icon={Bot} label="AI Mentor" />
          </div>
        </div>
      </div>

      {/* KPI Cards */}
      <div className="grid gap-4 sm:grid-cols-2 lg:grid-cols-4">
        <KpiCard
          title="Profile Completion"
          value={`${data.profileCompletion ?? 0}%`}
          sub={`${data.totalSkills ?? 0} technical skills added`}
          icon={UserCircle}
          accent="text-royal-600 bg-ice-100"
        />
        <KpiCard
          title="Latest Resume Score"
          value={data.latestResumeScore != null ? `${data.latestResumeScore}/100` : 'N/A'}
          sub={`${data.totalResumes ?? 0} resumes saved`}
          icon={FileSearch}
          accent="text-indigo-600 bg-indigo-50"
        />
        <KpiCard
          title="Role Readiness"
          value={data.skillReadinessScore != null ? `${data.skillReadinessScore}%` : 'N/A'}
          sub={`${data.missingSkills?.length ?? 0} missing skills identified`}
          icon={Target}
          accent="text-accent-purple bg-accent-soft"
        />
        <KpiCard
          title="Roadmap Progress"
          value={`${data.roadmapCompletionPercentage ?? 0}%`}
          sub={data.activeRoadmap ? data.activeRoadmap.estimatedDuration : 'No active roadmap'}
          icon={Compass}
          accent="text-emerald-600 bg-emerald-50"
        />
      </div>

      {/* Charts Row */}
      <div className="grid gap-6 lg:grid-cols-12">
        <div className="glass-card p-6 lg:col-span-7">
          <h2 className="text-base font-bold text-navy-900">Skill Proficiency Distribution</h2>
          <p className="text-xs text-slate-500">Breakdown of your technical stack by mastery level</p>
          <div className="mt-4 h-64 w-full">
            <ResponsiveContainer width="100%" height="100%">
              <BarChart data={data.skillDistribution || []}>
                <CartesianGrid strokeDasharray="3 3" stroke="#e2e8f0" />
                <XAxis dataKey="level" />
                <YAxis allowDecimals={false} />
                <Tooltip />
                <Bar dataKey="count" name="Skills" fill="#2563EB" radius={[8, 8, 0, 0]} />
              </BarChart>
            </ResponsiveContainer>
          </div>
        </div>

        <div className="glass-card p-6 lg:col-span-5">
          <h2 className="text-base font-bold text-navy-900">Roadmap Milestone Breakdown</h2>
          <p className="text-xs text-slate-500">Completed vs In Progress vs Pending milestones</p>
          <div className="mt-4 h-64 w-full">
            <ResponsiveContainer width="100%" height="100%">
              <PieChart>
                <Pie
                  data={data.milestoneStats || []}
                  dataKey="value"
                  nameKey="name"
                  innerRadius={50}
                  outerRadius={80}
                  paddingAngle={4}
                >
                  {(data.milestoneStats || []).map((_, idx) => (
                    <Cell key={idx} fill={MILESTONE_COLORS[idx % MILESTONE_COLORS.length]} />
                  ))}
                </Pie>
                <Tooltip />
                <Legend />
              </PieChart>
            </ResponsiveContainer>
          </div>
        </div>
      </div>

      {/* Strengths, Weaknesses & Missing Skills */}
      <div className="grid gap-6 lg:grid-cols-3">
        <div className="glass-card p-6">
          <h3 className="flex items-center gap-2 text-base font-bold text-navy-900">
            <CheckCircle2 className="h-5 w-5 text-emerald-600" /> Resume Strengths
          </h3>
          <ul className="mt-3 space-y-2 text-xs text-slate-700">
            {data.strengths?.length ? (
              data.strengths.slice(0, 4).map((s, i) => (
                <li key={i} className="rounded-xl bg-emerald-50/70 px-3.5 py-2.5">
                  {s}
                </li>
              ))
            ) : (
              <li className="text-slate-400">Analyze a PDF resume to surface your strengths.</li>
            )}
          </ul>
        </div>

        <div className="glass-card p-6">
          <h3 className="flex items-center gap-2 text-base font-bold text-navy-900">
            <AlertTriangle className="h-5 w-5 text-amber-600" /> Areas to Improve
          </h3>
          <ul className="mt-3 space-y-2 text-xs text-slate-700">
            {data.weaknesses?.length ? (
              data.weaknesses.slice(0, 4).map((w, i) => (
                <li key={i} className="rounded-xl bg-amber-50/80 px-3.5 py-2.5">
                  {w}
                </li>
              ))
            ) : (
              <li className="text-slate-400">Analyze a PDF resume to uncover improvement areas.</li>
            )}
          </ul>
        </div>

        <div className="glass-card p-6">
          <div className="flex items-center justify-between">
            <h3 className="flex items-center gap-2 text-base font-bold text-navy-900">
              <Target className="h-5 w-5 text-indigo-600" /> Missing Skills
            </h3>
            <Link to="/skill-gap" className="text-xs font-semibold text-royal-600 hover:underline">
              View All
            </Link>
          </div>
          <div className="mt-3 space-y-2">
            {data.missingSkills?.length ? (
              data.missingSkills.slice(0, 4).map((m, i) => (
                <div key={i} className="flex items-center justify-between rounded-xl bg-ice-50 px-3.5 py-2.5 text-xs">
                  <span className="font-bold text-navy-900">{m.name}</span>
                  <span className="rounded-full bg-white px-2 py-0.5 text-[10px] font-semibold text-indigo-600 border border-indigo-100">
                    {m.level}
                  </span>
                </div>
              ))
            ) : (
              <p className="text-xs text-slate-400">Run Skill Gap Analysis to identify priority skills.</p>
            )}
          </div>
        </div>
      </div>

      {/* Weekly Learning Goals & Recent Activities */}
      <div className="grid gap-6 lg:grid-cols-12">
        <div className="glass-card p-6 lg:col-span-6">
          <div className="flex items-center justify-between">
            <h3 className="flex items-center gap-2 text-base font-bold text-navy-900">
              <Clock className="h-5 w-5 text-royal-600" /> Weekly Learning Goals
            </h3>
            <Link to="/career-roadmap" className="inline-flex items-center gap-1 text-xs font-semibold text-royal-600 hover:underline">
              Open Roadmap <ArrowRight className="h-3.5 w-3.5" />
            </Link>
          </div>
          <div className="mt-4 space-y-3">
            {data.weeklyLearningGoals?.length ? (
              data.weeklyLearningGoals.map((g) => (
                <div key={g.id} className="rounded-xl border border-slate-200 bg-white p-4">
                  <div className="flex items-center justify-between gap-2">
                    <span className="rounded bg-navy-900 px-2 py-0.5 text-[10px] font-bold text-white">
                      {g.weekLabel}
                    </span>
                    <span className="text-[11px] font-semibold text-indigo-600">{g.status}</span>
                  </div>
                  <p className="mt-1.5 text-sm font-bold text-navy-900">{g.title}</p>
                  <p className="mt-1 text-xs text-slate-500">{g.description}</p>
                </div>
              ))
            ) : (
              <p className="text-sm text-slate-400">Generate a Career Roadmap to populate your weekly learning goals.</p>
            )}
          </div>
        </div>

        <div className="glass-card p-6 lg:col-span-6">
          <div className="flex items-center justify-between">
            <h3 className="flex items-center gap-2 text-base font-bold text-navy-900">
              <Activity className="h-5 w-5 text-accent-purple" /> Recent Career Activities
            </h3>
            <Link to="/progress" className="inline-flex items-center gap-1 text-xs font-semibold text-royal-600 hover:underline">
              Full Tracker <ArrowRight className="h-3.5 w-3.5" />
            </Link>
          </div>
          <div className="mt-4 space-y-2.5 max-h-80 overflow-y-auto pr-1">
            {data.recentActivities?.length ? (
              data.recentActivities.slice(0, 8).map((act) => (
                <div key={act.id} className="flex items-start justify-between gap-3 rounded-xl bg-ice-50/70 px-4 py-3">
                  <div>
                    <p className="text-xs font-bold text-navy-900">{act.title}</p>
                    {act.details && <p className="mt-0.5 text-[11px] text-slate-600">{act.details}</p>}
                  </div>
                  <span className="shrink-0 text-[10px] text-slate-400">
                    {new Date(act.createdAt).toLocaleDateString()}
                  </span>
                </div>
              ))
            ) : (
              <p className="text-sm text-slate-400">No recent activity logged yet.</p>
            )}
          </div>
        </div>
      </div>
    </div>
  );
}

function QuickAction({ to, icon: Icon, label }) {
  return (
    <Link
      to={to}
      className="inline-flex items-center gap-1.5 rounded-xl bg-white/15 px-3.5 py-2 text-xs font-semibold text-white backdrop-blur transition hover:bg-white/25"
    >
      <Icon className="h-3.5 w-3.5" />
      {label}
    </Link>
  );
}

function KpiCard({ title, value, sub, icon: Icon, accent }) {
  return (
    <div className="glass-card p-5">
      <div className="flex items-center justify-between">
        <span className="text-xs font-semibold uppercase tracking-wide text-slate-500">{title}</span>
        <div className={`flex h-9 w-9 items-center justify-center rounded-xl ${accent}`}>
          <Icon className="h-4 w-4" />
        </div>
      </div>
      <p className="mt-3 text-3xl font-extrabold text-navy-900">{value}</p>
      <p className="mt-1 truncate text-xs text-slate-500">{sub}</p>
    </div>
  );
}
