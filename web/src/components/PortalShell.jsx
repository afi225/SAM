import { useEffect, useMemo, useState } from 'react';
import { t } from '../data/strings';
import { THEORY_LIBRARY } from '../data/catalog';
import { SamLogo } from './BrandArtwork';
import { Icon } from './Icons';

export const NAV_ITEMS = [
  { id: 'dashboard', labelKey: 'nav_dashboard', icon: 'dashboard' },
  { id: 'night-sky', labelKey: 'nav_night_sky', icon: 'sky' },
  { id: 'quiz', labelKey: 'nav_quiz', icon: 'quiz' },
  { id: 'duel', labelKey: 'nav_duel', icon: 'duel' },
  { id: 'math', labelKey: 'nav_math', icon: 'math' },
  { id: 'myths', labelKey: 'nav_myths', icon: 'myths' },
  { id: 'doubts', labelKey: 'nav_doubts', icon: 'doubts' },
  { id: 'reports', labelKey: 'nav_reports', icon: 'reports' },
  { id: 'lab', labelKey: 'nav_lab', icon: 'lab' },
  { id: 'library', labelKey: 'nav_library', icon: 'library' },
  { id: 'gallery', labelKey: 'nav_gallery', icon: 'gallery' },
  { id: 'calendar', labelKey: 'nav_calendar', icon: 'calendar' },
  { id: 'admin', labelKey: 'nav_admin', icon: 'admin', adminOnly: true },
  { id: 'settings', labelKey: 'nav_settings', icon: 'settings' },
];

