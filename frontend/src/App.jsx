import React, { Suspense, lazy } from 'react';
import { BrowserRouter, Routes, Route, Navigate } from 'react-router-dom';
import { AuthProvider } from './context/AuthContext';
import ProtectedRoute from './components/ProtectedRoute';
import AppLayout from './components/AppLayout';
import LandingPage from './pages/LandingPage';
import LoginPage from './pages/LoginPage';
import RegisterPage from './pages/RegisterPage';

const DashboardPage = lazy(() => import('./pages/DashboardPage'));
const ProfilePage = lazy(() => import('./pages/ProfilePage'));
const ResumeBuilderPage = lazy(() => import('./pages/ResumeBuilderPage'));
const ResumeAnalyzerPage = lazy(() => import('./pages/ResumeAnalyzerPage'));
const CareerGoalsPage = lazy(() => import('./pages/CareerGoalsPage'));
const SkillGapPage = lazy(() => import('./pages/SkillGapPage'));
const CareerRoadmapPage = lazy(() => import('./pages/CareerRoadmapPage'));
const ProgressTrackerPage = lazy(() => import('./pages/ProgressTrackerPage'));
const MentorPage = lazy(() => import('./pages/MentorPage'));
const SettingsPage = lazy(() => import('./pages/SettingsPage'));

function PageLoader() {
  return (
    <div className="flex min-h-[280px] items-center justify-center">
      <div className="h-8 w-8 animate-spin rounded-full border-4 border-royal-600 border-t-transparent" />
    </div>
  );
}

export default function App() {
  return (
    <AuthProvider>
      <BrowserRouter>
        <Suspense fallback={<PageLoader />}>
          <Routes>
            <Route path="/" element={<LandingPage />} />
            <Route path="/login" element={<LoginPage />} />
            <Route path="/register" element={<RegisterPage />} />

            <Route element={<ProtectedRoute />}>
              <Route element={<AppLayout />}>
                <Route path="/dashboard" element={<DashboardPage />} />
                <Route path="/profile" element={<ProfilePage />} />
                <Route path="/resume-builder" element={<ResumeBuilderPage />} />
                <Route path="/resume-analyzer" element={<ResumeAnalyzerPage />} />
                <Route path="/career-goals" element={<CareerGoalsPage />} />
                <Route path="/skill-gap" element={<SkillGapPage />} />
                <Route path="/career-roadmap" element={<CareerRoadmapPage />} />
                <Route path="/progress" element={<ProgressTrackerPage />} />
                <Route path="/mentor" element={<MentorPage />} />
                <Route path="/settings" element={<SettingsPage />} />
              </Route>
            </Route>

            <Route path="*" element={<Navigate to="/" replace />} />
          </Routes>
        </Suspense>
      </BrowserRouter>
    </AuthProvider>
  );
}
