import { useEffect, useMemo, useState } from 'react';
import { QUIZ_BANK } from '../data/catalog';
import { t } from '../data/strings';
import { formatIstDateTime } from '../lib/storage';

const CATEGORIES = ['All', 'Astronomy', 'Mathematics', 'Physics'];
const DIFFICULTIES = ['All', 'Easy', 'Medium', 'Hard'];

export function QuizArenaScreen({ db, isTamil, onRecordAttempt }) {
  const [category, setCategory] = useState('All');
  const [difficulty, setDifficulty] = useState('All');
  const [activeQuestions, setActiveQuestions] = useState(null);
  const [index, setIndex] = useState(0);
  const [selected, setSelected] = useState(null);
  const [score, setScore] = useState(0);
  const [timeLeft, setTimeLeft] = useState(25);
  const [elapsed, setElapsed] = useState(0);
  const [finished, setFinished] = useState(false);

  const filtered = useMemo(
    () =>
      QUIZ_BANK.filter(
        (q) =>
          (category === 'All' || q.category === category) &&
          (difficulty === 'All' || q.difficulty === difficulty)
      ),
    [category, difficulty]
  );

  useEffect(() => {
    if (!activeQuestions || finished || selected !== null) return;
    const id = setInterval(() => {
      setElapsed((s) => s + 1);
      setTimeLeft((prev) => {
        if (prev <= 1) {
          setSelected(-1);
          return 0;
        }
        return prev - 1;
      });
    }, 1000);
    return () => clearInterval(id);
  }, [activeQuestions, finished, selected]);

  const startQuiz = () => {
    const pool = filtered.length ? filtered : QUIZ_BANK;
    setActiveQuestions([...pool].sort(() => Math.random() - 0.5));
    setIndex(0);
    setSelected(null);
    setScore(0);
    setTimeLeft(25);
    setElapsed(0);
    setFinished(false);
  };

  const handleSelect = (optIdx) => {
    if (selected !== null) return;
    setSelected(optIdx);
    if (optIdx === activeQuestions[index].correctIndex) {
      setScore((s) => s + 1);
    }
  };

  const handleNext = () => {
    if (index + 1 >= activeQuestions.length) {
      setFinished(true);
      onRecordAttempt({
        category,
        difficulty,
        score,
        totalQuestions: activeQuestions.length,
        elapsedSeconds: elapsed,
      });
    } else {
      setIndex((i) => i + 1);
      setSelected(null);
      setTimeLeft(25);
    }
  };

  const currentQ = activeQuestions?.[index];

  return (
    <div className="stack-lg">
      <div>
        <h1 className="section-title">{t('nav_quiz', isTamil)}</h1>
        <p className="section-sub">Astronomy • Mathematics • Physics</p>
      </div>

      {!activeQuestions || finished ? (
        <div className="split-wide">
          <div className="card card-highlight stack">
            {finished && (
              <div className="alert alert-success">
                <strong>
                  {t('final_answer', isTamil)}: {score} / {activeQuestions.length}
                </strong>{' '}
                ({Math.round((score / activeQuestions.length) * 100)}% • {elapsed}s)
              </div>
            )}
            <div className="field">
              <span className="field-label">{t('category', isTamil)}</span>
              <div className="chips">
                {CATEGORIES.map((c) => (
                  <button key={c} type="button" className={`chip ${c === category ? 'chip-active' : ''}`} onClick={() => setCategory(c)}>
                    {c === 'All' ? t('all', isTamil) : c}
                  </button>
                ))}
              </div>
            </div>
            <div className="field">
              <span className="field-label">{t('difficulty', isTamil)}</span>
              <div className="chips">
                {DIFFICULTIES.map((d) => (
                  <button key={d} type="button" className={`chip ${d === difficulty ? 'chip-active' : ''}`} onClick={() => setDifficulty(d)}>
                    {d === 'All' ? t('all', isTamil) : d}
                  </button>
                ))}
              </div>
            </div>
            <div className="row-between">
              <span className="text-sm text-muted">
                {filtered.length} {isTamil ? 'கேள்விகள் தயாராக உள்ளன' : 'questions matched'}
              </span>
              <button type="button" className="btn btn-primary" onClick={startQuiz} disabled={filtered.length === 0}>
                {t('start_quiz', isTamil)}
              </button>
            </div>
          </div>

          <div className="card stack">
            <h2 className="section-title">{t('score_history', isTamil)}</h2>
            {db.quizAttempts.length === 0 ? (
              <p className="text-sm text-muted" style={{ margin: 0 }}>
                {isTamil ? 'இன்னும் முயற்சிகள் பதிவு செய்யப்படவில்லை.' : 'No attempts recorded yet.'}
              </p>
            ) : (
              <div className="table-wrap">
                <table className="data-table">
                  <thead>
                    <tr>
                      <th>Member</th>
                      <th>Topic</th>
                      <th>Score</th>
                      <th>Time</th>
                      <th>Date</th>
                    </tr>
                  </thead>
                  <tbody>
                    {db.quizAttempts.slice(0, 12).map((a) => (
                      <tr key={a.id}>
                        <td>{a.memberName}</td>
                        <td>{a.category} / {a.difficulty}</td>
                        <td className="text-cyan font-bold">{a.score}/{a.totalQuestions}</td>
                        <td>{a.elapsedSeconds}s</td>
                        <td className="text-xs text-muted">{formatIstDateTime(a.createdAt)}</td>
                      </tr>
                    ))}
                  </tbody>
                </table>
              </div>
            )}
          </div>
        </div>
      ) : (
        <div className="card card-highlight stack" style={{ maxWidth: 820 }}>
          <div className="row-between">
            <div className="row" style={{ gap: 8 }}>
              <span className="badge badge-indigo">{currentQ.category}</span>
              <span className="badge badge-amber">{currentQ.difficulty}</span>
              <span className="badge">{index + 1} / {activeQuestions.length}</span>
            </div>
            <span className={`badge ${timeLeft <= 6 ? 'badge-crimson' : 'badge-emerald'}`}>
              {t('time_left', isTamil)}: {timeLeft}s
            </span>
          </div>

          <h2 className="text-lg font-bold" style={{ margin: '4px 0' }}>
            {isTamil ? currentQ.promptTa : currentQ.promptEn}
          </h2>

          <div className="grid-2">
            {(isTamil ? currentQ.optionsTa : currentQ.optionsEn).map((opt, idx) => {
              let cls = 'btn btn-ghost';
              if (selected !== null) {
                if (idx === currentQ.correctIndex) cls = 'btn btn-emerald';
                else if (idx === selected) cls = 'btn btn-crimson';
              }
              return (
                <button
                  key={idx}
                  type="button"
                  className={cls}
                  style={{ justifyContent: 'flex-start', textAlign: 'left', whiteSpace: 'normal', padding: '12px 14px', height: 'auto' }}
                  onClick={() => handleSelect(idx)}
                  disabled={selected !== null}
                >
                  <span className="text-cyan font-bold">{String.fromCharCode(65 + idx)}.</span>
                  <span>{opt}</span>
                </button>
              );
            })}
          </div>

          {selected !== null && (
            <div className={`alert ${selected === currentQ.correctIndex ? 'alert-success' : 'alert-warn'}`}>
              {isTamil ? currentQ.explanationTa : currentQ.explanationEn}
            </div>
          )}

          <div className="row-between">
            <span className="text-sm text-cyan font-semibold">Score: {score}</span>
            {selected !== null && (
              <button type="button" className="btn btn-primary" onClick={handleNext}>
                {index + 1 >= activeQuestions.length ? t('finish_quiz', isTamil) : t('next_question', isTamil)}
              </button>
            )}
          </div>
        </div>
      )}
    </div>
  );
}

