import React, { useEffect, useState } from 'react';
import { Link } from 'react-router-dom';
import {
  Sparkles,
  FileText,
  Target,
  Compass,
  TrendingUp,
  MessageSquare,
  CheckCircle2,
  ArrowRight,
  ShieldCheck,
  Database,
  Cpu,
} from 'lucide-react';
import axiosClient from '../api/axiosClient';

export default function LandingPage() {
  const [health, setHealth] = useState(null);
  const [healthError, setHealthError] = useState('');

  useEffect(() => {
    axiosClient
      .get('/health')
      .then((res) => {
        setHealth(res.data?.data || null);
      })
      .catch(() => {
        setHealthError('Backend API offline (start Spring Boot on port 8080)');
      });
  }, []);

  const features = [
    {
      icon: FileText,
      title: 'ATS Resume Builder & PDF Export',
      desc: 'Generate clean, ATS-friendly resumes directly from your profile with 3 executive templates and instant PDF download.',
    },
    {
      icon: Sparkles,
      title: 'AI Resume Analyzer',
      desc: 'Upload any PDF resume for Apache PDFBox extraction and Gemini AI scoring, bullet rewrites, and gap insights.',
    },
    {
      icon: Target,
      title: 'Skill Gap Intelligence',
      desc: 'Compare your current stack against industry roles with visual skill charts, priorities, and hands-on project ideas.',
    },
    {
      icon: Compass,
      title: 'Personalized Career Roadmaps',
      desc: 'Receive week-by-week learning phases, coding practice, and interview prep tailored to your exact background.',
    },
    {
      icon: TrendingUp,
      title: 'Progress & Milestone Tracker',
      desc: 'Track milestone completion, monitor skill growth over time, and maintain a live record of your career momentum.',
    },
    {
      icon: MessageSquare,
      title: '24/7 AI Career Mentor',
      desc: 'Ask context-aware questions about resumes, technical interviews, projects, and career transitions.',
    },
  ];

  return (
    <div className="min-h-screen bg-ice-50 text-slate-800">
      {/* Top Navbar */}
      <header className="sticky top-0 z-40 border-b border-slate-200/80 bg-white/90 backdrop-blur-md">
        <div className="mx-auto flex max-w-7xl items-center justify-between px-4 py-4 sm:px-6 lg:px-8">
          <div className="flex items-center gap-3">
            <div className="gradient-navy flex h-10 w-10 items-center justify-center rounded-xl text-white shadow-md">
              <Sparkles className="h-5 w-5" />
            </div>
            <div>
              <span className="text-lg font-extrabold tracking-tight text-navy-900">
                VidyaGuide <span className="text-indigo-600">AI</span>
              </span>
              <p className="text-xs font-medium text-slate-500">Your Personal AI Career Mentor</p>
            </div>
          </div>

          <nav className="flex items-center gap-3">
            <Link
              to="/login"
              className="rounded-xl px-4 py-2 text-sm font-semibold text-navy-800 transition hover:bg-ice-100"
            >
              Sign In
            </Link>
            <Link
              to="/register"
              className="gradient-navy inline-flex items-center gap-2 rounded-xl px-5 py-2.5 text-sm font-semibold text-white shadow-md transition hover:opacity-95"
            >
              Get Started
              <ArrowRight className="h-4 w-4" />
            </Link>
          </nav>
        </div>
      </header>

      {/* Hero Section */}
      <section className="relative overflow-hidden bg-gradient-to-b from-white via-ice-50 to-ice-100/60 py-16 sm:py-24">
        <div className="mx-auto max-w-7xl px-4 sm:px-6 lg:px-8">
          <div className="mx-auto max-w-3xl text-center">
            <span className="inline-flex items-center gap-2 rounded-full border border-indigo-200 bg-accent-soft/70 px-4 py-1.5 text-xs font-semibold uppercase tracking-wider text-accent-purple">
              <Cpu className="h-3.5 w-3.5" /> Powered by Google Gemini &amp; Spring Boot
            </span>
            <h1 className="mt-6 text-4xl font-extrabold tracking-tight text-navy-900 sm:text-5xl lg:text-6xl">
              Architect Your Career With{' '}
              <span className="bg-gradient-to-r from-royal-600 via-indigo-600 to-accent-purple bg-clip-text text-transparent">
                Personal AI Mentorship
              </span>
            </h1>
            <p className="mt-6 text-lg leading-relaxed text-slate-600">
              Build an executive profile, craft ATS-ready resumes, diagnose skill gaps, and follow a structured,
              milestone-driven career roadmap built specifically around your goals.
            </p>
            <div className="mt-8 flex flex-wrap items-center justify-center gap-4">
              <Link
                to="/register"
                className="gradient-navy inline-flex items-center gap-2 rounded-xl px-7 py-3.5 text-base font-semibold text-white shadow-lg transition hover:-translate-y-0.5"
              >
                Create Free Career Profile
                <ArrowRight className="h-4 w-4" />
              </Link>
              <Link
                to="/login"
                className="inline-flex items-center gap-2 rounded-xl border border-slate-300 bg-white px-7 py-3.5 text-base font-semibold text-navy-900 shadow-sm transition hover:border-royal-500 hover:text-royal-600"
              >
                Member Sign In
              </Link>
            </div>
          </div>

          {/* Live System Connectivity Banner (Phase 1 Verification) */}
          <div className="mx-auto mt-12 max-w-3xl">
            <div className="glass-card flex flex-wrap items-center justify-between gap-4 px-6 py-4">
              <div className="flex items-center gap-3">
                <Database className="h-5 w-5 text-royal-600" />
                <div>
                  <p className="text-sm font-semibold text-navy-900">Platform Connectivity Status</p>
                  <p className="text-xs text-slate-500">
                    {health
                      ? `API: ${health.status} | MySQL: ${health.databaseStatus} (${health.databaseName})`
                      : healthError || 'Checking backend & MySQL connection...'}
                  </p>
                </div>
              </div>
              <div className="flex items-center gap-2">
                {health ? (
                  <span className="inline-flex items-center gap-1.5 rounded-full bg-emerald-50 px-3 py-1 text-xs font-semibold text-emerald-700 border border-emerald-200">
                    <CheckCircle2 className="h-3.5 w-3.5" /> Connected
                  </span>
                ) : (
                  <span className="inline-flex items-center gap-1.5 rounded-full bg-amber-50 px-3 py-1 text-xs font-semibold text-amber-700 border border-amber-200">
                    <ShieldCheck className="h-3.5 w-3.5" /> Checking
                  </span>
                )}
              </div>
            </div>
          </div>
        </div>
      </section>

      {/* Features Grid */}
      <section className="py-16">
        <div className="mx-auto max-w-7xl px-4 sm:px-6 lg:px-8">
          <div className="mb-12 text-center">
            <h2 className="text-3xl font-bold text-navy-900">Everything You Need to Land Your Target Role</h2>
            <p className="mt-3 text-slate-600">
              End-to-end career intelligence built for students, freshers, and working professionals.
            </p>
          </div>
          <div className="grid gap-6 md:grid-cols-2 lg:grid-cols-3">
            {features.map((f) => {
              const Icon = f.icon;
              return (
                <div
                  key={f.title}
                  className="glass-card p-6 transition duration-200 hover:-translate-y-1 hover:shadow-card-hover"
                >
                  <div className="flex h-12 w-12 items-center justify-center rounded-xl bg-ice-100 text-royal-600">
                    <Icon className="h-6 w-6" />
                  </div>
                  <h3 className="mt-4 text-lg font-bold text-navy-900">{f.title}</h3>
                  <p className="mt-2 text-sm leading-relaxed text-slate-600">{f.desc}</p>
                </div>
              );
            })}
          </div>
        </div>
      </section>

      <footer className="border-t border-slate-200 bg-white py-8 text-center text-sm text-slate-500">
        VidyaGuide AI &copy; {new Date().getFullYear()} &middot; Personal AI Career Mentor Platform
      </footer>
    </div>
  );
}
