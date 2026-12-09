// The backend cannot list users, so the app remembers, in this browser, the ones it created
// (specs/TODO_APP-52_web-app).

const USERS = 'todo.users';
const SELECTED = 'todo.selectedUser';

export function rememberedUsers() {
  try {
    const users = JSON.parse(localStorage.getItem(USERS) ?? '[]');
    // The id goes into request paths, so anything that is not a number is dropped.
    return users.filter(user => Number.isSafeInteger(user?.id));
  } catch {
    return [];
  }
}

export function selectedUser() {
  const users = rememberedUsers();
  const selectedId = Number(localStorage.getItem(SELECTED));
  return users.find(user => user.id === selectedId) ?? users[0];
}

export function selectUser(id) {
  localStorage.setItem(SELECTED, String(id));
}

export function rememberUser({id, name, surname}) {
  // A new database gives out the same ids again: the new user replaces the old one.
  const others = rememberedUsers().filter(user => user.id !== id);
  save([...others, {id, name, surname}]);
  selectUser(id);
}

export function forgetUser(id) {
  save(rememberedUsers().filter(user => user.id !== id));
}

function save(users) {
  localStorage.setItem(USERS, JSON.stringify(users));
}
