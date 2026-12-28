import React, { useEffect, useState } from 'react';
import Modal from '../../components/common/Modal';
import InputField from '../../components/common/InputField';
import Button from '../../components/common/Button';
import { SkillEditor } from '../../components/common/SkillTags';
import { EMPLOYMENT_TYPES, WORK_MODES } from '../../utils/constants';
import { jobApi } from '../../api/jobApi';
import { extractErrorMessage } from '../../api/axiosClient';
import { useToast } from '../../context/ToastContext';

const INITIAL = {
  title: '',
  description: '',
  location: '',
  employmentType: 'FULL_TIME',
  workMode: 'HYBRID',
  salaryCtc: '',
  minSalaryLpa: '',
  maxSalaryLpa: '',
  eligibilityCriteria: '',
  minCgpa: '',
  openings: 1,
  applicationDeadline: '',
  status: 'ACTIVE',
  requiredSkills: [],
};

export default function JobFormModal({ open, onClose, job, onSaved }) {
  const toast = useToast();
  const [form, setForm] = useState(INITIAL);
  const [saving, setSaving] = useState(false);

  useEffect(() => {
    if (job) {
      setForm({
        title: job.title || '',
        description: job.description || '',
        location: job.location || '',
        employmentType: job.employmentType || 'FULL_TIME',
        workMode: job.workMode || 'HYBRID',
        salaryCtc: job.salaryCtc || '',
        minSalaryLpa: job.minSalaryLpa ?? '',
        maxSalaryLpa: job.maxSalaryLpa ?? '',
        eligibilityCriteria: job.eligibilityCriteria || '',
        minCgpa: job.minCgpa ?? '',
        openings: job.openings ?? 1,
        applicationDeadline: job.applicationDeadline || '',
        status: job.status || 'ACTIVE',
        requiredSkills: Array.from(job.requiredSkills || []),
      });
    } else {
      setForm(INITIAL);
    }
  }, [job, open]);

  const handleSubmit = async (e) => {
    e.preventDefault();
    setSaving(true);
    try {
      const payload = {
        ...form,
        minSalaryLpa: form.minSalaryLpa !== '' ? Number(form.minSalaryLpa) : null,
        maxSalaryLpa: form.maxSalaryLpa !== '' ? Number(form.maxSalaryLpa) : null,
        minCgpa: form.minCgpa !== '' ? Number(form.minCgpa) : null,
        openings: Number(form.openings || 1),
      };
      if (job) {
        await jobApi.update(job.id, payload);
        toast.success('Job posting updated.');
      } else {
        await jobApi.create(payload);
        toast.success('New job posted successfully!');
      }
      onSaved?.();
      onClose();
    } catch (err) {
      toast.error(extractErrorMessage(err, 'Failed to save job posting.'));
    } finally {
      setSaving(false);
    }
  };

  return (
    <Modal
      open={open}
      onClose={onClose}
      title={job ? 'Edit Job Posting' : 'Publish New Job'}
      subtitle="Specify role requirements, compensation, eligibility, and application deadline."
      maxWidth="max-w-2xl"
    >
      <form onSubmit={handleSubmit} className="space-y-4">
        <InputField
          label="Job Title"
          required
          placeholder="Software Development Engineer - Backend"
          value={form.title}
          onChange={(e) => setForm({ ...form, title: e.target.value })}
        />

        <InputField
          as="textarea"
          label="Job Description"
          required
          minLength={20}
          placeholder="Outline responsibilities, tech stack, and growth opportunities..."
          value={form.description}
          onChange={(e) => setForm({ ...form, description: e.target.value })}
        />

        <div className="grid sm:grid-cols-3 gap-4">
          <InputField
            label="Location"
            required
            placeholder="Bengaluru / Remote"
            value={form.location}
            onChange={(e) => setForm({ ...form, location: e.target.value })}
          />
          <InputField
            as="select"
            label="Employment Type"
            value={form.employmentType}
            onChange={(e) => setForm({ ...form, employmentType: e.target.value })}
          >
            {EMPLOYMENT_TYPES.map((t) => (
              <option key={t.value} value={t.value}>{t.label}</option>
            ))}
          </InputField>
          <InputField
            as="select"
            label="Work Mode"
            value={form.workMode}
            onChange={(e) => setForm({ ...form, workMode: e.target.value })}
          >
            {WORK_MODES.map((m) => (
              <option key={m.value} value={m.value}>{m.label}</option>
            ))}
          </InputField>
        </div>

        <div className="grid sm:grid-cols-3 gap-4">
          <InputField
            label="Salary / CTC Label"
            placeholder="12 - 16 LPA"
            value={form.salaryCtc}
            onChange={(e) => setForm({ ...form, salaryCtc: e.target.value })}
          />
          <InputField
            label="Min CTC (LPA)"
            type="number"
            step="0.1"
            min={0}
            value={form.minSalaryLpa}
            onChange={(e) => setForm({ ...form, minSalaryLpa: e.target.value })}
          />
          <InputField
            label="Max CTC (LPA)"
            type="number"
            step="0.1"
            min={0}
            value={form.maxSalaryLpa}
            onChange={(e) => setForm({ ...form, maxSalaryLpa: e.target.value })}
          />
        </div>

        <div className="grid sm:grid-cols-3 gap-4">
          <InputField
            label="Application Deadline"
            type="date"
            required
            value={form.applicationDeadline}
            onChange={(e) => setForm({ ...form, applicationDeadline: e.target.value })}
          />
          <InputField
            label="Min CGPA Cutoff"
            type="number"
            step="0.1"
            min={0}
            max={10}
            placeholder="7.0"
            value={form.minCgpa}
            onChange={(e) => setForm({ ...form, minCgpa: e.target.value })}
          />
          <InputField
            label="Number of Openings"
            type="number"
            min={1}
            value={form.openings}
            onChange={(e) => setForm({ ...form, openings: e.target.value })}
          />
        </div>

        {job && (
          <InputField
            as="select"
            label="Listing Status"
            value={form.status}
            onChange={(e) => setForm({ ...form, status: e.target.value })}
          >
            <option value="ACTIVE">Active (Accepting Applications)</option>
            <option value="CLOSED">Closed</option>
          </InputField>
        )}

        <InputField
          as="textarea"
          label="Eligibility Criteria"
          placeholder="Eligible branches, batch year, backlog policy..."
          value={form.eligibilityCriteria}
          onChange={(e) => setForm({ ...form, eligibilityCriteria: e.target.value })}
        />

        <div>
          <label className="block text-xs font-semibold text-slate-700 mb-1.5">Required Skills</label>
          <SkillEditor
            skills={form.requiredSkills}
            onChange={(requiredSkills) => setForm({ ...form, requiredSkills })}
          />
        </div>

        <div className="flex justify-end gap-2.5 pt-3 border-t border-slate-100">
          <Button variant="secondary" onClick={onClose}>Cancel</Button>
          <Button type="submit" loading={saving}>{job ? 'Save Changes' : 'Publish Job'}</Button>
        </div>
      </form>
    </Modal>
  );
}
