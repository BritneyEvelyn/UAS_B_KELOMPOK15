# Klinik Embrinelle UAS (JavaFX + PostgreSQL)

Project revisi login pasien dan CS serta pemisahan riwayat transaksi.

## Perubahan
- Halaman awal meminta pengguna memilih login sebagai Customer Service atau Pasien, lalu dilanjutkan ke halaman login masing-masing (ada tombol Kembali).
- Pasien login hanya menggunakan Nomor Pasien.
- Dashboard pasien hanya menampilkan riwayat pemeriksaan dan kuitansi.
- CS login tetap memakai username dan password.
- Menu CS: Pendaftaran Pasien, Pemeriksaan & Pembayaran, Riwayat Transaksi.
- Menu kelola CS dan layanan tidak ditampilkan pada dashboard.
- Invoice dan kuitansi digabung menjadi satu fitur "Lihat Kuitansi" (jendela kuitansi di Riwayat Transaksi dan dashboard pasien).
- Tidak ada lagi file .txt hasil cetak maupun folder `output`.

## Setup database
1. Buat database PostgreSQL bernama `Project_UAS_Sem3` di pgAdmin4.
2. Pilih database tersebut lalu buka Query Tool.
3. Jalankan `sql/Project_UAS_Sem3_Create_Tables.sql`.
4. Script menambahkan contoh layanan dan akun CS awal.
   - Username: `emelli`
   - Password: `embrinelle123`
   Password plaintext seed ini akan di-hash aplikasi saat login pertama kali.

## Koneksi
Edit `src/main/java/database/PostgreSQLConnection.java` bila port, user, atau password PostgreSQL pada komputer berbeda. Database target telah diubah menjadi `Project_UAS_Sem3`.

## Menjalankan di VS Code
1. Buka folder project di VS Code.
2. Pastikan Java Extension Pack dan JavaFX SDK terpasang serta referensi JavaFX di `.vscode/settings.json` sesuai lokasi SDK komputer.
3. Pastikan JDBC PostgreSQL tersedia di `lib`/referenced libraries.
4. Jalankan `src/App.java`.

Project ini menggunakan package dan konfigurasi JavaFX dari ZIP asli; lokasi JavaFX SDK lokal perlu disesuaikan jika berbeda.
