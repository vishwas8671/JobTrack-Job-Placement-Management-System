import React, { useEffect, useState } from 'react';
import { Link } from 'react-router-dom';
import { FileText, ExternalLink } from 'lucide-react';
import DashboardLayout from '../../components/layout/DashboardLayout';
import Card from '../../components/common/Card';
import Badge from '../../components/common/Badge';
import LoadingSpinner from '../../components/common/LoadingSpinner';
import EmptyState from '../../components/common/EmptyState';
import Pagination from '../../components/common/Pagination';
import { applicationApi } from '../../api/applicationApi';
import { extractErrorMessage } from '../../api/axiosClient';
import { useToast } from '../../context/ToastContext';
import { APPLICATION_STATUSES } from '../../utils/constants';
import { formatDate, formatLabel } from '../../utils/formatters';

export default function StudentApplicationsPage() {
  const toast = useToast();
  const [data, setData] = useState({ content: [], page: 0, totalPages: 0, totalElements: 0 });
  const [statusFilter, setStatusFilter] = useState('');
  const [page, setPage] = useState(0);
  const [loading, setLoading] = useState(true);

  const load = async () => {
    setLoading(true);
    try {
      const params = { page, size: 10 };
      if (statusFilter) params.status = statusFilter;
      setData(await applicationApi.getMine(params));
    } catch (err) {
      toast.error(extractErrorMessage(err, 'Failed to load applications.'));
    } finally {
      setLoading(false);
    }
  };

  useEffect(() => {
    load();
  }, [page, statusFilter]);

  return (
    <DashboardLayout
      title="My Applications"
      subtitle="Track the live status of every job application you have submitted."
    >
      <Card>
        <div className="flex flex-wrap items-center gap-2 mb-5">
          <button
            onClick={() => { setStatusFilter(''); setPage(0); }}
            className={`px-3 py-1.5 rounded-lg text-xs font-semibold transition-colors cursor-pointer ${
              statusFilter === '' ? 'bg-navy-900 text-white' : 'bg-slate-100 text-slate-600 hover:bg-slate-200'
            }`}
          >
            All
          </button>
          {APPLICATION_STATUSES.map((st) => (
            <button
              key={st}
              onClick={() => { setStatusFilter(st); setPage(0); }}
              className={`px-3 py-1.5 rounded-lg text-xs font-semibold transition-colors cursor-pointer ${
                statusFilter === st ? 'bg-navy-900 text-white' : 'bg-slate-100 text-slate-600 hover:bg-slate-200'
              }`}
            >
              {formatLabel(st)}
            </button>
          ))}
        </div>

        {loading ? (
          <LoadingSpinner label="Loading applications..." />
        ) : data.content?.length === 0 ? (
          <EmptyState
            icon={FileText}
            title="No applications found"
            description={statusFilter ? 'No applications match this status filter.' : 'Browse jobs and start applying today.'}
            action={
              !statusFilter && (
                <Link
                  to="/student/jobs"
                  className="inline-flex items-center px-4 py-2 rounded-lg bg-navy-900 text-white text-sm font-medium hover:bg-navy-800"
                >
                  Browse Jobs
                </Link>
              )
            }
          />
        ) : (
          <>
            <div className="overflow-x-auto">
              <table className="w-full text-sm">
                <thead>
                  <tr className="text-left text-xs font-semibold text-slate-500 border-b border-slate-200">
                    <th className="pb-3 pr-4">Job Role</th>
                    <th className="pb-3 pr-4">Company</th>
                    <th className="pb-3 pr-4">Location</th>
                    <th className="pb-3 pr-4">CTC</th>
                    <th className="pb-3 pr-4">Applied Date</th>
                    <th className="pb-3 pr-4">Status</th>
                    <th className="pb-3">Notes</th>
                  </tr>
                </thead>
                <tbody className="divide-y divide-slate-100">
                  {data.content.map((app) => (
                    <tr key={app.id} className="hover:bg-slate-50/70">
                      <td className="py-3.5 pr-4">
                        <Link
                          to={`/student/jobs/${app.jobId}`}
                          className="font-semibold text-navy-900 hover:text-blue-600 inline-flex items-center gap-1"
                        >
                          {app.jobTitle} <ExternalLink className="w-3 h-3 text-slate-400" />
                        </Link>
                      </td>
                      <td className="py-3.5 pr-4 text-slate-700">{app.companyName}</td>
                      <td className="py-3.5 pr-4 text-slate-500">{app.jobLocation}</td>
                      <td className="py-3.5 pr-4 text-slate-700">{app.salaryCtc || '—'}</td>
                      <td className="py-3.5 pr-4 text-slate-500">{formatDate(app.appliedAt)}</td>
                      <td className="py-3.5 pr-4"><Badge status={app.status} /></td>
                      <td className="py-3.5 text-xs text-slate-600 max-w-[220px] truncate" title={app.recruiterNotes || ''}>
                        {app.recruiterNotes || '—'}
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
    </DashboardLayout>
  );
}
