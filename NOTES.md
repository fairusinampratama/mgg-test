# Notes

## Ambiguity

- The brief says staff do not see a new public appeal until the sync job picks it up. I seeded one public appeal that is intentionally missing from the staff workflow so this can be demonstrated with `POST /admin/sync`.
- The brief only requires scheduled jobs, but I added manual admin trigger endpoints so reviewers can test sync and auto-close without waiting.
- The auto-close job would normally run daily. For this demo it runs every 1 minute and still uses a 7-day cutoff.

## Cron Testing

To test auto-close safely:

- Create or seed `AWAITING_CUSTOMER` appeals with `respondedAt` older than 7 days.
- Create another `AWAITING_CUSTOMER` appeal with `respondedAt` newer than 7 days.
- Create `OPEN` and already `CLOSED` appeals.
- Run `POST /admin/auto-close`.
- Confirm only the old `AWAITING_CUSTOMER` appeal becomes `CLOSED`.
- Confirm the recent awaiting appeal, open appeals, and already closed appeals are unchanged.
- The backend also includes a focused unit test for the service method that closes stale awaiting appeals.

To test sync idempotency:

- Submit a public appeal with `POST /appeals`.
- Confirm it is not visible in `GET /staff/appeals`.
- Run `POST /admin/sync`.
- Confirm it appears once.
- Run `POST /admin/sync` again.
- Confirm it still appears once.
- The backend also includes a focused unit test that verifies already-synced public appeals are skipped.

## AI Usage

AI helped most with turning the brief into a checklist, deciding the smallest useful API surface, and keeping the two-database requirement visible while building quickly. I kept the reusable guidance in `AGENTS.md` so future Codex or other AI runs can follow the same boundaries.

AI got in the way where it tried to jump too quickly to frontend work. I corrected that by prioritising backend workflow and scheduled jobs first.

## AI Conversation Snippet

User:

> apparently, i have a technical test, lets understand it first

AI:

> The test is asking for a small full-stack workflow app. The key risk is not CSS; it is proving two separate H2 databases, an idempotent sync job, staff response status changes, and a 7-day auto-close job. Start with the Spring Boot backend, then add the React staff page and docs.
