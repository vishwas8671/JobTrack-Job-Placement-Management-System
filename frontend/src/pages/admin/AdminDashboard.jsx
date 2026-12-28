import React, { useEffect, useState } from 'react';
import { Link } from 'react-router-dom';
import { Users, Briefcase, ClipboardList, Flag, UserCheck, ArrowRight } from 'lucide-react';
import DashboardLayout from '../../components/layout/DashboardLayout';
import StatCard from '../../components/common/StatCard';
import Card from '../../components/common/Card';
import Badge from '../../components/common/Badge';
import Button from '../../components/common/Button';
import LoadingSpinner from '../../components/common/LoadingSpinner';
import EmptyState from '../../components/common/EmptyState';
import { adminApi } from '../../api/adminApi';
import { extractErrorMessage } from '../../api/axiosClient';
import { useToast } from '../../context/ToastContext';
import { formatDate } from '../../utils/formatters';

export default function AdminDashboard() {
  const toast = useToast();
  const [data, setData] = useState(null);
  const [loading, setLoading] = useState(true);

  const load = async () => {
    setLoading(true);
    try {
      setData(await adminApi.getDashboard());
    } catch (err) {
      toast.error(extractErrorMessage(err, 'Failed to load admin dashboard.'));
    } finally {
      setLoading(false);
    }
  };

  useEffect(() => {
    load();
  }, []);

  const handleApprove = async (userId) => {
    try {
      await adminApi.updateUserStatus(userId, 'ACTIVE');
      toast.success('Recruiter approved successfully!');
      load();
    } catch (err) {
      toast.error(extractErrorMessage(err, 'Failed to approve recruiter.'));
    }
  };

  if (loading || !data) {
    return (
      <DashboardLayout title="Admin Dashboard">
        <LoadingSpinner label="Loading platform overview..." />
      </DashboardLayout>
    );
  }

  return (
    <DashboardLayout
      title="Admin Dashboard"
      subtitle="Platform-wide supervision of students, recruiters, jobs, applications, and reports."
      actions={
        <Link
          to="/admin/analytics"
          className="hidden sm:inline-flex items-center gap-1.5 px-4 py-2 rounded-lg bg-navy-900 text-white text-sm font-medium hover:bg-navy-800"
        >
          View Analytics <ArrowRight className="w-4 h-4" />
        </Link>
      }
    >
      <div className="grid grid-cols-1 sm:grid-cols-2 lg:grid-cols-4 gap-4 mb-6">
        <StatCard
          title="Total Students"
          value={data.totalStudents}
          subtitle="Registered student accounts"
          icon={Users}
          accent="navy"
        />
        <StatCard
          title="Total Recruiters"
          value={data.totalRecruiters}
          subtitle={`${data.pendingRecruiters} awaiting approval`}
          icon={UserCheck}
          accent="amber"
        />
        <StatCard
          title="Job Listings"
          value={data.totalJobs}
          subtitle={`${data.activeJobs} active right now`}
          icon={Briefcase}
          accent="blue"
        />
        <StatCard
          title="Applications"
          value={data.totalApplications}
          subtitle={`${data.selectedApplications} selected • ${data.openReports} open reports`}
          icon={ClipboardList}
          accent="emerald"
        />
      </div>

      <div className="grid lg:grid-cols-2 gap-6 mb-6">
        <Card>
          <div className="flex items-center justify-between mb-4">
            <h2 className="text-base font-bold text-navy-900">Pending Recruiter Approvals</h2>
            <Link to="/admin/users" className="text-xs font-semibold text-blue-600 hover:underline">
              Manage all users
            </Link>
          </div>
          {data.pendingRecruiterList?.length === 0 ? (
            <EmptyState icon={UserCheck} title="All recruiters verified" description="No accounts are pending review." />
          ) : (
            <div className="space-y-3">
              {data.pendingRecruiterList.map((u) => (
                <div key={u.id} className="flex items-center justify-between gap-3 p-3 rounded-lg border border-slate-200 bg-slate-50/50">
                  <div className="min-w-0">
                    <p className="text-sm font-semibold text-navy-900 truncate">{u.fullName}</p>
                    <p className="text-xs text-slate-500 truncate">{u.email} {u.organizationOrCollege ? `• ${u.organizationOrCollege}` : ''}</p>
                  </div>
                  <Button size="sm" variant="success" onClick={() => handleApprove(u.id)}>
                    Approve
                  </Button>
                </div>
              ))}
            </div>
          )}
        </Card>

        <Card>
          <div className="flex items-center justify-between mb-4">
            <h2 className="text-base font-bold text-navy-900">Recent Job Reports</h2>
            <Link to="/admin/reports" className="text-xs font-semibold text-blue-600 hover:underline">
              Review all
            </Link>
          </div>
          {data.recentReports?.length === 0 ? (
            <EmptyState icon={Flag} title="No reports submitted" description="Reported listings will appear here." />
          ) : (
            <div className="space-y-3">
              {data.recentReports.map((r) => (
                <div key={r.id} className="p-3 rounded-lg border border-slate-200 bg-slate-50/50">
                  <div className="flex items-start justify-between gap-2">
                    <p className="text-sm font-semibold text-navy-900">{r.jobTitle}</p>
                    <Badge status={r.status} />
                  </div>
                  <p className="text-xs text-slate-600 mt-1">{r.reason} — by {r.reporterName}</p>
                  <p className="text-[11px] text-slate-400 mt-1">{formatDate(r.createdAt)}</p>
                </div>
              ))}
            </div>
          )}
        </Card>
      </div>

      <Card>
        <div className="flex items-center justify-between mb-4">
          <h2 className="text-base font-bold text-navy-900">Recently Published Jobs</h2>
          <Link to="/admin/jobs" className="text-xs font-semibold text-blue-600 hover:underline">
            All Jobs
          </Link>
        </div>
        <div className="overflow-x-auto">
          <table className="w-full text-sm">
            <thead>
              <tr className="text-left text-xs font-semibold text-slate-500 border-b border-slate-200">
                <th className="pb-3 pr-4">Job Title</th>
                <th className="pb-3 pr-4">Company</th>
                <th className="pb-3 pr-4">Applicants</th>
                <th className="pb-3 pr-4">Deadline</th>
                <th className="pb-3">Status</th>
              </tr>
            </thead>
            <tbody className="divide-y divide-slate-100">
              {data.recentJobs?.map((j) => (
                <tr key={j.id} className="hover:bg-slate-50/70">
                  <td className="py-3 pr-4 font-medium text-navy-900">{j.title}</td>
                  <td className="py-3 pr-4 text-slate-600">{j.companyName}</td>
                  <td className="py-3 pr-4 text-slate-600">{j.applicantCount}</td>
                  <td className="py-3 pr-4 text-slate-500">{formatDate(j.applicationDeadline)}</td>
                  <td className="py-3"><Badge status={j.status} /></td>
                </tr>
              ))}
            </tbody>
          </table>
        </div>
      </Card>
    </DashboardLayout>
  );
}
