# Freelook — Forge 1.21.4 port

Port of Celibistrial's Freelook (Fabric 1.2.5) to Forge 1.21.4 (Forge 54.x, Mojang mappings). Client-only. GPL-3.0.

## Build
1. Install JDK 21.
2. Drop in a Gradle wrapper (copy `gradlew`, `gradlew.bat`, `gradle/` from the Forge 1.21.4 MDK) or use system Gradle 8.8+.
3. `./gradlew build` -> `build/libs/freelook-forge-1.21.4-1.2.5.jar` into `.minecraft/mods`.

Dev run: `./gradlew runClient`.

Defaults: hold Left Alt = freelook, M = config menu (same as original).

## Сборка без установки (GitHub Actions)
1. Создайте пустой репозиторий на github.com, загрузите туда содержимое этой папки (включая `.github`).
2. Вкладка Actions -> build -> дождитесь зелёной галочки -> внизу Artifacts -> скачайте `freelook-forge-1.21.4`.
3. Внутри zip лежит jar -> в `.minecraft/mods`.

Клавиша по умолчанию — F5 (конфликтует с ванильным «Сменить вид»: в Настройки -> Управление перебиндите «Сменить вид» на другую клавишу).
