import React, { useEffect, useState } from 'react';
import { Link } from 'react-router-dom';
import {
  Briefcase,
  FileText,
  Calendar,
  CheckCircle2,
  ArrowRight,
  Clock,
  Sparkles,
  Upload,
} from 'lucide-react';
import {
  ResponsiveContainer,
  BarChart,
  Bar,
  XAxis,
  YAxis,
  Tooltip,
  CartesianGrid,
} from 'recharts';
import DashboardLayout from '../../components/layout/DashboardLayout';
import StatCard from '../../components/common/StatCard';
import Card from '../../components/common/Card';
import Badge from '../../components/common/Badge';
import LoadingSpinner from '../../components/common/LoadingSpinner';
import EmptyState from '../../components/common/EmptyState';
import { studentApi } from '../../api/studentApi';
import { extractErrorMessage } from '../../api/axiosClient';
import { formatDate, formatDateTime, formatLabel } from '../../utils/formatters';

export default function StudentDashboard() {
  const [data, setData] = useState(null);
  const [loading, setLoading] = useState(true);
  const [error, setError] = useState('');

  useEffect(() => {
    studentApi
      .getDashboard()
      .then(setData)
      .catch((err) => setError(extractErrorMessage(err, 'Failed to load dashboard.')))
      .finally(() => setLoading(false));
  }, []);

  if (loading) {
    return (
      <DashboardLayout title="Student Dashboard">
        <LoadingSpinner label="Loading your placement dashboard..." />
      </DashboardLayout>
    );
  }

  if (error) {
    return (
      <DashboardLayout title="Student Dashboard">
        <Card className="border-rose-200 bg-rose-50 text-rose-700 text-sm">{error}</Card>
      </DashboardLayout>
    );
  }

  const chartData = (data?.statusBreakdown || []).map((item) => ({
    name: formatLabel(item.label),
    count: item.count,
  }));

  return (
    <DashboardLayout
      title="Student Dashboard"
      subtitle="Track your job applications, interviews, and placement readiness."
      actions={
        <Link
          to="/student/jobs"
          className="hidden sm:inline-flex items-center gap-1.5 px-4 py-2 rounded-lg bg-navy-900 text-white text-sm font-medium hover:bg-navy-800 transition-colors"
        >
          Browse Jobs <ArrowRight className="w-4 h-4" />
        </Link>
      }
    >
      {/* Profile nudge */}
      {(data.profileCompletion < 100 || !data.hasResume) && (
        <div className="mb-6 rounded-xl border border-blue-200 bg-blue-50 px-5 py-4 flex flex-col sm:flex-row sm:items-center justify-between gap-4">
          <div className="flex items-start gap-3">
            <Sparkles className="w-5 h-5 text-blue-600 shrink-0 mt-0.5" />
            <div>
              <p className="text-sm font-semibold text-navy-900">
                Profile {data.profileCompletion}% complete {!data.hasResume && '• Resume missing'}
              </p>
              <p className="text-xs text-slate-600 mt-0.5">
                Upload a PDF resume and fill in your academic details &amp; skills to apply quickly.
              </p>
            </div>
          </div>
          <Link
            to="/student/profile"
            className="inline-flex items-center gap-1.5 px-3.5 py-2 rounded-lg bg-blue-600 text-white text-xs font-semibold hover:bg-blue-700 shrink-0"
          >
            <Upload className="w-3.5 h-3.5" /> Complete Profile
          </Link>
        </div>
      )}

      {/* KPIs */}
      <div className="grid grid-cols-1 sm:grid-cols-2 lg:grid-cols-4 gap-4 mb-6">
        <StatCard
          title="Applications Sent"
          value={data.totalApplications}
          subtitle={`${data.appliedCount} new • ${data.underReviewCount} in review`}
          icon={FileText}
          accent="navy"
        />
        <StatCard
          title="Shortlisted"
          value={data.shortlistedCount}
          subtitle="Active screening rounds"
          icon={Clock}
          accent="indigo"
        />
        <StatCard
          title="Offers Selected"
          value={data.selectedCount}
          subtitle="Confirmed selections"
          icon={CheckCircle2}
          accent="emerald"
        />
        <StatCard
          title="Upcoming Interviews"
          value={data.upcomingInterviews}
          subtitle={`${data.availableJobs} open jobs available`}
          icon={Calendar}
          accent="blue"
        />
      </div>

      {/* Chart + Interviews */}
      <div className="grid lg:grid-cols-3 gap-6 mb-6">
        <Card className="lg:col-span-2">
          <div className="flex items-center justify-between mb-4">
            <div>
              <h2 className="text-base font-bold text-navy-900">Application Pipeline</h2>
              <p className="text-xs text-slate-500">Breakdown by current application status</p>
            </div>
          </div>
          <div className="h-64">
            <ResponsiveContainer width="100%" height="100%">
              <BarChart data={chartData} margin={{ top: 10, right: 16, left: -16, bottom: 0 }}>
                <CartesianGrid strokeDasharray="3 3" stroke="#e2e8f0" vertical={false} />
                <XAxis dataKey="name" tick={{ fontSize: 12, fill: '#475569' }} />
                <YAxis allowDecimals={false} tick={{ fontSize: 12, fill: '#475569' }} />
                <Tooltip
                  contentStyle={{ borderRadius: '10px', border: '1px solid #e2e8f0', fontSize: '12px' }}
                />
                <Bar dataKey="count" fill="#0f1e3a" radius={[6, 6, 0, 0]} maxBarSize={48} />
              </BarChart>
            </ResponsiveContainer>
          </div>
        </Card>

        <Card>
          <div className="flex items-center justify-between mb-4">
            <h2 className="text-base font-bold text-navy-900">Upcoming Interviews</h2>
            <Link to="/student/interviews" className="text-xs font-semibold text-blue-600 hover:text-blue-700">
              View all
            </Link>
          </div>
          {data.nextInterviews?.length === 0 ? (
            <EmptyState
              icon={Calendar}
              title="No interviews scheduled"
              description="Shortlisted interviews will appear here."
            />
          ) : (
            <div className="space-y-3">
              {data.nextInterviews.map((iv) => (
                <div key={iv.id} className="rounded-lg border border-slate-200 p-3 bg-slate-50/50">
                  <div className="flex items-start justify-between gap-2">
                    <p className="text-sm font-semibold text-navy-900 leading-snug">{iv.title}</p>
                    <Badge status={iv.status} />
                  </div>
                  <p className="text-xs text-slate-600 mt-1">{iv.companyName} • {iv.jobTitle}</p>
                  <p className="text-xs font-medium text-blue-700 mt-1.5">{formatDateTime(iv.scheduledAt)}</p>
                </div>
              ))}
            </div>
          )}
        </Card>
      </div>

      {/* Recent Applications */}
      <Card>
        <div className="flex items-center justify-between mb-4">
          <h2 className="text-base font-bold text-navy-900">Recent Applications</h2>
          <Link to="/student/applications" className="text-xs font-semibold text-blue-600 hover:text-blue-700">
            See full history
          </Link>
        </div>
        {data.recentApplications?.length === 0 ? (
          <EmptyState
            icon={Briefcase}
            title="No applications yet"
            description="Start browsing open positions and submit your first application."
            action={
              <Link
                to="/student/jobs"
                className="inline-flex items-center gap-1.5 px-4 py-2 rounded-lg bg-navy-900 text-white text-sm font-medium hover:bg-navy-800"
              >
                Explore Jobs
              </Link>
            }
          />
        ) : (
          <div className="overflow-x-auto">
            <table className="w-full text-sm">
              <thead>
                <tr className="text-left text-xs font-semibold text-slate-500 border-b border-slate-200">
                  <th className="pb-3 pr-4">Role</th>
                  <th className="pb-3 pr-4">Company</th>
                  <th className="pb-3 pr-4">CTC</th>
                  <th className="pb-3 pr-4">Applied</th>
                  <th className="pb-3">Status</th>
                </tr>
              </thead>
              <tbody className="divide-y divide-slate-100">
                {data.recentApplications.map((app) => (
                  <tr key={app.id} className="hover:bg-slate-50/70">
                    <td className="py-3 pr-4 font-medium text-navy-900">
                      <Link to={`/student/jobs/${app.jobId}`} className="hover:text-blue-600">
                        {app.jobTitle}
                      </Link>
                    </td>
                    <td className="py-3 pr-4 text-slate-600">{app.companyName}</td>
                    <td className="py-3 pr-4 text-slate-600">{app.salaryCtc || '—'}</td>
                    <td className="py-3 pr-4 text-slate-500">{formatDate(app.appliedAt)}</td>
                    <td className="py-3">
                      <Badge status={app.status} />
                    </td>
                  </tr>
                ))}
              </tbody>
            </table>
          </div>
        )}
      </Card>
    </DashboardLayout>
  );
}
