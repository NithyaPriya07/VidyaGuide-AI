import React, { useEffect, useState } from 'react';
import {
  Compass,
  Sparkles,
  CheckCircle2,
  Clock,
  Circle,
  Code2,
  FolderGit2,
  MessageSquare,
  Trash2,
  AlertCircle,
  Trophy,
} from 'lucide-react';
import axiosClient from '../api/axiosClient';
import { useAuth } from '../context/AuthContext';

export default function CareerRoadmapPage() {
  const { user } = useAuth();
  const [roadmaps, setRoadmaps] = useState([]);
  const [selected, setSelected] = useState(null);
  const [targetRole, setTargetRole] = useState(user?.targetJobRole || 'Full Stack Developer');
  const [generating, setGenerating] = useState(false);
  const [error, setError] = useState('');

  const loadRoadmaps = async (selectId = null) => {
    try {
      const res = await axiosClient.get('/roadmaps');
      const list = res.data.data || [];
      setRoadmaps(list);
      if (selectId) {
        const found = list.find((r) => r.id === selectId);
        if (found) setSelected(found);
      } else if (list.length > 0 && !selected) {
        setSelected(list[0]);
      } else if (list.length === 0) {
        setSelected(null);
      }
    } catch {
      // Ignore
    }
  };

  useEffect(() => {
    loadRoadmaps();
  }, []);

  const handleGenerate = async (e) => {
    e.preventDefault();
    setError('');
    setGenerating(true);
    try {
      const res = await axiosClient.post('/roadmaps/generate', { targetRole });
      const created = res.data.data;
      setSelected(created);
      await loadRoadmaps(created.id);
    } catch (err) {
      setError(err.response?.data?.message || 'Failed to generate career roadmap. Ensure GEMINI_API_KEY is configured.');
    } finally {
      setGenerating(false);
    }
  };

  const handleStatusChange = async (milestoneId, status) => {
    try {
      const res = await axiosClient.patch(`/roadmaps/milestones/${milestoneId}/status`, { status });
      const updated = res.data.data;
      setSelected(updated);
      setRoadmaps((prev) => prev.map((r) => (r.id === updated.id ? updated : r)));
    } catch (err) {
      setError(err.response?.data?.message || 'Failed to update milestone status.');
    }
  };

  const handleDelete = async (id) => {
    await axiosClient.delete(`/roadmaps/${id}`);
    setSelected(null);
    await loadRoadmaps();
  };

  // Group milestones by phase
  const groupedPhases = (selected?.milestones || []).reduce((acc, m) => {
    const key = `${m.phaseNumber}-${m.phaseTitle}`;
    if (!acc[key]) acc[key] = { phaseNumber: m.phaseNumber, phaseTitle: m.phaseTitle, items: [] };
    acc[key].items.push(m);
    return acc;
  }, {});

  return (
    <div className="space-y-6">
      <div className="glass-card p-6">
        <div className="flex flex-wrap items-center justify-between gap-4">
          <div>
            <h1 className="text-2xl font-bold text-navy-900">Personalized AI Career Roadmap</h1>
            <p className="text-sm text-slate-500">
              Structured learning phases, weekly milestones, hands-on projects, and interview prep built around your profile.
            </p>
          </div>
          <form onSubmit={handleGenerate} className="flex flex-wrap items-center gap-2.5">
            <input
              type="text"
              required
              value={targetRole}
              onChange={(e) => setTargetRole(e.target.value)}
              placeholder="Target Role"
              className="rounded-xl border border-slate-200 bg-white px-3.5 py-2.5 text-sm text-navy-900 outline-none focus:border-royal-500"
            />
            <button
              type="submit"
              disabled={generating}
              className="gradient-navy inline-flex items-center gap-2 rounded-xl px-5 py-2.5 text-sm font-semibold text-white shadow hover:opacity-95 disabled:opacity-60"
            >
              <Sparkles className="h-4 w-4" />
              {generating ? 'Generating Roadmap...' : 'Generate AI Roadmap'}
            </button>
          </form>
        </div>

        {error && (
          <div className="mt-4 flex items-center gap-2 rounded-xl border border-rose-200 bg-rose-50 px-4 py-3 text-sm text-rose-700">
            <AlertCircle className="h-4 w-4 shrink-0" />
            <span>{error}</span>
          </div>
        )}

        {roadmaps.length > 0 && (
          <div className="mt-4 flex flex-wrap gap-2">
            {roadmaps.map((r) => (
              <div
                key={r.id}
                className={`flex items-center gap-2 rounded-xl border px-3.5 py-2 text-xs font-semibold ${
                  selected?.id === r.id
                    ? 'border-royal-600 bg-royal-600 text-white'
                    : 'border-slate-200 bg-white text-navy-900'
                }`}
              >
                <button type="button" onClick={() => setSelected(r)}>
                  {r.targetRole} ({r.completionPercentage}%)
                </button>
                <button type="button" onClick={() => handleDelete(r.id)} className="opacity-75 hover:opacity-100">
                  <Trash2 className="h-3.5 w-3.5" />
                </button>
              </div>
            ))}
          </div>
        )}
      </div>

      {!selected ? (
        <div className="glass-card p-12 text-center">
          <Compass className="mx-auto h-10 w-10 text-royal-600" />
          <h2 className="mt-3 text-lg font-bold text-navy-900">No Career Roadmap Yet</h2>
          <p className="mt-1 text-sm text-slate-500">
            Click &ldquo;Generate AI Roadmap&rdquo; above to create a personalized week-by-week plan.
          </p>
        </div>
      ) : (
        <>
          {/* Roadmap Summary */}
          <div className="glass-card grid gap-6 p-6 lg:grid-cols-12">
            <div className="lg:col-span-8">
              <div className="flex flex-wrap items-center gap-2">
                <span className="rounded-full bg-ice-100 px-3 py-1 text-xs font-bold text-royal-600">
                  {selected.targetRole}
                </span>
                <span className="rounded-full bg-accent-soft px-3 py-1 text-xs font-bold text-accent-purple">
                  Duration: {selected.estimatedDuration}
                </span>
              </div>
              <h2 className="mt-3 text-xl font-bold text-navy-900">{selected.title}</h2>
              <p className="mt-2 text-sm leading-relaxed text-slate-600">{selected.summary}</p>
            </div>

            <div className="flex flex-col justify-center rounded-2xl bg-ice-50 p-5 border border-ice-100 lg:col-span-4">
              <div className="flex items-center justify-between text-sm font-bold text-navy-900">
                <span>Roadmap Completion</span>
                <span className="text-royal-600">{selected.completionPercentage}%</span>
              </div>
              <div className="mt-2.5 h-3 w-full overflow-hidden rounded-full bg-slate-200">
                <div
                  className="h-full rounded-full bg-gradient-to-r from-royal-600 via-indigo-600 to-accent-purple transition-all"
                  style={{ width: `${selected.completionPercentage}%` }}
                />
              </div>
              <p className="mt-2 text-xs text-slate-500">
                {selected.milestones?.filter((m) => m.status === 'COMPLETED').length || 0} of{' '}
                {selected.milestones?.length || 0} milestones completed
              </p>
            </div>
          </div>

          {/* Outcomes, Coding & Interview Prep */}
          <div className="grid gap-4 md:grid-cols-3">
            <PrepCard title="Expected Outcomes" icon={Trophy} items={selected.expectedOutcomes} />
            <PrepCard title="Coding Practice Plan" icon={Code2} items={selected.codingPractice} />
            <PrepCard title="Interview Preparation" icon={MessageSquare} items={selected.interviewPrep} />
          </div>

          {/* Phases & Milestones */}
          <div className="space-y-6">
            {Object.values(groupedPhases).map((phase) => (
              <div key={phase.phaseNumber} className="glass-card p-6">
                <h3 className="text-lg font-bold text-navy-900">{phase.phaseTitle}</h3>
                <div className="mt-4 space-y-4">
                  {phase.items.map((m) => (
                    <div
                      key={m.id}
                      className={`rounded-2xl border p-5 transition ${
                        m.status === 'COMPLETED'
                          ? 'border-emerald-200 bg-emerald-50/40'
                          : m.status === 'IN_PROGRESS'
                          ? 'border-royal-300 bg-ice-50/80'
                          : 'border-slate-200 bg-white'
                      }`}
                    >
                      <div className="flex flex-wrap items-start justify-between gap-4">
                        <div>
                          <span className="inline-block rounded-lg bg-navy-900 px-2.5 py-1 text-[11px] font-bold text-white">
                            {m.weekLabel}
                          </span>
                          <h4 className="mt-2 text-base font-bold text-navy-900">{m.title}</h4>
                          <p className="mt-1 text-sm text-slate-600">{m.description}</p>
                        </div>

                        <div className="flex flex-wrap gap-1.5">
                          <StatusButton
                            label="Pending"
                            active={m.status === 'PENDING'}
                            icon={Circle}
                            onClick={() => handleStatusChange(m.id, 'PENDING')}
                          />
                          <StatusButton
                            label="In Progress"
                            active={m.status === 'IN_PROGRESS'}
                            icon={Clock}
                            onClick={() => handleStatusChange(m.id, 'IN_PROGRESS')}
                          />
                          <StatusButton
                            label="Completed"
                            active={m.status === 'COMPLETED'}
                            icon={CheckCircle2}
                            onClick={() => handleStatusChange(m.id, 'COMPLETED')}
                          />
                        </div>
                      </div>

                      {m.technologies?.length > 0 && (
                        <div className="mt-3 flex flex-wrap gap-1.5">
                          {m.technologies.map((tech, i) => (
                            <span key={i} className="rounded-full bg-ice-100 px-2.5 py-0.5 text-xs font-semibold text-indigo-600">
                              {tech}
                            </span>
                          ))}
                        </div>
                      )}

                      <div className="mt-4 grid gap-3 text-xs md:grid-cols-3">
                        {m.practicalProject && (
                          <div className="rounded-xl bg-white/90 p-3 border border-slate-100">
                            <p className="flex items-center gap-1 font-bold text-royal-600">
                              <FolderGit2 className="h-3.5 w-3.5" /> Practical Project
                            </p>
                            <p className="mt-1 text-slate-600">{m.practicalProject}</p>
                          </div>
                        )}
                        {m.codingPractice && (
                          <div className="rounded-xl bg-white/90 p-3 border border-slate-100">
                            <p className="flex items-center gap-1 font-bold text-indigo-600">
                              <Code2 className="h-3.5 w-3.5" /> Coding Practice
                            </p>
                            <p className="mt-1 text-slate-600">{m.codingPractice}</p>
                          </div>
                        )}
                        {m.interviewFocus && (
                          <div className="rounded-xl bg-white/90 p-3 border border-slate-100">
                            <p className="flex items-center gap-1 font-bold text-accent-purple">
                              <MessageSquare className="h-3.5 w-3.5" /> Interview Focus
                            </p>
                            <p className="mt-1 text-slate-600">{m.interviewFocus}</p>
                          </div>
                        )}
                      </div>
                    </div>
                  ))}
                </div>
              </div>
            ))}
          </div>
        </>
      )}
    </div>
  );
}

function PrepCard({ title, icon: Icon, items }) {
  return (
    <div className="glass-card p-5">
      <h3 className="flex items-center gap-2 text-sm font-bold text-navy-900">
        <Icon className="h-4 w-4 text-royal-600" /> {title}
      </h3>
      <ul className="mt-3 space-y-1.5 text-xs text-slate-600">
        {(items || []).map((item, idx) => (
          <li key={idx} className="rounded-lg bg-ice-50 px-3 py-2">
            {item}
          </li>
        ))}
      </ul>
    </div>
  );
}

function StatusButton({ label, active, icon: Icon, onClick }) {
  return (
    <button
      type="button"
      onClick={onClick}
      className={`inline-flex items-center gap-1 rounded-lg px-2.5 py-1.5 text-xs font-semibold transition ${
        active
          ? label === 'Completed'
            ? 'bg-emerald-600 text-white shadow'
            : label === 'In Progress'
            ? 'bg-royal-600 text-white shadow'
            : 'bg-slate-700 text-white shadow'
          : 'border border-slate-200 bg-white text-slate-600 hover:bg-ice-50'
      }`}
    >
      <Icon className="h-3.5 w-3.5" />
      {label}
    </button>
  );
}
