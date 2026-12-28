import React from 'react';

const ACCENTS = {
  navy: 'bg-navy-50 text-navy-900',
  blue: 'bg-blue-50 text-blue-700',
  emerald: 'bg-emerald-50 text-emerald-700',
  amber: 'bg-amber-50 text-amber-700',
  indigo: 'bg-indigo-50 text-indigo-700',
  rose: 'bg-rose-50 text-rose-700',
};

export default function StatCard({ title, value, subtitle, icon: Icon, accent = 'navy' }) {
  return (
    <div className="bg-white rounded-xl border border-slate-200/80 p-5 shadow-xs flex items-start justify-between gap-4 hover:border-slate-300 transition-colors">
      <div className="min-w-0">
        <p className="text-xs font-medium text-slate-500 uppercase tracking-wide">{title}</p>
        <p className="text-2xl font-bold text-navy-900 mt-1.5 tabular-nums">{value ?? 0}</p>
        {subtitle && <p className="text-xs text-slate-500 mt-1">{subtitle}</p>}
      </div>
      {Icon && (
        <div className={`w-10 h-10 rounded-xl flex items-center justify-center shrink-0 ${ACCENTS[accent] || ACCENTS.navy}`}>
          <Icon className="w-5 h-5" />
        </div>
      )}
    </div>
  );
}
