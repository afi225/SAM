import { useState } from 'react';
import { SUPABASE_SCHEMA_SQL } from '../data/catalog';
import { t } from '../data/strings';
import { formatIstDateTime } from '../lib/storage';
import { Icon } from '../components/Icons';

export function AdminCommandScreen({
  db,
  member,
  isTamil,
  onCreateMember,
  onToggleMember,
  onUpdateMythStatus,
  onUpdateProjectStatus,
  onAddAnnouncement,
  onDeleteAnnouncement,
  onNotify,
}) {
  const [tab, setTab] = useState('members');
  const [mForm, setMForm] = useState({ loginId: '', fullName: '', role: 'STUDENT', designation: 'Student Researcher', password: '' });
  const [bForm, setBForm] = useState({ titleEn: '', bodyEn: '', category: 'Research' });
  const [err, setErr] = useState('');

  if (member.role !== 'ADMIN') {
    return <div className="alert alert-error">{t('err_admin_only', isTamil)}</div>;
  }

  const pendingMyths = db.mythBusters.filter((m) => m.status === 'PENDING');
  const pendingProjects = db.projects.filter((p) => p.status === 'PENDING');

  const handleCreate = async (e) => {
    e.preventDefault();
    setErr('');
    const res = await onCreateMember(mForm);
    if (!res.ok) setErr(t(res.errorKey, isTamil));
    else {
      setMForm({ loginId: '', fullName: '', role: 'STUDENT', designation: 'Student Researcher', password: '' });
      onNotify('Member account created (PBKDF2 salted hash).');
    }
  };

  const handleBulletin = (e) => {
    e.preventDefault();
    if (onAddAnnouncement(bForm).ok) {
      setBForm({ titleEn: '', bodyEn: '', category: 'Research' });
      onNotify('Bulletin published.');
    }
  };

  return (
    <div className="stack-lg">
      <div>
        <h1 className="section-title">{t('nav_admin', isTamil)}</h1>
        <p className="section-sub">{t('password_masked_note', isTamil)}</p>
      </div>

      <div className="chips">
        <button type="button" className={`chip ${tab === 'members' ? 'chip-active' : ''}`} onClick={() => setTab('members')}>
          {t('tab_members', isTamil)} ({db.members.length})
        </button>
        <button type="button" className={`chip ${tab === 'approvals' ? 'chip-active' : ''}`} onClick={() => setTab('approvals')}>
          {t('tab_approvals', isTamil)} ({pendingMyths.length + pendingProjects.length})
        </button>
        <button type="button" className={`chip ${tab === 'content' ? 'chip-active' : ''}`} onClick={() => setTab('content')}>
          {t('tab_content', isTamil)}
        </button>
        <button type="button" className={`chip ${tab === 'blueprint' ? 'chip-active' : ''}`} onClick={() => setTab('blueprint')}>
          {t('tab_blueprint', isTamil)}
        </button>
      </div>

      {tab === 'members' && (
        <div className="stack-lg">
          <div className="alert alert-info">{t('second_seed_note', isTamil)}</div>
          <form className="card card-highlight stack" onSubmit={handleCreate}>
            <h2 className="text-base font-bold" style={{ margin: 0 }}>{t('create_member', isTamil)}</h2>
            <div className="grid-3">
              <div className="field">
                <label className="field-label">{t('login_id_label', isTamil)}</label>
                <input className="input" value={mForm.loginId} onChange={(e) => setMForm({ ...mForm, loginId: e.target.value })} required />
              </div>
              <div className="field">
                <label className="field-label">Full Name</label>
                <input className="input" value={mForm.fullName} onChange={(e) => setMForm({ ...mForm, fullName: e.target.value })} required />
              </div>
              <div className="field">
                <label className="field-label">Role</label>
                <select className="select" value={mForm.role} onChange={(e) => setMForm({ ...mForm, role: e.target.value })}>
                  <option value="STUDENT">STUDENT</option>
                  <option value="ADMIN">ADMIN</option>
                </select>
              </div>
            </div>
            <div className="grid-2">
              <div className="field">
                <label className="field-label">Designation</label>
                <input className="input" value={mForm.designation} onChange={(e) => setMForm({ ...mForm, designation: e.target.value })} />
              </div>
              <div className="field">
                <label className="field-label">{t('password_label', isTamil)} (6+ chars)</label>
                <input type="password" className="input" value={mForm.password} onChange={(e) => setMForm({ ...mForm, password: e.target.value })} required />
              </div>
            </div>
            {err && <div className="alert alert-error">{err}</div>}
            <div className="row" style={{ justifyContent: 'flex-end' }}>
              <button type="submit" className="btn btn-primary">{t('create_member', isTamil)}</button>
            </div>
          </form>

          <div className="card stack">
            <div className="table-wrap">
              <table className="data-table">
                <thead>
                  <tr>
                    <th>ID</th>
                    <th>Name</th>
                    <th>Role</th>
                    <th>Status</th>
                    <th>Action</th>
                  </tr>
                </thead>
                <tbody>
                  {db.members.map((m) => (
                    <tr key={m.id}>
                      <td className="font-semibold text-cyan">{m.loginId}</td>
                      <td>
                        <div>{m.fullName}</div>
                        <div className="text-xs text-dim">{m.designation}</div>
                      </td>
                      <td><span className="badge badge-indigo">{m.role}</span></td>
                      <td>
                        <span className={`badge ${m.isActive ? 'badge-emerald' : 'badge-crimson'}`}>
                          {m.isActive ? t('active', isTamil) : t('inactive', isTamil)}
                        </span>
                      </td>
                      <td>
                        {m.isCoreAccount ? (
                          <span className="text-xs text-muted">Core Protected</span>
                        ) : (
                          <button type="button" className="btn btn-ghost btn-sm" onClick={() => onToggleMember(m.id)}>
                            {m.isActive ? t('deactivate', isTamil) : t('activate', isTamil)}
                          </button>
                        )}
                      </td>
                    </tr>
                  ))}
                </tbody>
              </table>
            </div>
          </div>
        </div>
      )}

      {tab === 'approvals' && (
        <div className="grid-2">
          <div className="card stack">
            <h2 className="text-base font-bold" style={{ margin: 0 }}>Pending Myth Busters ({pendingMyths.length})</h2>
            {pendingMyths.length === 0 ? (
              <p className="text-sm text-muted" style={{ margin: 0 }}>No pending myths.</p>
            ) : (
              pendingMyths.map((m) => (
                <div key={m.id} className="stack" style={{ padding: 12, borderRadius: 10, background: 'rgba(3,7,18,0.55)', border: '1px solid var(--border)' }}>
                  <div className="text-sm font-bold">{m.mythEn}</div>
                  <div className="text-xs text-slate">{m.factEn}</div>
                  <div className="row">
                    <button type="button" className="btn btn-emerald btn-sm" onClick={() => onUpdateMythStatus(m.id, 'APPROVED')}>{t('approve', isTamil)}</button>
                    <button type="button" className="btn btn-crimson btn-sm" onClick={() => onUpdateMythStatus(m.id, 'REJECTED')}>{t('reject', isTamil)}</button>
                  </div>
                </div>
              ))
            )}
          </div>
          <div className="card stack">
            <h2 className="text-base font-bold" style={{ margin: 0 }}>Pending Student Projects ({pendingProjects.length})</h2>
            {pendingProjects.length === 0 ? (
              <p className="text-sm text-muted" style={{ margin: 0 }}>No pending projects.</p>
            ) : (
              pendingProjects.map((p) => (
                <div key={p.id} className="stack" style={{ padding: 12, borderRadius: 10, background: 'rgba(3,7,18,0.55)', border: '1px solid var(--border)' }}>
                  <div className="text-sm font-bold">{p.title}</div>
                  <div className="text-xs text-cyan-sec">{p.studentName} • {p.subject}</div>
                  <div className="row">
                    <button type="button" className="btn btn-emerald btn-sm" onClick={() => onUpdateProjectStatus(p.id, 'APPROVED')}>{t('approve', isTamil)}</button>
                    <button type="button" className="btn btn-crimson btn-sm" onClick={() => onUpdateProjectStatus(p.id, 'REJECTED')}>{t('reject', isTamil)}</button>
                  </div>
                </div>
              ))
            )}
          </div>
        </div>
      )}

      {tab === 'content' && (
        <div className="stack-lg">
          <form className="card card-highlight stack" onSubmit={handleBulletin}>
            <h2 className="text-base font-bold" style={{ margin: 0 }}>{t('publish_bulletin', isTamil)}</h2>
            <div className="grid-2">
              <div className="field">
                <label className="field-label">Title</label>
                <input className="input" value={bForm.titleEn} onChange={(e) => setBForm({ ...bForm, titleEn: e.target.value })} required />
              </div>
              <div className="field">
                <label className="field-label">{t('category', isTamil)}</label>
                <input className="input" value={bForm.category} onChange={(e) => setBForm({ ...bForm, category: e.target.value })} required />
              </div>
            </div>
            <div className="field">
              <label className="field-label">Body</label>
              <textarea className="textarea" value={bForm.bodyEn} onChange={(e) => setBForm({ ...bForm, bodyEn: e.target.value })} required />
            </div>
            <button type="submit" className="btn btn-primary" style={{ width: 'fit-content' }}>{t('publish_bulletin', isTamil)}</button>
          </form>

          <div className="card stack">
            <h2 className="text-base font-bold" style={{ margin: 0 }}>Published Bulletins</h2>
            {db.announcements.length === 0 ? (
              <p className="text-sm text-muted" style={{ margin: 0 }}>{t('no_bulletins', isTamil)}</p>
            ) : (
              db.announcements.map((a) => (
                <div key={a.id} className="row-between" style={{ padding: 10, borderRadius: 10, background: 'rgba(3,7,18,0.55)', border: '1px solid var(--border)' }}>
                  <div>
                    <div className="text-sm font-bold">{a.titleEn}</div>
                    <div className="text-xs text-muted">{a.category} • {formatIstDateTime(a.createdAt)}</div>
                  </div>
                  <button type="button" className="btn btn-crimson btn-sm" onClick={() => onDeleteAnnouncement(a.id)}>Remove</button>
                </div>
              ))
            )}
          </div>
        </div>
      )}

      {tab === 'blueprint' && (
        <div className="card card-highlight stack">
          <div className="row-between">
            <h2 className="text-base font-bold" style={{ margin: 0 }}>Production Supabase SQL Blueprint</h2>
            <button
              type="button"
              className="btn btn-outline btn-sm"
              onClick={async () => {
                try {
                  await navigator.clipboard.writeText(SUPABASE_SCHEMA_SQL);
                  onNotify('SQL snippet copied to clipboard.');
                } catch {
                  onNotify('Copy failed — select text manually.');
                }
              }}
            >
              <Icon name="copy" size={15} />
              <span>Copy SQL</span>
            </button>
          </div>
          <p className="text-sm text-slate" style={{ margin: 0 }}>
            Deploy this React portal directly on <strong>Vercel</strong> using the included <code>vercel.json</code>, and connect PostgreSQL + Row Level Security via <code>/supabase/migrations/schema.sql</code>.
          </p>
          <pre className="code-box">{SUPABASE_SCHEMA_SQL}</pre>
        </div>
      )}
    </div>
  );
}

