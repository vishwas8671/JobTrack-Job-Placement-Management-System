import React, { useCallback, useEffect, useState } from 'react';
import { Link } from 'react-router-dom';
import { Search, MapPin, Building2, Calendar, Briefcase, CheckCircle2 } from 'lucide-react';
import DashboardLayout from '../../components/layout/DashboardLayout';
import Card from '../../components/common/Card';
import Badge from '../../components/common/Badge';
import Button from '../../components/common/Button';
import LoadingSpinner from '../../components/common/LoadingSpinner';
import EmptyState from '../../components/common/EmptyState';
import Pagination from '../../components/common/Pagination';
import { SkillList } from '../../components/common/SkillTags';
import { jobApi } from '../../api/jobApi';
import { studentApi } from '../../api/studentApi';
import { extractErrorMessage } from '../../api/axiosClient';
import { useToast } from '../../context/ToastContext';
import { formatDate, formatLabel } from '../../utils/formatters';
import { EMPLOYMENT_TYPES, WORK_MODES } from '../../utils/constants';

export default function BrowseJobsPage() {
  const toast = useToast();
  const [jobsData, setJobsData] = useState({ content: [], page: 0, totalPages: 0, totalElements: 0 });
  const [loading, setLoading] = useState(true);
  const [filters, setFilters] = useState({
    search: '',
    company: '',
    location: '',
    employmentType: '',
    workMode: '',
    eligibleOnly: false,
    sortBy: 'createdAt',
    sortDir: 'desc',
    page: 0,
  });
  const [studentCgpa, setStudentCgpa] = useState(null);

  useEffect(() => {
    studentApi
      .getProfile()
      .then((p) => setStudentCgpa(p.cgpa))
      .catch(() => {});
  }, []);

  const fetchJobs = useCallback(async (activeFilters = filters) => {
    setLoading(true);
    try {
      const params = {
        page: activeFilters.page,
        size: 9,
        sortBy: activeFilters.sortBy,
        sortDir: activeFilters.sortDir,
      };
      if (activeFilters.search.trim()) params.search = activeFilters.search.trim();
      if (activeFilters.company.trim()) params.company = activeFilters.company.trim();
      if (activeFilters.location.trim()) params.location = activeFilters.location.trim();
      if (activeFilters.employmentType) params.employmentType = activeFilters.employmentType;
      if (activeFilters.workMode) params.workMode = activeFilters.workMode;
      if (activeFilters.eligibleOnly && studentCgpa != null) params.studentCgpa = studentCgpa;

      const data = await jobApi.browse(params);
      setJobsData(data);
    } catch (err) {
      toast.error(extractErrorMessage(err, 'Failed to load job listings.'));
    } finally {
      setLoading(false);
    }
  }, [studentCgpa]);

  useEffect(() => {
    fetchJobs(filters);
  }, [filters.page, filters.employmentType, filters.workMode, filters.eligibleOnly, filters.sortBy, filters.sortDir, studentCgpa]);

  const handleSearch = (e) => {
    e.preventDefault();
    const next = { ...filters, page: 0 };
    setFilters(next);
    fetchJobs(next);
  };

  const resetFilters = () => {
    const clean = {
      search: '',
      company: '',
      location: '',
      employmentType: '',
      workMode: '',
      eligibleOnly: false,
      sortBy: 'createdAt',
      sortDir: 'desc',
      page: 0,
    };
    setFilters(clean);
    fetchJobs(clean);
  };

  return (
    <DashboardLayout
      title="Browse Jobs"
      subtitle="Explore verified placement opportunities and filter by role, company, location, or eligibility."
    >
      <Card className="mb-6">
        <form onSubmit={handleSearch} className="space-y-4">
          <div className="grid grid-cols-1 md:grid-cols-3 gap-3">
            <div className="relative">
              <Search className="w-4 h-4 text-slate-400 absolute left-3 top-1/2 -translate-y-1/2" />
              <input
                type="text"
                placeholder="Role, skill, or keyword..."
                value={filters.search}
                onChange={(e) => setFilters({ ...filters, search: e.target.value })}
                className="w-full pl-9 pr-3 py-2 rounded-lg border border-slate-300 text-sm focus:outline-none focus:ring-2 focus:ring-blue-600/20 focus:border-blue-600"
              />
            </div>
            <div className="relative">
              <Building2 className="w-4 h-4 text-slate-400 absolute left-3 top-1/2 -translate-y-1/2" />
              <input
                type="text"
                placeholder="Company name..."
                value={filters.company}
                onChange={(e) => setFilters({ ...filters, company: e.target.value })}
                className="w-full pl-9 pr-3 py-2 rounded-lg border border-slate-300 text-sm focus:outline-none focus:ring-2 focus:ring-blue-600/20 focus:border-blue-600"
              />
            </div>
            <div className="relative">
              <MapPin className="w-4 h-4 text-slate-400 absolute left-3 top-1/2 -translate-y-1/2" />
              <input
                type="text"
                placeholder="Location (e.g. Bengaluru, Remote)"
                value={filters.location}
                onChange={(e) => setFilters({ ...filters, location: e.target.value })}
                className="w-full pl-9 pr-3 py-2 rounded-lg border border-slate-300 text-sm focus:outline-none focus:ring-2 focus:ring-blue-600/20 focus:border-blue-600"
              />
            </div>
          </div>

          <div className="flex flex-wrap items-center justify-between gap-3 pt-1">
            <div className="flex flex-wrap items-center gap-2.5">
              <select
                value={filters.employmentType}
                onChange={(e) => setFilters({ ...filters, employmentType: e.target.value, page: 0 })}
                className="rounded-lg border border-slate-300 px-3 py-1.5 text-xs font-medium text-slate-700 bg-white"
              >
                <option value="">All Job Types</option>
                {EMPLOYMENT_TYPES.map((t) => (
                  <option key={t.value} value={t.value}>{t.label}</option>
                ))}
              </select>

              <select
                value={filters.workMode}
                onChange={(e) => setFilters({ ...filters, workMode: e.target.value, page: 0 })}
                className="rounded-lg border border-slate-300 px-3 py-1.5 text-xs font-medium text-slate-700 bg-white"
              >
                <option value="">All Work Modes</option>
                {WORK_MODES.map((m) => (
                  <option key={m.value} value={m.value}>{m.label}</option>
                ))}
              </select>

              <select
                value={`${filters.sortBy}:${filters.sortDir}`}
                onChange={(e) => {
                  const [sortBy, sortDir] = e.target.value.split(':');
                  setFilters({ ...filters, sortBy, sortDir, page: 0 });
                }}
                className="rounded-lg border border-slate-300 px-3 py-1.5 text-xs font-medium text-slate-700 bg-white"
              >
                <option value="createdAt:desc">Newest First</option>
                <option value="applicationDeadline:asc">Deadline Soonest</option>
                <option value="minSalaryLpa:desc">Highest CTC</option>
              </select>

              <label className="inline-flex items-center gap-2 text-xs font-medium text-slate-700 cursor-pointer ml-1">
                <input
                  type="checkbox"
                  checked={filters.eligibleOnly}
                  disabled={studentCgpa == null}
                  onChange={(e) => setFilters({ ...filters, eligibleOnly: e.target.checked, page: 0 })}
                  className="rounded border-slate-300 text-blue-600 focus:ring-blue-600"
                />
                Eligible for my CGPA {studentCgpa != null ? `(${studentCgpa})` : '(set in profile)'}
              </label>
            </div>

            <div className="flex items-center gap-2">
              <Button type="button" variant="ghost" size="sm" onClick={resetFilters}>
                Clear
              </Button>
              <Button type="submit" size="sm">
                <Search className="w-3.5 h-3.5" /> Search Jobs
              </Button>
            </div>
          </div>
        </form>
      </Card>

      {loading ? (
        <LoadingSpinner label="Finding opportunities..." />
      ) : jobsData.content?.length === 0 ? (
        <Card>
          <EmptyState
            icon={Briefcase}
            title="No matching jobs found"
            description="Try adjusting your search keywords or clearing filters."
            action={<Button variant="secondary" onClick={resetFilters}>Reset Filters</Button>}
          />
        </Card>
      ) : (
        <>
          <div className="grid md:grid-cols-2 lg:grid-cols-3 gap-5">
            {jobsData.content.map((job) => (
              <Card key={job.id} className="flex flex-col hover:border-blue-300 hover:shadow-md transition-all">
                <div className="flex items-start justify-between gap-2">
                  <div className="min-w-0">
                    <p className="text-xs font-semibold text-blue-600 truncate">{job.companyName}</p>
                    <h3 className="text-base font-bold text-navy-900 mt-0.5 line-clamp-2">{job.title}</h3>
                  </div>
                  {job.alreadyApplied && (
                    <span className="inline-flex items-center gap-1 px-2 py-0.5 rounded-full text-[11px] font-semibold bg-emerald-50 text-emerald-700 border border-emerald-200 shrink-0">
                      <CheckCircle2 className="w-3 h-3" /> Applied
                    </span>
                  )}
                </div>

                <div className="mt-3 space-y-1.5 text-xs text-slate-600">
                  <p className="flex items-center gap-1.5">
                    <MapPin className="w-3.5 h-3.5 text-slate-400" />
                    {job.location} • {formatLabel(job.workMode)}
                  </p>
                  <p className="flex items-center gap-1.5">
                    <Briefcase className="w-3.5 h-3.5 text-slate-400" />
                    {formatLabel(job.employmentType)} • {job.salaryCtc || 'CTC Disclosed at Drive'}
                  </p>
                  <p className="flex items-center gap-1.5">
                    <Calendar className="w-3.5 h-3.5 text-slate-400" />
                    Deadline: <span className="font-medium text-slate-800">{formatDate(job.applicationDeadline)}</span>
                  </p>
                </div>

                <div className="mt-4">
                  <SkillList skills={Array.from(job.requiredSkills || [])} limit={4} />
                </div>

                <div className="mt-auto pt-4 border-t border-slate-100 flex items-center justify-between gap-2 mt-5">
                  <div className="flex items-center gap-2">
                    {job.minCgpa != null && (
                      <Badge status="APPLIED" label={`Min ${job.minCgpa} CGPA`} />
                    )}
                  </div>
                  <Link
                    to={`/student/jobs/${job.id}`}
                    className="inline-flex items-center justify-center px-3.5 py-1.5 rounded-lg bg-navy-900 text-white text-xs font-semibold hover:bg-navy-800 transition-colors"
                  >
                    View &amp; Apply
                  </Link>
                </div>
              </Card>
            ))}
          </div>
          <Pagination
            page={jobsData.page}
            totalPages={jobsData.totalPages}
            totalElements={jobsData.totalElements}
            onPageChange={(nextPage) => setFilters({ ...filters, page: nextPage })}
          />
        </>
      )}
    </DashboardLayout>
  );
}
