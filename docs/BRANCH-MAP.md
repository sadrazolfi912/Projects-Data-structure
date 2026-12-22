# نقشهٔ شاخه‌ها و منشأ شواهد

مبدأ [origin](https://github.com/sadrazolfi912/Projects-Data-structure) در تاریخ ۲۰۲۶/۱۲/۲۲ با git fetch --all تازه شد. نام‌ها بدون پیشوند origin/ نوشته شده‌اند.

| شاخه | مبنا یا شاهد | نتیجه |
|---|---|---|
| main | d825c1b | ساختار آغازین و [CI موفق](https://github.com/sadrazolfi912/Projects-Data-structure/actions/runs/49352865622) |
| develop/maze | d825c1b | مقصد تأییدشدهٔ [پیش‌نویس ۲](https://github.com/sadrazolfi912/Projects-Data-structure/pull/2) |
| develop/h-tree و develop/gas-station | d825c1b | بدون سورس اجرایی |
| feature/maze/m01-core-model | d825c1b | تغییر اختصاصی ندارد. کد M01 روی شاخهٔ تجمیعی است. |
| feature/sadra-maze-bfs | d825c1b | اختلاف صفر با main، بدون صف یا BFS |
| feature/sadra-tasks | f7d502e → ed82360 → fb18b4a | POM گاز، Pump و تست، تغییر trigger مربوط به CI ماز. [اجرای موفق](https://github.com/sadrazolfi912/Projects-Data-structure/actions/runs/50535348763) فقط Maze را آزمود. |
| feature/maze/alireza-complete | مبنای ممیزی 4467e0d، سورس اصلاح‌شده 13e7dd3 | شاخهٔ کاری منتشرشده، [CI روی 3b2b595](https://github.com/sadrazolfi912/Projects-Data-structure/actions/runs/51024338643) |
| Alireza-DS | تصویر جداگانه روی مبنای d825c1b | برای فایل‌های H و G در بسته، SHA یا شاخهٔ Git اختصاصی احراز نشد. |

## تاریخچهٔ محفوظ علیرضا

| SHA | دامنه |
|---|---|
| 142a6f7 | M01 مدل |
| 247441d | M03 پشته و DFS |
| 30b6100 | M05 تولید |
| 8ec1969 | M08 پخش |
| 57e0c82 | M09 مقایسه |
| 5da7e9d | M11 آزمون و تحلیل |
| 4ff5719 | M13 هیپ و دایکسترا |
| 4467e0d | M15 خروجی JSON |
| 03692b4 | ثبت رخداد و حرکت معتبر، تست وضعیت و مرز |
| 13e7dd3 | رابط نمایش ضبط، محاسبه و صادرات |
| a8bb750 | شواهد، ۱۳ تصویر، نمونهٔ JSON و اسکریپت بازآزمایی |
| 3b2b595 | مستندات و راهنمای Maze |

کامیت مستندات ممیزی پس از موارد بالا قرار می‌گیرد. برای مشاهدهٔ SHA نهایی از git log -1 و git log --oneline origin/develop/maze..HEAD استفاده کنید. شاخهٔ تجمیعی از ابتدا خلاف الگوی یک PR برای هر تسک بوده است. با تأیید کاربر یک Draft PR به develop/maze آماده شد. دستور عمومی CONTRIBUTING برای main جایگزین این مقصد موردی نشد. برای تغییرات بعدی روی هر تسک شاخهٔ جدا هماهنگ کنید. هیچ merge یا بازنویسی تاریخچه‌ای انجام نشده است.
