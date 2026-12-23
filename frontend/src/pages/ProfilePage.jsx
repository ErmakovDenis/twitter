import { useState } from "react";
import { usersApi } from "../api.js";
import { useAuth } from "../auth.jsx";
import { RoleChips, Status } from "../components/Status.jsx";

export function ProfilePage() {
  const { user, setUser } = useAuth();
  const [form, setForm] = useState({
    firstname: user.firstname,
    lastname: user.lastname,
    email: user.email,
    phone_number: user.phone_number || "",
  });
  const [error, setError] = useState("");
  const [notice, setNotice] = useState("");

  function update(field) {
    return (event) => setForm((current) => ({ ...current, [field]: event.target.value }));
  }

  async function onSubmit(event) {
    event.preventDefault();
    setError("");
    setNotice("");
    try {
      const updated = await usersApi.patch(user.id, {
        ...form,
        phone_number: form.phone_number || null,
      });
      setUser(updated);
      setNotice("Профиль обновлён");
    } catch (err) {
      setError(err.message);
    }
  }

  return (
    <section className="panel">
      <h2>Профиль</h2>
      <RoleChips roles={user.roles} />
      <Status error={error} notice={notice} />
      <form className="stack" onSubmit={onSubmit} style={{ marginTop: 16 }}>
        <label>Имя</label>
        <input value={form.firstname} onChange={update("firstname")} />
        <label>Фамилия</label>
        <input value={form.lastname} onChange={update("lastname")} />
        <label>Email</label>
        <input value={form.email} onChange={update("email")} />
        <label>Телефон</label>
        <input value={form.phone_number} onChange={update("phone_number")} />
        <div className="row">
          <button className="btn" type="submit">
            Сохранить
          </button>
        </div>
      </form>
    </section>
  );
}
