# Shadow Arsenal — Minecraft Forge 1.20.1

Полный готовый проект мода со всеми исправлениями, 3D `.obj` моделями, рецептами крафта и автосборкой `.jar`.

## Способ 1: Сборка готового .jar БЕЗ установки Java (GitHub Actions)
1. Создайте бесплатный репозиторий на github.com и загрузите туда распакованные файлы из этого архива (включая папку `.github/workflows/build.yml`).
2. Откройте вкладку **Actions** → выберите **Build Forge 1.20.1 Mod (.jar)** → нажмите **Run workflow**.
3. Через ~2 минуты скачайте готовый `shadowarsenal-forge-1.20.1-1.2.0.jar` из раздела **Artifacts**.
4. Поместите `.jar` в `.minecraft/mods/` с установленным **Forge 1.20.1-47.2.0**.

## Способ 2: Локальная сборка на ПК
- **Windows**: установите JDK 17 + Gradle 8.1.1 и дважды кликните `build.bat`.
- **Linux/macOS**: выполните `chmod +x build.sh && ./build.sh`.
- Готовый файл появится в `build/libs/shadowarsenal-forge-1.20.1-1.2.0.jar`.
