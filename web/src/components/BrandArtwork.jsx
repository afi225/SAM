// Custom inline SVG SAM CLUB logo & cosmic hero artwork

export function SamLogo({ compact = false, title = 'SAM AND RESEARCH' }) {
  return (
    <div style={{ display: 'inline-flex', alignItems: 'center', gap: 10, minWidth: 0 }}>
      <svg
        width={compact ? 36 : 44}
        height={compact ? 36 : 44}
        viewBox="0 0 64 64"
        role="img"
        aria-label="SAM CLUB Emblem"
        style={{ flexShrink: 0, filter: 'drop-shadow(0 0 10px rgba(0,240,255,0.45))' }}
      >
        <defs>
          <linearGradient id="samCyan" x1="0" y1="0" x2="1" y2="1">
            <stop offset="0%" stopColor="#00F0FF" />
            <stop offset="55%" stopColor="#38BDF8" />
            <stop offset="100%" stopColor="#A855F7" />
          </linearGradient>
        </defs>
        <rect x="2" y="2" width="60" height="60" rx="16" fill="#060D22" stroke="url(#samCyan)" strokeWidth="2" />
        <ellipse cx="32" cy="32" rx="23" ry="9.5" transform="rotate(-24 32 32)" fill="none" stroke="#38BDF8" strokeWidth="1.6" strokeOpacity="0.8" />
        {/* Infinity-orbit emblem */}
        <path
          d="M15 32c0-6.5 4.8-10.5 10-10.5 6 0 6.8 10.5 14 10.5 5.2 0 10-4 10-10.5"
          fill="none"
          stroke="url(#samCyan)"
          strokeWidth="2.6"
          strokeLinecap="round"
        />
        <path
          d="M15 32c0 6.5 4.8 10.5 10 10.5 6 0 6.8-10.5 14-10.5 5.2 0 10 4 10 10.5"
          fill="none"
          stroke="#00F0FF"
          strokeWidth="2.2"
          strokeLinecap="round"
          strokeOpacity="0.85"
        />
        {/* Math glyphs π Σ ∫ */}
        <text x="16" y="16" fill="#7DD3FC" fontSize="9" fontFamily="serif" fontWeight="700">π</text>
        <text x="44" y="17" fill="#C084FC" fontSize="9" fontFamily="serif" fontWeight="700">Σ</text>
        <text x="45" y="54" fill="#00F0FF" fontSize="11" fontFamily="serif" fontWeight="700">∫</text>
        <circle cx="32" cy="32" r="3.4" fill="#F8FAFC" />
        <circle cx="52" cy="23" r="2.2" fill="#00F0FF" />
      </svg>
      {!compact && (
        <div style={{ minWidth: 0, lineHeight: 1.15 }}>
          <div
            className="font-display text-cyan"
            style={{
              fontSize: '0.94rem',
              fontWeight: 800,
              whiteSpace: 'nowrap',
              overflow: 'hidden',
              textOverflow: 'ellipsis',
            }}
          >
            {title}
          </div>
          <div className="font-tech text-muted" style={{ fontSize: '0.72rem', letterSpacing: '0.08em' }}>
            RDGMS • MUTHUPETTAI
          </div>
        </div>
      )}
    </div>
  );
}

