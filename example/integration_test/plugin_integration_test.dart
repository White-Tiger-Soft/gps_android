import 'package:flutter_test/flutter_test.dart';
import 'package:gps_android_example/main.dart';
import 'package:integration_test/integration_test.dart';

void main() {
  IntegrationTestWidgetsFlutterBinding.ensureInitialized();

  testWidgets('example app launches', (tester) async {
    await tester.pumpWidget(const GpsAndroidExampleApp());
    await tester.pumpAndSettle();

    expect(find.text('Включить геолокацию'), findsOneWidget);
  });
}
