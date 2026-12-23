import { useEffect, useState } from "react";
import { Link } from "react-router-dom";
import { twitterApi } from "../api.js";
import { useAuth } from "../auth.jsx";
import { Empty, Status, formatDate } from "../components/Status.jsx";
import { canPost } from "../roles.js";

export function SubscribersPage() {
  const { user } = useAuth();
  const [items, setItems] = useState([]);
  const [loading, setLoading] = useState(true);
  const [error, setError] = useState("");

  useEffect(() => {
    if (!canPost(user)) {
      setLoading(false);
      return;
    }
    twitterApi
      .subscribers(user.id)
      .then((list) => {
        setItems(list);
        setLoading(false);
      })
      .catch((err) => {
        setError(err.message);
        setLoading(false);
      });
  }, [user]);

  if (!canPost(user)) {
    return (
      <section className="panel">
        <h2>Подписчики</h2>
        <Empty>Список подписчиков доступен producer или administrator.</Empty>
      </section>
    );
  }

  return (
    <section className="panel">
      <h2>Подписчики</h2>
      <Status error={error} />
      {loading ? (
        <Empty>Загрузка подписчиков…</Empty>
      ) : items.length === 0 ? (
        <Empty>Пока никто не подписан.</Empty>
      ) : (
        items.map((item) => (
          <div className="person" key={item.subscriberId}>
            <Link to={`/people/${item.subscriberId}`}>
              <strong>{item.name}</strong>
            </Link>
            <div className="meta">{formatDate(item.createdAt)}</div>
          </div>
        ))
      )}
    </section>
  );
}
