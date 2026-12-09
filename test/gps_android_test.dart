import 'package:flutter/foundation.dart';
import 'package:flutter/services.dart';
import 'package:flutter_test/flutter_test.dart';
import 'package:gps_android/gps_android.dart';

void main() {
  TestWidgetsFlutterBinding.ensureInitialized();

  const channel = MethodChannel('gps_android');
  final messenger =
      TestDefaultBinaryMessengerBinding.instance.defaultBinaryMessenger;

  setUp(() {
    debugDefaultTargetPlatformOverride = TargetPlatform.android;
  });

  tearDown(() {
    debugDefaultTargetPlatformOverride = null;
    messenger.setMockMethodCallHandler(channel, null);
  });

  test('returns true when location is enabled', () async {
    messenger.setMockMethodCallHandler(channel, (call) async {
      expect(call.method, 'enableGPS');
      return true;
    });

    expect(await GpsAndroid.enableGPS(), isTrue);
  });

  test('returns false when user declines', () async {
    messenger.setMockMethodCallHandler(channel, (call) async => false);

    expect(await GpsAndroid.enableGPS(), isFalse);
  });

  test('returns null when platform channel throws', () async {
    messenger.setMockMethodCallHandler(channel, (call) async {
      throw PlatformException(code: 'GPS_UNAVAILABLE');
    });

    expect(await GpsAndroid.enableGPS(), isNull);
  });

  test('returns null when platform channel is missing', () async {
    expect(await GpsAndroid.enableGPS(), isNull);
  });

  test(
    'returns null on non-Android platforms without calling channel',
    () async {
      debugDefaultTargetPlatformOverride = TargetPlatform.iOS;

      messenger.setMockMethodCallHandler(channel, (call) async {
        fail('Method channel must not be called on non-Android platforms');
      });

      expect(await GpsAndroid.enableGPS(), isNull);
    },
  );
}
