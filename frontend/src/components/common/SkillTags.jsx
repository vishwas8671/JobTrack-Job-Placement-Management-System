import React, { useState } from 'react';
import { X, Plus } from 'lucide-react';

export function SkillList({ skills = [], limit = 5 }) {
  if (!skills || skills.length === 0) return null;
  const shown = skills.slice(0, limit);
  const rest = skills.length - shown.length;
  return (
    <div className="flex flex-wrap gap-1.5">
      {shown.map((skill) => (
        <span
          key={skill}
          className="inline-flex items-center px-2.5 py-0.5 rounded-md text-xs font-medium bg-navy-50 text-navy-800 border border-navy-100"
        >
          {skill}
        </span>
      ))}
      {rest > 0 && (
        <span className="inline-flex items-center px-2 py-0.5 rounded-md text-xs font-medium bg-slate-100 text-slate-600">
          +{rest}
        </span>
      )}
    </div>
  );
}

export function SkillEditor({ skills = [], onChange, placeholder = 'Add a skill (e.g. Java, React)' }) {
  const [input, setInput] = useState('');

  const addSkill = () => {
    const trimmed = input.trim();
    if (!trimmed) return;
    if (!skills.some((s) => s.toLowerCase() === trimmed.toLowerCase())) {
      onChange([...skills, trimmed]);
    }
    setInput('');
  };

  const removeSkill = (target) => {
    onChange(skills.filter((s) => s !== target));
  };

  return (
    <div>
      <div className="flex gap-2">
        <input
          type="text"
          value={input}
          onChange={(e) => setInput(e.target.value)}
          onKeyDown={(e) => {
            if (e.key === 'Enter') {
              e.preventDefault();
              addSkill();
            }
          }}
          placeholder={placeholder}
          className="flex-1 rounded-lg border border-slate-300 bg-white px-3.5 py-2 text-sm text-slate-900 placeholder:text-slate-400 focus:outline-none focus:ring-2 focus:ring-blue-600/20 focus:border-blue-600"
        />
        <button
          type="button"
          onClick={addSkill}
          className="inline-flex items-center gap-1 px-3.5 py-2 rounded-lg bg-navy-900 text-white text-sm font-medium hover:bg-navy-800 cursor-pointer"
        >
          <Plus className="w-4 h-4" /> Add
        </button>
      </div>
      {skills.length > 0 && (
        <div className="flex flex-wrap gap-2 mt-3">
          {skills.map((skill) => (
            <span
              key={skill}
              className="inline-flex items-center gap-1.5 px-3 py-1 rounded-full text-xs font-medium bg-navy-50 text-navy-900 border border-navy-100"
            >
              {skill}
              <button
                type="button"
                onClick={() => removeSkill(skill)}
                className="text-navy-600 hover:text-rose-600 cursor-pointer"
              >
                <X className="w-3.5 h-3.5" />
              </button>
            </span>
          ))}
        </div>
      )}
    </div>
  );
}
