# تقسیم کار و پذیرش فنی R06

۳۴ کار اصلی و ۴ کار اختیاری در [جدول تاریخی](https://github.com/sadrazolfi912/Projects-Data-structure/blob/d0acb30cfd6e2448e80b2b97fee494a7653db5fe/TASKS.md) آمده‌اند. اکنون ۳۵ کار فعال‌اند. M15 و M16 در تحویل خواسته شده‌اند. مسئولیت‌های مدیریتی بین دو نفر تقسیم شده‌اند و ردیفی با مالک Shared وجود ندارد. حساب اجراکنندهٔ تغییرات این مرحله sardardev0001 با کمک هوش مصنوعی است. وضعیت REVIEW نشان‌دهندهٔ بررسی فنی و انتظار برای بازبینی تیم است.

| ID | مسئول اولیه | پیش‌نیاز | پذیرش فعلی | وضعیت | بازبینی |
|---|---|---|---|---|---|
| R01 | علیرضا | — | ثبت ساختار اولیه در main و بررسی README و مسیرهای سه پروژه. | REVIEW | [#16](https://github.com/sadrazolfi912/Projects-Data-structure/pull/16) |
| R02 | صدرا | R01 | ثبت دامنه و فناوری طبق R03 و تفکیک تأیید مشترک و دانشگاهی | EXTERNAL_APPROVAL | [#16](https://github.com/sadrazolfi912/Projects-Data-structure/pull/16) |
| R03 | علیرضا | M11,M12,H07,H08,G09,G10 | اجرای دمو هر سه پروژه، بررسی لینک‌ها و ثبت شواهد تست و بخش ارائه خود. | REVIEW | [#16](https://github.com/sadrazolfi912/Projects-Data-structure/pull/16) |
| R04 | صدرا | M11,M12,H07,H08,G09,G10 | بازآزمایی از clone تازه، جمع‌بندی گزارش‌ها و چک‌لیست تحویل؛ پذیرش مشترک پس از R03/R04. | EXTERNAL_APPROVAL | [#16](https://github.com/sadrazolfi912/Projects-Data-structure/pull/16) |
| M01 | علیرضا | R02 | تثبیت مدل Maze و قرارداد solver/generator/step و تست مدل بدون JavaFX. | REVIEW | [#15](https://github.com/sadrazolfi912/Projects-Data-structure/pull/15) |
| M02 | صدرا | R02 | تأیید اجرای Maven/JavaFX، تثبیت FXML و تنظیمات CI؛ ثبت فرمان و نتیجه. | REVIEW | [#15](https://github.com/sadrazolfi912/Projects-Data-structure/pull/15) |
| M03 | علیرضا | M01 | پیاده‌سازی Stack و DFS با مسیر و visited؛ تست LIFO، مسیر بسته و بازسازی مسیر. | REVIEW | [#15](https://github.com/sadrazolfi912/Projects-Data-structure/pull/15) |
| M04 | صدرا | — | REMOVED_FROM_SCOPE | REMOVED_FROM_SCOPE | [#15](https://github.com/sadrazolfi912/Projects-Data-structure/pull/15) |
| M05 | علیرضا | M03 | تولید Maze با backtracking و seed قابل تکرار؛ تست اعتبار و قابلیت حل. | REVIEW | [#15](https://github.com/sadrazolfi912/Projects-Data-structure/pull/15) |
| M06 | صدرا | M01,M02 | رسم شبکه و مسیر، تغییر اندازه و انتخاب DFS یا بازی دستی | REVIEW | [#15](https://github.com/sadrazolfi912/Projects-Data-structure/pull/15) |
| M07 | صدرا | M01,M06 | حرکت دستی، تشخیص دیوار/مرز، برد و reset؛ تست منطق بازی مستقل از UI. | REVIEW | [#15](https://github.com/sadrazolfi912/Projects-Data-structure/pull/15) |
| M08 | علیرضا | M03,M05,M06 | ضبط و بازپخش DFS با مکث، ادامه، گام و بازنشانی | REVIEW | [#15](https://github.com/sadrazolfi912/Projects-Data-structure/pull/15) |
| M09 | علیرضا | M03,M08 | نمایش بازدید، طول مسیر، زمان محاسبه و بازگشت‌های DFS | REVIEW | [#15](https://github.com/sadrazolfi912/Projects-Data-structure/pull/15) |
| M10 | صدرا | M05,M06,M07,M08 | اتصال رابط به DFS، بازی، تولید و فایل، آزمون ورودی نامعتبر | REVIEW | [#15](https://github.com/sadrazolfi912/Projects-Data-structure/pull/15) |
| M11 | علیرضا | M09,M10 | تست مرزی DFS/generator/statistics، رفع ایراد بخش‌های خود، مستندات الگوریتم و تحلیل پیچیدگی. | REVIEW | [#15](https://github.com/sadrazolfi912/Projects-Data-structure/pull/15) |
| M12 | صدرا | M09,M10 | آزمون بازی و رابط، مستندات و دموی فارسی | REVIEW | [#15](https://github.com/sadrazolfi912/Projects-Data-structure/pull/15) |
| M13 | علیرضا | — | REMOVED_FROM_SCOPE | REMOVED_FROM_SCOPE | [#15](https://github.com/sadrazolfi912/Projects-Data-structure/pull/15) |
| M14 | صدرا | — | REMOVED_FROM_SCOPE | REMOVED_FROM_SCOPE | [#15](https://github.com/sadrazolfi912/Projects-Data-structure/pull/15) |
| M15 | علیرضا | M11,M12 | صادرات الزامی JSON نسخهٔ ۱ با شبکه و تنظیمات | REVIEW | [#15](https://github.com/sadrazolfi912/Projects-Data-structure/pull/15) |
| M16 | صدرا | M15 | ورود الزامی JSON، اعتبارسنجی، بازیابی و آزمون رفت و برگشت | REVIEW | [#15](https://github.com/sadrazolfi912/Projects-Data-structure/pull/15) |
| H01 | علیرضا | R02 | تعریف مدل نقطه/سگمنت و قرارداد هندسی H، اندازه و عمق؛ ثبت مثال‌های ورودی/خروجی. | REVIEW | [#14](https://github.com/sadrazolfi912/Projects-Data-structure/pull/14) |
| H02 | صدرا | R02 | راه‌اندازی مستقل build/test و اعتبارسنجی عمق و طول؛ تعریف حد امن منابع با توافق. | REVIEW | [#14](https://github.com/sadrazolfi912/Projects-Data-structure/pull/14) |
| H03 | صدرا | H01,H02,H04 | الگوریتم بازگشتی H-Tree، شرط پایه و ترتیب فرزندان؛ تست شمارش و عمق. | REVIEW | [#14](https://github.com/sadrazolfi912/Projects-Data-structure/pull/14) |
| H04 | علیرضا | H01 | پیاده‌سازی محاسبه مختصات سه سگمنت یک H و مرکز/مقیاس فرزندان؛ تست هندسه و تقارن. | REVIEW | [#14](https://github.com/sadrazolfi912/Projects-Data-structure/pull/14) |
| H05 | علیرضا | H04,H02 | پیاده‌سازی renderer سگمنت‌ها، مقیاس و نمایش کامل در محدوده؛ تست نمونه‌ها. | REVIEW | [#14](https://github.com/sadrazolfi912/Projects-Data-structure/pull/14) |
| H06 | صدرا | H03,H05 | کنترل عمق/طول و اتصال مولد به renderer؛ مدیریت ورودی نامعتبر و رسم مجدد. | REVIEW | [#14](https://github.com/sadrazolfi912/Projects-Data-structure/pull/14) |
| H07 | علیرضا | H06 | تست هندسه و renderer و رفع ایرادهای خود؛ مستندات مدل و رسم و تحلیل هزینه نمایش. | REVIEW | [#14](https://github.com/sadrazolfi912/Projects-Data-structure/pull/14) |
| H08 | صدرا | H06 | تست بازگشت و ورودی‌های مرزی و رفع ایرادهای خود؛ تحلیل پیچیدگی بازگشت و راهنمای اجرا/دمو. | REVIEW | [#14](https://github.com/sadrazolfi912/Projects-Data-structure/pull/14) |
| G01 | علیرضا | R02 | مدل Vehicle/Event و قرارداد Queue/Simulation/Statistics با توافق تیم. | REVIEW | [#13](https://github.com/sadrazolfi912/Projects-Data-structure/pull/13) |
| G02 | صدرا | R02 | راه‌اندازی build/test، مدل Pump و سناریوهای ورودی؛ تثبیت قرارداد پمپ با G01. | REVIEW | [#13](https://github.com/sadrazolfi912/Projects-Data-structure/pull/13) |
| G03 | علیرضا | G01 | صف دستی FIFO، ورود/خروج و تست ترتیب، صف خالی و ظرفیت در صورت نیاز. | REVIEW | [#13](https://github.com/sadrazolfi912/Projects-Data-structure/pull/13) |
| G04 | صدرا | G01,G02 | منطق شروع/پایان سوخت‌گیری و وضعیت پمپ؛ تست عدم خدمت هم‌زمان دو خودرو. | REVIEW | [#13](https://github.com/sadrazolfi912/Projects-Data-structure/pull/13) |
| G05 | علیرضا | G01,G03 | زمان‌بندی رویدادهای ورود/پایان و ساعت شبیه‌سازی قطعی؛ تست ترتیب رویدادهای هم‌زمان. | REVIEW | [#13](https://github.com/sadrazolfi912/Projects-Data-structure/pull/13) |
| G06 | صدرا | G03,G04,G05 | اتصال صف، پمپ‌ها و زمان‌بند؛ تخصیص خودرو، پایان شبیه‌سازی و حفظ تعداد خودروها. | REVIEW | [#13](https://github.com/sadrazolfi912/Projects-Data-structure/pull/13) |
| G07 | علیرضا | G03,G05 | نمایش صف، ورود/خروج و ساعت شبیه‌سازی از قرارداد snapshot؛ تست نمایش وضعیت صف. | REVIEW | [#13](https://github.com/sadrazolfi912/Projects-Data-structure/pull/13) |
| G08 | صدرا | G06,G07 | نمایش پمپ‌ها، کنترل اجرا و آمار انتظار/بهره‌وری؛ اتصال UI یا CLI مطابق توافق. | REVIEW | [#13](https://github.com/sadrazolfi912/Projects-Data-structure/pull/13) |
| G09 | علیرضا | G06,G07,G08 | تست FIFO و زمان‌بند و نمایش صف، تحلیل پیچیدگی و گزارش بخش‌های خود؛ رفع ایرادها. | REVIEW | [#13](https://github.com/sadrazolfi912/Projects-Data-structure/pull/13) |
| G10 | صدرا | G06,G08 | تست چند پمپ، پایان و تطبیق آمار، راهنمای اجرا و گزارش بخش‌های خود؛ رفع ایرادها. | REVIEW | [#13](https://github.com/sadrazolfi912/Projects-Data-structure/pull/13) |

صورت رسمی استاد در ورودی‌ها موجود نبود. وضعیت‌های جدول سابقهٔ مسئولیت و پذیرش کارها را در R03 حفظ می‌کنند. درخواست‌های ۱۳ تا ۱۹ ادغام شدند. [گزارش قرارداد ایستگاه](https://github.com/sadrazolfi912/Projects-Data-structure/issues/1) بسته شد. بازسازی رابط‌ها در [۱۷](https://github.com/sadrazolfi912/Projects-Data-structure/pull/17) و [۱۸](https://github.com/sadrazolfi912/Projects-Data-structure/pull/18) ثبت شده است. R06 ناسازگاری فایل‌های ادغام‌شده را اصلاح می‌کند. پذیرش مالک یا دانشگاه از این تاریخچه استنباط نمی‌شود.
