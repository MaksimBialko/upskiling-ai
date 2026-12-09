# Frontend

React + TypeScript single-page app built with Vite. A teacher picks a student, sees that student's behavior history, and submits a new behavior to get a recommendation from the backend.

The contract is in `.codemie/specification/06-response-frontend-specification.md`.

## Requirements

- Node.js LTS and npm.
- The backend must be running first, because every screen loads data from it. See `../backend/README.md`.

## Run

```
npm install
npm run dev
```

The app opens on `http://localhost:5173`. That is the origin the backend allows through CORS, so the dev server uses a fixed port and stops if it is taken.

## Configuration

| Variable | Default | Purpose |
|---|---|---|
| `VITE_API_BASE_URL` | `http://localhost:8081` | Backend base URL |

To change it, copy `.env.example` to `.env` and edit the value. Restart `npm run dev` afterwards. The frontend never holds the DIAL key. That stays in the backend.

## Other commands

```
npm run build     # type-check and build into dist/
npm run preview   # serve the built app
```

## Manual checks

- Pick a student and confirm only their history shows.
- Submit without notes, then with notes. The notes appear as a small tag on the new entry.
- Stop the backend and submit, or reload. An inline error with the message appears, and the typed text is kept.
