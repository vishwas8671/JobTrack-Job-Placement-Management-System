import React, { useEffect, useState } from 'react';
import { Link } from 'react-router-dom';
import { Plus, Edit2, Trash2, Users, Briefcase } from 'lucide-react';
import DashboardLayout from '../../components/layout/DashboardLayout';
import Card from '../../components/common/Card';
import Badge from '../../components/common/Badge';
import Button from '../../components/common/Button';
import LoadingSpinner from '../../components/common/LoadingSpinner';
import EmptyState from '../../components/common/EmptyState';
import Pagination from '../../components/common/Pagination';
import ConfirmDialog from '../../components/common/ConfirmDialog';
import JobFormModal from './JobFormModal';
import { jobApi } from '../../api/jobApi';
import { extractErrorMessage } from '../../api/axiosClient';
import { useAuth } from '../../context/AuthContext';
import { useToast } from '../../context/ToastContext';
import { formatDate, formatLabel } from '../../utils/formatters';

export default function RecruiterJobsPage() {
  const { user } = useAuth();
  const toast = useToast();
  const [data, setData] = useState({ content: [], page: 0, totalPages: 0, totalElements: 0 });
  const [page, setPage] = useState(0);
  const [loading, setLoading] = useState(true);
  const [modalOpen, setModalOpen] = useState(false);
  const [editingJob, setEditingJob] = useState(null);
  const [deleteTarget, setDeleteTarget] = useState(null);

  const load = async () => {
    setLoading(true);
    try {
      setData(await jobApi.getMine({ page, size: 10 }));
    } catch (err) {
      toast.error(extractErrorMessage(err, 'Failed to load your job postings.'));
    } finally {
      setLoading(false);
    }
  };

  useEffect(() => {
    load();
  }, [page]);

  const handleDelete = async () => {
    if (!deleteTarget) return;
    try {
      await jobApi.remove(deleteTarget.id);
      toast.success(
        deleteTarget.applicantCount > 0
          ? 'Job closed to preserve existing applicant records.'
          : 'Job listing deleted.'
      );
      load();
    } catch (err) {
      toast.error(extractErrorMessage(err, 'Failed to delete job.'));
    } finally {
      setDeleteTarget(null);
    }
  };

  return (
    <DashboardLayout
      title="Job Postings"
      subtitle="Create, update, and manage campus hiring roles for your company."
      actions={
        <Button
          onClick={() => { setEditingJob(null); setModalOpen(true); }}
          disabled={user?.status !== 'ACTIVE'}
        >
          <Plus className="w-4 h-4" /> Post New Job
        </Button>
      }
    >
      <Card>
        {loading ? (
          <LoadingSpinner label="Loading job postings..." />
        ) : data.content?.length === 0 ? (
          <EmptyState
            icon={Briefcase}
            title="No job postings yet"
            description="Publish your first opening to start attracting student candidates."
            action={
              <Button
                onClick={() => { setEditingJob(null); setModalOpen(true); }}
                disabled={user?.status !== 'ACTIVE'}
              >
                <Plus className="w-4 h-4" /> Post First Job
              </Button>
            }
          />
        ) : (
          <>
            <div className="overflow-x-auto">
              <table className="w-full text-sm">
                <thead>
                  <tr className="text-left text-xs font-semibold text-slate-500 border-b border-slate-200">
                    <th className="pb-3 pr-4">Job Title</th>
                    <th className="pb-3 pr-4">Location / Type</th>
                    <th className="pb-3 pr-4">CTC</th>
                    <th className="pb-3 pr-4">Deadline</th>
                    <th className="pb-3 pr-4">Applicants</th>
                    <th className="pb-3 pr-4">Status</th>
                    <th className="pb-3 text-right">Actions</th>
                  </tr>
                </thead>
                <tbody className="divide-y divide-slate-100">
                  {data.content.map((job) => (
                    <tr key={job.id} className="hover:bg-slate-50/70">
                      <td className="py-3.5 pr-4">
                        <p className="font-semibold text-navy-900">{job.title}</p>
                        <p className="text-xs text-slate-500">{job.openings} opening(s) • Min CGPA: {job.minCgpa ?? 'N/A'}</p>
                      </td>
                      <td className="py-3.5 pr-4 text-slate-600">
                        <p>{job.location}</p>
                        <p className="text-xs text-slate-400">{formatLabel(job.employmentType)} • {formatLabel(job.workMode)}</p>
                      </td>
                      <td className="py-3.5 pr-4 text-slate-700">{job.salaryCtc || '—'}</td>
                      <td className="py-3.5 pr-4 text-slate-500">{formatDate(job.applicationDeadline)}</td>
                      <td className="py-3.5 pr-4">
                        <Link
                          to={`/recruiter/jobs/${job.id}/applicants`}
                          className="inline-flex items-center gap-1.5 text-xs font-semibold text-blue-600 hover:underline"
                        >
                          <Users className="w-3.5 h-3.5" /> {job.applicantCount} view
                        </Link>
                      </td>
                      <td className="py-3.5 pr-4"><Badge status={job.status} /></td>
                      <td className="py-3.5 text-right">
                        <div className="inline-flex items-center gap-1.5">
                          <button
                            onClick={() => { setEditingJob(job); setModalOpen(true); }}
                            className="p-1.5 rounded-lg text-slate-500 hover:text-navy-900 hover:bg-slate-100 cursor-pointer"
                            title="Edit job"
                          >
                            <Edit2 className="w-4 h-4" />
                          </button>
                          <button
                            onClick={() => setDeleteTarget(job)}
                            className="p-1.5 rounded-lg text-slate-500 hover:text-rose-600 hover:bg-rose-50 cursor-pointer"
                            title="Delete/Close job"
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

      <JobFormModal
        open={modalOpen}
        onClose={() => setModalOpen(false)}
        job={editingJob}
        onSaved={load}
      />

      <ConfirmDialog
        open={Boolean(deleteTarget)}
        onClose={() => setDeleteTarget(null)}
        onConfirm={handleDelete}
        title={deleteTarget?.applicantCount > 0 ? 'Close Job Listing' : 'Delete Job Listing'}
        message={
          deleteTarget?.applicantCount > 0
            ? `"${deleteTarget?.title}" already has ${deleteTarget.applicantCount} applicant(s). It will be closed instead of deleted so records are preserved.`
            : `Permanently delete "${deleteTarget?.title}"?`
        }
        confirmText={deleteTarget?.applicantCount > 0 ? 'Close Job' : 'Delete'}
      />
    </DashboardLayout>
  );
}
