Ticket state: IN_PROGRESS

# Create a web app for the project

## What it does

Create a modern web app that let me use the functionality of the app in a more handy way than the Swagger UI.

## Requirements
- The web app must allow execution of all operations. Use the Swagger documentation to discover them.
- Creating objects and selecting them to perform operations is intuitive.
  - you have to be able to create a user.
  - After that, you have to be ablet to select a user from a list and
    - create a task for that selected user.
    - list the tasks of a selected user.
    - change a tasks state...
  - The list has the users created with the web app in that browser. The backend gets no operation to list users.
- Create 3 different options: three clickable mockups with made-up data. Only one of them is built.
- Don't use tools like npm or download dependencies from unknown projects. I mean, you can use Vue or Angular but I don't want lots of dependencies managed by npm that puts my computer in danger like what we had in the past with npm updates and hacked projects.

## Out of scope

- Listing in the web app users created elsewhere (Swagger UI, another browser).
- Login: the web app acts as the selected user.
- Using the web app in production.

## Examples

- With no user created yet in the browser, the web app asks to create one, and no task can be created.
- Creating `{name: "Ada", surname: "Lovelace"}` adds Ada to the list and selects her.
- Creating a user with an empty name shows the problem and keeps what was typed.
- With Ada selected, creating `{title: "Buy milk", description: "Get milk"}` shows the task with the state "Pending".
- A pending task offers "Start" and "Complete"; one in progress, "Complete"; a completed one, "Reopen".
- "Details" on a task shows its description, id, creation date and, if completed, completion date.
- The web app says on every page that it is a quick way to use the backend and not a production frontend.
- Creating a task with an empty title shows the problem and keeps what was typed.
- Selecting Grace shows only Grace's tasks.
- After reloading the page, the users and the selected one are still there.
- A remembered user that no longer exists shows an error, and can be removed from the list with "Forget".
