import { useMemo, useState } from 'react';
import { THEORY_LIBRARY } from '../data/catalog';
import { t } from '../data/strings';
import { computeDaysUntilEventIst } from '../lib/storage';

export function TheoryLibraryScreen({ isTamil }) {
  const [query, setQuery] = useState('');
  const [cat, setCat] = useState('All');

  const categories = useMemo(() => ['All', ...new Set(THEORY_LIBRARY.map((e) => e.category))], []);
  const items = useMemo(() => {
    const q = query.trim().toLowerCase();
    return THEORY_LIBRARY.filter((e) => {
      const catOk = cat === 'All' || e.category === cat;
      const textOk =
        !q ||
        e.titleEn.toLowerCase().includes(q) ||
        e.titleTa.toLowerCase().includes(q) ||
        e.formula.toLowerCase().includes(q) ||
        e.summaryEn.toLowerCase().includes(q);
      return catOk && textOk;
    });
  }, [query, cat]);

  return (
    <div className="stack-lg">
      <div>
        <h1 className="section-title">{t('nav_library', isTamil)}</h1>
        <p className="section-sub">Core equations, derivations, and scientific references</p>
      </div>

      <input
        type="search"
        className="input"
        style={{ maxWidth: 460 }}
        placeholder={t('search_placeholder', isTamil)}
        value={query}
        onChange={(e) => setQuery(e.target.value)}
      />

      <div className="chips">
        {categories.map((c) => (
          <button key={c} type="button" className={`chip ${cat === c ? 'chip-active' : ''}`} onClick={() => setCat(c)}>
            {c === 'All' ? t('all', isTamil) : c}
          </button>
        ))}
      </div>

      <div className="grid-2">
        {items.map((entry) => (
          <article key={entry.id} className="card card-highlight stack">
            <span className="badge badge-indigo" style={{ width: 'fit-content' }}>{entry.category}</span>
            <h2 className="text-base font-bold" style={{ margin: 0 }}>
              {isTamil ? entry.titleTa : entry.titleEn}
            </h2>
            <div className="formula-pill">{entry.formula}</div>
            <p className="text-sm text-slate" style={{ margin: 0 }}>
              {isTamil ? entry.summaryTa : entry.summaryEn}
            </p>
            <p className="text-xs text-muted" style={{ margin: 0 }}>
              {isTamil ? entry.notesTa : entry.notesEn}
            </p>
            <div className="text-xs text-cyan-sec">Ref: {entry.reference}</div>
          </article>
        ))}
      </div>
    </div>
  );
}

export function ProjectGalleryScreen({ db, member, isTamil, onSubmitProject }) {
  const [showForm, setShowForm] = useState(false);
  const [form, setForm] = useState({ title: '', subject: 'Astronomy', description: '', objective: '', methodology: '', results: '' });
  const [msg, setMsg] = useState('');

  const list = db.projects.filter((p) => p.status === 'APPROVED' || p.studentId === member.id || member.role === 'ADMIN');

  const handleSubmit = (e) => {
    e.preventDefault();
    const res = onSubmitProject(form);
    if (!res.ok) setMsg(t(res.errorKey, isTamil));
    else {
      setForm({ title: '', subject: 'Astronomy', description: '', objective: '', methodology: '', results: '' });
      setShowForm(false);
      setMsg(member.role === 'ADMIN' ? 'Project approved and published.' : 'Project submitted for administrator review.');
    }
  };

  return (
    <div className="stack-lg">
      <div className="row-between">
        <div>
          <h1 className="section-title">{t('nav_gallery', isTamil)}</h1>
          <p className="section-sub">Student research papers, models, and experimental logs</p>
        </div>
        <button type="button" className="btn btn-primary btn-sm" onClick={() => setShowForm((v) => !v)}>
          {showForm ? t('cancel', isTamil) : t('submit_project', isTamil)}
        </button>
      </div>

      {msg && <div className="alert alert-info">{msg}</div>}

      {showForm && (
        <form className="card card-highlight stack" onSubmit={handleSubmit}>
          <div className="grid-2">
            <div className="field">
              <label className="field-label">Project Title</label>
              <input className="input" value={form.title} onChange={(e) => setForm({ ...form, title: e.target.value })} required />
            </div>
            <div className="field">
              <label className="field-label">{t('category', isTamil)}</label>
              <select className="select" value={form.subject} onChange={(e) => setForm({ ...form, subject: e.target.value })}>
                <option>Astronomy</option>
                <option>Physics</option>
                <option>Mathematics</option>
                <option>Chemistry</option>
                <option>Biology</option>
                <option>Technology</option>
              </select>
            </div>
          </div>
          <div className="field">
            <label className="field-label">Description</label>
            <textarea className="textarea" value={form.description} onChange={(e) => setForm({ ...form, description: e.target.value })} required />
          </div>
          <div className="field">
            <label className="field-label">Objective</label>
            <input className="input" value={form.objective} onChange={(e) => setForm({ ...form, objective: e.target.value })} required />
          </div>
          <div className="grid-2">
            <div className="field">
              <label className="field-label">Methodology</label>
              <input className="input" value={form.methodology} onChange={(e) => setForm({ ...form, methodology: e.target.value })} />
            </div>
            <div className="field">
              <label className="field-label">Results</label>
              <input className="input" value={form.results} onChange={(e) => setForm({ ...form, results: e.target.value })} />
            </div>
          </div>
          <div className="row" style={{ justifyContent: 'flex-end' }}>
            <button type="submit" className="btn btn-primary">{t('submit', isTamil)}</button>
          </div>
        </form>
      )}

      {list.length === 0 ? (
        <div className="card text-sm text-muted">{t('no_projects', isTamil)}</div>
      ) : (
        <div className="grid-2">
          {list.map((p) => (
            <article key={p.id} className="card stack">
              <div className="row-between">
                <span className="badge badge-blue">{p.subject}</span>
                <span className={`badge ${p.status === 'APPROVED' ? 'badge-emerald' : p.status === 'REJECTED' ? 'badge-crimson' : 'badge-amber'}`}>
                  {p.status}
                </span>
              </div>
              <h2 className="text-base font-bold" style={{ margin: 0 }}>{p.title}</h2>
              <div className="text-xs text-cyan-sec">By {p.studentName}</div>
              <p className="text-sm text-slate" style={{ margin: 0 }}>{p.description}</p>
              <div className="text-xs text-muted"><strong>Objective:</strong> {p.objective}</div>
              <div className="text-xs text-muted"><strong>Results:</strong> {p.results}</div>
            </article>
          ))}
        </div>
      )}
    </div>
  );
}

