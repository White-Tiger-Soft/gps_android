import 'package:flutter/material.dart';
import 'package:gps_android/gps_android.dart';

void main() {
  runApp(const GpsAndroidExampleApp());
}

class GpsAndroidExampleApp extends StatelessWidget {
  const GpsAndroidExampleApp({super.key});

  @override
  Widget build(BuildContext context) {
    return MaterialApp(
      title: 'gps_android example',
      theme: ThemeData(colorSchemeSeed: Colors.blue),
      home: const GpsAndroidExamplePage(),
    );
  }
}

class GpsAndroidExamplePage extends StatefulWidget {
  const GpsAndroidExamplePage({super.key});

  @override
  State<GpsAndroidExamplePage> createState() => _GpsAndroidExamplePageState();
}

class _GpsAndroidExamplePageState extends State<GpsAndroidExamplePage> {
  bool _isLoading = false;
  String _result = 'Нажмите кнопку, чтобы включить геолокацию';

  Future<void> _enableGps() async {
    setState(() => _isLoading = true);

    final result = await GpsAndroid.enableGPS();

    if (!mounted) return;

    setState(() {
      _isLoading = false;
      _result = switch (result) {
        true => 'Геолокация включена',
        false => 'Пользователь отказался включать геолокацию',
        null => 'Не удалось включить геолокацию (подробности в логах)',
      };
    });
  }

  @override
  Widget build(BuildContext context) {
    return Scaffold(
      appBar: AppBar(title: const Text('gps_android example')),
      body: Padding(
        padding: const EdgeInsets.all(24),
        child: Column(
          mainAxisAlignment: MainAxisAlignment.center,
          crossAxisAlignment: CrossAxisAlignment.stretch,
          children: [
            Text(
              _result,
              key: const Key('result'),
              textAlign: TextAlign.center,
              style: Theme.of(context).textTheme.titleMedium,
            ),
            const SizedBox(height: 24),
            FilledButton(
              onPressed: _isLoading ? null : _enableGps,
              child: Text(_isLoading ? 'Запрос...' : 'Включить геолокацию'),
            ),
          ],
        ),
      ),
    );
  }
}
