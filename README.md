# gps_android

Flutter-плагин для Android: показывает системный диалог включения геолокации
и сообщает результат в Dart.

## Возможности

- Если геолокация уже включена — сразу возвращает `true`.
- Если выключена — открывает системный диалог «Включить геолокацию?».
- Если пользователь включил геолокацию — возвращает `true`.
- Если отказался — возвращает `false`.
- На других платформах и при ошибках возвращает `null`.

Плагин не запрашивает разрешение на доступ к геолокации: он только управляет
системной настройкой «Местоположение». Разрешение приложению нужно объявлять
самостоятельно, если оно получает координаты.

## API

```dart
Future<bool?> GpsAndroid.enableGPS()
```

| Результат | Значение |
|---|---|
| `true` | Геолокация включена |
| `false` | Пользователь отказался включать |
| `null` | Не Android, плагин недоступен или произошла ошибка |

## Использование

```dart
final enabled = await GpsAndroid.enableGPS();

if (enabled == true) {
  // можно запрашивать координаты
}
```

## Требования

- Android: `minSdk 24`, `compileSdk 36`.
- На устройстве должны быть сервисы Google Play
  (`com.google.android.gms:play-services-location`).

## Разработка

```bash
flutter pub get
flutter analyze
flutter test

cd example
flutter pub get
flutter run
```

Нативные тесты плагина:

```bash
cd example/android
./gradlew :gps_android:testDebugUnitTest
```

## Лицензия

См. [LICENSE](LICENSE).
