# Проверки каталога книг и Wikipedia

Для веба взял [Books to Scrape](https://books.toscrape.com/). В каталоге длинные названия обрезаются, поэтому в тесте беру полное название из `title` ссылки и сверяю его с заголовком в карточке. Заодно сравниваю цены.

На Android проверяю поиск в официальном приложении Wikipedia. Например, по запросу `Saturn` в выдачу попадает и `Saturn V`. Тест выбирает точное совпадение и читает заголовок уже в открытой статье.

## Сайт

Нужны JDK 17 или новее, Maven, Chrome и интернет. Команды Maven запускайте из корня проекта.

```bash
mvn test
```

По умолчанию Chrome работает без окна. Если хотите увидеть действия теста, запустите `mvn test -Dheadless=false`. ChromeDriver подберёт Selenium Manager. Если драйвер уже есть в PATH, проверьте, что его версия подходит к Chrome.

В группе `web` проверяю, что на первой странице нет дублей, в категориях лежат нужные книги, а после перехода на вторую страницу и обратно порядок книг сохраняется. Из карточки возвращаюсь в раздел по хлебным крошкам и сравниваю список с исходным. Категории Travel и Poetry идут через `DataProvider`, поэтому в отчёте будет шесть проверок.

## Wikipedia на Android

Используйте отдельный эмулятор с английским интерфейсом и доступом в интернет. **Перед каждым тестом Appium очищает данные Wikipedia.** Физические телефоны я исключил из запуска.

В Android Studio через SDK Manager установите Platform-Tools, Build-Tools и Android Emulator. В Device Manager создайте и запустите эмулятор Android 14 (API 34). Задайте `JAVA_HOME` и `ANDROID_HOME`, добавьте каталог `platform-tools` из SDK в PATH.

Установите Node.js 24 с npm. В первом терминале установите Appium и запустите сервер. Драйвер достаточно установить один раз.

```bash
npm install --prefix "$HOME/.appium-local" appium@4.1.0
export PATH="$HOME/.appium-local/node_modules/.bin:$PATH"
appium driver install uiautomator2@10.8.7
appium --address 127.0.0.1 --port 4723
```

Скачайте [APK из архива Wikimedia](https://releases.wikimedia.org/mobile/android/wikipedia/stable/wikipedia-50626-r-2026-12-16.apk). Во втором терминале проверьте номер устройства через `adb devices`. Если он отличается от `emulator-5554`, подставьте его в обе команды ниже.

```bash
adb -s emulator-5554 install -r "$HOME/Downloads/wikipedia-50626-r-2026-12-16.apk"
mvn test -Dgroups=mobile -Dandroid.udid=emulator-5554
```

В команде `adb install` укажите путь к скачанному APK. Открывать приложение вручную не нужно. Тесты сами проходят стартовые экраны. Кроме статьи Saturn, проверяю пустую историю чтения, сообщение `No results` и недавние запросы. После нажатия на крестик строка очищается, а запрос остаётся в списке.

## Общий прогон

```bash
mvn test -Dgroups=web,mobile
```

Настройки лежат в [config.properties](src/test/resources/config.properties). Любой параметр можно передать через `-D`. Например, если Appium слушает другой порт, запустите `mvn test -Dgroups=mobile -Dappium.url=http://127.0.0.1:4725`. На ожидание элемента отвёл 20 секунд. Для медленного соединения можно задать `-Dtimeout.seconds=40`.

Проверил на Linux с JDK 21, Maven 3.8.7 и Chrome 155. На эмуляторе стояли Android 14 (x86_64, 1080x1920) и Wikipedia 50626-r-2026-12-16. Версии Selenium, Appium Java Client и TestNG указал в [pom.xml](pom.xml).

Отчёт TestNG открывается в браузере из `target/surefire-reports/index.html`. В [примере отчёта](docs/testng.html) прошли все 10 проверок за 69 секунд. Скачайте HTML и откройте его в браузере, чтобы посмотреть время по каждому тесту.
