# دليل النشر بدون GitHub — Netlify + Supabase

## ✅ ما تم إنجازه في المشروع

| الملف | الوظيفة |
|------|---------|
| `index.html` | الموقع — يقرأ المقالات من Supabase تلقائياً، ويعود إلى `articles.json` إذا لم تُضبط Supabase |
| `admin.html` | لوحة التحكم — تسجيل دخول + نشر مباشر للمقالات (Supabase)، مع وضع محلي (localStorage) |
| `articles.json` | نسخة محلية احتياطية من المقالات |
| `supabase-schema.sql` | كود إنشاء جدول المقالات في Supabase |
| `admin-old.html` | النسخة القديمة (بـ GitHub Token) — محفوظة كمرجع |
| `admin-new.html` | نسخة previous محلي — محفوظة كمرجع |

---

## 📌 الخطوة 1 — إنشاء مشروع Supabase (5 دقائق)

1. افتح: **https://supabase.com/dashboard**
2. سجّل حساب (مجاني) — GitHub أو Google أو البريد
3. اضغط **New project**
   - Name: `iraq-watani`
   - Database Password: اختر كلمة مرور واحفظها ⚠️
   - Region: اختر الأقرب (`West Asia`)
4. انتظر دقيقة حتى يُنشأ المشروع

---

## 📌 الخطوة 2 — إنشاء جدول المقالات (دقيقة)

1. من القائمة الجانبية: **SQL Editor** → **New query**
2. افتح ملف `supabase-schema.sql` من مجلد المشروع وانسخ محتواه
3. الصقه في المحرر → اضغط **Run**
4. ✅ يجب أن ترى: `Success. No rows returned`

---

## 📌 الخطوة 3 — إنشاء حساب المحرّر (دقيقة)

1. من القائمة: **Authentication** → **Users** → **Add user**
2. املأ:
   - **Email**: بريدك (مثل `admin@iraq-watani.com`)
   - **Password**: كلمة مرور قوية
   - ✅ فعّل **Auto Confirm User**
3. اضغط **Create user**

---

## 📌 الخطوة 4 — تعديل إعدادات اللوحة (دقيقة)

1. من القائمة: **⚙️ Project Settings** → **API**
2. انسخ **Project URL** و **anon public key**
3. افتح `admin.html` و `index.html` في محرر أكواد
4. في **الملفين** بدّل القيم:

```javascript
// admin.html — كائن CONFIG
supabaseUrl: 'https://xxxxxxxxxxxx.supabase.co',
supabaseAnonKey: 'eyJhbGciOi...',

// index.html — أعلى <script>
const SUPABASE_URL='https://xxxxxxxxxxxx.supabase.co';
const SUPABASE_ANON_KEY='eyJhbGciOi...';
```

> ⚠️ المفتاح `anon public` آمن للنشر في كود الواجهة — الحماية يتولاها RLS (القراءة للجميع، الكتابة للمسجّلين فقط).

---

## 📌 الخطوة 5 — نشر الموقع على Netlify (دقيقة)

### الطريقة الأسهل (سحب وإفلات):

1. افتح: **https://app.netlify.com/drop**
2. سجّل حساب (مجاني)
3. **اسحب مجلد المشروع كاملاً** (`/my-project`) إلى المربّع
   - أو اسحب الملفات: `index.html`, `admin.html`, `articles.json`
4. ✅ ستحصل على رابط مثل: `https://random-name.netlify.app`

### نشر التحديثات لاحقاً:
- اسحب الملفات من جديد onto نفس الموقع (Netlify يسأل "استبدال" → affirm)

---

## 🎯 سير العمل اليومي

```
1. افتح  https://your-site.netlify.app/admin.html
2. سجّل الدخول (بريدك + كلمة المرور)
3. اكتب المقال + ارفع الصورة
4. اضغط "💾 حفظ ونشر"
5. ✅ المقال ظاهر في الموقع فوراً — بدون أي بناء أو انتظار!
```

---

## 🆘 حل المشاكل

| المشكلة | الحل |
|---------|------|
| "failed to fetch" | رابط Supabase غير صحيح — تأكد من `https://` وبدون مسافة |
| "Invalid API key" | المفتاح ناقص — انسخه كاملاً من Project Settings → API |
| "401" عند الحفظ | المستخدم غير مسجّل دخول — سجّل الدخول من اللوحة |
| "new row violates row-level security" | لم تُنفّذ policies — أعد تشغيل `supabase-schema.sql` |
| "relation articles does not exist" | لم يُنشأ الجدول — راجع الخطوة 2 |
| لا تظهر مقالات في الموقع | تحقق من `index.html` — تأكد من صحة URL والمفتاح |
| الصورة لا تُرفع | مفتاح imgbb منتهي — احصل على مفتاح مجاني من https://imgbb.com/api |

---

## 🔐 ملاحظات الأمان

- ✅ `anon public key` يُنشر في الواجهة عادي — الأمان من RLS
- ✅ الكتابة تتطلب تسجيل دخول (Supabase Auth)
- ✅ الحساب يبقى في متصفحك — لا يُرسل شيء لـ GitHub
- 🔒 غير آمن: وضع "حساب جديد" مفتوح — عطّله بعد إنشاء حسابك (أزل زر `🆕 حساب جديد` من `admin.html`)

---

## 📤 بديل فوري بدون Supabase (لو تعجّل)

اعمل فقط:
1. `index.html` يقرأ `articles.json` (جاهز)
2. لوحة التحكم تحفظ محلياً + **📥 تصدير JSON**
3. ارفع `articles.json` المعاد إلى Netlify Drag & Drop

يعمل فوراً بلا حسابات، لكن التحديث يدوي.
