ALTER TABLE services
    ADD COLUMN category VARCHAR(60) NOT NULL DEFAULT 'Geral';

CREATE INDEX idx_services_prof_category ON services (professional_id, category);
