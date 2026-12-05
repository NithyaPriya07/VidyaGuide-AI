import React, { useEffect, useState } from 'react';
import { useNavigate } from 'react-router-dom';
import {
  Target,
  CheckCircle2,
  Plus,
  Trash2,
  BarChart3,
  Compass,
  Sparkles,
  AlertCircle,
} from 'lucide-react';
import axiosClient from '../api/axiosClient';
import { useAuth } from '../context/AuthContext';

const PRESET_GOALS = [
  { role: 'Full Stack Developer', tag: 'Web & APIs' },
  { role: 'Java Developer', tag: 'Enterprise Backend' },
  { role: 'Python Developer', tag: 'Automation & Backend' },
  { role: 'Data Scientist', tag: 'Analytics & ML' },
  { role: 'AI/ML Engineer', tag: 'LLMs & Deep Learning' },
  { role: 'Software Engineer', tag: 'Core CS & Systems' },
  { role: 'Cloud Engineer', tag: 'AWS / Azure / DevOps' },
  { role: 'Cybersecurity Analyst', tag: 'AppSec & SOC' },
  { role: 'UI/UX Designer', tag: 'Product Design' },
];

export default function CareerGoalsPage() {
  const { refreshUser } = useAuth();
  const navigate = useNavigate();
  const [goals, setGoals] = useState([]);
  const [selectedRole, setSelectedRole] = useState('Full Stack Developer');
  const [isCustom, setIsCustom] = useState(false);
  const [customRole, setCustomRole] = useState('');
  const [currentLevel, setCurrentLevel] = useState('FRESHER');
  const [timelineMonths, setTimelineMonths] = useState(6);
  const [motivation, setMotivation] = useState('');
  const [saving, setSaving] = useState(false);
  const [banner, setBanner] = useState({ type: '', text: '' });

  const loadGoals = async () => {
    try {
      const res = await axiosClient.get('/career-goals');
      setGoals(res.data.data || []);
    } catch {
      // Ignore
    }
  };

  useEffect(() => {
    loadGoals();
  }, []);

  const handleCreateGoal = async (e) => {
    e.preventDefault();
    const role = isCustom ? customRole.trim() : selectedRole;
    if (!role) {
      setBanner({ type: 'error', text: 'Please enter a career role.' });
      return;
    }
    setSaving(true);
    setBanner({ type: '', text: '' });
    try {
      await axiosClient.post('/career-goals', {
        targetRole: role,
        isCustom,
        currentLevel,
        timelineMonths: Number(timelineMonths) || 6,
        motivation,
      });
      await loadGoals();
      await refreshUser();
      setCustomRole('');
      setMotivation('');
      setBanner({ type: 'success', text: `Active career goal set to "${role}".` });
    } catch (err) {
      setBanner({ type: 'error', text: err.response?.data?.message || 'Could not save career goal.' });
    } finally {
      setSaving(false);
    }
  };

  const handleActivate = async (id) => {
    await axiosClient.put(`/career-goals/${id}/activate`);
    await loadGoals();
    await refreshUser();
  };

  const handleDelete = async (id) => {
    await axiosClient.delete(`/career-goals/${id}`);
    await loadGoals();
  };

  return (
    <div className="space-y-6">
      <div className="glass-card p-6">
        <h1 className="text-2xl font-bold text-navy-900">Career Goal Setting</h1>
        <p className="text-sm text-slate-500">
          Choose a target career track or define a custom role to anchor your skill gap analysis and personalized roadmap.
        </p>
      </div>

      {banner.text && (
        <div
          className={`flex items-center gap-2 rounded-xl px-4 py-3 text-sm ${
            banner.type === 'success'
              ? 'border border-emerald-200 bg-emerald-50 text-emerald-700'
              : 'border border-rose-200 bg-rose-50 text-rose-700'
          }`}
        >
          {banner.type === 'success' ? <CheckCircle2 className="h-4 w-4" /> : <AlertCircle className="h-4 w-4" />}
          <span>{banner.text}</span>
        </div>
      )}

      <div className="grid gap-6 lg:grid-cols-12">
        {/* Form */}
        <form onSubmit={handleCreateGoal} className="glass-card space-y-5 p-6 lg:col-span-7">
          <h2 className="text-lg font-bold text-navy-900">Select or Customize Your Target Role</h2>

          <div className="grid gap-2.5 sm:grid-cols-3">
            {PRESET_GOALS.map((g) => {
              const active = !isCustom && selectedRole === g.role;
              return (
                <button
                  key={g.role}
                  type="button"
                  onClick={() => {
                    setIsCustom(false);
                    setSelectedRole(g.role);
                  }}
                  className={`rounded-xl border p-3 text-left transition ${
                    active
                      ? 'border-royal-600 bg-ice-100 ring-2 ring-royal-500/20'
                      : 'border-slate-200 bg-white hover:border-royal-400'
                  }`}
                >
                  <p className="text-xs font-bold text-navy-900">{g.role}</p>
                  <p className="mt-0.5 text-[11px] text-indigo-600">{g.tag}</p>
                </button>
              );
            })}
          </div>

          <div className="rounded-xl border border-slate-200 bg-ice-50/70 p-4">
            <label className="flex cursor-pointer items-center gap-2 text-sm font-semibold text-navy-900">
              <input type="checkbox" checked={isCustom} onChange={(e) => setIsCustom(e.target.checked)} />
              Or define a Custom Career Goal
            </label>
            {isCustom && (
              <input
                type="text"
                required
                value={customRole}
                onChange={(e) => setCustomRole(e.target.value)}
                placeholder="e.g. Site Reliability Engineer, Blockchain Developer"
                className="mt-3 w-full rounded-xl border border-slate-200 bg-white px-3.5 py-2.5 text-sm outline-none focus:border-royal-500"
              />
            )}
          </div>

          <div className="grid gap-4 sm:grid-cols-2">
            <div>
              <label className="mb-1 block text-xs font-semibold uppercase text-slate-600">Current Level</label>
              <select
                value={currentLevel}
                onChange={(e) => setCurrentLevel(e.target.value)}
                className="w-full rounded-xl border border-slate-200 bg-white px-3.5 py-2.5 text-sm"
              >
                <option value="STUDENT">Student</option>
                <option value="FRESHER">Fresher / Graduate</option>
                <option value="JUNIOR">Junior (1-2 yrs)</option>
                <option value="MID">Mid-Level (3-5 yrs)</option>
                <option value="SENIOR">Senior (5+ yrs)</option>
              </select>
            </div>
            <div>
              <label className="mb-1 block text-xs font-semibold uppercase text-slate-600">Target Timeline (Months)</label>
              <input
                type="number"
                min={1}
                max={36}
                value={timelineMonths}
                onChange={(e) => setTimelineMonths(e.target.value)}
                className="w-full rounded-xl border border-slate-200 bg-white px-3.5 py-2.5 text-sm outline-none focus:border-royal-500"
              />
            </div>
          </div>

          <div>
            <label className="mb-1 block text-xs font-semibold uppercase text-slate-600">Career Motivation / Notes</label>
            <textarea
              rows={2}
              value={motivation}
              onChange={(e) => setMotivation(e.target.value)}
              placeholder="What outcomes do you want to achieve in this role?"
              className="w-full rounded-xl border border-slate-200 bg-white px-3.5 py-2.5 text-sm outline-none focus:border-royal-500"
            />
          </div>

          <button
            type="submit"
            disabled={saving}
            className="gradient-navy inline-flex items-center gap-2 rounded-xl px-6 py-2.5 text-sm font-semibold text-white shadow hover:opacity-95 disabled:opacity-60"
          >
            <Plus className="h-4 w-4" /> {saving ? 'Saving Goal...' : 'Set as Active Career Goal'}
          </button>
        </form>

        {/* Saved Goals */}
        <div className="space-y-4 lg:col-span-5">
          <div className="glass-card p-6">
            <h2 className="flex items-center gap-2 text-lg font-bold text-navy-900">
              <Target className="h-5 w-5 text-royal-600" /> Your Career Goals ({goals.length})
            </h2>

            {goals.length === 0 ? (
              <p className="mt-4 text-sm text-slate-500">No career goals saved yet. Choose a role on the left.</p>
            ) : (
              <div className="mt-4 space-y-3">
                {goals.map((g) => (
                  <div
                    key={g.id}
                    className={`rounded-xl border p-4 transition ${
                      g.active ? 'border-royal-600 bg-ice-100/70' : 'border-slate-200 bg-white'
                    }`}
                  >
                    <div className="flex items-start justify-between gap-2">
                      <div>
                        <div className="flex items-center gap-2">
                          <h3 className="font-bold text-navy-900">{g.targetRole}</h3>
                          {g.active && (
                            <span className="rounded-full bg-emerald-100 px-2.5 py-0.5 text-[10px] font-bold uppercase text-emerald-700">
                              Active
                            </span>
                          )}
                        </div>
                        <p className="mt-1 text-xs text-slate-500">
                          Level: {g.currentLevel} &middot; Timeline: {g.timelineMonths} months
                        </p>
                        {g.skillGap && (
                          <p className="mt-1 text-xs font-semibold text-indigo-600">
                            Readiness Score: {g.skillGap.readinessScore}%
                          </p>
                        )}
                      </div>
                      <button type="button" onClick={() => handleDelete(g.id)} className="text-slate-400 hover:text-rose-600">
                        <Trash2 className="h-4 w-4" />
                      </button>
                    </div>

                    <div className="mt-3 flex flex-wrap gap-2">
                      {!g.active && (
                        <button
                          type="button"
                          onClick={() => handleActivate(g.id)}
                          className="rounded-lg border border-slate-200 bg-white px-3 py-1.5 text-xs font-semibold text-navy-900 hover:border-royal-500"
                        >
                          Set Active
                        </button>
                      )}
                      <button
                        type="button"
                        onClick={() => navigate('/skill-gap')}
                        className="inline-flex items-center gap-1 rounded-lg bg-royal-600 px-3 py-1.5 text-xs font-semibold text-white hover:bg-royal-500"
                      >
                        <BarChart3 className="h-3.5 w-3.5" /> Skill Gap
                      </button>
                      <button
                        type="button"
                        onClick={() => navigate('/career-roadmap')}
                        className="inline-flex items-center gap-1 rounded-lg bg-accent-soft px-3 py-1.5 text-xs font-semibold text-accent-purple hover:bg-purple-200/70"
                      >
                        <Compass className="h-3.5 w-3.5" /> Roadmap
                      </button>
                    </div>
                  </div>
                ))}
              </div>
            )}
          </div>
        </div>
      </div>
    </div>
  );
}
