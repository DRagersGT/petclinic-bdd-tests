# PetClinic BDD Tests (Cucumber + RestAssured)

BDD-автотесты для REST API PetClinic.

## Требования
- Java 11+
- Maven
- Git

## Структура проекта
- `docs/petclinic_visits_spec.feature` – **BDD-спецификация** (первая часть задания).  
  Содержит сценарии на языке Gherkin с использованием `Предыстории` и параметров.
- `src/test/resources/features/petclinic_visits.feature` – **исполняемый файл** для Cucumber (вторая часть).  
  Адаптирован для автоматизации (без `Background`, простые шаги).
- `src/test/java/` – реализация шагов (`PetClinicSteps.java`), раннер (`TestRunner.java`) и хуки (`Hooks.java`).
- `run-tests.bat` – скрипт для быстрого запуска тестов.

## Подготовка
1. Запустите сервис PetClinic:
   ```bash
   git clone https://github.com/spring-petclinic/spring-petclinic-rest.git
   cd spring-petclinic-rest
   mvn spring-boot:run
(держите эту консоль открытой)

В другой консоли выполните тесты:

      cd petclinic-bdd-tests
      mvn clean test
   
### Быстрый запуск
Дважды кликните по run-tests.bat.

## Отчёт
После запуска HTML-отчёт будет доступен по пути:
target/cucumber-reports.html      
