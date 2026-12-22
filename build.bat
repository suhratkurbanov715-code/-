@echo off
chcp 65001 >nul
echo === Сборка Shadow Arsenal Forge 1.20.1 (.jar) ===
where java >nul 2>nul
if errorlevel 1 (
    echo [Ошибка] Не найден Java 17 (JDK 17). Установите Eclipse Temurin 17.
    pause
    exit /b 1
)
where gradle >nul 2>nul
if errorlevel 1 (
    echo [Ошибка] Не найден Gradle. Установите Gradle 8.1.1 или используйте GitHub Actions (.github/workflows/build.yml).
    pause
    exit /b 1
)
call gradle build --no-daemon
if errorlevel 1 (
    echo [Ошибка] Сборка завершилась с ошибкой.
    pause
    exit /b 1
)
echo.
echo Готово! Ваш мод лежит в папке: build\libs\shadowarsenal-forge-1.20.1-1.2.0.jar
explorer build\libs
pause