export function PortalShell({
  activeRoute,
  onNavigate,
  member,
  db,
  isTamil,
  onToggleLanguage,
  glowIntensity,
  onToggleGlow,
  onSwitchUser,
  onLogout,
  children,
}) {
  const [drawerOpen, setDrawerOpen] = useState(false);
  const [search, setSearch] = useState('');
  const [searchFocused, setSearchFocused] = useState(false);

  const visibleNav = useMemo(
    () => NAV_ITEMS.filter((item) => !item.adminOnly || member.role === 'ADMIN'),
    [member.role]
  );

  useEffect(() => {
    const onKey = (e) => {
      if (e.key === 'Escape') {
        setDrawerOpen(false);
        setSearchFocused(false);
      }
    };
    window.addEventListener('keydown', onKey);
    return () => window.removeEventListener('keydown', onKey);
  }, []);

  const searchResults = useMemo(() => {
    const q = search.trim().toLowerCase();
    if (!q) return [];
    const results = [];
    for (const item of visibleNav) {
      const label = t(item.labelKey, isTamil);
      if (label.toLowerCase().includes(q) || item.id.includes(q)) {
        results.push({ type: 'Module', label, route: item.id });
      }
    }
    for (const th of THEORY_LIBRARY) {
      const title = isTamil ? th.titleTa : th.titleEn;
      if (title.toLowerCase().includes(q) || th.category.toLowerCase().includes(q) || th.formula.toLowerCase().includes(q)) {
        results.push({ type: th.category, label: title, route: 'library' });
      }
    }
    for (const r of db.reports) {
      if (r.title.toLowerCase().includes(q) || r.archiveCode.toLowerCase().includes(q)) {
        results.push({ type: r.archiveCode, label: r.title, route: 'reports' });
      }
    }
    for (const d of db.doubts) {
      if (d.questionText.toLowerCase().includes(q) || d.subject.toLowerCase().includes(q)) {
        results.push({ type: d.subject, label: d.questionText, route: 'doubts' });
      }
    }
    return results.slice(0, 8);
  }, [search, visibleNav, isTamil, db.reports, db.doubts]);

  const handleSelectNav = (route) => {
    onNavigate(route);
    setDrawerOpen(false);
    setSearch('');
    setSearchFocused(false);
    window.scrollTo({ top: 0, behavior: 'auto' });
  };

  const navContent = (
    <>
      <div className="sidebar-brand">
        <SamLogo compact={false} title={db.settings.headerTitle || t('app_brand', isTamil)} />
        <button
          type="button"
          className="btn btn-ghost btn-icon hamburger-btn"
          aria-label={t('close', isTamil)}
          onClick={() => setDrawerOpen(false)}
        >
          <Icon name="close" size={18} />
        </button>
      </div>
      <nav className="nav-list" aria-label="Portal Navigation">
        {visibleNav.map((item) => (
          <button
            key={item.id}
            type="button"
            className={`nav-item ${activeRoute === item.id ? 'nav-item-active' : ''}`}
            onClick={() => handleSelectNav(item.id)}
            aria-current={activeRoute === item.id ? 'page' : undefined}
          >
            <Icon name={item.icon} size={18} />
            <span style={{ overflow: 'hidden', textOverflow: 'ellipsis', whiteSpace: 'nowrap' }}>
              {t(item.labelKey, isTamil)}
            </span>
          </button>
        ))}
      </nav>
      <div className="sidebar-footer">
        <div className="card" style={{ padding: 10 }}>
          <div className="text-xs text-muted">{member.role === 'ADMIN' ? t('admin', isTamil) : t('student', isTamil)}</div>
          <div className="text-sm font-bold break-words">{member.fullName}</div>
          <div className="text-xs text-cyan-sec break-words">{member.designation}</div>
        </div>
        <div className="row" style={{ gap: 8 }}>
          <button type="button" className="btn btn-ghost btn-sm" style={{ flex: 1 }} onClick={onSwitchUser}>
            <Icon name="swap" size={15} />
            <span>{t('switch_user', isTamil)}</span>
          </button>
          <button type="button" className="btn btn-crimson btn-sm" style={{ flex: 1 }} onClick={onLogout}>
            <Icon name="logout" size={15} />
            <span>{t('logout', isTamil)}</span>
          </button>
        </div>
      </div>
    </>
  );

  const renderSearchDropdown = () => {
    if (!searchFocused || !search.trim()) return null;
    return (
      <div className="search-results" role="listbox">
        {searchResults.length === 0 ? (
          <div className="text-xs text-muted" style={{ padding: 10 }}>
            {isTamil ? 'முடிவுகள் எதுவும் இல்லை.' : 'No matching modules or records.'}
          </div>
        ) : (
          searchResults.map((res, idx) => (
            <button
              key={`${res.route}-${idx}`}
              type="button"
              className="search-result-btn"
              onMouseDown={(e) => {
                e.preventDefault();
                handleSelectNav(res.route);
              }}
            >
              <span className="text-xs text-cyan">{res.type}</span>
              <span className="text-sm break-words">{res.label}</span>
            </button>
          ))
        )}
      </div>
    );
  };

  return (
    <div className="portal-shell">
      {/* Desktop Persistent Sidebar (>= 1024px) */}
      <aside className="sidebar">{navContent}</aside>

      {/* Mobile / Tablet Slide-over Drawer (< 1024px) */}
      {drawerOpen && (
        <div
          className="drawer-backdrop"
          role="dialog"
          aria-modal="true"
          aria-label="Navigation Drawer"
          onClick={(e) => {
            if (e.target === e.currentTarget) setDrawerOpen(false);
          }}
        >
          <aside className="drawer-panel">{navContent}</aside>
        </div>
      )}

      <div className="portal-main">
        {/* Sticky Top Bar */}
        <header className="topbar">
          <div className="topbar-left">
            <button
              type="button"
              className="btn btn-ghost btn-icon hamburger-btn"
              aria-label={t('menu', isTamil)}
              aria-expanded={drawerOpen}
              onClick={() => setDrawerOpen(true)}
            >
              <Icon name="menu" size={20} />
            </button>
            <div style={{ display: 'flex', alignItems: 'center', gap: 10, minWidth: 0 }}>
              <div className="hamburger-btn">
                <SamLogo compact />
              </div>
              <div className="search-box">
                <span className="search-icon">
                  <Icon name="search" size={16} />
                </span>
                <input
                  type="search"
                  className="search-input"
                  value={search}
                  onChange={(e) => setSearch(e.target.value)}
                  onFocus={() => setSearchFocused(true)}
                  onBlur={() => setTimeout(() => setSearchFocused(false), 160)}
                  placeholder={t('search_placeholder', isTamil)}
                  aria-label={t('search_placeholder', isTamil)}
                />
                {renderSearchDropdown()}
              </div>
            </div>
          </div>

          <div className="topbar-actions">
            <button
              type="button"
              className="btn btn-outline btn-sm"
              onClick={onToggleLanguage}
              title="Switch language"
            >
              {isTamil ? 'EN' : 'தமிழ்'}
            </button>
            <button
              type="button"
              className="btn btn-ghost btn-icon"
              onClick={onToggleGlow}
              aria-label={t('glow', isTamil)}
              title={`${t('glow', isTamil)}: ${Math.round(glowIntensity * 100)}%`}
            >
              <Icon name="spark" size={18} />
            </button>
            <div className="member-pill">
              <span className="badge" style={{ padding: '2px 8px' }}>{member.role}</span>
              <span style={{ overflow: 'hidden', textOverflow: 'ellipsis', whiteSpace: 'nowrap' }}>
                {member.fullName}
              </span>
            </div>
            <button
              type="button"
              className="btn btn-crimson btn-icon"
              onClick={onLogout}
              aria-label={t('logout', isTamil)}
              title={t('logout', isTamil)}
            >
              <Icon name="logout" size={18} />
            </button>
          </div>
        </header>

        <main className="portal-content">
          {/* Mobile Search Bar (< 768px) */}
          <div className="mobile-search-wrap">
            <span className="search-icon">
              <Icon name="search" size={16} />
            </span>
            <input
              type="search"
              className="search-input"
              value={search}
              onChange={(e) => setSearch(e.target.value)}
              onFocus={() => setSearchFocused(true)}
              onBlur={() => setTimeout(() => setSearchFocused(false), 160)}
              placeholder={t('search_placeholder', isTamil)}
              aria-label={t('search_placeholder', isTamil)}
            />
            {renderSearchDropdown()}
          </div>

          {children}

          <footer className="portal-footer">
            <span>{t('institution', isTamil)} • {t('location', isTamil)}</span>
            <span className="text-cyan-sec">{t('prototype_badge', isTamil)}</span>
          </footer>
        </main>
      </div>
    </div>
  );
}