export function SettingsScreen({ db, member, isTamil, glowIntensity, reducedMotion, onChangeLanguage, onChangeGlow, onChangeReducedMotion, onSavePortalSettings }) {
  const [headerTitle, setHeaderTitle] = useState(db.settings.headerTitle || 'SAM AND RESEARCH');

  return (
    <div className="stack-lg">
      <div>
        <h1 className="section-title">{t('nav_settings', isTamil)}</h1>
        <p className="section-sub">Accessibility, visual effects, and bilingual preferences</p>
      </div>

      <div className="grid-2">
        <div className="card card-highlight stack">
          <h2 className="text-base font-bold" style={{ margin: 0 }}>Display &amp; Accessibility</h2>

          <div className="row-between">
            <span className="text-sm font-semibold">Language / மொழி</span>
            <div className="chips">
              <button type="button" className={`chip ${!isTamil ? 'chip-active' : ''}`} onClick={() => onChangeLanguage('EN')}>English</button>
              <button type="button" className={`chip ${isTamil ? 'chip-active' : ''}`} onClick={() => onChangeLanguage('TA')}>தமிழ்</button>
            </div>
          </div>

          <div className="field">
            <label className="field-label" htmlFor="glow-range">{t('glow', isTamil)}: {Math.round(glowIntensity * 100)}%</label>
            <input id="glow-range" type="range" className="range-slider" min="0" max="1" step="0.05" value={glowIntensity} onChange={(e) => onChangeGlow(Number(e.target.value))} />
          </div>

          <label className="row-between" style={{ cursor: 'pointer', minHeight: 44 }}>
            <span className="text-sm font-semibold">{t('reduced_motion', isTamil)}</span>
            <input type="checkbox" checked={reducedMotion} onChange={(e) => onChangeReducedMotion(e.target.checked)} style={{ width: 20, height: 20, accentColor: '#00F0FF' }} />
          </label>
        </div>

        <div className="card stack">
          <h2 className="text-base font-bold" style={{ margin: 0 }}>Portal Branding</h2>
          <div className="field">
            <label className="field-label" htmlFor="header-title">Portal Header Title</label>
            <input id="header-title" className="input" value={headerTitle} onChange={(e) => setHeaderTitle(e.target.value)} disabled={member.role !== 'ADMIN'} />
          </div>
          {member.role === 'ADMIN' ? (
            <button type="button" className="btn btn-primary" onClick={() => onSavePortalSettings(headerTitle)}>
              {t('save', isTamil)}
            </button>
          ) : (
            <p className="text-xs text-muted" style={{ margin: 0 }}>Only administrators can modify global portal branding.</p>
          )}
        </div>
      </div>
    </div>
  );
}
