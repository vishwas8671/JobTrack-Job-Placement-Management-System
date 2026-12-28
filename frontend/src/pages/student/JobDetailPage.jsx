import React, { useEffect, useState } from 'react';
import { useNavigate, useParams, Link } from 'react-router-dom';
import {
  ArrowLeft,
  Building2,
  MapPin,
  Briefcase,
  Calendar,
  Users,
  CheckCircle2,
  Flag,
  Globe,
  FileText,
} from 'lucide-react';
import DashboardLayout from '../../components/layout/DashboardLayout';
import Card from '../../components/common/Card';
import Button from '../../components/common/Button';
import Modal from '../../components/common/Modal';
import InputField from '../../components/common/InputField';
import LoadingSpinner from '../../components/common/LoadingSpinner';
import { SkillList } from '../../components/common/SkillTags';
import { jobApi } from '../../api/jobApi';
import { studentApi } from '../../api/studentApi';
import { applicationApi } from '../../api/applicationApi';
import { extractErrorMessage } from '../../api/axiosClient';
import { useToast } from '../../context/ToastContext';
import { formatDate, formatLabel } from '../../utils/formatters';

export default function JobDetailPage() {
  const { id } = useParams();
  const navigate = useNavigate();
  const toast = useToast();

  const [job, setJob] = useState(null);
  const [resumes, setResumes] = useState([]);
  const [loading, setLoading] = useState(true);
  const [applyOpen, setApplyOpen] = useState(false);
  const [reportOpen, setReportOpen] = useState(false);
  const [applyForm, setApplyForm] = useState({ resumeId: '', coverLetter: '' });
  const [reportForm, setReportForm] = useState({ reason: 'Misleading job details', details: '' });
  const [submitting, setSubmitting] = useState(false);

  const load = async () => {
    setLoading(true);
    try {
      const [jobData, resumeList] = await Promise.all([jobApi.getById(id), studentApi.listResumes()]);
      setJob(jobData);
      setResumes(resumeList || []);
      const active = (resumeList || []).find((r) => r.active) || resumeList?.[0];
      if (active) setApplyForm((f) => ({ ...f, resumeId: String(active.id) }));
    } catch (err) {
      toast.error(extractErrorMessage(err, 'Job not found.'));
      navigate('/student/jobs');
    } finally {
      setLoading(false);
    }
  };

  useEffect(() => {
    load();
  }, [id]);

  const handleApply = async (e) => {
    e.preventDefault();
    setSubmitting(true);
    try {
      await applicationApi.apply(id, {
        resumeId: applyForm.resumeId ? Number(applyForm.resumeId) : undefined,
        coverLetter: applyForm.coverLetter.trim() || undefined,
      });
      toast.success('Application submitted successfully!');
      setApplyOpen(false);
      setJob((prev) => ({ ...prev, alreadyApplied: true, applicantCount: (prev.applicantCount || 0) + 1 }));
    } catch (err) {
      toast.error(extractErrorMessage(err, 'Could not submit application.'));
    } finally {
      setSubmitting(false);
    }
  };

  const handleReport = async (e) => {
    e.preventDefault();
    setSubmitting(true);
    try {
      await jobApi.report(id, reportForm);
      toast.success('Report submitted for admin review.');
      setReportOpen(false);
      setReportForm({ reason: 'Misleading job details', details: '' });
    } catch (err) {
      toast.error(extractErrorMessage(err, 'Failed to submit report.'));
    } finally {
      setSubmitting(false);
    }
  };

  if (loading || !job) {
    return (
      <DashboardLayout title="Job Details">
        <LoadingSpinner label="Loading job details..." />
      </DashboardLayout>
    );
  }

  const canApply = !job.alreadyApplied && !job.deadlinePassed && job.status === 'ACTIVE';

  return (
    <DashboardLayout
      title={job.title}
      subtitle={job.companyName}
      actions={
        <Link
          to="/student/jobs"
          className="inline-flex items-center gap-1.5 text-sm font-medium text-slate-600 hover:text-navy-900"
        >
          <ArrowLeft className="w-4 h-4" /> Back to Jobs
        </Link>
      }
    >
      <div className="grid lg:grid-cols-3 gap-6">
        <div className="lg:col-span-2 space-y-6">
          <Card>
            <div className="flex flex-wrap items-start justify-between gap-4 pb-5 border-b border-slate-100">
              <div>
                <p className="text-sm font-semibold text-blue-600 flex items-center gap-1.5">
                  <Building2 className="w-4 h-4" /> {job.companyName}
                </p>
                <h2 className="text-2xl font-bold text-navy-900 mt-1">{job.title}</h2>
                <div className="flex flex-wrap gap-x-4 gap-y-2 text-xs text-slate-600 mt-3">
                  <span className="flex items-center gap-1"><MapPin className="w-3.5 h-3.5 text-slate-400" /> {job.location}</span>
                  <span className="flex items-center gap-1"><Briefcase className="w-3.5 h-3.5 text-slate-400" /> {formatLabel(job.employmentType)} • {formatLabel(job.workMode)}</span>
                  <span className="flex items-center gap-1"><Users className="w-3.5 h-3.5 text-slate-400" /> {job.openings} Opening(s)</span>
                  <span className="flex items-center gap-1"><Calendar className="w-3.5 h-3.5 text-slate-400" /> Apply by {formatDate(job.applicationDeadline)}</span>
                </div>
              </div>
              <div className="text-right">
                <p className="text-xs font-medium text-slate-500">Compensation</p>
                <p className="text-lg font-bold text-navy-900">{job.salaryCtc || 'Disclosed at Drive'}</p>
              </div>
            </div>

            <div className="mt-5">
              <h3 className="text-sm font-bold text-navy-900 mb-2">Role Description</h3>
              <p className="text-sm text-slate-700 leading-relaxed whitespace-pre-line">{job.description}</p>
            </div>

            {job.eligibilityCriteria && (
              <div className="mt-6">
                <h3 className="text-sm font-bold text-navy-900 mb-2">Eligibility Criteria</h3>
                <p className="text-sm text-slate-700 leading-relaxed whitespace-pre-line">{job.eligibilityCriteria}</p>
              </div>
            )}

            <div className="mt-6">
              <h3 className="text-sm font-bold text-navy-900 mb-2">Required Skills</h3>
              <SkillList skills={Array.from(job.requiredSkills || [])} limit={20} />
            </div>
          </Card>
        </div>

        <div className="space-y-5">
          <Card>
            <h3 className="text-sm font-bold text-navy-900 mb-3">Application Action</h3>
            {job.alreadyApplied ? (
              <div className="rounded-lg bg-emerald-50 border border-emerald-200 p-4 text-center">
                <CheckCircle2 className="w-8 h-8 text-emerald-600 mx-auto mb-2" />
                <p className="text-sm font-semibold text-emerald-800">Already Applied</p>
                <p className="text-xs text-emerald-700 mt-1">Track your status in My Applications.</p>
                <Link
                  to="/student/applications"
                  className="inline-block mt-3 text-xs font-semibold text-emerald-800 underline"
                >
                  Go to My Applications
                </Link>
              </div>
            ) : job.deadlinePassed ? (
              <div className="rounded-lg bg-rose-50 border border-rose-200 p-4 text-sm text-rose-700 font-medium text-center">
                The application deadline has passed.
              </div>
            ) : (
              <>
                <div className="text-xs text-slate-600 space-y-1.5 mb-4">
                  <p>Minimum CGPA: <span className="font-semibold text-navy-900">{job.minCgpa ?? 'No cutoff'}</span></p>
                  <p>Applicants so far: <span className="font-semibold text-navy-900">{job.applicantCount}</span></p>
                  <p>Resumes uploaded: <span className="font-semibold text-navy-900">{resumes.length}</span></p>
                </div>
                {resumes.length === 0 ? (
                  <div className="space-y-3">
                    <p className="text-xs text-amber-800 bg-amber-50 border border-amber-200 rounded-lg p-3">
                      Please upload a PDF resume before applying to this position.
                    </p>
                    <Link
                      to="/student/profile"
                      className="w-full inline-flex items-center justify-center gap-2 px-4 py-2.5 rounded-lg bg-navy-900 text-white text-sm font-semibold hover:bg-navy-800"
                    >
                      <FileText className="w-4 h-4" /> Upload Resume
                    </Link>
                  </div>
                ) : (
                  <Button onClick={() => setApplyOpen(true)} disabled={!canApply} className="w-full" size="lg">
                    Apply for This Role
                  </Button>
                )}
              </>
            )}

            <button
              type="button"
              onClick={() => setReportOpen(true)}
              className="mt-4 w-full inline-flex items-center justify-center gap-1.5 text-xs font-medium text-slate-500 hover:text-rose-600 cursor-pointer"
            >
              <Flag className="w-3.5 h-3.5" /> Report inappropriate listing
            </button>
          </Card>

          <Card>
            <h3 className="text-sm font-bold text-navy-900 mb-2">About {job.companyName}</h3>
            <p className="text-xs text-slate-600">{job.companyIndustry || 'Industry not specified'}</p>
            {job.companyHeadquarters && <p className="text-xs text-slate-500 mt-1">HQ: {job.companyHeadquarters}</p>}
            {job.companyWebsite && (
              <a
                href={job.companyWebsite}
                target="_blank"
                rel="noreferrer"
                className="inline-flex items-center gap-1.5 text-xs font-semibold text-blue-600 hover:text-blue-700 mt-3"
              >
                <Globe className="w-3.5 h-3.5" /> Visit Company Website
              </a>
            )}
          </Card>
        </div>
      </div>

      {/* Apply Modal */}
      <Modal
        open={applyOpen}
        onClose={() => setApplyOpen(false)}
        title={`Apply for ${job.title}`}
        subtitle={job.companyName}
      >
        <form onSubmit={handleApply} className="space-y-4">
          <InputField
            as="select"
            label="Select Resume (PDF)"
            required
            value={applyForm.resumeId}
            onChange={(e) => setApplyForm({ ...applyForm, resumeId: e.target.value })}
          >
            {resumes.map((r) => (
              <option key={r.id} value={r.id}>
                {r.originalFilename} {r.active ? '(Default)' : ''}
              </option>
            ))}
          </InputField>
          <InputField
            as="textarea"
            label="Cover Letter / Note (Optional)"
            placeholder="Briefly highlight why you are a great fit for this role..."
            value={applyForm.coverLetter}
            onChange={(e) => setApplyForm({ ...applyForm, coverLetter: e.target.value })}
          />
          <div className="flex justify-end gap-2.5 pt-2">
            <Button variant="secondary" onClick={() => setApplyOpen(false)}>Cancel</Button>
            <Button type="submit" loading={submitting}>Submit Application</Button>
          </div>
        </form>
      </Modal>

      {/* Report Modal */}
      <Modal
        open={reportOpen}
        onClose={() => setReportOpen(false)}
        title="Report Job Listing"
        subtitle="Help administrators keep JobTrack safe and accurate."
      >
        <form onSubmit={handleReport} className="space-y-4">
          <InputField
            as="select"
            label="Reason"
            required
            value={reportForm.reason}
            onChange={(e) => setReportForm({ ...reportForm, reason: e.target.value })}
          >
            <option value="Misleading job details">Misleading job details</option>
            <option value="Suspected spam or scam">Suspected spam or scam</option>
            <option value="Compensation details unclear">Compensation details unclear</option>
            <option value="Inappropriate content">Inappropriate content</option>
            <option value="Duplicate listing">Duplicate listing</option>
          </InputField>
          <InputField
            as="textarea"
            label="Additional Details"
            placeholder="Describe the issue..."
            value={reportForm.details}
            onChange={(e) => setReportForm({ ...reportForm, details: e.target.value })}
          />
          <div className="flex justify-end gap-2.5 pt-2">
            <Button variant="secondary" onClick={() => setReportOpen(false)}>Cancel</Button>
            <Button type="submit" variant="danger" loading={submitting}>Submit Report</Button>
          </div>
        </form>
      </Modal>
    </DashboardLayout>
  );
}
