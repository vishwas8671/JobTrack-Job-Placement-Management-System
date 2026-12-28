import React, { useEffect, useState } from 'react';
import { Save } from 'lucide-react';
import DashboardLayout from '../../components/layout/DashboardLayout';
import Card from '../../components/common/Card';
import Button from '../../components/common/Button';
import InputField from '../../components/common/InputField';
import LoadingSpinner from '../../components/common/LoadingSpinner';
import { recruiterApi } from '../../api/recruiterApi';
import { extractErrorMessage } from '../../api/axiosClient';
import { useAuth } from '../../context/AuthContext';
import { useToast } from '../../context/ToastContext';

export default function RecruiterProfilePage() {
  const toast = useToast();
  const { refreshUser } = useAuth();
  const [form, setForm] = useState({
    fullName: '',
    phone: '',
    designation: '',
    department: '',
    workEmail: '',
    linkedinUrl: '',
    companyName: '',
    companyIndustry: '',
    companyWebsite: '',
    companyHeadquarters: '',
    companySize: '',
    companyDescription: '',
  });
  const [loading, setLoading] = useState(true);
  const [saving, setSaving] = useState(false);

  const hydrate = (data) => {
    setForm({
      fullName: data.fullName || '',
      phone: data.phone || '',
      designation: data.designation || '',
      department: data.department || '',
      workEmail: data.workEmail || data.email || '',
      linkedinUrl: data.linkedinUrl || '',
      companyName: data.company?.name || '',
      companyIndustry: data.company?.industry || '',
      companyWebsite: data.company?.website || '',
      companyHeadquarters: data.company?.headquarters || '',
      companySize: data.company?.companySize || '',
      companyDescription: data.company?.description || '',
    });
  };

  useEffect(() => {
    recruiterApi
      .getProfile()
      .then(hydrate)
      .catch((err) => toast.error(extractErrorMessage(err, 'Failed to load recruiter profile.')))
      .finally(() => setLoading(false));
  }, []);

  const handleSave = async (e) => {
    e.preventDefault();
    setSaving(true);
    try {
      const updated = await recruiterApi.updateProfile(form);
      hydrate(updated);
      await refreshUser();
      toast.success('Recruiter & company profile saved!');
    } catch (err) {
      toast.error(extractErrorMessage(err, 'Failed to save profile.'));
    } finally {
      setSaving(false);
    }
  };

  if (loading) {
    return (
      <DashboardLayout title="Company Profile">
        <LoadingSpinner label="Loading profile..." />
      </DashboardLayout>
    );
  }

  return (
    <DashboardLayout
      title="Company Profile"
      subtitle="Update your recruiter details and company information shown to students."
    >
      <form onSubmit={handleSave} className="space-y-6 max-w-4xl">
        <Card>
          <h2 className="text-base font-bold text-navy-900 mb-4">Recruiter Details</h2>
          <div className="grid sm:grid-cols-2 gap-4">
            <InputField
              label="Full Name"
              required
              value={form.fullName}
              onChange={(e) => setForm({ ...form, fullName: e.target.value })}
            />
            <InputField
              label="Work Email"
              type="email"
              value={form.workEmail}
              onChange={(e) => setForm({ ...form, workEmail: e.target.value })}
            />
            <InputField
              label="Phone"
              value={form.phone}
              onChange={(e) => setForm({ ...form, phone: e.target.value })}
            />
            <InputField
              label="Designation"
              placeholder="Lead Technical Recruiter"
              value={form.designation}
              onChange={(e) => setForm({ ...form, designation: e.target.value })}
            />
            <InputField
              label="Department"
              placeholder="University Relations"
              value={form.department}
              onChange={(e) => setForm({ ...form, department: e.target.value })}
            />
            <InputField
              label="LinkedIn URL"
              value={form.linkedinUrl}
              onChange={(e) => setForm({ ...form, linkedinUrl: e.target.value })}
            />
          </div>
        </Card>

        <Card>
          <h2 className="text-base font-bold text-navy-900 mb-4">Company Information</h2>
          <div className="grid sm:grid-cols-2 gap-4">
            <InputField
              label="Company Name"
              required
              value={form.companyName}
              onChange={(e) => setForm({ ...form, companyName: e.target.value })}
            />
            <InputField
              label="Industry"
              placeholder="Cloud & SaaS / FinTech"
              value={form.companyIndustry}
              onChange={(e) => setForm({ ...form, companyIndustry: e.target.value })}
            />
            <InputField
              label="Website"
              placeholder="https://company.com"
              value={form.companyWebsite}
              onChange={(e) => setForm({ ...form, companyWebsite: e.target.value })}
            />
            <InputField
              label="Headquarters"
              placeholder="Bengaluru, India"
              value={form.companyHeadquarters}
              onChange={(e) => setForm({ ...form, companyHeadquarters: e.target.value })}
            />
            <InputField
              label="Company Size"
              placeholder="500-1000 employees"
              value={form.companySize}
              onChange={(e) => setForm({ ...form, companySize: e.target.value })}
            />
          </div>
          <InputField
            as="textarea"
            label="Company Description"
            className="mt-4"
            placeholder="Share your mission, products, and campus culture..."
            value={form.companyDescription}
            onChange={(e) => setForm({ ...form, companyDescription: e.target.value })}
          />
        </Card>

        <div className="flex justify-end">
          <Button type="submit" loading={saving} size="lg">
            <Save className="w-4 h-4" /> Save Profile
          </Button>
        </div>
      </form>
    </DashboardLayout>
  );
}
