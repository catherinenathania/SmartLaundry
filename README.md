
# SmartLaundry - Sistem Manajemen Interaktif Laundry

Proyek ini adalah aplikasi Android berbasis **Jetpack Compose** yang dirancang untuk memenuhi studi kasus mata kuliah **Pemrograman Sistem Interaktif (PSI)**. Aplikasi ini mensimulasikan alur kerja operasional laundry pintar, mulai dari antrean hingga pengambilan pakaian oleh pelanggan.

##  Fitur Utama

* **Sistem State-Driven UI**: Antarmuka aplikasi berubah secara dinamis berdasarkan status terkini dari pesanan (*Queued*, *Washing*, *Drying*, *Ironing*, *Ready*, *Picked Up*, *Cancelled*, *Unclaimed*).
* **Logika Layanan Dinamis**: Sistem secara otomatis menyesuaikan alur proses berdasarkan jenis layanan yang dipilih melalui *dropdown menu*:
    * **Cuci Kering**: Melewati tahap setrika dan langsung menuju status *Ready* setelah pengeringan.
    * **Cuci Kering Setrika**: Alur lengkap melalui semua tahapan proses.
    * **Setrika Saja**: Langsung melompat ke tahap setrika setelah antrean selesai.
* **Simulasi Progress Otomatis**: Menggunakan *Kotlin Coroutines* di ViewModel untuk memperbarui progres dan estimasi waktu (ETA) secara *real-time* setiap 5 detik.
* **Manajemen Status Pesanan**:
    * **Pembatalan**: Pesanan hanya dapat dibatalkan jika masih dalam status "Antri".
    * **Simulasi Expired**: Fitur khusus presentasi untuk mengubah status menjadi "Hangus" jika pesanan tidak diambil lebih dari satu bulan.

##  Arsitektur & Teknologi

* **Bahasa**: Kotlin.
* **UI Framework**: Jetpack Compose (Material 3).
* **Arsitektur**: MVVM (Model-View-ViewModel).
* **State Management**: `StateFlow` dan `collectAsStateWithLifecycle` untuk memastikan efisiensi penggunaan memori.
* **Dependency Injection**: ViewModel Compose.

##  Struktur File Utama

* **`LaundryModels.kt`**: Berisi definisi data class `LaundryOrder`, enum `LaundryStatus`, dan logika transisi status (`nextStatus`).
* **`LaundryViewModel.kt`**: Menangani logika bisnis, *event handling*, dan simulasi progres otomatis.
* **`SmartLaundryApp.kt`**: Implementasi UI Composable, termasuk *Add Order Card* dengan *Exposed Dropdown Menu* dan *Order Card* interaktif.
* **`MainActivity.kt`**: Entry point aplikasi yang menginisialisasi ViewModel dan Theme.

##  Prasyarat Instalasi

1.  Android Studio Ladybug | 2024.2.1 atau versi yang lebih baru.
2.  Android SDK 34 (Compile SDK).
3.  Minimum SDK 24.

---
*Dibuat untuk keperluan Studi Kasus Mata Kuliah Pemrograman Sistem Interaktif (PSI).*
