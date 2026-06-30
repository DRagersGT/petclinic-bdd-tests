@echo off
cd /d "%~dp0"
echo ========================================
echo  PetClinic BDD Tests Runner
echo ========================================
echo.
echo  Убедитесь, что сервис PetClinic запущен!
echo  http://localhost:9966/petclinic/api
echo.
echo  Запуск Cucumber тестов...
echo.
mvn clean test
echo.
echo ========================================
if errorlevel 1 (
    echo  ❌ ТЕСТЫ ЗАВЕРШИЛИСЬ С ОШИБКАМИ!
) else (
    echo  ✅ ТЕСТЫ ПРОШЛИ УСПЕШНО!
)
echo  📄 Отчёт: target/cucumber-reports.html
echo ========================================
pause