-- init.sql
CREATE TABLE IF NOT EXISTS call_history (
    id SERIAL PRIMARY KEY,
    timestamp TIMESTAMP NOT NULL,
    endpoint VARCHAR(255),
    parameters TEXT,
    response TEXT,
    error BOOLEAN
);
