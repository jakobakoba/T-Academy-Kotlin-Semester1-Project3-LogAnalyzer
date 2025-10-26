# Kotlin-проект с использованием Gradle

## Структура проекта

Это типовой Kotlin-проект, который собирается с помощью инструмента автоматической сборки проектов [Gradle](https://gradle.org/).

Проект состоит из следующих директорий и файлов:

- [build.gradle.kts](./build.gradle.kts) – основной файл конфигурации проекта, в котором описаны зависимости, плагины и шаги по сборке
- [settings.gradle.kts](settings.gradle.kts) – файл, определяющий, какие модули включены в проект
- [src/](./src) – директория, которая содержит исходный код приложения и его тесты:
    - src/main/kotlin` – здесь находится основной код приложения на Kotlin
    - src/test/kotlin` – здесь находятся тесты приложения
- [gradlew](gradlew) и [gradlew.bat](gradlew.bat) – скрипты Gradle Wrapper для Unix и Windows, которые позволяют запускать команды Gradle без локальной установки
- [gradle/](gradle) – служебная директория Gradle, содержащая конфигурационные параметры сборщика
- [.editorconfig](/.editorconfig) – файл с описанием настроек форматирования кода. Обратите внимание, intelliJ IDEA использует для kotlin свой встроенный код-стиль.
- [.gitlab-ci.yml](.gitlab-ci.yml) – файл с описанием шагов сборки проекта в среде GitLab
- [.gitattributes](.gitattributes), [.gitignore](.gitignore) – служебные файлы для git, с описанием того, как обрабатывать различные файлы, и какие из них игнорировать

## Рекомендованные версии сборки
- Gradle: 9.0.0
- JDK: 24

## Начало работы

Для того чтобы собрать проект и проверить, что всё работает корректно, можно запустить из модального окна IDEA команду:

```shell
./gradlew build
```

Альтернативно можно в терминале из корня проекта выполнить следующие команды.

Для Unix (Linux, macOS, Cygwin, WSL):

```shell
./gradlew build
```

Для Windows:

```shell
gradlew.bat build
```

Для окончания сборки потребуется подождать какое-то время, пока Gradle скачает все необходимые зависимости, скомпилирует проект и прогонит базовый набор тестов.

В текущем примере реализован режим который должен на вход в качестве аргументов получить массив из двух строк. Для запуска с аргументами выполнить команду:

```shell
./gradlew run --args "string1 string2"
```

Если вы получили ошибку:

```shell
ERROR: Gradle version 9.0 is required. Current version is 7.6.
```

Значит, версия Gradle не соответствует требуемой. Убедитесь, что вы используете Gradle Wrapper (`./gradlew`), а не локальную установку.

Если вы получили ошибку:

```shell
Could not target platform: 'JVM: 24' using toolchain: 'JDK 17'.
```

Значит, версия установленного JDK ниже требуемой. Убедитесь, что у вас установлен **JDK 21**.

## Полезные команды Gradle

Запуск только компиляции основных классов:

```shell
./gradlew compileKotlin
```

Запуск тестов:

```shell
./gradlew test
```

Выполнение команды в конкретном модуле

```shell
./gradlew :module:test
./gradlew :module:build
```

Вывод дерева зависимостей проекта (полезно при отладке транзитивных зависимостей):

```shell
./gradlew dependencies
```

Вывод вспомогательной информации о любом плагине (вместо `compileKotlin` можно подставить интересующий вас плагин):

```shell
./gradlew help --task compileKotlin
```

Запуск линтера для проверки кода
```shell
./gradlew spotlessCheck
```

Запуск линтера для автоматического форматирования
```shell
./gradlew ./gradlew spotlessapply
```

Для запуска проверки покрытия кода тестами 
```shell
./gradlew jacocoTestReport
```

## Дополнительные материалы

- Документация по Gradle: [https://docs.gradle.org/](https://docs.gradle.org/)
- Поиск зависимостей и их версий: [https://mvnrepository.com/](https://mvnrepository.com/)
- Документация по Kotlin: [https://kotlinlang.org/docs/home.html](https://kotlinlang.org/docs/home.html)
- Документация по процессу автоматизированной сборки в среде GitLab: [https://docs.gitlab.com/ci/](https://docs.gitlab.com/ci/)
- Документация по git: [https://git-scm.com/doc](https://git-scm.com/doc)
- Kotlin API Reference: [https://kotlinlang.org/api/latest/jvm/stdlib/](https://kotlinlang.org/api/latest/jvm/stdlib/)  
