# movaWallet

Case study projesi — parent digital wallet dashboard. Kotlin + Jetpack Compose.

Kısaca: bakiye, bağlı çocuk hesapları, son işlemler. Mock JSON ile besleniyor; gerçek API gelince repository’yi değiştirip UI/ViewModel’e dokunmadan devam edilecek şekilde kuruldu.

## Çalıştırma

- Android Studio (güncel stable) + JDK 17
- Emulator veya fiziksel cihaz
- `minSdk 24`, `targetSdk` / `compileSdk` 35

```bash
git clone https://github.com/IlaySaatci/movaWallet.git
cd movaWallet
```

Android Studio’da Open → bu klasör → Sync Gradle → Run `app`.

Komut satırından:

```bash
./gradlew :app:assembleDebug
# Windows: gradlew.bat :app:assembleDebug
```

APK: `app/build/outputs/apk/debug/`.

> İlk açılışta Gradle sync biraz sürebilir, normal.

## Uygulamada ne var

- Wallet tab’ında dashboard (Loaded / Empty / Error)
- Sağ üstte ⋮ menüden demo state değiştirme — review için Empty ve Error’u elle tetiklemek kolay olsun diye
- TR / ENG dil seçici
- Light / Dark (sistem temasına uyuyor)
- Çocuk kartlarında pastel renk; kalem ikonuyla değiştirilebiliyor (rotation’da `SavedStateHandle` ile kalıyor)
- Activity / Profile tab’ları placeholder — brief’te sadece Wallet’ın çalışması isteniyordu

Mock dosyalar: `app/src/main/assets/mock_wallet.json` ve `mock_wallet_empty.json`.

## Mimari

MVVM, sade tuttum.

```
UI (Compose) → WalletViewModel → WalletRepository → MockWalletRepository
                                      ↑
                              domain models
```

- **UI:** Compose + Material 3. State’i `WalletUiState` sealed class ile tutuyorum (`Loading` / `Success` / `Empty` / `Error`).
- **ViewModel:** `StateFlow` + coroutines. Config change / process death için demo mode ve çocuk kartı renkleri `SavedStateHandle`’da.
- **Data:** `WalletRepository` interface. Bugün mock JSON + kotlinx.serialization; yarın Retrofit/Ktor impl’i aynı interface’in arkasına oturur. DTO → domain mapper var, UI domain modele bakıyor.
- **DI:** Hilt yok. `MovaWalletApp` + `AppContainer` — case study boyutunda yeterli geldi, ekstra setup istemedim.

Paketler kabaca: `domain/`, `data/`, `ui/`, `di/`, `util/`.

## Neden böyle (trade-off’lar)

**MVVM + repository**  
MVI veya “tek büyük ViewModel + her şey” de olurdu. MVI bu ekran için fazla formal geldi; klasik MVVM hem bilinen hem büyümeye açık.

**StateFlow, LiveData değil**  
Compose ile daha doğal; zaten coroutine tarafındayız.

**Manuel DI, Hilt değil**  
Tek ekran + mock için Hilt maliyeti yüksek. Production’da büyüyünce Hilt/Koin’e geçmek makul; şu an container yeter.

**Mock assets, sahte network değil**  
Brief JSON verdi. Repository’de küçük bir delay + `Result` var; Error state’i demo menüden de görebiliyorsun. Okunabilirlik için “fake HTTP layer” yazmadım.

**Bottom nav’da sadece Wallet dolu**  
İstenen buydu. Diğer tab’lara sahte içerik doldurup scope’u şişirmek istemedim.

**UI dili / renkler**  
Fintech + çocuk hesabı olduğu için biraz daha yumuşak (yeşil / sarı / pastel kartlar). “Kurumsal gri banka” hissinden bilinçli uzaklaştım; abartmamaya çalıştım.

## Q2 — AuthManager review

Manuel review, AI karşılaştırması ve düzeltilmiş sınıf:

→ [docs/q2-security-review.md](docs/q2-security-review.md)

Fix (kod): `app/src/main/java/com/mova/wallet/security/AuthManager.kt`  
UI’ya login flow bağlamadım; brief sınıfı istiyor.

## Zaman olsaydı

- Gerçek network katmanı (auth header, retry, timeout) ve birkaç unit test (mapper + ViewModel state)
- Activity / Profile’ı en azından iskelet ekran seviyesinde doldurmak
- Top Up akışı (şu an buton UI’da, iş yok)
- UI test: Empty / Error / Retry
- AuthManager’ı gerçek bir unlock ekranına bağlamak

## Not

Bu bir case study deliverable’ı. Production secret / gerçek backend yok; dashboard tarafı local mock.
