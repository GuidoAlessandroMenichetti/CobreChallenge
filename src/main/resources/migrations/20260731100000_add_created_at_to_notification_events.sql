-- migrate:up
ALTER TABLE notification_events ADD COLUMN created_at timestamptz NOT NULL DEFAULT now();

-- migrate:down
ALTER TABLE notification_events DROP COLUMN created_at;
