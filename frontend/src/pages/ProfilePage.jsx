import React, { useEffect, useState } from 'react';
import {
  User,
  GraduationCap,
  Code2,
  FolderGit2,
  Briefcase,
  Award,
  Save,
  Plus,
  Trash2,
  Edit3,
  CheckCircle2,
  AlertCircle,
} from 'lucide-react';
import axiosClient from '../api/axiosClient';
import { useAuth } from '../context/AuthContext';

const TABS = [
  { id: 'basic', label: 'Basic & Objective', icon: User },
  { id: 'education', label: 'Education', icon: GraduationCap },
  { id: 'skills', label: 'Technical Skills', icon: Code2 },
  { id: 'projects', label: 'Projects', icon: FolderGit2 },
  { id: 'experience', label: 'Experience & Internships', icon: Briefcase },
  { id: 'certifications', label: 'Certifications', icon: Award },
];

export default function ProfilePage() {
  const { refreshUser } = useAuth();
  const [activeTab, setActiveTab] = useState('basic');
  const [loading, setLoading] = useState(true);
  const [banner, setBanner] = useState({ type: '', text: '' });

  const [basic, setBasic] = useState({
    fullName: '',
    email: '',
    phone: '',
    location: '',
    linkedinUrl: '',
    githubUrl: '',
    portfolioUrl: '',
    headline: '',
    careerObjective: '',
    targetJobRole: '',
    experienceLevel: 'FRESHER',
    softSkills: '',
    achievements: '',
    careerInterests: '',
    profileCompletion: 0,
  });

  const [education, setEducation] = useState([]);
  const [skills, setSkills] = useState([]);
  const [catalog, setCatalog] = useState([]);
  const [projects, setProjects] = useState([]);
  const [experience, setExperience] = useState([]);
  const [certifications, setCertifications] = useState([]);

  // Form states
  const [eduForm, setEduForm] = useState({ id: null, institution: '', degree: '', fieldOfStudy: '', startYear: '', endYear: '', grade: '', description: '' });
  const [skillForm, setSkillForm] = useState({ name: '', category: 'TECHNICAL', proficiency: 'INTERMEDIATE', yearsOfExperience: 1 });
  const [projForm, setProjForm] = useState({ id: null, title: '', techStack: '', roleTitle: '', projectUrl: '', repoUrl: '', startDate: '', endDate: '', description: '', highlights: '' });
  const [expForm, setExpForm] = useState({ id: null, type: 'INTERNSHIP', company: '', jobTitle: '', location: '', startDate: '', endDate: '', current: false, description: '' });
  const [certForm, setCertForm] = useState({ id: null, name: '', issuingOrganization: '', issueDate: '', expiryDate: '', credentialId: '', credentialUrl: '' });

  const loadProfile = async () => {
    try {
      const [profRes, catRes] = await Promise.all([
        axiosClient.get('/profile'),
        axiosClient.get('/profile/skills/catalog'),
      ]);
      const data = profRes.data.data;
      setBasic(data.basicProfile || {});
      setEducation(data.education || []);
      setSkills(data.skills || []);
      setProjects(data.projects || []);
      setExperience(data.experience || []);
      setCertifications(data.certifications || []);
      setCatalog(catRes.data.data || []);
    } catch (err) {
      setBanner({ type: 'error', text: err.response?.data?.message || 'Failed to load profile.' });
    } finally {
      setLoading(false);
    }
  };

  useEffect(() => {
    loadProfile();
  }, []);

  const notify = (type, text) => {
    setBanner({ type, text });
    setTimeout(() => setBanner({ type: '', text: '' }), 4000);
  };

  const handleSaveBasic = async (e) => {
    e.preventDefault();
    try {
      const res = await axiosClient.put('/profile/basic', basic);
      setBasic(res.data.data);
      await refreshUser();
      notify('success', 'Basic profile & career details saved.');
    } catch (err) {
      notify('error', err.response?.data?.message || 'Could not update basic profile.');
    }
  };

  // Education handlers
  const handleSaveEdu = async (e) => {
    e.preventDefault();
    try {
      if (eduForm.id) {
        await axiosClient.put(`/profile/education/${eduForm.id}`, eduForm);
        notify('success', 'Education entry updated.');
      } else {
        await axiosClient.post('/profile/education', eduForm);
        notify('success', 'Education entry added.');
      }
      setEduForm({ id: null, institution: '', degree: '', fieldOfStudy: '', startYear: '', endYear: '', grade: '', description: '' });
      await loadProfile();
      await refreshUser();
    } catch (err) {
      notify('error', err.response?.data?.message || 'Failed to save education.');
    }
  };

  const handleDeleteEdu = async (id) => {
    await axiosClient.delete(`/profile/education/${id}`);
    await loadProfile();
    await refreshUser();
    notify('success', 'Education entry removed.');
  };

  // Skill handlers
  const handleSaveSkill = async (e) => {
    e.preventDefault();
    try {
      await axiosClient.post('/profile/skills', skillForm);
      setSkillForm({ name: '', category: 'TECHNICAL', proficiency: 'INTERMEDIATE', yearsOfExperience: 1 });
      await loadProfile();
      await refreshUser();
      notify('success', 'Technical skill saved.');
    } catch (err) {
      notify('error', err.response?.data?.message || 'Failed to save skill.');
    }
  };

  const handleDeleteSkill = async (id) => {
    await axiosClient.delete(`/profile/skills/${id}`);
    await loadProfile();
    await refreshUser();
    notify('success', 'Skill removed.');
  };

  // Project handlers
  const handleSaveProject = async (e) => {
    e.preventDefault();
    try {
      if (projForm.id) {
        await axiosClient.put(`/profile/projects/${projForm.id}`, projForm);
        notify('success', 'Project updated.');
      } else {
        await axiosClient.post('/profile/projects', projForm);
        notify('success', 'Project added.');
      }
      setProjForm({ id: null, title: '', techStack: '', roleTitle: '', projectUrl: '', repoUrl: '', startDate: '', endDate: '', description: '', highlights: '' });
      await loadProfile();
      await refreshUser();
    } catch (err) {
      notify('error', err.response?.data?.message || 'Failed to save project.');
    }
  };

  const handleDeleteProject = async (id) => {
    await axiosClient.delete(`/profile/projects/${id}`);
    await loadProfile();
    await refreshUser();
    notify('success', 'Project removed.');
  };

  // Experience handlers
  const handleSaveExp = async (e) => {
    e.preventDefault();
    try {
      if (expForm.id) {
        await axiosClient.put(`/profile/experience/${expForm.id}`, expForm);
        notify('success', 'Experience updated.');
      } else {
        await axiosClient.post('/profile/experience', expForm);
        notify('success', 'Experience added.');
      }
      setExpForm({ id: null, type: 'INTERNSHIP', company: '', jobTitle: '', location: '', startDate: '', endDate: '', current: false, description: '' });
      await loadProfile();
      await refreshUser();
    } catch (err) {
      notify('error', err.response?.data?.message || 'Failed to save experience.');
    }
  };

  const handleDeleteExp = async (id) => {
    await axiosClient.delete(`/profile/experience/${id}`);
    await loadProfile();
    await refreshUser();
    notify('success', 'Experience removed.');
  };

  // Certification handlers
  const handleSaveCert = async (e) => {
    e.preventDefault();
    try {
      if (certForm.id) {
        await axiosClient.put(`/profile/certifications/${certForm.id}`, certForm);
        notify('success', 'Certification updated.');
      } else {
        await axiosClient.post('/profile/certifications', certForm);
        notify('success', 'Certification added.');
      }
      setCertForm({ id: null, name: '', issuingOrganization: '', issueDate: '', expiryDate: '', credentialId: '', credentialUrl: '' });
      await loadProfile();
      await refreshUser();
    } catch (err) {
      notify('error', err.response?.data?.message || 'Failed to save certification.');
    }
  };

  const handleDeleteCert = async (id) => {
    await axiosClient.delete(`/profile/certifications/${id}`);
    await loadProfile();
    await refreshUser();
    notify('success', 'Certification removed.');
  };

  if (loading) {
    return <div className="p-8 text-center text-sm text-slate-500">Loading profile builder...</div>;
  }

  return (
    <div className="space-y-6">
      {/* Header + Completion Bar */}
      <div className="glass-card flex flex-col justify-between gap-4 p-6 sm:flex-row sm:items-center">
        <div>
          <h1 className="text-2xl font-bold text-navy-900">Professional Profile Builder</h1>
          <p className="text-sm text-slate-500">
            Keep your qualifications, skills, projects, and experience updated to power AI resumes &amp; career roadmaps.
          </p>
        </div>
        <div className="min-w-[220px] rounded-xl bg-ice-50 p-4 border border-ice-100">
          <div className="flex items-center justify-between text-xs font-semibold text-navy-900">
            <span>Profile Completion</span>
            <span className="text-royal-600">{basic.profileCompletion ?? 0}%</span>
          </div>
          <div className="mt-2 h-2.5 w-full overflow-hidden rounded-full bg-slate-200">
            <div
              className="h-full rounded-full bg-gradient-to-r from-royal-600 via-indigo-600 to-accent-purple transition-all duration-300"
              style={{ width: `${basic.profileCompletion ?? 0}%` }}
            />
          </div>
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

      {/* Section Tabs */}
      <div className="flex flex-wrap gap-2">
        {TABS.map((t) => {
          const Icon = t.icon;
          const active = activeTab === t.id;
          return (
            <button
              key={t.id}
              type="button"
              onClick={() => setActiveTab(t.id)}
              className={`inline-flex items-center gap-2 rounded-xl px-4 py-2.5 text-sm font-semibold transition ${
                active
                  ? 'gradient-navy text-white shadow'
                  : 'border border-slate-200 bg-white text-slate-700 hover:border-royal-500 hover:text-royal-600'
              }`}
            >
              <Icon className="h-4 w-4" />
              {t.label}
            </button>
          );
        })}
      </div>

      {/* TAB 1: BASIC INFO */}
      {activeTab === 'basic' && (
        <form onSubmit={handleSaveBasic} className="glass-card space-y-6 p-6">
          <div className="grid gap-4 sm:grid-cols-2 lg:grid-cols-3">
            <InputField label="Full Name" value={basic.fullName || ''} onChange={(v) => setBasic({ ...basic, fullName: v })} required />
            <InputField label="Contact Email" type="email" value={basic.email || ''} onChange={(v) => setBasic({ ...basic, email: v })} required />
            <InputField label="Phone Number" value={basic.phone || ''} onChange={(v) => setBasic({ ...basic, phone: v })} placeholder="+91 98765 43210" />
            <InputField label="Location" value={basic.location || ''} onChange={(v) => setBasic({ ...basic, location: v })} placeholder="Bengaluru, India" />
            <InputField label="Target Job Role" value={basic.targetJobRole || ''} onChange={(v) => setBasic({ ...basic, targetJobRole: v })} placeholder="Full Stack Java Developer" />
            <div>
              <label className="mb-1 block text-xs font-semibold uppercase text-slate-600">Experience Level</label>
              <select
                value={basic.experienceLevel || 'FRESHER'}
                onChange={(e) => setBasic({ ...basic, experienceLevel: e.target.value })}
                className="w-full rounded-xl border border-slate-200 bg-white px-3.5 py-2.5 text-sm outline-none focus:border-royal-500"
              >
                <option value="STUDENT">Student</option>
                <option value="FRESHER">Fresher / Graduate</option>
                <option value="JUNIOR">Junior (1-2 yrs)</option>
                <option value="MID">Mid-Level (3-5 yrs)</option>
                <option value="SENIOR">Senior (5+ yrs)</option>
              </select>
            </div>
            <InputField label="LinkedIn URL" value={basic.linkedinUrl || ''} onChange={(v) => setBasic({ ...basic, linkedinUrl: v })} placeholder="https://linkedin.com/in/..." />
            <InputField label="GitHub URL" value={basic.githubUrl || ''} onChange={(v) => setBasic({ ...basic, githubUrl: v })} placeholder="https://github.com/..." />
            <InputField label="Portfolio URL" value={basic.portfolioUrl || ''} onChange={(v) => setBasic({ ...basic, portfolioUrl: v })} placeholder="https://..." />
          </div>

          <InputField label="Professional Headline" value={basic.headline || ''} onChange={(v) => setBasic({ ...basic, headline: v })} placeholder="Java & React Full Stack Engineer | Spring Boot | Cloud Enthusiast" />

          <TextAreaField label="Career Objective / Professional Summary" value={basic.careerObjective || ''} onChange={(v) => setBasic({ ...basic, careerObjective: v })} rows={3} placeholder="Concise career summary highlighting your core stack and role goals..." />

          <div className="grid gap-4 md:grid-cols-3">
            <TextAreaField label="Soft Skills (comma-separated)" value={basic.softSkills || ''} onChange={(v) => setBasic({ ...basic, softSkills: v })} rows={3} placeholder="Communication, Teamwork, Leadership, Problem Solving" />
            <TextAreaField label="Achievements & Awards" value={basic.achievements || ''} onChange={(v) => setBasic({ ...basic, achievements: v })} rows={3} placeholder="Hackathon winner, Dean's list, Open-source contributor..." />
            <TextAreaField label="Career Interests" value={basic.careerInterests || ''} onChange={(v) => setBasic({ ...basic, careerInterests: v })} rows={3} placeholder="Distributed Systems, AI Engineering, Cloud Architecture" />
          </div>

          <div className="flex justify-end">
            <button type="submit" className="gradient-navy inline-flex items-center gap-2 rounded-xl px-6 py-2.5 text-sm font-semibold text-white shadow hover:opacity-95">
              <Save className="h-4 w-4" /> Save Profile Details
            </button>
          </div>
        </form>
      )}

      {/* TAB 2: EDUCATION */}
      {activeTab === 'education' && (
        <div className="grid gap-6 lg:grid-cols-5">
          <form onSubmit={handleSaveEdu} className="glass-card space-y-4 p-6 lg:col-span-2">
            <h2 className="text-lg font-bold text-navy-900">{eduForm.id ? 'Edit Education' : 'Add Education'}</h2>
            <InputField label="Institution" required value={eduForm.institution} onChange={(v) => setEduForm({ ...eduForm, institution: v })} placeholder="IIT / NIT / University Name" />
            <InputField label="Degree" required value={eduForm.degree} onChange={(v) => setEduForm({ ...eduForm, degree: v })} placeholder="B.Tech / B.E. / MCA" />
            <InputField label="Field of Study" value={eduForm.fieldOfStudy} onChange={(v) => setEduForm({ ...eduForm, fieldOfStudy: v })} placeholder="Computer Science & Engineering" />
            <div className="grid grid-cols-3 gap-3">
              <InputField label="Start Year" value={eduForm.startYear} onChange={(v) => setEduForm({ ...eduForm, startYear: v })} placeholder="2021" />
              <InputField label="End Year" value={eduForm.endYear} onChange={(v) => setEduForm({ ...eduForm, endYear: v })} placeholder="2025" />
              <InputField label="GPA / %" value={eduForm.grade} onChange={(v) => setEduForm({ ...eduForm, grade: v })} placeholder="8.8 CGPA" />
            </div>
            <TextAreaField label="Coursework / Highlights" value={eduForm.description} onChange={(v) => setEduForm({ ...eduForm, description: v })} rows={2} />
            <div className="flex gap-2">
              <button type="submit" className="gradient-navy inline-flex items-center gap-2 rounded-xl px-5 py-2.5 text-sm font-semibold text-white">
                <Plus className="h-4 w-4" /> {eduForm.id ? 'Update' : 'Add Education'}
              </button>
              {eduForm.id && (
                <button type="button" onClick={() => setEduForm({ id: null, institution: '', degree: '', fieldOfStudy: '', startYear: '', endYear: '', grade: '', description: '' })} className="rounded-xl border border-slate-200 px-4 py-2 text-sm">
                  Cancel
                </button>
              )}
            </div>
          </form>

          <div className="space-y-3 lg:col-span-3">
            {education.length === 0 ? (
              <EmptyCard text="No education records added yet." />
            ) : (
              education.map((e) => (
                <div key={e.id} className="glass-card flex items-start justify-between gap-4 p-5">
                  <div>
                    <h3 className="font-bold text-navy-900">{e.degree}{e.fieldOfStudy ? ` in ${e.fieldOfStudy}` : ''}</h3>
                    <p className="text-sm font-medium text-royal-600">{e.institution}</p>
                    <p className="mt-1 text-xs text-slate-500">
                      {e.startYear || '?'} – {e.endYear || 'Present'} {e.grade ? `• Grade: ${e.grade}` : ''}
                    </p>
                    {e.description && <p className="mt-2 text-sm text-slate-600">{e.description}</p>}
                  </div>
                  <div className="flex gap-2">
                    <button type="button" onClick={() => setEduForm(e)} className="rounded-lg p-2 text-slate-500 hover:bg-ice-100 hover:text-royal-600">
                      <Edit3 className="h-4 w-4" />
                    </button>
                    <button type="button" onClick={() => handleDeleteEdu(e.id)} className="rounded-lg p-2 text-slate-500 hover:bg-rose-50 hover:text-rose-600">
                      <Trash2 className="h-4 w-4" />
                    </button>
                  </div>
                </div>
              ))
            )}
          </div>
        </div>
      )}

      {/* TAB 3: TECHNICAL SKILLS */}
      {activeTab === 'skills' && (
        <div className="grid gap-6 lg:grid-cols-5">
          <form onSubmit={handleSaveSkill} className="glass-card space-y-4 p-6 lg:col-span-2">
            <h2 className="text-lg font-bold text-navy-900">Add Technical Skill</h2>
            <div>
              <label className="mb-1 block text-xs font-semibold uppercase text-slate-600">Skill Name</label>
              <input
                type="text"
                required
                list="skill-catalog-list"
                value={skillForm.name}
                onChange={(e) => setSkillForm({ ...skillForm, name: e.target.value })}
                placeholder="e.g. Java, React.js, Docker"
                className="w-full rounded-xl border border-slate-200 px-3.5 py-2.5 text-sm outline-none focus:border-royal-500"
              />
              <datalist id="skill-catalog-list">
                {catalog.map((c) => (
                  <option key={c.id} value={c.name} />
                ))}
              </datalist>
            </div>

            <div className="grid grid-cols-2 gap-3">
              <div>
                <label className="mb-1 block text-xs font-semibold uppercase text-slate-600">Proficiency</label>
                <select
                  value={skillForm.proficiency}
                  onChange={(e) => setSkillForm({ ...skillForm, proficiency: e.target.value })}
                  className="w-full rounded-xl border border-slate-200 bg-white px-3 py-2.5 text-sm"
                >
                  <option value="BEGINNER">Beginner</option>
                  <option value="INTERMEDIATE">Intermediate</option>
                  <option value="ADVANCED">Advanced</option>
                </select>
              </div>
              <InputField label="Years Exp." type="number" step="0.5" min="0" value={skillForm.yearsOfExperience} onChange={(v) => setSkillForm({ ...skillForm, yearsOfExperience: v })} />
            </div>

            <div>
              <label className="mb-1 block text-xs font-semibold uppercase text-slate-600">Category</label>
              <select
                value={skillForm.category}
                onChange={(e) => setSkillForm({ ...skillForm, category: e.target.value })}
                className="w-full rounded-xl border border-slate-200 bg-white px-3 py-2.5 text-sm"
              >
                <option value="PROGRAMMING">Programming Language</option>
                <option value="FRAMEWORK">Framework / Library</option>
                <option value="DATABASE">Database</option>
                <option value="CLOUD">Cloud</option>
                <option value="DEVOPS">DevOps</option>
                <option value="DATA_AI">Data / AI / ML</option>
                <option value="SECURITY">Security</option>
                <option value="DESIGN">UI / UX Design</option>
                <option value="TECHNICAL">Other Technical</option>
              </select>
            </div>

            <button type="submit" className="gradient-navy inline-flex items-center gap-2 rounded-xl px-5 py-2.5 text-sm font-semibold text-white">
              <Plus className="h-4 w-4" /> Save Skill
            </button>
          </form>

          <div className="glass-card p-6 lg:col-span-3">
            <h2 className="mb-4 text-lg font-bold text-navy-900">Your Technical Stack ({skills.length})</h2>
            {skills.length === 0 ? (
              <p className="text-sm text-slate-500">No technical skills added yet. Add your core skills on the left.</p>
            ) : (
              <div className="flex flex-wrap gap-3">
                {skills.map((s) => (
                  <div
                    key={s.id}
                    className="flex items-center gap-3 rounded-xl border border-slate-200 bg-ice-50 px-4 py-2.5"
                  >
                    <div>
                      <p className="text-sm font-bold text-navy-900">{s.name}</p>
                      <p className="text-[11px] font-medium text-indigo-600">
                        {s.proficiency} &middot; {s.yearsOfExperience || 0} yrs
                      </p>
                    </div>
                    <button type="button" onClick={() => handleDeleteSkill(s.id)} className="text-slate-400 hover:text-rose-600">
                      <Trash2 className="h-4 w-4" />
                    </button>
                  </div>
                ))}
              </div>
            )}
          </div>
        </div>
      )}

      {/* TAB 4: PROJECTS */}
      {activeTab === 'projects' && (
        <div className="grid gap-6 lg:grid-cols-5">
          <form onSubmit={handleSaveProject} className="glass-card space-y-4 p-6 lg:col-span-2">
            <h2 className="text-lg font-bold text-navy-900">{projForm.id ? 'Edit Project' : 'Add Project'}</h2>
            <InputField label="Project Title" required value={projForm.title} onChange={(v) => setProjForm({ ...projForm, title: v })} placeholder="VidyaGuide AI Platform" />
            <InputField label="Tech Stack" value={projForm.techStack} onChange={(v) => setProjForm({ ...projForm, techStack: v })} placeholder="Java, Spring Boot, React, MySQL" />
            <InputField label="Your Role" value={projForm.roleTitle} onChange={(v) => setProjForm({ ...projForm, roleTitle: v })} placeholder="Lead Backend Developer" />
            <div className="grid grid-cols-2 gap-3">
              <InputField label="Live URL" value={projForm.projectUrl} onChange={(v) => setProjForm({ ...projForm, projectUrl: v })} />
              <InputField label="GitHub Repo" value={projForm.repoUrl} onChange={(v) => setProjForm({ ...projForm, repoUrl: v })} />
            </div>
            <TextAreaField label="Project Description & Impact" value={projForm.description} onChange={(v) => setProjForm({ ...projForm, description: v })} rows={3} />
            <TextAreaField label="Key Bullet Highlights" value={projForm.highlights} onChange={(v) => setProjForm({ ...projForm, highlights: v })} rows={2} placeholder="Reduced latency by 35%; integrated JWT security..." />
            <div className="flex gap-2">
              <button type="submit" className="gradient-navy inline-flex items-center gap-2 rounded-xl px-5 py-2.5 text-sm font-semibold text-white">
                <Plus className="h-4 w-4" /> {projForm.id ? 'Update' : 'Add Project'}
              </button>
              {projForm.id && (
                <button type="button" onClick={() => setProjForm({ id: null, title: '', techStack: '', roleTitle: '', projectUrl: '', repoUrl: '', startDate: '', endDate: '', description: '', highlights: '' })} className="rounded-xl border border-slate-200 px-4 py-2 text-sm">
                  Cancel
                </button>
              )}
            </div>
          </form>

          <div className="space-y-3 lg:col-span-3">
            {projects.length === 0 ? (
              <EmptyCard text="No projects added yet." />
            ) : (
              projects.map((p) => (
                <div key={p.id} className="glass-card flex items-start justify-between gap-4 p-5">
                  <div>
                    <h3 className="font-bold text-navy-900">{p.title}</h3>
                    {p.techStack && <p className="text-xs font-semibold text-indigo-600">{p.techStack}</p>}
                    {p.description && <p className="mt-2 text-sm text-slate-600">{p.description}</p>}
                    {p.highlights && <p className="mt-1 text-xs text-slate-500">{p.highlights}</p>}
                  </div>
                  <div className="flex gap-2">
                    <button type="button" onClick={() => setProjForm(p)} className="rounded-lg p-2 text-slate-500 hover:bg-ice-100 hover:text-royal-600">
                      <Edit3 className="h-4 w-4" />
                    </button>
                    <button type="button" onClick={() => handleDeleteProject(p.id)} className="rounded-lg p-2 text-slate-500 hover:bg-rose-50 hover:text-rose-600">
                      <Trash2 className="h-4 w-4" />
                    </button>
                  </div>
                </div>
              ))
            )}
          </div>
        </div>
      )}

      {/* TAB 5: EXPERIENCE & INTERNSHIPS */}
      {activeTab === 'experience' && (
        <div className="grid gap-6 lg:grid-cols-5">
          <form onSubmit={handleSaveExp} className="glass-card space-y-4 p-6 lg:col-span-2">
            <h2 className="text-lg font-bold text-navy-900">{expForm.id ? 'Edit Experience' : 'Add Experience / Internship'}</h2>
            <div>
              <label className="mb-1 block text-xs font-semibold uppercase text-slate-600">Type</label>
              <select
                value={expForm.type}
                onChange={(e) => setExpForm({ ...expForm, type: e.target.value })}
                className="w-full rounded-xl border border-slate-200 bg-white px-3.5 py-2.5 text-sm"
              >
                <option value="INTERNSHIP">Internship</option>
                <option value="WORK">Full-Time / Work Experience</option>
              </select>
            </div>
            <InputField label="Company / Organization" required value={expForm.company} onChange={(v) => setExpForm({ ...expForm, company: v })} />
            <InputField label="Job Title / Role" required value={expForm.jobTitle} onChange={(v) => setExpForm({ ...expForm, jobTitle: v })} />
            <InputField label="Location" value={expForm.location} onChange={(v) => setExpForm({ ...expForm, location: v })} />
            <div className="grid grid-cols-2 gap-3">
              <InputField label="Start Date" value={expForm.startDate} onChange={(v) => setExpForm({ ...expForm, startDate: v })} placeholder="May 2024" />
              <InputField label="End Date" value={expForm.current ? 'Present' : expForm.endDate} disabled={expForm.current} onChange={(v) => setExpForm({ ...expForm, endDate: v })} placeholder="Aug 2024" />
            </div>
            <label className="flex items-center gap-2 text-sm text-slate-700">
              <input type="checkbox" checked={expForm.current} onChange={(e) => setExpForm({ ...expForm, current: e.target.checked })} />
              Currently working here
            </label>
            <TextAreaField label="Responsibilities & Achievements" value={expForm.description} onChange={(v) => setExpForm({ ...expForm, description: v })} rows={3} />
            <div className="flex gap-2">
              <button type="submit" className="gradient-navy inline-flex items-center gap-2 rounded-xl px-5 py-2.5 text-sm font-semibold text-white">
                <Plus className="h-4 w-4" /> {expForm.id ? 'Update' : 'Add Experience'}
              </button>
              {expForm.id && (
                <button type="button" onClick={() => setExpForm({ id: null, type: 'INTERNSHIP', company: '', jobTitle: '', location: '', startDate: '', endDate: '', current: false, description: '' })} className="rounded-xl border border-slate-200 px-4 py-2 text-sm">
                  Cancel
                </button>
              )}
            </div>
          </form>

          <div className="space-y-3 lg:col-span-3">
            {experience.length === 0 ? (
              <EmptyCard text="No internships or work experience added yet." />
            ) : (
              experience.map((exp) => (
                <div key={exp.id} className="glass-card flex items-start justify-between gap-4 p-5">
                  <div>
                    <span className="inline-block rounded-full bg-ice-100 px-2.5 py-0.5 text-[11px] font-semibold text-royal-600">
                      {exp.type}
                    </span>
                    <h3 className="mt-1 font-bold text-navy-900">{exp.jobTitle}</h3>
                    <p className="text-sm font-medium text-indigo-600">{exp.company}{exp.location ? ` • ${exp.location}` : ''}</p>
                    <p className="text-xs text-slate-500">{exp.startDate} – {exp.current ? 'Present' : exp.endDate}</p>
                    {exp.description && <p className="mt-2 text-sm text-slate-600">{exp.description}</p>}
                  </div>
                  <div className="flex gap-2">
                    <button type="button" onClick={() => setExpForm(exp)} className="rounded-lg p-2 text-slate-500 hover:bg-ice-100 hover:text-royal-600">
                      <Edit3 className="h-4 w-4" />
                    </button>
                    <button type="button" onClick={() => handleDeleteExp(exp.id)} className="rounded-lg p-2 text-slate-500 hover:bg-rose-50 hover:text-rose-600">
                      <Trash2 className="h-4 w-4" />
                    </button>
                  </div>
                </div>
              ))
            )}
          </div>
        </div>
      )}

      {/* TAB 6: CERTIFICATIONS */}
      {activeTab === 'certifications' && (
        <div className="grid gap-6 lg:grid-cols-5">
          <form onSubmit={handleSaveCert} className="glass-card space-y-4 p-6 lg:col-span-2">
            <h2 className="text-lg font-bold text-navy-900">{certForm.id ? 'Edit Certification' : 'Add Certification'}</h2>
            <InputField label="Certification Name" required value={certForm.name} onChange={(v) => setCertForm({ ...certForm, name: v })} placeholder="AWS Certified Cloud Practitioner" />
            <InputField label="Issuing Organization" required value={certForm.issuingOrganization} onChange={(v) => setCertForm({ ...certForm, issuingOrganization: v })} placeholder="Amazon Web Services" />
            <div className="grid grid-cols-2 gap-3">
              <InputField label="Issue Date" value={certForm.issueDate} onChange={(v) => setCertForm({ ...certForm, issueDate: v })} placeholder="Jan 2025" />
              <InputField label="Credential ID" value={certForm.credentialId} onChange={(v) => setCertForm({ ...certForm, credentialId: v })} />
            </div>
            <InputField label="Credential URL" value={certForm.credentialUrl} onChange={(v) => setCertForm({ ...certForm, credentialUrl: v })} />
            <div className="flex gap-2">
              <button type="submit" className="gradient-navy inline-flex items-center gap-2 rounded-xl px-5 py-2.5 text-sm font-semibold text-white">
                <Plus className="h-4 w-4" /> {certForm.id ? 'Update' : 'Add Certification'}
              </button>
              {certForm.id && (
                <button type="button" onClick={() => setCertForm({ id: null, name: '', issuingOrganization: '', issueDate: '', expiryDate: '', credentialId: '', credentialUrl: '' })} className="rounded-xl border border-slate-200 px-4 py-2 text-sm">
                  Cancel
                </button>
              )}
            </div>
          </form>

          <div className="space-y-3 lg:col-span-3">
            {certifications.length === 0 ? (
              <EmptyCard text="No certifications added yet." />
            ) : (
              certifications.map((c) => (
                <div key={c.id} className="glass-card flex items-start justify-between gap-4 p-5">
                  <div>
                    <h3 className="font-bold text-navy-900">{c.name}</h3>
                    <p className="text-sm font-medium text-royal-600">{c.issuingOrganization}</p>
                    <p className="mt-1 text-xs text-slate-500">
                      {c.issueDate ? `Issued: ${c.issueDate}` : ''} {c.credentialId ? `• ID: ${c.credentialId}` : ''}
                    </p>
                  </div>
                  <div className="flex gap-2">
                    <button type="button" onClick={() => setCertForm(c)} className="rounded-lg p-2 text-slate-500 hover:bg-ice-100 hover:text-royal-600">
                      <Edit3 className="h-4 w-4" />
                    </button>
                    <button type="button" onClick={() => handleDeleteCert(c.id)} className="rounded-lg p-2 text-slate-500 hover:bg-rose-50 hover:text-rose-600">
                      <Trash2 className="h-4 w-4" />
                    </button>
                  </div>
                </div>
              ))
            )}
          </div>
        </div>
      )}
    </div>
  );
}

