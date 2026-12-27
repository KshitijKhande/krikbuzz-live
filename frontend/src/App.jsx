
import { useCallback, useEffect, useRef, useState } from "react";
import "./App.css";

const API = "https://krikbuzz-live-backend-z9uy.onrender.com/api";
const WS = "wss://krikbuzz-live-backend-z9uy.onrender.com/ws";

export default function App() {
  const [token, setToken] = useState(localStorage.getItem("krikbuzz_token") || "");
  const [user, setUser] = useState(JSON.parse(localStorage.getItem("krikbuzz_user") || "null"));
  const [email, setEmail] = useState("");
  const [password, setPassword] = useState("");
  const [name, setName] = useState("");
  const [signup, setSignup] = useState(false);
  const [matches, setMatches] = useState([]);
  const [selected, setSelected] = useState(null);
  const [balls, setBalls] = useState([]);
  const [chat, setChat] = useState([]);
  const [chatText, setChatText] = useState("");
  const [question, setQuestion] = useState("");
  const [answer, setAnswer] = useState("");
  const [commentary, setCommentary] = useState("");
  const [leaderboard, setLeaderboard] = useState([]);
  const [prediction, setPrediction] = useState("0-5");
  const [innings, setInnings] = useState("1");
  const [over, setOver] = useState("1");
  const [loading, setLoading] = useState(false);
  const [error, setError] = useState("");
  const [notice, setNotice] = useState("");
  const socketRef = useRef(null);

  const request = useCallback(async (path, options = {}) => {
    const response = await fetch(`${API}${path}`, {
      ...options,
      headers: {
        "Content-Type": "application/json",
        ...(token ? { Authorization: `Bearer ${token}` } : {}),
        ...(options.headers || {})
      }
    });
    const data = await response.json().catch(() => ({}));
    if (!response.ok) throw new Error(data.error || data.message || `Request failed (${response.status})`);
    return data;
  }, [token]);

  const loadMatches = useCallback(async () => {
    try {
      const data = await request("/matches");
      const list = Array.isArray(data) ? data : data.matches || [];
      setMatches(list);
      setSelected(current => current ? list.find(m => m.id === current.id) || current : list[0] || null);
    } catch (e) {
      setError(e.message);
    }
  }, [request]);

  const loadChat = useCallback(async (id) => {
    try {
      const data = await request(`/matches/${id}/chat`);
      setChat(Array.isArray(data) ? data : []);
    } catch {}
  }, [request]);

  const loadLeaderboard = useCallback(async (id) => {
  try {
    const data = await request(`/matches/${id}/leaderboard`);

    console.log("Leaderboard API response:", data);

    setLeaderboard(
      Array.isArray(data) ? data : data.leaderboard || []
    );
  } catch (e) {
    console.error("Leaderboard error:", e);
    setError("Unable to load leaderboard: " + e.message);
  }
}, [request]);

  const loadCommentary = useCallback(async (id) => {
    try {
      const data = await request(`/matches/${id}/commentary`);
      setCommentary(data.commentary || "");
    } catch {}
  }, [request]);

  const loadBalls = useCallback(async (id) => {
    try {
      const data = await request(`/matches/${id}/balls?since=0`);
      setBalls(data.balls || []);
    } catch (e) {
      setError(e.message);
    }
  }, [request]);

  useEffect(() => {
    if (!token) return;
    loadMatches();
  }, [token, loadMatches]);

  useEffect(() => {
    if (!selected || !token) return;
    const id = selected.id;
    setBalls([]);
    loadBalls(id);
    loadChat(id);
    loadLeaderboard(id);
    loadCommentary(id);

    const latestSeq = () => Math.max(0, ...balls.map(b => Number(b.seq) || 0));
    const since = latestSeq();
    const socket = new WebSocket(`${WS}?matchId=${id}&since=${since}`);
    socketRef.current = socket;

    socket.onmessage = event => {
      try {
        const incoming = JSON.parse(event.data);
        if (incoming.type === "ball") {
          setBalls(previous => {
            if (previous.some(b => Number(b.seq) === Number(incoming.seq))) return previous;
            return [...previous, incoming].sort((a, b) => a.seq - b.seq);
          });
          loadCommentary(id);
          loadMatches();
        }
      } catch {}
    };
    socket.onerror = () => setNotice("Live connection interrupted. Reconnecting may be required.");
    socket.onclose = () => {};

    const chatTimer = setInterval(() => loadChat(id), 4000);
    const boardTimer = setInterval(() => loadLeaderboard(id), 8000);

    return () => {
      clearInterval(chatTimer);
      clearInterval(boardTimer);
      socket.close();
    };
  }, [selected?.id, token]); // eslint-disable-line react-hooks/exhaustive-deps

  async function authenticate(e) {
    e.preventDefault();
    setLoading(true);
    setError("");
    try {
      const endpoint = signup ? "/auth/signup" : "/auth/login";
      const payload = signup ? { name, email, password } : { email, password };
      const data = await request(endpoint, { method: "POST", body: JSON.stringify(payload) });
      localStorage.setItem("krikbuzz_token", data.token);
      localStorage.setItem("krikbuzz_user", JSON.stringify(data.user));
      setToken(data.token);
      setUser(data.user);
      setNotice("Welcome to Krikbuzz Live!");
    } catch (e) {
      setError(e.message);
    } finally {
      setLoading(false);
    }
  }

  function logout() {
    socketRef.current?.close();
    localStorage.removeItem("krikbuzz_token");
    localStorage.removeItem("krikbuzz_user");
    setToken("");
    setUser(null);
    setMatches([]);
    setSelected(null);
  }

  async function sendChat(e) {
    e.preventDefault();
    if (!chatText.trim() || !selected) return;
    try {
      await request(`/matches/${selected.id}/chat`, {
        method: "POST",
        body: JSON.stringify({ text: chatText })
      });
      setChatText("");
      loadChat(selected.id);
      setError("");
    } catch (e) {
      setError(e.message);
    }
  }

  async function askMatch(e) {
    e.preventDefault();
    if (!question.trim() || !selected) return;
    try {
      const data = await request(`/matches/${selected.id}/ask`, {
        method: "POST",
        body: JSON.stringify({ question })
      });
      setAnswer(data.answer || "No answer returned.");
    } catch (e) {
      setError(e.message);
    }
  }

  async function submitPrediction(e) {
  e.preventDefault();

  if (!selected) return;

  try {
    const data = await request(`/matches/${selected.id}/predictions`, {
      method: "POST",
      body: JSON.stringify({
        innings: Number(innings),
        over: Number(over),
        bucket: prediction
      })
    });

    setNotice(data.message || "Prediction submitted!");

    await loadLeaderboard(selected.id);

  } catch (e) {
    setError(e.message);
  }
}

  async function simulate() {
    try {
      const data = await request(`/matches/${selected.id}/simulate`, {
        method: "POST",
        body: JSON.stringify({ deliveries: 6 })
      });
      setNotice(data.message || "Ball simulation started.");
      loadMatches();
    } catch (e) {
      setError(e.message);
    }
  }

  if (!token) {
    return (
      <main className="auth-page">
        <div className="auth-card">
          <div className="brand-mark">K</div>
          <p className="eyebrow">THE GAME. LIVE.</p>
          <h1>Krikbuzz <span>Live</span></h1>
          <p className="muted">Your cricket match centre, powered by live data.</p>
          <form onSubmit={authenticate}>
            {signup && <label>Your name<input value={name} onChange={e => setName(e.target.value)} required placeholder="Your name" /></label>}
            <label>Email address<input type="email" value={email} onChange={e => setEmail(e.target.value)} required placeholder="you@example.com" /></label>
            <label>Password<input type="password" value={password} onChange={e => setPassword(e.target.value)} required minLength="6" placeholder="Enter password" /></label>
            <button className="primary full" disabled={loading}>{loading ? "Please wait..." : signup ? "Create account" : "Sign in"}</button>
          </form>
          <p className="switch-auth">
            {signup ? "Already registered?" : "New to Krikbuzz?"}
            <button className="text-button" onClick={() => setSignup(!signup)}>{signup ? "Sign in" : "Create account"}</button>
          </p>
          {error && <p className="error">{error}</p>}
        </div>
      </main>
    );
  }

 
const current = selected || {};
const latest = balls[balls.length - 1];

const currentInnings = current.innings?.[0] || {};

const scoreRuns = currentInnings.runs ?? "—";
const wickets = currentInnings.wickets ?? "—";
const overs = currentInnings.overs ?? "—";
const runRate = currentInnings.runRate ?? "—";


  return (
    <div className="app-shell">
      <header className="topbar">
        <div className="brand"><div className="brand-mark small">K</div><span>Krikbuzz <b>Live</b></span></div>
        <div className="top-actions">
          <span className="user-label">{user?.name || user?.email || "Fan"}</span>
          <button className="outline small-btn" onClick={logout}>Log out</button>
        </div>
      </header>

      <main className="dashboard">
        <section className="welcome-row">
          <div><p className="eyebrow">YOUR CRICKET COMMAND CENTRE</p><h1>Match centre</h1><p className="muted">Follow the action. Make predictions. Join the conversation.</p></div>
          <div className="live-pill"><span className="live-dot" /> LIVE EXPERIENCE</div>
        </section>

        {error && <div className="alert error-alert"><span>{error}</span><button onClick={() => setError("")}>×</button></div>}
        {notice && <div className="alert notice-alert"><span>{notice}</span><button onClick={() => setNotice("")}>×</button></div>}

        <section className="match-layout">
          <aside className="panel match-list">
            <div className="panel-heading"><h2>Matches</h2><button className="icon-btn" onClick={loadMatches} aria-label="Refresh matches">↻</button></div>
            {matches.length === 0 && <p className="muted">No matches available.</p>}
            {matches.map(match => (
              <button key={match.id} className={`match-option ${selected?.id === match.id ? "active" : ""}`} onClick={() => setSelected(match)}>
                <span className="match-status">{match.status || "MATCH"}</span>
                <strong>{match.teamA || "Team A"}</strong>
                <span className="versus">vs</span>
                <strong>{match.teamB || "Team B"}</strong>
                <span className="match-id">Match #{match.id}</span>
              </button>
            ))}
          </aside>

          <section className="main-column">
            <div className="score-card">
              <div className="score-top"><span className="live-pill"><span className="live-dot" /> {current.status || "MATCH CENTRE"}</span><span className="match-id">MATCH #{current.id || "—"}</span></div>
              <div className="teams"><div><span className="team-icon">🏏</span><h2>{current.teamA || "Select a match"}</h2></div><span className="vs">VS</span><div><span className="team-icon">🏏</span><h2>{current.teamB || "Waiting"}</h2></div></div>
              <div className="score-number">{scoreRuns}<span> / {wickets}</span></div>
              <p className="muted">Runs / Wickets</p>
              <div className="score-stats">
                <div><span>Overs</span><strong>{overs}</strong></div>
                <div><span>Run rate</span><strong>{runRate}</strong></div>
                <div>
  <span>Deliveries received</span>
  <strong>{currentInnings.totalDeliveries ?? balls.length}</strong>
</div>
              </div>
              {user?.role === "ADMIN" && <button className="primary simulate-btn" onClick={simulate}>＋ Simulate 6 deliveries</button>}
            </div>

            <div className="panel">
              <div className="panel-heading"><h2>AI ball commentary</h2><span className="ai-tag">AI INSIGHT</span></div>
              <p className="commentary">{commentary || "Commentary will appear when ball data is available."}</p>
              {latest && <p className="muted tiny">Latest recorded delivery · Ball #{latest.seq}</p>}
            </div>

            <div className="panel">
              <div className="panel-heading"><h2>Live ball feed</h2><span className="muted tiny">WebSocket</span></div>
              {balls.length === 0 ? <p className="muted">Waiting for deliveries...</p> : (
                <div className="ball-feed">
                  {[...balls].reverse().slice(0, 15).map(ball => (
                    <div className="ball-row" key={ball.seq}>
                      <span className="ball-seq">#{ball.seq}</span>
                      <span>Over {ball.over}.{ball.ball}</span>
                      <strong className={ball.wicket ? "wicket" : (ball.runs === 4 || ball.runs === 6 ? "boundary" : "")}>
                        {ball.wicket ? "WICKET" : ball.extraType && ball.extraType !== "NONE" ? ball.extraType : `${ball.runs} run${ball.runs === 1 ? "" : "s"}`}
                      </strong>
                      <span className="muted">{ball.batter || ""}</span>
                    </div>
                  ))}
                </div>
              )}
            </div>
          </section>
        </section>

        <section className="feature-grid">
          <div className="panel">
            <div className="panel-heading"><h2>Over prediction</h2><span className="ai-tag">FAN GAME</span></div>
            <p className="muted">Predict the total runs in an upcoming over.</p>
            <form onSubmit={submitPrediction} className="feature-form">
              <label>Innings<input type="number" min="1" value={innings} onChange={e => setInnings(e.target.value)} /></label>
              <label>Over number<input type="number" min="1" max="20" value={over} onChange={e => setOver(e.target.value)} /></label>
              <label>Run bucket<select value={prediction} onChange={e => setPrediction(e.target.value)}><option>0-5</option><option>6-10</option><option>11+</option></select></label>
              <button className="primary">Submit prediction</button>
            </form>
            <p className="tiny muted">Submit before the over begins. Exact prediction: 10 points. Adjacent bucket: 3 points.</p>
          </div>

          <div className="panel">
            <div className="panel-heading"><h2>Leaderboard</h2><span className="ai-tag">TOP FANS</span></div>
            {leaderboard.length === 0 ? <p className="muted">No leaderboard scores yet.</p> : leaderboard.slice(0, 8).map((item, index) => (
              <div className="leader-row" key={item.userId || item.name || index}>
                <span className="rank">{item.rank || index + 1}</span><strong>{item.name || item.user || "Fan"}</strong><span className="points">{item.points || 0} pts</span>
              </div>
            ))}
          </div>

          <div className="panel chat-panel">
            <div className="panel-heading"><h2>Fan chat</h2><span className="live-dot" /></div>
            <div className="chat-messages" aria-live="polite">
              {chat.length === 0 && <p className="muted">Be the first to join the conversation.</p>}
              {chat.map(message => <div className="chat-message" key={message.id}><strong>{message.user || "Fan"}</strong><p>{message.message}</p></div>)}
            </div>
            <form className="chat-form" onSubmit={sendChat}>
              <input value={chatText} onChange={e => setChatText(e.target.value)} maxLength="500" placeholder="Say something about the match..." aria-label="Chat message" />
              <button className="primary">Send</button>
            </form>
          </div>

          <div className="panel ask-panel">
            <div className="panel-heading"><h2>Ask the match</h2><span className="ai-tag">AI ASSISTANT</span></div>
            <p className="muted">Ask questions about recorded match data.</p>
            <form onSubmit={askMatch} className="ask-form">
              <input value={question} onChange={e => setQuestion(e.target.value)} placeholder="e.g. What is the current score?" aria-label="Ask a match question" />
              <button className="primary">Ask</button>
            </form>
            {answer && <div className="answer-box"><strong>Match assistant</strong><p>{answer}</p></div>}
          </div>
        </section>
        <footer>KRiKBUZZ LIVE · Demo match data · Built for real-time cricket engagement</footer>
      </main>
    </div>
  );
}
