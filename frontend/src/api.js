const USERS = import.meta.env.VITE_USERS_URL || "http://localhost:8080/api/v1";
const TWITTER = import.meta.env.VITE_TWITTER_URL || "http://localhost:8081/api/v1";
const TOKEN_KEY = "ums.token";

export function getToken() {
  return localStorage.getItem(TOKEN_KEY) || "";
}

export function setToken(token) {
  if (token) localStorage.setItem(TOKEN_KEY, token);
  else localStorage.removeItem(TOKEN_KEY);
}

async function request(base, path, { method = "GET", body, auth = true } = {}) {
  const headers = { Accept: "application/json" };
  if (body !== undefined) headers["Content-Type"] = "application/json";
  const token = getToken();
  if (auth && token) headers.Authorization = `Bearer ${token}`;

  const response = await fetch(`${base}${path}`, {
    method,
    headers,
    body: body === undefined ? undefined : JSON.stringify(body),
  });
  const payload = await response.json().catch(() => ({
    code: response.status,
    message: "bad response",
  }));
  if (payload.code >= 400) {
    const error = new Error(payload.message || "request failed");
    error.code = payload.code;
    throw error;
  }
  return payload.data;
}

export const usersApi = {
  register: (body) => request(USERS, "/users", { method: "POST", body, auth: false }),
  login: (body) => request(USERS, "/login", { method: "POST", body, auth: false }),
  logout: () => request(USERS, "/logout", { method: "POST" }),
  me: () => request(USERS, "/me"),
  list: () => request(USERS, "/users"),
  get: (id) => request(USERS, `/users/${id}`),
  patch: (id, body) => request(USERS, `/users/${id}`, { method: "PATCH", body }),
  assignRole: (id, role) => request(USERS, `/users/${id}/roles`, { method: "POST", body: { role } }),
  removeRole: (id, role) => request(USERS, `/users/${id}/roles/${role}`, { method: "DELETE" }),
};

export const twitterApi = {
  feed: () => request(TWITTER, "/messages/feed?limit=50"),
  byAuthor: (authorId) => request(TWITTER, `/messages?authorId=${authorId}&limit=50`),
  create: (text) => request(TWITTER, "/messages", { method: "POST", body: { text } }),
  update: (id, text) => request(TWITTER, `/messages/${id}`, { method: "PUT", body: { text } }),
  remove: (id) => request(TWITTER, `/messages/${id}`, { method: "DELETE" }),
  subscribe: (authorId) => request(TWITTER, "/subscribers", { method: "POST", body: { authorId } }),
  unsubscribe: (authorId) => request(TWITTER, `/subscribers/${authorId}`, { method: "DELETE" }),
  mySubscriptions: () => request(TWITTER, "/subscribers/my"),
  subscribers: (authorId) => request(TWITTER, `/subscribers?authorId=${authorId}`),
};
