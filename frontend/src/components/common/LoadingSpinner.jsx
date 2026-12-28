import React from 'react';
import { Loader2 } from 'lucide-react';

export default function LoadingSpinner({ label = 'Loading...', fullScreen = false }) {
  const inner = (
    <div className="flex flex-col items-center justify-center gap-2.5 py-12">
      <Loader2 className="w-7 h-7 animate-spin text-navy-800" />
      <p className="text-sm text-slate-500 font-medium">{label}</p>
    </div>
  );
  if (fullScreen) {
    return <div className="min-h-screen flex items-center justify-center bg-[#F4F7FB]">{inner}</div>;
  }
  return inner;
}
