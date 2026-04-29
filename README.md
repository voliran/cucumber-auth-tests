# Cucumber + Maven (Java): автотесты авторизации/регистрации

Учебный проект на **Java 17 + Maven + Cucumber (JUnit Platform Engine)** с примером BDD-сценариев для **регистрации, входа и выхода пользователя**.

В проекте:
- **Feature-файлы (Gherkin)**: `src/test/resources/features/`
- **Step definitions (glue)**: `src/test/java/steps/`
- **JUnit Suite раннер**: `src/test/java/runner/TestRunner.java`
- **Отчёты Cucumber**: `target/cucumber-reports/` (HTML и JSON)
- **Assertions**: AssertJ

## Требования

- **JDK 17**
- Maven Wrapper (`./mvnw`) уже в репозитории

## Запуск тестов

```bash
./mvnw test
```

После прогона отчёты будут здесь:
- `target/cucumber-reports/cucumber.html`
- `target/cucumber-reports/cucumber.json`

## Что именно запускается

Запуск настраивается в `runner/TestRunner.java`:
- выбираются фичи из classpath-ресурса `features` (то есть из `src/test/resources/features/`)
- glue-пакет: `steps`
- плагины: `pretty` + генерация HTML/JSON отчётов в `target/`

## Фильтрация по тегам

В `auth.feature` используются теги вроде `@smoke`, `@positive`, `@negative`, `@regression`.

Так как запуск идёт через JUnit Platform Suite, можно фильтровать через параметры Maven (JUnit5 Tag Expression):

```bash
./mvnw test -Dgroups="smoke" -DexcludedGroups="negative"
```

Примеры выражений:
- только smoke: `-Dgroups="smoke"`
- smoke или regression: `-Dgroups="smoke | regression"`
- исключить negative: `-DexcludedGroups="negative"`

## Как добавить новый сценарий

1) Создай новый `.feature` файл в `src/test/resources/features/`.
2) Добавь шаги в существующий класс `src/test/java/steps/AuthSteps.java` или создай новый класс в пакете `steps`.
3) Запусти `./mvnw test` и проверь отчёт.

## Структура проекта

```text
src/
  main/java/com/example/project/
  test/java/
    runner/TestRunner.java
    steps/AuthSteps.java
    service/AuthService.java
  test/resources/features/
    auth.feature
```
