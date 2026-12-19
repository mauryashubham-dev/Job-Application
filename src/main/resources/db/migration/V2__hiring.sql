-- Manual, one-time upgrade from the original master schema. Back up before applying.
ALTER TABLE users ADD disabled BIT, ADD admin_approved BIT, ADD skills VARCHAR(255),
  ADD experience VARCHAR(255), ADD resume_key VARCHAR(255);
ALTER TABLE company ADD owner_id BIGINT, ADD UNIQUE KEY company_owner (owner_id);
ALTER TABLE job ADD closed BIT, ADD removed BIT;
ALTER TABLE review ADD author_id BIGINT, ADD UNIQUE KEY reviewer_company (author_id,company_id);

CREATE TABLE submission (
  id BIGINT PRIMARY KEY AUTO_INCREMENT, candidate_id BIGINT NOT NULL, job_id BIGINT NOT NULL,
  company_id BIGINT NOT NULL, company_name VARCHAR(255), title VARCHAR(255), name VARCHAR(255),
  email VARCHAR(255), skills VARCHAR(255), experience VARCHAR(255), resume_key VARCHAR(255),
  letter VARCHAR(2000), created_at DATETIME(6), version BIGINT,
  status ENUM('APPLIED','UNDER_REVIEW','SHORTLISTED','INTERVIEW','SELECTED','REJECTED'),
  UNIQUE KEY candidate_job (candidate_id,job_id), KEY employer_inbox (company_id,id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;

CREATE TABLE notice (
  id BIGINT PRIMARY KEY AUTO_INCREMENT, recipient BIGINT NOT NULL, message VARCHAR(600),
  created_at DATETIME(6), seen BIT NOT NULL, KEY inbox (recipient,id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;
