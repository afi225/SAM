import { useEffect, useState } from 'react';
import { t } from '../data/strings';
import { buildReportCanonicalPayload, formatIstDateTime } from '../lib/storage';
import { Icon } from '../components/Icons';

export function MythBustersScreen({ db, member, isTamil, onSubmitMyth }) {
  const [cat, setCat] = useState('All');
  const [revealed, setRevealed] = useState({});
  const [showForm, setShowForm] = useState(false);
  const [form, setForm] = useState({ category: 'Astronomy', mythEn: '', factEn: '', explanationEn: '', reference: '' });
  const [msg, setMsg] = useState('');

  const items = db.mythBusters.filter(
    (m) => (m.status === 'APPROVED' || member.role === 'ADMIN') && (cat === 'All' || m.category === cat)
  );

  const handleSubmit = (e) => {
    e.preventDefault();
    const res = onSubmitMyth(form);
    if (res.ok) {
      setForm({ category: 'Astronomy', mythEn: '', factEn: '', explanationEn: '', reference: '' });
      setShowForm(false);
      setMsg(member.role === 'ADMIN' ? 'Published immediately.' : 'Submitted for admin approval.');
    } else {
      setMsg(t(res.errorKey, isTamil));
    }
  };

  return (
    <div className="stack-lg">
      <div className="row-between">
        <div>
          <h1 className="section-title">{t('nav_myths', isTamil)}</h1>
          <p className="section-sub">Science-backed corrections to common misconceptions</p>
        </div>
        <button type="button" className="btn btn-primary btn-sm" onClick={() => setShowForm((v) => !v)}>
          {showForm ? t('cancel', isTamil) : t('submit_myth', isTamil)}
        </button>
      </div>

      {msg && <div className="alert alert-info">{msg}</div>}

      {showForm && (
        <form className="card card-highlight stack" onSubmit={handleSubmit}>
          <div className="grid-2">
            <div className="field">
              <label className="field-label">{t('category', isTamil)}</label>
              <select className="select" value={form.category} onChange={(e) => setForm({ ...form, category: e.target.value })}>
                <option>Astronomy</option>
                <option>Physics</option>
                <option>Mathematics</option>
              </select>
            </div>
            <div className="field">
              <label className="field-label">{t('reference_label', isTamil)}</label>
              <input className="input" value={form.reference} onChange={(e) => setForm({ ...form, reference: e.target.value })} placeholder="NASA / NCERT / MIT OCW" />
            </div>
          </div>
          <div className="field">
            <label className="field-label">{t('popular_myth', isTamil)}</label>
            <input className="input" value={form.mythEn} onChange={(e) => setForm({ ...form, mythEn: e.target.value })} required />
          </div>
          <div className="field">
            <label className="field-label">{t('scientific_truth', isTamil)}</label>
            <input className="input" value={form.factEn} onChange={(e) => setForm({ ...form, factEn: e.target.value })} required />
          </div>
          <div className="field">
            <label className="field-label">Explanation</label>
            <textarea className="textarea" value={form.explanationEn} onChange={(e) => setForm({ ...form, explanationEn: e.target.value })} required />
          </div>
          <div className="row" style={{ justifyContent: 'flex-end' }}>
            <button type="submit" className="btn btn-primary">{t('submit', isTamil)}</button>
          </div>
        </form>
      )}

      <div className="chips">
        {['All', 'Astronomy', 'Physics', 'Mathematics'].map((c) => (
          <button key={c} type="button" className={`chip ${cat === c ? 'chip-active' : ''}`} onClick={() => setCat(c)}>
            {c === 'All' ? t('all', isTamil) : c}
          </button>
        ))}
      </div>

      <div className="grid-2">
        {items.map((m) => {
          const open = !!revealed[m.id];
          return (
            <article key={m.id} className={`card stack ${open ? 'card-highlight' : ''}`}>
              <div className="row-between">
                <span className="badge badge-indigo">{m.category}</span>
                {m.status !== 'APPROVED' && <span className="badge badge-amber">{m.status}</span>}
              </div>
              <div className="text-xs font-semibold text-crimson">{open ? t('scientific_truth', isTamil) : t('popular_myth', isTamil)}</div>
              <h2 className="text-base font-bold" style={{ margin: 0 }}>
                {open ? (isTamil ? m.factTa : m.factEn) : (isTamil ? m.mythTa : m.mythEn)}
              </h2>
              {open && (
                <>
                  <p className="text-sm text-slate" style={{ margin: 0 }}>
                    {isTamil ? m.explanationTa : m.explanationEn}
                  </p>
                  <div className="text-xs text-cyan-sec">
                    {t('reference_label', isTamil)}: {m.reference}
                  </div>
                </>
              )}
              <button
                type="button"
                className={`btn btn-sm ${open ? 'btn-ghost' : 'btn-outline'}`}
                onClick={() => setRevealed((prev) => ({ ...prev, [m.id]: !open }))}
              >
                {open ? t('hide_fact', isTamil) : t('reveal_fact', isTamil)}
              </button>
            </article>
          );
        })}
      </div>
    </div>
  );
}

