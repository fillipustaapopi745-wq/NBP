-- NamBuild Supabase Schema, RLS Policies, Triggers, and Realtime Publication
-- Run this script once in your Supabase Dashboard -> SQL Editor.

create extension if not exists pgcrypto;

-- Shared updated_at trigger function
create or replace function public.set_updated_at()
returns trigger
language plpgsql
as $$
begin
    new.updated_at = now();
    return new;
end;
$$;

-- 1. User Profiles
create table if not exists public.user_profiles (
    user_id uuid primary key references auth.users(id) on delete cascade,
    display_name text not null,
    company_name text,
    account_role text not null default 'buyer'
        check (account_role in ('buyer', 'agent', 'builder', 'developer', 'landlord', 'private_seller')),
    region text not null default 'Khomas',
    city text not null default 'Windhoek',
    verification_status text not null default 'email_verified'
        check (verification_status in ('email_verified', 'business_reviewed', 'authority_reviewed')),
    created_at timestamptz not null default now(),
    updated_at timestamptz not null default now()
);

drop trigger if exists trg_user_profiles_updated_at on public.user_profiles;
create trigger trg_user_profiles_updated_at
before update on public.user_profiles
for each row execute function public.set_updated_at();

alter table public.user_profiles enable row level security;

drop policy if exists "Users can view own profile" on public.user_profiles;
create policy "Users can view own profile"
    on public.user_profiles for select
    using (auth.uid() = user_id);

drop policy if exists "Users can insert own profile" on public.user_profiles;
create policy "Users can insert own profile"
    on public.user_profiles for insert
    with check (auth.uid() = user_id);

drop policy if exists "Users can update own profile" on public.user_profiles;
create policy "Users can update own profile"
    on public.user_profiles for update
    using (auth.uid() = user_id)
    with check (auth.uid() = user_id);

-- 2. Property Listings
create table if not exists public.property_listings (
    id uuid primary key default gen_random_uuid(),
    user_id uuid not null references auth.users(id) on delete cascade,
    title text not null check (char_length(title) between 3 and 120),
    description text not null check (char_length(description) between 5 and 2000),
    listing_type text not null check (listing_type in ('sale', 'rent', 'development')),
    property_type text not null check (property_type in ('house', 'apartment', 'erf_land', 'townhouse', 'commercial')),
    region text not null,
    city text not null,
    suburb text not null,
    price_amount bigint not null default 0 check (price_amount >= 0),
    price_period text not null default 'total' check (price_period in ('total', 'monthly', 'poa')),
    bedrooms bigint not null default 0 check (bedrooms >= 0),
    bathrooms bigint not null default 0 check (bathrooms >= 0),
    parking_spaces bigint not null default 0 check (parking_spaces >= 0),
    floor_area_sqm bigint not null default 0 check (floor_area_sqm >= 0),
    erf_area_sqm bigint not null default 0 check (erf_area_sqm >= 0),
    furnished boolean not null default false,
    provider_name text not null,
    provider_role text not null,
    verification_label text not null default 'Email verified',
    badge_label text,
    latitude double precision not null,
    longitude double precision not null,
    duration_days bigint not null default 30 check (duration_days between 1 and 365),
    expires_at timestamptz not null,
    status text not null default 'published' check (status in ('published', 'draft', 'archived', 'sold')),
    created_at timestamptz not null default now(),
    updated_at timestamptz not null default now()
);

create index if not exists idx_property_listings_status on public.property_listings(status);
create index if not exists idx_property_listings_user_id on public.property_listings(user_id);

drop trigger if exists trg_property_listings_updated_at on public.property_listings;
create trigger trg_property_listings_updated_at
before update on public.property_listings
for each row execute function public.set_updated_at();

alter table public.property_listings enable row level security;

drop policy if exists "Anyone can view published listings or own listings" on public.property_listings;
create policy "Anyone can view published listings or own listings"
    on public.property_listings for select
    using (status = 'published' or auth.uid() = user_id);

drop policy if exists "Authenticated users can create own listings" on public.property_listings;
create policy "Authenticated users can create own listings"
    on public.property_listings for insert
    with check (auth.uid() = user_id);

drop policy if exists "Owners can update own listings" on public.property_listings;
create policy "Owners can update own listings"
    on public.property_listings for update
    using (auth.uid() = user_id)
    with check (auth.uid() = user_id);

drop policy if exists "Owners can delete own listings" on public.property_listings;
create policy "Owners can delete own listings"
    on public.property_listings for delete
    using (auth.uid() = user_id);

