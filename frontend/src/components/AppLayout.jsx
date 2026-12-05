import React, { useState } from 'react';
import { Link, NavLink, Outlet, useNavigate } from 'react-router-dom';
import {
  LayoutDashboard,
  UserCircle,
  FileText,
  FileSearch,
  Target,
  BarChart3,
  Compass,
  TrendingUp,
  Bot,
  Settings,
  LogOut,
  Menu,
  X,
  Sparkles,
} from 'lucide-react';
import { useAuth } from '../context/AuthContext';

const navItems = [
  { to: '/dashboard', label: 'Dashboard', icon: LayoutDashboard },
  { to: '/profile', label: 'My Profile', icon: UserCircle },
  { to: '/resume-builder', label: 'Resume Builder', icon: FileText },
  { to: '/resume-analyzer', label: 'Resume Analyzer', icon: FileSearch },
  { to: '/career-goals', label: 'Career Goals', icon: Target },
  { to: '/skill-gap', label: 'Skill Gap Analyzer', icon: BarChart3 },
  { to: '/career-roadmap', label: 'Career Roadmap', icon: Compass },
  { to: '/progress', label: 'Progress Tracker', icon: TrendingUp },
  { to: '/mentor', label: 'AI Career Mentor', icon: Bot },
  { to: '/settings', label: 'Settings', icon: Settings },
];

export default function AppLayout() {
  const { user, logout } = useAuth();
  const navigate = useNavigate();
  const [sidebarOpen, setSidebarOpen] = useState(false);

  const handleLogout = async () => {
    await logout();
    navigate('/login');
  };

  return (
    <div className="flex min-h-screen bg-ice-50 text-slate-800">
      {/* Mobile backdrop */}
      {sidebarOpen && (
        <div
          className="fixed inset-0 z-30 bg-navy-900/50 backdrop-blur-sm lg:hidden"
          onClick={() => setSidebarOpen(false)}
        />
      )}

      {/* Sidebar */}
      <aside
        className={`fixed inset-y-0 left-0 z-40 flex w-72 flex-col bg-navy-900 text-white transition-transform duration-200 lg:static lg:translate-x-0 ${
          sidebarOpen ? 'translate-x-0' : '-translate-x-full'
        }`}
      >
        <div className="flex items-center justify-between border-b border-white/10 px-6 py-5">
          <Link to="/dashboard" className="flex items-center gap-3">
            <div className="flex h-10 w-10 items-center justify-center rounded-xl bg-gradient-to-br from-royal-500 to-accent-purple shadow-md">
              <Sparkles className="h-5 w-5 text-white" />
            </div>
            <div>
              <span className="text-base font-extrabold tracking-tight text-white">
                VidyaGuide <span className="text-indigo-400">AI</span>
              </span>
              <p className="text-[11px] text-slate-300">Personal Career Mentor</p>
            </div>
          </Link>
          <button
            type="button"
            className="rounded-lg p-1.5 text-slate-300 hover:bg-white/10 lg:hidden"
            onClick={() => setSidebarOpen(false)}
          >
            <X className="h-5 w-5" />
          </button>
        </div>

        <nav className="flex-1 space-y-1 overflow-y-auto px-4 py-5">
          {navItems.map((item) => {
            const Icon = item.icon;
            return (
              <NavLink
                key={item.to}
                to={item.to}
                onClick={() => setSidebarOpen(false)}
                className={({ isActive }) =>
                  `flex items-center gap-3 rounded-xl px-4 py-2.5 text-sm font-medium transition ${
                    isActive
                      ? 'bg-gradient-to-r from-royal-600 to-indigo-600 text-white shadow-md'
                      : 'text-slate-300 hover:bg-white/10 hover:text-white'
                  }`
                }
              >
                <Icon className="h-4 w-4 shrink-0" />
                <span>{item.label}</span>
              </NavLink>
            );
          })}
        </nav>

        <div className="border-t border-white/10 p-4">
          <div className="mb-3 rounded-xl bg-white/5 p-3">
            <p className="truncate text-sm font-semibold text-white">{user?.fullName || 'Career Member'}</p>
            <p className="truncate text-xs text-slate-300">{user?.targetJobRole || 'Set your target role'}</p>
            <div className="mt-2">
              <div className="flex items-center justify-between text-[11px] text-slate-300">
                <span>Profile</span>
                <span>{user?.profileCompletion ?? 0}%</span>
              </div>
              <div className="mt-1 h-1.5 w-full overflow-hidden rounded-full bg-white/10">
                <div
                  className="h-full rounded-full bg-gradient-to-r from-royal-500 to-accent-purple transition-all"
                  style={{ width: `${user?.profileCompletion ?? 0}%` }}
                />
              </div>
            </div>
          </div>
          <button
            type="button"
            onClick={handleLogout}
            className="flex w-full items-center justify-center gap-2 rounded-xl border border-white/15 bg-white/5 px-4 py-2 text-sm font-medium text-slate-200 transition hover:bg-rose-500/20 hover:text-rose-200"
          >
            <LogOut className="h-4 w-4" />
            Sign Out
          </button>
        </div>
      </aside>

      {/* Main Content Area */}
      <div className="flex min-w-0 flex-1 flex-col">
        <header className="sticky top-0 z-20 flex items-center justify-between border-b border-slate-200 bg-white/90 px-4 py-3.5 backdrop-blur-md lg:px-8">
          <div className="flex items-center gap-3">
            <button
              type="button"
              onClick={() => setSidebarOpen(true)}
              className="rounded-lg border border-slate-200 p-2 text-navy-900 hover:bg-ice-50 lg:hidden"
            >
              <Menu className="h-5 w-5" />
            </button>
            <div>
              <h2 className="text-sm font-semibold text-navy-900 sm:text-base">
                Welcome back, {user?.fullName?.split(' ')[0] || 'Explorer'}
              </h2>
              <p className="hidden text-xs text-slate-500 sm:block">
                {user?.email} &middot; Target: {user?.targetJobRole || 'Not specified yet'}
              </p>
            </div>
          </div>

          <div className="flex items-center gap-3">
            <Link
              to="/mentor"
              className="inline-flex items-center gap-1.5 rounded-xl bg-accent-soft px-3.5 py-2 text-xs font-semibold text-accent-purple transition hover:bg-purple-200/70"
            >
              <Bot className="h-4 w-4" />
              Ask AI Mentor
            </Link>
          </div>
        </header>

        <main className="flex-1 p-4 sm:p-6 lg:p-8">
          <div className="mx-auto max-w-7xl">
            <Outlet />
          </div>
        </main>
      </div>
    </div>
  );
}
