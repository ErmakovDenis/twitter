import { useState } from "react";
import { Link } from "react-router-dom";
import { useAuth } from "../auth.jsx";

export function RegisterPage() {
  const { register } = useAuth();
  const [form, setForm] = useState({
    firstname: "",
    lastname: "",
    email: "",
    phone_number: "",
    password: "",
  });
  const [error, setError] = useState("");
  const [busy, setBusy] = useState(false);

  function update(field) {
    return (event) => setForm((current) => ({ ...current, [field]: event.target.value }));
  }

  async function onSubmit(event) {
    event.preventDefault();
    setBusy(true);
    setError("");
    try {
      await register({
        ...form,
        phone_number: form.phone_number || null,
      });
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
        <p className="lead">После регистрации роль guest. Subscriber или producer выдаёт администратор.</p>
        <label>Имя</label>
        <input value={form.firstname} onChange={update("firstname")} required />
        <label>Фамилия</label>
        <input value={form.lastname} onChange={update("lastname")} required />
        <label>Email</label>
        <input value={form.email} onChange={update("email")} type="email" required />
        <label>Телефон</label>
        <input value={form.phone_number} onChange={update("phone_number")} placeholder="+7..." />
        <label>Пароль</label>
        <input value={form.password} onChange={update("password")} type="password" required />
        <div className="row" style={{ marginTop: 18 }}>
          <button className="btn" disabled={busy} type="submit">
            Создать аккаунт
          </button>
          <Link to="/login">Уже есть вход</Link>
        </div>
        <p className="error">{error}</p>
      </form>
    </div>
  );
}
