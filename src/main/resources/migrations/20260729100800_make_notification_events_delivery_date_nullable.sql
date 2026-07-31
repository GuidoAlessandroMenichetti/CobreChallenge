-- migrate:up
ALTER TABLE notification_events ALTER COLUMN delivery_date DROP NOT NULL;

-- migrate:down
ALTER TABLE notification_events ALTER COLUMN delivery_date SET NOT NULL;
