import React, { useCallback, useEffect, useState } from 'react';
import { Search, Trash2, Briefcase } from 'lucide-react';
import DashboardLayout from '../../components/layout/DashboardLayout';
import Card from '../../components/common/Card';
import Badge from '../../components/common/Badge';
import Button from '../../components/common/Button';
import LoadingSpinner from '../../components/common/LoadingSpinner';
import EmptyState from '../../components/common/EmptyState';
import Pagination from '../../components/common/Pagination';
import ConfirmDialog from '../../components/common/ConfirmDialog';
import { adminApi } from '../../api/adminApi';
import { extractErrorMessage } from '../../api/axiosClient';
import { useToast } from '../../context/ToastContext';
import { JOB_STATUSES } from '../../utils/constants';
import { formatDate, formatLabel } from '../../utils/formatters';

export default function AdminJobsPage() {
  const toast = useToast();
  const [data, setData] = useState({ content: [], page: 0, totalPages: 0, totalElements: 0 });
  const [loading, setLoading] = useState(true);
  const [search, setSearch] = useState('');
  const [statusFilter, setStatusFilter] = useState('');
  const [page, setPage] = useState(0);
  const [deleteTarget, setDeleteTarget] = useState(null);

  const load = useCallback(async (overridePage = page) => {
    setLoading(true);
    try {
      const params = {
        page: overridePage,
        size: 10,
        ...(search.trim() && { search: search.trim() }),
        ...(statusFilter && { status: statusFilter }),
      };
      setData(await adminApi.getJobs(params));
    } catch (err) {
      toast.error(extractErrorMessage(err, 'Failed to load job listings.'));
    } finally {
      setLoading(false);
    }
  }, [search, statusFilter, page]);

  useEffect(() => {
    load();
  }, [statusFilter, page]);

  const updateStatus = async (jobId, status) => {
    try {
      await adminApi.updateJobStatus(jobId, status);
      toast.success(`Job status updated to ${formatLabel(status)}.`);
      load();
    } catch (err) {
      toast.error(extractErrorMessage(err, 'Failed to update job status.'));
    }
  };

  const handleDelete = async () => {
    if (!deleteTarget) return;
    try {
      await adminApi.deleteJob(deleteTarget.id);
      toast.success('Job listing removed permanently.');
      load();
    } catch (err) {
      toast.error(extractErrorMessage(err, 'Could not delete job listing.'));
    } finally {
      setDeleteTarget(null);
    }
  };

  return (
    <DashboardLayout title="Job Listings Moderation" subtitle="Oversee, flag, close, or remove job postings across the platform.">
      <Card>
        <form
          onSubmit={(e) => { e.preventDefault(); setPage(0); load(0); }}
          className="flex flex-col sm:flex-row gap-3 mb-5"
        >
          <div className="relative flex-1">
            <Search className="w-4 h-4 text-slate-400 absolute left-3 top-1/2 -translate-y-1/2" />
            <input
              type="text"
              placeholder="Search title or company..."
              value={search}
              onChange={(e) => setSearch(e.target.value)}
              className="w-full pl-9 pr-3 py-2 rounded-lg border border-slate-300 text-sm focus:outline-none focus:ring-2 focus:ring-blue-600/20 focus:border-blue-600"
            />
          </div>
          <select
            value={statusFilter}
            onChange={(e) => { setStatusFilter(e.target.value); setPage(0); }}
            className="rounded-lg border border-slate-300 px-3 py-2 text-sm bg-white"
          >
            <option value="">All Statuses</option>
            {JOB_STATUSES.map((s) => (
              <option key={s} value={s}>{formatLabel(s)}</option>
            ))}
          </select>
          <Button type="submit">Filter</Button>
        </form>

        {loading ? (
          <LoadingSpinner label="Loading jobs..." />
        ) : data.content?.length === 0 ? (
          <EmptyState icon={Briefcase} title="No job listings found" />
        ) : (
          <>
            <div className="overflow-x-auto">
              <table className="w-full text-sm">
                <thead>
                  <tr className="text-left text-xs font-semibold text-slate-500 border-b border-slate-200">
                    <th className="pb-3 pr-4">Role / Company</th>
                    <th className="pb-3 pr-4">Recruiter</th>
                    <th className="pb-3 pr-4">Applicants</th>
                    <th className="pb-3 pr-4">Deadline</th>
                    <th className="pb-3 pr-4">Status</th>
                    <th className="pb-3 text-right">Moderation</th>
                  </tr>
                </thead>
                <tbody className="divide-y divide-slate-100">
                  {data.content.map((j) => (
                    <tr key={j.id} className="hover:bg-slate-50/70">
                      <td className="py-3.5 pr-4">
                        <p className="font-semibold text-navy-900">{j.title}</p>
                        <p className="text-xs text-slate-500">{j.companyName} • {j.location}</p>
                      </td>
                      <td className="py-3.5 pr-4 text-slate-600">{j.recruiterName}</td>
                      <td className="py-3.5 pr-4 text-slate-700">{j.applicantCount}</td>
                      <td className="py-3.5 pr-4 text-slate-500 text-xs">{formatDate(j.applicationDeadline)}</td>
                      <td className="py-3.5 pr-4"><Badge status={j.status} /></td>
                      <td className="py-3.5 text-right">
                        <div className="inline-flex items-center gap-2">
                          <select
                            value={j.status}
                            onChange={(e) => updateStatus(j.id, e.target.value)}
                            className="rounded-md border border-slate-300 px-2 py-1 text-xs bg-white"
                          >
                            {JOB_STATUSES.map((s) => (
                              <option key={s} value={s}>{formatLabel(s)}</option>
                            ))}
                          </select>
                          <button
                            onClick={() => setDeleteTarget(j)}
                            className="p-1.5 rounded-lg text-slate-500 hover:text-rose-600 hover:bg-rose-50 cursor-pointer"
                            title="Delete job"
                          >
                            <Trash2 className="w-4 h-4" />
                          </button>
                        </div>
                      </td>
                    </tr>
                  ))}
                </tbody>
              </table>
            </div>
            <Pagination
              page={data.page}
              totalPages={data.totalPages}
              totalElements={data.totalElements}
              onPageChange={setPage}
            />
          </>
        )}
      </Card>

      <ConfirmDialog
        open={Boolean(deleteTarget)}
        onClose={() => setDeleteTarget(null)}
        onConfirm={handleDelete}
        title="Delete Job Listing"
        message={`Permanently delete "${deleteTarget?.title}"?`}
        confirmText="Delete"
      />
    </DashboardLayout>
  );
}
