export function hasRole(user, ...roles) {
  return roles.some((role) => user?.roles?.includes(role));
}

export function canFeed(user) {
  return hasRole(user, "subscriber", "producer", "administrator");
}

export function canPost(user) {
  return hasRole(user, "producer", "administrator");
}

export function canSubscribe(user) {
  return hasRole(user, "subscriber", "producer", "administrator");
}

export function isAdmin(user) {
  return hasRole(user, "administrator");
}

export function isProducer(user) {
  return hasRole(user, "producer");
}
