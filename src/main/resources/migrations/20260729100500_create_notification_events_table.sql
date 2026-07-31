-- migrate:up
create table if not exists notification_events (
    id UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    event_type_id uuid not null,
    content text not null,
    delivery_date timestamp not null,
    delivery_status_id uuid not null,
    client_id uuid not null,
    constraint fk_notifications_events_event_type foreign key (event_type_id) references event_types(id),
    constraint fk_notifications_events_delivery_status foreign key (delivery_status_id) references delivery_status(id),
    constraint fk_notifications_events_client foreign key (client_id) references clients(id)
);

-- migrate:down
drop table notification_events;
