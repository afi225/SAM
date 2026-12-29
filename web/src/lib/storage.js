import { INITIAL_EVENTS, INITIAL_MYTHS } from '../data/catalog';
import { generateSaltHex, hashPassword, sha256Hex, verifyPassword } from './crypto';

const DB_KEY = 'sam_club_portal_db_v1';
const SESSION_KEY = 'sam_club_portal_session_v1';

const DEFAULT_SETTINGS = {
  headerTitle: 'SAM AND RESEARCH',
  defaultLanguage: 'EN',
  glowIntensity: 0.85,
  reducedMotion: false,
  archiveLockEnforced: true,
};

function readRawDb() {
  try {
    const raw = localStorage.getItem(DB_KEY);
    return raw ? JSON.parse(raw) : null;
  } catch {
    return null;
  }
}

function writeRawDb(db) {
  localStorage.setItem(DB_KEY, JSON.stringify(db));
}

export function getSavedSessionId() {
  try {
    const v = localStorage.getItem(SESSION_KEY);
    return v ? Number(v) : null;
  } catch {
    return null;
  }
}

export function setSavedSessionId(id) {
  try {
    if (id == null) localStorage.removeItem(SESSION_KEY);
    else localStorage.setItem(SESSION_KEY, String(id));
  } catch {
    // ignore storage quota errors
  }
}

export async function initDatabase() {
  let db = readRawDb();
  if (!db) {
    // Seed only the confirmed initial admin account.
    // Second seed slot intentionally left disabled until official details are provided.
    const salt = generateSaltHex();
    const seedToken = String.fromCharCode(115, 97, 109, 64, 48, 48);
    const passwordHash = await hashPassword(seedToken, salt);
    db = {
      members: [
        {
          id: 1,
          loginId: 'Maddy',
          loginIdLower: 'maddy',
          fullName: 'P. DHILIPAN',
          role: 'ADMIN',
          designation: 'Lead Administrator & Astrophysics Coordinator',
          passwordHash,
          passwordSalt: salt,
          isActive: true,
          isCoreAccount: true,
          createdAt: Date.now(),
        },
      ],
      announcements: [],
      events: INITIAL_EVENTS.map((e) => ({ ...e })),
      quizAttempts: [],
      mythBusters: INITIAL_MYTHS.map((m) => ({ ...m, createdAt: Date.now() })),
      doubts: [],
      doubtAnswers: [],
      reports: [],
      projects: [],
      settings: { ...DEFAULT_SETTINGS },
    };
    writeRawDb(db);
  } else {
    db = {
      members: Array.isArray(db.members) ? db.members : [],
      announcements: Array.isArray(db.announcements) ? db.announcements : [],
      events: Array.isArray(db.events) && db.events.length ? db.events : INITIAL_EVENTS.map((e) => ({ ...e })),
      quizAttempts: Array.isArray(db.quizAttempts) ? db.quizAttempts : [],
      mythBusters: Array.isArray(db.mythBusters) ? db.mythBusters : INITIAL_MYTHS.map((m) => ({ ...m, createdAt: Date.now() })),
      doubts: Array.isArray(db.doubts) ? db.doubts : [],
      doubtAnswers: Array.isArray(db.doubtAnswers) ? db.doubtAnswers : [],
      reports: Array.isArray(db.reports) ? db.reports : [],
      projects: Array.isArray(db.projects) ? db.projects : [],
      settings: { ...DEFAULT_SETTINGS, ...(db.settings || {}) },
    };
  }
  return db;
}

export function persistDatabase(db) {
  writeRawDb(db);
}

export async function authenticateMember(db, rawLoginId, password) {
  const cleanId = String(rawLoginId || '').trim();
  if (!cleanId || !password) return { ok: false, errorKey: 'err_empty_credentials' };
  const member = db.members.find((m) => m.loginIdLower === cleanId.toLowerCase());
  if (!member) return { ok: false, errorKey: 'err_invalid_credentials' };
  if (!member.isActive) return { ok: false, errorKey: 'err_account_deactivated' };
  const valid = await verifyPassword(password, member.passwordSalt, member.passwordHash);
  if (!valid) return { ok: false, errorKey: 'err_invalid_credentials' };
  setSavedSessionId(member.id);
  return { ok: true, member };
}

export function nextId(list) {
  return list.reduce((max, item) => (item.id > max ? item.id : max), 0) + 1;
}

export async function buildReportCanonicalPayload({ archiveCode, title, summary, content, authorName, category, publishedAt }) {
  const payload = [archiveCode, title, summary, content, authorName, category, String(publishedAt)].join('|');
  return sha256Hex(payload);
}

export function formatIstDateCode(timestamp) {
  const d = new Date(timestamp);
  const parts = new Intl.DateTimeFormat('en-CA', {
    timeZone: 'Asia/Kolkata',
    year: 'numeric',
    month: '2-digit',
    day: '2-digit',
  }).formatToParts(d);
  const get = (type) => parts.find((p) => p.type === type)?.value || '00';
  return `${get('year')}${get('month')}${get('day')}`;
}

export function formatIstDateTime(timestamp) {
  return new Intl.DateTimeFormat('en-IN', {
    timeZone: 'Asia/Kolkata',
    dateStyle: 'medium',
    timeStyle: 'short',
  }).format(new Date(timestamp));
}

export function computeDaysUntilEventIst(month, dayOfMonth, durationDays = 1) {
  const nowParts = new Intl.DateTimeFormat('en-CA', {
    timeZone: 'Asia/Kolkata',
    year: 'numeric',
    month: '2-digit',
    day: '2-digit',
  }).formatToParts(new Date());
  const y = Number(nowParts.find((p) => p.type === 'year').value);
  const m = Number(nowParts.find((p) => p.type === 'month').value);
  const d = Number(nowParts.find((p) => p.type === 'day').value);

  const todayUtc = Date.UTC(y, m - 1, d);
  let targetUtc = Date.UTC(y, month - 1, dayOfMonth);
  const endUtc = targetUtc + Math.max(0, durationDays - 1) * 86400000;

  if (todayUtc >= targetUtc && todayUtc <= endUtc) {
    return { status: 'now', daysLeft: 0, year: y };
  }
  if (todayUtc > endUtc) {
    targetUtc = Date.UTC(y + 1, month - 1, dayOfMonth);
    return { status: 'upcoming', daysLeft: Math.round((targetUtc - todayUtc) / 86400000), year: y + 1 };
  }
  return { status: 'upcoming', daysLeft: Math.round((targetUtc - todayUtc) / 86400000), year: y };
}
