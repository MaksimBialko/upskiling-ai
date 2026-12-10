Integrate & Run End-to-End Locally  
---
## Goal: Validate backend + frontend together against the combined specs (.codemie/specification/04-response-backend-specification.md + .codemie/specification/06-response-frontend-specification.md), as one coherent product.

### Manual smoke test checklist:

1. Start backend: cd backend && ``./gradlew bootRun` → confirm H2 seeded, no startup errors  
2. Start frontend: `cd frontend && npm run dev` → open browser at Vite's local URL  
3. Student dropdown shows all seeded demo students (e.g., Leo age 8, + others)  
4. Selecting Leo shows his seeded sample log(s), if any  
5. Enter a new behavior (e.g., "Crying over math homework") + note ("Math test tomorrow") → submit  
6. Confirm a real Claude recommendation appears within a reasonable time, and loading state was visible during the wait  
7. Refresh the page → confirm the new entry persisted (reload history from backend, not just local state)  
8. Switch to a second student → confirm their history is isolated (no bleed-through from Leo's data)  
9. Restart backend → confirm demo students reseed and app still works end-to-end  
10. Deliberately submit with an empty behaviorRequest → confirm validation error surfaces cleanly, not a raw stack trace  

### Definition of Done:

[ ] All checklist items pass in one continuous run.  
[ ] Any gap found is traced back to either .codemie/specification/04-response-backend-specification.md or .codemie/specification/06-response-frontend-specification.md — fix the spec first if the gap is a missing requirement, then fix the code.  
[ ] Short note recorded (e.g., in root README.md "Status" section) confirming E2E works locally as of this date.