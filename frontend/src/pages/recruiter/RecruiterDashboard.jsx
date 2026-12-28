import React, { useEffect, useState } from 'react';
import { Link } from 'react-router-dom';
import { Briefcase, Users, Calendar, CheckCircle2, ArrowRight, Plus } from 'lucide-react';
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
import { recruiterApi } from '../../api/recruiterApi';
import { extractErrorMessage } from '../../api/axiosClient';
import { formatDate, formatDateTime, formatLabel } from '../../utils/formatters';

export default function RecruiterDashboard() {
  const [data, setData] = useState(null);
  const [loading, setLoading] = useState(true);
  const [error, setError] = useState('');

  useEffect(() => {
    recruiterApi
      .getDashboard()
      .then(setData)
      .catch((err) => setError(extractErrorMessage(err, 'Failed to load recruiter dashboard.')))
      .finally(() => setLoading(false));
  }, []);

  if (loading) {
    return (
      <DashboardLayout title="Recruiter Dashboard">
        <LoadingSpinner label="Loading recruitment metrics..." />
      </DashboardLayout>
    );
  }

  if (error) {
    return (
      <DashboardLayout title="Recruiter Dashboard">
        <Card className="border-rose-200 bg-rose-50 text-rose-700 text-sm">{error}</Card>
      </DashboardLayout>
    );
  }

  const chartData = (data?.applicationStatusBreakdown || []).map((i) => ({
    name: formatLabel(i.label),
    count: i.count,
  }));

  return (
    <DashboardLayout
      title="Recruiter Dashboard"
      subtitle="Manage job postings, evaluate applicants, and schedule interviews."
      actions={
        <Link
          to="/recruiter/jobs"
          className="hidden sm:inline-flex items-center gap-1.5 px-4 py-2 rounded-lg bg-navy-900 text-white text-sm font-medium hover:bg-navy-800"
        >
          <Plus className="w-4 h-4" /> Manage Jobs
        </Link>
      }
    >
      <div className="grid grid-cols-1 sm:grid-cols-2 lg:grid-cols-4 gap-4 mb-6">
        <StatCard
          title="Total Jobs Posted"
          value={data.totalJobs}
          subtitle={`${data.activeJobs} active listings`}
          icon={Briefcase}
          accent="navy"
        />
        <StatCard
          title="Total Applicants"
          value={data.totalApplicants}
          subtitle="Across all your roles"
          icon={Users}
          accent="blue"
        />
        <StatCard
          title="Shortlisted / Selected"
          value={`${data.shortlistedCount} / ${data.selectedCount}`}
          subtitle="Qualified pipeline"
          icon={CheckCircle2}
          accent="emerald"
        />
        <StatCard
          title="Upcoming Interviews"
          value={data.upcomingInterviews}
          subtitle="Scheduled sessions"
          icon={Calendar}
          accent="indigo"
        />
      </div>

      <div className="grid lg:grid-cols-3 gap-6 mb-6">
        <Card className="lg:col-span-2">
          <h2 className="text-base font-bold text-navy-900 mb-1">Candidate Funnel</h2>
          <p className="text-xs text-slate-500 mb-4">Applicants grouped by hiring stage</p>
          <div className="h-64">
            <ResponsiveContainer width="100%" height="100%">
              <BarChart data={chartData} margin={{ top: 10, right: 16, left: -16, bottom: 0 }}>
                <CartesianGrid strokeDasharray="3 3" stroke="#e2e8f0" vertical={false} />
                <XAxis dataKey="name" tick={{ fontSize: 12, fill: '#475569' }} />
                <YAxis allowDecimals={false} tick={{ fontSize: 12, fill: '#475569' }} />
                <Tooltip contentStyle={{ borderRadius: '10px', border: '1px solid #e2e8f0', fontSize: '12px' }} />
                <Bar dataKey="count" fill="#2563eb" radius={[6, 6, 0, 0]} maxBarSize={48} />
              </BarChart>
            </ResponsiveContainer>
          </div>
        </Card>

        <Card>
          <div className="flex items-center justify-between mb-4">
            <h2 className="text-base font-bold text-navy-900">Next Interviews</h2>
            <Link to="/recruiter/interviews" className="text-xs font-semibold text-blue-600 hover:underline">
              View all
            </Link>
          </div>
          {data.nextInterviews?.length === 0 ? (
            <EmptyState icon={Calendar} title="No upcoming interviews" description="Schedule interviews from the Applicants page." />
          ) : (
            <div className="space-y-3">
              {data.nextInterviews.map((iv) => (
                <div key={iv.id} className="rounded-lg border border-slate-200 p-3 bg-slate-50/60">
                  <div className="flex items-start justify-between gap-2">
                    <p className="text-sm font-semibold text-navy-900">{iv.studentName}</p>
                    <Badge status={iv.status} />
                  </div>
                  <p className="text-xs text-slate-600 mt-0.5">{iv.title}</p>
                  <p className="text-xs text-blue-700 font-medium mt-1">{formatDateTime(iv.scheduledAt)}</p>
                </div>
              ))}
            </div>
          )}
        </Card>
      </div>

      <Card>
        <div className="flex items-center justify-between mb-4">
          <h2 className="text-base font-bold text-navy-900">Recent Applicants</h2>
          <Link to="/recruiter/applicants" className="inline-flex items-center gap-1 text-xs font-semibold text-blue-600 hover:underline">
            All Applicants <ArrowRight className="w-3.5 h-3.5" />
          </Link>
        </div>
        {data.recentApplications?.length === 0 ? (
          <EmptyState icon={Users} title="No applicants yet" description="Publish a job posting to start receiving student applications." />
        ) : (
          <div className="overflow-x-auto">
            <table className="w-full text-sm">
              <thead>
                <tr className="text-left text-xs font-semibold text-slate-500 border-b border-slate-200">
                  <th className="pb-3 pr-4">Candidate</th>
                  <th className="pb-3 pr-4">Job Title</th>
                  <th className="pb-3 pr-4">CGPA</th>
                  <th className="pb-3 pr-4">Applied</th>
                  <th className="pb-3">Status</th>
                </tr>
              </thead>
              <tbody className="divide-y divide-slate-100">
                {data.recentApplications.map((a) => (
                  <tr key={a.id} className="hover:bg-slate-50/70">
                    <td className="py-3 pr-4">
                      <p className="font-semibold text-navy-900">{a.studentName}</p>
                      <p className="text-xs text-slate-500">{a.studentEmail}</p>
                    </td>
                    <td className="py-3 pr-4 text-slate-700">{a.jobTitle}</td>
                    <td className="py-3 pr-4 text-slate-700">{a.studentCgpa ?? '—'}</td>
                    <td className="py-3 pr-4 text-slate-500">{formatDate(a.appliedAt)}</td>
                    <td className="py-3"><Badge status={a.status} /></td>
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