export function DuelScreen({ isTamil }) {
  const [p1, setP1] = useState('Team Alpha');
  const [p2, setP2] = useState('Team Orion');
  const [started, setStarted] = useState(false);
  const [deck, setDeck] = useState([]);
  const [idx, setIdx] = useState(0);
  const [scores, setScores] = useState([0, 0]);
  const [picked, setPicked] = useState(null);

  const launch = () => {
    setDeck([...QUIZ_BANK].sort(() => Math.random() - 0.5).slice(0, 6));
    setIdx(0);
    setScores([0, 0]);
    setPicked(null);
    setStarted(true);
  };

  const turn = idx % 2;
  const done = started && idx >= deck.length;
  const currentQ = started && !done ? deck[idx] : null;

  const choose = (optIdx) => {
    if (picked !== null) return;
    setPicked(optIdx);
    if (optIdx === currentQ.correctIndex) {
      setScores((prev) => {
        const next = [...prev];
        next[turn] += 1;
        return next;
      });
    }
  };

  return (
    <div className="stack-lg">
      <div>
        <h1 className="section-title">{t('nav_duel', isTamil)}</h1>
        <p className="section-sub">Local 2-Player Science &amp; Math Challenge</p>
      </div>

      {!started ? (
        <div className="card card-highlight stack" style={{ maxWidth: 640 }}>
          <div className="grid-2">
            <div className="field">
              <label className="field-label" htmlFor="duel-p1">{t('player_one', isTamil)}</label>
              <input id="duel-p1" className="input" value={p1} onChange={(e) => setP1(e.target.value)} />
            </div>
            <div className="field">
              <label className="field-label" htmlFor="duel-p2">{t('player_two', isTamil)}</label>
              <input id="duel-p2" className="input" value={p2} onChange={(e) => setP2(e.target.value)} />
            </div>
          </div>
          <button type="button" className="btn btn-primary" onClick={launch}>
            {t('start_duel', isTamil)}
          </button>
        </div>
      ) : (
        <div className="stack">
          <div className="grid-2">
            <div className={`card ${!done && turn === 0 ? 'card-highlight' : ''}`}>
              <div className="text-xs text-muted">{t('player_one', isTamil)}</div>
              <div className="row-between" style={{ marginTop: 4 }}>
                <span className="font-bold">{p1}</span>
                <span className="metric-value text-cyan">{scores[0]}</span>
              </div>
            </div>
            <div className={`card ${!done && turn === 1 ? 'card-highlight' : ''}`}>
              <div className="text-xs text-muted">{t('player_two', isTamil)}</div>
              <div className="row-between" style={{ marginTop: 4 }}>
                <span className="font-bold">{p2}</span>
                <span className="metric-value text-violet">{scores[1]}</span>
              </div>
            </div>
          </div>

          {done ? (
            <div className="card card-highlight stack" style={{ textAlign: 'center', alignItems: 'center' }}>
              <span className="badge badge-emerald">{t('winner_label', isTamil)}</span>
              <h2 className="hero-title">
                {scores[0] === scores[1] ? t('tie_label', isTamil) : scores[0] > scores[1] ? p1 : p2}
              </h2>
              <p className="text-slate text-sm">{scores[0]} — {scores[1]}</p>
              <button type="button" className="btn btn-primary" onClick={launch}>
                {t('rematch', isTamil)}
              </button>
            </div>
          ) : (
            <div className="card card-highlight stack">
              <div className="row-between">
                <span className="badge badge-amber">
                  {t('turn_label', isTamil)}: {turn === 0 ? p1 : p2}
                </span>
                <span className="badge">{idx + 1} / {deck.length}</span>
              </div>
              <h2 className="text-lg font-bold" style={{ margin: 0 }}>
                {isTamil ? currentQ.promptTa : currentQ.promptEn}
              </h2>
              <div className="grid-2">
                {(isTamil ? currentQ.optionsTa : currentQ.optionsEn).map((opt, i) => {
                  let cls = 'btn btn-ghost';
                  if (picked !== null) {
                    if (i === currentQ.correctIndex) cls = 'btn btn-emerald';
                    else if (i === picked) cls = 'btn btn-crimson';
                  }
                  return (
                    <button
                      key={i}
                      type="button"
                      className={cls}
                      style={{ justifyContent: 'flex-start', textAlign: 'left', whiteSpace: 'normal', padding: '12px 14px', height: 'auto' }}
                      onClick={() => choose(i)}
                      disabled={picked !== null}
                    >
                      {opt}
                    </button>
                  );
                })}
              </div>
              {picked !== null && (
                <div className="row-between">
                  <span className="text-xs text-slate">{isTamil ? currentQ.explanationTa : currentQ.explanationEn}</span>
                  <button type="button" className="btn btn-primary btn-sm" onClick={() => { setIdx((n) => n + 1); setPicked(null); }}>
                    {t('next_question', isTamil)}
                  </button>
                </div>
              )}
            </div>
          )}
        </div>
      )}
    </div>
  );
}
