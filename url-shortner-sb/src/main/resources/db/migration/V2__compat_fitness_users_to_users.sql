-- Compatibility migration
-- Many earlier versions used a table named "fitness_users".
-- If the legacy table exists, we leave it in place; V1 already copies data into "users".
-- This migration is intentionally a no-op when "users" already exists.

DO $$
BEGIN
    IF EXISTS (
        SELECT 1 FROM information_schema.tables
        WHERE table_schema = 'public' AND table_name = 'fitness_users'
    ) AND NOT EXISTS (
        SELECT 1 FROM information_schema.tables
        WHERE table_schema = 'public' AND table_name = 'users'
    ) THEN
        ALTER TABLE public.fitness_users RENAME TO users;
    END IF;
END $$;
