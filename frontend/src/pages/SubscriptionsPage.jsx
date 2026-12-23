import { useEffect, useState } from "react";
import { Link } from "react-router-dom";
import { twitterApi } from "../api.js";
import { useAuth } from "../auth.jsx";
import { Empty, Status, formatDate } from "../components/Status.jsx";
import { canSubscribe } from "../roles.js";

export function SubscriptionsPage() {
  const { user } = useAuth();
  const [items, setItems] = useState([]);
  const [loading, setLoading] = useState(true);
  const [error, setError] = useState("");
  const [notice, setNotice] = useState("");

  async function load() {
    setItems(await twitterApi.mySubscriptions());
    setLoading(false);
  }

  useEffect(() => {
    if (!canSubscribe(user)) {
      setLoading(false);
      return;
    }
    load().catch((err) => {
      setError(err.message);
      setLoading(false);
    });
  }, [user]);

  if (!canSubscribe(user)) {
    return (
      <section className="panel">
        <h2>Подписки</h2>
        <Empty>Подписываться могут subscriber, producer или administrator.</Empty>
      </section>
    );
  }

  async function unsubscribe(authorId) {
    try {
      await twitterApi.unsubscribe(authorId);
      setNotice("Подписка снята");
      await load();
    } catch (err) {
      setError(err.message);
    }
  }

  return (
    <section className="panel">
      <h2>Подписки</h2>
      <Status error={error} notice={notice} />
      {loading ? (
        <Empty>Загрузка подписок…</Empty>
      ) : items.length === 0 ? (
        <Empty>
          Подписок нет. <Link to="/people">Найти авторов</Link>.
        </Empty>
      ) : (
        items.map((item) => (
          <div className="person row spread" key={item.authorId}>
            <div>
              <Link to={`/people/${item.authorId}`}>
                <strong>{item.name}</strong>
              </Link>
              <div className="meta">{formatDate(item.createdAt)}</div>
            </div>
            <button className="btn secondary" type="button" onClick={() => unsubscribe(item.authorId)}>
              Отписаться
            </button>
          </div>
        ))
      )}
    </section>
  );
}
