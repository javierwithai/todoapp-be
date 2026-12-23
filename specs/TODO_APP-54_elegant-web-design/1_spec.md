Ticket state: FINISHED

# Soften the web app's visual design

## What it does

Refines the existing web app's visual presentation so it feels calm, polished and elegant while keeping the current user and task workflows intact.

## Requirements
- Replace the stark default appearance with a cohesive, restrained visual style: warm neutral surfaces, subtle borders, comfortable spacing and a clear accent color.
- Improve typography hierarchy and the visual grouping of the user sidebar, task area, forms, task states and actions.
- Keep text readable and controls clear, including visible keyboard focus and disabled/selected states where applicable.
- Preserve the existing responsive layout and usability on narrow screens and touch devices.
- Preserve the current page content, behavior, accessibility semantics and Content Security Policy.
- Keep the Create user label on one line; enlarge task state labels and markers, with In progress shown in blue.
- Make the task panel arrive with a gentle transition when users switch, and keep Details and Hide details the same width.
- Use only the existing HTML, CSS and JavaScript; do not add frameworks, third-party assets or build tooling.

## Out of scope
- Changing user or task behavior, API calls, page content, or adding features.
- Production frontend work.

## Examples
- With a remembered user selected, the sidebar and task area read as distinct, softly surfaced regions, and the selected user is easy to identify.
- A pending task and a completed task are distinguishable at a glance while their labels remain readable.
- On a narrow viewport, forms and task actions remain usable without horizontal page overflow.
