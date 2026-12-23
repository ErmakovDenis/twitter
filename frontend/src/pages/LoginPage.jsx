import { useState } from "react";
import { Link } from "react-router-dom";
import { useAuth } from "../auth.jsx";

export function LoginPage() {
  const { login } = useAuth();
  const [email, setEmail] = useState("admin@twitter.local");
  const [password, setPassword] = useState("admin12345");
  const [error, setError] = useState("");
  const [busy, setBusy] = useState(false);

  async function onSubmit(event) {
    event.preventDefault();
    setBusy(true);
    setError("");
    try {
      await login(email, password);
    } catch (err) {
      setError(err.message);
    } finally {
      setBusy(false);
    }
  }

  return (
    <div className="auth">
      <form className="auth-card" onSubmit={onSubmit}>
        <h1 className="brand">твиттер</h1>
        <label>Email</label>
        <input value={email} onChange={(e) => setEmail(e.target.value)} type="email" required />
        <label>Пароль</label>
        <input value={password} onChange={(e) => setPassword(e.target.value)} type="password" required />
        <div className="row" style={{ marginTop: 18 }}>
          <button className="btn" disabled={busy} type="submit">
            Войти
          </button>
          <Link to="/register">Нет аккаунта</Link>
        </div>
        <p className="error">{error}</p>
        <p className="hint">Админ: admin@twitter.local / admin12345</p>
      </form>
    </div>
  );
}
