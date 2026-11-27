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

## Status Pengembangan
### Tahap 1 — Fondasi
- [x] Proyek Android Kotlin dan konfigurasi package/SDK.
- [x] Tema terang hijau-putih dan dashboard awal.
- [x] GitHub Actions build debug APK.
- [x] Build cloud pertama berhasil (27 November 2026).

### Tahap 2 — Diagnosis
- [x] Navigasi dari dashboard ke modul diagnosis.
- [x] Pilihan jenis kendaraan: sepeda listrik atau motor listrik.
- [x] Pilihan enam kelompok gejala umum.
- [x] Hasil analisis awal berupa kemungkinan area dan langkah pemeriksaan.
- [x] Peringatan keselamatan untuk baterai, charger, dan kelistrikan.
- [ ] Uji instalasi dan uji fungsi pada perangkat Android fisik.
- [x] Perbaikan error kompilasi checklist baterai dan dukungan input desimal koma.
- [ ] Perluas pohon diagnosis berdasarkan hasil pengukuran.

### Tahap Berikutnya
- [ ] Panduan service terstruktur.
- [x] Pemeriksaan baterai dasar: input seri, tegangan pack, rata-rata per grup seri, checklist fisik, dan peringatan BMS.
- [x] Pemeriksaan awal Controller & Kelistrikan: throttle, sensor rem, kabel/konektor, gejala tersendat, dan pencatatan kode error.
- [ ] Pengujian sinyal throttle dan output controller berdasarkan spesifikasi tiap model.
- [x] Panduan Motor BLDC: tipe hub/mid-drive, gejala, pemeriksaan visual-mekanis, dan pengenalan kabel fase/Hall dengan peringatan bahwa warna/pin tidak universal.
- [x] Kalkulator teknisi: daya, arus, tegangan, resistansi, energi Wh, dan kapasitas Ah.
- [x] Database kode error generik yang dapat dicari (E01–E09), dikelompokkan menurut sistem, dengan catatan bahwa arti kode wajib diverifikasi pada manual merek/model.
- [x] Diagram kabel konsep: daya utama, throttle, sensor rem, motor BLDC/Hall, display/komunikasi, dan checklist konektor.
- [x] Riwayat service lokal: input kendaraan, pelanggan opsional, model, keluhan, diagnosis, tindakan, sparepart, biaya, daftar catatan, dan hapus catatan. Data tersimpan di perangkat melalui SharedPreferences/JSON dan dapat digunakan offline.
- [x] Navigasi kembali: tombol kembali pada modul dan tombol Back Android mengarahkan pengguna ke dashboard.
- [x] Validasi input: kolom wajib pada riwayat service, biaya Rupiah berupa bilangan bulat, serta rentang tegangan pack untuk kalkulator baterai.
- [ ] Ekspor/cadangan riwayat service dan sinkronisasi antarperangkat.

Setiap push ke `main` menjalankan GitHub Actions. APK tersedia sebagai artifact bernama **E-Bike-Assistant-debug** dan berlaku 14 hari.

## Keselamatan
Gunakan alat ukur sesuai rating. Jangan melakukan hubungan singkat baterai, melewati proteksi BMS, atau menguji rangkaian di luar rating komponen. Hentikan penggunaan jika baterai menggembung, berasap, berbau terbakar, atau mengalami panas tidak wajar.


### Integrasi BLE ESP32
- [x] Pemindaian BLE dengan filter UUID layanan proyek.
- [x] Izin Bluetooth runtime untuk Android 12+; izin lokasi latar depan lama hanya untuk proses pemindaian BLE pada Android 7–11 sesuai persyaratan sistem Android.
- [x] Koneksi GATT, penemuan karakteristik, dan penerimaan notifikasi.
- [x] Parser JSON untuk tegangan, arus, suhu, RPM, dan status Hall.
- [x] Firmware starter ESP32 Arduino yang mengiklankan UUID proyek dan mengirim payload JSON berkala; nilai sensor belum dikonfigurasi sehingga dikirim sebagai null.
- [ ] Uji koneksi menggunakan perangkat ESP32 fisik (menunggu board tersedia).
- UUID layanan: `0000FFE0-0000-1000-8000-00805F9B34FB`; karakteristik data: `0000FFE1-0000-1000-8000-00805F9B34FB`.
- Contoh payload satu objek JSON per notifikasi: `{"voltage":48.6,"current":3.2,"temperature":32,"rpm":185,"hall":"OK"}`.
