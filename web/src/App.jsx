import { useEffect, useState } from 'react';
import { t } from './data/strings';
import { generateSaltHex, hashPassword } from './lib/crypto';
import {
  authenticateMember,
  buildReportCanonicalPayload,
  formatIstDateCode,
  getSavedSessionId,
  initDatabase,
  nextId,
  persistDatabase,
  setSavedSessionId,
} from './lib/storage';
import { StarfieldCanvas } from './components/StarfieldCanvas';
import { PortalShell } from './components/PortalShell';
import { LoginScreen } from './screens/LoginScreen';
import { DashboardScreen } from './screens/DashboardScreen';
import { NightSkyScreen } from './screens/NightSkyScreen';
import { MathSolverScreen } from './screens/MathSolverScreen';
import { ScienceLabScreen } from './screens/ScienceLabScreen';
import { DuelScreen, QuizArenaScreen } from './screens/QuizDuelScreens';
import { DoubtWallScreen, MythBustersScreen, WeekendReportsScreen } from './screens/CommunityScreens';
import { ActivityCalendarScreen, ProjectGalleryScreen, TheoryLibraryScreen } from './screens/ResourcesScreens';
import { AdminCommandScreen, SettingsScreen } from './screens/AdminSettingsScreens';

export default function App() {
  const [db, setDb] = useState(null);
  const [bootError, setBootError] = useState('');
  const [memberId, setMemberId] = useState(null);
  const [route, setRoute] = useState('dashboard');
  const [lang, setLang] = useState('EN');
  const [glowIntensity, setGlowIntensity] = useState(0.85);
  const [reducedMotion, setReducedMotion] = useState(false);
  const [toast, setToast] = useState('');

  const isTamil = lang === 'TA';

  useEffect(() => {
    let active = true;
    initDatabase()
      .then((loaded) => {
        if (!active) return;
        setDb(loaded);
        setLang(loaded.settings.defaultLanguage === 'TA' ? 'TA' : 'EN');
        setGlowIntensity(typeof loaded.settings.glowIntensity === 'number' ? loaded.settings.glowIntensity : 0.85);
        setReducedMotion(Boolean(loaded.settings.reducedMotion));

        const savedId = getSavedSessionId();
        if (savedId) {
          const found = loaded.members.find((m) => m.id === savedId && m.isActive);
          if (found) setMemberId(found.id);
          else setSavedSessionId(null);
        }
      })
      .catch(() => {
        if (active) setBootError('Unable to initialize portal storage. Check browser privacy settings.');
      });
    return () => {
      active = false;
    };
  }, []);

  useEffect(() => {
    document.documentElement.style.setProperty('--glow', String(glowIntensity));
    document.body.classList.toggle('reduced-motion', reducedMotion);
    document.body.classList.toggle('lang-ta', isTamil);
    document.documentElement.lang = isTamil ? 'ta' : 'en';
  }, [glowIntensity, reducedMotion, isTamil]);

  const notify = (msg) => {
    setToast(msg);
    setTimeout(() => setToast((curr) => (curr === msg ? '' : curr)), 3200);
  };

  const commit = (updater) => {
    setDb((prev) => {
      const next = updater(prev);
      persistDatabase(next);
      return next;
    });
  };

  if (bootError) {
    return (
      <div className="center-screen">
        <div className="card card-highlight" style={{ maxWidth: 460 }}>
          <h1 className="section-title text-crimson">Storage Error</h1>
          <p className="text-sm text-muted">{bootError}</p>
        </div>
      </div>
    );
  }

  if (!db) {
    return (
      <div className="center-screen">
        <div className="spinner" aria-label="Loading SAM CLUB portal" />
        <p className="font-tech text-cyan text-sm" style={{ marginTop: 14 }}>
          INITIALIZING SAM CLUB PORTAL…
        </p>
      </div>
    );
  }

  const member = db.members.find((m) => m.id === memberId && m.isActive) || null;

  const handleLogin = async (loginId, password) => {
    const res = await authenticateMember(db, loginId, password);
    if (res.ok) {
      setMemberId(res.member.id);
      setRoute('dashboard');
    }
    return res;
  };

  const handleLogout = () => {
    setSavedSessionId(null);
    setMemberId(null);
    setRoute('dashboard');
  };

  const handleToggleGlow = () => {
    setGlowIntensity((g) => (g > 0.4 ? 0.2 : 0.9));
  };

  const handleRecordAttempt = (attempt) => {
    commit((prev) => ({
      ...prev,
      quizAttempts: [
        { id: nextId(prev.quizAttempts), memberId: member.id, memberName: member.fullName, ...attempt, createdAt: Date.now() },
        ...prev.quizAttempts,
      ],
    }));
  };

  const handleSubmitMyth = ({ category, mythEn, factEn, explanationEn, reference }) => {
    if (mythEn.trim().length < 8 || factEn.trim().length < 5 || explanationEn.trim().length < 10) {
      return { ok: false, errorKey: 'err_fill_required' };
    }
    commit((prev) => ({
      ...prev,
      mythBusters: [
        {
          id: nextId(prev.mythBusters),
          category,
          mythEn: mythEn.trim(),
          mythTa: mythEn.trim(),
          factEn: factEn.trim(),
          factTa: factEn.trim(),
          explanationEn: explanationEn.trim(),
          explanationTa: explanationEn.trim(),
          reference: reference.trim() || 'Member Submission',
          submittedBy: member.fullName,
          status: member.role === 'ADMIN' ? 'APPROVED' : 'PENDING',
          createdAt: Date.now(),
        },
        ...prev.mythBusters,
      ],
    }));
    return { ok: true };
  };

  const handlePostDoubt = (subject, questionText) => {
    const clean = questionText.trim();
    if (clean.length < 8) return { ok: false, errorKey: 'err_fill_required' };
    if (db.doubts.some((d) => d.questionText.toLowerCase() === clean.toLowerCase())) {
      return { ok: false, errorKey: 'err_duplicate_doubt' };
    }
    commit((prev) => ({
      ...prev,
      doubts: [
        { id: nextId(prev.doubts), subject, questionText: clean, authorId: member.id, authorName: member.fullName, stars: 0, createdAt: Date.now() },
        ...prev.doubts,
      ],
    }));
    return { ok: true };
  };

  const handleUpvote = (id) => {
    commit((prev) => ({
      ...prev,
      doubts: prev.doubts.map((d) => (d.id === id ? { ...d, stars: d.stars + 1 } : d)),
    }));
  };

  const handlePostAnswer = (doubtId, text) => {
    const clean = text.trim();
    if (clean.length < 3) return { ok: false, errorKey: 'err_fill_required' };
    commit((prev) => ({
      ...prev,
      doubtAnswers: [
        ...prev.doubtAnswers,
        {
          id: nextId(prev.doubtAnswers),
          doubtId,
          answerText: clean,
          authorId: member.id,
          authorName: member.fullName,
          authorRole: member.role,
          isVerified: member.role === 'ADMIN',
          createdAt: Date.now(),
        },
      ],
    }));
    return { ok: true };
  };

  const handleToggleVerify = (answerId, isVerified) => {
    if (member.role !== 'ADMIN') return;
    commit((prev) => ({
      ...prev,
      doubtAnswers: prev.doubtAnswers.map((a) => (a.id === answerId ? { ...a, isVerified } : a)),
    }));
  };

  const handlePublishReport = async ({ title, summary, content, category }) => {
    if (member.role !== 'ADMIN') return { ok: false, errorKey: 'err_admin_only' };
    if (title.trim().length < 4 || summary.trim().length < 10 || content.trim().length < 20) {
      return { ok: false, errorKey: 'err_invalid_report' };
    }
    const publishedAt = Date.now();
    const archiveCode = `SAM-WR-${formatIstDateCode(publishedAt)}-${String(db.reports.length + 1).padStart(3, '0')}`;
    const cleanTitle = title.trim();
    const cleanSummary = summary.trim();
    const cleanContent = content.trim();
    const cleanCat = category.trim() || 'Research';
    const sha256Hash = await buildReportCanonicalPayload({
      archiveCode,
      title: cleanTitle,
      summary: cleanSummary,
      content: cleanContent,
      authorName: member.fullName,
      category: cleanCat,
      publishedAt,
    });
    const frozenReport = Object.freeze({
      id: nextId(db.reports),
      archiveCode,
      title: cleanTitle,
      summary: cleanSummary,
      content: cleanContent,
      authorName: member.fullName,
      authorRole: member.designation,
      category: cleanCat,
      publishedAt,
      sha256Hash,
      isLocked: true,
    });
    commit((prev) => ({ ...prev, reports: [frozenReport, ...prev.reports] }));
    notify(t('report_published', isTamil));
    return { ok: true };
  };

  const handleSubmitProject = ({ title, subject, description, objective, methodology, results }) => {
    if (title.trim().length < 4 || description.trim().length < 10 || objective.trim().length < 6) {
      return { ok: false, errorKey: 'err_fill_required' };
    }
    commit((prev) => ({
      ...prev,
      projects: [
        {
          id: nextId(prev.projects),
          title: title.trim(),
          subject,
          description: description.trim(),
          objective: objective.trim(),
          methodology: methodology.trim() || 'Standard experimental/analytical procedure.',
          results: results.trim() || 'Preliminary results recorded.',
          studentId: member.id,
          studentName: member.fullName,
          status: member.role === 'ADMIN' ? 'APPROVED' : 'PENDING',
          createdAt: Date.now(),
        },
        ...prev.projects,
      ],
    }));
    return { ok: true };
  };

  const handleCreateMember = async ({ loginId, fullName, role, designation, password }) => {
    if (member.role !== 'ADMIN') return { ok: false, errorKey: 'err_admin_only' };
    const cleanId = loginId.trim();
    const cleanName = fullName.trim();
    if (cleanId.length < 3 || cleanName.length < 2 || password.length < 6) {
      return { ok: false, errorKey: 'err_invalid_member_input' };
    }
    if (db.members.some((m) => m.loginIdLower === cleanId.toLowerCase())) {
      return { ok: false, errorKey: 'err_duplicate_login_id' };
    }
    const salt = generateSaltHex();
    const passwordHash = await hashPassword(password, salt);
    commit((prev) => ({
      ...prev,
      members: [
        ...prev.members,
        {
          id: nextId(prev.members),
          loginId: cleanId,
          loginIdLower: cleanId.toLowerCase(),
          fullName: cleanName,
          role: role === 'ADMIN' ? 'ADMIN' : 'STUDENT',
          designation: designation.trim() || (role === 'ADMIN' ? 'Research Administrator' : 'Student Researcher'),
          passwordHash,
          passwordSalt: salt,
          isActive: true,
          isCoreAccount: false,
          createdAt: Date.now(),
        },
      ],
    }));
    return { ok: true };
  };

  const handleToggleMember = (id) => {
    if (member.role !== 'ADMIN') return;
    const target = db.members.find((m) => m.id === id);
    if (!target || target.isCoreAccount) {
      notify(t('err_core_account_protected', isTamil));
      return;
    }
    commit((prev) => ({
      ...prev,
      members: prev.members.map((m) => (m.id === id ? { ...m, isActive: !m.isActive } : m)),
    }));
  };

  const handleUpdateMythStatus = (id, status) => {
    if (member.role !== 'ADMIN') return;
    commit((prev) => ({
      ...prev,
      mythBusters: prev.mythBusters.map((m) => (m.id === id ? { ...m, status } : m)),
    }));
  };

  const handleUpdateProjectStatus = (id, status) => {
    if (member.role !== 'ADMIN') return;
    commit((prev) => ({
      ...prev,
      projects: prev.projects.map((p) => (p.id === id ? { ...p, status } : p)),
    }));
  };

  const handleAddAnnouncement = ({ titleEn, bodyEn, category }) => {
    if (member.role !== 'ADMIN' || titleEn.trim().length < 3 || bodyEn.trim().length < 6) return { ok: false };
    commit((prev) => ({
      ...prev,
      announcements: [
        {
          id: nextId(prev.announcements),
          titleEn: titleEn.trim(),
          titleTa: titleEn.trim(),
          bodyEn: bodyEn.trim(),
          bodyTa: bodyEn.trim(),
          category: category.trim() || 'Research',
          authorName: member.fullName,
          createdAt: Date.now(),
        },
        ...prev.announcements,
      ],
    }));
    return { ok: true };
  };

  const handleDeleteAnnouncement = (id) => {
    if (member.role !== 'ADMIN') return;
    commit((prev) => ({ ...prev, announcements: prev.announcements.filter((a) => a.id !== id) }));
  };

  const handleAddEvent = ({ titleEn, descriptionEn, category, month, day, durationDays }) => {
    if (member.role !== 'ADMIN' || titleEn.trim().length < 3) return { ok: false };
    commit((prev) => ({
      ...prev,
      events: [
        ...prev.events,
        {
          id: nextId(prev.events),
          titleEn: titleEn.trim(),
          titleTa: titleEn.trim(),
          descriptionEn: descriptionEn.trim(),
          descriptionTa: descriptionEn.trim(),
          category: category.trim() || 'Science',
          month: Math.min(12, Math.max(1, month)),
          dayOfMonth: Math.min(31, Math.max(1, day)),
          durationDays: Math.min(30, Math.max(1, durationDays || 1)),
          isRecurringAnnual: true,
        },
      ],
    }));
    return { ok: true };
  };

  const handleSaveSettings = (headerTitle) => {
    if (member.role !== 'ADMIN') return;
    commit((prev) => ({
      ...prev,
      settings: {
        ...prev.settings,
        headerTitle: headerTitle.trim() || 'SAM AND RESEARCH',
        defaultLanguage: lang,
        glowIntensity,
        reducedMotion,
      },
    }));
    notify(t('settings_saved', isTamil));
  };

  const renderScreen = () => {
    switch (route) {
      case 'night-sky':
        return <NightSkyScreen isTamil={isTamil} />;
      case 'quiz':
        return <QuizArenaScreen db={db} isTamil={isTamil} onRecordAttempt={handleRecordAttempt} />;
      case 'duel':
        return <DuelScreen isTamil={isTamil} />;
      case 'math':
        return <MathSolverScreen isTamil={isTamil} />;
      case 'myths':
        return <MythBustersScreen db={db} member={member} isTamil={isTamil} onSubmitMyth={handleSubmitMyth} />;
      case 'doubts':
        return (
          <DoubtWallScreen
            db={db}
            member={member}
            isTamil={isTamil}
            onPostDoubt={handlePostDoubt}
            onUpvote={handleUpvote}
            onPostAnswer={handlePostAnswer}
            onToggleVerify={handleToggleVerify}
          />
        );
      case 'reports':
        return <WeekendReportsScreen db={db} member={member} isTamil={isTamil} onPublishReport={handlePublishReport} />;
      case 'lab':
        return <ScienceLabScreen isTamil={isTamil} reducedMotion={reducedMotion} />;
      case 'library':
        return <TheoryLibraryScreen isTamil={isTamil} />;
      case 'gallery':
        return <ProjectGalleryScreen db={db} member={member} isTamil={isTamil} onSubmitProject={handleSubmitProject} />;
      case 'calendar':
        return <ActivityCalendarScreen db={db} member={member} isTamil={isTamil} onAddEvent={handleAddEvent} />;
      case 'admin':
        return (
          <AdminCommandScreen
            db={db}
            member={member}
            isTamil={isTamil}
            onCreateMember={handleCreateMember}
            onToggleMember={handleToggleMember}
            onUpdateMythStatus={handleUpdateMythStatus}
            onUpdateProjectStatus={handleUpdateProjectStatus}
            onAddAnnouncement={handleAddAnnouncement}
            onDeleteAnnouncement={handleDeleteAnnouncement}
            onNotify={notify}
          />
        );
      case 'settings':
        return (
          <SettingsScreen
            db={db}
            member={member}
            isTamil={isTamil}
            glowIntensity={glowIntensity}
            reducedMotion={reducedMotion}
            onChangeLanguage={setLang}
            onChangeGlow={setGlowIntensity}
            onChangeReducedMotion={setReducedMotion}
            onSavePortalSettings={handleSaveSettings}
          />
        );
      case 'dashboard':
      default:
        return <DashboardScreen db={db} member={member} isTamil={isTamil} onNavigate={setRoute} />;
    }
  };

  return (
    <>
      <StarfieldCanvas reducedMotion={reducedMotion} glowIntensity={glowIntensity} />
      {!member ? (
        <LoginScreen
          isTamil={isTamil}
          onToggleLanguage={() => setLang((l) => (l === 'EN' ? 'TA' : 'EN'))}
          onLogin={handleLogin}
          headerTitle={db.settings.headerTitle}
        />
      ) : (
        <PortalShell
          activeRoute={route}
          onNavigate={setRoute}
          member={member}
          db={db}
          isTamil={isTamil}
          onToggleLanguage={() => setLang((l) => (l === 'EN' ? 'TA' : 'EN'))}
          glowIntensity={glowIntensity}
          onToggleGlow={handleToggleGlow}
          onSwitchUser={handleLogout}
          onLogout={handleLogout}
        >
          {renderScreen()}
        </PortalShell>
      )}
      {toast && (
        <div className="toast-container" role="status" aria-live="polite">
          <div className="toast">{toast}</div>
        </div>
      )}
    </>
  );
}
