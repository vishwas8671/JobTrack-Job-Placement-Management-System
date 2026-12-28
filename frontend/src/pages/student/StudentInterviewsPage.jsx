import React, { useEffect, useState } from 'react';
import { Calendar, Clock, Video, MapPin, Phone, ExternalLink } from 'lucide-react';
import DashboardLayout from '../../components/layout/DashboardLayout';
import Card from '../../components/common/Card';
import Badge from '../../components/common/Badge';
import LoadingSpinner from '../../components/common/LoadingSpinner';
import EmptyState from '../../components/common/EmptyState';
import Pagination from '../../components/common/Pagination';
import { interviewApi } from '../../api/interviewApi';
import { extractErrorMessage } from '../../api/axiosClient';
import { useToast } from '../../context/ToastContext';
import { formatDateTime, formatLabel } from '../../utils/formatters';

export default function StudentInterviewsPage() {
  const toast = useToast();
  const [data, setData] = useState({ content: [], page: 0, totalPages: 0, totalElements: 0 });
  const [page, setPage] = useState(0);
  const [loading, setLoading] = useState(true);

  useEffect(() => {
    setLoading(true);
    interviewApi
      .getMine({ page, size: 10 })
      .then(setData)
      .catch((err) => toast.error(extractErrorMessage(err, 'Failed to load interviews.')))
      .finally(() => setLoading(false));
  }, [page]);

  const ModeIcon = ({ mode }) => {
    if (mode === 'ONLINE') return <Video className="w-4 h-4 text-blue-600" />;
    if (mode === 'PHONE') return <Phone className="w-4 h-4 text-indigo-600" />;
    return <MapPin className="w-4 h-4 text-emerald-600" />;
  };

  return (
    <DashboardLayout
      title="Upcoming Interviews"
      subtitle="View your scheduled interview rounds, meeting links, and instructions."
    >
      {loading ? (
        <LoadingSpinner label="Loading interview schedule..." />
      ) : data.content?.length === 0 ? (
        <Card>
          <EmptyState
            icon={Calendar}
            title="No interviews scheduled yet"
            description="When a recruiter schedules an interview for one of your applications, it will appear here."
          />
        </Card>
      ) : (
        <>
          <div className="grid md:grid-cols-2 gap-5">
            {data.content.map((iv) => (
              <Card key={iv.id} className="flex flex-col">
                <div className="flex items-start justify-between gap-3">
                  <div>
                    <p className="text-xs font-semibold text-blue-600">{iv.companyName}</p>
                    <h3 className="text-base font-bold text-navy-900 mt-0.5">{iv.title}</h3>
                    <p className="text-xs text-slate-500 mt-0.5">{iv.jobTitle}</p>
                  </div>
                  <Badge status={iv.status} />
                </div>

                <div className="mt-4 space-y-2 text-xs text-slate-700 bg-slate-50 rounded-lg p-3.5 border border-slate-100">
                  <p className="flex items-center gap-2 font-medium">
                    <Calendar className="w-4 h-4 text-navy-700" />
                    {formatDateTime(iv.scheduledAt)}
                  </p>
                  <p className="flex items-center gap-2">
                    <Clock className="w-4 h-4 text-navy-700" />
                    Duration: {iv.durationMinutes} minutes
                  </p>
                  <p className="flex items-center gap-2">
                    <ModeIcon mode={iv.mode} />
                    {formatLabel(iv.mode)} {iv.location ? `• ${iv.location}` : ''}
                  </p>
                </div>

                {iv.instructions && (
                  <p className="mt-3 text-xs text-slate-600 leading-relaxed">
                    <span className="font-semibold text-slate-800">Instructions:</span> {iv.instructions}
                  </p>
                )}

                {iv.meetingLink && iv.status !== 'CANCELLED' && (
                  <a
                    href={iv.meetingLink}
                    target="_blank"
                    rel="noreferrer"
                    className="mt-4 inline-flex items-center justify-center gap-2 px-4 py-2 rounded-lg bg-blue-600 hover:bg-blue-700 text-white text-xs font-semibold transition-colors"
                  >
                    Join Meeting <ExternalLink className="w-3.5 h-3.5" />
                  </a>
                )}
              </Card>
            ))}
          </div>
          <Pagination
            page={data.page}
            totalPages={data.totalPages}
            totalElements={data.totalElements}
            onPageChange={setPage}
          />
        </>
      )}
    </DashboardLayout>
  );
}
