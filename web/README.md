# SAM CLUB — Official Members Portal (Web)

**SAM AND RESEARCH** — Science • Astronomy • Mathematics  
**Institution:** Ramanathapuram District Government Model School (RDGMS), Muthupettai, Tamil Nadu, India.

> *"THINK BEYOND BOOKS. EXPLORE BEYOND EARTH. DISCOVER BEYOND LIMITS."*

---

## Features Included

- **Responsive Cosmic Design System** (mobile-first CSS Grid & Flexbox, deep-space theme, animated starfield, toggleable cosmic glow & reduced motion).
- **Multi-Device Navigation** (compact hamburger slide-over drawer below `1024px`, persistent left sidebar on desktop `>= 1024px`, sticky top bar with global search & EN / தமிழ் toggle).
- **All 14 Portal Modules:**
  1. Dashboard (Hero SVG artwork, live metrics, 8 disciplines, Lab preview, Discoveries, Bulletins, Events, Leadership)
  2. Night Sky Explorer (Interactive star chart calibrated for Muthupettai `10.40° N, 79.49° E`)
  3. Quiz Arena (Category & difficulty filter, timer, explanations, persisted score history)
  4. Science & Math Duel (Local 2-player head-to-head challenge)
  5. Math Solver (Live Quadratic Solver & Canvas parabola grapher)
  6. Myth Busters (Flip/reveal scientific corrections & member submissions)
  7. Doubt Wall (Ask, filter, upvote, reply, admin verification)
  8. Weekend Reports (Immutable archive with Web Crypto SHA-256 verification)
  9. 3D Science Lab (Solar System, Simple Pendulum, Logarithmic pH Explorer)
  10. Theory Library (Searchable bilingual equations & references)
  11. Project Gallery (Approved research showcase & project submission workflow)
  12. Activity Calendar (IST countdowns & admin event scheduling)
  13. Admin Command Center (Member management, approvals, bulletins, Supabase SQL viewer)
  14. Settings (Language, Cosmic Glow intensity, Reduced Motion, branding)

---

## Security Note

- Local prototype mode stores data in browser `localStorage` with **PBKDF2-HMAC-SHA256** salted password hashing and **SHA-256** report checksums via the Web Crypto API.
- For production multi-user security, PostgreSQL immutability triggers, and Row Level Security, apply `/supabase/migrations/schema.sql` and deploy `/supabase/functions/create-member/index.ts` in Supabase.
- Only the confirmed initial admin account is seeded (`Maddy` / `P. DHILIPAN` / `ADMIN`). No credentials or quick-fill buttons are shown on the login screen.

---

## Local Development

```bash
cd web
npm install
npm run dev
```

Build for production:

```bash
npm run build
npm run preview
```

---

## Deploy to Vercel (Public HTTPS URL for All Devices)

### Option A — Deploy via GitHub (Recommended)
1. Push this repository to GitHub.
2. Go to [vercel.com/new](https://vercel.com/new) and import the repository.
3. Set **Root Directory** to `web`.
4. Confirm settings (auto-detected from `vercel.json`):
   - **Framework Preset:** Vite
   - **Build Command:** `npm run build`
   - **Output Directory:** `dist`
5. *(Optional)* Add environment variables if connecting Supabase:
   - `VITE_SUPABASE_URL`
   - `VITE_SUPABASE_ANON_KEY`
6. Click **Deploy**. Vercel issues one public HTTPS URL that works across Android phones, iPhones, iPads, Android tablets, Windows, and macOS.

### Option B — Deploy via Vercel CLI
```bash
npm i -g vercel
cd web
vercel --prod
```

---

## Responsive Viewport Targets

| Width | Device Class | Layout Behavior |
|---|---|---|
| `360px` | Small smartphone | Single-column grids, compact hamburger menu, zero overflow |
| `390px` | Standard smartphone | Single-column stacked cards, touch-friendly `44px+` controls |
| `768px` | Tablet / iPad | 2-column & 4-column metric grids, topbar search, slide-over drawer |
| `1024px` | Small laptop | Persistent left sidebar + split-pane Night Sky / Math / Lab views |
| `1366px` | Desktop | Wide 2–3–4 column grids with balanced padding |
| `1920px` | Large desktop | Centered `1560px` fluid workspace with generous cosmic margins |
