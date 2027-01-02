# H-Tree Visualizer · R05

برنامهٔ JavaFX برای دیدن بازگشت، مختصات و تعداد پاره‌خط‌های درخت H. در پوشهٔ H-Tree با JDK 21 و Maven 3.9 یا جدیدتر اجرا کنید.

~~~shell
mvn clean verify
mvn javafx:run
~~~

نقطهٔ ورود application.HTreeApp است. در نخستین ساخت به وابستگی‌های Maven نیاز دارید. پس از آماده شدن مخزن محلی، هر دو دستور با گزینهٔ -o آفلاین اجرا می‌شوند.

با عمق ۴ و طول ۴۰۰، Generate H-Tree را بزنید. چرخ ماوس برای بزرگ‌نمایی و کشیدن بوم برای جابه‌جایی است. در تنظیمات می‌توانید تم، شبکه و محدودهٔ خروجی را تغییر دهید. نقشهٔ کوچک در بزرگ‌نمایی حداقل ۱۵۰٪ فعال است.

[گزارش فارسی](docs/PROJECT_REPORT_FA.md) · [آزمون‌ها و بازتولید](docs/R05.md) · [هشت نما](screenshots/r05) · [نمونهٔ PNG](examples/r05/depth-4.png) · [نمونهٔ SVG](examples/r05/depth-4.svg) · [تقسیم کار](../TASKS.md)

![درخت عمق چهار](screenshots/r05/04-depth-04-light.png)

![نمای بزرگ‌شده](screenshots/r05/06-zoomed-350-percent.png)

![تم تیره](screenshots/r05/08-depth-04-dark.png)

[نسخهٔ پیشین](screenshots/tree-4.png) در تاریخچه محفوظ است. پیاده‌سازی R05 با حساب sardardev0001 و کمک هوش مصنوعی انجام شد.
