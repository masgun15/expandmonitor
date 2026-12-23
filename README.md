# Expand Monitor

Proyek Android untuk memantau Adoptable Storage (`/mnt/expand`) melalui Shizuku tanpa root.

## Fitur
- Memeriksa status Shizuku dan meminta izin bila diperlukan.
- Membaca `sm list-volumes all`.
- Membaca kapasitas setiap direktori `/mnt/expand/*` menggunakan `df -h`.
- Tombol refresh manual.
- Tidak menjalankan perintah format, hapus, atau pemindahan aplikasi.

## Membuat APK
1. Instal Android Studio versi terbaru di komputer.
2. Ekstrak folder `ExpandMonitor`.
3. Buka folder tersebut melalui Android Studio.
4. Tunggu Gradle Sync selesai.
5. Pilih **Build > Build Bundle(s) / APK(s) > Build APK(s)**.
6. APK debug berada di `app/build/outputs/apk/debug/app-debug.apk`.

## Penggunaan
1. Instal dan aktifkan Shizuku di HP.
2. Mulai layanan Shizuku melalui Wireless debugging atau metode yang tersedia.
3. Instal APK Expand Monitor.
4. Buka aplikasi dan berikan izin Shizuku.
5. Tekan Refresh.

## Catatan
- Menggunakan Shizuku API 13.1.5 dan Android SDK 35.
- Project ini adalah source project, bukan APK yang sudah dikompilasi atau diuji pada Redmi 15C.
- Jika Android Studio meminta versi Gradle/Android Gradle Plugin yang lebih baru, ikuti rekomendasinya.


## Build APK via GitHub Actions (tanpa PC)
1. Buat repository GitHub baru, misalnya `ExpandMonitor`.
2. Ekstrak ZIP proyek ini di HP.
3. Di halaman repository, pilih **Add file > Upload files**.
4. Unggah seluruh isi folder `ExpandMonitor` (termasuk folder `.github` dari paket workflow jika memakai ZIP GitHub Actions).
5. Commit ke branch `main`.
6. Buka tab **Actions**, pilih workflow **Build Expand Monitor APK**, lalu tekan **Run workflow** bila belum berjalan otomatis.
7. Setelah selesai, buka hasil run dan unduh artifact `ExpandMonitor-debug-apk`.
8. Ekstrak artifact ZIP untuk mendapatkan `app-debug.apk`.

Catatan: workflow ini memakai Gradle 8.9 dan JDK 17. Build di cloud tetap perlu diuji; bila gagal, kirim screenshot/log error dari tab Actions.