function InputField({ label, value, onChange, type = 'text', required = false, placeholder = '', disabled = false, step, min }) {
  return (
    <div>
      <label className="mb-1 block text-xs font-semibold uppercase text-slate-600">{label}</label>
      <input
        type={type}
        required={required}
        disabled={disabled}
        step={step}
        min={min}
        value={value}
        placeholder={placeholder}
        onChange={(e) => onChange(e.target.value)}
        className="w-full rounded-xl border border-slate-200 bg-white px-3.5 py-2.5 text-sm text-navy-900 outline-none transition focus:border-royal-500 focus:ring-2 focus:ring-royal-500/20 disabled:bg-slate-100"
      />
    </div>
  );
}

function TextAreaField({ label, value, onChange, rows = 3, placeholder = '' }) {
  return (
    <div>
      <label className="mb-1 block text-xs font-semibold uppercase text-slate-600">{label}</label>
      <textarea
        rows={rows}
        value={value}
        placeholder={placeholder}
        onChange={(e) => onChange(e.target.value)}
        className="w-full rounded-xl border border-slate-200 bg-white px-3.5 py-2.5 text-sm text-navy-900 outline-none transition focus:border-royal-500 focus:ring-2 focus:ring-royal-500/20"
      />
    </div>
  );
}

function EmptyCard({ text }) {
  return (
    <div className="glass-card p-8 text-center text-sm text-slate-500">
      {text}
    </div>
  );
}
