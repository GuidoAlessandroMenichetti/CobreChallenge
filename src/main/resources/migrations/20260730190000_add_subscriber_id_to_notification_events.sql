-- migrate:up
ALTER TABLE notification_events ADD COLUMN subscriber_id uuid NOT NULL;
ALTER TABLE notification_events ADD CONSTRAINT fk_notifications_events_subscriber
    FOREIGN KEY (subscriber_id) REFERENCES subscriptions(id);
CREATE INDEX idx_notification_events_subscriber_id ON notification_events (subscriber_id);

-- migrate:down
DROP INDEX idx_notification_events_subscriber_id;
ALTER TABLE notification_events DROP CONSTRAINT fk_notifications_events_subscriber;
ALTER TABLE notification_events DROP COLUMN subscriber_id;
