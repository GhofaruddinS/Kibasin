# Kibasin (Kita Balas Semester ~~Depan~~ Ini)

Aplikasi Android untuk mengejar target nilai di semester yang sedang berjalan.
Catat mata kuliah, isi komponen penilaian dan bobotnya sendiri sesuai RPS dosen
(mis. Tugas, Quiz, ETS, EAS), masukkan nilai yang sudah keluar, lalu Kibasin
menghitung **nilai minimal yang harus didapat di komponen tersisa** supaya target tercapai.

> Semester depan? Nggak. Kibasin sekarang.

Dibuat dengan Kotlin, Jetpack Compose (Material 3), arsitektur MVVM, Room (SQLite), Retrofit (REST API), dan Firebase Authentication.

## Cara menjalankan

1. Buka folder ini di Android Studio (Ladybug atau lebih baru), pilih **Open**.
2. Tunggu **Gradle Sync** selesai (butuh internet untuk unduh dependency).
3. Pilih emulator atau HP (Android 8.0 / API 26 ke atas), lalu klik **Run**.
4. Untuk demo cepat: **Beranda → ikon gerigi (Pengaturan) → Isi data contoh**.

> **Gradle sync gagal dengan "Invalid Gradle JDK configuration found"?** Project ini sudah membawa
> `.idea/gradle.xml` yang langsung memakai JDK bawaan Android Studio (`jbr-21`), jadi biasanya tidak
> muncul lagi. Kalau tetap muncul (mis. folder `.idea` terhapus atau Android Studio kamu tidak punya
> entri `jbr-21`): **File → Settings → Build, Execution, Deployment → Build Tools → Gradle → Gradle JDK**,
> pilih **jbr-21** (JetBrains Runtime), **Apply**, lalu **Sync**. Jangan pakai JDK 25 karena Gradle 8.14.3
> hanya mendukung Java 8 sampai 24.

Build APK: **Build → Build Bundle(s) / APK(s) → Build APK(s)**, hasilnya di
`app/build/outputs/apk/debug/app-debug.apk`.

Jalankan unit test (perhitungan nilai, repository kutipan, validasi login): `./gradlew testDebugUnitTest`.

### Mengaktifkan Firebase (opsional: login + cadangan cloud)

Aplikasi tetap bisa dibuild dan dijalankan tanpa langkah ini; layar login dilewati dan
Pengaturan menampilkan pesan bahwa Firebase belum aktif.

