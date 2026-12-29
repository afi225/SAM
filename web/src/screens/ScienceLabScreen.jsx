import { useEffect, useMemo, useRef, useState } from 'react';
import { PH_SUBSTANCES, PLANETS } from '../data/catalog';
import { t } from '../data/strings';

function SolarSystemLab({ isTamil, reducedMotion }) {
  const [speed, setSpeed] = useState(1);
  const [tilt, setTilt] = useState(0.55);
  const [playing, setPlaying] = useState(true);
  const [selectedId, setSelectedId] = useState('earth');
  const canvasRef = useRef(null);
  const angleRef = useRef(0);

  const selectedPlanet = useMemo(
    () => PLANETS.find((p) => p.id === selectedId) || PLANETS[2],
    [selectedId]
  );

  useEffect(() => {
    const canvas = canvasRef.current;
    if (!canvas) return;
    const ctx = canvas.getContext('2d');
    if (!ctx) return;

    const W = 700;
    const H = 420;
    canvas.width = W;
    canvas.height = H;
    let raf = null;
    let last = performance.now();

    const draw = (now) => {
      const dt = Math.min(0.05, (now - last) / 1000);
      last = now;
      if (playing && !reducedMotion) {
        angleRef.current += dt * speed * 0.85;
      }

      ctx.fillStyle = '#030817';
      ctx.fillRect(0, 0, W, H);
      const cx = W / 2;
      const cy = H / 2;
      const maxRx = Math.min(W, H) * 0.64;

      // Subtle background stars
      for (let i = 0; i < 65; i++) {
        ctx.fillStyle = `rgba(248,250,252,${0.18 + (i % 4) * 0.14})`;
        ctx.fillRect(((i * 113.7) % 1) * W, ((i * 71.3) % 1) * H, 1.5, 1.5);
      }

      // Draw orbits first
      for (const p of PLANETS) {
        if (p.orbitRatio === 0) continue;
        const rx = maxRx * p.orbitRatio;
        const ry = rx * tilt;
        ctx.strokeStyle = p.id === selectedId ? 'rgba(0,240,255,0.68)' : 'rgba(56,189,248,0.26)';
        ctx.lineWidth = p.id === selectedId ? 1.8 : 1;
        ctx.beginPath();
        ctx.ellipse(cx, cy, rx, ry, 0, 0, Math.PI * 2);
        ctx.stroke();
      }

      // Draw bodies sorted by y for pseudo-3D depth
      const rendered = PLANETS.map((p) => {
        if (p.orbitRatio === 0) return { p, x: cx, y: cy };
        const a = angleRef.current * p.speed + p.orbitRatio * 6;
        return { p, x: cx + Math.cos(a) * maxRx * p.orbitRatio, y: cy + Math.sin(a) * maxRx * p.orbitRatio * tilt };
      }).sort((a, b) => a.y - b.y);

      for (const { p, x, y } of rendered) {
        if (p.id === 'sun') {
          const glow = ctx.createRadialGradient(x, y, 4, x, y, p.radius * 2.5);
          glow.addColorStop(0, '#FEF08A');
          glow.addColorStop(0.4, 'rgba(245,158,11,0.65)');
          glow.addColorStop(1, 'rgba(245,158,11,0)');
          ctx.fillStyle = glow;
          ctx.beginPath();
          ctx.arc(x, y, p.radius * 2.5, 0, Math.PI * 2);
          ctx.fill();
        }
        ctx.fillStyle = p.color;
        ctx.beginPath();
        ctx.arc(x, y, p.radius, 0, Math.PI * 2);
        ctx.fill();

        if (p.id === selectedId) {
          ctx.strokeStyle = '#00F0FF';
          ctx.lineWidth = 2;
          ctx.beginPath();
          ctx.arc(x, y, p.radius + 6, 0, Math.PI * 2);
          ctx.stroke();
        }
        ctx.fillStyle = '#E2E8F0';
        ctx.font = '600 12px Plus Jakarta Sans, sans-serif';
        ctx.fillText(isTamil ? p.nameTa : p.nameEn, x + p.radius + 6, y + 4);
      }

      if (playing && !reducedMotion) {
        raf = requestAnimationFrame(draw);
      }
    };

    raf = requestAnimationFrame(draw);
    return () => {
      if (raf) cancelAnimationFrame(raf);
    };
  }, [speed, tilt, playing, selectedId, isTamil, reducedMotion]);

  return (
    <div className="split-wide">
      <div className="card card-highlight stack">
        <div className="alert alert-warn">{t('scale_warning', isTamil)}</div>
        <div className="canvas-frame">
          <canvas ref={canvasRef} aria-label="Interactive Solar System orbital simulation" />
        </div>
        <div className="chips">
          {PLANETS.map((p) => (
            <button
              key={p.id}
              type="button"
              className={`chip ${p.id === selectedId ? 'chip-active' : ''}`}
              onClick={() => setSelectedId(p.id)}
            >
              {isTamil ? p.nameTa : p.nameEn}
            </button>
          ))}
        </div>
      </div>

      <div className="stack">
        <div className="card stack">
          <div className="row-between">
            <span className="font-semibold text-sm">{t('orbital_speed', isTamil)}: {speed.toFixed(1)}×</span>
            <button type="button" className="btn btn-outline btn-sm" onClick={() => setPlaying((v) => !v)}>
              {playing ? 'Pause' : 'Play'}
            </button>
          </div>
          <input type="range" className="range-slider" min="0.2" max="3" step="0.1" value={speed} onChange={(e) => setSpeed(Number(e.target.value))} />
          <div className="text-sm font-semibold">{t('tilt_angle', isTamil)}: {Math.round(tilt * 100)}%</div>
          <input type="range" className="range-slider" min="0.25" max="1" step="0.05" value={tilt} onChange={(e) => setTilt(Number(e.target.value))} />
        </div>

        <div className="card card-highlight stack">
          <div className="row-between">
            <h2 className="section-title">{isTamil ? selectedPlanet.nameTa : selectedPlanet.nameEn}</h2>
            <span className="badge" style={{ borderColor: selectedPlanet.color, color: selectedPlanet.color }}>
              {selectedPlanet.distanceKm}
            </span>
          </div>
          <div className="grid-2" style={{ gap: 10 }}>
            <div style={{ padding: 10, borderRadius: 10, background: 'rgba(3,7,18,0.55)', border: '1px solid var(--border)' }}>
              <div className="text-xs text-muted">Diameter</div>
              <div className="text-sm font-bold">{selectedPlanet.diameterKm}</div>
            </div>
            <div style={{ padding: 10, borderRadius: 10, background: 'rgba(3,7,18,0.55)', border: '1px solid var(--border)' }}>
              <div className="text-xs text-muted">Temperature</div>
              <div className="text-sm font-bold">{selectedPlanet.tempC}</div>
            </div>
            <div style={{ padding: 10, borderRadius: 10, background: 'rgba(3,7,18,0.55)', border: '1px solid var(--border)' }}>
              <div className="text-xs text-muted">Moons</div>
              <div className="text-sm font-bold">{selectedPlanet.moons}</div>
            </div>
            <div style={{ padding: 10, borderRadius: 10, background: 'rgba(3,7,18,0.55)', border: '1px solid var(--border)' }}>
              <div className="text-xs text-muted">Orbital Period</div>
              <div className="text-sm font-bold">{selectedPlanet.id === 'sun' ? '—' : `${PLANETS.find((x) => x.id === selectedPlanet.id)?.speed ? (selectedPlanet.id === 'mercury' ? '88 d' : selectedPlanet.id === 'earth' ? '365.25 d' : selectedPlanet.id === 'mars' ? '687 d' : '4,333 d') : ''}`}</div>
            </div>
          </div>
          <p className="text-sm text-slate" style={{ margin: 0 }}>
            {isTamil ? selectedPlanet.factTa : selectedPlanet.factEn}
          </p>
        </div>
      </div>
    </div>
  );
}

