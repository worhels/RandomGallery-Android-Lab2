# RandomGallery — лабораторна робота №3

Навчальний застосунок з дисципліни «Програмування мобільних пристроїв». Java/XML проєкт зберігає бібліотеку `randomgallery-client-2.0.jar`, `PicsumGallerySource`, `GalleryStorageImpl`, локальні фотографії та перегляд зображень.

## Багатопоточність

`MainActivity` запускає `CheckUpdatesTask` під час відкриття. `GalleryFragment` запускає `SyncTask` після явної дії користувача. Обидві задачі виконуються через один `ExecutorService` із `Executors.newSingleThreadExecutor()` у retained `TaskManagerFragment`; це забезпечує послідовне виконання та захист від повторного запуску синхронізації. Стан результатів утримує retained `TaskResultsFragment`, тому поворот екрана перепідписує Activity на ту саму задачу без повторного запуску.

`TaskSubject<T>` передає `Result<T>` підписникам на головному потоці через `Handler(Looper.getMainLooper())`. `SyncTask` передає реальний callback бібліотеки до індикатора і відсотка прогресу. Скасування викликає `Future.cancel(true)`. Синхронізація через звичайний ExecutorService не продовжується після завершення процесу Android.

## Збірка й перевірка

Потрібні Android SDK 37, Java 11+ та доступ до мережі для Picsum.

```powershell
.\gradlew.bat assembleDebug
.\gradlew.bat testDebugUnitTest
.\gradlew.bat connectedDebugAndroidTest
```

Фактичні матеріали лабораторної №3 зберігаються у `evidence/lab3/`. Теоретичне порівняння retained fragments та Android Architecture Components/MVVM — у `docs/lab3_architecture.md`.
