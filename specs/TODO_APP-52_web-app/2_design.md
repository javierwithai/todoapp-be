# Web app: design

## Mockups

In `mockups/`, each a single file that can be opened directly:

- A, `a-sidebar.html`: the users on the side, the selected user's tasks in a table. **Built** (the developer's choice).
- B, `b-board.html`: a user picker on top and a board with one column per state. Built first, at random, then replaced.
- C, `c-steps.html`: one screen at a time: users, then their tasks, then one task.

The mockups use the browser's own popups to ask for data. The built web app does not.

## Technology

Plain HTML, CSS and JavaScript modules in `src/main/resources/static`, with no framework, no third-party code and no
build step. The app serves them at its context path, so the web app and the API share an origin (no CORS).

## Page

- The remembered users on the side, with a form to create one.
- The selected user's tasks in a table: title and a short preview of the description, state, and one button for each
  state change the backend allows, plus "Details", which opens the full description, id and dates under the task.
- A form above the table to create a task, with a title and a description.
- "Forget user" asks on the page, not with a popup.
- A banner on top: this is just a quick way to use the backend app, not a production frontend.

## Files

- `index.html`, `app.css`: the page, with a Content Security Policy that only allows the app's own files.
- `js/api.js`: the calls to the backend.
- `js/users.js`: the remembered users, in the browser's local storage.
- `js/app.js`: the page's behaviour. Texts are written with `textContent`, never as HTML.

## Operations

No new endpoint, model or error. The selected user's id goes in the path and in `Requesting-User-Id`.

| In the web app | Endpoint |
|---|---|
| New user | `POST /v1/users` |
| New task | `POST /v1/users/{userId}/tasks` |
| The table | `GET /v1/users/{userId}/tasks` |
| Details | `GET /v1/users/{userId}/tasks/{taskId}` |
| Start, Complete, Reopen | `PATCH /v1/users/{userId}/tasks/{taskId}` |

## Production

`spring.web.resources.add-mappings=false` in the `prod` profile: nothing static is served there.

## Tests

- `WebAppTest`: the files are served. `WebAppInProductionTest`: they are not in production.
- The JavaScript has no automated tests: the developer decided against browser tests (they would need a browser and
  extra test dependencies). It was checked by hand in a real browser.
