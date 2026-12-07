-- ==============================================================================
-- FITNESS 1.0 — SUPABASE SCHEMA & SECURITY POLICIES
-- Project: Fitness-season-1
-- Table:   season10_progress
-- ==============================================================================

-- 1. Create table for encrypted user progress backups
CREATE TABLE IF NOT EXISTS public.season10_progress (
    id UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    user_id TEXT NOT NULL,
    data TEXT NOT NULL,
    updated_at TIMESTAMPTZ DEFAULT now()
);

-- 2. Create index on user_id for high-speed queries
CREATE INDEX IF NOT EXISTS idx_season10_progress_user_id ON public.season10_progress(user_id);

-- 3. Enable Row-Level Security (RLS)
ALTER TABLE public.season10_progress ENABLE ROW LEVEL SECURITY;

-- 4. Policy: Scoped authenticated read
DROP POLICY IF EXISTS "Allow anon read for user" ON public.season10_progress;
DROP POLICY IF EXISTS "Allow anon upsert for user" ON public.season10_progress;
DROP POLICY IF EXISTS "fitness_v1_auth_own" ON public.season10_progress;
CREATE POLICY "fitness_v1_auth_own"
ON public.season10_progress
FOR ALL
TO authenticated
USING ((select auth.uid())::text = user_id)
WITH CHECK ((select auth.uid())::text = user_id);

-- 5. Trigger to automatically update updated_at timestamp
CREATE OR REPLACE FUNCTION public.update_updated_at_column()
RETURNS TRIGGER
LANGUAGE plpgsql
SET search_path = ''
AS $$
BEGIN
    NEW.updated_at = now();
    RETURN NEW;
END;
$$;

DROP TRIGGER IF EXISTS update_season10_progress_updated_at ON public.season10_progress;
CREATE TRIGGER update_season10_progress_updated_at
    BEFORE UPDATE ON public.season10_progress
    FOR EACH ROW
    EXECUTE PROCEDURE public.update_updated_at_column();

