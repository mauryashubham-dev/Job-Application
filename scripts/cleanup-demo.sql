-- TalynqQ demo 71F2. Choose a disposable test database with the portal schema first.
-- Optional. Back up first. Stop writes and run only in the intended test database.
-- Skip companies with linked accounts, submissions or bookmarks.
START TRANSACTION;
DELETE s FROM job_skills s JOIN job j ON s.job_id=j.id JOIN company c ON j.company=c.id
WHERE j.description LIKE '[TQ-DEMO-71F2] %' AND j.title LIKE '[Demo] %' AND c.company_description LIKE '[TQ-DEMO-71F2] %' AND c.company_name LIKE '[Demo] %' AND c.owner_id IS NULL
 AND NOT EXISTS (SELECT 1 FROM users u WHERE u.company_id=c.id)
 AND NOT EXISTS (SELECT 1 FROM submission a WHERE a.company_id=c.id)
 AND NOT EXISTS (SELECT 1 FROM job x JOIN saved_jobs b ON b.job_id=x.id WHERE x.company=c.id)
 AND NOT EXISTS (SELECT 1 FROM job x JOIN submission a ON a.job_id=x.id WHERE x.company=c.id);

DELETE r FROM review r JOIN company c ON r.company_id=c.id
WHERE r.description LIKE '[TQ-DEMO-71F2] %' AND r.title LIKE '[Demo] %' AND r.author_id IS NULL AND c.company_description LIKE '[TQ-DEMO-71F2] %' AND c.company_name LIKE '[Demo] %' AND c.owner_id IS NULL
 AND NOT EXISTS (SELECT 1 FROM users u WHERE u.company_id=c.id)
 AND NOT EXISTS (SELECT 1 FROM submission a WHERE a.company_id=c.id)
 AND NOT EXISTS (SELECT 1 FROM job x JOIN saved_jobs b ON b.job_id=x.id WHERE x.company=c.id)
 AND NOT EXISTS (SELECT 1 FROM job x JOIN submission a ON a.job_id=x.id WHERE x.company=c.id);

DELETE j FROM job j JOIN company c ON j.company=c.id
WHERE j.description LIKE '[TQ-DEMO-71F2] %' AND j.title LIKE '[Demo] %' AND c.company_description LIKE '[TQ-DEMO-71F2] %' AND c.company_name LIKE '[Demo] %' AND c.owner_id IS NULL
 AND NOT EXISTS (SELECT 1 FROM users u WHERE u.company_id=c.id)
 AND NOT EXISTS (SELECT 1 FROM submission a WHERE a.company_id=c.id)
 AND NOT EXISTS (SELECT 1 FROM job x JOIN saved_jobs b ON b.job_id=x.id WHERE x.company=c.id)
 AND NOT EXISTS (SELECT 1 FROM job x JOIN submission a ON a.job_id=x.id WHERE x.company=c.id);

DELETE c FROM company c WHERE c.company_description LIKE '[TQ-DEMO-71F2] %' AND c.company_name LIKE '[Demo] %' AND c.owner_id IS NULL
 AND NOT EXISTS (SELECT 1 FROM users u WHERE u.company_id=c.id)
 AND NOT EXISTS (SELECT 1 FROM submission a WHERE a.company_id=c.id)
 AND NOT EXISTS (SELECT 1 FROM job x JOIN saved_jobs b ON b.job_id=x.id WHERE x.company=c.id)
 AND NOT EXISTS (SELECT 1 FROM job x JOIN submission a ON a.job_id=x.id WHERE x.company=c.id)
 AND NOT EXISTS (SELECT 1 FROM job j WHERE j.company=c.id)
 AND NOT EXISTS (SELECT 1 FROM review r WHERE r.company_id=c.id);
COMMIT;
