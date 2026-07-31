-- migrate:up
create table if not exists clients (
    id UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    name text not null
);

-- migrate:down
drop table clients;
