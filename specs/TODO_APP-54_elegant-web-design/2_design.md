# Web app visual design

## Approach

Keep the existing page structure and behavior. Refine `src/main/resources/static/app.css` with a small set of CSS custom properties for warm page and panel colors, text, borders, accent, status and focus. Apply them consistently to the sidebar, main task surface, forms, buttons, table rows, task details and feedback messages.

Use a restrained editorial feel: a warm off-white canvas, white or lightly tinted surfaces, muted ink, fine borders, a deep green accent and modest corner rounding. Improve heading scale, whitespace and control sizing without adding assets or dependencies. Keep the existing responsive table treatment and touch-target rules, adapting their styling as needed.

No HTML changes are expected. A small JavaScript class hook identifies task states for styling and does not change behavior or CSP.

## Validation

Review the page at desktop and narrow viewport widths in a browser. Check selected users, forms, task states, details, errors and keyboard focus visually. Do not modify existing tests.
