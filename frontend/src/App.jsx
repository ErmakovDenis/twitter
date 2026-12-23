import { Navigate, Outlet, Route, Routes } from "react-router-dom";
import { useAuth } from "./auth.jsx";
import { AppLayout } from "./layout/AppLayout.jsx";
import { LoginPage } from "./pages/LoginPage.jsx";
import { RegisterPage } from "./pages/RegisterPage.jsx";
import { FeedPage } from "./pages/FeedPage.jsx";
import { PostsPage } from "./pages/PostsPage.jsx";
import { PeoplePage } from "./pages/PeoplePage.jsx";
import { PersonPage } from "./pages/PersonPage.jsx";
import { SubscriptionsPage } from "./pages/SubscriptionsPage.jsx";
import { SubscribersPage } from "./pages/SubscribersPage.jsx";
import { ProfilePage } from "./pages/ProfilePage.jsx";
import { AdminPage } from "./pages/AdminPage.jsx";
import { isAdmin } from "./roles.js";

function GuestOnly() {
  const { user, ready } = useAuth();
  if (!ready) return <p className="boot">Загрузка…</p>;
  if (user) return <Navigate to="/feed" replace />;
  return <Outlet />;
}

function RequireAuth() {
  const { user, ready } = useAuth();
  if (!ready) return <p className="boot">Загрузка…</p>;
  if (!user) return <Navigate to="/login" replace />;
  return <Outlet />;
}

function RequireAdmin() {
  const { user } = useAuth();
  if (!isAdmin(user)) return <Navigate to="/feed" replace />;
  return <Outlet />;
}

export default function App() {
  return (
    <Routes>
      <Route element={<GuestOnly />}>
        <Route path="/login" element={<LoginPage />} />
        <Route path="/register" element={<RegisterPage />} />
      </Route>
      <Route element={<RequireAuth />}>
        <Route element={<AppLayout />}>
          <Route path="/" element={<Navigate to="/feed" replace />} />
          <Route path="/feed" element={<FeedPage />} />
          <Route path="/posts" element={<PostsPage />} />
          <Route path="/people" element={<PeoplePage />} />
          <Route path="/people/:id" element={<PersonPage />} />
          <Route path="/subscriptions" element={<SubscriptionsPage />} />
          <Route path="/subscribers" element={<SubscribersPage />} />
          <Route path="/profile" element={<ProfilePage />} />
          <Route element={<RequireAdmin />}>
            <Route path="/admin" element={<AdminPage />} />
          </Route>
        </Route>
      </Route>
      <Route path="*" element={<Navigate to="/feed" replace />} />
    </Routes>
  );
}
