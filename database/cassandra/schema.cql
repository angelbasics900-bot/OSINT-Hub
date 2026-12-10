CREATE KEYSPACE IF NOT EXISTS osint_hub
WITH replication = {
    'class': 'SimpleStrategy',
    'replication_factor': 1
};

USE osint_hub;

CREATE TABLE IF NOT EXISTS research_events (
    investigation_id UUID,
    event_time TIMESTAMP,
    event_type TEXT,
    event_data TEXT,
    PRIMARY KEY (investigation_id, event_time)
) WITH CLUSTERING ORDER BY (event_time DESC);
