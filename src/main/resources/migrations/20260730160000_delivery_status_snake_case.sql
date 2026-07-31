-- migrate:up
UPDATE notification_events
SET delivery_status = lower(delivery_status)
WHERE delivery_status <> lower(delivery_status);

ALTER TABLE notification_events
ALTER COLUMN delivery_status SET DEFAULT 'pending';

-- migrate:down
ALTER TABLE notification_events
ALTER COLUMN delivery_status SET DEFAULT 'Pending';

UPDATE notification_events
SET delivery_status = initcap(delivery_status)
WHERE delivery_status <> initcap(delivery_status);
