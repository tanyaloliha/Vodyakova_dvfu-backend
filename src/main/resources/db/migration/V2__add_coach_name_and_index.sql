ALTER TABLE workouts
    ADD COLUMN coach_name VARCHAR(255) NOT NULL DEFAULT 'Не назначен';

CREATE INDEX idx_workouts_date ON workouts(date);
