import React, { useEffect, useState } from 'react';
import {
  FileText,
  Download,
  Sparkles,
  Plus,
  Save,
  Trash2,
  Wand2,
  CheckCircle2,
  AlertCircle,
  LayoutTemplate,
} from 'lucide-react';
import axiosClient from '../api/axiosClient';

const TEMPLATES = [
  { id: 'EXECUTIVE_NAVY', name: 'Executive Navy', desc: 'Bold navy header banner, crisp hierarchy' },
  { id: 'MODERN_INDIGO', name: 'Modern Indigo', desc: 'Indigo accent headers & clean spacing' },
  { id: 'CLASSIC_ATS', name: 'Classic ATS', desc: 'Minimalist high-contrast single column' },
];

export default function ResumeBuilderPage() {
  const [resumes, setResumes] = useState([]);
  const [selected, setSelected] = useState(null);
  const [loading, setLoading] = useState(true);
  const [busy, setBusy] = useState(false);
  const [banner, setBanner] = useState({ type: '', text: '' });

  const notify = (type, text) => {
    setBanner({ type, text });
    setTimeout(() => setBanner({ type: '', text: '' }), 4500);
  };

  const fetchResumes = async (selectId = null) => {
    try {
      const res = await axiosClient.get('/resumes');
      const list = res.data.data || [];
      setResumes(list);
      if (selectId) {
        const found = list.find((r) => r.id === selectId);
        if (found) setSelected(found);
      } else if (list.length > 0 && !selected) {
        setSelected(list[0]);
      } else if (list.length === 0) {
        setSelected(null);
      }
    } catch (err) {
      notify('error', err.response?.data?.message || 'Failed to load resumes.');
    } finally {
      setLoading(false);
    }
  };

  useEffect(() => {
    fetchResumes();
  }, []);

  const handleGenerateFromProfile = async () => {
    setBusy(true);
    try {
      const res = await axiosClient.post('/resumes/generate-from-profile', {
        templateName: selected?.templateName || 'EXECUTIVE_NAVY',
        enhanceWithAi: false,
      });
      const created = res.data.data;
      await fetchResumes(created.id);
      notify('success', 'Resume generated from your profile!');
    } catch (err) {
      notify('error', err.response?.data?.message || 'Failed to generate resume.');
    } finally {
      setBusy(false);
    }
  };

  const handleSave = async () => {
    if (!selected) return;
    setBusy(true);
    try {
      const res = await axiosClient.put(`/resumes/${selected.id}`, selected);
      setSelected(res.data.data);
      await fetchResumes(res.data.data.id);
      notify('success', 'Resume saved to database.');
    } catch (err) {
      notify('error', err.response?.data?.message || 'Failed to save resume.');
    } finally {
      setBusy(false);
    }
  };

  const handleAiPolish = async () => {
    if (!selected) return;
    setBusy(true);
    try {
      await axiosClient.put(`/resumes/${selected.id}`, selected);
      const res = await axiosClient.post(`/resumes/${selected.id}/ai-polish`);
      setSelected(res.data.data);
      await fetchResumes(res.data.data.id);
      notify('success', 'Summary polished with Gemini AI!');
    } catch (err) {
      notify('error', err.response?.data?.message || 'AI polish requires GEMINI_API_KEY configured on backend.');
    } finally {
      setBusy(false);
    }
  };

  const handleDelete = async (id) => {
    setBusy(true);
    try {
      await axiosClient.delete(`/resumes/${id}`);
      setSelected(null);
      await fetchResumes();
      notify('success', 'Resume deleted.');
    } catch (err) {
      notify('error', err.response?.data?.message || 'Failed to delete resume.');
    } finally {
      setBusy(false);
    }
  };

  const handleDownloadPdf = async () => {
    if (!selected) return;
    setBusy(true);
    try {
      await axiosClient.put(`/resumes/${selected.id}`, selected);
      const response = await axiosClient.get(`/resumes/${selected.id}/pdf`, { responseType: 'blob' });
      const url = window.URL.createObjectURL(new Blob([response.data], { type: 'application/pdf' }));
      const link = document.createElement('a');
      link.href = url;
      link.setAttribute('download', `${(selected.title || 'Resume').replace(/\s+/g, '_')}.pdf`);
      document.body.appendChild(link);
      link.click();
      link.remove();
      window.URL.revokeObjectURL(url);
      notify('success', 'PDF resume downloaded.');
    } catch (err) {
      notify('error', 'Failed to download PDF.');
    } finally {
      setBusy(false);
    }
  };

  const updateContent = (field, value) => {
    setSelected((prev) => ({
      ...prev,
      content: { ...(prev.content || {}), [field]: value },
    }));
  };

  const updateListItem = (listName, index, field, value) => {
    setSelected((prev) => {
      const list = [...(prev.content?.[listName] || [])];
      list[index] = { ...list[index], [field]: value };
      return { ...prev, content: { ...prev.content, [listName]: list } };
    });
  };

  const addListItem = (listName, emptyItem) => {
    setSelected((prev) => {
      const list = [...(prev.content?.[listName] || []), emptyItem];
      return { ...prev, content: { ...prev.content, [listName]: list } };
    });
  };

  const removeListItem = (listName, index) => {
    setSelected((prev) => {
      const list = (prev.content?.[listName] || []).filter((_, idx) => idx !== index);
      return { ...prev, content: { ...prev.content, [listName]: list } };
    });
  };

  if (loading) {
    return <div className="p-8 text-center text-sm text-slate-500">Loading Resume Builder...</div>;
  }

  return (
    <div className="space-y-6">
      {/* Header Bar */}
      <div className="glass-card flex flex-wrap items-center justify-between gap-4 p-6">
        <div>
          <h1 className="text-2xl font-bold text-navy-900">AI Resume Builder</h1>
          <p className="text-sm text-slate-500">
            Generate ATS-friendly resumes from your profile, switch templates, edit live, and export to PDF.
          </p>
        </div>

        <div className="flex flex-wrap items-center gap-2.5">
          <button
            type="button"
            disabled={busy}
            onClick={handleGenerateFromProfile}
            className="gradient-navy inline-flex items-center gap-2 rounded-xl px-4 py-2.5 text-sm font-semibold text-white shadow hover:opacity-95 disabled:opacity-60"
          >
            <Plus className="h-4 w-4" /> Generate from Profile
          </button>
          {selected && (
            <>
              <button
                type="button"
                disabled={busy}
                onClick={handleAiPolish}
                className="inline-flex items-center gap-2 rounded-xl border border-purple-200 bg-accent-soft px-4 py-2.5 text-sm font-semibold text-accent-purple hover:bg-purple-200/70 disabled:opacity-60"
              >
                <Wand2 className="h-4 w-4" /> AI Polish Summary
              </button>
              <button
                type="button"
                disabled={busy}
                onClick={handleSave}
                className="inline-flex items-center gap-2 rounded-xl border border-royal-600 bg-white px-4 py-2.5 text-sm font-semibold text-royal-600 hover:bg-ice-50 disabled:opacity-60"
              >
                <Save className="h-4 w-4" /> Save
              </button>
              <button
                type="button"
                disabled={busy}
                onClick={handleDownloadPdf}
                className="inline-flex items-center gap-2 rounded-xl bg-emerald-600 px-4 py-2.5 text-sm font-semibold text-white shadow hover:bg-emerald-700 disabled:opacity-60"
              >
                <Download className="h-4 w-4" /> Download PDF
              </button>
            </>
          )}
        </div>
      </div>

      {banner.text && (
        <div
          className={`flex items-center gap-2 rounded-xl px-4 py-3 text-sm ${
            banner.type === 'success'
              ? 'border border-emerald-200 bg-emerald-50 text-emerald-700'
              : 'border border-rose-200 bg-rose-50 text-rose-700'
          }`}
        >
          {banner.type === 'success' ? <CheckCircle2 className="h-4 w-4" /> : <AlertCircle className="h-4 w-4" />}
          <span>{banner.text}</span>
        </div>
      )}

      {/* Saved Resumes Selector */}
      {resumes.length > 0 && (
        <div className="flex flex-wrap items-center gap-2">
          {resumes.map((r) => (
            <div
              key={r.id}
              className={`flex items-center gap-2 rounded-xl border px-3.5 py-2 text-sm font-medium transition ${
                selected?.id === r.id
                  ? 'border-royal-600 bg-royal-600 text-white shadow'
                  : 'border-slate-200 bg-white text-navy-900 hover:border-royal-500'
              }`}
            >
              <button type="button" onClick={() => setSelected(r)} className="flex items-center gap-2">
                <FileText className="h-4 w-4" />
                <span>{r.title}</span>
              </button>
              <button
                type="button"
                onClick={() => handleDelete(r.id)}
                className={`rounded p-0.5 ${selected?.id === r.id ? 'hover:bg-white/20' : 'text-slate-400 hover:text-rose-600'}`}
                title="Delete resume"
              >
                <Trash2 className="h-3.5 w-3.5" />
              </button>
            </div>
          ))}
        </div>
      )}

      {!selected ? (
        <div className="glass-card p-12 text-center">
          <Sparkles className="mx-auto h-10 w-10 text-royal-600" />
          <h2 className="mt-3 text-lg font-bold text-navy-900">No Resumes Yet</h2>
          <p className="mt-1 text-sm text-slate-500">
            Click &ldquo;Generate from Profile&rdquo; above to automatically assemble an ATS-ready resume from your profile.
          </p>
        </div>
      ) : (
        <div className="grid gap-6 xl:grid-cols-12">
          {/* LEFT: Live Editor */}
          <div className="space-y-5 xl:col-span-5">
            {/* Template Switcher */}
            <div className="glass-card p-5">
              <h3 className="flex items-center gap-2 text-sm font-bold uppercase tracking-wide text-navy-900">
                <LayoutTemplate className="h-4 w-4 text-royal-600" /> Choose Template
              </h3>
              <div className="mt-3 grid gap-2 sm:grid-cols-3">
                {TEMPLATES.map((tpl) => (
                  <button
                    key={tpl.id}
                    type="button"
                    onClick={() => setSelected({ ...selected, templateName: tpl.id })}
                    className={`rounded-xl border p-3 text-left transition ${
                      selected.templateName === tpl.id
                        ? 'border-royal-600 bg-ice-100/80 ring-2 ring-royal-500/20'
                        : 'border-slate-200 bg-white hover:border-royal-400'
                    }`}
                  >
                    <p className="text-xs font-bold text-navy-900">{tpl.name}</p>
                    <p className="mt-0.5 text-[11px] text-slate-500">{tpl.desc}</p>
                  </button>
                ))}
              </div>
            </div>

            {/* Metadata & Header */}
            <div className="glass-card space-y-3 p-5">
              <h3 className="text-sm font-bold uppercase tracking-wide text-navy-900">Resume Header</h3>
              <div className="grid gap-3 sm:grid-cols-2">
                <SmallInput label="Resume Title" value={selected.title || ''} onChange={(v) => setSelected({ ...selected, title: v })} />
                <SmallInput label="Target Role" value={selected.targetRole || ''} onChange={(v) => setSelected({ ...selected, targetRole: v })} />
                <SmallInput label="Full Name" value={selected.content?.fullName || ''} onChange={(v) => updateContent('fullName', v)} />
                <SmallInput label="Headline" value={selected.content?.headline || ''} onChange={(v) => updateContent('headline', v)} />
                <SmallInput label="Email" value={selected.content?.email || ''} onChange={(v) => updateContent('email', v)} />
                <SmallInput label="Phone" value={selected.content?.phone || ''} onChange={(v) => updateContent('phone', v)} />
                <SmallInput label="Location" value={selected.content?.location || ''} onChange={(v) => updateContent('location', v)} />
                <SmallInput label="LinkedIn URL" value={selected.content?.linkedinUrl || ''} onChange={(v) => updateContent('linkedinUrl', v)} />
              </div>

              <div>
                <label className="mb-1 block text-[11px] font-semibold uppercase text-slate-500">Professional Summary</label>
                <textarea
                  rows={3}
                  value={selected.content?.summary || ''}
                  onChange={(e) => updateContent('summary', e.target.value)}
                  className="w-full rounded-xl border border-slate-200 px-3 py-2 text-sm outline-none focus:border-royal-500"
                />
              </div>

              <div>
                <label className="mb-1 block text-[11px] font-semibold uppercase text-slate-500">Technical Skills (comma-separated)</label>
                <input
                  type="text"
                  value={(selected.content?.technicalSkills || []).join(', ')}
                  onChange={(e) =>
                    updateContent(
                      'technicalSkills',
                      e.target.value.split(',').map((s) => s.trim()).filter(Boolean)
                    )
                  }
                  className="w-full rounded-xl border border-slate-200 px-3 py-2 text-sm outline-none focus:border-royal-500"
                />
              </div>
            </div>

            {/* Experience Section */}
            <div className="glass-card space-y-3 p-5">
              <div className="flex items-center justify-between">
                <h3 className="text-sm font-bold uppercase tracking-wide text-navy-900">Experience</h3>
                <button
                  type="button"
                  onClick={() => addListItem('experience', { jobTitle: '', company: '', duration: '', location: '', type: 'WORK', description: '' })}
                  className="text-xs font-semibold text-royal-600 hover:underline"
                >
                  + Add Role
                </button>
              </div>
              {(selected.content?.experience || []).map((exp, idx) => (
                <div key={idx} className="space-y-2 rounded-xl border border-slate-200 bg-ice-50/50 p-3">
                  <div className="flex justify-between gap-2">
                    <input
                      placeholder="Job Title"
                      value={exp.jobTitle || ''}
                      onChange={(e) => updateListItem('experience', idx, 'jobTitle', e.target.value)}
                      className="w-full rounded-lg border border-slate-200 bg-white px-2.5 py-1.5 text-xs font-semibold"
                    />
                    <button type="button" onClick={() => removeListItem('experience', idx)} className="text-slate-400 hover:text-rose-600">
                      <Trash2 className="h-4 w-4" />
                    </button>
                  </div>
                  <div className="grid grid-cols-2 gap-2">
                    <input placeholder="Company" value={exp.company || ''} onChange={(e) => updateListItem('experience', idx, 'company', e.target.value)} className="rounded-lg border border-slate-200 bg-white px-2.5 py-1.5 text-xs" />
                    <input placeholder="Duration" value={exp.duration || ''} onChange={(e) => updateListItem('experience', idx, 'duration', e.target.value)} className="rounded-lg border border-slate-200 bg-white px-2.5 py-1.5 text-xs" />
                  </div>
                  <textarea rows={2} placeholder="Impact bullets (one per line)" value={exp.description || ''} onChange={(e) => updateListItem('experience', idx, 'description', e.target.value)} className="w-full rounded-lg border border-slate-200 bg-white px-2.5 py-1.5 text-xs" />
                </div>
              ))}
            </div>

            {/* Projects Section */}
            <div className="glass-card space-y-3 p-5">
              <div className="flex items-center justify-between">
                <h3 className="text-sm font-bold uppercase tracking-wide text-navy-900">Projects</h3>
                <button
                  type="button"
                  onClick={() => addListItem('projects', { title: '', techStack: '', description: '', highlights: '' })}
                  className="text-xs font-semibold text-royal-600 hover:underline"
                >
                  + Add Project
                </button>
              </div>
              {(selected.content?.projects || []).map((proj, idx) => (
                <div key={idx} className="space-y-2 rounded-xl border border-slate-200 bg-ice-50/50 p-3">
                  <div className="flex justify-between gap-2">
                    <input placeholder="Project Title" value={proj.title || ''} onChange={(e) => updateListItem('projects', idx, 'title', e.target.value)} className="w-full rounded-lg border border-slate-200 bg-white px-2.5 py-1.5 text-xs font-semibold" />
                    <button type="button" onClick={() => removeListItem('projects', idx)} className="text-slate-400 hover:text-rose-600">
                      <Trash2 className="h-4 w-4" />
                    </button>
                  </div>
                  <input placeholder="Tech Stack" value={proj.techStack || ''} onChange={(e) => updateListItem('projects', idx, 'techStack', e.target.value)} className="w-full rounded-lg border border-slate-200 bg-white px-2.5 py-1.5 text-xs" />
                  <textarea rows={2} placeholder="Description" value={proj.description || ''} onChange={(e) => updateListItem('projects', idx, 'description', e.target.value)} className="w-full rounded-lg border border-slate-200 bg-white px-2.5 py-1.5 text-xs" />
                </div>
              ))}
            </div>

            {/* Education & Certifications */}
            <div className="glass-card space-y-3 p-5">
              <div className="flex items-center justify-between">
                <h3 className="text-sm font-bold uppercase tracking-wide text-navy-900">Education</h3>
                <button
                  type="button"
                  onClick={() => addListItem('education', { degree: '', institution: '', duration: '', grade: '' })}
                  className="text-xs font-semibold text-royal-600 hover:underline"
                >
                  + Add Degree
                </button>
              </div>
              {(selected.content?.education || []).map((edu, idx) => (
                <div key={idx} className="grid grid-cols-2 gap-2 rounded-xl border border-slate-200 bg-ice-50/50 p-3">
                  <input placeholder="Degree" value={edu.degree || ''} onChange={(e) => updateListItem('education', idx, 'degree', e.target.value)} className="rounded-lg border border-slate-200 bg-white px-2.5 py-1.5 text-xs font-semibold" />
                  <div className="flex gap-1">
                    <input placeholder="Institution" value={edu.institution || ''} onChange={(e) => updateListItem('education', idx, 'institution', e.target.value)} className="w-full rounded-lg border border-slate-200 bg-white px-2.5 py-1.5 text-xs" />
                    <button type="button" onClick={() => removeListItem('education', idx)} className="text-slate-400 hover:text-rose-600">
                      <Trash2 className="h-4 w-4" />
                    </button>
                  </div>
                  <input placeholder="Duration" value={edu.duration || ''} onChange={(e) => updateListItem('education', idx, 'duration', e.target.value)} className="rounded-lg border border-slate-200 bg-white px-2.5 py-1.5 text-xs" />
                  <input placeholder="Grade" value={edu.grade || ''} onChange={(e) => updateListItem('education', idx, 'grade', e.target.value)} className="rounded-lg border border-slate-200 bg-white px-2.5 py-1.5 text-xs" />
                </div>
              ))}
            </div>
          </div>

          {/* RIGHT: Live ATS Resume Preview */}
          <div className="xl:col-span-7">
            <div className="sticky top-20 rounded-2xl border border-slate-200 bg-white p-8 shadow-card">
              <ResumePreview template={selected.templateName} content={selected.content || {}} />
            </div>
          </div>
        </div>
      )}
    </div>
  );
}

