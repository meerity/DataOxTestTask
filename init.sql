CREATE TABLE vacancies (
                           id BIGSERIAL PRIMARY KEY,
                           external_id VARCHAR(255) UNIQUE NOT NULL,
                           title VARCHAR(255) NOT NULL,
                           company_name VARCHAR(255) NOT NULL,
                           location VARCHAR(255),
                           job_link VARCHAR(512) NOT NULL,
                           description TEXT,
                           is_active BOOLEAN DEFAULT TRUE,
                           created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
                           updated_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP
);

CREATE TABLE vacancy_tags (
                              vacancy_id BIGINT REFERENCES vacancies(id) ON DELETE CASCADE,
                              tag VARCHAR(100)
);