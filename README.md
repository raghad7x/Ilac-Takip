# İlaç Takip — Android Studio Projesi

Native Android (Kotlin + Jetpack Compose) ilaç hatırlatma uygulaması.

## Özellikler

- 5 ana ekran: Bugün, İlaçlarım, İstatistik, Ayarlar, İlaç Ekle, İlaç Detay
- Room veritabanı ile yerel kayıt
- Açık / koyu / sistem temaları (DataStore ile saklanır)
- **AlarmManager + NotificationCompat** ile yerel bildirim hatırlatıcıları
- Cihaz yeniden başladığında bildirimler otomatik yeniden planlanır (BootReceiver)
- Bildirim üzerinden tek tıkla "Aldım" işaretleme

## Açma Adımları

1. `IlacTakip.zip` dosyasını çıkart.
2. Android Studio'yu aç → **Open** → çıkardığın klasörü seç.
3. Studio Gradle sync'i otomatik yapacak (ilk seferde Gradle 8.10.2 ve bağımlılıklar internetten inecek, birkaç dakika sürebilir).
4. Üst menüden bir cihaz veya emülatör seç → yeşil **Run ▶** butonuna bas.

## Sistem Gereksinimleri

- Android Studio Koala (2024.1.2) veya daha yenisi
- JDK 17 (Android Studio ile birlikte gelir)
- Min SDK: 26 (Android 8.0)
- Target SDK: 35 (Android 15)

## İzinler

İlk çalışmada uygulama bildirim izni isteyecek. **İzin Ver** demezsen hatırlatıcılar görünmez ama uygulama çalışmaya devam eder.

Android 12+ üzerinde "tam zamanlı alarm" izni otomatik veriliyor. Kapatırsan `setAndAllowWhileIdle` fallback'i devreye girer.

## Klasör Yapısı

```
app/src/main/
├── java/com/example/ilactakip/
│   ├── MainActivity.kt
│   ├── IlacTakipApp.kt           ← Bildirim kanalı
│   ├── data/                      ← Room DB
│   ├── viewmodel/
│   ├── ui/theme/                  ← Material3 tema
│   ├── ui/screens/                ← 6 Compose ekranı
│   ├── navigation/
│   ├── notification/              ← Alarm + bildirim sistemi
│   └── util/
└── res/
```

## Bildirimi Test Etme

1. Uygulamayı aç, "İlaçlarım" → "+" → 1-2 dakika sonrasına bir saat ekle
2. Cihazın saat dilimini değiştirmen gerekmiyor
3. Belirlenen saatte bildirim ekranda belirir; "Aldım"a basarsan istatistiklere yansır.

`Hızlı test ipucu`: `gradle.properties` veya `MainActivity` içinde manuel olarak da test alarmı tetikleyebilirsin.
