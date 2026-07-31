-- migrate:up
CREATE INDEX idx_subscriptions_event_type_id ON subscriptions (event_type_id);

-- migrate:down
DROP INDEX idx_subscriptions_event_type_id;
