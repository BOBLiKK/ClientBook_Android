# MVI refactor notes

Проект был переделан под MVI-подход по примеру из lecture recording.

## Что изменено

Добавлены новые слои:

- `di/AppContainer.kt` — ручной DI-контейнер, создаёт storage, repository/interactor и ViewModel factories.
- `domain/ClientBookInteractor.kt` — бизнес-действия приложения: загрузка клиентов, сохранение, удаление, обновление категорий.
- `viewmodel/*Contract.kt` — MVI-контракты экранов: `Intent`, `State`, `Effect`.
- `viewmodel/*Reducer.kt` — чистые функции, которые создают новый immutable `State`.

## Основной MVI-поток

```text
User action
    -> Intent
        -> ViewModel
            -> Interactor
                -> Repository / Storage
            -> Reducer
        -> State
    -> Activity renders UI
```

## Экран списка клиентов

`MainActivity` больше не вызывает repository напрямую. Она только:

- отправляет `ClientListContract.Intent` во ViewModel;
- подписывается на `state` и вызывает `render(state)`;
- подписывается на `effect` и выполняет одноразовые события: navigation/toast.

## Экран формы клиента

`EditClientActivity` отправляет во ViewModel:

- `LoadForm`;
- `SaveClicked(...)`;
- `DeleteClicked`;
- `BackClicked` / `CancelClicked`.

ViewModel валидирует имя, сохраняет/удаляет клиента через interactor и отправляет `Effect`.

## Экран категорий

`CategoryListActivity` теперь работает через:

- `CategoryContract.Intent`;
- `CategoryContract.State`;
- `CategoryContract.Effect`.

## Что можно сказать при сдаче

The Customers List project was refactored according to the MVI architecture. Activities no longer contain business logic. They send user actions as Intents, render immutable State, and handle one-time Effects such as navigation and Toast messages. ViewModels process Intents, call the Interactor, and update State through Reducers. Data access remains isolated behind Repository and Storage.
