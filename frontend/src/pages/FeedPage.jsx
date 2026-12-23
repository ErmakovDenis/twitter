import { useEffect, useState } from "react";
import { Link } from "react-router-dom";
import { twitterApi } from "../api.js";
import { useAuth } from "../auth.jsx";
import { Empty, Status, formatDate } from "../components/Status.jsx";
import { canFeed, canPost } from "../roles.js";

export function FeedPage() {
  const { user } = useAuth();
  const [items, setItems] = useState([]);
  const [loading, setLoading] = useState(true);
  const [text, setText] = useState("");
  const [error, setError] = useState("");
  const [notice, setNotice] = useState("");

  async function load() {
    if (!canFeed(user)) {
      setLoading(false);
      return;
    }
    setItems(await twitterApi.feed());
    setLoading(false);
  }

  useEffect(() => {
    load().catch((err) => {
      setError(err.message);
      setLoading(false);
    });
  }, [user]);

  async function publish(event) {
    event.preventDefault();
    setError("");
    try {
      await twitterApi.create(text);
      setText("");
      setNotice("Опубликовано");
      await load();
    } catch (err) {
      setError(err.message);
    }
  }

  if (!canFeed(user)) {
    return (
      <section className="panel">
        <h2>Лента</h2>
        <Empty>Нужна роль subscriber, producer или administrator. Её выдаёт админ.</Empty>
      </section>
    );
  }

  return (
    <>
      <section className="panel">
        <h2>Лента</h2>
        <Status error={error} notice={notice} />
        {canPost(user) ? (
          <form className="stack" onSubmit={publish}>
            <textarea value={text} onChange={(e) => setText(e.target.value)} maxLength={2000} placeholder="Что нового?" required />
            <div className="row">
              <button className="btn" type="submit">
                Опубликовать
              </button>
            </div>
          </form>
        ) : (
          <p className="hint">Писать посты может producer.</p>
        )}
      </section>
      <section className="panel">
        {loading ? (
          <Empty>Загрузка ленты…</Empty>
        ) : items.length === 0 ? (
          <Empty>
            Пока пусто. <Link to="/people">Подпишитесь на producer</Link>.
          </Empty>
        ) : (
          items.map((item) => (
            <article className="feed-item" key={item.id}>
              <div className="meta">
                <Link to={`/people/${item.author.id}`}>{item.author.name}</Link> · {formatDate(item.createdAt)}
              </div>
              <div>{item.text}</div>
            </article>
          ))
        )}
      </section>
    </>
  );
}
