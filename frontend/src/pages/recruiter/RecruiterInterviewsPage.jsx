import React, { useEffect, useState } from 'react';
import { Calendar, Edit2, ExternalLink } from 'lucide-react';
import DashboardLayout from '../../components/layout/DashboardLayout';
import Card from '../../components/common/Card';
import Badge from '../../components/common/Badge';
import Button from '../../components/common/Button';
import Modal from '../../components/common/Modal';
import InputField from '../../components/common/InputField';
import LoadingSpinner from '../../components/common/LoadingSpinner';
import EmptyState from '../../components/common/EmptyState';
import Pagination from '../../components/common/Pagination';
import { interviewApi } from '../../api/interviewApi';
import { extractErrorMessage } from '../../api/axiosClient';
import { useToast } from '../../context/ToastContext';
import { INTERVIEW_MODES } from '../../utils/constants';
import { formatDateTime, formatLabel } from '../../utils/formatters';

export default function RecruiterInterviewsPage() {
  const toast = useToast();
  const [data, setData] = useState({ content: [], page: 0, totalPages: 0, totalElements: 0 });
  const [page, setPage] = useState(0);
  const [loading, setLoading] = useState(true);
  const [editing, setEditing] = useState(null);
  const [form, setForm] = useState({});
  const [saving, setSaving] = useState(false);

  const load = async () => {
    setLoading(true);
    try {
      setData(await interviewApi.getMine({ page, size: 10 }));
    } catch (err) {
      toast.error(extractErrorMessage(err, 'Failed to load interviews.'));
    } finally {
      setLoading(false);
    }
  };

  useEffect(() => {
    load();
  }, [page]);

  const openEdit = (iv) => {
    setEditing(iv);
    setForm({
      title: iv.title || '',
      scheduledAt: iv.scheduledAt ? iv.scheduledAt.slice(0, 16) : '',
      durationMinutes: iv.durationMinutes || 45,
      mode: iv.mode || 'ONLINE',
      meetingLink: iv.meetingLink || '',
      location: iv.location || '',
      instructions: iv.instructions || '',
      status: iv.status || 'SCHEDULED',
    });
  };

  const handleSave = async (e) => {
    e.preventDefault();
    setSaving(true);
    try {
      await interviewApi.update(editing.id, {
        ...form,
        durationMinutes: Number(form.durationMinutes),
      });
      toast.success('Interview updated and candidate notified.');
      setEditing(null);
      load();
    } catch (err) {
      toast.error(extractErrorMessage(err, 'Could not update interview.'));
    } finally {
      setSaving(false);
    }
  };

  return (
    <DashboardLayout
      title="Interviews"
      subtitle="Manage interview schedules, meeting links, and candidate reminders."
    >
      <Card>
        {loading ? (
          <LoadingSpinner label="Loading scheduled interviews..." />
        ) : data.content?.length === 0 ? (
          <EmptyState
            icon={Calendar}
            title="No interviews scheduled"
            description="Open the Applicants tab to schedule an interview with a candidate."
          />
        ) : (
          <>
            <div className="overflow-x-auto">
              <table className="w-full text-sm">
                <thead>
                  <tr className="text-left text-xs font-semibold text-slate-500 border-b border-slate-200">
                    <th className="pb-3 pr-4">Candidate</th>
                    <th className="pb-3 pr-4">Interview &amp; Role</th>
                    <th className="pb-3 pr-4">Date &amp; Time</th>
                    <th className="pb-3 pr-4">Mode / Link</th>
                    <th className="pb-3 pr-4">Status</th>
                    <th className="pb-3 text-right">Edit</th>
                  </tr>
                </thead>
                <tbody className="divide-y divide-slate-100">
                  {data.content.map((iv) => (
                    <tr key={iv.id} className="hover:bg-slate-50/70">
                      <td className="py-3.5 pr-4">
                        <p className="font-semibold text-navy-900">{iv.studentName}</p>
                        <p className="text-xs text-slate-500">{iv.studentEmail}</p>
                      </td>
                      <td className="py-3.5 pr-4">
                        <p className="font-medium text-slate-800">{iv.title}</p>
                        <p className="text-xs text-slate-500">{iv.jobTitle}</p>
                      </td>
                      <td className="py-3.5 pr-4 text-xs">
                        <p className="font-semibold text-navy-900">{formatDateTime(iv.scheduledAt)}</p>
                        <p className="text-slate-500">{iv.durationMinutes} min</p>
                      </td>
                      <td className="py-3.5 pr-4 text-xs">
                        <p>{formatLabel(iv.mode)}</p>
                        {iv.meetingLink && (
                          <a
                            href={iv.meetingLink}
                            target="_blank"
                            rel="noreferrer"
                            className="inline-flex items-center gap-1 text-blue-600 hover:underline mt-0.5"
                          >
                            Meeting Link <ExternalLink className="w-3 h-3" />
                          </a>
                        )}
                      </td>
                      <td className="py-3.5 pr-4"><Badge status={iv.status} /></td>
                      <td className="py-3.5 text-right">
                        <Button variant="secondary" size="sm" onClick={() => openEdit(iv)}>
                          <Edit2 className="w-3.5 h-3.5" /> Manage
                        </Button>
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

      <Modal open={Boolean(editing)} onClose={() => setEditing(null)} title="Manage Interview">
        <form onSubmit={handleSave} className="space-y-4">
          <InputField
            label="Title"
            required
            value={form.title || ''}
            onChange={(e) => setForm({ ...form, title: e.target.value })}
          />
          <div className="grid sm:grid-cols-2 gap-4">
            <InputField
              label="Date & Time"
              type="datetime-local"
              required
              value={form.scheduledAt || ''}
              onChange={(e) => setForm({ ...form, scheduledAt: e.target.value })}
            />
            <InputField
              label="Duration (min)"
              type="number"
              min={15}
              max={240}
              value={form.durationMinutes || 45}
              onChange={(e) => setForm({ ...form, durationMinutes: e.target.value })}
            />
          </div>
          <div className="grid sm:grid-cols-2 gap-4">
            <InputField
              as="select"
              label="Mode"
              value={form.mode || 'ONLINE'}
              onChange={(e) => setForm({ ...form, mode: e.target.value })}
            >
              {INTERVIEW_MODES.map((m) => (
                <option key={m.value} value={m.value}>{m.label}</option>
              ))}
            </InputField>
            <InputField
              as="select"
              label="Status"
              value={form.status || 'SCHEDULED'}
              onChange={(e) => setForm({ ...form, status: e.target.value })}
            >
              <option value="SCHEDULED">Scheduled</option>
              <option value="RESCHEDULED">Rescheduled</option>
              <option value="COMPLETED">Completed</option>
              <option value="CANCELLED">Cancelled</option>
            </InputField>
          </div>
          <InputField
            label="Meeting Link"
            value={form.meetingLink || ''}
            onChange={(e) => setForm({ ...form, meetingLink: e.target.value })}
          />
          <InputField
            as="textarea"
            label="Instructions"
            value={form.instructions || ''}
            onChange={(e) => setForm({ ...form, instructions: e.target.value })}
          />
          <div className="flex justify-end gap-2.5 pt-2">
            <Button variant="secondary" onClick={() => setEditing(null)}>Cancel</Button>
            <Button type="submit" loading={saving}>Save Updates</Button>
          </div>
        </form>
      </Modal>
    </DashboardLayout>
  );
}
