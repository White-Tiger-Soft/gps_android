import 'package:flutter/foundation.dart';
import 'package:flutter/services.dart';

/// Плагин для управления системным диалогом включения геолокации на Android.
class GpsAndroid {
  static const MethodChannel _channel = MethodChannel('gps_android');

  /// Показывает системный диалог включения GPS, если геолокация выключена.
  ///
  /// Возвращает:
  /// * `true` — геолокация включена;
  /// * `false` — пользователь отказался включать геолокацию;
  /// * `null` — платформа не Android или произошла ошибка.
  static Future<bool?> enableGPS() async {
    if (defaultTargetPlatform != TargetPlatform.android) {
      return null;
    }

    try {
      return await _channel.invokeMethod<bool>('enableGPS');
    } catch (error, stackTrace) {
      if (kDebugMode) {
        debugPrint('GpsAndroid.enableGPS error: $error\n$stackTrace');
      }
      return null;
    }
  }
}
