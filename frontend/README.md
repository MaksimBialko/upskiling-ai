# Frontend

React + TypeScript single-page app built with Vite. A teacher picks a student, sees that student's behavior history, and submits a new behavior to get a recommendation from the backend.

The contract is in `.codemie/specification/06-response-frontend-specification.md`.

## Requirements

- Node.js LTS and npm.
- The backend running first, on `http://localhost:8081`. Every screen loads data from it. Backend setup, including `DIAL_API_KEY` and the optional `DIAL_MODEL`, is in `../backend/README.md`. The frontend itself needs no key.

## Run

```
npm install
npm run dev
```

Open `http://localhost:5173`. That is the origin the backend allows through CORS, so the dev server uses a fixed port and stops if it is taken.

## Configuration

| Variable | Default | Purpose |
|---|---|---|
| `VITE_API_BASE_URL` | `http://localhost:8081` | Backend base URL |

To change it, copy `.env.example` to `.env` and edit the value. Restart `npm run dev` afterwards.

## Other commands

```
npm run build     # type-check and build into dist/
npm run preview   # serve the built app
```

## Behavior to know

- A recommendation takes a few seconds. The button shows "Thinking…" and the form is locked until the reply arrives.
- Requests give up after 90 seconds with "The request timed out. Please try again."
- On any error the typed text is kept, so you can resubmit.

## Troubleshooting

| Message or symptom | Likely cause |
|---|---|
| "Cannot reach the server. Check that the backend is running." | Backend is not started, is on another port, or `VITE_API_BASE_URL` is wrong |
| "Recommendation service is unavailable" | The backend could not get a reply from Claude. Check the VPN and `DIAL_API_KEY`, and see the backend log. |
| Browser console shows a CORS error | The app is not served from `http://localhost:5173` |
| `Port 5173 is already in use` | Another dev server is running. Stop it, because the backend only allows this origin. |

## Manual checks

- Pick a student and confirm only their history shows.
- Submit without notes, then with notes. The notes appear as a small tag on the new entry.
- Stop the backend and submit. An inline error appears and the typed text is kept.
