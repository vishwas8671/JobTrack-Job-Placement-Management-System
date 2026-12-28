import React from 'react';

export default function InputField({ label, error, hint, className = '', as = 'input', children, ...props }) {
  const baseClass = `w-full rounded-lg border bg-white px-3.5 py-2 text-sm text-slate-900 placeholder:text-slate-400 focus:outline-none focus:ring-2 focus:ring-blue-600/20 focus:border-blue-600 transition-colors disabled:bg-slate-50 disabled:text-slate-500 ${
    error ? 'border-rose-400 focus:border-rose-500 focus:ring-rose-500/20' : 'border-slate-300'
  }`;

  return (
    <div className={className}>
      {label && (
        <label className="block text-xs font-semibold text-slate-700 mb-1.5">
          {label}
          {props.required && <span className="text-rose-500 ml-0.5">*</span>}
        </label>
      )}
      {as === 'textarea' ? (
        <textarea className={`${baseClass} min-h-[96px]`} {...props} />
      ) : as === 'select' ? (
        <select className={baseClass} {...props}>
          {children}
        </select>
      ) : (
        <input className={baseClass} {...props} />
      )}
      {hint && !error && <p className="text-xs text-slate-500 mt-1">{hint}</p>}
      {error && <p className="text-xs text-rose-600 mt-1">{error}</p>}
    </div>
  );
}
