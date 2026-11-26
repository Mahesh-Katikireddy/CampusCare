# CampusCare REST API

Local gateway: `http://localhost:8080/api`. JSON request/response bodies. Protected endpoints require `Authorization: Bearer <session-token>`. The token is returned by login/registration. Unauthenticated/expired sessions return 401; role/ownership violations return 403; invalid input or transitions 400; missing records 404; duplicates 409; upstream outages 503. Error responses have a `message` field.

## Accounts

| Method | Route | Access | Behavior |
| --- | --- | --- | --- |
| POST | /auth/register | Public | Create Student, Staff or Technician account; 201 |
| POST | /auth/login | Public | Return user, session token and expiry |
| GET | /auth/me | Signed in | Current account |
| POST | /auth/logout | Signed in | Revoke current token; 204 |

Registration:

```json
{"name":"Campus Student","email":"student@campus.edu","password":"ExamplePassword123!","role":"STUDENT"}
```

Allowed registration roles: STUDENT, STAFF, TECHNICIAN. For TECHNICIAN, supply `specialty`, one of Electrical, Plumbing, IT & Network, Civil, Housekeeping. Registration creates a linked technician profile automatically, initially available. Public registration cannot create ADMIN accounts.

Passwords must be 8–64 characters and at most 72 UTF-8 bytes. Name max 140; email max 160 and unique (normalized to lowercase). Passwords are stored as BCrypt hashes and never returned.

Login: `{"email":"student@campus.edu","password":"ExamplePassword123!"}`.

Response: `{"user":{"id":1,"name":"...","email":"...","role":"STUDENT","technicianId":null},"token":"...","expiresAt":"..."}`. Tokens expire after eight hours and are revoked by logout. Treat them as credentials.

## Tickets and ownership

| Method | Route | Access | Behavior |
| --- | --- | --- | --- |
| GET | /tickets | Signed in | Reporters see their own; technicians see their assigned; admin sees all |
| GET | /tickets/{id} | Owner, assigned technician or admin | Full details, repair history, verification fields |
| POST | /tickets | Student, Staff or admin | Create request using signed-in reporter identity |
| PATCH | /tickets/{id} | Assigned technician; limited admin assignment support | Start/resolve repair; never close |
| POST | /tickets/{id}/verify | Original reporter only | Approve and close, or reject and return to technician |

Create request:

```json
{
  "title":"Classroom light is not working",
  "description":"The light near the whiteboard does not turn on.",
  "location":"Block D, second floor, Room 302",
  "category":"Electrical",
  "importance":3,
  "severity":3,
  "affectedUsers":40
}
```

The reporter is derived from the session; a submitted reporterId cannot impersonate another user. Technicians cannot create service requests. Location is required (nonblank, max 240 characters). No registered asset is needed. Category must be a supported specialty; importance and severity are 1–5; affectedUsers 1–100000. Title max 140; description max 3000.

An optional `assetId` can link a registered asset. Its category and importance override submitted values. Priority, assignee, status, timestamps and history are server-derived. No matching available technician leaves the request OPEN; otherwise it starts ASSIGNED.

Start repair:

```json
{"status":"IN_PROGRESS","technicianId":1,"resolution":""}
```

Complete repair:

```json
{"status":"RESOLVED","technicianId":1,"resolution":"Replaced the LED tube and tested the switch."}
```

The technician ID must be the signed-in assigned technician. Reassignment by technicians is rejected. A repair note is required for RESOLVED. RESOLVED means awaiting reporter verification, not closed. Attempts to PATCH status CLOSED are rejected even for administrators. A technician cannot edit a resolved repair while it awaits verification.

Reporter approves:

```json
{"approved":true,"note":"Checked the location. The light works now."}
```

Reporter rejects:

```json
{"approved":false,"note":"The light is still flickering. Please check the switch."}
```

Verification requires RESOLVED status. Only the original reporter can perform it. Approval records CLOSED, verifiedAt and verifiedBy. Rejection requires a note, returns the request to IN_PROGRESS and clears resolvedAt. CLOSED is terminal.

History entries are `{"at":"...","message":"..."}` and include the actor’s name for repair and verification actions. Old records may have no verifiedAt; the UI labels those closed requests as legacy records.

## Directory and reports

| Method | Route | Access |
| --- | --- | --- |
| GET | /users | Current user only; admin all |
| GET | /users/{id} | Current user or admin |
| POST | /users | Admin legacy directory creation; use /auth/register for sign-in accounts |
| GET | /assets, /assets/{id} | Signed in |
| POST | /assets | Admin |
| GET | /technicians | Technician sees their own profile; reporters empty; admin all |
| GET | /technicians/{id} | Own technician profile or admin |
| POST | /technicians | Admin; ordinary technician signup uses /auth/register |
| PATCH | /technicians/{id} | Own technician availability or admin |
| GET | /reports | Admin only |
| GET | /actuator/health | Direct service health; not gateway-routed |

Availability body: `{"available":false}`. Off duty prevents new matching assignments but does not reassign existing work. Directory creation schemas retain their fields documented in the Java entities: assets have name/building/location/category/importance; technicians have name/email/specialty/available.

Report fields: generatedAt, total, active, resolved, resolutionRate, unassigned, affectedUsersEstimate, averageResolutionHours, byCategory, byStatus, byPriority. RESOLVED and CLOSED count as completed repairs in these service aggregates; reporter-verified closure is separately represented by status CLOSED. User dashboards show their scoped Awaiting verification and Verified & closed counts.

Java services use X-Service-Key for internal reads. It is never a browser credential; the gateway strips client-supplied values. Do not expose internal service ports or include this key in frontend environment variables.