export function DoubtWallScreen({ db, member, isTamil, onPostDoubt, onUpvote, onPostAnswer, onToggleVerify }) {
  const [subject, setSubject] = useState('Physics');
  const [question, setQuestion] = useState('');
  const [filterSubj, setFilterSubj] = useState('All');
  const [replyDrafts, setReplyDrafts] = useState({});
  const [err, setErr] = useState('');

  const list = db.doubts.filter((d) => filterSubj === 'All' || d.subject === filterSubj);

  const handleAsk = (e) => {
    e.preventDefault();
    setErr('');
    const res = onPostDoubt(subject, question);
    if (!res.ok) setErr(t(res.errorKey, isTamil));
    else setQuestion('');
  };

  return (
    <div className="stack-lg">
      <div>
        <h1 className="section-title">{t('nav_doubts', isTamil)}</h1>
        <p className="section-sub">Peer scientific Q&amp;A with administrator verification</p>
      </div>

      <form className="card card-highlight stack" onSubmit={handleAsk}>
        <div className="grid-2">
          <div className="field">
            <label className="field-label">{t('category', isTamil)}</label>
            <select className="select" value={subject} onChange={(e) => setSubject(e.target.value)}>
              <option>Astronomy</option>
              <option>Physics</option>
              <option>Mathematics</option>
              <option>Chemistry</option>
              <option>Biology</option>
            </select>
          </div>
          <div className="field">
            <label className="field-label">{t('ask_question', isTamil)}</label>
            <input className="input" value={question} onChange={(e) => setQuestion(e.target.value)} placeholder="Type your scientific question…" required />
          </div>
        </div>
        {err && <div className="alert alert-error">{err}</div>}
        <div className="row" style={{ justifyContent: 'flex-end' }}>
          <button type="submit" className="btn btn-primary">{t('ask_question', isTamil)}</button>
        </div>
      </form>

      <div className="chips">
        {['All', 'Astronomy', 'Physics', 'Mathematics', 'Chemistry', 'Biology'].map((s) => (
          <button key={s} type="button" className={`chip ${filterSubj === s ? 'chip-active' : ''}`} onClick={() => setFilterSubj(s)}>
            {s === 'All' ? t('all', isTamil) : s}
          </button>
        ))}
      </div>

      {list.length === 0 ? (
        <div className="card text-sm text-muted">{t('no_doubts', isTamil)}</div>
      ) : (
        <div className="stack">
          {list.map((d) => {
            const answers = db.doubtAnswers.filter((a) => a.doubtId === d.id);
            return (
              <article key={d.id} className="card stack">
                <div className="row-between">
                  <div className="row" style={{ gap: 8 }}>
                    <span className="badge badge-blue">{d.subject}</span>
                    <span className="text-xs text-muted">{d.authorName} • {formatIstDateTime(d.createdAt)}</span>
                  </div>
                  <button type="button" className="btn btn-ghost btn-sm" onClick={() => onUpvote(d.id)}>
                    <Icon name="star" size={14} />
                    <span>{d.stars}</span>
                  </button>
                </div>
                <h2 className="text-base font-bold" style={{ margin: 0 }}>{d.questionText}</h2>

                <div className="stack" style={{ gap: 8, paddingLeft: 12, borderLeft: '2px solid var(--border)' }}>
                  {answers.length === 0 ? (
                    <span className="text-xs text-dim">{t('no_answers', isTamil)}</span>
                  ) : (
                    answers.map((a) => (
                      <div key={a.id} style={{ padding: 10, borderRadius: 10, background: 'rgba(3,7,18,0.52)', border: '1px solid var(--border)' }}>
                        <div className="row-between">
                          <span className="text-xs text-cyan-sec font-semibold">{a.authorName} ({a.authorRole})</span>
                          <div className="row" style={{ gap: 6 }}>
                            {a.isVerified && <span className="badge badge-emerald">{t('verified', isTamil)}</span>}
                            {member.role === 'ADMIN' && (
                              <button type="button" className="btn btn-ghost btn-sm" onClick={() => onToggleVerify(a.id, !a.isVerified)}>
                                {a.isVerified ? 'Unverify' : t('verify', isTamil)}
                              </button>
                            )}
                          </div>
                        </div>
                        <p className="text-sm text-slate" style={{ margin: '6px 0 0' }}>{a.answerText}</p>
                      </div>
                    ))
                  )}
                </div>

                <div className="row" style={{ gap: 8 }}>
                  <input
                    className="input"
                    style={{ flex: 1, minWidth: 180 }}
                    value={replyDrafts[d.id] || ''}
                    onChange={(e) => setReplyDrafts((prev) => ({ ...prev, [d.id]: e.target.value }))}
                    placeholder={t('post_answer', isTamil)}
                  />
                  <button
                    type="button"
                    className="btn btn-outline btn-sm"
                    onClick={() => {
                      const txt = replyDrafts[d.id] || '';
                      if (onPostAnswer(d.id, txt).ok) {
                        setReplyDrafts((prev) => ({ ...prev, [d.id]: '' }));
                      }
                    }}
                  >
                    {t('submit', isTamil)}
                  </button>
                </div>
              </article>
            );
          })}
        </div>
      )}
    </div>
  );
}

