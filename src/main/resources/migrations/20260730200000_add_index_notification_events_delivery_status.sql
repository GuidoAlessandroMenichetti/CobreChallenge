-- migrate:up
CREATE INDEX idx_notification_events_delivery_status ON notification_events (delivery_status);

-- migrate:down
DROP INDEX idx_notification_events_delivery_status;
