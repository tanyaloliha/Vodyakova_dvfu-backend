CREATE TABLE clients (
    id VARCHAR(255) PRIMARY KEY,
    name VARCHAR(255) NOT NULL,
    subscription_type VARCHAR(50) NOT NULL
);

CREATE TABLE workouts (
    id VARCHAR(255) PRIMARY KEY,
    name VARCHAR(255) NOT NULL,
    type VARCHAR(100) NOT NULL,
    max_capacity INT NOT NULL CHECK (max_capacity > 0),
    current_enrolled INT NOT NULL DEFAULT 0 CHECK (current_enrolled >= 0),
    date DATE NOT NULL
);

CREATE TABLE enrollments (
    client_id VARCHAR(255) NOT NULL REFERENCES clients(id),
    workout_id VARCHAR(255) NOT NULL REFERENCES workouts(id),
    PRIMARY KEY (client_id, workout_id)
);
