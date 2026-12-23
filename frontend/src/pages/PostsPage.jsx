import { useEffect, useState } from "react";
import { twitterApi } from "../api.js";
import { useAuth } from "../auth.jsx";
import { Empty, Status, formatDate } from "../components/Status.jsx";
import { canPost } from "../roles.js";

export function PostsPage() {
  const { user } = useAuth();
  const [items, setItems] = useState([]);
  const [drafts, setDrafts] = useState({});
  const [loading, setLoading] = useState(true);
  const [text, setText] = useState("");
  const [error, setError] = useState("");
  const [notice, setNotice] = useState("");

  async function load() {
    const posts = await twitterApi.byAuthor(user.id);
    setItems(posts);
    setDrafts(Object.fromEntries(posts.map((post) => [post.id, post.text])));
    setLoading(false);
  }

  useEffect(() => {
    if (!canPost(user)) {
      setLoading(false);
      return;
    }
    load().catch((err) => {
      setError(err.message);
      setLoading(false);
    });
  }, [user]);

  if (!canPost(user)) {
    return (
      <section className="panel">
        <h2>Мои посты</h2>
        <Empty>Публиковать может producer или administrator.</Empty>
      </section>
    );
  }

  async function publish(event) {
    event.preventDefault();
    try {
      await twitterApi.create(text);
      setText("");
      setNotice("Опубликовано");
      await load();
    } catch (err) {
      setError(err.message);
    }
  }

  async function save(id) {
    try {
      await twitterApi.update(id, drafts[id]);
      setNotice("Сохранено");
      await load();
    } catch (err) {
      setError(err.message);
    }
  }

  async function remove(id) {
    try {
      await twitterApi.remove(id);
      setNotice("Удалено");
      await load();
    } catch (err) {
      setError(err.message);
    }
  }

  return (
    <>
      <section className="panel">
        <h2>Мои посты</h2>
        <Status error={error} notice={notice} />
        <form className="stack" onSubmit={publish}>
          <textarea value={text} onChange={(e) => setText(e.target.value)} maxLength={2000} placeholder="Новый пост" required />
          <div className="row">
            <button className="btn" type="submit">
              Опубликовать
            </button>
          </div>
        </form>
      </section>
      <section className="panel">
        {loading ? (
          <Empty>Загрузка постов…</Empty>
        ) : items.length === 0 ? (
          <Empty>Постов ещё нет.</Empty>
        ) : (
          items.map((item) => (
            <article className="feed-item" key={item.id}>
              <div className="meta">{formatDate(item.createdAt)}</div>
              <textarea value={drafts[item.id] ?? ""} onChange={(e) => setDrafts((current) => ({ ...current, [item.id]: e.target.value }))} />
              <div className="row" style={{ marginTop: 8 }}>
                <button className="btn secondary" type="button" onClick={() => save(item.id)}>
                  Сохранить
                </button>
                <button className="btn danger" type="button" onClick={() => remove(item.id)}>
                  Удалить
                </button>
              </div>
            </article>
          ))
        )}
      </section>
    </>
  );
}
