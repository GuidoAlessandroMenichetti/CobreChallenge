-- migrate:up
ALTER TABLE notification_events ADD COLUMN delivery_status text NOT NULL DEFAULT 'Pending';
ALTER TABLE notification_events DROP CONSTRAINT fk_notifications_events_delivery_status;
ALTER TABLE notification_events DROP COLUMN delivery_status_id;
DROP TABLE delivery_status;

-- migrate:down
CREATE TABLE delivery_status (
    id UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    name text not null
);
ALTER TABLE delivery_status ADD CONSTRAINT uq_delivery_status_name UNIQUE (name);
ALTER TABLE notification_events ADD COLUMN delivery_status_id uuid;
ALTER TABLE notification_events ADD CONSTRAINT fk_notifications_events_delivery_status
    FOREIGN KEY (delivery_status_id) REFERENCES delivery_status(id);
ALTER TABLE notification_events DROP COLUMN delivery_status;
