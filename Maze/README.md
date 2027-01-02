# Maze

در `Maze` هر خانه یک مختصات `Position(row,col)` با مبدأ صفر دارد. مقدار true در آرایهٔ دیوار یعنی خانه بسته است. مدل از آرایه کپی می‌گیرد. شروع و مقصد باید روی خانه‌های باز باشند. همسایه‌ها به ترتیب بالا، راست، پایین و چپ بررسی می‌شوند.

## ساخت و اجرا

برای اجرا به JDK 21 و Maven 3.9 یا جدیدتر و محیط گرافیکی نیاز دارید. در پوشهٔ همین پروژه فرمان‌های زیر را اجرا کنید. بار اول Maven کتابخانه‌های JavaFX و JUnit را دریافت می‌کند.

~~~shell
mvn clean verify
mvn javafx:run
~~~

فرمان اول آزمون‌ها را اجرا می‌کند. برای اجرای فقط آزمون‌های JUnit از `mvn test` استفاده کنید.

نقطهٔ ورود `ir.maze.Main` است. [راهنمای فنی، تحلیل هزینه و دمو](docs/PROJECT_REPORT_FA.md) و [تقسیم کار](../TASKS.md) را ببینید. تغییرات R03 را حساب sardardev0001 با کمک هوش مصنوعی انجام داده است. صورت رسمی استاد در دسترس نبود.

## تصاویر اجرا

![maze-DFS](screenshots/maze-DFS.png)

![maze-backtrack](screenshots/maze-backtrack.png)

![maze-manual](screenshots/maze-manual.png)
