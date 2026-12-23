import { createContext, useContext, useEffect, useMemo, useState } from "react";
import { getToken, setToken, usersApi } from "./api.js";

const AuthContext = createContext(null);

export function AuthProvider({ children }) {
  const [user, setUser] = useState(null);
  const [ready, setReady] = useState(false);

  useEffect(() => {
    let cancelled = false;
    async function boot() {
      if (!getToken()) {
        setReady(true);
        return;
      }
      try {
        const me = await usersApi.me();
        if (!cancelled) setUser(me);
      } catch {
        setToken("");
        if (!cancelled) setUser(null);
      } finally {
        if (!cancelled) setReady(true);
      }
    }
    boot();
    return () => {
      cancelled = true;
    };
  }, []);

  const value = useMemo(
    () => ({
      user,
      ready,
      async login(email, password) {
        const session = await usersApi.login({ email, password });
        setToken(session.token);
        const me = await usersApi.me();
        setUser(me);
        return me;
      },
      async register(payload) {
        await usersApi.register(payload);
        const session = await usersApi.login({ email: payload.email, password: payload.password });
        setToken(session.token);
        const me = await usersApi.me();
        setUser(me);
        return me;
      },
      async logout() {
        try {
          await usersApi.logout();
        } catch {
          // token is discarded locally even if the API call fails
        }
        setToken("");
        setUser(null);
      },
      async refresh() {
        const me = await usersApi.me();
        setUser(me);
        return me;
      },
      setUser,
    }),
    [user, ready]
  );

  return <AuthContext.Provider value={value}>{children}</AuthContext.Provider>;
}

export function useAuth() {
  return useContext(AuthContext);
}
