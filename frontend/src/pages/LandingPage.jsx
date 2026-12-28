import React from 'react';
import { Link } from 'react-router-dom';
import {
  GraduationCap,
  Briefcase,
  ShieldCheck,
  Users,
  Calendar,
  BarChart3,
  CheckCircle2,
  ArrowRight,
  FileText,
  Bell,
  Building2,
  Search,
} from 'lucide-react';
import { useAuth } from '../context/AuthContext';
import { getDashboardHome } from '../utils/formatters';

export default function LandingPage() {
  const { isAuthenticated, user } = useAuth();
  const dashboardPath = getDashboardHome(user?.role);

  return (
    <div className="min-h-screen bg-white text-slate-900 flex flex-col">
      {/* Navbar */}
      <header className="sticky top-0 z-30 bg-white/95 backdrop-blur border-b border-slate-200">
        <div className="max-w-7xl mx-auto px-4 sm:px-6 lg:px-8 h-16 flex items-center justify-between">
          <Link to="/" className="flex items-center gap-2.5">
            <div className="w-9 h-9 rounded-xl bg-navy-900 flex items-center justify-center shadow-sm">
              <GraduationCap className="w-5 h-5 text-white" />
            </div>
            <span className="text-xl font-extrabold tracking-tight text-navy-900">JobTrack</span>
          </Link>
          <nav className="hidden md:flex items-center gap-8 text-sm font-medium text-slate-600">
            <a href="#features" className="hover:text-navy-900 transition-colors">Features</a>
            <a href="#how-it-works" className="hover:text-navy-900 transition-colors">How It Works</a>
            <a href="#roles" className="hover:text-navy-900 transition-colors">Portals</a>
          </nav>
          <div className="flex items-center gap-3">
            {isAuthenticated ? (
              <Link
                to={dashboardPath}
                className="inline-flex items-center gap-1.5 px-4 py-2 rounded-lg bg-navy-900 text-white text-sm font-semibold hover:bg-navy-800 transition-colors"
              >
                Go to Dashboard <ArrowRight className="w-4 h-4" />
              </Link>
            ) : (
              <>
                <Link
                  to="/login"
                  className="px-4 py-2 rounded-lg text-sm font-semibold text-navy-900 hover:bg-navy-50 transition-colors"
                >
                  Sign In
                </Link>
                <Link
                  to="/register"
                  className="px-4 py-2 rounded-lg bg-navy-900 text-white text-sm font-semibold hover:bg-navy-800 transition-colors shadow-sm"
                >
                  Get Started
                </Link>
              </>
            )}
          </div>
        </div>
      </header>

      {/* Hero Section */}
      <section className="relative overflow-hidden bg-gradient-to-br from-navy-950 via-navy-900 to-navy-800 text-white">
        <div className="absolute inset-0 opacity-10 bg-[radial-gradient(circle_at_top_right,#60a5fa,transparent_45%)]" />
        <div className="max-w-7xl mx-auto px-4 sm:px-6 lg:px-8 py-20 lg:py-28 relative">
          <div className="grid lg:grid-cols-2 gap-12 items-center">
            <div>
              <span className="inline-flex items-center gap-2 px-3.5 py-1 rounded-full bg-white/10 border border-white/15 text-blue-200 text-xs font-semibold mb-6">
                <ShieldCheck className="w-3.5 h-3.5" /> Enterprise Campus Placement Platform
              </span>
              <h1 className="text-4xl sm:text-5xl lg:text-6xl font-extrabold tracking-tight leading-[1.1]">
                Streamline Campus Hiring &amp; Placements
              </h1>
              <p className="mt-6 text-lg text-slate-300 leading-relaxed max-w-xl">
                JobTrack connects students, recruiters, and placement administrators on one secure platform — from
                publishing job drives and managing resumes to scheduling interviews and analyzing outcomes.
              </p>
              <div className="mt-8 flex flex-wrap gap-4">
                <Link
                  to="/register"
                  className="inline-flex items-center gap-2 px-6 py-3 rounded-xl bg-blue-600 hover:bg-blue-500 text-white font-semibold text-sm shadow-lg shadow-blue-900/40 transition-colors"
                >
                  Create Free Account <ArrowRight className="w-4 h-4" />
                </Link>
                <Link
                  to="/login"
                  className="inline-flex items-center gap-2 px-6 py-3 rounded-xl bg-white/10 hover:bg-white/20 border border-white/20 text-white font-semibold text-sm transition-colors"
                >
                  Sign In to Portal
                </Link>
              </div>
              <div className="mt-10 grid grid-cols-3 gap-6 max-w-md pt-8 border-t border-white/15">
                <div>
                  <p className="text-2xl font-bold">3</p>
                  <p className="text-xs text-slate-300 mt-0.5">Role-Based Portals</p>
                </div>
                <div>
                  <p className="text-2xl font-bold">JWT</p>
                  <p className="text-xs text-slate-300 mt-0.5">Secured REST APIs</p>
                </div>
                <div>
                  <p className="text-2xl font-bold">Real-Time</p>
                  <p className="text-xs text-slate-300 mt-0.5">Status &amp; Alerts</p>
                </div>
              </div>
            </div>

            <div className="hidden lg:block">
              <div className="bg-white rounded-2xl p-6 text-slate-900 shadow-2xl border border-white/20">
                <div className="flex items-center justify-between pb-4 border-b border-slate-100">
                  <div>
                    <p className="text-xs font-semibold text-blue-600 uppercase tracking-wider">Placement Overview</p>
                    <h3 className="text-lg font-bold text-navy-900 mt-0.5">Unified Recruitment Workflow</h3>
                  </div>
                  <span className="px-3 py-1 rounded-full text-xs font-semibold bg-emerald-50 text-emerald-700">Live</span>
                </div>
                <div className="grid grid-cols-2 gap-4 mt-5">
                  {[
                    { label: 'Active Job Drives', value: 'Search & Filter', icon: Search, tone: 'bg-blue-50 text-blue-700' },
                    { label: 'PDF Resumes', value: 'Upload & Review', icon: FileText, tone: 'bg-navy-50 text-navy-900' },
                    { label: 'Interviews', value: 'Schedule & Remind', icon: Calendar, tone: 'bg-indigo-50 text-indigo-700' },
                    { label: 'Analytics', value: 'Track Placements', icon: BarChart3, tone: 'bg-emerald-50 text-emerald-700' },
                  ].map((item) => (
                    <div key={item.label} className="rounded-xl border border-slate-200 p-4 bg-slate-50/60">
                      <div className={`w-9 h-9 rounded-lg flex items-center justify-center mb-3 ${item.tone}`}>
                        <item.icon className="w-5 h-5" />
                      </div>
                      <p className="text-xs font-medium text-slate-500">{item.label}</p>
                      <p className="text-sm font-bold text-navy-900 mt-0.5">{item.value}</p>
                    </div>
                  ))}
                </div>
              </div>
            </div>
          </div>
        </div>
      </section>

      {/* Features */}
      <section id="features" className="py-20 bg-[#F4F7FB]">
        <div className="max-w-7xl mx-auto px-4 sm:px-6 lg:px-8">
          <div className="text-center max-w-2xl mx-auto mb-14">
            <p className="text-xs font-bold uppercase tracking-wider text-blue-600">Platform Capabilities</p>
            <h2 className="text-3xl font-extrabold text-navy-900 mt-2">Everything Needed for Modern Placement Cells</h2>
            <p className="text-slate-600 mt-3">
              Engineered with Spring Boot, MySQL 8, JWT security, and a responsive React workspace.
            </p>
          </div>
          <div className="grid md:grid-cols-2 lg:grid-cols-3 gap-6">
            {[
              { icon: Briefcase, title: 'Smart Job Discovery', desc: 'Filter job postings by company, role, location, work mode, employment type, and CGPA eligibility.' },
              { icon: FileText, title: 'Secure PDF Resumes', desc: 'Upload, manage, and download validated PDF resumes with strict role-based access controls.' },
              { icon: CheckCircle2, title: 'Pipeline Tracking', desc: 'Track every application across Applied, Under Review, Shortlisted, Selected, and Rejected stages.' },
              { icon: Calendar, title: 'Interview Scheduling', desc: 'Coordinate online, in-person, or phone interviews with meeting links and automated 24-hour reminders.' },
              { icon: Bell, title: 'Instant Notifications', desc: 'Keep students and recruiters informed via in-app alerts and optional SMTP email notifications.' },
              { icon: BarChart3, title: 'Placement Analytics', desc: 'Monitor placement rates, top hiring companies, user growth, and reported listing reviews.' },
            ].map((f) => (
              <div key={f.title} className="bg-white rounded-xl border border-slate-200 p-6 shadow-xs hover:shadow-md transition-shadow">
                <div className="w-11 h-11 rounded-xl bg-navy-50 text-navy-900 flex items-center justify-center mb-4">
                  <f.icon className="w-5 h-5" />
                </div>
                <h3 className="text-base font-bold text-navy-900">{f.title}</h3>
                <p className="text-sm text-slate-600 mt-2 leading-relaxed">{f.desc}</p>
              </div>
            ))}
          </div>
        </div>
      </section>

      {/* How It Works */}
      <section id="how-it-works" className="py-20 bg-white">
        <div className="max-w-7xl mx-auto px-4 sm:px-6 lg:px-8">
          <div className="text-center max-w-2xl mx-auto mb-14">
            <p className="text-xs font-bold uppercase tracking-wider text-blue-600">Simple Workflow</p>
            <h2 className="text-3xl font-extrabold text-navy-900 mt-2">How JobTrack Works</h2>
          </div>
          <div className="grid md:grid-cols-4 gap-8">
            {[
              { step: '01', title: 'Register & Verify', desc: 'Students sign up instantly. Recruiters register their company and get verified by Admin.' },
              { step: '02', title: 'Build Profile / Post Jobs', desc: 'Students add academic details, skills, and resumes. Recruiters publish job drives.' },
              { step: '03', title: 'Apply & Shortlist', desc: 'Duplicate-safe, deadline-checked applications move smoothly through hiring stages.' },
              { step: '04', title: 'Interview & Select', desc: 'Schedule interviews, send reminders, finalize offers, and review analytics.' },
            ].map((item) => (
              <div key={item.step} className="relative">
                <div className="text-4xl font-extrabold text-navy-100">{item.step}</div>
                <h3 className="text-lg font-bold text-navy-900 mt-2">{item.title}</h3>
                <p className="text-sm text-slate-600 mt-2 leading-relaxed">{item.desc}</p>
              </div>
            ))}
          </div>
        </div>
      </section>

      {/* Role Portals */}
      <section id="roles" className="py-20 bg-[#F4F7FB]">
        <div className="max-w-7xl mx-auto px-4 sm:px-6 lg:px-8">
          <div className="grid md:grid-cols-3 gap-6">
            {[
              {
                icon: GraduationCap,
                title: 'For Students',
                points: ['Complete academic profile & skills', 'Upload multiple PDF resumes', 'Track application status live', 'Receive interview reminders'],
                cta: 'Join as Student',
                role: 'STUDENT',
              },
              {
                icon: Building2,
                title: 'For Recruiters',
                points: ['Publish & manage job openings', 'Filter candidates & view resumes', 'Update hiring pipeline statuses', 'Schedule interviews with links'],
                cta: 'Join as Recruiter',
                role: 'RECRUITER',
              },
              {
                icon: ShieldCheck,
                title: 'For Administrators',
                points: ['Approve or deactivate recruiters', 'Monitor all users & job listings', 'Resolve reported job postings', 'Analyze placement metrics'],
                cta: 'Admin Sign In',
                role: 'ADMIN',
              },
            ].map((p) => (
              <div key={p.title} className="bg-white rounded-2xl border border-slate-200 p-7 flex flex-col">
                <div className="w-12 h-12 rounded-xl bg-navy-900 text-white flex items-center justify-center mb-5">
                  <p.icon className="w-6 h-6" />
                </div>
                <h3 className="text-xl font-bold text-navy-900">{p.title}</h3>
                <ul className="mt-4 space-y-2.5 flex-1">
                  {p.points.map((pt) => (
                    <li key={pt} className="flex items-start gap-2.5 text-sm text-slate-600">
                      <CheckCircle2 className="w-4 h-4 text-blue-600 shrink-0 mt-0.5" />
                      <span>{pt}</span>
                    </li>
                  ))}
                </ul>
                <Link
                  to={p.role === 'ADMIN' ? '/login' : `/register?role=${p.role}`}
                  className="mt-6 inline-flex items-center justify-center gap-2 w-full px-4 py-2.5 rounded-lg bg-navy-50 hover:bg-navy-100 text-navy-900 font-semibold text-sm transition-colors"
                >
                  {p.cta} <ArrowRight className="w-4 h-4" />
                </Link>
              </div>
            ))}
          </div>
        </div>
      </section>

      {/* Footer */}
      <footer className="bg-navy-950 text-slate-300 mt-auto">
        <div className="max-w-7xl mx-auto px-4 sm:px-6 lg:px-8 py-12 flex flex-col md:flex-row items-center justify-between gap-6">
          <div className="flex items-center gap-2.5">
            <div className="w-8 h-8 rounded-lg bg-blue-600 flex items-center justify-center">
              <GraduationCap className="w-5 h-5 text-white" />
            </div>
            <div>
              <p className="text-white font-bold">JobTrack</p>
              <p className="text-xs text-slate-400">Job &amp; Placement Management System</p>
            </div>
          </div>
          <div className="flex items-center gap-6 text-sm">
            <Link to="/login" className="hover:text-white transition-colors">Sign In</Link>
            <Link to="/register" className="hover:text-white transition-colors">Register</Link>
            <a href="#features" className="hover:text-white transition-colors">Features</a>
          </div>
          <p className="text-xs text-slate-500">&copy; {new Date().getFullYear()} JobTrack Platform. All rights reserved.</p>
        </div>
      </footer>
    </div>
  );
}