-- 3. Construction Projects
create table if not exists public.construction_projects (
    id uuid primary key default gen_random_uuid(),
    user_id uuid not null references auth.users(id) on delete cascade,
    title text not null check (char_length(title) between 3 and 120),
    description text not null check (char_length(description) between 5 and 2000),
    builder_name text not null,
    project_type text not null default 'Residential Development',
    stage text not null default 'under_construction'
        check (stage in ('concept', 'planning', 'under_construction', 'completed')),
    region text not null,
    city text not null,
    suburb text not null,
    units_available bigint not null default 1 check (units_available >= 0),
    starting_price_amount bigint not null default 0 check (starting_price_amount >= 0),
    estimated_completion text not null,
    area_sqm bigint not null default 0 check (area_sqm >= 0),
    status text not null default 'published' check (status in ('published', 'draft')),
    created_at timestamptz not null default now(),
    updated_at timestamptz not null default now()
);

create index if not exists idx_construction_projects_status on public.construction_projects(status);
create index if not exists idx_construction_projects_user_id on public.construction_projects(user_id);

drop trigger if exists trg_construction_projects_updated_at on public.construction_projects;
create trigger trg_construction_projects_updated_at
before update on public.construction_projects
for each row execute function public.set_updated_at();

alter table public.construction_projects enable row level security;

drop policy if exists "Anyone can view published projects or own projects" on public.construction_projects;
create policy "Anyone can view published projects or own projects"
    on public.construction_projects for select
    using (status = 'published' or auth.uid() = user_id);

drop policy if exists "Authenticated users can create own projects" on public.construction_projects;
create policy "Authenticated users can create own projects"
    on public.construction_projects for insert
    with check (auth.uid() = user_id);

drop policy if exists "Owners can update own projects" on public.construction_projects;
create policy "Owners can update own projects"
    on public.construction_projects for update
    using (auth.uid() = user_id)
    with check (auth.uid() = user_id);

drop policy if exists "Owners can delete own projects" on public.construction_projects;
create policy "Owners can delete own projects"
    on public.construction_projects for delete
    using (auth.uid() = user_id);

-- 4. Favourite Listings
create table if not exists public.favourite_listings (
    id uuid primary key default gen_random_uuid(),
    user_id uuid not null references auth.users(id) on delete cascade,
    listing_id text not null,
    title text not null,
    city text not null,
    region text not null,
    price_amount bigint not null default 0 check (price_amount >= 0),
    created_at timestamptz not null default now(),
    unique (user_id, listing_id)
);

create index if not exists idx_favourite_listings_user_id on public.favourite_listings(user_id);

alter table public.favourite_listings enable row level security;

drop policy if exists "Users can view own favourites" on public.favourite_listings;
create policy "Users can view own favourites"
    on public.favourite_listings for select
    using (auth.uid() = user_id);

drop policy if exists "Users can insert own favourites" on public.favourite_listings;
create policy "Users can insert own favourites"
    on public.favourite_listings for insert
    with check (auth.uid() = user_id);

drop policy if exists "Users can delete own favourites" on public.favourite_listings;
create policy "Users can delete own favourites"
    on public.favourite_listings for delete
    using (auth.uid() = user_id);

-- 5. Enquiries & Builder Quote Requests
create table if not exists public.enquiries (
    id uuid primary key default gen_random_uuid(),
    user_id uuid not null references auth.users(id) on delete cascade,
    target_id text not null,
    target_title text not null,
    target_type text not null check (target_type in ('listing', 'project', 'builder')),
    provider_name text not null,
    city text not null,
    region text not null,
    contact_channel text not null check (contact_channel in ('whatsapp', 'phone', 'form')),
    message text not null check (char_length(message) between 2 and 1500),
    status text not null default 'new' check (status in ('new', 'contacted', 'viewing_arranged', 'quoted', 'won', 'lost')),
    created_at timestamptz not null default now(),
    updated_at timestamptz not null default now()
);

create index if not exists idx_enquiries_user_id on public.enquiries(user_id);

drop trigger if exists trg_enquiries_updated_at on public.enquiries;
create trigger trg_enquiries_updated_at
before update on public.enquiries
for each row execute function public.set_updated_at();

alter table public.enquiries enable row level security;

drop policy if exists "Users can view own enquiries" on public.enquiries;
create policy "Users can view own enquiries"
    on public.enquiries for select
    using (auth.uid() = user_id);

drop policy if exists "Users can insert own enquiries" on public.enquiries;
create policy "Users can insert own enquiries"
    on public.enquiries for insert
    with check (auth.uid() = user_id);

drop policy if exists "Users can update own enquiries" on public.enquiries;
create policy "Users can update own enquiries"
    on public.enquiries for update
    using (auth.uid() = user_id)
    with check (auth.uid() = user_id);

-- 6. Listing Likes
create table if not exists public.listing_likes (
    id uuid primary key default gen_random_uuid(),
    listing_id text not null,
    user_id uuid not null references auth.users(id) on delete cascade,
    created_at timestamptz not null default now(),
    unique (listing_id, user_id)
);

