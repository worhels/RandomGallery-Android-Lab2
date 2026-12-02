# Android Architecture Components та MVVM

## LifecycleOwner

`LifecycleOwner` представляє Activity, Fragment чи інший об'єкт із життєвим циклом. Спостерігачі можуть враховувати, чи екран активний, і припиняти непотрібне оновлення UI після його зупинки.

## LifecycleObserver

`LifecycleObserver` реагує на події власника і дає змогу винести lifecycle-залежну роботу з Activity. Він корисний для централізованого керування початком і завершенням підписок або ресурсів.

## ViewModel

`ViewModel` зберігає UI-стан при конфігураційних змінах, зокрема повороті. Він не має утримувати Activity, Fragment View чи інші об'єкти екрана. Стійкіші дані надає Repository.

## LiveData та MutableLiveData

`LiveData<T>` публікує спостережувані значення активним власникам життєвого циклу. `MutableLiveData<T>` додає методи зміни значення і зазвичай залишається всередині ViewModel; View отримує лише `LiveData<T>`.

## MVVM

View відображає стан і передає дії у ViewModel. ViewModel координує роботу Repository і публікує оновлення через LiveData. LifecycleOwner обмежує доставку даних періодом активності екрана. Repository ізолює джерела даних від UI.

## Retained fragments і ViewModel

Retained Fragment може зберігати ExecutorService, Future та результат задачі під час повороту. Після пересоздання Activity знаходить retained fragments за тегом і підписується знову. Це відповідає методичці, але вимагає вручну відписувати старі Activity та View.

ViewModel має спеціальну роль власника UI-стану; LiveData автоматично враховує lifecycle підписника. Повний перехід проєкту на MVVM умовою роботи не був.

## Фактичне використання

- **RandomGallery:** застосовує `TaskManagerFragment` і `TaskResultsFragment` із `setRetainInstance(true)`, `ExecutorService`, `Future` та `TaskSubject`. ViewModel, LiveData і MutableLiveData теоретично розглянуті, але не застосовані.
- **SavingsCalculator:** застосовує процесний `CalculationRepository`, `SavingsCalculationExecutor`, `Handler` та `CalculationObserver`; Activity підписується в `onStart()` і відписується в `onStop()`. Нові ViewModel/LiveData/MutableLiveData не застосовані.
- Activity та Fragment є `LifecycleOwner` через AndroidX, але лабораторна логіка не використовує AAC для зберігання задач чи доставки результатів.

Поточний AndroidX Fragment API підтримує `setRetainInstance(true)`, тому RandomGallery використовує retained fragments, як рекомендує методичка. Перехід на ViewModel не потрібен.
