// The page: the remembered users on the side and the selected user's tasks in a table. Texts from the server are only
// ever written with textContent, never as HTML, because a task's title and description can contain anything.
import * as api from './api.js';
import * as users from './users.js';

// The state changes the backend allows, as the buttons of each row.
const ACTIONS = {
  PENDING: [['Start', 'IN_PROGRESS'], ['Complete', 'COMPLETED']],
  IN_PROGRESS: [['Complete', 'COMPLETED']],
  COMPLETED: [['Reopen', 'IN_PROGRESS']],
};

const STATE_NAMES = {PENDING: 'Pending', IN_PROGRESS: 'In progress', COMPLETED: 'Completed'};

const message = document.querySelector('#message');
const tasksPanel = document.querySelector('#tasks-panel');
const taskForm = document.querySelector('#task-form');
const userForm = document.querySelector('#user-form');

// Only the latest load may draw: an older answer could belong to the user selected before.
let latestLoad = 0;

function element(tag, text = '', className = '') {
  return Object.assign(document.createElement(tag), {textContent: text, className});
}

function button(text, onClick) {
  const created = element('button', text);
  created.type = 'button';
  created.addEventListener('click', onClick);
  return created;
}

function showMessage(text) {
  message.textContent = text;
  message.hidden = !text;
}

function showUsers() {
  const selected = users.selectedUser();
  document.querySelector('#users').replaceChildren(...users.rememberedUsers().map(user => {
    const entry = button(`${user.name} ${user.surname}`, () => select(user));
    entry.title = `User #${user.id}`;
    entry.setAttribute('aria-current', String(user.id === selected?.id));
    return entry;
  }));
  document.querySelector('#no-users').hidden = Boolean(selected);
}

function select(user) {
  users.selectUser(user.id);
  showMessage('');
  closeForms();
  showUsers();
  showAnotherUser();
}

// Another user's tasks must not stay on the page while theirs load. Reloading the same user keeps what is there, so
// the page does not blink after every action.
function showAnotherUser() {
  tasksPanel.hidden = true;
  loadTasks();
}

async function loadTasks() {
  const load = ++latestLoad;
  const user = users.selectedUser();
  if (!user) {
    tasksPanel.hidden = true;
    return;
  }
  document.querySelector('#tasks-title').textContent = `Tasks of ${user.name} ${user.surname}`;
  try {
    const tasks = await api.listTasks(user.id);
    if (load === latestLoad) {
      showTasks(tasks);
    }
  } catch (error) {
    if (load === latestLoad) {
      showMessage(error.code === 'USER_NOT_FOUND'
          ? `${error.message}\nUse “Forget user” to remove this user from the list.`
          : error.message);
      // Forgetting is the way out of a missing user, so it stays available.
      tasksPanel.hidden = false;
      document.querySelector('#tasks-table').hidden = true;
      document.querySelector('#no-tasks').hidden = true;
    }
  }
}

function showTasks(tasks) {
  document.querySelector('#tasks').replaceChildren(...tasks.flatMap(rowsOf));
  document.querySelector('#tasks-table').hidden = tasks.length === 0;
  document.querySelector('#no-tasks').hidden = tasks.length > 0;
  tasksPanel.hidden = false;
}

function rowsOf(task) {
  const details = element('tr', '', 'details');
  details.hidden = true;

  const toggle = button('Details', () => toggleDetails(toggle, details, task));
  const actions = element('td', '', 'actions');
  actions.append(
      ...ACTIONS[task.state].map(([label, state]) => button(label, event => changeState(event.target, task, state))),
      toggle);

  const summary = element('tr');
  summary.dataset.taskId = task.id;
  const title = element('td');
  title.append(element('strong', task.title), element('p', task.description, 'text preview'));
  summary.append(title, element('td', STATE_NAMES[task.state], `state ${task.state.toLowerCase()}`), actions);
  return [summary, details];
}

async function changeState(clicked, task, state) {
  clicked.disabled = true;
  showMessage('');
  try {
    await api.changeTaskState(task.userId, task.id, state);
  } catch (error) {
    showMessage(error.message);
  }
  // Also after a refusal: the task may have changed somewhere else.
  await loadTasks();
}

async function toggleDetails(toggle, row, task) {
  if (!row.hidden) {
    row.hidden = true;
    toggle.textContent = 'Details';
    return;
  }
  showMessage('');
  try {
    const current = await api.retrieveTask(task.userId, task.id);
    const data = [['Description', current.description], ['Id', current.id],
      ['Created', localTime(current.creationDate)]];
    if (current.completionDate) {
      data.push(['Completed', localTime(current.completionDate)]);
    }
    const list = element('dl');
    list.append(...data.flatMap(([term, value]) => [element('dt', term), element('dd', value, 'text')]));
    const cell = element('td');
    cell.colSpan = 3;
    cell.append(list);
    row.replaceChildren(cell);
    row.hidden = false;
    toggle.textContent = 'Hide details';
  } catch (error) {
    showMessage(error.message);
  }
}

function localTime(instant) {
  return new Date(instant).toLocaleString();
}

function openForm(form) {
  closeForms();
  form.reset();
  form.querySelector('.problem').hidden = true;
  form.hidden = false;
  form.querySelector('input').focus();
}

function closeForms() {
  for (const form of [userForm, taskForm]) {
    form.hidden = true;
  }
}

// The form stays open on a refusal, so nothing typed is lost.
function onSubmit(form, send) {
  form.addEventListener('submit', async event => {
    event.preventDefault();
    const submit = form.querySelector('[type=submit]');
    const problem = form.querySelector('.problem');
    submit.disabled = true;
    problem.hidden = true;
    try {
      await send(Object.fromEntries(new FormData(form)));
      form.hidden = true;
      showMessage('');
      showUsers();
      await loadTasks();
    } catch (error) {
      problem.textContent = error.message;
      problem.hidden = false;
    } finally {
      submit.disabled = false;
    }
  });
}

onSubmit(userForm, async ({name, surname}) => {
  users.rememberUser(await api.registerUser(name, surname));
  // The new user is the selected one now.
  tasksPanel.hidden = true;
});
onSubmit(taskForm, ({title, description}) => api.createTask(users.selectedUser().id, title, description));

document.querySelector('#new-user').addEventListener('click', () => openForm(userForm));
document.querySelector('#new-task').addEventListener('click', () => openForm(taskForm));
for (const cancel of document.querySelectorAll('[data-cancel]')) {
  cancel.addEventListener('click', () => closeForms());
}

document.querySelector('#refresh').addEventListener('click', () => {
  showMessage('');
  loadTasks();
});

// Asked on the page, not with the browser's own popup.
const forgetButton = document.querySelector('#forget-user');
const forgetConfirm = document.querySelector('#forget-confirm');
function askToForget(asking) {
  forgetButton.hidden = asking;
  forgetConfirm.hidden = !asking;
}
forgetButton.addEventListener('click', () => askToForget(true));
document.querySelector('#forget-no').addEventListener('click', () => askToForget(false));
document.querySelector('#forget-yes').addEventListener('click', () => {
  users.forgetUser(users.selectedUser().id);
  askToForget(false);
  showMessage('');
  closeForms();
  showUsers();
  showAnotherUser();
});

showUsers();
loadTasks();
