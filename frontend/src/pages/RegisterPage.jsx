import React, { useState } from 'react';
import { Link, useNavigate } from 'react-router-dom';
import { Sparkles, User, Mail, Lock, Briefcase, ArrowRight, AlertCircle } from 'lucide-react';
import { useAuth } from '../context/AuthContext';

const ROLE_OPTIONS = [
  'Full Stack Developer',
  'Java Developer',
  'Python Developer',
  'Data Scientist',
  'AI/ML Engineer',
  'Software Engineer',
  'Cloud Engineer',
  'Cybersecurity Analyst',
  'UI/UX Designer',
];

export default function RegisterPage() {
  const { register } = useAuth();
  const navigate = useNavigate();
  const [form, setForm] = useState({
    fullName: '',
    email: '',
    password: '',
    targetJobRole: 'Full Stack Developer',
    experienceLevel: 'FRESHER',
  });
  const [error, setError] = useState('');
  const [submitting, setSubmitting] = useState(false);

  const handleSubmit = async (e) => {
    e.preventDefault();
    setError('');
    setSubmitting(true);
    try {
      await register(form);
      navigate('/profile');
    } catch (err) {
      if (!err.response) {
        setError('Cannot reach backend server. Verify VITE_API_BASE_URL, backend status, and CORS settings.');
      } else {
        setError(err.response.data?.message || 'Registration failed. Please check your details.');
      }
    } finally {
      setSubmitting(false);
    }
  };

  return (
    <div className="flex min-h-screen items-center justify-center bg-gradient-to-br from-ice-50 via-white to-ice-100 px-4 py-12">
      <div className="glass-card w-full max-w-lg p-8">
        <Link to="/" className="mb-6 flex items-center justify-center gap-2.5">
          <div className="gradient-navy flex h-10 w-10 items-center justify-center rounded-xl text-white shadow">
            <Sparkles className="h-5 w-5" />
          </div>
          <span className="text-xl font-extrabold text-navy-900">
            VidyaGuide <span className="text-indigo-600">AI</span>
          </span>
        </Link>

        <h1 className="text-center text-2xl font-bold text-navy-900">Create Your Career Account</h1>
        <p className="mt-1.5 text-center text-sm text-slate-500">
          Start building your AI-powered professional identity
        </p>

        {error && (
          <div className="mt-5 flex items-center gap-2 rounded-xl border border-rose-200 bg-rose-50 px-4 py-3 text-sm text-rose-700">
            <AlertCircle className="h-4 w-4 shrink-0" />
            <span>{error}</span>
          </div>
        )}

        <form onSubmit={handleSubmit} className="mt-6 space-y-4">
          <div>
            <label className="mb-1.5 block text-xs font-semibold uppercase tracking-wide text-slate-600">
              Full Name
            </label>
            <div className="relative">
              <User className="absolute left-3.5 top-3 h-4 w-4 text-slate-400" />
              <input
                type="text"
                required
                minLength={2}
                value={form.fullName}
                onChange={(e) => setForm({ ...form, fullName: e.target.value })}
                placeholder="e.g. Priya Nair"
                className="w-full rounded-xl border border-slate-200 bg-white py-2.5 pl-10 pr-4 text-sm text-navy-900 outline-none focus:border-royal-500 focus:ring-2 focus:ring-royal-500/20"
              />
            </div>
          </div>

          <div>
            <label className="mb-1.5 block text-xs font-semibold uppercase tracking-wide text-slate-600">
              Email Address
            </label>
            <div className="relative">
              <Mail className="absolute left-3.5 top-3 h-4 w-4 text-slate-400" />
              <input
                type="email"
                required
                value={form.email}
                onChange={(e) => setForm({ ...form, email: e.target.value })}
                placeholder="you@example.com"
                className="w-full rounded-xl border border-slate-200 bg-white py-2.5 pl-10 pr-4 text-sm text-navy-900 outline-none focus:border-royal-500 focus:ring-2 focus:ring-royal-500/20"
              />
            </div>
          </div>

          <div>
            <label className="mb-1.5 block text-xs font-semibold uppercase tracking-wide text-slate-600">
              Password (min 6 characters)
            </label>
            <div className="relative">
              <Lock className="absolute left-3.5 top-3 h-4 w-4 text-slate-400" />
              <input
                type="password"
                required
                minLength={6}
                value={form.password}
                onChange={(e) => setForm({ ...form, password: e.target.value })}
                placeholder="Create a strong password"
                className="w-full rounded-xl border border-slate-200 bg-white py-2.5 pl-10 pr-4 text-sm text-navy-900 outline-none focus:border-royal-500 focus:ring-2 focus:ring-royal-500/20"
              />
            </div>
          </div>

          <div className="grid gap-4 sm:grid-cols-2">
            <div>
              <label className="mb-1.5 block text-xs font-semibold uppercase tracking-wide text-slate-600">
                Target Role
              </label>
              <div className="relative">
                <Briefcase className="absolute left-3.5 top-3 h-4 w-4 text-slate-400" />
                <select
                  value={form.targetJobRole}
                  onChange={(e) => setForm({ ...form, targetJobRole: e.target.value })}
                  className="w-full rounded-xl border border-slate-200 bg-white py-2.5 pl-10 pr-3 text-sm text-navy-900 outline-none focus:border-royal-500 focus:ring-2 focus:ring-royal-500/20"
                >
                  {ROLE_OPTIONS.map((role) => (
                    <option key={role} value={role}>
                      {role}
                    </option>
                  ))}
                </select>
              </div>
            </div>

            <div>
              <label className="mb-1.5 block text-xs font-semibold uppercase tracking-wide text-slate-600">
                Current Level
              </label>
              <select
                value={form.experienceLevel}
                onChange={(e) => setForm({ ...form, experienceLevel: e.target.value })}
                className="w-full rounded-xl border border-slate-200 bg-white px-3.5 py-2.5 text-sm text-navy-900 outline-none focus:border-royal-500 focus:ring-2 focus:ring-royal-500/20"
              >
                <option value="STUDENT">Student</option>
                <option value="FRESHER">Fresher / Graduate</option>
                <option value="JUNIOR">Junior (1-2 yrs)</option>
                <option value="MID">Mid-Level (3-5 yrs)</option>
                <option value="SENIOR">Senior (5+ yrs)</option>
              </select>
            </div>
          </div>

          <button
            type="submit"
            disabled={submitting}
            className="gradient-navy mt-2 flex w-full items-center justify-center gap-2 rounded-xl py-3 text-sm font-semibold text-white shadow-md transition hover:opacity-95 disabled:opacity-60"
          >
            {submitting ? 'Creating Account...' : 'Create Account'}
            <ArrowRight className="h-4 w-4" />
          </button>
        </form>

        <p className="mt-6 text-center text-sm text-slate-600">
          Already registered?{' '}
          <Link to="/login" className="font-semibold text-royal-600 hover:underline">
            Sign in here
          </Link>
        </p>
      </div>
    </div>
  );
}
