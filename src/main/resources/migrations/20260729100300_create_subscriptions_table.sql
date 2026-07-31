-- migrate:up
create table if not exists subscriptions (
    id UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    webhook_url text not null,
    api_key text,
    api_key_header text,
    client_id uuid not null,
    event_type_id uuid not null,
    constraint fk_subscriptions_client foreign key (client_id) references clients(id),
    constraint fk_subscriptions_event_type foreign key (event_type_id) references event_types(id)
);

-- migrate:down
drop table subscriptions;
