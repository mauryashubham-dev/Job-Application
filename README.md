# TalynqQ hiring API

Spring Boot 3.2, Java 17 and MySQL. Pair this branch with the matching client-job-portal patch. Controllers use feature packages with service interfaces, impl classes, repositories and dto packages where needed.

## Run locally

1. Create a dedicated UTF-8 MySQL database and a restricted account with schema and data permissions for that database. Use a separate test database. MariaDB 11.4 also passed the local workflow checks with a Connector/J metadata warning.
2. Supply DB_URL (for example jdbc:mysql://localhost:3306/portal), DB_USERNAME and DB_PASSWORD through your environment. Set JWT_SECRET to a securely generated base64 string with at least 32 random bytes, shared by all instances. Without it, a fresh key is generated at startup and sessions expire on restart. Tokens last 12 hours. Rotate any previously committed credentials before deployment.
3. Set PORT if 8080 is occupied. Set PORTAL_RESUMES to a private persistent directory shared by API instances. The default is .portal-resumes in the working directory. Keep it outside web roots, limit access to the service account and back it up with the database.
4. Run the following from the repository root.

```sh
sh mvnw -Dspotless.skip=true package
java -jar target/Job-Application-0.0.1-SNAPSHOT.jar
```

GET /api/jobs returns 401 without a session. POST /api/auth/signup takes name, email, password (minimum eight characters, maximum 72 UTF-8 bytes) and role USER or COMPANY. POST /api/auth/login takes email and password. Send the returned token as a Bearer token on subsequent requests.

## Database rollout

For a new empty development database, Hibernate update creates tables automatically. For an existing original master schema, stop writes and take a verified backup of database and files. Review and apply [V2](src/main/resources/db/migration/V2__hiring.sql) once **before** starting the upgraded API. It is a manual script. Skip it for already upgraded schemas. DDL can commit implicitly. Set SPRING_JPA_HIBERNATE_DDL_AUTO=validate after provisioning. Roll back by restoring the backup and matching server and client versions together.

Old reviews keep a null author and can be moderated by an admin. Existing employer links were self-reported. Verify ownership before using Companies → View company → Assign owner. An account must have no current company or match that company. Resolve incorrect historic links in the database after verification. New company registrations are linked automatically.

### First administrator

Create a new personal account, verify its identity out of band, and have a trusted database operator promote that exact ID. Replace the placeholder and check that exactly one row changed. Sign in again.

```sql
UPDATE users SET role='ADMIN', admin_approved=1 WHERE id=<verified_id> AND role='USER';
```

Historical ADMIN rows also need explicit approval after review. Public signup cannot create an admin. Do not expose the database or a promotion endpoint.

## API map

All paths below are relative to /api. Lists for jobs, companies, reviews and saved jobs use a data envelope. Application, user and notification lists are arrays.

| Path | Actions |
| --- | --- |
| /me, /resume | GET/PUT profile. GET résumé, POST multipart field file, PDF up to 3 MiB |
| /companies, /companies/{id} | Directory, admin creation, owner/admin editing and deletion of empty unowned companies by admin |
| /companies/{id}/owner/{userId} | PUT verified legacy ownership as admin |
| /jobs, /jobs/{id} | Browse, create, edit including closed, archive via DELETE |
| /saved-jobs, /saved-jobs/ids, /saved-jobs/{id} | List, IDs, POST or DELETE a bookmark |
| /reviews, /companies/{id}/reviews, /companies/{id}/reviews/{reviewId} | List, create, edit own review and delete as author or admin |
| /jobs/{id}/applications | POST optional letter up to 2000 characters in JSON |
| /applications, /applications/{id}, /applications/{id}/resume | Scoped inbox, PUT status, download submitted PDF |
| /notifications, /notifications/{id} | GET own notices and PUT to mark read |
| /users, /users/{id}/disabled | Admin list and PUT a JSON boolean to change access |

Applications snapshot the profile and PDF key. Replacements retain earlier files. Implement a retention policy and malware scanning before accepting untrusted production uploads. The current check enforces size and PDF signature only. Notifications appear on navigation or refresh.

## Test

Run sh mvnw -Dspotless.skip=true test with database settings. For integration testing start a disposable API and database, install Python requests and reportlab, then run python scripts/workflow.py. PORTAL_API defaults to http://127.0.0.1:8080/api. The test creates accounts, jobs, reviews, files and decisions and leaves them in that disposable environment. Never point it at production.

## Optional demo data

Use a test database with the existing portal schema. Back up first. The app can accept real applications on open demo jobs, including résumé data, so keep the demo separate from public recruitment. No accounts are created. Demo companies have no employer owner and reviews have no author.

1. In TiDB SQL Editor select the intended branch and database. Run `SELECT DATABASE();` and `SHOW TABLES;` to check the target.
2. Run [seed-demo.sql](scripts/seed-demo.sql) in order in one session with no concurrent writes. Stop on error and run `ROLLBACK;` before retrying. The script skips existing matches on sequential reruns. Do not edit demo names or markers before rerunning.
3. Run [verify-demo.sql](scripts/verify-demo.sql). Expect 50 companies, 250 jobs (225 open), 750 skill links and 150 reviews. Refresh the app connected to that database and search for `[Demo]`.
4. For removal only, back up and run [cleanup-demo.sql](scripts/cleanup-demo.sql) in the same database with writes paused. It skips owned or account-linked companies and those with applications or saved jobs. It leaves unrelated records intact. Verify again and inspect any remaining demo rows.

These scripts run manually. Deploying the backend does not import them.
