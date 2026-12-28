import React from 'react';
import { STATUS_COLORS } from '../../utils/constants';
import { formatLabel } from '../../utils/formatters';

export default function Badge({ status, label, className = '' }) {
  const colorClass = STATUS_COLORS[status] || 'bg-slate-100 text-slate-700 border-slate-200';
  return (
    <span className={`inline-flex items-center px-2.5 py-0.5 rounded-full text-xs font-medium border whitespace-nowrap ${colorClass} ${className}`}>
      {label || formatLabel(status)}
    </span>
  );
}
