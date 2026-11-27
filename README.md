# E-Bike Assistant

Aplikasi Android offline-first untuk membantu teknisi mendiagnosis dan memperbaiki sepeda listrik serta motor listrik.

## Identitas
- Package: `com.ebikeassistant.app`
- Bahasa: Kotlin
- Minimum Android: 7.0 (API 24)
- Compile/Target SDK: 35
- JDK: 17
- Android Gradle Plugin: 8.7.3
- Gradle: 8.9

## Modul
1. Diagnosis kerusakan berdasarkan gejala dan pengukuran.
2. Panduan service bertahap.
3. Pemeriksaan baterai, sel, dan BMS.
4. Controller dan sistem kelistrikan.
5. Motor BLDC dan sensor Hall.
6. Diagram kabel dan konektor.
7. Kalkulator teknisi.
8. Database kode error.
9. Riwayat service lokal.

## Tahap 1
- [x] Fondasi proyek Android Kotlin.
- [x] Konfigurasi package dan SDK.
- [x] Tema terang hijau-putih.
- [x] Dashboard awal.
- [x] GitHub Actions build debug APK.
- [ ] Verifikasi build cloud dan instalasi perangkat.

Setiap push ke `main` menjalankan GitHub Actions. APK tersedia sebagai artifact bernama **E-Bike-Assistant-debug**.

## Keselamatan
Gunakan alat ukur sesuai rating. Jangan melakukan hubungan singkat baterai, melewati proteksi BMS, atau menguji rangkaian di luar rating komponen.
