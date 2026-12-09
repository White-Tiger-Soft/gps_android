import 'package:flutter/foundation.dart';
import 'package:flutter/services.dart';
import 'package:flutter_test/flutter_test.dart';

import 'package:gps_android_example/main.dart';

void main() {
  TestWidgetsFlutterBinding.ensureInitialized();

  const channel = MethodChannel('gps_android');
  final messenger =
      TestDefaultBinaryMessengerBinding.instance.defaultBinaryMessenger;

  tearDown(() {
    messenger.setMockMethodCallHandler(channel, null);
  });

  testWidgets('shows result after enabling GPS', (tester) async {
    debugDefaultTargetPlatformOverride = TargetPlatform.android;
    messenger.setMockMethodCallHandler(channel, (call) async => true);

    try {
      await tester.pumpWidget(const GpsAndroidExampleApp());

      expect(
        find.text('Нажмите кнопку, чтобы включить геолокацию'),
        findsOneWidget,
      );

      await tester.tap(find.text('Включить геолокацию'));
      await tester.pumpAndSettle();

      expect(find.text('Геолокация включена'), findsOneWidget);
    } finally {
      debugDefaultTargetPlatformOverride = null;
    }
  });
}
