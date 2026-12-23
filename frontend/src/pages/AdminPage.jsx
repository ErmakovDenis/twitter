import { useEffect, useState } from "react";
import { Link } from "react-router-dom";
import { usersApi } from "../api.js";
import { useAuth } from "../auth.jsx";
import { Empty, Status } from "../components/Status.jsx";

export function AdminPage() {
  const { user, refresh } = useAuth();
  const [people, setPeople] = useState([]);
  const [roles, setRoles] = useState({});
  const [loading, setLoading] = useState(true);
  const [error, setError] = useState("");
  const [notice, setNotice] = useState("");

  async function load() {
    setPeople(await usersApi.list());
    setLoading(false);
  }

  useEffect(() => {
    load().catch((err) => {
      setError(err.message);
      setLoading(false);
    });
  }, []);

  async function assign(userId) {
    const role = roles[userId] || "subscriber";
    try {
      await usersApi.assignRole(userId, role);
      setNotice(`Роль ${role} выдана`);
      await load();
    } catch (err) {
      setError(err.message);
    }
  }

  async function removeRole(person, role) {
    setError("");
    try {
      await usersApi.removeRole(person.id, role);
      setNotice(`Роль ${role} снята`);
      await load();
      if (user.id === person.id) {
        await refresh();
      }
    } catch (err) {
      setError(err.message);
    }
  }

  return (
    <section className="panel">
      <h2>Админка</h2>
      <p className="hint">Выдайте роли новым пользователям или снимите лишние. Без ролей пользователь остаётся guest.</p>
      <Status error={error} notice={notice} />
      {loading ? (
        <Empty>Загрузка пользователей…</Empty>
      ) : people.length === 0 ? (
        <Empty>Пользователей нет.</Empty>
      ) : (
        people.map((person) => (
          <div className="person" key={person.id}>
            <div className="row spread">
              <div>
                <Link to={`/people/${person.id}`}>
                  <strong>
                    {person.firstname} {person.lastname}
                  </strong>
                </Link>
                <div className="meta">{person.email}</div>
                <div className="roles">
                  {person.roles.map((role) => (
                    <span className="chip" key={role}>
                      {role}
                      <button
                        className="chip-remove"
                        type="button"
                        onClick={() => removeRole(person, role)}
                        aria-label={`Снять роль ${role}`}
                      >
                        ×
                      </button>
                    </span>
                  ))}
                </div>
              </div>
              <form
                className="row"
                onSubmit={(event) => {
                  event.preventDefault();
                  assign(person.id);
                }}
              >
                <select value={roles[person.id] || "subscriber"} onChange={(e) => setRoles((current) => ({ ...current, [person.id]: e.target.value }))}>
                  <option value="subscriber">subscriber</option>
                  <option value="producer">producer</option>
                  <option value="administrator">administrator</option>
                </select>
                <button className="btn secondary" type="submit">
                  Выдать роль
                </button>
              </form>
            </div>
          </div>
        ))
      )}
    </section>
  );
}
