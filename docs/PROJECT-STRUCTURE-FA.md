# نقشهٔ سورس و اجرای سه پروژه

## ریشه و ساخت

هر پروژه مستقل است. در ریشه pom مشترک وجود ندارد. README مسیرها، TASKS واگذاری و معیارها، CONTRIBUTING قواعد بازبینی و docs/TEAM_PLAN ترتیب همکاری را توضیح می‌دهند. STARTER_VALIDATION گزارش تاریخی اسکلت است. پوشهٔ .github شامل قالب PR و گردش‌کار maze-ci.yml برای اجرای Maven verify در Maze روی Java 21 است. .gitattributes قواعد پایان سطر و .gitignore خروجی‌ها و تنظیمات محیطی را کنترل می‌کند.

در هر پروژه، src/main برای منطق برنامه، src/test برای آزمون‌ها، docs برای مستندات، docs/diagrams برای نمودارها، examples برای نمونه، screenshots برای عکس و scripts برای ابزارهای اجراست. فایل .gitkeep فقط پوشهٔ خالی را در Git حفظ می‌کند. فایل package-info.java به‌تنهایی منطق اجرایی ندارد. پوشهٔ target خروجی تولیدی Maven است. classes و test-classes، گزارش surefire-reports و JAR از سورس ساخته می‌شوند. آن‌ها را ویرایش یا commit نکنید. target/audit-* در ریشه هم فقط محل اجرای ایزولهٔ آزمون‌هاست.

## Maze

کد واقعی در Maze/src/main/java/ir/maze است. [معماری فارسی](../Maze/docs/ARCHITECTURE-FA.md) مسئولیت همهٔ کلاس‌های بسته‌های model، generator، algorithm، datastructure، service، controller، view، storage و ورودی Main و MazeApplication را شرح می‌دهد.

- pom.xml با release 21 کامپایل می‌کند. javafx-controls و javafx-fxml نسخهٔ 21.0.2 کنترل‌ها و بارگذاری FXML را فراهم می‌کنند. graphics و base وابستگی‌های انتقالی JavaFX هستند. junit-jupiter نسخهٔ 5.10.2 فقط برای آزمون است. compiler نسخهٔ 3.13.0، surefire نسخهٔ 3.2.5 و javafx-maven-plugin نسخهٔ 0.0.8 به ترتیب ساخت، اجرای تست و اجرای Main را انجام می‌دهند.
- در src/main/resources/ir/maze، فایل fxml/main.fxml چیدمان و اتصال رویداد و css/main.css ظاهر را تعیین می‌کند. fonts، i18n، icons، images و sounds در این شاخه جای رزرو هستند. فایل متنی examples/sample-maze.txt ورودی اجرایی نیست. maze-42.json نمونهٔ صادرات است.
- در src/test/java/ir/maze، کلاس model/MazeTest قرارداد ورودی، CoreTest پشته و DFS و مولد، WeightedTest هزینه‌ها، ExportTest قالب JSON، ContractTest هیپ و مرزها و ReplayTest وضعیت و اعتبار حرکت را می‌سنجند. fixtures زیر src/test/resources محل داده‌های تست است.
- scripts/build و scripts/run نسخه‌های PowerShell و sh دارند. [راهنمای کاربر](../Maze/docs/USER-GUIDE-FA.md) دستورات مستقیم را دارد.

## H-Tree

روی develop/h-tree فقط اسکلت موجود است. model و algorithm برای مدل و هندسه، generator برای بازگشت، renderer برای رسم و application برای ورودی رزرو شده‌اند. پوشهٔ Source در بستهٔ جداگانهٔ Alireza-DS محل واقعی کد پیشنهادی است. مسیر آن H-Tree/src/main/java/ir/htree است.

| کلاس | نقش |
|---|---|
| Point | مختصات متناهی دوبعدی |
| Segment | دو انتهای غیرتهی یک خط |
| Geometry | اعتبار طول، ساخت سه خط و چهار مرکز فرزند با نصف طول |
| SvgRenderer | یافتن محدوده، مقیاس همسان و تولید متن SVG با حاشیه |
| GeometryTest | تقارن، مقیاس و ورودی نامعتبر |

در قرارداد پیشنهادی، عمق صفر بدون خط و عمق یک شامل H ریشه است. نمونهٔ دو سطحی Preview از فراخوانی دستی children استفاده می‌کند. بازگشت، محدودیت مصرف و برنامهٔ مستقل وجود ندارد.

## Gas-Station

روی develop/gas-station پوشه‌های model، datastructure، service، simulation، presentation و application به ترتیب برای داده، ساختمان داده، خدمت پمپ، شبیه‌ساز، نمایش و نقطهٔ ورود رزرو شده‌اند. دو منبع مستقل را از هم جدا نگه دارید.

در Alireza-DS/Source/Gas-Station/src/main/java/ir/gas کلاس‌های زیر وجود دارند.

| کلاس | نقش |
|---|---|
| Vehicle، Event | خودرو با شناسهٔ صحیح و زمان‌های long، رویداد ورود و پایان با کنترل سرریز |
| Queue، Fifo | قرارداد صف و پیاده‌سازی گره‌ای با سر و انتها، تصویر ثابت و Optional برای صف خالی |
| Scheduler | تقویم مرتب TreeMap، دسته‌بندی EnumMap و تقدم پایان بر ورود در یک زمان |
| Pump | رابط پمپ با رویداد پایان مورد انتظار |
| Simulation | قرارداد step و snapshot، رکوردهای Snapshot و Statistics برای وضعیت ثابت، میانگین انتظار و بهره‌وری |
| QueueView، GasTest | نمایش متنی زمان و صف و آزمون صف، زمان، اعتبارسنجی و نمایش |

روی feature/sadra-tasks در Gas-Station/src/main/model کلاس Pump با شناسهٔ متنی خودرو و زمان double و در src/test/model کلاس PumpTest قرار دارد. POM از ریشه‌های src/main و src/test، Java 21، JUnit 5.11.4، compiler 3.13.0 و surefire 3.5.2 استفاده می‌کند. این کلاس رابط ir.gas.Pump را پیاده نمی‌کند. هیچ‌یک به تنهایی شبیه‌ساز کامل نیست.

## بستهٔ تحویل و ممیزی

START-FA.md راهنمای بسته، Required و Optional مجموعهٔ patch، Source تصویر سورس و Evidence شواهد پیشین هستند. docs/checks در بسته شامل Preview.java برای نمایش نمونه، deps.sh برای وابستگی‌ها، check.sh برای آزمون لینوکس و links.py برای بررسی پیوندهاست. Preview به رابط قبلی Maze وابسته است. آن را روی شاخهٔ جدید کپی نکنید. [اسکریپت ممیزی](check-components.ps1) تنها کپی‌های آزمایشی H و G را با تنظیمات JUnit اجرا می‌کند. از JavaFX یا کلاس‌های Maze در آن دو استفاده نمی‌شود.
