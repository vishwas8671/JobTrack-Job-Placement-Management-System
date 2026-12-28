import React, { useEffect, useState } from 'react';
import {
  ResponsiveContainer,
  BarChart,
  Bar,
  PieChart,
  Pie,
  Cell,
  XAxis,
  YAxis,
  Tooltip,
  CartesianGrid,
  Legend,
} from 'recharts';
import { Users, Briefcase, ClipboardList, TrendingUp } from 'lucide-react';
import DashboardLayout from '../../components/layout/DashboardLayout';
import StatCard from '../../components/common/StatCard';
import Card from '../../components/common/Card';
import LoadingSpinner from '../../components/common/LoadingSpinner';
import { adminApi } from '../../api/adminApi';
import { extractErrorMessage } from '../../api/axiosClient';
import { useToast } from '../../context/ToastContext';
import { formatLabel } from '../../utils/formatters';

const COLORS = ['#0f1e3a', '#2563eb', '#4f46e5', '#059669', '#e11d48', '#d97706'];

export default function AdminAnalyticsPage() {
  const toast = useToast();
  const [data, setData] = useState(null);
  const [loading, setLoading] = useState(true);

  useEffect(() => {
    adminApi
      .getAnalytics()
      .then(setData)
      .catch((err) => toast.error(extractErrorMessage(err, 'Failed to load analytics.')))
      .finally(() => setLoading(false));
  }, []);

  if (loading || !data) {
    return (
      <DashboardLayout title="Platform Analytics">
        <LoadingSpinner label="Computing placement metrics..." />
      </DashboardLayout>
    );
  }

  const appStatusData = (data.applicationsByStatus || []).map((i) => ({
    name: formatLabel(i.label),
    count: i.count,
  }));
  const companyData = (data.topCompaniesByJobs || []).map((i) => ({
    name: i.label,
    jobs: i.count,
  }));
  const userRoleData = (data.usersByRole || []).map((i) => ({
    name: formatLabel(i.label),
    value: i.count,
  }));
  const jobStatusData = (data.jobsByStatus || []).map((i) => ({
    name: formatLabel(i.label),
    count: i.count,
  }));

  return (
    <DashboardLayout title="Platform Analytics" subtitle="Real-time recruitment metrics, placement rate, and hiring distribution.">
      <div className="grid grid-cols-1 sm:grid-cols-2 lg:grid-cols-4 gap-4 mb-6">
        <StatCard title="Total Users" value={data.totalUsers} subtitle={`${data.totalStudents} students • ${data.totalRecruiters} recruiters`} icon={Users} accent="navy" />
        <StatCard title="Total Job Listings" value={data.totalJobs} icon={Briefcase} accent="blue" />
        <StatCard title="Total Applications" value={data.totalApplications} icon={ClipboardList} accent="indigo" />
        <StatCard title="Selection Rate" value={`${data.placementRate}%`} subtitle="Selected / Total applications" icon={TrendingUp} accent="emerald" />
      </div>

      <div className="grid lg:grid-cols-2 gap-6 mb-6">
        <Card>
          <h2 className="text-base font-bold text-navy-900 mb-1">Applications by Status</h2>
          <p className="text-xs text-slate-500 mb-4">Distribution across hiring stages</p>
          <div className="h-72">
            <ResponsiveContainer width="100%" height="100%">
              <BarChart data={appStatusData} margin={{ top: 10, right: 16, left: -16, bottom: 0 }}>
                <CartesianGrid strokeDasharray="3 3" stroke="#e2e8f0" vertical={false} />
                <XAxis dataKey="name" tick={{ fontSize: 12, fill: '#475569' }} />
                <YAxis allowDecimals={false} tick={{ fontSize: 12, fill: '#475569' }} />
                <Tooltip contentStyle={{ borderRadius: '10px', border: '1px solid #e2e8f0', fontSize: '12px' }} />
                <Bar dataKey="count" fill="#0f1e3a" radius={[6, 6, 0, 0]} maxBarSize={48} />
              </BarChart>
            </ResponsiveContainer>
          </div>
        </Card>

        <Card>
          <h2 className="text-base font-bold text-navy-900 mb-1">Users by Role</h2>
          <p className="text-xs text-slate-500 mb-4">Platform account composition</p>
          <div className="h-72">
            <ResponsiveContainer width="100%" height="100%">
              <PieChart>
                <Pie data={userRoleData} dataKey="value" nameKey="name" cx="50%" cy="50%" innerRadius={60} outerRadius={95} paddingAngle={3}>
                  {userRoleData.map((entry, idx) => (
                    <Cell key={entry.name} fill={COLORS[idx % COLORS.length]} />
                  ))}
                </Pie>
                <Tooltip contentStyle={{ borderRadius: '10px', border: '1px solid #e2e8f0', fontSize: '12px' }} />
                <Legend />
              </PieChart>
            </ResponsiveContainer>
          </div>
        </Card>
      </div>

      <div className="grid lg:grid-cols-2 gap-6">
        <Card>
          <h2 className="text-base font-bold text-navy-900 mb-1">Top Hiring Companies</h2>
          <p className="text-xs text-slate-500 mb-4">Companies with the most posted opportunities</p>
          <div className="h-72">
            <ResponsiveContainer width="100%" height="100%">
              <BarChart data={companyData} layout="vertical" margin={{ top: 10, right: 24, left: 20, bottom: 0 }}>
                <CartesianGrid strokeDasharray="3 3" stroke="#e2e8f0" horizontal={false} />
                <XAxis type="number" allowDecimals={false} tick={{ fontSize: 12, fill: '#475569' }} />
                <YAxis type="category" dataKey="name" width={130} tick={{ fontSize: 12, fill: '#334155' }} />
                <Tooltip contentStyle={{ borderRadius: '10px', border: '1px solid #e2e8f0', fontSize: '12px' }} />
                <Bar dataKey="jobs" fill="#2563eb" radius={[0, 6, 6, 0]} maxBarSize={28} />
              </BarChart>
            </ResponsiveContainer>
          </div>
        </Card>

        <Card>
          <h2 className="text-base font-bold text-navy-900 mb-1">Jobs by Moderation Status</h2>
          <p className="text-xs text-slate-500 mb-4">Active, closed, flagged, and removed listings</p>
          <div className="h-72">
            <ResponsiveContainer width="100%" height="100%">
              <BarChart data={jobStatusData} margin={{ top: 10, right: 16, left: -16, bottom: 0 }}>
                <CartesianGrid strokeDasharray="3 3" stroke="#e2e8f0" vertical={false} />
                <XAxis dataKey="name" tick={{ fontSize: 12, fill: '#475569' }} />
                <YAxis allowDecimals={false} tick={{ fontSize: 12, fill: '#475569' }} />
                <Tooltip contentStyle={{ borderRadius: '10px', border: '1px solid #e2e8f0', fontSize: '12px' }} />
                <Bar dataKey="count" fill="#4f46e5" radius={[6, 6, 0, 0]} maxBarSize={48} />
              </BarChart>
            </ResponsiveContainer>
          </div>
        </Card>
      </div>
    </DashboardLayout>
  );
}
