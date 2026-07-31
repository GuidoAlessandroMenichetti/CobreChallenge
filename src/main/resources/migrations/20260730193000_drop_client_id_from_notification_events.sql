-- migrate:up
ALTER TABLE notification_events DROP CONSTRAINT fk_notifications_events_client;
ALTER TABLE notification_events DROP COLUMN client_id;

-- migrate:down
ALTER TABLE notification_events ADD COLUMN client_id uuid;
ALTER TABLE notification_events ADD CONSTRAINT fk_notifications_events_client
    FOREIGN KEY (client_id) REFERENCES clients(id);
