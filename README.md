# Автотесты веб-сайта и Android-приложения

Итоговый проект по курсу «Тестирование сервисов и приложений». Веб-тесты проверяют учебный магазин [SauceDemo](https://www.saucedemo.com/), мобильные — официальное приложение Wikipedia. В тестах нет реальных учётных записей или платёжных данных.

## Сценарии

| Набор | Сценарий | Ожидаемый результат |
| --- | --- | --- |
| Selenium | Вход под учебным пользователем | Открывается каталог товаров |
| Selenium | Вход с неверным паролем | Появляется сообщение об ошибке |
| Selenium | Добавление товара в корзину | В корзине появляется нужный товар |
| Selenium | Сортировка каталога по цене | Все цены остаются на странице и идут от меньшей к большей |
| Appium | Поиск и открытие статьи | Заголовок соответствует выбранному результату |
| Appium | Прокрутка статьи | Появляется нужный раздел |
| Appium | Поиск без совпадений | Приложение показывает «No results» |

## Веб-тесты

Нужны JDK 21, Maven 3.9+, Google Chrome и доступ в интернет. Selenium Manager подбирает ChromeDriver, если его путь не задан. По умолчанию браузер работает без окна.

```bash
mvn -B -f web/pom.xml test
```

Чтобы увидеть браузер, добавьте `-Dheadless=false`. Если Chrome или ChromeDriver установлены нестандартно, укажите `-Dchrome.binary=/путь/к/chrome` или `-Dwebdriver.chrome.driver=/путь/к/chromedriver`.

## Мобильные тесты

Нужны JDK 21, Maven 3.9+, Node.js 24.15+, Android SDK с `adb` и запущенный эмулятор x86_64 с английским системным языком. Рабочий процесс CI настроен на Android API 35. Во время тестов нужен интернет: поисковые запросы идут в настоящее приложение, а не в заглушку.

1. Установите Appium и драйвер:

   ```bash
   npm install -g appium@4.1.0
   appium driver install uiautomator2@10.8.6
   ```

2. Скачайте [официальный APK Wikipedia, сборка 50625](https://releases.wikimedia.org/mobile/android/wikipedia/stable/wikipedia-50625-r-2026-12-14.apk). Убедитесь, что `adb devices` показывает запущенный эмулятор в состоянии `device`.

3. Запустите Appium (оставьте его работающим), затем выполните команду Maven из другого терминала:

   ```bash
   appium --address 127.0.0.1 --port 4723
   ```

   ```bash
   export APPIUM_URL=http://127.0.0.1:4723
   export WIKIPEDIA_APK=/абсолютный/путь/к/wikipedia-50625-r-2026-12-14.apk
   mvn -B -f mobile/pom.xml test
   ```

   Для диагностики можно запустить только поиск: добавьте `-Dtest=WikipediaAndroidTest#searchOpensExactArticle`. Если подключено несколько устройств, укажите `ANDROID_SERIAL` из `adb devices`.

## GitHub Actions

Рабочий процесс `.github/workflows/ui-tests.yml` запускает веб- и Android-наборы отдельными заданиями. В Android-задании отдельно видны загрузка официального APK, установка приложения и запуск тестов. APK не хранится в Git. Для каждого набора Maven сохраняет отчёты в `target/surefire-reports`; GitHub Actions прикладывает их как артефакты. При сбое мобильного задания сохраните также лог Appium и `logcat` из `mobile/target/diagnostics`.

## Проверка сборки

[На Android API 35 в GitHub Actions](https://github.com/fladx/skillfactory-ui-tests/actions/runs/51826024442/job/160223679431) прошли все три мобильных сценария, без пропусков. Свежие результаты Chrome и Android доступны в разделе [Actions](https://github.com/fladx/skillfactory-ui-tests/actions).
