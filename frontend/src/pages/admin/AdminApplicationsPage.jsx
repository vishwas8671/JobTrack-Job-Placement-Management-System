import React, { useCallback, useEffect, useState } from 'react';
import { Search, ClipboardList } from 'lucide-react';
import DashboardLayout from '../../components/layout/DashboardLayout';
import Card from '../../components/common/Card';
import Badge from '../../components/common/Badge';
import Button from '../../components/common/Button';
import LoadingSpinner from '../../components/common/LoadingSpinner';
import EmptyState from '../../components/common/EmptyState';
import Pagination from '../../components/common/Pagination';
import { adminApi } from '../../api/adminApi';
import { extractErrorMessage } from '../../api/axiosClient';
import { useToast } from '../../context/ToastContext';
import { APPLICATION_STATUSES } from '../../utils/constants';
import { formatDate, formatLabel } from '../../utils/formatters';

export default function AdminApplicationsPage() {
  const toast = useToast();
  const [data, setData] = useState({ content: [], page: 0, totalPages: 0, totalElements: 0 });
  const [loading, setLoading] = useState(true);
  const [search, setSearch] = useState('');
  const [statusFilter, setStatusFilter] = useState('');
  const [page, setPage] = useState(0);

  const load = useCallback(async (overridePage = page) => {
    setLoading(true);
    try {
      const params = {
        page: overridePage,
        size: 12,
        ...(search.trim() && { search: search.trim() }),
        ...(statusFilter && { status: statusFilter }),
      };
      setData(await adminApi.getApplications(params));
    } catch (err) {
      toast.error(extractErrorMessage(err, 'Failed to load applications.'));
    } finally {
      setLoading(false);
    }
  }, [search, statusFilter, page]);

  useEffect(() => {
    load();
  }, [statusFilter, page]);

  return (
    <DashboardLayout title="Applications Monitor" subtitle="Monitor all student applications across every company and drive.">
      <Card>
        <form
          onSubmit={(e) => { e.preventDefault(); setPage(0); load(0); }}
          className="flex flex-col sm:flex-row gap-3 mb-5"
        >
          <div className="relative flex-1">
            <Search className="w-4 h-4 text-slate-400 absolute left-3 top-1/2 -translate-y-1/2" />
            <input
              type="text"
              placeholder="Search student, job title, or company..."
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
            {APPLICATION_STATUSES.map((s) => (
              <option key={s} value={s}>{formatLabel(s)}</option>
            ))}
          </select>
          <Button type="submit">Filter</Button>
        </form>

        {loading ? (
          <LoadingSpinner label="Loading applications..." />
        ) : data.content?.length === 0 ? (
          <EmptyState icon={ClipboardList} title="No applications found" />
        ) : (
          <>
            <div className="overflow-x-auto">
              <table className="w-full text-sm">
                <thead>
                  <tr className="text-left text-xs font-semibold text-slate-500 border-b border-slate-200">
                    <th className="pb-3 pr-4">Student</th>
                    <th className="pb-3 pr-4">Role</th>
                    <th className="pb-3 pr-4">Company</th>
                    <th className="pb-3 pr-4">CGPA</th>
                    <th className="pb-3 pr-4">Applied</th>
                    <th className="pb-3">Status</th>
                  </tr>
                </thead>
                <tbody className="divide-y divide-slate-100">
                  {data.content.map((a) => (
                    <tr key={a.id} className="hover:bg-slate-50/70">
                      <td className="py-3 pr-4">
                        <p className="font-semibold text-navy-900">{a.studentName}</p>
                        <p className="text-xs text-slate-500">{a.studentEmail}</p>
                      </td>
                      <td className="py-3 pr-4 text-slate-800 font-medium">{a.jobTitle}</td>
                      <td className="py-3 pr-4 text-slate-600">{a.companyName}</td>
                      <td className="py-3 pr-4 text-slate-600">{a.studentCgpa ?? '—'}</td>
                      <td className="py-3 pr-4 text-slate-500 text-xs">{formatDate(a.appliedAt)}</td>
                      <td className="py-3"><Badge status={a.status} /></td>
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
    </DashboardLayout>
  );
}
