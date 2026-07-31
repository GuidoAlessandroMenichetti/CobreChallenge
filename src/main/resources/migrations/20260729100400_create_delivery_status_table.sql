-- migrate:up
create table if not exists delivery_status (
    id UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    name text not null
);

-- migrate:down
drop table delivery_status;
