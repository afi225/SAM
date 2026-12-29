import { useEffect, useMemo, useRef, useState } from 'react';
import { t } from '../data/strings';

function fmt(n) {
  if (!Number.isFinite(n)) return 'NaN';
  return Number(n.toFixed(3)).toString();
}

export function MathSolverScreen({ isTamil }) {
  const [aText, setAText] = useState('1');
  const [bText, setBText] = useState('-2');
  const [cText, setCText] = useState('-3');
  const [rangeX, setRangeX] = useState(8);
  const canvasRef = useRef(null);

  const result = useMemo(() => {
    const a = parseFloat(aText);
    const b = parseFloat(bText);
    const c = parseFloat(cText);
    if (!Number.isFinite(a) || !Number.isFinite(b) || !Number.isFinite(c)) {
      return { valid: false, equation: 'Enter valid real numbers', finalAnswer: 'Invalid input', nature: '—', vertex: '—', axis: '—', disc: null, steps: [], roots: [] };
    }
    if (Math.abs(a) < 1e-9) {
      return {
        valid: false,
        equation: `${fmt(b)}x + (${fmt(c)}) = 0`,
        finalAnswer: Math.abs(b) > 1e-9 ? `Linear root x = ${fmt(-c / b)}` : 'Not an equation',
        nature: 'Linear (a = 0)',
        vertex: 'None',
        axis: 'None',
        disc: null,
        steps: ['Since a = 0, this reduces from a quadratic to a linear equation bx + c = 0.'],
        roots: Math.abs(b) > 1e-9 ? [-c / b] : [],
      };
    }

    const disc = b * b - 4 * a * c;
    const vx = -b / (2 * a);
    const vy = a * vx * vx + b * vx + c;
    const eq = `f(x) = ${fmt(a)}x² ${b >= 0 ? '+' : '−'} ${fmt(Math.abs(b))}x ${c >= 0 ? '+' : '−'} ${fmt(Math.abs(c))}`;

    const steps = [
      `Identify coefficients: a = ${fmt(a)}, b = ${fmt(b)}, c = ${fmt(c)}.`,
      `Compute discriminant: Δ = b² − 4ac = (${fmt(b)})² − 4(${fmt(a)})(${fmt(c)}) = ${fmt(disc)}.`,
      `Axis of symmetry: x = −b / (2a) = ${fmt(vx)}.`,
      `Vertex y-coordinate: f(${fmt(vx)}) = ${fmt(vy)} → Vertex (${fmt(vx)}, ${fmt(vy)}).`,
    ];

    if (disc > 1e-9) {
      const sd = Math.sqrt(disc);
      const r1 = (-b - sd) / (2 * a);
      const r2 = (-b + sd) / (2 * a);
      steps.push(`Since Δ > 0, two distinct real roots: x = (${fmt(-b)} ± ${fmt(sd)}) / ${fmt(2 * a)}.`);
      return {
        valid: true, a, b, c, disc, vx, vy,
        equation: eq,
        nature: 'Two Distinct Real Roots',
        vertex: `(${fmt(vx)}, ${fmt(vy)})`,
        axis: `x = ${fmt(vx)}`,
        finalAnswer: `x₁ = ${fmt(r1)},  x₂ = ${fmt(r2)}`,
        steps,
        roots: [r1, r2],
      };
    }
    if (Math.abs(disc) <= 1e-9) {
      steps.push(`Since Δ = 0, one repeated real root: x = ${fmt(vx)}.`);
      return {
        valid: true, a, b, c, disc: 0, vx, vy,
        equation: eq,
        nature: 'One Repeated Real Root',
        vertex: `(${fmt(vx)}, ${fmt(vy)})`,
        axis: `x = ${fmt(vx)}`,
        finalAnswer: `x = ${fmt(vx)}`,
        steps,
        roots: [vx],
      };
    }
    const realPart = -b / (2 * a);
    const imagPart = Math.sqrt(-disc) / Math.abs(2 * a);
    steps.push(`Since Δ < 0, complex conjugate roots: x = ${fmt(realPart)} ± ${fmt(imagPart)}i.`);
    return {
      valid: true, a, b, c, disc, vx, vy,
      equation: eq,
      nature: 'Two Complex Conjugate Roots',
      vertex: `(${fmt(vx)}, ${fmt(vy)})`,
      axis: `x = ${fmt(vx)}`,
      finalAnswer: `x = ${fmt(realPart)} ± ${fmt(imagPart)}i`,
      steps,
      roots: [],
    };
  }, [aText, bText, cText]);

  useEffect(() => {
    const canvas = canvasRef.current;
    if (!canvas) return;
    const ctx = canvas.getContext('2d');
    if (!ctx) return;

    const W = 680;
    const H = 420;
    canvas.width = W;
    canvas.height = H;

    ctx.fillStyle = '#030a1c';
    ctx.fillRect(0, 0, W, H);

    const minX = -rangeX;
    const maxX = rangeX;
    const maxY = rangeX;
    const minY = -rangeX;

    const toPx = (x, y) => ({
      x: ((x - minX) / (maxX - minX)) * W,
      y: H - ((y - minY) / (maxY - minY)) * H,
    });

    // Grid lines
    ctx.strokeStyle = 'rgba(56, 189, 248, 0.1)';
    ctx.lineWidth = 1;
    const step = rangeX <= 6 ? 1 : 2;
    for (let x = Math.ceil(minX); x <= maxX; x += step) {
      const px = toPx(x, 0).x;
      ctx.beginPath();
      ctx.moveTo(px, 0);
      ctx.lineTo(px, H);
      ctx.stroke();
    }
    for (let y = Math.ceil(minY); y <= maxY; y += step) {
      const py = toPx(0, y).y;
      ctx.beginPath();
      ctx.moveTo(0, py);
      ctx.lineTo(W, py);
      ctx.stroke();
    }

    // Axes
    const origin = toPx(0, 0);
    ctx.strokeStyle = 'rgba(203, 213, 225, 0.55)';
    ctx.lineWidth = 1.6;
    ctx.beginPath();
    ctx.moveTo(0, origin.y);
    ctx.lineTo(W, origin.y);
    ctx.moveTo(origin.x, 0);
    ctx.lineTo(origin.x, H);
    ctx.stroke();

    if (result.valid) {
      // Axis of symmetry
      const axisPx = toPx(result.vx, 0).x;
      ctx.save();
      ctx.strokeStyle = 'rgba(168, 85, 247, 0.72)';
      ctx.setLineDash([6, 6]);
      ctx.lineWidth = 1.6;
      ctx.beginPath();
      ctx.moveTo(axisPx, 0);
      ctx.lineTo(axisPx, H);
      ctx.stroke();
      ctx.restore();

      // Parabola curve
      ctx.strokeStyle = '#00F0FF';
      ctx.lineWidth = 2.6;
      ctx.beginPath();
      let started = false;
      for (let i = 0; i <= 260; i++) {
        const x = minX + (i / 260) * (maxX - minX);
        const y = result.a * x * x + result.b * x + result.c;
        const p = toPx(x, y);
        if (!started) {
          ctx.moveTo(p.x, p.y);
          started = true;
        } else {
          ctx.lineTo(p.x, p.y);
        }
      }
      ctx.stroke();

      // Vertex dot
      const vp = toPx(result.vx, result.vy);
      ctx.fillStyle = '#F59E0B';
      ctx.beginPath();
      ctx.arc(vp.x, vp.y, 6, 0, Math.PI * 2);
      ctx.fill();

      // Root dots
      for (const r of result.roots) {
        const rp = toPx(r, 0);
        ctx.fillStyle = '#10B981';
        ctx.beginPath();
        ctx.arc(rp.x, rp.y, 6, 0, Math.PI * 2);
        ctx.fill();
      }
    }
  }, [result, rangeX]);

  return (
    <div className="stack-lg">
      <div>
        <h1 className="section-title">{t('math_title', isTamil)}</h1>
        <p className="section-sub">{t('equation_label', isTamil)}</p>
      </div>

      <div className="split-wide">
        <section className="card card-highlight stack">
          <div className="row-between">
            <span className="text-xs text-muted">{t('range_label', isTamil)}: ±{rangeX}</span>
            <div className="row" style={{ gap: 6 }}>
              <button type="button" className="btn btn-ghost btn-sm" onClick={() => { setAText('1'); setBText('-2'); setCText('-3'); }}>
                x²−2x−3
              </button>
              <button type="button" className="btn btn-ghost btn-sm" onClick={() => { setAText('-1'); setBText('4'); setCText('0'); }}>
                −x²+4x
              </button>
              <button type="button" className="btn btn-ghost btn-sm" onClick={() => { setAText('1'); setBText('0'); setCText('2'); }}>
                x²+2
              </button>
            </div>
          </div>
          <input
            type="range"
            className="range-slider"
            min="4"
            max="20"
            step="1"
            value={rangeX}
            onChange={(e) => setRangeX(Number(e.target.value))}
            aria-label={t('range_label', isTamil)}
          />
          <div className="canvas-frame">
            <canvas ref={canvasRef} aria-label="Interactive parabola graph" />
          </div>
          <div className="row">
            <span className="badge badge-amber">● Vertex</span>
            <span className="badge badge-emerald">● Real Roots</span>
            <span className="badge badge-violet">┆ Axis of Symmetry</span>
          </div>
        </section>

        <section className="stack">
          <div className="card card-highlight stack">
            <div style={{ display: 'grid', gridTemplateColumns: 'repeat(3, minmax(0, 1fr))', gap: 10 }}>
              <div className="field">
                <label className="field-label" htmlFor="coef-a">a</label>
                <input id="coef-a" type="number" step="0.5" className="input" value={aText} onChange={(e) => setAText(e.target.value)} />
              </div>
              <div className="field">
                <label className="field-label" htmlFor="coef-b">b</label>
                <input id="coef-b" type="number" step="0.5" className="input" value={bText} onChange={(e) => setBText(e.target.value)} />
              </div>
              <div className="field">
                <label className="field-label" htmlFor="coef-c">c</label>
                <input id="coef-c" type="number" step="0.5" className="input" value={cText} onChange={(e) => setCText(e.target.value)} />
              </div>
            </div>
            <div className="formula-pill">{result.equation}</div>
          </div>

          <div className="card stack" style={{ borderColor: result.valid ? 'rgba(16,185,129,0.45)' : 'rgba(244,63,94,0.45)' }}>
            <div>
              <div className="text-xs text-muted">{t('final_answer', isTamil)}</div>
              <div className={`font-display text-xl font-bold break-words ${result.valid ? 'text-emerald' : 'text-crimson'}`}>
                {result.finalAnswer}
              </div>
            </div>
            <div className="text-sm text-cyan">
              {t('discriminant_label', isTamil)}: <strong>{result.disc != null ? fmt(result.disc) : 'N/A'}</strong>
            </div>
            <div className="text-sm">
              {t('nature_of_roots', isTamil)}: <strong>{result.nature}</strong>
            </div>
            <div className="text-xs text-slate">
              {t('vertex_label', isTamil)}: {result.vertex} • {t('axis_symmetry', isTamil)}: {result.axis}
            </div>
            {result.steps.length > 0 && (
              <div style={{ padding: 12, borderRadius: 10, background: 'rgba(3,7,18,0.6)', border: '1px solid var(--border)' }}>
                <div className="text-xs text-cyan-sec font-semibold" style={{ marginBottom: 6 }}>
                  {t('steps_label', isTamil)}
                </div>
                <ol className="text-xs text-slate" style={{ margin: 0, paddingLeft: 18, display: 'flex', flexDirection: 'column', gap: 5 }}>
                  {result.steps.map((s, i) => (
                    <li key={i}>{s}</li>
                  ))}
                </ol>
              </div>
            )}
          </div>
        </section>
      </div>
    </div>
  );
}