function PendulumLab({ isTamil, reducedMotion }) {
  const [lengthM, setLengthM] = useState(1.5);
  const [gravity, setGravity] = useState(9.81);
  const canvasRef = useRef(null);
  const timeRef = useRef(0);

  const period = 2 * Math.PI * Math.sqrt(lengthM / gravity);
  const frequency = 1 / period;

  useEffect(() => {
    const canvas = canvasRef.current;
    if (!canvas) return;
    const ctx = canvas.getContext('2d');
    if (!ctx) return;

    const W = 620;
    const H = 380;
    canvas.width = W;
    canvas.height = H;
    let raf = null;
    let last = performance.now();

    const draw = (now) => {
      const dt = Math.min(0.05, (now - last) / 1000);
      last = now;
      if (!reducedMotion) timeRef.current += dt;

      ctx.fillStyle = '#030817';
      ctx.fillRect(0, 0, W, H);

      const omega = Math.sqrt(gravity / lengthM);
      const thetaMax = 0.48;
      const theta = reducedMotion ? 0.35 : thetaMax * Math.cos(omega * timeRef.current);

      const pivotX = W / 2;
      const pivotY = 42;
      const pixelLen = 90 + lengthM * 78;
      const bobX = pivotX + Math.sin(theta) * pixelLen;
      const bobY = pivotY + Math.cos(theta) * pixelLen;

      // Support beam
      ctx.strokeStyle = 'rgba(203, 213, 225, 0.7)';
      ctx.lineWidth = 4;
      ctx.beginPath();
      ctx.moveTo(pivotX - 90, pivotY);
      ctx.lineTo(pivotX + 90, pivotY);
      ctx.stroke();

      // Arc trace
      ctx.save();
      ctx.strokeStyle = 'rgba(56,189,248,0.22)';
      ctx.setLineDash([5, 5]);
      ctx.lineWidth = 1.4;
      ctx.beginPath();
      ctx.arc(pivotX, pivotY, pixelLen, Math.PI / 2 - thetaMax, Math.PI / 2 + thetaMax);
      ctx.stroke();
      ctx.restore();

      // Rod
      ctx.strokeStyle = '#00F0FF';
      ctx.lineWidth = 2.6;
      ctx.beginPath();
      ctx.moveTo(pivotX, pivotY);
      ctx.lineTo(bobX, bobY);
      ctx.stroke();

      // Bob glow
      const g = ctx.createRadialGradient(bobX, bobY, 2, bobX, bobY, 34);
      g.addColorStop(0, 'rgba(0,240,255,0.85)');
      g.addColorStop(1, 'rgba(0,240,255,0)');
      ctx.fillStyle = g;
      ctx.beginPath();
      ctx.arc(bobX, bobY, 34, 0, Math.PI * 2);
      ctx.fill();

      ctx.fillStyle = '#38BDF8';
      ctx.beginPath();
      ctx.arc(bobX, bobY, 16, 0, Math.PI * 2);
      ctx.fill();

      ctx.fillStyle = '#F8FAFC';
      ctx.beginPath();
      ctx.arc(pivotX, pivotY, 5, 0, Math.PI * 2);
      ctx.fill();

      if (!reducedMotion) {
        raf = requestAnimationFrame(draw);
      }
    };

    raf = requestAnimationFrame(draw);
    return () => {
      if (raf) cancelAnimationFrame(raf);
    };
  }, [lengthM, gravity, reducedMotion]);

  return (
    <div className="split-wide">
      <div className="card card-highlight stack">
        <div className="canvas-frame">
          <canvas ref={canvasRef} aria-label="Interactive simple pendulum simulation" />
        </div>
      </div>

      <div className="stack">
        <div className="card card-highlight stack">
          <div className="formula-pill">T = 2π √(L / g)</div>
          <div className="grid-2" style={{ gap: 10 }}>
            <div style={{ padding: 12, borderRadius: 12, background: 'rgba(3,7,18,0.6)', border: '1px solid var(--border)' }}>
              <div className="text-xs text-muted">{t('time_period', isTamil)}</div>
              <div className="metric-value text-cyan">{period.toFixed(2)} s</div>
            </div>
            <div style={{ padding: 12, borderRadius: 12, background: 'rgba(3,7,18,0.6)', border: '1px solid var(--border)' }}>
              <div className="text-xs text-muted">{t('frequency_label', isTamil)}</div>
              <div className="metric-value text-emerald">{frequency.toFixed(2)} Hz</div>
            </div>
          </div>

          <div className="text-sm font-semibold">{t('pendulum_length', isTamil)}: {lengthM.toFixed(2)} m</div>
          <input type="range" className="range-slider" min="0.4" max="3.0" step="0.1" value={lengthM} onChange={(e) => setLengthM(Number(e.target.value))} />

          <div className="text-sm font-semibold">{t('gravity_label', isTamil)}: {gravity.toFixed(2)} m/s²</div>
          <input type="range" className="range-slider" min="1.6" max="24.8" step="0.1" value={gravity} onChange={(e) => setGravity(Number(e.target.value))} />

          <div className="chips">
            <button type="button" className={`chip ${Math.abs(gravity - 9.81) < 0.05 ? 'chip-active' : ''}`} onClick={() => setGravity(9.81)}>Earth (9.81)</button>
            <button type="button" className={`chip ${Math.abs(gravity - 1.62) < 0.05 ? 'chip-active' : ''}`} onClick={() => setGravity(1.62)}>Moon (1.62)</button>
            <button type="button" className={`chip ${Math.abs(gravity - 3.72) < 0.05 ? 'chip-active' : ''}`} onClick={() => setGravity(3.72)}>Mars (3.72)</button>
            <button type="button" className={`chip ${Math.abs(gravity - 24.79) < 0.05 ? 'chip-active' : ''}`} onClick={() => setGravity(24.79)}>Jupiter (24.79)</button>
          </div>
        </div>
      </div>
    </div>
  );
}

