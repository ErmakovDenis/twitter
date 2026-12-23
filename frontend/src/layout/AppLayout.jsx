import { NavLink, Outlet, useNavigate } from "react-router-dom";
import { useAuth } from "../auth.jsx";
import { canPost, canSubscribe, isAdmin } from "../roles.js";
import { RoleChips } from "../components/Status.jsx";

export function AppLayout() {
  const { user, logout } = useAuth();
  const navigate = useNavigate();

  async function onLogout() {
    await logout();
    navigate("/login");
  }

  return (
    <div className="shell">
      <aside className="side">
        <NavLink to="/feed" className="brand-link">
          <h1 className="brand">твиттер</h1>
        </NavLink>
        <nav className="nav">
          <NavLink to="/feed">Лента</NavLink>
          {canPost(user) && <NavLink to="/posts">Мои посты</NavLink>}
          <NavLink to="/people">Люди</NavLink>
          {canSubscribe(user) && <NavLink to="/subscriptions">Подписки</NavLink>}
          {canPost(user) && <NavLink to="/subscribers">Подписчики</NavLink>}
          <NavLink to="/profile">Профиль</NavLink>
          {isAdmin(user) && <NavLink to="/admin">Админка</NavLink>}
        </nav>
        <div className="who">
          <strong>
            {user.firstname} {user.lastname}
          </strong>
          {user.email}
          <RoleChips roles={user.roles} />
        </div>
        <button className="btn secondary" onClick={onLogout}>
          Выйти
        </button>
      </aside>
      <main className="main">
        <Outlet />
      </main>
    </div>
  );
}
