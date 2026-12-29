import { useMemo } from 'react';
import { t } from '../data/strings';
import { DISCIPLINES, DISCOVERIES, QUOTES } from '../data/catalog';
import { computeDaysUntilEventIst, formatIstDateTime } from '../lib/storage';
import { HeroSpaceArtwork } from '../components/BrandArtwork';
import { Icon } from '../components/Icons';

export function DashboardScreen({ db, member, isTamil, onNavigate }) {
  const quote = useMemo(() => {
    const idx = new Date().getDate() % QUOTES.length;
    return QUOTES[idx];
  }, []);

  const approvedProjects = db.projects.filter((p) => p.status === 'APPROVED').length;
  const upcomingEvents = useMemo(
    () =>
      [...db.events]
        .map((e) => ({ ...e, meta: computeDaysUntilEventIst(e.month, e.dayOfMonth, e.durationDays) }))
        .sort((a, b) => a.meta.daysLeft - b.meta.daysLeft)
        .slice(0, 4),
    [db.events]
  );

  const metrics = [
    { label: t('reports_archived', isTamil), value: db.reports.length, color: '#00F0FF', route: 'reports' },
    { label: t('doubts_open', isTamil), value: db.doubts.length, color: '#38BDF8', route: 'doubts' },
    { label: t('projects_approved', isTamil), value: approvedProjects, color: '#10B981', route: 'gallery' },
    { label: t('quiz_logged', isTamil), value: db.quizAttempts.length, color: '#A855F7', route: 'quiz' },
  ];

  return (
    <div className="stack-lg">
      {/* Hero Banner */}
      <section className="hero-banner">
        <div className="stack">
          <div className="row" style={{ gap: 8 }}>
            <span className="badge">{t('full_form', isTamil)}</span>
            <span className="badge badge-violet">{member.role}</span>
          </div>
          <h1 className="hero-title">
            {t('welcome', isTamil)}, {member.fullName}
          </h1>
          <p className="text-slate text-sm" style={{ margin: 0, maxWidth: '62ch' }}>
            {t('institution', isTamil)}, {t('location', isTamil)}.
          </p>
          <p className="font-tech text-cyan-sec text-sm font-semibold" style={{ margin: 0 }}>
            “{t('motto', isTamil)}”
          </p>
          <div className="row" style={{ paddingTop: 4 }}>
            <button type="button" className="btn btn-primary btn-sm" onClick={() => onNavigate('lab')}>
              <Icon name="lab" size={16} />
              <span>{t('open_lab', isTamil)}</span>
            </button>
            <button type="button" className="btn btn-outline btn-sm" onClick={() => onNavigate('night-sky')}>
              <Icon name="sky" size={16} />
              <span>{t('nav_night_sky', isTamil)}</span>
            </button>
            <button type="button" className="btn btn-ghost btn-sm" onClick={() => onNavigate('math')}>
              <Icon name="math" size={16} />
              <span>{t('nav_math', isTamil)}</span>
            </button>
          </div>
        </div>
        <div>
          <HeroSpaceArtwork />
        </div>
      </section>

      {/* Daily Scientific Quote */}
      <div className="card" style={{ display: 'flex', flexWrap: 'wrap', alignItems: 'center', justifyContent: 'space-between', gap: 10 }}>
        <p className="text-slate text-sm" style={{ margin: 0, fontStyle: 'italic' }}>
          “{isTamil ? quote.textTa : quote.textEn}”
        </p>
        <span className="badge badge-amber">— {quote.author}</span>
      </div>

      {/* Live Metrics */}
      <section className="stack">
        <h2 className="section-title">{t('portal_metrics', isTamil)}</h2>
        <div className="grid-4">
          {metrics.map((m) => (
            <button
              key={m.route}
              type="button"
              className="card card-interactive"
              onClick={() => onNavigate(m.route)}
              style={{ textAlign: 'left', borderColor: `${m.color}44` }}
            >
              <div className="metric-value" style={{ color: m.color }}>
                {m.value}
              </div>
              <div className="text-xs text-muted" style={{ marginTop: 6 }}>
                {m.label}
              </div>
            </button>
          ))}
        </div>
      </section>

      {/* 8 Scientific Disciplines */}
      <section className="stack">
        <h2 className="section-title">{t('disciplines_title', isTamil)}</h2>
        <div className="grid-4">
          {DISCIPLINES.map((d) => (
            <div key={d.id} className="card card-interactive" style={{ borderColor: `${d.color}40` }}>
              <div className="row-between">
                <span style={{ fontSize: '1.35rem', color: d.color }} aria-hidden="true">
                  {d.symbol}
                </span>
                <span className="badge" style={{ borderColor: `${d.color}55`, color: d.color, background: `${d.color}18` }}>
                  {isTamil ? d.tagTa : d.tagEn}
                </span>
              </div>
              <div className="font-semibold text-base" style={{ marginTop: 10 }}>
                {isTamil ? d.nameTa : d.nameEn}
              </div>
            </div>
          ))}
        </div>
      </section>

      {/* 3D Lab Preview + Latest Discoveries */}
      <div className="grid-2">
        <section className="card card-highlight stack">
          <img
            src="/assets/lab-banner.jpg"
            alt="Interactive 3D Science Lab preview"
            className="lab-hero-img"
            loading="lazy"
          />
          <h2 className="section-title">{t('lab_preview_title', isTamil)}</h2>
          <p className="text-slate text-sm" style={{ margin: 0 }}>
            {t('lab_preview_desc', isTamil)}
          </p>
          <div className="row">
            <button type="button" className="btn btn-primary btn-sm" onClick={() => onNavigate('lab')}>
              {t('open_lab', isTamil)}
            </button>
            <button type="button" className="btn btn-ghost btn-sm" onClick={() => onNavigate('quiz')}>
              {t('nav_quiz', isTamil)}
            </button>
          </div>
        </section>

        <section className="card stack">
          <h2 className="section-title">{t('latest_discoveries', isTamil)}</h2>
          <div className="stack" style={{ gap: 10 }}>
            {DISCOVERIES.map((disc) => (
              <article
                key={disc.titleEn}
                style={{
                  padding: 12,
                  borderRadius: 12,
                  background: 'rgba(3, 7, 18, 0.55)',
                  border: '1px solid var(--border)',
                }}
              >
                <div className="row-between">
                  <span className="badge badge-blue">{disc.field}</span>
                  <span className="text-xs text-muted">{disc.year}</span>
                </div>
                <h3 className="text-sm font-bold" style={{ margin: '8px 0 4px' }}>
                  {isTamil ? disc.titleTa : disc.titleEn}
                </h3>
                <p className="text-xs text-slate" style={{ margin: 0 }}>
                  {isTamil ? disc.summaryTa : disc.summaryEn}
                </p>
                <div className="text-xs text-dim" style={{ marginTop: 6 }}>
                  {disc.source}
                </div>
              </article>
            ))}
          </div>
        </section>
      </div>

      {/* Bulletins + Upcoming Events */}
      <div className="grid-2">
        <section className="card stack">
          <div className="row-between">
            <h2 className="section-title">{t('bulletins_title', isTamil)}</h2>
            {member.role === 'ADMIN' && (
              <button type="button" className="btn btn-outline btn-sm" onClick={() => onNavigate('admin')}>
                {t('publish_bulletin', isTamil)}
              </button>
            )}
          </div>
          {db.announcements.length === 0 ? (
            <p className="text-sm text-muted" style={{ margin: 0 }}>
              {t('no_bulletins', isTamil)}
            </p>
          ) : (
            db.announcements.slice(0, 4).map((a) => (
              <article
                key={a.id}
                style={{
                  padding: 12,
                  borderRadius: 12,
                  background: 'rgba(3, 7, 18, 0.52)',
                  border: '1px solid var(--border)',
                }}
              >
                <div className="row-between">
                  <span className="badge badge-indigo">{a.category}</span>
                  <span className="text-xs text-dim">{formatIstDateTime(a.createdAt)}</span>
                </div>
                <h3 className="text-sm font-bold" style={{ margin: '6px 0 4px' }}>
                  {isTamil ? a.titleTa : a.titleEn}
                </h3>
                <p className="text-xs text-slate" style={{ margin: 0 }}>
                  {isTamil ? a.bodyTa : a.bodyEn}
                </p>
              </article>
            ))
          )}
        </section>

        <section className="card stack">
          <div className="row-between">
            <h2 className="section-title">{t('upcoming_events', isTamil)}</h2>
            <button type="button" className="btn btn-ghost btn-sm" onClick={() => onNavigate('calendar')}>
              {t('nav_calendar', isTamil)}
            </button>
          </div>
          {upcomingEvents.map((ev) => (
            <div
              key={ev.id}
              style={{
                padding: 12,
                borderRadius: 12,
                background: 'rgba(3, 7, 18, 0.52)',
                border: '1px solid var(--border)',
              }}
            >
              <div className="row-between">
                <span className="text-sm font-bold">{isTamil ? ev.titleTa : ev.titleEn}</span>
                <span className={`badge ${ev.meta.status === 'now' ? 'badge-emerald' : 'badge-amber'}`}>
                  {ev.meta.status === 'now' ? t('happening_now', isTamil) : `${ev.meta.daysLeft} ${t('days_remaining', isTamil)}`}
                </span>
              </div>
              <p className="text-xs text-muted" style={{ margin: '4px 0 0' }}>
                {ev.dayOfMonth}/{ev.month} • {ev.category}
              </p>
            </div>
          ))}
        </section>
      </div>

      {/* Official Leadership */}
      <section className="card card-highlight">
        <div className="row-between">
          <div>
            <div className="text-xs text-cyan-sec font-tech font-semibold">{t('leadership_title', isTamil)}</div>
            <div className="font-display text-lg font-bold" style={{ marginTop: 4 }}>
              P. DHILIPAN
            </div>
            <div className="text-sm text-slate">Lead Administrator &amp; Astrophysics Coordinator</div>
            <div className="text-xs text-muted" style={{ marginTop: 2 }}>
              {t('institution', isTamil)} • {t('location', isTamil)}
            </div>
          </div>
          <span className="badge badge-emerald">ADMIN • ACTIVE</span>
        </div>
      </section>
    </div>
  );
}