function PhExplorerLab({ isTamil }) {
  const [ph, setPh] = useState(7.0);
  const label = ph < 6.8 ? t('acidic', isTamil) : ph > 7.2 ? t('alkaline', isTamil) : t('neutral', isTamil);
  const badgeClass = ph < 6.8 ? 'badge-crimson' : ph > 7.2 ? 'badge-indigo' : 'badge-emerald';
  const hConc = Math.pow(10, -ph).toExponential(2);

  return (
    <div className="stack-lg">
      <div className="card card-highlight stack">
        <div className="row-between">
          <div>
            <div className="text-xs text-muted">pH = −log₁₀[H⁺]</div>
            <div className="metric-value text-cyan">pH {ph.toFixed(1)}</div>
          </div>
          <span className={`badge ${badgeClass}`}>{label}</span>
        </div>
        <div className="ph-bar">
          <div className="ph-marker" style={{ left: `${(ph / 14) * 100}%` }} />
        </div>
        <input
          type="range"
          className="range-slider"
          min="0"
          max="14"
          step="0.1"
          value={ph}
          onChange={(e) => setPh(Number(e.target.value))}
          aria-label="pH scale slider"
        />
        <div className="text-xs text-slate">
          [H⁺] ≈ <strong>{hConc} mol/L</strong>
        </div>
      </div>

      <div className="grid-3">
        {PH_SUBSTANCES.map((s) => (
          <button
            key={s.nameEn}
            type="button"
            className="card card-interactive stack"
            style={{
              textAlign: 'left',
              gap: 6,
              borderColor: Math.abs(s.ph - ph) < 0.4 ? 'var(--cyan)' : undefined,
            }}
            onClick={() => setPh(s.ph)}
          >
            <div className="row-between" style={{ width: '100%' }}>
              <span className="font-bold text-sm">{isTamil ? s.nameTa : s.nameEn}</span>
              <span className={`badge ${s.ph < 6.8 ? 'badge-crimson' : s.ph > 7.2 ? 'badge-indigo' : 'badge-emerald'}`}>
                pH {s.ph.toFixed(1)}
              </span>
            </div>
            <div className="text-xs text-cyan">{s.formula}</div>
            <p className="text-xs text-muted" style={{ margin: 0 }}>
              {isTamil ? s.descTa : s.descEn}
            </p>
          </button>
        ))}
      </div>
    </div>
  );
}

