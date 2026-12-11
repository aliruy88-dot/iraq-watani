-- ============================================================
--  منصة عراق وطني — جدول المقالات (Supabase)
--  الاستخدام: Supabase Dashboard → SQL Editor → New query
--  الصق هذا الكود كله → Run
-- ============================================================

create table if not exists public.articles (
  id uuid primary key default gen_random_uuid(),
  title text not null,
  category text not null default 'إرشادية',
  image text,
  content text not null default '',
  created_at timestamptz not null default now(),
  updated_at timestamptz not null default now()
);

-- فهرس سريع للترتيب حسب التاريخ
create index if not exists articles_created_at_idx on public.articles (created_at desc);

-- تفعيل الحماية على مستوى الصف
alter table public.articles enable row level security;

-- ---------------------------------------------------------
-- سياسات الوصول
--   القراءة  : للجميع (الموقع يقرأ المقالات بدون تسجيل دخول)
--   الكتابة  : للمستخدمين المسجّلين فقط (المحرّرون)
-- ---------------------------------------------------------

-- حذف السياسات القديمة إن وجدت (لتكرار التنفيذ بأمان)
drop policy if exists "articles_public_read" on public.articles;
drop policy if exists "articles_auth_insert" on public.articles;
drop policy if exists "articles_auth_update" on public.articles;
drop policy if exists "articles_auth_delete" on public.articles;

-- 1) القراءة عامة
create policy "articles_public_read"
  on public.articles for select
  using (true);

-- 2) الإضافة (للمستخدمين المسجّلين فقط)
create policy "articles_auth_insert"
  on public.articles for insert
  to authenticated
  with check (true);

-- 3) التعديل (للمستخدمين المسجّلين فقط)
create policy "articles_auth_update"
  on public.articles for update
  to authenticated
  using (true)
  with check (true);

-- 4) الحذف (للمستخدمين المسجّلين فقط)
create policy "articles_auth_delete"
  on public.articles for delete
  to authenticated
  using (true);

-- ============================================================
--  ملاحظة: ترقيم الصفحات (اختياري — لتجاوز حد 1000 صف)
-- ============================================================
-- alter table public.articles replica identity full;

-- ============================================================
--  ✅ انتهى. الخطوة التالية:
--  Authentication → Users → Add user
--  (أنشئ حساب المحرّر: بريد + كلمة مرور)
-- ============================================================
