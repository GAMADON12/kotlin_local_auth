package kr.mad.wss2026.gaon.local_auth

import android.hardware.biometrics.BiometricManager
import android.hardware.biometrics.BiometricPrompt
import android.os.Build
import android.os.CancellationSignal
import androidx.annotation.RequiresApi
import io.flutter.embedding.android.FlutterActivity
import io.flutter.embedding.engine.FlutterEngine
import io.flutter.plugin.common.MethodChannel

class MainActivity : FlutterActivity() {
    @RequiresApi(Build.VERSION_CODES.R)
    override fun configureFlutterEngine(flutterEngine: FlutterEngine) {
        super.configureFlutterEngine(flutterEngine)

        val manager = getSystemService(BiometricManager::class.java)

        val messenger = flutterEngine.dartExecutor.binaryMessenger
        MethodChannel(messenger, "auth").setMethodCallHandler { call, result ->
            when (call.method) {
                "check" -> {
                    val code = manager.canAuthenticate(
                        BiometricManager.Authenticators.BIOMETRIC_STRONG
                    )
                    result.success(code == BiometricManager.BIOMETRIC_SUCCESS)
                }

                "auth" -> {
                    val auth = BiometricPrompt.Builder(this)
                        .setTitle("Auth")
                        .setNegativeButton("cancel", mainExecutor) { _, _ -> result.success(false) }
                        .build()

                    auth.authenticate(
                        CancellationSignal(),
                        mainExecutor,
                        object : BiometricPrompt.AuthenticationCallback() {
                            override fun onAuthenticationSucceeded(bio: BiometricPrompt.AuthenticationResult?) {
                                result.success(true)
                            }

                            override fun onAuthenticationFailed() {
                                result.success(false)
                            }
                        }
                    )
                }

            }
        }
    }
}
