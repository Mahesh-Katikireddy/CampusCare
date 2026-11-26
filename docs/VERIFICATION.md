# Current verification

17 automated JavaScript tests cover priorities, permissions, reports, tour reset, and a SQLite-backed hosted API integration workflow. The hosted test registers separate roles, starts with two administrators, queues a ticket before technician registration, checks assignment, performs repair/rejection/re-repair/verification, checks logout and login persistence, and rejects demo credentials and unauthorized mutations.

The React frontend and bundled production Worker build successfully. Browser QA covers role chooser, typed request creation, switching to the assigned technician and submitting a repair, returning to the reporter, and tour reset. Hosted production checks are recorded in the task response.

The Java microservices remain included; the new administrator provisioner is source-reviewed. A Java/MySQL runtime check requires Maven/JDK and MySQL or Docker.
