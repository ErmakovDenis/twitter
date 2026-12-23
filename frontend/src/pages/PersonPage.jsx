import { useEffect, useState } from "react";
import { Link, useParams } from "react-router-dom";
import { twitterApi, usersApi } from "../api.js";
import { useAuth } from "../auth.jsx";
import { Empty, RoleChips, Status, formatDate } from "../components/Status.jsx";
import { canSubscribe, isProducer } from "../roles.js";

export function PersonPage() {
  const { id } = useParams();
  const { user } = useAuth();
  const [person, setPerson] = useState(null);
  const [posts, setPosts] = useState([]);
  const [subscribed, setSubscribed] = useState(false);
  const [error, setError] = useState("");
  const [notice, setNotice] = useState("");

  async function load() {
    const profile = await usersApi.get(id);
    const authorPosts = await twitterApi.byAuthor(id);
    setPerson(profile);
    setPosts(authorPosts);
    if (canSubscribe(user)) {
      const mine = await twitterApi.mySubscriptions();
      setSubscribed(mine.some((item) => item.authorId === Number(id)));
    }
  }

  useEffect(() => {
    load().catch((err) => setError(err.message));
  }, [id, user]);

  async function toggle() {
    try {
      if (subscribed) await twitterApi.unsubscribe(Number(id));
      else await twitterApi.subscribe(Number(id));
      setNotice(subscribed ? "Подписка снята" : "Подписка оформлена");
      await load();
    } catch (err) {
      setError(err.message);
    }
  }

  if (!person) {
    return (
      <section className="panel">
        <Status error={error} />
        <Empty>Загрузка профиля…</Empty>
      </section>
    );
  }

  return (
    <>
      <section className="panel">
        <p className="hint">
          <Link to="/people">← Люди</Link>
        </p>
        <h2>
          {person.firstname} {person.lastname}
        </h2>
        <p className="meta">{person.email}</p>
        <RoleChips roles={person.roles} />
        <Status error={error} notice={notice} />
        {canSubscribe(user) && isProducer(person) && person.id !== user.id && (
          <div className="row" style={{ marginTop: 12 }}>
            <button className={subscribed ? "btn secondary" : "btn"} type="button" onClick={toggle}>
              {subscribed ? "Отписаться" : "Подписаться"}
            </button>
          </div>
        )}
      </section>
      <section className="panel">
        <h2>Посты</h2>
        {posts.length === 0 ? (
          <Empty>У автора нет постов.</Empty>
        ) : (
          posts.map((item) => (
            <article className="feed-item" key={item.id}>
              <div className="meta">{formatDate(item.createdAt)}</div>
              <div>{item.text}</div>
            </article>
          ))
        )}
      </section>
    </>
  );
}
