# ClientBook — индивидуальный Android-проект

ClientBook — Kotlin Android-приложение для управления клиентами. Логика сделана близко к практическому примеру: список клиентов, переход по клику на экран редактирования, добавление, удаление, категории и левое Navigation Drawer меню.

## Что реализовано

- Kotlin + Android Studio project.
- XML Views, AppCompat, Material Components.
- Минимум два экрана: Clients, Add/Edit Client, плюс Categories и About.
- Toolbar на каждом экране.
- Navigation Drawer слева.
- Edge-to-Edge включён через `enableEdgeToEdge()`.
- Поддержка portrait/landscape за счёт адаптивных XML-разметок, ViewModel и persistent storage.
- RecyclerView + ListAdapter + DiffUtil.
- CRUD для клиентов:
  - Create: кнопка `+ Add client`.
  - Read: список клиентов и открытие клиента по клику.
  - Update: экран редактирования клиента.
  - Delete: кнопка Delete в списке и на экране редактирования.
- Два фиксированных типа клиента:
  - `INDIVIDUAL`
  - `COMPANY`
- Тип выбирается только при создании. При редактировании RadioButton disabled.
- Категории клиентов:
  - REGULAR
  - PREMIUM
  - VIP
- Категории можно редактировать на экране Categories.
- Данные сохраняются в SharedPreferences в JSON-формате. После закрытия приложения через task manager клиенты и категории остаются.

## Архитектура и паттерны

- MVVM:
  - Activity = UI layer.
  - ViewModel = состояние экрана и вызов бизнес-логики.
  - Repository = единая точка работы с данными.
- Repository pattern:
  - `ClientRepository` скрывает источник данных от UI.
- Singleton:
  - `ClientRepository` сделан как `object`.
- Storage abstraction:
  - `ClientStorage` — интерфейс.
  - `SharedPreferencesClientStorage` — реализация.
- Adapter pattern:
  - `ClientAdapter`, `CategoryAdapter`.
- ListAdapter + DiffUtil:
  - список обновляется не через ручной `notifyDataSetChanged()`, а через сравнение старого и нового списка.
- Factory pattern:
  - `ClientFormViewModel.Factory` создаёт ViewModel с `clientId`.

## Структура классов

```text
com.example.clientbook
├── ClientBookApplication.kt
├── model
│   ├── Client.kt
│   ├── ClientType.kt
│   └── Category.kt
├── storage
│   ├── ClientStorage.kt
│   └── SharedPreferencesClientStorage.kt
├── repository
│   └── ClientRepository.kt
├── viewmodel
│   ├── ClientListViewModel.kt
│   ├── ClientFormViewModel.kt
│   └── CategoryViewModel.kt
└── ui
    ├── MainActivity.kt
    ├── EditClientActivity.kt
    ├── CategoryListActivity.kt
    ├── AboutActivity.kt
    ├── ClientAdapter.kt
    ├── CategoryAdapter.kt
    └── DrawerNavigator.kt
```

## Как открыть в Android Studio

1. Распакуй архив `ClientBookFromExample.zip`.
2. Открой Android Studio.
3. Нажми `File -> Open`.
4. Выбери папку `ClientBookFromExample`, не папку `app`.
5. Дождись Gradle Sync.
6. Если Android Studio попросит скачать Gradle / Android Gradle Plugin / SDK — соглашайся.
7. Если будет ошибка по `compileSdk = 36`, открой `app/build.gradle.kts` и поменяй:

```kotlin
compileSdk = 36
targetSdk = 36
```

на установленную у тебя версию, например:

```kotlin
compileSdk = 35
targetSdk = 35
```

8. Нажми `Sync Now`.
9. Выбери эмулятор или подключи телефон.
10. Нажми зелёную кнопку `Run`.

## Как создать эмулятор

1. `Tools -> Device Manager`.
2. `Create device`.
3. Выбери любой Pixel.
4. Выбери системный образ Android, который установлен или предложен Android Studio.
5. `Finish`.
6. Запусти эмулятор и нажми `Run`.

## Что кликать в приложении

1. Открыть приложение.
2. На экране `Clients` нажать `+ Add client`.
3. Ввести имя, email, phone.
4. Выбрать тип `Individual` или `Company`.
5. Выбрать категорию.
6. Нажать `Save`.
7. Вернуться на список и увидеть клиента.
8. Нажать на клиента в списке.
9. Изменить поля.
10. Убедиться, что тип клиента заблокирован при редактировании.
11. Нажать `Save`.
12. Нажать `Delete` у клиента или на экране редактирования.
13. Открыть меню слева через hamburger icon.
14. Перейти в `Categories`.
15. Нажать на категорию, отредактировать её, нажать `SAVE ALL`.
16. Закрыть приложение из task manager и открыть снова — данные останутся.
17. Повернуть экран — список не пропадёт.

## Короткий текст для защиты

My project is called ClientBook. It is an Android application written in Kotlin. The app allows users to manage clients. Each client has a name, email, phone, type, category and notes.

The app has two fixed client types: Individual and Company. The type is selected only when creating a client and cannot be changed during editing.

The application implements CRUD operations: users can create, view, update and delete clients. Clients are displayed in RecyclerView using ListAdapter and DiffUtil.

The architecture follows MVVM. Activities are responsible for UI, ViewModels manage screen data, Repository contains business logic and SharedPreferences storage provides persistent data saving.

The app also has a Toolbar on each screen, Navigation Drawer, Edge-to-Edge support and works correctly after orientation changes and app restart.