export function WeekendReportsScreen({ db, member, isTamil, onPublishReport }) {
  const [showForm, setShowForm] = useState(false);
  const [form, setForm] = useState({ title: '', category: 'Astrophysics', summary: '', content: '' });
  const [err, setErr] = useState('');
  const [activeReport, setActiveReport] = useState(null);
  const [verifiedMap, setVerifiedMap] = useState({});

  useEffect(() => {
    let mounted = true;
    (async () => {
      const next = {};
      for (const r of db.reports) {
        const computed = await buildReportCanonicalPayload(r);
        next[r.id] = computed === r.sha256Hash;
      }
      if (mounted) setVerifiedMap(next);
    })();
    return () => {
      mounted = false;
    };
  }, [db.reports]);

  const handlePublish = async (e) => {
    e.preventDefault();
    setErr('');
    const res = await onPublishReport(form);
    if (!res.ok) setErr(t(res.errorKey, isTamil));
    else {
      setForm({ title: '', category: 'Astrophysics', summary: '', content: '' });
      setShowForm(false);
    }
  };

  return (
    <div className="stack-lg">
      <div className="row-between">
        <div>
          <h1 className="section-title">{t('reports_title', isTamil)}</h1>
          <p className="section-sub">{t('archive_locked', isTamil)}</p>
        </div>
        {member.role === 'ADMIN' && (
          <button type="button" className="btn btn-primary btn-sm" onClick={() => setShowForm((v) => !v)}>
            {showForm ? t('cancel', isTamil) : t('publish_report', isTamil)}
          </button>
        )}
      </div>

      <div className="alert alert-info">{t('immutability_note', isTamil)}</div>

      {showForm && member.role === 'ADMIN' && (
        <form className="card card-highlight stack" onSubmit={handlePublish}>
          <div className="grid-2">
            <div className="field">
              <label className="field-label">Report Title</label>
              <input className="input" value={form.title} onChange={(e) => setForm({ ...form, title: e.target.value })} required />
            </div>
            <div className="field">
              <label className="field-label">{t('category', isTamil)}</label>
              <input className="input" value={form.category} onChange={(e) => setForm({ ...form, category: e.target.value })} required />
            </div>
          </div>
          <div className="field">
            <label className="field-label">Executive Summary</label>
            <textarea className="textarea" style={{ minHeight: 72 }} value={form.summary} onChange={(e) => setForm({ ...form, summary: e.target.value })} required />
          </div>
          <div className="field">
            <label className="field-label">Full Scientific Report</label>
            <textarea className="textarea" style={{ minHeight: 140 }} value={form.content} onChange={(e) => setForm({ ...form, content: e.target.value })} required />
          </div>
          {err && <div className="alert alert-error">{err}</div>}
          <div className="row" style={{ justifyContent: 'flex-end' }}>
            <button type="submit" className="btn btn-primary">{t('publish_report', isTamil)}</button>
          </div>
        </form>
      )}

      {db.reports.length === 0 ? (
        <div className="card text-sm text-muted">{t('no_reports', isTamil)}</div>
      ) : (
        <div className="grid-2">
          {db.reports.map((r) => {
            const valid = verifiedMap[r.id];
            return (
              <article key={r.id} className="card card-highlight stack">
                <div className="row-between">
                  <span className="badge badge-violet">{r.archiveCode}</span>
                  <span className={`badge ${valid === false ? 'badge-crimson' : 'badge-emerald'}`}>
                    <Icon name="lock" size={12} />
                    <span>{valid === false ? t('integrity_mismatch', isTamil) : t('integrity_valid', isTamil)}</span>
                  </span>
                </div>
                <h2 className="text-base font-bold" style={{ margin: 0 }}>{r.title}</h2>
                <p className="text-sm text-slate" style={{ margin: 0 }}>{r.summary}</p>
                <div className="text-xs text-dim break-words">
                  SHA-256: {r.sha256Hash.slice(0, 24)}… • {formatIstDateTime(r.publishedAt)}
                </div>
                <button type="button" className="btn btn-outline btn-sm" onClick={() => setActiveReport(r)}>
                  {t('read_report', isTamil)}
                </button>
              </article>
            );
          })}
        </div>
      )}

      {activeReport && (
        <div className="modal-backdrop" role="dialog" aria-modal="true" onClick={(e) => e.target === e.currentTarget && setActiveReport(null)}>
          <div className="modal-panel stack">
            <div className="row-between">
              <span className="badge badge-violet">{activeReport.archiveCode}</span>
              <button type="button" className="btn btn-ghost btn-sm" onClick={() => setActiveReport(null)}>
                {t('close', isTamil)}
              </button>
            </div>
            <h2 className="section-title">{activeReport.title}</h2>
            <div className="text-xs text-cyan-sec">
              {activeReport.authorName} • {activeReport.authorRole} • {formatIstDateTime(activeReport.publishedAt)}
            </div>
            <p className="text-sm text-slate" style={{ whiteSpace: 'pre-wrap', margin: 0 }}>
              {activeReport.content}
            </p>
            <div className="formula-pill" style={{ fontSize: '0.72rem' }}>
              SHA-256: {activeReport.sha256Hash}
            </div>
          </div>
        </div>
      )}
    </div>
  );
}
