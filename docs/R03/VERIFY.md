# بازآزمایی تحویل

از commit یکپارچهٔ کد `9ce4ffa50fd7f8cde9d02bbe264a7f21c1a77df4` با git clone --no-local یک کپی مستقل تهیه شد. در Windows 11 با Temurin 21.0.13 و Maven 3.10.0 فرمان `mvn clean verify` برای هر پروژه از کش محلی اجرا شد. هر سه درخت پروژه با نسخه‌های زیر یکسان‌اند. بررسی‌های JavaFX در اجرای جداگانه روی هر شاخه انجام شده‌اند.

| برنامه | SHA | JUnit | JavaFX |
|---|---|---:|---:|
| Gas-Station | cf38d4558f763ed07b3fbaed73cf05e8f6570ab3 | 48 | 14 |
| H-Tree | f731baeddb44fa7239b00b5da80b18c5aa38ae93 | 21 | 11 |
| Maze | 302eaf5f97b06b7a99363d96820d379debb1c4fe | 25 | 20 |

شکست و آزمون ردشده در این اجراها صفر است. [آزمون رابط](SceneCheck.java) کلاس واقعی Application را روی Stage اجرا می‌کند. دستورهای زیر را در PowerShell از ریشهٔ کپی یکپارچه پس از ساخت اجرا کنید. در صورت استفاده از کش دیگر متغیر repo را عوض کنید.

~~~powershell
$repo = Join-Path $HOME '.m2/repository'
$shots = Join-Path $PWD 'target/screenshots'
New-Item -ItemType Directory -Force $shots, (Join-Path $PWD 'target/demonstrations') | Out-Null
$fx = (Get-ChildItem "$repo/org/openjfx" -Recurse -Filter '*21.0.6-win.jar').FullName -join ';'
java --module-path "$fx" --add-modules javafx.controls -cp H-Tree/target/classes docs/R03/SceneCheck.java application.HTreeApp "$shots"
java --module-path "$fx" --add-modules javafx.controls -cp Gas-Station/target/classes docs/R03/SceneCheck.java application.StationApp "$shots"
$fx = (Get-ChildItem "$repo/org/openjfx" -Recurse -Filter '*21.0.2-win.jar').FullName -join ';'
$json = (Get-ChildItem "$repo/com/fasterxml/jackson/core" -Recurse -Filter '*2.17.0.jar').FullName -join ';'
java --module-path "$fx" --add-modules javafx.controls,javafx.fxml -cp "Maze/target/classes;$json" docs/R03/SceneCheck.java ir.maze.MazeApplication "$shots"
~~~

برای بازبینی، در شبکهٔ ۱۵ در ۲۷ با بذر ۴۲ طول مسیر ۶۴، در عمق هفت تعداد خطوط ۱۶۳۸۳ و در ایستگاه پیش‌فرض زمان پایان ۸ ثانیه است. [سناریوهای ارائه](PRESENTATION-FA.md) را اجرا کنید. پیش از تحویل رسمی، صورت استاد و تأیید تیم را با [دامنه](CONTRACTS.md) تطبیق دهید.
