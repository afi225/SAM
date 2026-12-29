-- SAM CLUB Official Members Portal — Production Supabase SQL Migration
-- PostgreSQL 15+ / Supabase Auth + Row Level Security

create extension if not exists pgcrypto;

create table if not exists public.profiles (
  id uuid primary key references auth.users(id) on delete cascade,
  login_id text unique not null,
  full_name text not null,
  role text not null check (role in ('ADMIN','STUDENT')) default 'STUDENT',
  designation text not null default 'Student Researcher',
  is_active boolean not null default true,
  created_at timestamptz not null default now()
);

create table if not exists public.announcements (
  id bigint generated always as identity primary key,
  title_en text not null,
  title_ta text not null,
  body_en text not null,
  body_ta text not null,
  category text not null,
  author_id uuid references public.profiles(id),
  created_at timestamptz not null default now()
);

create table if not exists public.events (
  id bigint generated always as identity primary key,
  title_en text not null,
  title_ta text not null,
  description_en text not null,
  description_ta text not null,
  category text not null,
  event_month int not null check (event_month between 1 and 12),
  event_day int not null check (event_day between 1 and 31),
  duration_days int not null default 1,
  is_recurring_annual boolean not null default true,
  created_at timestamptz not null default now()
);

create table if not exists public.quizzes (
  id bigint generated always as identity primary key,
  category text not null,
  difficulty text not null check (difficulty in ('Easy','Medium','Hard')),
  prompt_en text not null,
  prompt_ta text not null,
  options_en jsonb not null,
  options_ta jsonb not null,
  correct_index int not null,
  explanation_en text not null,
  explanation_ta text not null
);

create table if not exists public.quiz_attempts (
  id bigint generated always as identity primary key,
  member_id uuid references public.profiles(id) on delete cascade,
  category text not null,
  difficulty text not null,
  score int not null,
  total_questions int not null,
  elapsed_seconds int not null,
  created_at timestamptz not null default now()
);

create table if not exists public.duel_sessions (
  id bigint generated always as identity primary key,
  player_one text not null,
  player_two text not null,
  score_one int not null default 0,
  score_two int not null default 0,
  created_at timestamptz not null default now()
);

create table if not exists public.myth_busters (
  id bigint generated always as identity primary key,
  category text not null,
  myth_en text not null,
  myth_ta text not null,
  fact_en text not null,
  fact_ta text not null,
  explanation_en text not null,
  explanation_ta text not null,
  reference_source text not null,
  submitted_by uuid references public.profiles(id),
  status text not null check (status in ('PENDING','APPROVED','REJECTED')) default 'PENDING',
  created_at timestamptz not null default now()
);

create table if not exists public.doubts (
  id bigint generated always as identity primary key,
  subject text not null,
  question_text text not null,
  author_id uuid references public.profiles(id) on delete set null,
  stars int not null default 0,
  created_at timestamptz not null default now()
);

create table if not exists public.doubt_answers (
  id bigint generated always as identity primary key,
  doubt_id bigint not null references public.doubts(id) on delete cascade,
  answer_text text not null,
  author_id uuid references public.profiles(id) on delete set null,
  is_verified boolean not null default false,
  created_at timestamptz not null default now()
);

create table if not exists public.projects (
  id bigint generated always as identity primary key,
  title text not null,
  student_id uuid references public.profiles(id) on delete set null,
  subject text not null,
  description text not null,
  objective text not null,
  methodology text not null,
  results text not null,
  status text not null check (status in ('PENDING','APPROVED','REJECTED')) default 'PENDING',
  created_at timestamptz not null default now()
);

create table if not exists public.project_submissions (
  id bigint generated always as identity primary key,
  project_id bigint not null references public.projects(id) on delete cascade,
  reviewer_id uuid references public.profiles(id),
  decision text not null check (decision in ('PENDING','APPROVED','REJECTED')) default 'PENDING',
  notes text,
  reviewed_at timestamptz
);

create table if not exists public.portal_settings (
  id int primary key default 1 check (id = 1),
  header_title text not null default 'SAM AND RESEARCH',
  default_language text not null default 'EN',
  glow_intensity real not null default 0.85,
  reduced_motion boolean not null default false,
  updated_at timestamptz not null default now()
);

-- Permanent Weekend Research Reports Archive
create table if not exists public.research_reports (
  id bigint generated always as identity primary key,
  archive_code text unique not null,
  title text not null,
  summary text not null,
  content text not null,
  author_id uuid references public.profiles(id),
  category text not null,
  sha256_hash text not null,
  published_at timestamptz not null default now()
);

create index if not exists idx_doubts_subject on public.doubts(subject);
create index if not exists idx_doubt_answers_doubt on public.doubt_answers(doubt_id);
create index if not exists idx_reports_published on public.research_reports(published_at desc);

-- Block all deletes & updates on research_reports for standard authenticated/anon users.
-- Note: A privileged database superuser/owner can still disable triggers directly.
create or replace function public.block_report_mutation()
returns trigger language plpgsql as $$
begin
  raise exception 'Weekend research reports are permanently archived and immutable.';
end;
$$;

drop trigger if exists trg_block_report_delete on public.research_reports;
create trigger trg_block_report_delete
  before delete on public.research_reports
  for each row execute function public.block_report_mutation();

drop trigger if exists trg_block_report_update on public.research_reports;
create trigger trg_block_report_update
  before update on public.research_reports
  for each row execute function public.block_report_mutation();

create or replace function public.is_admin()
returns boolean language sql stable security definer as $$
  select exists (
    select 1 from public.profiles
    where id = auth.uid() and role = 'ADMIN' and is_active = true
  );
$$;

alter table public.profiles enable row level security;
alter table public.announcements enable row level security;
alter table public.events enable row level security;
alter table public.quizzes enable row level security;
alter table public.quiz_attempts enable row level security;
alter table public.duel_sessions enable row level security;
alter table public.myth_busters enable row level security;
alter table public.doubts enable row level security;
alter table public.doubt_answers enable row level security;
alter table public.projects enable row level security;
alter table public.project_submissions enable row level security;
alter table public.portal_settings enable row level security;
alter table public.research_reports enable row level security;

create policy "profiles_self_or_admin" on public.profiles
  for select to authenticated using (id = auth.uid() or public.is_admin());
create policy "reports_read_authenticated" on public.research_reports
  for select to authenticated using (true);
create policy "reports_insert_admin_only" on public.research_reports
  for insert to authenticated with check (public.is_admin());
create policy "announcements_read" on public.announcements for select to authenticated using (true);
create policy "announcements_write_admin" on public.announcements for all to authenticated using (public.is_admin()) with check (public.is_admin());
create policy "events_read" on public.events for select to authenticated using (true);
create policy "events_write_admin" on public.events for all to authenticated using (public.is_admin()) with check (public.is_admin());
create policy "settings_read" on public.portal_settings for select to authenticated using (true);
create policy "settings_write_admin" on public.portal_settings for all to authenticated using (public.is_admin()) with check (public.is_admin());
