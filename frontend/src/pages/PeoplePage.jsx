import { useEffect, useState } from "react";
import { Link } from "react-router-dom";
import { twitterApi, usersApi } from "../api.js";
import { useAuth } from "../auth.jsx";
import { Empty, RoleChips, Status } from "../components/Status.jsx";
import { canSubscribe, isProducer } from "../roles.js";

export function PeoplePage() {
  const { user } = useAuth();
  const [people, setPeople] = useState([]);
  const [subscribed, setSubscribed] = useState(new Set());
  const [loading, setLoading] = useState(true);
  const [error, setError] = useState("");
  const [notice, setNotice] = useState("");

  async function load() {
    const list = await usersApi.list();
    setPeople(list);
    if (canSubscribe(user)) {
      const mine = await twitterApi.mySubscriptions();
      setSubscribed(new Set(mine.map((item) => item.authorId)));
    }
    setLoading(false);
  }

  useEffect(() => {
    load().catch((err) => {
      setError(err.message);
      setLoading(false);
    });
  }, [user]);

  async function toggle(person) {
    setError("");
    try {
      if (subscribed.has(person.id)) {
        await twitterApi.unsubscribe(person.id);
        setNotice("Подписка снята");
      } else {
        await twitterApi.subscribe(person.id);
        setNotice("Подписка оформлена");
      }
      await load();
    } catch (err) {
      setError(err.message);
    }
  }

  return (
    <section className="panel">
      <h2>Люди</h2>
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
                <RoleChips roles={person.roles} />
              </div>
              <div className="row">
                <Link className="btn secondary" to={`/people/${person.id}`}>
                  Профиль
                </Link>
                {canSubscribe(user) && isProducer(person) && person.id !== user.id && (
                  <button className={subscribed.has(person.id) ? "btn secondary" : "btn"} type="button" onClick={() => toggle(person)}>
                    {subscribed.has(person.id) ? "Отписаться" : "Подписаться"}
                  </button>
                )}
              </div>
            </div>
          </div>
        ))
      )}
    </section>
  );
}
