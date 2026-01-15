-- Initial schema for URL shortener
-- Backward compatible with older deployments that had a table named "fitness_users".

create table if not exists public.users (
    id bigserial primary key,
    email varchar(254) not null,
    username varchar(50) not null,
    password varchar(100) not null,
    role varchar(50) not null,
    constraint uk_users_email unique (email),
    constraint uk_users_username unique (username)
);

-- If an old table exists, migrate rows into users.
-- This is designed to be safe in these scenarios:
-- 1) Fresh DB: fitness_users doesn't exist -> no-op
-- 2) Existing DB with fitness_users only -> copy all users
-- 3) Existing DB already partially migrated -> copy what is missing
DO $$
BEGIN
    IF EXISTS (
        SELECT 1 FROM information_schema.tables
        WHERE table_schema = 'public' AND table_name = 'fitness_users'
    ) THEN
        -- First try to copy rows preserving IDs where possible.
        INSERT INTO public.users (id, email, username, password, role)
        SELECT fu.id, fu.email, fu.username, fu.password, fu.role
        FROM public.fitness_users fu
        WHERE NOT EXISTS (SELECT 1 FROM public.users u WHERE u.id = fu.id)
        ON CONFLICT DO NOTHING;

        -- Then copy any remaining rows by natural keys (username/email).
        INSERT INTO public.users (email, username, password, role)
        SELECT fu.email, fu.username, fu.password, fu.role
        FROM public.fitness_users fu
        WHERE NOT EXISTS (SELECT 1 FROM public.users u WHERE u.username = fu.username)
          AND NOT EXISTS (SELECT 1 FROM public.users u WHERE u.email = fu.email)
        ON CONFLICT DO NOTHING;

        -- Ensure the sequence is at least max(id)+1 after inserting explicit IDs
        PERFORM setval(pg_get_serial_sequence('public.users', 'id'),
                       COALESCE((SELECT MAX(id) FROM public.users), 0) + 1,
                       false);
    END IF;
END $$;

create table if not exists url_mapping (
    id bigserial primary key,
    original_url varchar(2048) not null,
    short_url varchar(16) not null,
    click_count bigint not null default 0,
    created_date timestamp not null,
    version bigint not null default 0,
    user_id bigint not null,
    constraint fk_url_mapping_user foreign key (user_id) references users(id) on delete cascade,
    constraint uk_url_mapping_short_url unique (short_url)
);

create index if not exists idx_url_mapping_short_url on url_mapping(short_url);
create index if not exists idx_url_mapping_user_id on url_mapping(user_id);

create table if not exists click_event (
    id bigserial primary key,
    click_date timestamp not null,
    url_mapping_id bigint not null,
    constraint fk_click_event_mapping foreign key (url_mapping_id) references url_mapping(id) on delete cascade
);

create index if not exists idx_click_event_mapping_date on click_event(url_mapping_id, click_date);
