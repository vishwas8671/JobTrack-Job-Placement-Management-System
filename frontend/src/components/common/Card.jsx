import React from 'react';

export default function Card({ children, className = '', padding = 'p-5' }) {
  return (
    <div className={`bg-white rounded-xl border border-slate-200/80 shadow-xs ${padding} ${className}`}>
      {children}
    </div>
  );
}
