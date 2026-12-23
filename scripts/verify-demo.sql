-- TalynqQ demo 71F2. Choose a disposable test database with the portal schema first.
-- Expected 50, 250, 225, 25, 750, 150 before demo edits.
SELECT DATABASE() AS selected_database,COUNT(*) AS companies,
 COALESCE(SUM((SELECT COUNT(*) FROM job j WHERE j.company=c.id AND j.description LIKE '[TQ-DEMO-71F2] %' AND j.title LIKE '[Demo] %')),0) AS jobs,
 COALESCE(SUM((SELECT COUNT(*) FROM job j WHERE j.company=c.id AND j.description LIKE '[TQ-DEMO-71F2] %' AND j.title LIKE '[Demo] %' AND j.closed=0)),0) AS open_jobs,
 COALESCE(SUM((SELECT COUNT(*) FROM job j WHERE j.company=c.id AND j.description LIKE '[TQ-DEMO-71F2] %' AND j.title LIKE '[Demo] %' AND j.closed=1)),0) AS closed_jobs,
 COALESCE(SUM((SELECT COUNT(*) FROM job j JOIN job_skills s ON s.job_id=j.id WHERE j.company=c.id AND j.description LIKE '[TQ-DEMO-71F2] %' AND j.title LIKE '[Demo] %')),0) AS skills,
 COALESCE(SUM((SELECT COUNT(*) FROM review r WHERE r.company_id=c.id AND r.description LIKE '[TQ-DEMO-71F2] %' AND r.title LIKE '[Demo] %' AND r.author_id IS NULL)),0) AS reviews
FROM company c WHERE c.company_description LIKE '[TQ-DEMO-71F2] %' AND c.company_name LIKE '[Demo] %' AND c.owner_id IS NULL;
