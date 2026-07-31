# Q2 — AuthManager Security Review

İncelenen kod: [q2-original-AuthManager.kt](q2-original-AuthManager.kt)  
Düzeltilmiş sınıf (fix): [`app/.../security/AuthManager.kt`](../app/src/main/java/com/mova/wallet/security/AuthManager.kt)

Login ekranına bağlamadım — brief sınıfın production-ready halini istiyor, full auth flow değil.

---

## 1. Manuel code review (AI’sız)

**Hassas verinin loglanması**  
`Log.d("AuthManager", "Saved credentials token=$token pin=$pin")` — token ve PIN Logcat’e düşüyor. Debug build’de bile yanlış; release’de veya crash reporter’a sızarsa kimlik bilgisi çalınabilir.

**Token / PIN public + mutable RAM’de**  
`var currentToken` / `var walletPin` public. Memory dump ile okunabilir; ayrıca app’in her yerinden overwrite edilebilir. PIN’i memory’de public tutmak fintech için kabul edilemez.

**Context memory leak riski**  
Singleton `getInstance(context)` Activity context alırsa Activity’yi ömür boyu tutar → leak.

**Eksik logout**  
`logout()` sadece RAM’deki alanları `null` yapıyor. SharedPreferences’taki kayıtlar duruyor. Kullanıcı çıkış sandığı halde app’i yeniden açınca oturum geri geliyor.

**`.commit()` ana thread’de**  
Disk yazımı senkron. UI thread’de ANR / takılma riski. `.apply()` (veya background) tercih edilmeli.

---

## 2. AI review — öne çıkanlar

Aynı koda AI baktırdım. Özet:

| Bulgu | Not |
|--------|-----|
| Plaintext SharedPreferences | Token / PIN şifresiz diskte |
| Logcat sızıntısı | `Log.d` ile token + pin |
| Incomplete logout | Disk temizlenmiyor |
| Context leak | Activity context tutulma riski |
| UI thread + `.commit()` | Senkron disk I/O |
| Executor leak | Her biometric çağrısında `newSingleThreadExecutor()`, shutdown yok |
| Zayıf biometric | `BIOMETRIC_WEAK` (+ device credential) |

### Kısa karşılaştırma

Ortak yakaladıklarımız: log, plaintext storage, eksik logout, context leak, `.commit()`.

AI’nın eklediği / benim ilk turda yazmadığım: executor shutdown eksikliği, `BIOMETRIC_WEAK` detayı. Benim tarafta daha net vurguladığım: public mutable PIN/token alanlarının hem memory dump hem de “her yerden set edilebilir” tarafı.

AI bazen “her şeyi Keystore’a koy” diye genelleyebiliyor; pratikte token’ı EncryptedSharedPreferences + MasterKey (Keystore) ile tutmak, biometric için ayrı bound key + CryptoObject kullanmak brief ile daha uyumlu.

---

## 3. Fix — ne değişti

Canonical implementasyon:

`app/src/main/java/com/mova/wallet/security/AuthManager.kt`

| Eski sorun | Fix |
|------------|-----|
| Düz `SharedPreferences` | `EncryptedSharedPreferences` + `MasterKey` (Android Keystore) |
| Token/PIN log | Log yok |
| Public `walletPin` / `currentToken` | PIN public değil; `verifyPin()` / `getSessionToken()` |
| Activity context leak | Her zaman `applicationContext` |
| `logout()` yarım | Prefs `clear()` + biometric key silme |
| `.commit()` | `.apply()` |
| Yeni executor her seferinde | `ContextCompat.getMainExecutor` |
| `BIOMETRIC_WEAK` | Sadece `BIOMETRIC_STRONG` + `CryptoObject` |
| Biometric “sadece true” | Keystore AES key, `setInvalidatedByBiometricEnrollment(true)`, decrypt ile ispat |

### Kullanım (kısa)

```kotlin
val auth = AuthManager.getInstance(context)

// login sonrası
auth.saveUserCredentials(token, pin)
auth.enrollBiometricUnlock()

// app açılışı
auth.authenticateWithBiometrics(activity) { result ->
    when (result) {
        is AuthManager.BiometricAuthResult.Success -> { /* session açık */ }
        is AuthManager.BiometricAuthResult.KeyInvalidated -> { /* yeniden enroll */ }
        else -> { /* cancel / error */ }
    }
}

auth.logout()
```

UI’ya bağlanmadı; dashboard mock ile çalışmaya devam ediyor.
