# Technical Overview

## Architecture

The backend is a Spring Boot REST API with two separate H2 in-memory databases:

- `internet_db`: public-facing customer submissions.
- `intranet_db`: staff workflow state.

The React frontend is a staff-only intranet page that reads from the backend staff endpoints.

## Databases

`internet_db` stores `CustomerAppeal`:

- `id`
- `customerName`
- `subject`
- `message`
- `submittedAt`

`intranet_db` stores `StaffAppeal`:

- `id`, linked to the customer appeal id
- `customerName`
- `subject`
- `message`
- `submittedAt`
- `status`: `OPEN`, `AWAITING_CUSTOMER`, `CLOSED`
- `officerResponse`
- `respondedAt`
- `closedAt`
- `closeReason`
- `lastUpdatedAt`

## Endpoints

- `POST /appeals`: creates a customer appeal in `internet_db` only.
- `GET /staff/appeals`: lists appeals from `intranet_db`.
- `GET /staff/appeals/{id}`: returns one staff appeal.
- `POST /staff/appeals/{id}/response`: stores an officer response, sets status to `AWAITING_CUSTOMER`, and stamps `respondedAt`.
- `POST /admin/sync`: manually triggers sync for demo/testing.
- `POST /admin/auto-close`: manually triggers auto-close for demo/testing.

## Jobs

Sync job:

- Runs every 5 minutes.
- Reads all customer appeals from `internet_db`.
- Copies appeals that do not already exist in `intranet_db`.
- Creates staff rows with status `OPEN`.
- Uses the customer appeal id as the staff appeal id, so running twice does not duplicate rows.

Auto-close job:

- Runs every 1 minute for demo. In production this would normally be daily.
- Reads `intranet_db`.
- Finds `AWAITING_CUSTOMER` appeals where `respondedAt` is older than 7 days.
- Sets status to `CLOSED`.
- Stamps `closedAt`.
- Sets `closeReason` to `auto-closed: no customer reply`.

## Status Flow

```mermaid
flowchart LR
    A["Customer appeal synced"] --> B["OPEN"]
    B --> C["AWAITING_CUSTOMER"]
    C --> D["CLOSED"]
```
