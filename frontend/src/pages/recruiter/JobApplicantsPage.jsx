import React, { useCallback, useEffect, useState } from 'react';
import { useParams, Link } from 'react-router-dom';
import { Search, Download, Calendar, Eye, Users, ArrowLeft } from 'lucide-react';
import DashboardLayout from '../../components/layout/DashboardLayout';
import Card from '../../components/common/Card';
import Badge from '../../components/common/Badge';
import Button from '../../components/common/Button';
import Modal from '../../components/common/Modal';
import InputField from '../../components/common/InputField';
import LoadingSpinner from '../../components/common/LoadingSpinner';
import EmptyState from '../../components/common/EmptyState';
import Pagination from '../../components/common/Pagination';
import { SkillList } from '../../components/common/SkillTags';
import { applicationApi } from '../../api/applicationApi';
import { recruiterApi } from '../../api/recruiterApi';
import { studentApi } from '../../api/studentApi';
import { interviewApi } from '../../api/interviewApi';
import { extractErrorMessage } from '../../api/axiosClient';
import { useToast } from '../../context/ToastContext';
import { APPLICATION_STATUSES, INTERVIEW_MODES } from '../../utils/constants';
import { formatDate, formatLabel } from '../../utils/formatters';

export default function JobApplicantsPage() {
  const { jobId } = useParams();
  const toast = useToast();

  const [data, setData] = useState({ content: [], page: 0, totalPages: 0, totalElements: 0 });
  const [loading, setLoading] = useState(true);
  const [search, setSearch] = useState('');
  const [statusFilter, setStatusFilter] = useState('');
  const [page, setPage] = useState(0);

  const [selectedApp, setSelectedApp] = useState(null);
  const [statusForm, setStatusForm] = useState({ status: 'UNDER_REVIEW', recruiterNotes: '' });
  const [interviewApp, setInterviewApp] = useState(null);
  const [interviewForm, setInterviewForm] = useState({
    title: 'Technical Round 1',
    scheduledAt: '',
    durationMinutes: 45,
    mode: 'ONLINE',
    meetingLink: '',
    location: '',
    instructions: '',
  });
  const [submitting, setSubmitting] = useState(false);

  const load = useCallback(async (overridePage = page) => {
    setLoading(true);
    try {
      const params = {
        page: overridePage,
        size: 10,
        ...(search.trim() && { search: search.trim() }),
        ...(statusFilter && { status: statusFilter }),
      };
      const res = jobId
        ? await applicationApi.getForJob(jobId, params)
        : await recruiterApi.getAllApplicants(params);
      setData(res);
    } catch (err) {
      toast.error(extractErrorMessage(err, 'Failed to load applicants.'));
    } finally {
      setLoading(false);
    }
  }, [jobId, search, statusFilter, page]);

  useEffect(() => {
    load();
  }, [jobId, statusFilter, page]);

  const openStatusModal = (app) => {
    setSelectedApp(app);
    setStatusForm({ status: app.status, recruiterNotes: app.recruiterNotes || '' });
  };

  const handleUpdateStatus = async (e) => {
    e.preventDefault();
    setSubmitting(true);
    try {
      await applicationApi.updateStatus(selectedApp.id, statusForm);
      toast.success('Candidate status updated and notified.');
      setSelectedApp(null);
      load();
    } catch (err) {
      toast.error(extractErrorMessage(err, 'Failed to update status.'));
    } finally {
      setSubmitting(false);
    }
  };

  const handleScheduleInterview = async (e) => {
    e.preventDefault();
    setSubmitting(true);
    try {
      await interviewApi.schedule({
        applicationId: interviewApp.id,
        title: interviewForm.title,
        scheduledAt: interviewForm.scheduledAt,
        durationMinutes: Number(interviewForm.durationMinutes),
        mode: interviewForm.mode,
        meetingLink: interviewForm.meetingLink || undefined,
        location: interviewForm.location || undefined,
        instructions: interviewForm.instructions || undefined,
      });
      toast.success('Interview scheduled! Candidate has been notified.');
      setInterviewApp(null);
      load();
    } catch (err) {
      toast.error(extractErrorMessage(err, 'Could not schedule interview.'));
    } finally {
      setSubmitting(false);
    }
  };

  return (
    <DashboardLayout
      title={jobId ? 'Job Applicants' : 'All Applicants'}
      subtitle="Review student profiles, download resumes, update status, and schedule interviews."
      actions={
        jobId && (
          <Link to="/recruiter/jobs" className="inline-flex items-center gap-1.5 text-sm font-medium text-slate-600 hover:text-navy-900">
            <ArrowLeft className="w-4 h-4" /> Back to Jobs
          </Link>
        )
      }
    >
      <Card>
        <form
          onSubmit={(e) => { e.preventDefault(); setPage(0); load(0); }}
          className="flex flex-col sm:flex-row gap-3 mb-5"
        >
          <div className="relative flex-1">
            <Search className="w-4 h-4 text-slate-400 absolute left-3 top-1/2 -translate-y-1/2" />
            <input
              type="text"
              placeholder="Search candidate name, email, role, or branch..."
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
          <Button type="submit">Search</Button>
        </form>

        {loading ? (
          <LoadingSpinner label="Loading candidates..." />
        ) : data.content?.length === 0 ? (
          <EmptyState icon={Users} title="No applicants found" description="Try changing your search or status filter." />
        ) : (
          <>
            <div className="overflow-x-auto">
              <table className="w-full text-sm">
                <thead>
                  <tr className="text-left text-xs font-semibold text-slate-500 border-b border-slate-200">
                    <th className="pb-3 pr-4">Candidate</th>
                    {!jobId && <th className="pb-3 pr-4">Role</th>}
                    <th className="pb-3 pr-4">Academics</th>
                    <th className="pb-3 pr-4">Applied</th>
                    <th className="pb-3 pr-4">Status</th>
                    <th className="pb-3 text-right">Actions</th>
                  </tr>
                </thead>
                <tbody className="divide-y divide-slate-100">
                  {data.content.map((a) => (
                    <tr key={a.id} className="hover:bg-slate-50/70">
                      <td className="py-3.5 pr-4">
                        <p className="font-semibold text-navy-900">{a.studentName}</p>
                        <p className="text-xs text-slate-500">{a.studentEmail}</p>
                        <div className="mt-1.5">
                          <SkillList skills={Array.from(a.studentSkills || [])} limit={3} />
                        </div>
                      </td>
                      {!jobId && <td className="py-3.5 pr-4 text-slate-700 font-medium">{a.jobTitle}</td>}
                      <td className="py-3.5 pr-4 text-xs text-slate-600">
                        <p className="font-semibold text-navy-900">CGPA: {a.studentCgpa ?? '—'}</p>
                        <p>{a.studentBranch || a.studentDegree || '—'}</p>
                        {a.graduationYear && <p className="text-slate-400">Batch {a.graduationYear}</p>}
                      </td>
                      <td className="py-3.5 pr-4 text-slate-500 text-xs">{formatDate(a.appliedAt)}</td>
                      <td className="py-3.5 pr-4"><Badge status={a.status} /></td>
                      <td className="py-3.5 text-right">
                        <div className="inline-flex items-center gap-1.5">
                          {a.resumeId && (
                            <Button
                              variant="secondary"
                              size="sm"
                              title="Download Resume PDF"
                              onClick={() => studentApi.downloadResume(a.resumeId, a.resumeFilename || 'resume.pdf')}
                            >
                              <Download className="w-3.5 h-3.5" /> Resume
                            </Button>
                          )}
                          <Button variant="secondary" size="sm" onClick={() => openStatusModal(a)}>
                            <Eye className="w-3.5 h-3.5" /> Review
                          </Button>
                          <Button
                            variant="accent"
                            size="sm"
                            onClick={() => {
                              setInterviewApp(a);
                              setInterviewForm({
                                title: `Technical Interview - ${a.jobTitle}`,
                                scheduledAt: '',
                                durationMinutes: 45,
                                mode: 'ONLINE',
                                meetingLink: '',
                                location: '',
                                instructions: '',
                              });
                            }}
                          >
                            <Calendar className="w-3.5 h-3.5" /> Interview
                          </Button>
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

      {/* Review & Status Modal */}
      <Modal
        open={Boolean(selectedApp)}
        onClose={() => setSelectedApp(null)}
        title={`Review Candidate: ${selectedApp?.studentName || ''}`}
        subtitle={selectedApp?.jobTitle}
      >
        {selectedApp && (
          <form onSubmit={handleUpdateStatus} className="space-y-4">
            <div className="rounded-lg bg-slate-50 border border-slate-200 p-3.5 text-xs space-y-1.5">
              <p><span className="font-semibold text-navy-900">Email:</span> {selectedApp.studentEmail}</p>
              <p><span className="font-semibold text-navy-900">Phone:</span> {selectedApp.studentPhone || '—'}</p>
              <p><span className="font-semibold text-navy-900">College:</span> {selectedApp.studentCollege || '—'} • {selectedApp.studentDegree || ''} {selectedApp.studentBranch || ''}</p>
              <p><span className="font-semibold text-navy-900">CGPA:</span> {selectedApp.studentCgpa ?? '—'}</p>
              {selectedApp.coverLetter && (
                <p className="pt-2 border-t border-slate-200 text-slate-700">
                  <span className="font-semibold text-navy-900">Cover Letter:</span> {selectedApp.coverLetter}
                </p>
              )}
            </div>
            <InputField
              as="select"
              label="Application Status"
              required
              value={statusForm.status}
              onChange={(e) => setStatusForm({ ...statusForm, status: e.target.value })}
            >
              {APPLICATION_STATUSES.map((s) => (
                <option key={s} value={s}>{formatLabel(s)}</option>
              ))}
            </InputField>
            <InputField
              as="textarea"
              label="Recruiter Notes (visible to candidate)"
              placeholder="Feedback or next-step instructions..."
              value={statusForm.recruiterNotes}
              onChange={(e) => setStatusForm({ ...statusForm, recruiterNotes: e.target.value })}
            />
            <div className="flex justify-end gap-2.5 pt-2">
              <Button variant="secondary" onClick={() => setSelectedApp(null)}>Cancel</Button>
              <Button type="submit" loading={submitting}>Update Status</Button>
            </div>
          </form>
        )}
      </Modal>

      {/* Schedule Interview Modal */}
      <Modal
        open={Boolean(interviewApp)}
        onClose={() => setInterviewApp(null)}
        title={`Schedule Interview: ${interviewApp?.studentName || ''}`}
        subtitle={interviewApp?.jobTitle}
      >
        <form onSubmit={handleScheduleInterview} className="space-y-4">
          <InputField
            label="Interview Title"
            required
            value={interviewForm.title}
            onChange={(e) => setInterviewForm({ ...interviewForm, title: e.target.value })}
          />
          <div className="grid sm:grid-cols-2 gap-4">
            <InputField
              label="Date & Time"
              type="datetime-local"
              required
              value={interviewForm.scheduledAt}
              onChange={(e) => setInterviewForm({ ...interviewForm, scheduledAt: e.target.value })}
            />
            <InputField
              label="Duration (minutes)"
              type="number"
              min={15}
              max={240}
              required
              value={interviewForm.durationMinutes}
              onChange={(e) => setInterviewForm({ ...interviewForm, durationMinutes: e.target.value })}
            />
          </div>
          <InputField
            as="select"
            label="Mode"
            value={interviewForm.mode}
            onChange={(e) => setInterviewForm({ ...interviewForm, mode: e.target.value })}
          >
            {INTERVIEW_MODES.map((m) => (
              <option key={m.value} value={m.value}>{m.label}</option>
            ))}
          </InputField>
          {interviewForm.mode === 'ONLINE' ? (
            <InputField
              label="Meeting Link"
              type="url"
              required
              placeholder="https://meet.google.com/..."
              value={interviewForm.meetingLink}
              onChange={(e) => setInterviewForm({ ...interviewForm, meetingLink: e.target.value })}
            />
          ) : (
            <InputField
              label="Location / Phone Details"
              placeholder="Office room or phone instructions"
              value={interviewForm.location}
              onChange={(e) => setInterviewForm({ ...interviewForm, location: e.target.value })}
            />
          )}
          <InputField
            as="textarea"
            label="Instructions"
            placeholder="What should the candidate prepare?"
            value={interviewForm.instructions}
            onChange={(e) => setInterviewForm({ ...interviewForm, instructions: e.target.value })}
          />
          <div className="flex justify-end gap-2.5 pt-2">
            <Button variant="secondary" onClick={() => setInterviewApp(null)}>Cancel</Button>
            <Button type="submit" variant="accent" loading={submitting}>Schedule Interview</Button>
          </div>
        </form>
      </Modal>
    </DashboardLayout>
  );
}
