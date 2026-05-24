# local_auth

指紋認証に関する大会用のサンプルコードです。

私たちは大会の状況を前提にコードを書くため、実務で使うものよりはるかに簡潔に省略でき、むしろ省略した方が有利です。

大会では生体認証関連の外部ライブラリが提供されない可能性があるため、Androidに内蔵されている `android.hardware.biometrics` APIを使用します。

## 認証可否の確認

生体認証が利用可能な端末かどうかを確認するコードは以下の通りです。

```kotlin
"check" -> {
    val code = manager.canAuthenticate(
        BiometricManager.Authenticators.BIOMETRIC_STRONG
    )
    result.success(code == BiometricManager.BIOMETRIC_SUCCESS)
}
```

追加の分岐処理なしにこのコードだけで十分な理由があります。大会で指紋認証が出題されるなら、採点に使用される端末は指紋認証が可能な端末であると想定できるためです。したがって、細かいエラー分岐は不要で、現在登録されている指紋があるかどうかだけを確認すれば十分です。

## 認証の実行

指紋認証を実行するコードは以下の通りです。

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

認証に必要な最小限のコードだけを書き、成功・失敗・キャンセルのすべてのケースをbool値一つで処理します。メッセージ表示や後続の処理はFlutter側で行います。

## 大会用コードの核心原則

このように大会のために準備するコードは、覚える量を最小限に抑えるために不要な部分を削ぎ落とす過程が重要です。また、大会環境の特性（採点端末が機能をサポートしているという前提など）を積極的に活用すれば、コードをさらに短縮できます。