export function Status({ error, notice }) {
  if (!error && !notice) return null;
  return <p className={error ? "error" : "hint"}>{error || notice}</p>;
}

export function Empty({ children }) {
  return <p className="empty">{children}</p>;
}

export function RoleChips({ roles = [] }) {
  return (
    <div className="roles">
      {roles.map((role) => (
        <span className="chip" key={role}>
          {role}
        </span>
      ))}
    </div>
  );
}

export function formatDate(value) {
  if (!value) return "";
  return new Date(value).toLocaleString("ru-RU");
}
