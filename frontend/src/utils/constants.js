export const APPLICATION_STATUSES = ['APPLIED', 'UNDER_REVIEW', 'SHORTLISTED', 'SELECTED', 'REJECTED'];
export const JOB_STATUSES = ['ACTIVE', 'CLOSED', 'FLAGGED', 'REMOVED'];
export const EMPLOYMENT_TYPES = [
  { value: 'FULL_TIME', label: 'Full-Time' },
  { value: 'INTERNSHIP', label: 'Internship' },
  { value: 'PART_TIME', label: 'Part-Time' },
  { value: 'CONTRACT', label: 'Contract' },
];
export const WORK_MODES = [
  { value: 'HYBRID', label: 'Hybrid' },
  { value: 'REMOTE', label: 'Remote' },
  { value: 'ONSITE', label: 'On-Site' },
];
export const INTERVIEW_MODES = [
  { value: 'ONLINE', label: 'Online Video' },
  { value: 'IN_PERSON', label: 'In-Person' },
  { value: 'PHONE', label: 'Phone Call' },
];

export const STATUS_COLORS = {
  APPLIED: 'bg-blue-50 text-blue-700 border-blue-200',
  UNDER_REVIEW: 'bg-amber-50 text-amber-700 border-amber-200',
  SHORTLISTED: 'bg-indigo-50 text-indigo-700 border-indigo-200',
  SELECTED: 'bg-emerald-50 text-emerald-700 border-emerald-200',
  REJECTED: 'bg-rose-50 text-rose-700 border-rose-200',

  ACTIVE: 'bg-emerald-50 text-emerald-700 border-emerald-200',
  PENDING_APPROVAL: 'bg-amber-50 text-amber-700 border-amber-200',
  DEACTIVATED: 'bg-slate-100 text-slate-600 border-slate-200',
  CLOSED: 'bg-slate-100 text-slate-600 border-slate-200',
  FLAGGED: 'bg-orange-50 text-orange-700 border-orange-200',
  REMOVED: 'bg-rose-50 text-rose-700 border-rose-200',

  SCHEDULED: 'bg-blue-50 text-blue-700 border-blue-200',
  RESCHEDULED: 'bg-amber-50 text-amber-700 border-amber-200',
  COMPLETED: 'bg-emerald-50 text-emerald-700 border-emerald-200',
  CANCELLED: 'bg-rose-50 text-rose-700 border-rose-200',

  OPEN: 'bg-rose-50 text-rose-700 border-rose-200',
  REVIEWED: 'bg-amber-50 text-amber-700 border-amber-200',
  RESOLVED: 'bg-emerald-50 text-emerald-700 border-emerald-200',
  DISMISSED: 'bg-slate-100 text-slate-600 border-slate-200',
};