export function HeroSpaceArtwork() {
  return (
    <svg
      viewBox="0 0 420 260"
      role="img"
      aria-label="Spiral galaxy, orbital space station, and astronaut with SAM shoulder patch"
      style={{ width: '100%', height: 'auto', maxHeight: 240, margin: '0 auto' }}
    >
      <defs>
        <radialGradient id="galaxyCore" cx="50%" cy="50%" r="50%">
          <stop offset="0%" stopColor="#F8FAFC" stopOpacity="0.95" />
          <stop offset="28%" stopColor="#00F0FF" stopOpacity="0.65" />
          <stop offset="65%" stopColor="#6366F1" stopOpacity="0.28" />
          <stop offset="100%" stopColor="#030712" stopOpacity="0" />
        </radialGradient>
        <linearGradient id="ringGrad" x1="0" y1="0" x2="1" y2="0">
          <stop offset="0%" stopColor="#00F0FF" stopOpacity="0.15" />
          <stop offset="50%" stopColor="#00F0FF" stopOpacity="0.9" />
          <stop offset="100%" stopColor="#A855F7" stopOpacity="0.35" />
        </linearGradient>
      </defs>

      {/* Spiral Galaxy */}
      <circle cx="150" cy="130" r="105" fill="url(#galaxyCore)" />
      <g transform="translate(150 130) rotate(-18)" opacity="0.82">
        <ellipse cx="0" cy="0" rx="92" ry="30" fill="none" stroke="url(#ringGrad)" strokeWidth="2.2" />
        <ellipse cx="0" cy="0" rx="68" ry="20" fill="none" stroke="#38BDF8" strokeWidth="1.5" strokeDasharray="8 6" />
        <ellipse cx="0" cy="0" rx="44" ry="12" fill="none" stroke="#A855F7" strokeWidth="1.4" />
        <circle cx="0" cy="0" r="9" fill="#F8FAFC" />
      </g>

      {/* Planet & Orbit */}
      <circle cx="315" cy="168" r="36" fill="#0B1D3E" stroke="#38BDF8" strokeWidth="1.4" />
      <path d="M279 168a36 36 0 0 1 72 0" fill="rgba(0,240,255,0.12)" />
      <ellipse cx="315" cy="168" rx="62" ry="16" transform="rotate(-14 315 168)" fill="none" stroke="url(#ringGrad)" strokeWidth="2" />

      {/* Orbital Space Station */}
      <g transform="translate(268 48) rotate(12)">
        <rect x="-42" y="-12" width="22" height="24" rx="2" fill="#0E7490" stroke="#00F0FF" strokeWidth="1" />
        <rect x="20" y="-12" width="22" height="24" rx="2" fill="#0E7490" stroke="#00F0FF" strokeWidth="1" />
        <rect x="-20" y="-3" width="40" height="6" rx="2" fill="#CBD5E1" />
        <rect x="-6" y="-11" width="12" height="22" rx="4" fill="#F8FAFC" stroke="#38BDF8" strokeWidth="1" />
        <line x1="-31" y1="-12" x2="-31" y2="12" stroke="#00F0FF" strokeWidth="0.6" />
        <line x1="31" y1="-12" x2="31" y2="12" stroke="#00F0FF" strokeWidth="0.6" />
      </g>

      {/* Stylized Astronaut with SAM Patch */}
      <g transform="translate(110 156)">
        <circle cx="0" cy="-16" r="14" fill="#E2E8F0" stroke="#38BDF8" strokeWidth="1.5" />
        <ellipse cx="3" cy="-16" rx="9" ry="7" fill="#0B142B" stroke="#00F0FF" strokeWidth="1.2" />
        <path d="M-2 -18 Q4 -21 7 -17" fill="none" stroke="#00F0FF" strokeWidth="1" opacity="0.8" />
        <rect x="-13" y="-1" width="26" height="30" rx="8" fill="#F1F5F9" stroke="#94A3B8" strokeWidth="1" />
        {/* SAM Shoulder Patch */}
        <circle cx="-11" cy="7" r="5" fill="#060D22" stroke="#00F0FF" strokeWidth="1" />
        <text x="-11" y="9" textAnchor="middle" fill="#00F0FF" fontSize="3.4" fontWeight="700" fontFamily="sans-serif">SAM</text>
        <rect x="-6" y="6" width="12" height="10" rx="2" fill="#0F172A" stroke="#38BDF8" strokeWidth="0.8" />
        <circle cx="-2" cy="11" r="1.5" fill="#00F0FF" />
        <circle cx="2" cy="11" r="1.5" fill="#10B981" />
        {/* Legs */}
        <rect x="-10" y="29" width="8" height="18" rx="4" fill="#E2E8F0" />
        <rect x="2" y="29" width="8" height="18" rx="4" fill="#E2E8F0" />
      </g>

      {/* Ambient Stars */}
      <g fill="#F8FAFC">
        <circle cx="38" cy="40" r="1.6" />
        <circle cx="88" cy="24" r="1.1" />
        <circle cx="195" cy="30" r="1.8" fill="#00F0FF" />
        <circle cx="370" cy="42" r="1.5" />
        <circle cx="390" cy="112" r="1.3" fill="#C084FC" />
        <circle cx="52" cy="212" r="1.4" fill="#38BDF8" />
        <circle cx="222" cy="222" r="1.2" />
      </g>
    </svg>
  );
}
