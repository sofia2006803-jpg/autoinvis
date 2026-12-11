КАК ПОЛУЧИТЬ ГОТОВЫЙ МОД (без установки Java и программ)

1. Зарегистрируйтесь на https://github.com (бесплатно).
2. Нажмите "+" справа вверху -> New repository. Название: autoinvis. Create repository.
3. На странице нового репозитория нажмите ссылку "uploading an existing file".
4. Распакуйте этот архив. Выделите ВСЁ внутри папки (включая папки .github, gradle, src
   и файлы gradlew, build.gradle и т.д.) и перетащите в окно браузера.
5. Дождитесь загрузки и нажмите Commit changes.
6. Откройте вкладку Actions. Через 2-5 минут появится зелёная галочка у "build".
7. Откройте этот запуск, внизу в разделе Artifacts скачайте "Artifacts".
   Внутри архива файл autoinvis-1.0.0.jar - это и есть мод
   (файл с "sources" в названии не нужен).
8. Положите jar в папку mods (Win+R -> %appdata%\.minecraft\mods)
   вместе с Fabric API. Нужен Fabric Loader для 1.21.11.