function ResumePreview({ template, content }) {
  const isExecutive = template === 'EXECUTIVE_NAVY';
  const isIndigo = template === 'MODERN_INDIGO';
  const accentText = isIndigo ? 'text-indigo-600' : isExecutive ? 'text-navy-900' : 'text-slate-900';
  const contactItems = [content.email, content.phone, content.location, content.linkedinUrl, content.githubUrl].filter(Boolean);

  return (
    <div className="space-y-5 text-slate-800">
      {/* Header */}
      {isExecutive ? (
        <div className="rounded-xl bg-navy-900 p-6 text-white">
          <h2 className="text-2xl font-extrabold tracking-tight">{content.fullName || 'Your Name'}</h2>
          {content.headline && <p className="mt-1 text-sm text-blue-100">{content.headline}</p>}
          {contactItems.length > 0 && (
            <p className="mt-3 text-xs text-slate-200">{contactItems.join('  •  ')}</p>
          )}
        </div>
      ) : (
        <div className={`border-b-2 pb-4 ${isIndigo ? 'border-indigo-600' : 'border-slate-900'}`}>
          <h2 className={`text-2xl font-extrabold tracking-tight ${accentText}`}>{content.fullName || 'Your Name'}</h2>
          {content.headline && <p className="mt-1 text-sm font-medium text-slate-600">{content.headline}</p>}
          {contactItems.length > 0 && (
            <p className="mt-2 text-xs text-slate-500">{contactItems.join('  |  ')}</p>
          )}
        </div>
      )}

      {content.summary && (
        <PreviewSection title="Professional Summary" accentText={accentText}>
          <p className="text-sm leading-relaxed text-slate-700">{content.summary}</p>
        </PreviewSection>
      )}

      {(content.technicalSkills?.length > 0 || content.softSkills?.length > 0) && (
        <PreviewSection title="Skills" accentText={accentText}>
          {content.technicalSkills?.length > 0 && (
            <p className="text-sm text-slate-700">
              <span className="font-semibold text-slate-900">Technical: </span>
              {content.technicalSkills.join(', ')}
            </p>
          )}
          {content.softSkills?.length > 0 && (
            <p className="mt-1 text-sm text-slate-700">
              <span className="font-semibold text-slate-900">Soft Skills: </span>
              {content.softSkills.join(', ')}
            </p>
          )}
        </PreviewSection>
      )}

      {content.experience?.length > 0 && (
        <PreviewSection title="Experience" accentText={accentText}>
          <div className="space-y-3">
            {content.experience.map((exp, i) => (
              <div key={i}>
                <div className="flex flex-wrap items-baseline justify-between gap-2">
                  <p className="text-sm font-bold text-slate-900">
                    {exp.jobTitle} <span className="font-medium text-slate-600">— {exp.company}</span>
                  </p>
                  <span className="text-xs text-slate-500">{exp.duration}</span>
                </div>
                {exp.description && (
                  <ul className="mt-1 list-disc space-y-0.5 pl-5 text-xs leading-relaxed text-slate-700">
                    {exp.description.split(/\r?\n|;/).filter((l) => l.trim()).map((line, j) => (
                      <li key={j}>{line.trim()}</li>
                    ))}
                  </ul>
                )}
              </div>
            ))}
          </div>
        </PreviewSection>
      )}

      {content.projects?.length > 0 && (
        <PreviewSection title="Projects" accentText={accentText}>
          <div className="space-y-3">
            {content.projects.map((p, i) => (
              <div key={i}>
                <p className="text-sm font-bold text-slate-900">
                  {p.title}
                  {p.techStack && <span className="ml-2 text-xs font-medium text-indigo-600">({p.techStack})</span>}
                </p>
                {p.description && <p className="mt-0.5 text-xs leading-relaxed text-slate-700">{p.description}</p>}
                {p.highlights && <p className="mt-0.5 text-xs text-slate-600">• {p.highlights}</p>}
              </div>
            ))}
          </div>
        </PreviewSection>
      )}

      {content.education?.length > 0 && (
        <PreviewSection title="Education" accentText={accentText}>
          <div className="space-y-2">
            {content.education.map((edu, i) => (
              <div key={i} className="flex flex-wrap items-baseline justify-between gap-2">
                <div>
                  <p className="text-sm font-bold text-slate-900">{edu.degree}</p>
                  <p className="text-xs text-slate-600">{edu.institution}</p>
                </div>
                <span className="text-xs text-slate-500">
                  {edu.duration}{edu.grade ? ` • ${edu.grade}` : ''}
                </span>
              </div>
            ))}
          </div>
        </PreviewSection>
      )}

      {content.certifications?.length > 0 && (
        <PreviewSection title="Certifications" accentText={accentText}>
          <ul className="list-disc space-y-1 pl-5 text-xs text-slate-700">
            {content.certifications.map((c, i) => (
              <li key={i}>
                <span className="font-semibold text-slate-900">{c.name}</span>
                {c.issuer ? ` — ${c.issuer}` : ''}
                {c.issueDate ? ` (${c.issueDate})` : ''}
              </li>
            ))}
          </ul>
        </PreviewSection>
      )}

      {content.achievements && (
        <PreviewSection title="Achievements" accentText={accentText}>
          <p className="text-xs leading-relaxed text-slate-700">{content.achievements}</p>
        </PreviewSection>
      )}
    </div>
  );
}

function PreviewSection({ title, accentText, children }) {
  return (
    <div>
      <h3 className={`border-b border-slate-200 pb-1 text-xs font-bold uppercase tracking-wider ${accentText}`}>
        {title}
      </h3>
      <div className="mt-2">{children}</div>
    </div>
  );
}

function SmallInput({ label, value, onChange }) {
  return (
    <div>
      <label className="mb-1 block text-[11px] font-semibold uppercase text-slate-500">{label}</label>
      <input
        type="text"
        value={value}
        onChange={(e) => onChange(e.target.value)}
        className="w-full rounded-xl border border-slate-200 px-3 py-2 text-xs text-navy-900 outline-none focus:border-royal-500"
      />
    </div>
  );
}
