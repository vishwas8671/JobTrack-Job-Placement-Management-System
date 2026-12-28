import React, { useEffect, useState } from 'react';
import { Flag } from 'lucide-react';
import DashboardLayout from '../../components/layout/DashboardLayout';
import Card from '../../components/common/Card';
import Badge from '../../components/common/Badge';
import Button from '../../components/common/Button';
import Modal from '../../components/common/Modal';
import InputField from '../../components/common/InputField';
import LoadingSpinner from '../../components/common/LoadingSpinner';
import EmptyState from '../../components/common/EmptyState';
import Pagination from '../../components/common/Pagination';
import { adminApi } from '../../api/adminApi';
import { extractErrorMessage } from '../../api/axiosClient';
import { useToast } from '../../context/ToastContext';
import { formatDate } from '../../utils/formatters';

export default function AdminReportsPage() {
  const toast = useToast();
  const [data, setData] = useState({ content: [], page: 0, totalPages: 0, totalElements: 0 });
  const [statusFilter, setStatusFilter] = useState('');
  const [page, setPage] = useState(0);
  const [loading, setLoading] = useState(true);
  const [selected, setSelected] = useState(null);
  const [form, setForm] = useState({ status: 'RESOLVED', adminNotes: '', removeJob: false });
  const [saving, setSaving] = useState(false);

  const load = async () => {
    setLoading(true);
    try {
      const params = { page, size: 10, ...(statusFilter && { status: statusFilter }) };
      setData(await adminApi.getReports(params));
    } catch (err) {
      toast.error(extractErrorMessage(err, 'Failed to load reports.'));
    } finally {
      setLoading(false);
    }
  };

  useEffect(() => {
    load();
  }, [statusFilter, page]);

  const handleResolve = async (e) => {
    e.preventDefault();
    setSaving(true);
    try {
      await adminApi.resolveReport(selected.id, form);
      toast.success('Report decision saved.');
      setSelected(null);
      load();
    } catch (err) {
      toast.error(extractErrorMessage(err, 'Could not resolve report.'));
    } finally {
      setSaving(false);
    }
  };

  return (
    <DashboardLayout title="Reported Job Listings" subtitle="Investigate flagged or inappropriate job listings and take action.">
      <Card>
        <div className="flex flex-wrap gap-2 mb-5">
          {['', 'OPEN', 'REVIEWED', 'RESOLVED', 'DISMISSED'].map((st) => (
            <button
              key={st || 'ALL'}
              onClick={() => { setStatusFilter(st); setPage(0); }}
              className={`px-3 py-1.5 rounded-lg text-xs font-semibold cursor-pointer ${
                statusFilter === st ? 'bg-navy-900 text-white' : 'bg-slate-100 text-slate-600 hover:bg-slate-200'
              }`}
            >
              {st || 'All'}
            </button>
          ))}
        </div>

        {loading ? (
          <LoadingSpinner label="Loading reports..." />
        ) : data.content?.length === 0 ? (
          <EmptyState icon={Flag} title="No reports found" description="All job listings are currently clear." />
        ) : (
          <>
            <div className="space-y-3">
              {data.content.map((r) => (
                <div key={r.id} className="rounded-xl border border-slate-200 p-4 flex flex-col sm:flex-row sm:items-center justify-between gap-4">
                  <div className="min-w-0">
                    <div className="flex flex-wrap items-center gap-2">
                      <p className="font-bold text-navy-900">{r.jobTitle}</p>
                      <span className="text-xs text-slate-500">({r.companyName})</span>
                      <Badge status={r.status} />
                      <Badge status={r.jobStatus} />
                    </div>
                    <p className="text-sm text-slate-700 mt-1.5 font-medium">{r.reason}</p>
                    {r.details && <p className="text-xs text-slate-600 mt-0.5">{r.details}</p>}
                    <p className="text-[11px] text-slate-400 mt-1.5">
                      Reported by {r.reporterName} ({r.reporterEmail}) on {formatDate(r.createdAt)}
                    </p>
                    {r.adminNotes && (
                      <p className="text-xs text-blue-700 bg-blue-50 border border-blue-100 rounded-md px-2.5 py-1 mt-2 inline-block">
                        Admin Note: {r.adminNotes}
                      </p>
                    )}
                  </div>
                  <Button
                    variant="secondary"
                    size="sm"
                    onClick={() => {
                      setSelected(r);
                      setForm({ status: r.status === 'OPEN' ? 'RESOLVED' : r.status, adminNotes: r.adminNotes || '', removeJob: false });
                    }}
                  >
                    Take Action
                  </Button>
                </div>
              ))}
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

      <Modal open={Boolean(selected)} onClose={() => setSelected(null)} title="Review Job Report" subtitle={selected?.jobTitle}>
        <form onSubmit={handleResolve} className="space-y-4">
          <InputField
            as="select"
            label="Resolution Status"
            value={form.status}
            onChange={(e) => setForm({ ...form, status: e.target.value })}
          >
            <option value="REVIEWED">Under Review</option>
            <option value="RESOLVED">Resolved</option>
            <option value="DISMISSED">Dismissed</option>
          </InputField>
          <InputField
            as="textarea"
            label="Admin Notes"
            placeholder="Summarize findings and actions taken..."
            value={form.adminNotes}
            onChange={(e) => setForm({ ...form, adminNotes: e.target.value })}
          />
          <label className="flex items-center gap-2 text-sm text-rose-700 font-medium cursor-pointer">
            <input
              type="checkbox"
              checked={form.removeJob}
              onChange={(e) => setForm({ ...form, removeJob: e.target.checked })}
              className="rounded border-slate-300 text-rose-600 focus:ring-rose-500"
            />
            Also remove this job listing from the platform
          </label>
          <div className="flex justify-end gap-2.5 pt-2">
            <Button variant="secondary" onClick={() => setSelected(null)}>Cancel</Button>
            <Button type="submit" loading={saving}>Save Decision</Button>
          </div>
        </form>
      </Modal>
    </DashboardLayout>
  );
}
