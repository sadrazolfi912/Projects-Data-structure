# پروژه‌های ساختمان داده

برای اجرای سه برنامهٔ این تحویل، [نسخهٔ یکپارچه](https://github.com/sadrazolfi912/Projects-Data-structure/tree/integration/r03-university) را بگیرید. شاخه‌های هر پروژه و مستندات جداگانه برای بازبینی ارائه شده‌اند.

| برنامه | کاربرد | کد آزموده‌شده | بازبینی |
|---|---|---|---|
| Maze | حل هزارتو با DFS و بازی دستی | [راهنما و اجرا](https://github.com/sadrazolfi912/Projects-Data-structure/tree/302eaf5f97b06b7a99363d96820d379debb1c4fe/Maze) | [#15](https://github.com/sadrazolfi912/Projects-Data-structure/pull/15) |
| H-Tree | هندسهٔ بازگشتی و رسم | [راهنما و اجرا](https://github.com/sadrazolfi912/Projects-Data-structure/tree/f731baeddb44fa7239b00b5da80b18c5aa38ae93/H-Tree) | [#14](https://github.com/sadrazolfi912/Projects-Data-structure/pull/14) |
| Gas-Station | صف چندپمپی و آمار | [راهنما و اجرا](https://github.com/sadrazolfi912/Projects-Data-structure/tree/cf38d4558f763ed07b3fbaed73cf05e8f6570ab3/Gas-Station) | [#13](https://github.com/sadrazolfi912/Projects-Data-structure/pull/13) |

در هر یک از پوشه‌های Maze، H-Tree و Gas-Station جداگانه کار کنید. برای اجرا به JDK 21 و Maven 3.9 یا جدیدتر و محیط گرافیکی نیاز دارید. در پوشهٔ همین پروژه فرمان‌های زیر را اجرا کنید. بار اول Maven کتابخانه‌های JavaFX و JUnit را دریافت می‌کند.

~~~shell
mvn clean verify
mvn javafx:run
~~~

فرمان اول آزمون‌ها را اجرا می‌کند. برای اجرای فقط آزمون‌های JUnit از `mvn test` استفاده کنید.

[تقسیم کار](TASKS.md) · [قراردادها](docs/R03/CONTRACTS.md) · [شواهد](docs/R03/VERIFY.md) · [یادداشت ارائه](docs/R03/PRESENTATION-FA.md) · [پرسش‌ها](docs/R03/QUESTIONS-FA.md)

گزارش‌های قبلی و بردهای پوشهٔ docs خارج از R03 سوابق تاریخی هستند. حساب sardardev0001 تغییرات تکمیلی این مرحله را با کمک هوش مصنوعی انجام داده است. مالکیت اولیه در TASKS محفوظ است.

صورت رسمی استاد در فایل‌ها و مخزن بررسی‌شده پیدا نشد. تفسیر پروژه‌ها بر اساس درخواست R03، جدول TASKS و نیازمندی‌های تیم است. تصمیم DFS درخواست مالک است. تأیید مشترک دامنه و قرارداد Issue #1، پذیرش دانشگاهی و تصمیم ادغام در main جداگانه باقی می‌مانند.
