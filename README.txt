Outline Shine (Fabric 1.21.1)
Сборка: установи JDK 21, в папке проекта выполни:  gradle build   (нужен Gradle 8.8+)
или открой папку в IntelliJ IDEA -> Gradle -> build.
Готовый мод: build/libs/outlineshine-1.0.0.jar  -> в папку mods (нужен Fabric API).
Настройки цвета/скорости/свечения: константы вверху OutlineShineClient.java

Сборка без установки Java/Gradle (GitHub Actions):
1) Создай репозиторий на github.com и загрузи в него все файлы проекта (вместе с папкой .github).
2) Вкладка Actions -> дождись зелёной галочки у workflow "build".
3) Открой запуск -> внизу Artifacts -> скачай outlineshine-jar (внутри будет .jar).
