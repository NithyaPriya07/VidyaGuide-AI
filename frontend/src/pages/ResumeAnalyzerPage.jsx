import React, { useEffect, useState } from 'react';
import {
  Upload,
  FileSearch,
  CheckCircle2,
  AlertTriangle,
  Sparkles,
  Trash2,
  History,
  AlertCircle,
  Lightbulb,
} from 'lucide-react';
import {
  BarChart,
  Bar,
  XAxis,
  YAxis,
  Tooltip,
  ResponsiveContainer,
  CartesianGrid,
} from 'recharts';
import axiosClient from '../api/axiosClient';
import { useAuth } from '../context/AuthContext';

export default function ResumeAnalyzerPage() {
  const { user } = useAuth();
  const [file, setFile] = useState(null);
  const [targetRole, setTargetRole] = useState(user?.targetJobRole || 'Full Stack Developer');
  const [analyzing, setAnalyzing] = useState(false);
  const [history, setHistory] = useState([]);
  const [report, setReport] = useState(null);
  const [error, setError] = useState('');

  const loadHistory = async (selectFirst = true) => {
    try {
      const res = await axiosClient.get('/resume-analyzer/history');
      const list = res.data.data || [];
      setHistory(list);
      if (selectFirst && list.length > 0 && !report) {
        setReport(list[0]);
      }
    } catch {
      // Ignore initial empty error
    }
  };

  useEffect(() => {
    loadHistory();
  }, []);

  const handleAnalyze = async (e) => {
    e.preventDefault();
    setError('');
    if (!file) {
      setError('Please select a PDF resume file to analyze.');
      return;
    }

    const formData = new FormData();
    formData.append('file', file);
    formData.append('targetRole', targetRole);

    setAnalyzing(true);
    try {
      const res = await axiosClient.post('/resume-analyzer/analyze', formData, {
        headers: { 'Content-Type': 'multipart/form-data' },
      });
      const created = res.data.data;
      setReport(created);
      setFile(null);
      await loadHistory(false);
    } catch (err) {
      setError(err.response?.data?.message || 'Resume analysis failed. Ensure GEMINI_API_KEY is configured on the backend.');
    } finally {
      setAnalyzing(false);
    }
  };

  const handleDelete = async (id) => {
    await axiosClient.delete(`/resume-analyzer/${id}`);
    if (report?.id === id) setReport(null);
    await loadHistory(true);
  };

  return (
    <div className="space-y-6">
      <div className="glass-card p-6">
        <h1 className="text-2xl font-bold text-navy-900">AI Resume Analyzer</h1>
        <p className="text-sm text-slate-500">
          Upload your PDF resume for Apache PDFBox text extraction and Gemini AI scoring, gap detection, and bullet optimization.
        </p>

        {error && (
          <div className="mt-4 flex items-center gap-2 rounded-xl border border-rose-200 bg-rose-50 px-4 py-3 text-sm text-rose-700">
            <AlertCircle className="h-4 w-4 shrink-0" />
            <span>{error}</span>
          </div>
        )}

        <form onSubmit={handleAnalyze} className="mt-5 grid gap-4 md:grid-cols-12 md:items-end">
          <div className="md:col-span-5">
            <label className="mb-1.5 block text-xs font-semibold uppercase text-slate-600">
              Upload PDF Resume (Max 5MB)
            </label>
            <label className="flex cursor-pointer items-center gap-3 rounded-xl border-2 border-dashed border-royal-500/40 bg-ice-50 px-4 py-3 text-sm text-navy-900 transition hover:border-royal-600 hover:bg-ice-100/60">
              <Upload className="h-5 w-5 text-royal-600 shrink-0" />
              <span className="truncate">{file ? file.name : 'Choose PDF file...'}</span>
              <input
                type="file"
                accept="application/pdf,.pdf"
                className="hidden"
                onChange={(e) => setFile(e.target.files?.[0] || null)}
              />
            </label>
          </div>

          <div className="md:col-span-4">
            <label className="mb-1.5 block text-xs font-semibold uppercase text-slate-600">
              Target Job Role
            </label>
            <input
              type="text"
              required
              value={targetRole}
              onChange={(e) => setTargetRole(e.target.value)}
              placeholder="e.g. Full Stack Java Developer"
              className="w-full rounded-xl border border-slate-200 bg-white px-3.5 py-3 text-sm text-navy-900 outline-none focus:border-royal-500"
            />
          </div>

          <div className="md:col-span-3">
            <button
              type="submit"
              disabled={analyzing}
              className="gradient-navy flex w-full items-center justify-center gap-2 rounded-xl py-3 text-sm font-semibold text-white shadow-md transition hover:opacity-95 disabled:opacity-60"
            >
              <FileSearch className="h-4 w-4" />
              {analyzing ? 'Analyzing with AI...' : 'Analyze Resume'}
            </button>
          </div>
        </form>
      </div>

      <div className="grid gap-6 lg:grid-cols-12">
        {/* Saved Reports Sidebar */}
        <div className="glass-card p-5 lg:col-span-3">
          <h2 className="flex items-center gap-2 text-sm font-bold uppercase tracking-wide text-navy-900">
            <History className="h-4 w-4 text-royal-600" /> Saved Reports ({history.length})
          </h2>
          <div className="mt-4 space-y-2.5">
            {history.length === 0 ? (
              <p className="text-xs text-slate-500">No saved analyses yet. Upload a PDF to generate your first report.</p>
            ) : (
              history.map((item) => (
                <div
                  key={item.id}
                  className={`rounded-xl border p-3 transition ${
                    report?.id === item.id
                      ? 'border-royal-600 bg-ice-100/70'
                      : 'border-slate-200 bg-white hover:border-royal-400'
                  }`}
                >
                  <div className="flex items-start justify-between gap-2">
                    <button type="button" onClick={() => setReport(item)} className="text-left min-w-0 flex-1">
                      <p className="truncate text-xs font-bold text-navy-900">{item.fileName}</p>
                      <p className="truncate text-[11px] text-indigo-600">{item.targetJobRole}</p>
                      <p className="mt-1 text-xs font-semibold text-emerald-700">Score: {item.overallScore}/100</p>
                    </button>
                    <button
                      type="button"
                      onClick={() => handleDelete(item.id)}
                      className="text-slate-400 hover:text-rose-600"
                    >
                      <Trash2 className="h-3.5 w-3.5" />
                    </button>
                  </div>
                </div>
              ))
            )}
          </div>
        </div>

        {/* Report Details */}
        <div className="space-y-6 lg:col-span-9">
          {!report ? (
            <div className="glass-card p-12 text-center">
              <Sparkles className="mx-auto h-10 w-10 text-royal-600" />
              <h3 className="mt-3 text-lg font-bold text-navy-900">Ready to Audit Your Resume</h3>
              <p className="mt-1 text-sm text-slate-500">
                Upload a PDF resume above to get transparent scoring criteria, ATS readiness, and tailored bullet rewrites.
              </p>
            </div>
          ) : (
            <>
              {/* Score & Criteria */}
              <div className="glass-card grid gap-6 p-6 md:grid-cols-12">
                <div className="flex flex-col items-center justify-center rounded-2xl bg-gradient-to-br from-navy-900 to-indigo-600 p-6 text-white md:col-span-4">
                  <span className="text-xs font-semibold uppercase tracking-wider text-blue-200">Overall ATS Score</span>
                  <div className="mt-2 text-5xl font-extrabold">{report.overallScore}</div>
                  <span className="text-xs text-blue-200">out of 100</span>
                  <p className="mt-3 text-center text-xs text-blue-100">{report.targetJobRole}</p>
                </div>

                <div className="md:col-span-8">
                  <h3 className="text-sm font-bold uppercase tracking-wide text-navy-900">Transparent Scoring Breakdown</h3>
                  <p className="mt-1 text-xs text-slate-600">{report.summary}</p>
                  <div className="mt-4 h-52 w-full">
                    <ResponsiveContainer width="100%" height="100%">
                      <BarChart data={report.scoringCriteria || []} layout="vertical" margin={{ left: 20, right: 20 }}>
                        <CartesianGrid strokeDasharray="3 3" stroke="#e2e8f0" />
                        <XAxis type="number" domain={[0, 20]} />
                        <YAxis type="category" dataKey="criterion" width={150} tick={{ fontSize: 11 }} />
                        <Tooltip />
                        <Bar dataKey="score" fill="#4F46E5" radius={[0, 6, 6, 0]} />
                      </BarChart>
                    </ResponsiveContainer>
                  </div>
                </div>
              </div>

              {/* Strengths, Weaknesses, Missing Sections */}
              <div className="grid gap-4 md:grid-cols-3">
                <ListCard
                  title="Strengths"
                  icon={CheckCircle2}
                  color="text-emerald-600"
                  items={report.strengths}
                />
                <ListCard
                  title="Weaknesses"
                  icon={AlertTriangle}
                  color="text-amber-600"
                  items={report.weaknesses}
                />
                <ListCard
                  title="Missing Sections"
                  icon={AlertCircle}
                  color="text-rose-600"
                  items={report.missingSections?.length ? report.missingSections : ['No critical sections missing']}
                />
              </div>

              {/* Evaluations */}
              <div className="glass-card grid gap-5 p-6 md:grid-cols-3">
                <EvalBlock title="Technical Skills Evaluation" text={report.technicalSkillsEval} />
                <EvalBlock title="Project Descriptions Evaluation" text={report.projectEval} />
                <EvalBlock title="Target Role Relevance" text={report.jobRelevanceEval} />
              </div>

              {/* Recommendations */}
              <div className="glass-card p-6">
                <h3 className="flex items-center gap-2 text-base font-bold text-navy-900">
                  <Lightbulb className="h-5 w-5 text-accent-purple" /> Improvement Recommendations
                </h3>
                <ul className="mt-3 space-y-2 text-sm text-slate-700">
                  {(report.recommendations || []).map((rec, i) => (
                    <li key={i} className="flex items-start gap-2 rounded-xl bg-ice-50 px-4 py-2.5">
                      <span className="font-bold text-royal-600">{i + 1}.</span>
                      <span>{rec}</span>
                    </li>
                  ))}
                </ul>
              </div>

              {/* Improved Bullet Points */}
              {report.improvedBullets?.length > 0 && (
                <div className="glass-card p-6">
                  <h3 className="text-base font-bold text-navy-900">
                    Suggested Bullet Point Rewrites (Truth-Preserving)
                  </h3>
                  <div className="mt-4 space-y-4">
                    {report.improvedBullets.map((b, i) => (
                      <div key={i} className="rounded-xl border border-slate-200 bg-white p-4 space-y-2">
                        <p className="text-xs text-slate-500">
                          <span className="font-bold uppercase text-rose-600">Original: </span>
                          {b.original}
                        </p>
                        <p className="text-sm font-medium text-navy-900">
                          <span className="font-bold uppercase text-emerald-600 text-xs">Improved: </span>
                          {b.improved}
                        </p>
                        {b.reason && <p className="text-xs italic text-indigo-600">Why: {b.reason}</p>}
                      </div>
                    ))}
                  </div>
                </div>
              )}
            </>
          )}
        </div>
      </div>
    </div>
  );
}

function ListCard({ title, icon: Icon, color, items }) {
  return (
    <div className="glass-card p-5">
      <h3 className="flex items-center gap-2 text-sm font-bold text-navy-900">
        <Icon className={`h-4 w-4 ${color}`} /> {title}
      </h3>
      <ul className="mt-3 space-y-2 text-xs leading-relaxed text-slate-700">
        {(items || []).map((item, idx) => (
          <li key={idx} className="rounded-lg bg-ice-50 px-3 py-2">
            {item}
          </li>
        ))}
      </ul>
    </div>
  );
}

function EvalBlock({ title, text }) {
  return (
    <div>
      <h4 className="text-xs font-bold uppercase tracking-wide text-indigo-600">{title}</h4>
      <p className="mt-2 text-sm leading-relaxed text-slate-700">{text || 'N/A'}</p>
    </div>
  );
}