export function ActivityCalendarScreen({ db, member, isTamil, onAddEvent }) {
  const [showForm, setShowForm] = useState(false);
  const [form, setForm] = useState({ titleEn: '', descriptionEn: '', category: 'Astronomy', month: 1, day: 15, durationDays: 1 });

  const events = useMemo(
    () =>
      db.events
        .map((e) => ({ ...e, meta: computeDaysUntilEventIst(e.month, e.dayOfMonth, e.durationDays) }))
        .sort((a, b) => a.meta.daysLeft - b.meta.daysLeft),
    [db.events]
  );

  const handleAdd = (e) => {
    e.preventDefault();
    if (onAddEvent(form).ok) {
      setForm({ titleEn: '', descriptionEn: '', category: 'Astronomy', month: 1, day: 15, durationDays: 1 });
      setShowForm(false);
    }
  };

  return (
    <div className="stack-lg">
      <div className="row-between">
        <div>
          <h1 className="section-title">{t('nav_calendar', isTamil)}</h1>
          <p className="section-sub">{t('ist_note', isTamil)}</p>
        </div>
        {member.role === 'ADMIN' && (
          <button type="button" className="btn btn-primary btn-sm" onClick={() => setShowForm((v) => !v)}>
            {showForm ? t('cancel', isTamil) : t('add_event', isTamil)}
          </button>
        )}
      </div>

      {showForm && member.role === 'ADMIN' && (
        <form className="card card-highlight stack" onSubmit={handleAdd}>
          <div className="grid-2">
            <div className="field">
              <label className="field-label">Event Title</label>
              <input className="input" value={form.titleEn} onChange={(e) => setForm({ ...form, titleEn: e.target.value })} required />
            </div>
            <div className="field">
              <label className="field-label">{t('category', isTamil)}</label>
              <input className="input" value={form.category} onChange={(e) => setForm({ ...form, category: e.target.value })} required />
            </div>
          </div>
          <div className="grid-3">
            <div className="field">
              <label className="field-label">Month (1–12)</label>
              <input type="number" min="1" max="12" className="input" value={form.month} onChange={(e) => setForm({ ...form, month: Number(e.target.value) })} />
            </div>
            <div className="field">
              <label className="field-label">Day (1–31)</label>
              <input type="number" min="1" max="31" className="input" value={form.day} onChange={(e) => setForm({ ...form, day: Number(e.target.value) })} />
            </div>
            <div className="field">
              <label className="field-label">Duration (days)</label>
              <input type="number" min="1" max="30" className="input" value={form.durationDays} onChange={(e) => setForm({ ...form, durationDays: Number(e.target.value) })} />
            </div>
          </div>
          <div className="field">
            <label className="field-label">Description</label>
            <textarea className="textarea" value={form.descriptionEn} onChange={(e) => setForm({ ...form, descriptionEn: e.target.value })} />
          </div>
          <div className="row" style={{ justifyContent: 'flex-end' }}>
            <button type="submit" className="btn btn-primary">{t('save', isTamil)}</button>
          </div>
        </form>
      )}

      <div className="grid-2">
        {events.map((ev) => (
          <article key={ev.id} className="card card-highlight stack">
            <div className="row-between">
              <span className="badge badge-indigo">{ev.category}</span>
              <span className={`badge ${ev.meta.status === 'now' ? 'badge-emerald' : 'badge-amber'}`}>
                {ev.meta.status === 'now' ? t('happening_now', isTamil) : `${ev.meta.daysLeft} ${t('days_remaining', isTamil)}`}
              </span>
            </div>
            <h2 className="text-base font-bold" style={{ margin: 0 }}>{isTamil ? ev.titleTa : ev.titleEn}</h2>
            <div className="text-xs text-cyan-sec">
              {ev.dayOfMonth}/{ev.month}/{ev.meta.year} • {ev.durationDays} day(s)
            </div>
            <p className="text-sm text-slate" style={{ margin: 0 }}>{isTamil ? ev.descriptionTa : ev.descriptionEn}</p>
          </article>
        ))}
      </div>
    </div>
  );
}