export function ScienceLabScreen({ isTamil, reducedMotion }) {
  const [tab, setTab] = useState('solar');

  return (
    <div className="stack-lg">
      <div className="section-head">
        <div>
          <h1 className="section-title">{t('nav_lab', isTamil)}</h1>
          <p className="section-sub">{t('lab_preview_desc', isTamil)}</p>
        </div>
      </div>

      <div className="chips">
        <button type="button" className={`chip ${tab === 'solar' ? 'chip-active' : ''}`} onClick={() => setTab('solar')}>
          {t('solar_system_tab', isTamil)}
        </button>
        <button type="button" className={`chip ${tab === 'pendulum' ? 'chip-active' : ''}`} onClick={() => setTab('pendulum')}>
          {t('pendulum_tab', isTamil)}
        </button>
        <button type="button" className={`chip ${tab === 'ph' ? 'chip-active' : ''}`} onClick={() => setTab('ph')}>
          {t('ph_tab', isTamil)}
        </button>
      </div>

      {tab === 'solar' && <SolarSystemLab isTamil={isTamil} reducedMotion={reducedMotion} />}
      {tab === 'pendulum' && <PendulumLab isTamil={isTamil} reducedMotion={reducedMotion} />}
      {tab === 'ph' && <PhExplorerLab isTamil={isTamil} />}
    </div>
  );
}