1. Buka [console.firebase.google.com](https://console.firebase.google.com) → **Create a project** (Analytics boleh dimatikan).
2. Di halaman project, klik ikon **Android** (Add app). Package name wajib `com.example.kibasin`. Nickname bebas, SHA-1 boleh dikosongkan.
3. Unduh **google-services.json**, letakkan di `app/google-services.json` (sejajar dengan `app/build.gradle.kts`). Lewati langkah "Add Firebase SDK" karena sudah ada di project.
4. **Build → Authentication → Get started → Sign-in method → Email/Password → Enable → Save.**
5. **Build → Firestore Database → Create database** → pilih lokasi (mis. `asia-southeast2` Jakarta) → mulai dalam mode produksi.
6. Di tab **Rules** Firestore, tempel aturan berikut lalu **Publish**:

```
rules_version = '2';
service cloud.firestore {
  match /databases/{db}/documents {
    match /users/{uid}/{document=**} {
      allow read, write: if request.auth != null && request.auth.uid == uid;
    }
  }
}
```

7. Di Android Studio: **File → Sync Project with Gradle Files**, lalu Run.

#### Login Google (tambahan)

1. Firebase Console → **Authentication → Sign-in method → Google → Enable**, isi *support email*, **Save**.
2. Ambil SHA-1 debug keystore komputermu. Di Android Studio buka panel **Gradle → Kibasin → app → Tasks → android → signingReport**,
   atau di terminal: `./gradlew signingReport` (Windows: `gradlew.bat signingReport`). Salin nilai **SHA1** pada varian `debug`.
3. Firebase Console → **Project settings → Your apps → (app Android) → Add fingerprint** → tempel SHA-1 → Save.
   Kalau nanti membuat APK release dengan keystore sendiri, daftarkan juga SHA-1 keystore itu.
4. **Unduh ulang google-services.json** (harus setelah Google di-enable dan SHA-1 ditambahkan; berkas baru berisi `oauth_client`),
   timpa `app/google-services.json`, lalu **Sync Gradle**.
5. Jalankan di HP atau emulator yang punya Google Play Services (image emulator bertanda *Google Play*) dan sudah ada akun Google.

APK harus ditandatangani dengan keystore yang SHA-1-nya sudah terdaftar, jadi bangun APK dari Android Studio milikmu sendiri
(**Build → Build APK(s)**), bukan memakai APK dari komputer lain.

Setelah aktif: pertama kali buka aplikasi muncul layar Masuk/Daftar dan sesi tetap tersimpan.
**Pengaturan → Akun** berisi tombol Keluar. **Pengaturan → Cadangan cloud** punya tombol
*Cadangkan ke cloud* dan *Pulihkan dari cloud*. Data disimpan di `users/{uid}/cadangan/nilai`,
jadi tiap akun hanya bisa mengakses datanya sendiri. Di HP lain: pasang APK yang sama, masuk dengan akun
yang sama, lalu Pulihkan. Room tetap menjadi sumber data utama, sehingga aplikasi bisa dipakai offline. Data lokal dipisah per akun (kolom `ownerUid`, database versi 4 dengan tabel `semester`). Cadangan cloud ikut menyimpan daftar semester.

## Alur pemakaian

1. **Tambah mata kuliah**: nama, SKS, semester, target nilai, tanggal EAS (opsional).
2. **Isi komponen dan bobot sendiri** sesuai RPS dosen (nama dan bobot bebas, total harus 100%).
3. **Masukkan nilai yang sudah keluar**: buka mata kuliah, ketuk komponen, isi nilai (mis. ETS = 70).
4. Lihat **nilai minimal yang dibutuhkan** di komponen yang belum keluar (mis. EAS).
5. Kalau ada lebih dari satu komponen yang belum keluar, isi **perkiraan nilai** untuk sebagian
   (mis. Quiz diperkirakan 80). Kebutuhan komponen lainnya dihitung ulang di kartu "Skenario perkiraanmu".
6. Tiap ada nilai baru, ubah nilainya dan semuanya dihitung ulang otomatis.

## Fitur

| Kebutuhan | Di mana |
|---|---|
| Dashboard | Beranda (ada chip semester + tambah semester): gauge IPS proyeksi, jumlah Aman / Waspada / Harus Dikibas, prioritas, EAS terdekat |
| CRUD mata kuliah | Daftar Mata Kuliah (FAB Tambah), form tambah/ubah, hapus di layar detail |
| CRUD komponen nilai | Nama dan bobot diisi sendiri saat tambah mata kuliah (total 100%); di layar detail bisa tambah, ubah, hapus, isi nilai |
| Perkiraan nilai | Komponen yang belum keluar bisa diberi perkiraan, nilai minimal komponen lain ikut dihitung ulang |
| Pencarian dan filter | Daftar: cari nama/dosen, filter semester, filter status |
| Hitung otomatis | Nilai minimal di komponen tersisa, status mata kuliah, IPS proyeksi dan estimasi |
| Simulasi IPS | Pilih huruf lain per mata kuliah, IPS dan kebutuhan nilai langsung dihitung ulang |
| Statistik | Grafik nilai saat ini vs target, sebaran status, tren IPS per semester |
| Pencarian real-time | Hasil Daftar berubah tiap ketikan (`combine` pada `StateFlow` query, semester, status) |
| REST API | Kartu "Kutipan semangat" di Beranda memanggil `GET https://zenquotes.io/api/random` lewat Retrofit + Gson; kalau offline atau kena batas, dipakai kutipan lokal |
| Firebase Auth | Masuk dengan email atau akun Google, daftar, lupa kata sandi (email reset), keluar; gerbang navigasi di `KibasinNavHost` |
| Semester sendiri | Mahasiswa mengisi semester yang sedang dijalani: chip **+ Semester** di Beranda dan Pengaturan, tombol di tab Semester, atau langsung lewat isian Semester di form mata kuliah. Semester kosong bisa dihapus dari daftar |
| IPS per semester dan IPK | Tab **Semester**: IPS tiap semester (final kalau semua mata kuliahnya selesai, sementara kalau belum), IPS proyeksi, SKS, jumlah status, grafik tren, dan IPK kumulatif dibobot SKS |
| Data per akun | Tiap mata kuliah punya `ownerUid`; aplikasi hanya menampilkan dan mengubah data milik akun yang sedang masuk (ganti akun di HP yang sama = data terpisah). Akun pertama yang masuk setelah pembaruan mewarisi data lama di perangkat |
| Cadangan cloud | Cadangkan dan pulihkan data nilai per akun ke Cloud Firestore (Pengaturan → Cadangan cloud) |
| Dark mode | Pengaturan: Sistem / Terang / Gelap |
| Notifikasi pengingat | Pengingat harian (WorkManager) untuk EAS dekat dan mata kuliah yang harus dikibas; ada tombol notifikasi tes |
| Penyimpanan | Room / SQLite, DataStore untuk pengaturan |

## Rumus

```
nilaiSaatIni  = Σ (bobot × nilai / 100)            untuk komponen yang sudah keluar
bobotSisa     = 100 − Σ bobot komponen yang sudah keluar
nilaiMinimal  = (target − nilaiSaatIni) / (bobotSisa / 100)
IPS           = Σ (mutu × SKS) / Σ SKS
```

Contoh: Tugas 20% = 70, Quiz 10% = 60, ETS 30% = 65, EAS 40% belum keluar, target B (66).
`nilaiSaatIni = 39,5` → `EAS minimal = (66 − 39,5) / 0,4 = 66,25`.

Skenario perkiraan: komponen yang belum keluar tapi sudah diperkirakan dihitung sebagai poin tetap,
sisanya dicari: `minimal = (target − nilaiSaatIni − poinPerkiraan) / (bobotDicari / 100)`.
Contoh: Tugas 80 (20%), ETS 70 (30%) → 37 poin. Quiz (10%) diperkirakan 80 → 8 poin.
EAS (40%) minimal = (66 − 37 − 8) / 0,4 = 52,5.

### Status mata kuliah

| Status | Aturan |
|---|---|
| Aman | nilai minimal ≤ 0, atau ≤ rata-rata komponen yang sudah keluar |
| Waspada | nilai minimal di atas rata-rata sekarang, tapi masih di bawah 90 |
| Harus Dikibas | nilai minimal antara 90 dan 100 |
| Tidak Realistis | nilai minimal lebih dari 100 (aplikasi menyarankan menurunkan target) |
| Terkibas / Belum Tercapai | semua komponen sudah terisi, target tercapai atau tidak |
| Belum Diatur | belum ada komponen nilai |

### Skala nilai (acuan ITS)

A ≥ 86 (4,0) · AB ≥ 76 (3,5) · B ≥ 66 (3,0) · BC ≥ 61 (2,5) · C ≥ 56 (2,0) · D ≥ 41 (1,0) · E (0).
Kalau perlu skala lain, ubah satu berkas: `domain/Huruf.kt`.

## Struktur project

```
app/src/main/java/com/example/kibasin/
├── KibasinApp.kt, MainActivity.kt
├── data/
│   ├── local/entity/        MataKuliah, KomponenNilai, MataKuliahWithKomponen
│   ├── local/dao/           MataKuliahDao, KomponenNilaiDao
│   ├── local/database/      KibasinDatabase (Room)
│   ├── local/repository/    KibasinRepository
│   ├── remote/              ZenQuotesApi (Retrofit), KutipanRepository
│   ├── auth/                AuthRepository (Firebase Auth)
│   ├── cloud/               CloudBackupRepository (Firestore), CadanganMapper
│   └── settings/            SettingsRepository (DataStore)
├── domain/                  Huruf, StatusMK, GradeCalculator, IpsCalculator, RiwayatCalculator, SemesterLogic, ReminderLogic, AuthValidator (logika murni)
├── notification/            NotificationHelper, ReminderWorker (WorkManager)
├── viewmodel/               Home, Daftar, Detail, Form, Simulasi, Statistik, Riwayat, Pengaturan, Auth
├── ui/
│   ├── theme/               warna, tema terang/gelap, tipografi
│   ├── navigation/          KibasinNavHost (NavHost + bottom bar)
│   └── screen/              Splash, Login, Home, Daftar, Detail, Form, Simulasi, Statistik, Riwayat, Pengaturan
│       └── component/       WaveHeader, kartu, chip, grafik
└── (test) GradeCalculatorTest, KutipanRepositoryTest, AuthValidatorTest, CadanganMapperTest, RiwayatCalculatorTest
```

Alur data: `Screen → ViewModel → Repository → DAO → Room`, hasil kembali lewat `Flow` / `StateFlow`.
Perhitungan ada di `domain/` (bukan di UI) supaya mudah dites.

## ERD

```mermaid
erDiagram
    MATA_KULIAH ||--o{ KOMPONEN_NILAI : "punya banyak"
    MATA_KULIAH {
        long id PK
        string nama
        int sks
        string dosen
        int semester
        string targetHuruf
        long tanggalUjian "nullable"
        string ownerUid "UID akun pemilik"
    }
    KOMPONEN_NILAI {
        long id PK
        long mataKuliahId FK
        string nama
        double bobot
        double nilai "nullable, null = belum keluar"
        double perkiraan "nullable, tebakan untuk komponen yang belum keluar"
    }
    SEMESTER {
        string ownerUid PK
        int nomor PK "semester yang didaftarkan pengguna"
    }
```

Tabel `SEMESTER` mencatat semester yang didaftarkan sendiri oleh pengguna (termasuk yang belum punya mata kuliah).
Hubungannya dengan `MATA_KULIAH` lewat nilai `(ownerUid, nomor)` = `(ownerUid, semester)`, tanpa foreign key,
karena semester juga boleh ada hanya dari mata kuliahnya.

Foreign key memakai `ON DELETE CASCADE`: menghapus mata kuliah ikut menghapus komponennya.
