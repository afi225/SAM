import { useEffect, useRef } from 'react';

export function StarfieldCanvas({ reducedMotion = false, glowIntensity = 0.85 }) {
  const canvasRef = useRef(null);

  useEffect(() => {
    const canvas = canvasRef.current;
    if (!canvas) return;
    const ctx = canvas.getContext('2d');
    if (!ctx) return;

    let animId = null;
    let width = 0;
    let height = 0;
    let stars = [];

    const resize = () => {
      const dpr = Math.min(window.devicePixelRatio || 1, 2);
      width = window.innerWidth;
      height = window.innerHeight;
      canvas.width = Math.floor(width * dpr);
      canvas.height = Math.floor(height * dpr);
      ctx.setTransform(dpr, 0, 0, dpr, 0, 0);

      const count = Math.min(120, Math.max(40, Math.floor((width * height) / 14000)));
      stars = Array.from({ length: count }, (_, i) => ({
        x: Math.random() * width,
        y: Math.random() * height,
        r: 0.6 + Math.random() * 1.6,
        alpha: 0.25 + Math.random() * 0.65,
        speed: 0.04 + Math.random() * 0.14,
        phase: i * 0.7,
        hue: i % 5 === 0 ? '0, 240, 255' : i % 7 === 0 ? '168, 85, 247' : '248, 250, 252',
      }));
    };

    const draw = (time) => {
      ctx.clearRect(0, 0, width, height);
      const glowMult = 0.4 + glowIntensity * 0.6;
      for (const s of stars) {
        if (!reducedMotion) {
          s.y -= s.speed;
          if (s.y < -4) {
            s.y = height + 4;
            s.x = Math.random() * width;
          }
        }
        const twinkle = reducedMotion ? 1 : 0.65 + 0.35 * Math.sin(time * 0.0018 + s.phase);
        ctx.fillStyle = `rgba(${s.hue}, ${(s.alpha * twinkle * glowMult).toFixed(3)})`;
        ctx.beginPath();
        ctx.arc(s.x, s.y, s.r, 0, Math.PI * 2);
        ctx.fill();
      }
      if (!reducedMotion) {
        animId = requestAnimationFrame(draw);
      }
    };

    resize();
    draw(0);
    window.addEventListener('resize', resize);

    return () => {
      window.removeEventListener('resize', resize);
      if (animId) cancelAnimationFrame(animId);
    };
  }, [reducedMotion, glowIntensity]);

  return <canvas ref={canvasRef} className="starfield-canvas" aria-hidden="true" />;
}