create index if not exists idx_listing_likes_listing_id on public.listing_likes(listing_id);

alter table public.listing_likes enable row level security;

drop policy if exists "Anyone can view listing likes" on public.listing_likes;
create policy "Anyone can view listing likes"
    on public.listing_likes for select
    using (true);

drop policy if exists "Authenticated users can like listings" on public.listing_likes;
create policy "Authenticated users can like listings"
    on public.listing_likes for insert
    with check (auth.uid() = user_id);

drop policy if exists "Users can unlike own likes" on public.listing_likes;
create policy "Users can unlike own likes"
    on public.listing_likes for delete
    using (auth.uid() = user_id);

-- 7. Listing Comments
create table if not exists public.listing_comments (
    id uuid primary key default gen_random_uuid(),
    listing_id text not null,
    user_id uuid not null references auth.users(id) on delete cascade,
    author_name text not null,
    text text not null check (char_length(text) between 1 and 600),
    created_at timestamptz not null default now()
);

create index if not exists idx_listing_comments_listing_id on public.listing_comments(listing_id);

alter table public.listing_comments enable row level security;

drop policy if exists "Anyone can view listing comments" on public.listing_comments;
create policy "Anyone can view listing comments"
    on public.listing_comments for select
    using (true);

drop policy if exists "Authenticated users can post comments" on public.listing_comments;
create policy "Authenticated users can post comments"
    on public.listing_comments for insert
    with check (auth.uid() = user_id);

drop policy if exists "Users can delete own comments" on public.listing_comments;
create policy "Users can delete own comments"
    on public.listing_comments for delete
    using (auth.uid() = user_id);

-- 8. Conversations
create table if not exists public.conversations (
    id text primary key,
    listing_id text not null,
    listing_title text not null,
    listing_city text not null,
    participant_uids text[] not null,
    participant_names jsonb not null default '{}'::jsonb,
    last_message text not null default '',
    last_sender_id text not null,
    created_at timestamptz not null default now(),
    updated_at timestamptz not null default now()
);

create index if not exists idx_conversations_participants on public.conversations using gin(participant_uids);

drop trigger if exists trg_conversations_updated_at on public.conversations;
create trigger trg_conversations_updated_at
before update on public.conversations
for each row execute function public.set_updated_at();

alter table public.conversations enable row level security;

drop policy if exists "Participants can view conversations" on public.conversations;
create policy "Participants can view conversations"
    on public.conversations for select
    using (auth.uid()::text = any(participant_uids));

drop policy if exists "Participants can create conversations" on public.conversations;
create policy "Participants can create conversations"
    on public.conversations for insert
    with check (auth.uid()::text = any(participant_uids));

drop policy if exists "Participants can update conversations" on public.conversations;
create policy "Participants can update conversations"
    on public.conversations for update
    using (auth.uid()::text = any(participant_uids))
    with check (auth.uid()::text = any(participant_uids));

-- 9. Direct Messages
create table if not exists public.direct_messages (
    id uuid primary key default gen_random_uuid(),
    conversation_id text not null references public.conversations(id) on delete cascade,
    sender_id text not null,
    sender_name text not null,
    participant_uids text[] not null,
    text text not null check (char_length(text) between 1 and 1000),
    created_at timestamptz not null default now()
);

create index if not exists idx_direct_messages_conversation_id on public.direct_messages(conversation_id);

alter table public.direct_messages enable row level security;

drop policy if exists "Participants can view direct messages" on public.direct_messages;
create policy "Participants can view direct messages"
    on public.direct_messages for select
    using (auth.uid()::text = any(participant_uids));

drop policy if exists "Participants can send direct messages" on public.direct_messages;
create policy "Participants can send direct messages"
    on public.direct_messages for insert
    with check (auth.uid()::text = sender_id and auth.uid()::text = any(participant_uids));

-- 10. Enable Supabase Realtime replication for live sync
alter table public.property_listings replica identity full;
alter table public.construction_projects replica identity full;
alter table public.favourite_listings replica identity full;
alter table public.enquiries replica identity full;
alter table public.listing_likes replica identity full;
alter table public.listing_comments replica identity full;
alter table public.conversations replica identity full;
alter table public.direct_messages replica identity full;

do $$
declare
    tbl text;
begin
    foreach tbl in array array[
        'user_profiles',
        'property_listings',
        'construction_projects',
        'favourite_listings',
        'enquiries',
        'listing_likes',
        'listing_comments',
        'conversations',
        'direct_messages'
    ] loop
        if not exists (
            select 1
            from pg_publication_tables
            where pubname = 'supabase_realtime'
              and schemaname = 'public'
              and tablename = tbl
        ) then
            execute format('alter publication supabase_realtime add table public.%I', tbl);
        end if;
    end loop;
end $$;
