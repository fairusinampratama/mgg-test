# AI Guidance For This Repo

This project is a technical test for a customer appeal auto-close workflow.

Rules for future AI/code assistant work:

- Keep the two databases separate. `internet_db` is for raw customer submissions. `intranet_db` is for staff workflow.
- Do not make staff read directly from `internet_db`.
- `POST /appeals` must write only to `internet_db`.
- Sync must be idempotent. Use the customer appeal id as the staff workflow id and skip rows that already exist.
- Officer response must set status to `AWAITING_CUSTOMER` and stamp `respondedAt`.
- Auto-close must only close `AWAITING_CUSTOMER` appeals where `respondedAt` is older than 7 days.
- Closed appeals must record `closedAt` and `closeReason`.
- Keep docs understandable for both non-technical officers and engineers.
