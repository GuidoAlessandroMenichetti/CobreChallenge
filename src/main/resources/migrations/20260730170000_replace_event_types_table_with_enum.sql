-- migrate:up
DELETE FROM notification_events;
DELETE FROM subscriptions;

ALTER TABLE subscriptions DROP CONSTRAINT fk_subscriptions_event_type;
DROP INDEX idx_subscriptions_event_type_id;
ALTER TABLE subscriptions DROP COLUMN event_type_id;
ALTER TABLE subscriptions ADD COLUMN event_type text NOT NULL;
CREATE INDEX idx_subscriptions_event_type ON subscriptions (event_type);

ALTER TABLE notification_events DROP CONSTRAINT fk_notifications_events_event_type;
ALTER TABLE notification_events DROP COLUMN event_type_id;
ALTER TABLE notification_events ADD COLUMN event_type text NOT NULL;

ALTER TABLE subscriptions ADD CONSTRAINT chk_subscriptions_event_type CHECK (event_type IN (
    'credit_card_payment', 'debit_card_withdrawal', 'credit_transfer', 'debit_automatic_payment',
    'credit_refund', 'debit_transfer', 'credit_deposit', 'debit_purchase', 'credit_cashback',
    'debit_subscription'
));
ALTER TABLE notification_events ADD CONSTRAINT chk_notification_events_event_type CHECK (event_type IN (
    'credit_card_payment', 'debit_card_withdrawal', 'credit_transfer', 'debit_automatic_payment',
    'credit_refund', 'debit_transfer', 'credit_deposit', 'debit_purchase', 'credit_cashback',
    'debit_subscription'
));

DROP TABLE event_types;

-- migrate:down
CREATE TABLE event_types (
    id UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    name text not null
);
ALTER TABLE event_types ADD CONSTRAINT uq_event_types_name UNIQUE (name);

ALTER TABLE subscriptions DROP CONSTRAINT chk_subscriptions_event_type;
ALTER TABLE notification_events DROP CONSTRAINT chk_notification_events_event_type;

DROP INDEX idx_subscriptions_event_type;
ALTER TABLE subscriptions DROP COLUMN event_type;
ALTER TABLE subscriptions ADD COLUMN event_type_id uuid;
ALTER TABLE subscriptions ADD CONSTRAINT fk_subscriptions_event_type
    FOREIGN KEY (event_type_id) REFERENCES event_types(id);
CREATE INDEX idx_subscriptions_event_type_id ON subscriptions (event_type_id);

ALTER TABLE notification_events DROP COLUMN event_type;
ALTER TABLE notification_events ADD COLUMN event_type_id uuid;
ALTER TABLE notification_events ADD CONSTRAINT fk_notifications_events_event_type
    FOREIGN KEY (event_type_id) REFERENCES event_types(id);
