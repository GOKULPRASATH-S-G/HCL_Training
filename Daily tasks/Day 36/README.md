# Day 36 – Sprint 3 Review: Swagger Demo

## Task type
Checkpoint / Sprint review

## Objective
Demonstrate your backend service through Swagger UI, answer two questions, reflect on the sprint, and prepare the backlog for Sprint 4.

## Task requirements
1. Demonstrate your service using Swagger UI (5 minutes).
2. Answer two questions about your service/API.
3. Conduct a retrospective:
   - What went well?
   - What should be improved?
4. Update the backlog and plan Sprint 4.

## Suggested 5-minute demo flow
1. **Introduction (30 seconds):** State the service name and its purpose.
2. **API overview (45 seconds):** Show the Swagger UI and explain the available controllers/endpoints.
3. **Live API demo (2 minutes):** Execute representative GET and POST requests, and show the responses and status codes. If applicable, demonstrate PUT/PATCH/DELETE too.
4. **Validation/error demo (1 minute):** Send an invalid request and explain the validation or error response.
5. **Wrap-up (45 seconds):** Summarize what is working and mention any known limitations.

Use your actual endpoints and test data. Do not expose real passwords, API keys, JWTs, or personal data in screenshots or during the demo.

## Before the demo
- [ ] Backend starts successfully.
- [ ] Swagger UI opens.
- [ ] OpenAPI endpoint documentation loads.
- [ ] All required endpoints are visible.
- [ ] Test data is ready.
- [ ] Successful requests return expected status codes and response bodies.
- [ ] Invalid input produces an appropriate error response.
- [ ] Authentication/authorization is demonstrated if used.
- [ ] No secrets or real personal information are visible.

## Two-question preparation
Prepare to answer two questions such as:
1. How does Swagger UI communicate with your Spring Boot backend?
2. What is the difference between OpenAPI and Swagger UI?

Other possible questions:
- How does Springdoc generate API documentation?
- How do you test a POST endpoint with a request body?
- How do you demonstrate a validation failure?
- How do you test a protected endpoint in Swagger UI?

## Retrospective notes
Fill in `docs/retrospective-template.md` after the demo.

## Sprint 4 planning
Fill in `docs/sprint-4-backlog-template.md` with the next tasks, priority, owner, and acceptance criteria.

## Deliverables
- Swagger demo evidence (screenshots or instructor demo confirmation)
- Completed retrospective notes
- Updated backlog / Sprint 4 plan

## Git commit
`day-36: sprint-3-review`
