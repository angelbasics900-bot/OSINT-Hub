CREATE TABLE IF NOT EXISTS users (
    id UUID PRIMARY KEY,
    username VARCHAR(100) UNIQUE NOT NULL,
    email VARCHAR(255) UNIQUE,
    password_hash TEXT NOT NULL,
    created_at TIMESTAMPTZ DEFAULT NOW()
);

CREATE TABLE IF NOT EXISTS investigations (
    id UUID PRIMARY KEY,
    user_id UUID REFERENCES users(id),
    module VARCHAR(40) NOT NULL,
    target TEXT NOT NULL,
    status VARCHAR(30) DEFAULT 'pending',
    created_at TIMESTAMPTZ DEFAULT NOW()
);

CREATE TABLE IF NOT EXISTS reports (
    id UUID PRIMARY KEY,
    investigation_id UUID REFERENCES investigations(id),
    format VARCHAR(10) NOT NULL,
    report_data JSONB,
    created_at TIMESTAMPTZ DEFAULT NOW()
);
