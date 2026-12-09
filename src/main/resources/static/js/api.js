// The backend's operations (see Swagger UI). Paths are relative, so they work under any context path.
// There is no login: like the gateway would, the app says who is asking in the Requesting-User-Id header.

export class ApiError extends Error {
  constructor(message, code) {
    super(message);
    this.code = code;
  }
}

export function registerUser(name, surname) {
  return call('v1/users', {method: 'POST', body: {name, surname}});
}

export function createTask(userId, title, description) {
  return call(tasksOf(userId), {method: 'POST', userId, body: {title, description}});
}

export function listTasks(userId) {
  return call(tasksOf(userId), {userId});
}

export function retrieveTask(userId, taskId) {
  return call(`${tasksOf(userId)}/${taskId}`, {userId});
}

export function changeTaskState(userId, taskId, state) {
  return call(`${tasksOf(userId)}/${taskId}`, {method: 'PATCH', userId, body: {state}});
}

function tasksOf(userId) {
  return `v1/users/${userId}/tasks`;
}

async function call(path, {method = 'GET', userId, body} = {}) {
  const headers = {};
  if (userId !== undefined) {
    headers['Requesting-User-Id'] = String(userId);
  }
  if (body !== undefined) {
    headers['Content-Type'] = 'application/json';
  }

  let response;
  try {
    response = await fetch(path, {method, headers, body: JSON.stringify(body)});
  } catch {
    throw new ApiError('Could not reach the server.');
  }
  if (response.ok) {
    return response.json();
  }
  throw await errorOf(response);
}

// Errors come as Problem Details; a validation failure also lists every problem in "errors".
async function errorOf(response) {
  const problem = await response.json().catch(() => ({}));
  const lines = problem.errors?.map(error => `${error.field}: ${error.message}`)
      ?? [problem.detail ?? `The server answered ${response.status}.`];
  if (problem.requestId) {
    lines.push(`Request id: ${problem.requestId}`);
  }
  return new ApiError(lines.join('\n'), problem.code);
}
