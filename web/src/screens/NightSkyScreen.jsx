import { useEffect, useMemo, useRef, useState } from 'react';
import { CONSTELLATIONS } from '../data/catalog';
import { t } from '../data/strings';

export function NightSkyScreen({ isTamil }) {
  const [activeId, setActiveId] = useState(CONSTELLATIONS[0].id);
  const [zoom, setZoom] = useState(1);
  const [selectedStarId, setSelectedStarId] = useState(CONSTELLATIONS[0].stars[0].id);
  const canvasRef = useRef(null);

  const constellation = useMemo(
    () => CONSTELLATIONS.find((c) => c.id === activeId) || CONSTELLATIONS[0],
    [activeId]
  );

  const selectedStar = useMemo(
    () => constellation.stars.find((s) => s.id === selectedStarId) || constellation.stars[0],
    [constellation, selectedStarId]
  );

  useEffect(() => {
    setSelectedStarId(constellation.stars[0].id);
  }, [constellation]);

  useEffect(() => {
    const canvas = canvasRef.current;
    if (!canvas) return;
    const ctx = canvas.getContext('2d');
    if (!ctx) return;

    const W = 720;
    const H = 460;
    canvas.width = W;
    canvas.height = H;

    // Background radial glow
    const grad = ctx.createRadialGradient(W / 2, H / 2, 20, W / 2, H / 2, W * 0.65);
    grad.addColorStop(0, '#0f234d');
    grad.addColorStop(0.55, '#07122b');
    grad.addColorStop(1, '#020617');
    ctx.fillStyle = grad;
    ctx.fillRect(0, 0, W, H);

    // Subtle equatorial grid
    ctx.strokeStyle = 'rgba(56, 189, 248, 0.1)';
    ctx.lineWidth = 1;
    for (let i = 1; i < 6; i++) {
      ctx.beginPath();
      ctx.moveTo((W / 6) * i, 0);
      ctx.lineTo((W / 6) * i, H);
      ctx.stroke();
    }
    for (let j = 1; j < 4; j++) {
      ctx.beginPath();
      ctx.moveTo(0, (H / 4) * j);
      ctx.lineTo(W, (H / 4) * j);
      ctx.stroke();
    }

    // Background catalog speckle stars (deterministic)
    for (let i = 0; i < 90; i++) {
      const sx = ((i * 97.3) % 1) * W;
      const sy = ((i * 61.7) % 1) * H;
      ctx.fillStyle = `rgba(248,250,252,${0.18 + (i % 5) * 0.12})`;
      ctx.beginPath();
      ctx.arc(sx, sy, i % 4 === 0 ? 1.5 : 0.9, 0, Math.PI * 2);
      ctx.fill();
    }

    const project = (star) => ({
      x: W / 2 + (star.x - 0.5) * W * 0.84 * zoom,
      y: H / 2 + (star.y - 0.5) * H * 0.84 * zoom,
    });

    // Draw constellation edges
    ctx.strokeStyle = 'rgba(0, 240, 255, 0.52)';
    ctx.lineWidth = 2;
    for (const [fromId, toId] of constellation.edges) {
      const a = constellation.stars.find((s) => s.id === fromId);
      const b = constellation.stars.find((s) => s.id === toId);
      if (!a || !b) continue;
      const pa = project(a);
      const pb = project(b);
      ctx.beginPath();
      ctx.moveTo(pa.x, pa.y);
      ctx.lineTo(pb.x, pb.y);
      ctx.stroke();
    }

    // Draw star nodes
    for (const star of constellation.stars) {
      const p = project(star);
      const isSelected = star.id === selectedStar.id;
      const radius = Math.max(5.5, 11 - star.magnitude * 1.9);

      const halo = ctx.createRadialGradient(p.x, p.y, 1, p.x, p.y, radius * (isSelected ? 3.5 : 2.3));
      halo.addColorStop(0, isSelected ? 'rgba(0, 240, 255, 0.95)' : 'rgba(125, 211, 252, 0.72)');
      halo.addColorStop(1, 'rgba(0, 240, 255, 0)');
      ctx.fillStyle = halo;
      ctx.beginPath();
      ctx.arc(p.x, p.y, radius * (isSelected ? 3.5 : 2.3), 0, Math.PI * 2);
      ctx.fill();

      ctx.fillStyle = star.spectralClass.startsWith('M') ? '#FDBA74' : star.spectralClass.startsWith('K') ? '#FDE68A' : '#F8FAFC';
      ctx.beginPath();
      ctx.arc(p.x, p.y, radius, 0, Math.PI * 2);
      ctx.fill();

      if (isSelected) {
        ctx.strokeStyle = '#00F0FF';
        ctx.lineWidth = 2;
        ctx.beginPath();
        ctx.arc(p.x, p.y, radius + 7, 0, Math.PI * 2);
        ctx.stroke();
      }

      ctx.fillStyle = isSelected ? '#00F0FF' : '#CBD5E1';
      ctx.font = isSelected ? '700 14px Plus Jakarta Sans, sans-serif' : '500 12px Plus Jakarta Sans, sans-serif';
      ctx.fillText(isTamil ? star.tamilName : star.name, p.x + radius + 8, p.y + 4);
    }
  }, [constellation, zoom, selectedStar, isTamil]);

  const handleCanvasClick = (e) => {
    const canvas = canvasRef.current;
    if (!canvas) return;
    const rect = canvas.getBoundingClientRect();
    const cx = ((e.clientX - rect.left) / rect.width) * canvas.width;
    const cy = ((e.clientY - rect.top) / rect.height) * canvas.height;

    let closest = null;
    let minDist = 42;
    for (const star of constellation.stars) {
      const px = canvas.width / 2 + (star.x - 0.5) * canvas.width * 0.84 * zoom;
      const py = canvas.height / 2 + (star.y - 0.5) * canvas.height * 0.84 * zoom;
      const d = Math.hypot(cx - px, cy - py);
      if (d < minDist) {
        minDist = d;
        closest = star;
      }
    }
    if (closest) setSelectedStarId(closest.id);
  };

  return (
    <div className="stack-lg">
      <div className="section-head">
        <div>
          <h1 className="section-title">{t('sky_title', isTamil)}</h1>
          <p className="section-sub">{t('sky_coords', isTamil)}</p>
        </div>
        <span className="badge badge-blue">{constellation.category}</span>
      </div>

      <div className="alert alert-info">{t('sky_approx_note', isTamil)}</div>

      <div className="chips">
        {CONSTELLATIONS.map((c) => (
          <button
            key={c.id}
            type="button"
            className={`chip ${c.id === activeId ? 'chip-active' : ''}`}
            onClick={() => setActiveId(c.id)}
          >
            {isTamil ? c.nameTa : c.nameEn}
          </button>
        ))}
      </div>

      <div className="split-wide">
        <div className="card card-highlight stack">
          <div className="row-between">
            <span className="text-xs text-muted">{t('tap_star_hint', isTamil)}</span>
            <div className="row" style={{ gap: 6 }}>
              <button type="button" className="btn btn-ghost btn-sm" onClick={() => setZoom((z) => Math.max(0.7, +(z - 0.15).toFixed(2)))}>
                {t('zoom_out', isTamil)}
              </button>
              <button type="button" className="btn btn-ghost btn-sm" onClick={() => setZoom(1)}>
                {t('reset_view', isTamil)}
              </button>
              <button type="button" className="btn btn-outline btn-sm" onClick={() => setZoom((z) => Math.min(1.6, +(z + 0.15).toFixed(2)))}>
                {t('zoom_in', isTamil)}
              </button>
            </div>
          </div>
          <div className="canvas-frame">
            <canvas
              ref={canvasRef}
              onClick={handleCanvasClick}
              style={{ cursor: 'crosshair' }}
              aria-label={`Interactive star chart for ${constellation.nameEn}`}
            />
          </div>
          <div className="chips">
            {constellation.stars.map((s) => (
              <button
                key={s.id}
                type="button"
                className={`chip ${s.id === selectedStar.id ? 'chip-active' : ''}`}
                onClick={() => setSelectedStarId(s.id)}
              >
                {isTamil ? s.tamilName : s.name}
              </button>
            ))}
          </div>
        </div>

        <div className="stack">
          <div className="card card-highlight stack">
            <div className="row-between">
              <span className="badge badge-amber">Mag {selectedStar.magnitude}</span>
              <span className="badge badge-violet">{selectedStar.spectralClass}</span>
            </div>
            <div>
              <h2 className="section-title">{selectedStar.name}</h2>
              <div className="text-cyan-sec font-semibold text-sm">{selectedStar.tamilName}</div>
            </div>
            <div className="grid-2" style={{ gap: 10 }}>
              <div style={{ padding: 10, borderRadius: 10, background: 'rgba(3,7,18,0.55)', border: '1px solid var(--border)' }}>
                <div className="text-xs text-muted">{t('star_distance', isTamil)}</div>
                <div className="font-bold text-base text-cyan">{selectedStar.distanceLy}</div>
              </div>
              <div style={{ padding: 10, borderRadius: 10, background: 'rgba(3,7,18,0.55)', border: '1px solid var(--border)' }}>
                <div className="text-xs text-muted">{t('star_spectral', isTamil)}</div>
                <div className="font-bold text-base">{selectedStar.spectralClass}</div>
              </div>
            </div>
            <p className="text-sm text-slate" style={{ margin: 0 }}>
              {isTamil ? selectedStar.noteTa : selectedStar.noteEn}
            </p>
          </div>

          <div className="card stack">
            <div className="text-xs text-cyan-sec font-tech font-semibold">{t('season_visibility', isTamil)}</div>
            <div className="text-sm font-semibold">{isTamil ? constellation.seasonTa : constellation.seasonEn}</div>
            <p className="text-sm text-slate" style={{ margin: 0 }}>
              {isTamil ? constellation.loreTa : constellation.loreEn}
            </p>
          </div>
        </div>
      </div>
    </div>
  );
}
