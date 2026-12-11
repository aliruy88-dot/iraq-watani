# 9Router + OpenCode — إعداد جاهز

تم تنفيذ الجزء الخاص بالبنية التحتية من فيديو "OpenCode Rate Limit Exceeded? Permanent Fix!".
المتبقي فقط هو ربط حسابات المزوّدين (مفاتيح API) من لوحة التحكم.

## الحالة الحالية

| العنصر | القيمة |
| --- | --- |
| 9Router | مثبّت `v0.5.128` ويعمل الآن |
| العنوان | http://127.0.0.1:20128 (محلي فقط) |
| لوحة التحكم | http://127.0.0.1:20128/dashboard |
| كلمة مرور اللوحة | `123456` (الافتراضية — غيّرها من Profile) |
| مفتاح البوابة المحلي | `sk-6dcd2a2fb70acc9d-kubt8v-da1b5116` |
| بيانات 9Router | `~/.9router` (قاعدة البيانات والمفاتيح) |
| مزوّدو OpenCode | أُضيف مزوّد `9router` في `~/.config/opencode/opencode.json` |

## ما تم إعداده في OpenCode

أُضيف المزوّد `9router` مع الموديلات التالية:

- `9router/fallback` — كومبو التبديل التلقائي (الأساسي)
- `9router/gemini-2.5-flash`
- `9router/nvidia-nemotron-3-ultra`

لم يتم تغيير الموديل الافتراضي حتى لا تتعطّل الجلسة الحالية قبل ربط المزوّدين.

## المتبقي (يحتاج مفاتيحك)

1. افتح لوحة التحكم: http://127.0.0.1:20128/dashboard
2. سجّل الدخول بكلمة المرور `123456` ثم غيّرها من **Profile**.
3. من **Providers** اربط المزوّدين الذين تريدهم:
   - **Gemini** — مفتاح مجاني من https://aistudio.google.com/app/apikey
   - **NVIDIA NIM** — مفتاح مجاني من https://build.nvidia.com/settings/api-keys
   - **OpenRouter** — مفتاح من https://openrouter.ai/settings/keys
4. الكومبو `fallback` أُنشئ مسبقًا بالترتيب:
   `gemini-2.5-flash` ← `gemini-3.5-flash` ← `nvidia/nemotron-3-ultra` ← `minimax-m3` ← `deepseek-v4-flash`.
   عدّله من **Combos** لو أردت ترتيبًا مختلفًا أو إضافة مزوّد آخر.
5. في OpenCode: `/models` ثم اختر `9router/fallback`.

## تشغيل / إيقاف الخدمة

```bash
# تشغيل
/my-project/start-9router.sh

# إيقاف
pkill -f 9router
```

إذا أردت جعله الموديل الافتراضي بعد التأكد أنه يعمل، أضف إلى
`~/.config/opencode/opencode.json`:

```jsonc
"model": "9router/fallback"
```

## ملاحظات أمان

- الخدمة مربوطة على `127.0.0.1` فقط، غير مكشوفة على الشبكة.
- مفاتيح المزوّدين تُحفظ محليًا في `~/.9router/db/data.sqlite`.
- غيّر كلمة مرور اللوحة الافتراضية قبل أي استخدام عبر الشبكة أو tunnel.
