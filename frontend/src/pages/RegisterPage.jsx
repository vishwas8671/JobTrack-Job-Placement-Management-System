import React, { useState } from 'react';
import { Link, useNavigate, useSearchParams } from 'react-router-dom';
import { GraduationCap, Building2, ShieldCheck, ArrowRight } from 'lucide-react';
import { useAuth } from '../context/AuthContext';
import { useToast } from '../context/ToastContext';
import { extractErrorMessage } from '../api/axiosClient';
import { getDashboardHome } from '../utils/formatters';
import InputField from '../components/common/InputField';
import Button from '../components/common/Button';

const ROLES = [
  { value: 'STUDENT', label: 'Student', desc: 'Find jobs & apply', icon: GraduationCap },
  { value: 'RECRUITER', label: 'Recruiter', desc: 'Post jobs & hire', icon: Building2 },
  { value: 'ADMIN', label: 'Admin', desc: 'Manage platform', icon: ShieldCheck },
];

export default function RegisterPage() {
  const [searchParams] = useSearchParams();
  const initialRole = ['STUDENT', 'RECRUITER', 'ADMIN'].includes(searchParams.get('role'))
    ? searchParams.get('role')
    : 'STUDENT';

  const { register } = useAuth();
  const toast = useToast();
  const navigate = useNavigate();

  const [form, setForm] = useState({
    fullName: '',
    email: '',
    password: '',
    phone: '',
    role: initialRole,
    companyName: '',
    designation: '',
    adminRegistrationCode: '',
  });
  const [error, setError] = useState('');
  const [loading, setLoading] = useState(false);

  const handleSubmit = async (e) => {
    e.preventDefault();
    setError('');
    setLoading(true);
    try {
      const payload = {
        fullName: form.fullName,
        email: form.email,
        password: form.password,
        phone: form.phone || undefined,
        role: form.role,
        ...(form.role === 'RECRUITER' && {
          companyName: form.companyName || undefined,
          designation: form.designation || undefined,
        }),
        ...(form.role === 'ADMIN' && {
          adminRegistrationCode: form.adminRegistrationCode || undefined,
        }),
      };
      const user = await register(payload);
      toast.success(
        user.status === 'PENDING_APPROVAL'
          ? 'Account created! Awaiting admin approval before posting jobs.'
          : `Welcome to JobTrack, ${user.fullName}!`
      );
      navigate(getDashboardHome(user.role), { replace: true });
    } catch (err) {
      const msg = extractErrorMessage(err, 'Registration failed.');
      setError(msg);
      toast.error(msg);
    } finally {
      setLoading(false);
    }
  };

  return (
    <div className="min-h-screen bg-[#F4F7FB] flex flex-col items-center justify-center p-4 py-10">
      <Link to="/" className="flex items-center gap-2.5 mb-8">
        <div className="w-10 h-10 rounded-xl bg-navy-900 flex items-center justify-center shadow-sm">
          <GraduationCap className="w-6 h-6 text-white" />
        </div>
        <span className="text-2xl font-extrabold text-navy-900 tracking-tight">JobTrack</span>
      </Link>

      <div className="w-full max-w-lg bg-white rounded-2xl border border-slate-200 shadow-sm p-8">
        <h1 className="text-2xl font-bold text-navy-900">Create your account</h1>
        <p className="text-sm text-slate-500 mt-1">Select your role to get started on JobTrack.</p>

        <div className="grid grid-cols-3 gap-2.5 mt-5">
          {ROLES.map((r) => {
            const Icon = r.icon;
            const active = form.role === r.value;
            return (
              <button
                key={r.value}
                type="button"
                onClick={() => setForm({ ...form, role: r.value })}
                className={`p-3 rounded-xl border text-left transition-all cursor-pointer ${
                  active
                    ? 'border-blue-600 bg-blue-50/70 ring-1 ring-blue-600'
                    : 'border-slate-200 hover:border-slate-300 bg-white'
                }`}
              >
                <Icon className={`w-5 h-5 mb-1.5 ${active ? 'text-blue-600' : 'text-slate-500'}`} />
                <p className="text-xs font-bold text-navy-900">{r.label}</p>
                <p className="text-[11px] text-slate-500 hidden sm:block">{r.desc}</p>
              </button>
            );
          })}
        </div>

        {error && (
          <div className="mt-5 rounded-lg border border-rose-200 bg-rose-50 px-3.5 py-2.5 text-sm text-rose-700">
            {error}
          </div>
        )}

        <form onSubmit={handleSubmit} className="mt-6 space-y-4">
          <InputField
            label="Full Name"
            required
            placeholder="Aarav Patel"
            value={form.fullName}
            onChange={(e) => setForm({ ...form, fullName: e.target.value })}
          />
          <div className="grid sm:grid-cols-2 gap-4">
            <InputField
              label="Email Address"
              type="email"
              required
              placeholder="name@domain.com"
              value={form.email}
              onChange={(e) => setForm({ ...form, email: e.target.value })}
            />
            <InputField
              label="Phone Number"
              placeholder="+91 9876543210"
              value={form.phone}
              onChange={(e) => setForm({ ...form, phone: e.target.value })}
            />
          </div>
          <InputField
            label="Password"
            type="password"
            required
            minLength={8}
            placeholder="Minimum 8 characters"
            value={form.password}
            onChange={(e) => setForm({ ...form, password: e.target.value })}
          />

          {form.role === 'RECRUITER' && (
            <div className="grid sm:grid-cols-2 gap-4 pt-2 border-t border-slate-100">
              <InputField
                label="Company Name"
                required
                placeholder="Apex Cloud Systems"
                value={form.companyName}
                onChange={(e) => setForm({ ...form, companyName: e.target.value })}
              />
              <InputField
                label="Designation"
                placeholder="Technical Recruiter"
                value={form.designation}
                onChange={(e) => setForm({ ...form, designation: e.target.value })}
              />
            </div>
          )}

          {form.role === 'ADMIN' && (
            <div className="pt-2 border-t border-slate-100">
              <InputField
                label="Admin Invite Code"
                type="password"
                required
                placeholder="Enter administrator registration code"
                hint="Required when public admin registration is disabled."
                value={form.adminRegistrationCode}
                onChange={(e) => setForm({ ...form, adminRegistrationCode: e.target.value })}
              />
            </div>
          )}

          <Button type="submit" loading={loading} className="w-full mt-2" size="lg">
            Create Account <ArrowRight className="w-4 h-4" />
          </Button>
        </form>

        <p className="text-center text-sm text-slate-600 mt-6">
          Already have an account?{' '}
          <Link to="/login" className="font-semibold text-blue-600 hover:text-blue-700">
            Sign in
          </Link>
        </p>
      </div>
    </div>
  );
}
