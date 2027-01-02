# H-Tree Visualizer · R05

`HTreeApp` از `Drawing` و `HTreeController` برای فراخوانی `HTreeGenerator` استفاده می‌کند. در هر H با مرکز (x,y) و طول L، خط افقی از x−L/2 تا x+L/2 روی y است. دو خط عمودی در دو سر آن بین y−L/2 و y+L/2 رسم می‌شوند. محور y به پایین افزایش می‌یابد. Point، Segment و HShape تغییرناپذیرند.

## ساخت و اجرا

برای اجرا به JDK 21 و Maven 3.9 یا جدیدتر و محیط گرافیکی نیاز دارید. در پوشهٔ همین پروژه فرمان‌های زیر را اجرا کنید. بار اول Maven کتابخانه‌های JavaFX و JUnit را دریافت می‌کند.

~~~shell
mvn clean verify
mvn javafx:run
~~~

فرمان اول آزمون‌ها را اجرا می‌کند. برای اجرای فقط آزمون‌های JUnit از `mvn test` استفاده کنید.

نقطهٔ ورود `application.HTreeApp` است. [راهنمای فنی، تحلیل هزینه و دمو](docs/PROJECT_REPORT_FA.md) و [تقسیم کار](../TASKS.md) را ببینید. تغییرات R03 را حساب sardardev0001 با کمک هوش مصنوعی انجام داده است. صورت رسمی استاد در دسترس نبود.

## تصاویر اجرا

![tree-2](screenshots/tree-2.png)

![tree-4](screenshots/tree-4.png)

![tree-7](screenshots/tree-7.png)

![tree-invalid](screenshots/tree-invalid.png)
