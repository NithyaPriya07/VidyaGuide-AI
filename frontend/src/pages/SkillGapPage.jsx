import React, { useEffect, useState } from 'react';
import { Link } from 'react-router-dom';
import {
  BarChart3,
  Sparkles,
  CheckCircle2,
  AlertTriangle,
  Layers,
  AlertCircle,
  Target,
  FolderGit2,
} from 'lucide-react';
import {
  BarChart,
  Bar,
  XAxis,
  YAxis,
  CartesianGrid,
  Tooltip,
  Legend,
  ResponsiveContainer,
  PieChart,
  Pie,
  Cell,
} from 'recharts';
import axiosClient from '../api/axiosClient';

const PIE_COLORS = ['#10B981', '#6366F1'];

export default function SkillGapPage() {
  const [goals, setGoals] = useState([]);
  const [selectedGoalId, setSelectedGoalId] = useState('');
  const [goalData, setGoalData] = useState(null);
  const [analyzing, setAnalyzing] = useState(false);
  const [error, setError] = useState('');

  const loadGoals = async () => {
    try {
      const res = await axiosClient.get('/career-goals');
      const list = res.data.data || [];
      setGoals(list);
      const active = list.find((g) => g.active) || list[0];
      if (active) {
        setSelectedGoalId(String(active.id));
        setGoalData(active);
      }
    } catch {
      // Ignore
    }
  };

  useEffect(() => {
    loadGoals();
  }, []);

  const handleGoalChange = (id) => {
    setSelectedGoalId(id);
    const found = goals.find((g) => String(g.id) === String(id));
    setGoalData(found || null);
  };

  const handleRunAnalysis = async () => {
    setError('');
    setAnalyzing(true);
    try {
      const res = await axiosClient.post(`/career-goals/analyze-skill-gap?goalId=${selectedGoalId}`);
      const updated = res.data.data;
      setGoalData(updated);
      setGoals((prev) => prev.map((g) => (g.id === updated.id ? updated : g)));
    } catch (err) {
      setError(err.response?.data?.message || 'Skill gap analysis failed. Ensure GEMINI_API_KEY is configured.');
    } finally {
      setAnalyzing(false);
    }
  };

  const gap = goalData?.skillGap;
  const pieData = gap
    ? [
        { name: 'Matched Skills', value: gap.matchedSkills?.length || 0 },
        { name: 'Missing Skills', value: gap.missingSkills?.length || 0 },
      ]
    : [];

  return (
    <div className="space-y-6">
      <div className="glass-card flex flex-wrap items-center justify-between gap-4 p-6">
        <div>
          <h1 className="text-2xl font-bold text-navy-900">AI Skill Gap Analyzer</h1>
          <p className="text-sm text-slate-500">
            Compare your technical profile against target role requirements and get a prioritized learning plan.
          </p>
        </div>

        {goals.length > 0 ? (
          <div className="flex flex-wrap items-center gap-3">
            <select
              value={selectedGoalId}
              onChange={(e) => handleGoalChange(e.target.value)}
              className="rounded-xl border border-slate-200 bg-white px-4 py-2.5 text-sm font-semibold text-navy-900"
            >
              {goals.map((g) => (
                <option key={g.id} value={g.id}>
                  {g.targetRole} {g.active ? '(Active)' : ''}
                </option>
              ))}
            </select>
            <button
              type="button"
              disabled={analyzing}
              onClick={handleRunAnalysis}
              className="gradient-navy inline-flex items-center gap-2 rounded-xl px-5 py-2.5 text-sm font-semibold text-white shadow hover:opacity-95 disabled:opacity-60"
            >
              <Sparkles className="h-4 w-4" />
              {analyzing ? 'Analyzing with Gemini...' : gap ? 'Re-run Skill Gap AI' : 'Run Skill Gap Analysis'}
            </button>
          </div>
        ) : (
          <Link
            to="/career-goals"
            className="gradient-navy inline-flex items-center gap-2 rounded-xl px-5 py-2.5 text-sm font-semibold text-white"
          >
            <Target className="h-4 w-4" /> Set a Career Goal First
          </Link>
        )}
      </div>

      {error && (
        <div className="flex items-center gap-2 rounded-xl border border-rose-200 bg-rose-50 px-4 py-3 text-sm text-rose-700">
          <AlertCircle className="h-4 w-4 shrink-0" />
          <span>{error}</span>
        </div>
      )}

      {!gap ? (
        <div className="glass-card p-12 text-center">
          <BarChart3 className="mx-auto h-10 w-10 text-royal-600" />
          <h2 className="mt-3 text-lg font-bold text-navy-900">No Skill Gap Report Yet</h2>
          <p className="mt-1 text-sm text-slate-500">
            Select your target career goal above and click &ldquo;Run Skill Gap Analysis&rdquo; to evaluate your readiness.
          </p>
        </div>
      ) : (
        <>
          {/* Summary + Charts */}
          <div className="grid gap-6 lg:grid-cols-12">
            <div className="glass-card flex flex-col justify-between p-6 lg:col-span-4">
              <div>
                <span className="inline-block rounded-full bg-accent-soft px-3 py-1 text-xs font-semibold text-accent-purple">
                  {gap.targetRole}
                </span>
                <div className="mt-4 flex items-baseline gap-2">
                  <span className="text-5xl font-extrabold text-navy-900">{gap.readinessScore}%</span>
                  <span className="text-sm font-medium text-slate-500">Role Readiness</span>
                </div>
                <p className="mt-3 text-sm leading-relaxed text-slate-600">{gap.summary}</p>
              </div>
              <div className="mt-6 h-44 w-full">
                <ResponsiveContainer width="100%" height="100%">
                  <PieChart>
                    <Pie data={pieData} dataKey="value" nameKey="name" innerRadius={42} outerRadius={68} paddingAngle={4}>
                      {pieData.map((_, idx) => (
                        <Cell key={idx} fill={PIE_COLORS[idx % PIE_COLORS.length]} />
                      ))}
                    </Pie>
                    <Tooltip />
                    <Legend />
                  </PieChart>
                </ResponsiveContainer>
              </div>
            </div>

            <div className="glass-card p-6 lg:col-span-8">
              <h2 className="text-base font-bold text-navy-900">Competency Coverage vs Target Role Benchmark</h2>
              <div className="mt-4 h-72 w-full">
                <ResponsiveContainer width="100%" height="100%">
                  <BarChart data={gap.categoryBreakdown || []}>
                    <CartesianGrid strokeDasharray="3 3" stroke="#e2e8f0" />
                    <XAxis dataKey="category" tick={{ fontSize: 11 }} />
                    <YAxis domain={[0, 100]} />
                    <Tooltip />
                    <Legend />
                    <Bar dataKey="userCoverage" name="Your Current Coverage %" fill="#2563EB" radius={[6, 6, 0, 0]} />
                    <Bar dataKey="requiredLevel" name="Target Benchmark %" fill="#7C3AED" radius={[6, 6, 0, 0]} />
                  </BarChart>
                </ResponsiveContainer>
              </div>
            </div>
          </div>

          {/* Matched vs Missing */}
          <div className="grid gap-6 lg:grid-cols-12">
            {/* Matched Skills */}
            <div className="glass-card p-6 lg:col-span-5">
              <h2 className="flex items-center gap-2 text-lg font-bold text-navy-900">
                <CheckCircle2 className="h-5 w-5 text-emerald-600" /> Skills You Already Possess ({gap.matchedSkills?.length || 0})
              </h2>
              <div className="mt-4 space-y-3">
                {(gap.matchedSkills || []).map((s, idx) => (
                  <div key={idx} className="rounded-xl border border-emerald-100 bg-emerald-50/50 p-4">
                    <div className="flex items-center justify-between gap-2">
                      <span className="font-bold text-navy-900">{s.name}</span>
                      <span className="rounded-full bg-white px-2.5 py-0.5 text-[11px] font-semibold text-emerald-700 border border-emerald-200">
                        {s.userLevel} / Req: {s.requiredLevel}
                      </span>
                    </div>
                    {s.notes && <p className="mt-1.5 text-xs text-slate-600">{s.notes}</p>}
                  </div>
                ))}
              </div>
            </div>

            {/* Missing Skills in Learning Order */}
            <div className="glass-card p-6 lg:col-span-7">
              <h2 className="flex items-center gap-2 text-lg font-bold text-navy-900">
                <AlertTriangle className="h-5 w-5 text-amber-600" /> Missing Skills &amp; Recommended Learning Order ({gap.missingSkills?.length || 0})
              </h2>
              <div className="mt-4 space-y-4">
                {[...(gap.missingSkills || [])]
                  .sort((a, b) => (a.learnOrder || 99) - (b.learnOrder || 99))
                  .map((m, idx) => (
                    <div key={idx} className="rounded-xl border border-slate-200 bg-white p-4 shadow-sm">
                      <div className="flex flex-wrap items-center justify-between gap-2">
                        <div className="flex items-center gap-2.5">
                          <span className="flex h-7 w-7 items-center justify-center rounded-lg bg-navy-900 text-xs font-bold text-white">
                            #{m.learnOrder || idx + 1}
                          </span>
                          <h3 className="font-bold text-navy-900">{m.name}</h3>
                        </div>
                        <span className="inline-flex items-center gap-1 rounded-full bg-ice-100 px-3 py-1 text-[11px] font-bold text-indigo-600">
                          <Layers className="h-3 w-3" /> {m.level}
                        </span>
                      </div>

                      <p className="mt-2 text-sm text-slate-600">{m.importance}</p>

                      {m.practicalProjects?.length > 0 && (
                        <div className="mt-3 rounded-lg bg-ice-50 p-3">
                          <p className="flex items-center gap-1.5 text-xs font-bold uppercase text-royal-600">
                            <FolderGit2 className="h-3.5 w-3.5" /> Practical Project Ideas
                          </p>
                          <ul className="mt-1.5 list-disc space-y-1 pl-4 text-xs text-slate-700">
                            {m.practicalProjects.map((proj, pIdx) => (
                              <li key={pIdx}>{proj}</li>
                            ))}
                          </ul>
                        </div>
                      )}
                    </div>
                  ))}
              </div>
            </div>
          </div>
        </>
      )}
    </div>
  );
}
