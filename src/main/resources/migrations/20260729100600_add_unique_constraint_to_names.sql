-- migrate:up
ALTER TABLE clients ADD CONSTRAINT uq_clients_name UNIQUE (name);
ALTER TABLE event_types ADD CONSTRAINT uq_event_types_name UNIQUE (name);
ALTER TABLE delivery_status ADD CONSTRAINT uq_delivery_status_name UNIQUE (name);

-- migrate:down
ALTER TABLE clients DROP CONSTRAINT uq_clients_name;
ALTER TABLE event_types DROP CONSTRAINT uq_event_types_name;
ALTER TABLE delivery_status DROP CONSTRAINT uq_delivery_status_name;
