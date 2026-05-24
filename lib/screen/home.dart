import 'package:flutter/material.dart';
import 'package:flutter/services.dart';

class HomeScreen extends StatefulWidget {
  const HomeScreen({super.key});

  @override
  State<HomeScreen> createState() => _HomeScreenState();
}

class _HomeScreenState extends State<HomeScreen> {
  @override
  Widget build(BuildContext context) {
    return Scaffold(
      body: Center(
        child: FutureBuilder(
          future: MethodChannel('auth').invokeMethod('check'),
          builder: (context, snapshot) {
            if (!snapshot.hasData || !snapshot.data) {
              return Text('Please register your bio info');
            }

            return TextButton(
              onPressed: () async {
                final result = await MethodChannel('auth').invokeMethod('auth');
                ScaffoldMessenger.of(context).showSnackBar(
                  SnackBar(content: Text(result.toString())),
                );
                print(result);
              },
              child: Text('Auth'),
            );
          },
        ),
      ),
    );
  }
}
