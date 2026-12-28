import React, { useEffect, useRef, useState } from 'react';
import { Upload, FileText, Download, Trash2, CheckCircle2, Save } from 'lucide-react';
import DashboardLayout from '../../components/layout/DashboardLayout';
import Card from '../../components/common/Card';
import Button from '../../components/common/Button';
import InputField from '../../components/common/InputField';
import LoadingSpinner from '../../components/common/LoadingSpinner';
import ConfirmDialog from '../../components/common/ConfirmDialog';
import { SkillEditor } from '../../components/common/SkillTags';
import { studentApi } from '../../api/studentApi';
import { extractErrorMessage } from '../../api/axiosClient';
import { useAuth } from '../../context/AuthContext';
import { useToast } from '../../context/ToastContext';
import { formatDate, formatFileSize } from '../../utils/formatters';

export default function StudentProfilePage() {
  const toast = useToast();
  const { refreshUser } = useAuth();
  const fileInputRef = useRef(null);

  const [profile, setProfile] = useState(null);
  const [form, setForm] = useState({
    fullName: '',
    phone: '',
    rollNumber: '',
    college: '',
    degree: '',
    branch: '',
    graduationYear: '',
    cgpa: '',
    location: '',
    bio: '',
    linkedinUrl: '',
    githubUrl: '',
    portfolioUrl: '',
    skills: [],
  });
  const [loading, setLoading] = useState(true);
  const [saving, setSaving] = useState(false);
  const [uploading, setUploading] = useState(false);
  const [deleteTarget, setDeleteTarget] = useState(null);

  const hydrate = (data) => {
    setProfile(data);
    setForm({
      fullName: data.fullName || '',
      phone: data.phone || '',
      rollNumber: data.rollNumber || '',
      college: data.college || '',
      degree: data.degree || '',
      branch: data.branch || '',
      graduationYear: data.graduationYear ?? '',
      cgpa: data.cgpa ?? '',
      location: data.location || '',
      bio: data.bio || '',
      linkedinUrl: data.linkedinUrl || '',
      githubUrl: data.githubUrl || '',
      portfolioUrl: data.portfolioUrl || '',
      skills: Array.from(data.skills || []),
    });
  };

  useEffect(() => {
    studentApi
      .getProfile()
      .then(hydrate)
      .catch((err) => toast.error(extractErrorMessage(err, 'Failed to load profile.')))
      .finally(() => setLoading(false));
  }, []);

  const handleSave = async (e) => {
    e.preventDefault();
    setSaving(true);
    try {
      const payload = {
        ...form,
        graduationYear: form.graduationYear ? Number(form.graduationYear) : null,
        cgpa: form.cgpa !== '' ? Number(form.cgpa) : null,
      };
      const updated = await studentApi.updateProfile(payload);
      hydrate(updated);
      await refreshUser();
      toast.success('Profile updated successfully!');
    } catch (err) {
      toast.error(extractErrorMessage(err, 'Failed to update profile.'));
    } finally {
      setSaving(false);
    }
  };

  const handleResumeUpload = async (e) => {
    const file = e.target.files?.[0];
    if (!file) return;
    if (!file.name.toLowerCase().endsWith('.pdf')) {
      toast.error('Please upload a PDF file (.pdf).');
      return;
    }
    setUploading(true);
    try {
      await studentApi.uploadResume(file);
      const updated = await studentApi.getProfile();
      hydrate(updated);
      toast.success('Resume uploaded and set as default!');
    } catch (err) {
      toast.error(extractErrorMessage(err, 'Resume upload failed.'));
    } finally {
      setUploading(false);
      if (fileInputRef.current) fileInputRef.current.value = '';
    }
  };

  const handleSetActive = async (resumeId) => {
    try {
      await studentApi.setActiveResume(resumeId);
      const updated = await studentApi.getProfile();
      hydrate(updated);
      toast.success('Default resume updated.');
    } catch (err) {
      toast.error(extractErrorMessage(err, 'Could not update default resume.'));
    }
  };

  const handleDeleteResume = async () => {
    if (!deleteTarget) return;
    try {
      await studentApi.deleteResume(deleteTarget.id);
      const updated = await studentApi.getProfile();
      hydrate(updated);
      toast.success('Resume deleted.');
    } catch (err) {
      toast.error(extractErrorMessage(err, 'Failed to delete resume.'));
    } finally {
      setDeleteTarget(null);
    }
  };

  if (loading) {
    return (
      <DashboardLayout title="Profile & Resume">
        <LoadingSpinner label="Loading your profile..." />
      </DashboardLayout>
    );
  }

  return (
    <DashboardLayout
      title="Profile & Resume"
      subtitle={`Profile completion: ${profile?.profileCompletion || 0}% — Keep your details current for recruiters.`}
    >
      <div className="grid lg:grid-cols-3 gap-6">
        <form onSubmit={handleSave} className="lg:col-span-2 space-y-6">
          <Card>
            <h2 className="text-base font-bold text-navy-900 mb-4">Personal Information</h2>
            <div className="grid sm:grid-cols-2 gap-4">
              <InputField
                label="Full Name"
                required
                value={form.fullName}
                onChange={(e) => setForm({ ...form, fullName: e.target.value })}
              />
              <InputField label="Email" value={profile?.email || ''} disabled />
              <InputField
                label="Phone Number"
                placeholder="+91 9876543210"
                value={form.phone}
                onChange={(e) => setForm({ ...form, phone: e.target.value })}
              />
              <InputField
                label="Current Location"
                placeholder="Bengaluru, India"
                value={form.location}
                onChange={(e) => setForm({ ...form, location: e.target.value })}
              />
            </div>
            <InputField
              as="textarea"
              label="Professional Bio"
              className="mt-4"
              placeholder="Summarize your technical interests, achievements, and career goals..."
              value={form.bio}
              onChange={(e) => setForm({ ...form, bio: e.target.value })}
            />
          </Card>

          <Card>
            <h2 className="text-base font-bold text-navy-900 mb-4">Academic Details</h2>
            <div className="grid sm:grid-cols-2 gap-4">
              <InputField
                label="Roll Number / Student ID"
                value={form.rollNumber}
                onChange={(e) => setForm({ ...form, rollNumber: e.target.value })}
              />
              <InputField
                label="College / University"
                value={form.college}
                onChange={(e) => setForm({ ...form, college: e.target.value })}
              />
              <InputField
                label="Degree"
                placeholder="B.Tech / M.Tech / MCA"
                value={form.degree}
                onChange={(e) => setForm({ ...form, degree: e.target.value })}
              />
              <InputField
                label="Branch / Major"
                placeholder="Computer Science"
                value={form.branch}
                onChange={(e) => setForm({ ...form, branch: e.target.value })}
              />
              <InputField
                label="Graduation Year"
                type="number"
                min={2000}
                max={2040}
                placeholder="2027"
                value={form.graduationYear}
                onChange={(e) => setForm({ ...form, graduationYear: e.target.value })}
              />
              <InputField
                label="CGPA (out of 10)"
                type="number"
                step="0.01"
                min={0}
                max={10}
                placeholder="8.50"
                value={form.cgpa}
                onChange={(e) => setForm({ ...form, cgpa: e.target.value })}
              />
            </div>
          </Card>

          <Card>
            <h2 className="text-base font-bold text-navy-900 mb-4">Skills &amp; Links</h2>
            <SkillEditor
              skills={form.skills}
              onChange={(skills) => setForm({ ...form, skills })}
            />
            <div className="grid sm:grid-cols-3 gap-4 mt-5">
              <InputField
                label="LinkedIn URL"
                placeholder="https://linkedin.com/in/..."
                value={form.linkedinUrl}
                onChange={(e) => setForm({ ...form, linkedinUrl: e.target.value })}
              />
              <InputField
                label="GitHub URL"
                placeholder="https://github.com/..."
                value={form.githubUrl}
                onChange={(e) => setForm({ ...form, githubUrl: e.target.value })}
              />
              <InputField
                label="Portfolio URL"
                placeholder="https://..."
                value={form.portfolioUrl}
                onChange={(e) => setForm({ ...form, portfolioUrl: e.target.value })}
              />
            </div>
          </Card>

          <div className="flex justify-end">
            <Button type="submit" loading={saving} size="lg">
              <Save className="w-4 h-4" /> Save Profile Changes
            </Button>
          </div>
        </form>

        {/* Resumes column */}
        <div className="space-y-6">
          <Card>
            <h2 className="text-base font-bold text-navy-900 mb-2">Profile Completion</h2>
            <div className="w-full h-2.5 bg-slate-100 rounded-full overflow-hidden mt-3">
              <div
                className="h-full bg-blue-600 rounded-full transition-all duration-300"
                style={{ width: `${profile?.profileCompletion || 0}%` }}
              />
            </div>
            <p className="text-xs text-slate-600 mt-2 font-medium">
              {profile?.profileCompletion || 0}% complete
            </p>
          </Card>

          <Card>
            <h2 className="text-base font-bold text-navy-900 mb-1">Resume Manager (PDF)</h2>
            <p className="text-xs text-slate-500 mb-4">Max size 5 MB. Only valid PDF files are accepted.</p>

            <input
              ref={fileInputRef}
              type="file"
              accept="application/pdf,.pdf"
              onChange={handleResumeUpload}
              className="hidden"
            />
            <Button
              variant="accent"
              loading={uploading}
              onClick={() => fileInputRef.current?.click()}
              className="w-full"
            >
              <Upload className="w-4 h-4" /> Upload New Resume (PDF)
            </Button>

            <div className="mt-5 space-y-3">
              {profile?.resumes?.length === 0 ? (
                <p className="text-xs text-slate-500 text-center py-6 border border-dashed border-slate-200 rounded-lg">
                  No resumes uploaded yet.
                </p>
              ) : (
                profile.resumes.map((r) => (
                  <div
                    key={r.id}
                    className={`rounded-lg border p-3 ${
                      r.active ? 'border-blue-300 bg-blue-50/40' : 'border-slate-200 bg-white'
                    }`}
                  >
                    <div className="flex items-start gap-2.5">
                      <FileText className="w-5 h-5 text-navy-800 shrink-0 mt-0.5" />
                      <div className="min-w-0 flex-1">
                        <p className="text-xs font-semibold text-navy-900 truncate" title={r.originalFilename}>
                          {r.originalFilename}
                        </p>
                        <p className="text-[11px] text-slate-500 mt-0.5">
                          {formatFileSize(r.fileSize)} • {formatDate(r.uploadedAt)}
                        </p>
                      </div>
                    </div>
                    <div className="flex items-center justify-between gap-2 mt-3 pt-2 border-t border-slate-100">
                      {r.active ? (
                        <span className="inline-flex items-center gap-1 text-[11px] font-semibold text-emerald-700">
                          <CheckCircle2 className="w-3.5 h-3.5" /> Default
                        </span>
                      ) : (
                        <button
                          type="button"
                          onClick={() => handleSetActive(r.id)}
                          className="text-[11px] font-semibold text-blue-600 hover:underline cursor-pointer"
                        >
                          Set as default
                        </button>
                      )}
                      <div className="flex items-center gap-2">
                        <button
                          type="button"
                          onClick={() => studentApi.downloadResume(r.id, r.originalFilename)}
                          className="p-1 text-slate-500 hover:text-navy-900 cursor-pointer"
                          title="Download PDF"
                        >
                          <Download className="w-4 h-4" />
                        </button>
                        <button
                          type="button"
                          onClick={() => setDeleteTarget(r)}
                          className="p-1 text-slate-500 hover:text-rose-600 cursor-pointer"
                          title="Delete resume"
                        >
                          <Trash2 className="w-4 h-4" />
                        </button>
                      </div>
                    </div>
                  </div>
                ))
              )}
            </div>
          </Card>
        </div>
      </div>

      <ConfirmDialog
        open={Boolean(deleteTarget)}
        onClose={() => setDeleteTarget(null)}
        onConfirm={handleDeleteResume}
        title="Delete Resume"
        message={`Are you sure you want to delete "${deleteTarget?.originalFilename}"?`}
        confirmText="Delete"
      />
    </DashboardLayout>
  );
}
