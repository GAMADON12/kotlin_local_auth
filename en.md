# local_auth

This is a sample code for fingerprint authentication designed for competition use.

Since we write code with the competition environment in mind, we can simplify it far more than what you would see in production — and in fact, keeping it minimal works in our favor.

Biometric libraries may not be provided at the competition, so we use the built-in Android API: `android.hardware.biometrics`.

## Checking Authentication Availability

The following code checks whether biometric authentication is available on the device.

```kotlin
"check" -> {
    val code = manager.canAuthenticate(
        BiometricManager.Authenticators.BIOMETRIC_STRONG
    )
    result.success(code == BiometricManager.BIOMETRIC_SUCCESS)
}
```

There is a reason this simple check is all we need, with no additional branching. If fingerprint authentication appears in a competition task, we can safely assume the judging device supports it. Therefore, detailed error handling is unnecessary — we only need to confirm whether a fingerprint is currently enrolled.

## Running Authentication

The following code executes the fingerprint authentication prompt.

```kotlin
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
```

We write only the minimum code required for authentication, and handle every case — success, failure, and cancellation — with a single bool value. Message display and any follow-up logic are handled on the Flutter side.

## Core Principle of Competition Code

The key to preparing code for competition is stripping away everything unnecessary to minimize what you need to memorize. On top of that, you can reduce code even further by leveraging the characteristics of the competition environment — such as the assumption that the judging device will support the required features.