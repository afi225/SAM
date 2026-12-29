import { useState } from 'react';
import { t } from '../data/strings';
import { SamLogo, HeroSpaceArtwork } from '../components/BrandArtwork';
import { Icon } from '../components/Icons';

export function LoginScreen({ isTamil, onToggleLanguage, onLogin, headerTitle }) {
  const [loginId, setLoginId] = useState('');
  const [password, setPassword] = useState('');
  const [showPassword, setShowPassword] = useState(false);
  const [busy, setBusy] = useState(false);
  const [errorKey, setErrorKey] = useState('');

  const handleSubmit = async (e) => {
    e.preventDefault();
    setErrorKey('');
    setBusy(true);
    try {
      const res = await onLogin(loginId, password);
      if (!res.ok) {
        setErrorKey(res.errorKey || 'err_invalid_credentials');
      }
    } catch {
      setErrorKey('err_invalid_credentials');
    } finally {
      setBusy(false);
    }
  };

  return (
    <div className="login-page">
      <div className="login-shell">
        {/* Left Identity Panel */}
        <section className="card card-highlight login-brand-panel">
          <div className="row-between">
            <SamLogo title={headerTitle || t('app_brand', isTamil)} />
            <button type="button" className="btn btn-outline btn-sm" onClick={onToggleLanguage}>
              {isTamil ? 'EN' : 'தமிழ்'}
            </button>
          </div>

          <div>
            <span className="badge badge-indigo">{t('full_form', isTamil)}</span>
            <h1 className="hero-title" style={{ marginTop: 12 }}>
              {t('app_brand', isTamil)}
            </h1>
            <p className="text-slate text-sm" style={{ margin: '10px 0 6px' }}>
              {t('institution', isTamil)} • {t('location', isTamil)}
            </p>
            <p className="font-tech text-cyan-sec text-sm font-semibold" style={{ margin: 0 }}>
              “{t('motto', isTamil)}”
            </p>
          </div>

          <div style={{ paddingTop: 4 }}>
            <HeroSpaceArtwork />
          </div>

          <div className="badge badge-wrap badge-blue" style={{ width: 'fit-content' }}>
            <Icon name="lock" size={14} />
            <span>{t('prototype_badge', isTamil)}</span>
          </div>
        </section>

        {/* Right Authentication Form */}
        <section className="card card-highlight login-card" style={{ display: 'flex', flexDirection: 'column', justifyContent: 'center' }}>
          <div className="stack-lg">
            <div>
              <h2 className="section-title">{t('login_title', isTamil)}</h2>
              <p className="section-sub">{t('login_subtitle', isTamil)}</p>
            </div>

            <form className="stack" onSubmit={handleSubmit} noValidate autoComplete="off">
              <div className="field">
                <label htmlFor="login-id" className="field-label">
                  {t('login_id_label', isTamil)}
                </label>
                <input
                  id="login-id"
                  name="loginId"
                  type="text"
                  className="input"
                  value={loginId}
                  onChange={(e) => setLoginId(e.target.value)}
                  placeholder={t('login_id_hint', isTamil)}
                  autoComplete="username"
                  required
                />
              </div>

              <div className="field">
                <label htmlFor="login-password" className="field-label">
                  {t('password_label', isTamil)}
                </label>
                <div className="input-wrap">
                  <input
                    id="login-password"
                    name="password"
                    type={showPassword ? 'text' : 'password'}
                    className="input"
                    value={password}
                    onChange={(e) => setPassword(e.target.value)}
                    placeholder={t('password_hint', isTamil)}
                    autoComplete="current-password"
                    required
                  />
                  <button
                    type="button"
                    className="input-action"
                    onClick={() => setShowPassword((v) => !v)}
                    aria-label={showPassword ? t('hide_password', isTamil) : t('show_password', isTamil)}
                  >
                    <Icon name={showPassword ? 'eye-off' : 'eye'} size={18} />
                  </button>
                </div>
              </div>

              {errorKey && (
                <div className="alert alert-error" role="alert">
                  {t(errorKey, isTamil)}
                </div>
              )}

              <button type="submit" className="btn btn-primary" style={{ width: '100%', marginTop: 4 }} disabled={busy}>
                {busy ? (isTamil ? 'சரிபார்க்கப்படுகிறது…' : 'Authenticating…') : t('sign_in_btn', isTamil)}
              </button>
            </form>

            <div className="text-xs text-dim" style={{ borderTop: '1px solid var(--border)', paddingTop: 12 }}>
              {t('institution', isTamil)} — {t('location', isTamil)}
            </div>
          </div>
        </section>
      </div>
    </div>
  );
}
