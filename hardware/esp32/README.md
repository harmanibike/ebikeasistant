# Firmware ESP32 — E-Bike Assistant

Folder ini berisi firmware awal untuk menguji koneksi BLE aplikasi Android tanpa sensor fisik.

## Perangkat
- Board ESP32 yang mendukung Bluetooth Low Energy (BLE), misalnya ESP32 DevKit berbasis ESP32 klasik.
- Kabel USB data.
- Arduino IDE dan board package **esp32 by Espressif Systems**.

> Catatan: beberapa varian ESP32 (misalnya ESP32-S2) tidak memiliki BLE. Pastikan board mendukung BLE sebelum membeli.

## Upload firmware
1. Buka Arduino IDE.
2. Pasang board package ESP32 dari Espressif Systems melalui Boards Manager.
3. Buka file `EbikeAssistant_BLE.ino`.
4. Pilih board dan port COM yang sesuai.
5. Upload, lalu buka Serial Monitor pada 115200 baud.
6. Nyalakan Bluetooth pada Android, buka E-Bike Assistant → Koneksi Sensor → Cari Perangkat ESP32.
7. Pilih **E-Bike Assistant Sensor**. Aplikasi seharusnya menampilkan status terhubung dan menerima payload setiap sekitar satu detik.

## Protokol BLE
- Nama perangkat: `E-Bike Assistant Sensor`
- Service UUID: `0000FFE0-0000-1000-8000-00805F9B34FB`
- Characteristic UUID: `0000FFE1-0000-1000-8000-00805F9B34FB`
- Characteristic mendukung READ dan NOTIFY.
- Satu notifikasi berisi satu objek JSON UTF-8.

Contoh struktur:
```json
{"voltage":null,"current":null,"temperature":null,"rpm":null,"hall":"NOT_CONFIGURED"}
```

Nilai `null` berarti sensor belum dipasang/dikonfigurasi. Firmware awal sengaja tidak mengarang nilai pengukuran. Status Hall `NOT_CONFIGURED` juga bukan hasil tes Hall.

## Mengaktifkan sensor di tahap berikutnya
Fungsi `readPackVoltage()`, `readPackCurrent()`, `readSensorTemperature()`, `readMotorRpm()`, dan `readHallStatus()` adalah titik integrasi. Ganti isi fungsi hanya setelah tipe modul, rentang tegangan/arus, skema isolasi, dan pin ESP32 ditentukan.

**Peringatan keselamatan:** jangan menghubungkan pack baterai traksi, kabel fase motor, atau kabel Hall motor langsung ke GPIO ESP32. Gunakan modul pengukuran yang sesuai rating, proteksi, pembagi/isolasi yang dirancang benar, dan prosedur teknisi. Jangan membuka pack baterai atau melewati BMS untuk eksperimen.

## Status
- [x] Firmware BLE starter dan UUID cocok dengan aplikasi.
- [x] Payload JSON berkala dengan nilai null saat sensor belum tersedia.
- [ ] Uji pairing/koneksi dengan board ESP32 fisik.
- [ ] Integrasi modul tegangan, arus, suhu, RPM, dan Hall setelah spesifikasi hardware dipilih.
