# Suplaihub

Suplaihub is a B2B supplier catalog application designed specifically for campus projects. The application facilitates procurement needs such as raw materials, packaging, logistics, machinery, and B2B services. It consists of an **Android** client/supplier mobile app (Kotlin, XML Views, Retrofit) and a **Node.js + TypeScript** REST API backend with role-based JWT authentication, product catalog management for suppliers, catalog search and discovery for clients, as well as shopping cart and checkout simulations.

![Kotlin](https://img.shields.io/badge/Kotlin-Android-7F52FF?style=flat-square&logo=kotlin&logoColor=white)
![TypeScript](https://img.shields.io/badge/TypeScript-v5.0-3178C6?style=flat-square&logo=typescript&logoColor=white)
![Express.js](https://img.shields.io/badge/Express.js-Framework-000000?style=flat-square&logo=express&logoColor=white)
![Node.js](https://img.shields.io/badge/Node.js-v18%2B-339933?style=flat-square&logo=nodedotjs&logoColor=white)
![PostgreSQL](https://img.shields.io/badge/PostgreSQL-555555?style=flat-square&logo=postgresql&logoColor=white)
![JWT](https://img.shields.io/badge/JWT-HS256-000000?style=flat-square&logo=jsonwebtokens&logoColor=white)

---

## Tech Stack

| <div align="center">Category</div> | <div align="center">Technology</div> |
| :--- | :--- |
| **Android Frontend** | Kotlin, XML Layouts (AppCompat, Material Design, ConstraintLayout, RecyclerView), Single-Activity + Fragments |
| **Android Networking & Async** | Retrofit 2, Gson Converter, OkHttp 3 (Auth & Logging Interceptor), Kotlin Coroutines, Lifecycle (`lifecycleScope`) |
| **Android SDK** | Min SDK 35, Compile/Target SDK 37 |
| **Backend** | TypeScript |
| **Runtime Environment** | Node.js |
| **Backend Framework** | Express.js |
| **Database** | PostgreSQL (Supabase) |
| **Authentication** | JSON Web Token (JWT) & bcryptjs |
| **Logger** | [winstonjs/winston](https://github.com/winstonjs/winston) |
| **API Documentation** | Swagger (`swagger-autogen` & `swagger-ui-express`) |
| **Environment Management** | dotenv |

---

## Fitur Aplikasi

### 1. Autentikasi & Manajemen Sesi
- **Splash Screen & Auto-Login (`SplashActivity`)**: Memeriksa sesi JWT tersimpan di `SharedPreferences` melalui `SessionManager`. Jika sudah login, pengguna langsung diarahkan ke halaman sesuai role (`client` → `MainActivity`, `supplier` → `SupplierDashboardActivity`).
- **Login (`LoginActivity`)**: Masuk menggunakan email dan kata sandi dengan fitur toggle lihat/sembunyikan password serta autentikasi JWT.
- **Registrasi Multi-Role (`RegisterActivity`)**: Daftar akun baru dengan pilihan tab peran **Client** atau **Supplier**. Untuk role `supplier`, backend otomatis membuat entri profil di tabel `suppliers`.
- **Token Interceptor (`AuthInterceptor`)**: Setiap permintaan HTTP dari Retrofit otomatis menyisipkan header `Authorization: Bearer <token>`.
- **Logout**: Menghapus seluruh data sesi lokal (`clearSession()`) dan mengembalikan pengguna ke `SplashActivity`.

### 2. Fitur Client (`MainActivity`)
Menggunakan pola **Single-Activity + Fragments** dengan custom bottom navigation (`Home`, `Search`, `Account`) yang dikelola oleh `ClientNavHelper`.
- **Beranda (`HomeFragment`)**:
  - Banner eksplorasi supplier dan akses cepat ke keranjang belanja.
  - Pintasan 5 kategori pengadaan: *Bahan Baku Plastik*, *Kemasan*, *Logistik*, *Mesin*, dan *Jasa B2B* (dengan badge jumlah kategori dari server).
  - Daftar supplier yang dikelompokkan secara dinamis dari data produk (`GET /api/products`), menampilkan ringkasan kategori, jumlah produk, dan harga mulai dari yang termurah.
- **Pencarian & Filter (`SearchFragment`)**:
  - Pencarian real-time berdasarkan nama produk, kategori, atau nama supplier.
  - Switch tab **Produk** (grid 2 kolom) dan **Supplier** (list card dengan toggle favorit lokal).
  - Menampilkan alamat pengiriman aktif dari profil pengguna.
  - Tombol tambah langsung produk ke keranjang (`POST /api/cart/add`).
- **Detail Supplier (`SupplierDetailFragment`)**:
  - Menampilkan nama dan alamat supplier serta katalog produk milik supplier tersebut dalam grid 2 kolom.
  - Mendukung penambahan produk langsung ke keranjang.
- **Keranjang Belanja & Checkout (`CartFragment`)**:
  - Menampilkan item keranjang dari server (`GET /api/cart`).
  - Checkbox pilihan item dengan kalkulasi total harga otomatis (format Rupiah via `FormatUtils`).
  - Ubah kuantitas (`+`/`-`) via `PUT /api/cart/item/{id}` dan hapus item via `DELETE /api/cart/item/{id}`.
  - Simulasi checkout via `POST /api/cart/checkout` yang memvalidasi keranjang dan mengosongkan item setelah berhasil.
- **Profil Client (`ProfileFragment`)**:
  - Menampilkan inisial avatar, nama lengkap, email, tipe akun, tanggal pembuatan akun, dan alamat pengiriman.
  - Edit nama lengkap dan alamat pengiriman melalui dialog (`PUT /api/users/me`) yang langsung disinkronkan ke `SessionManager`.

### 3. Fitur Supplier (`SupplierDashboardActivity`)
Menggunakan pola **Single-Activity + Fragments** dengan custom bottom navigation (`Home`, `Account`) yang dikelola oleh `SupplierNavHelper`.
- **Dashboard Katalog (`SupplierDashboardFragment`)**:
  - Menampilkan total jumlah produk milik supplier (`GET /api/products/my-products`).
  - Daftar produk lengkap dengan kategori, harga, satuan, dan stok.
  - Aksi **Edit** dan **Hapus** produk (dengan dialog konfirmasi sebelum memanggil `DELETE /api/products/{id}`).
- **Tambah Produk (`AddProductFragment`)**:
  - Form input nama produk, harga grosir, stok, dan pilihan kategori menggunakan `PopupMenu` dari `GET /api/products/categories` (`POST /api/products`, satuan default `kg`).
  - *Catatan: Upload foto produk saat ini belum tersedia di server.*
- **Edit Produk (`EditProductFragment`)**:
  - Form pembaruan produk dengan prefill data saat ini (nama, harga, stok, kategori, satuan) melalui `PUT /api/products/{id}`.
- **Profil Supplier (`SupplierProfileFragment`)**:
  - Menampilkan inisial avatar, nama, email, tipe akun, tanggal pembuatan akun, dan alamat perusahaan.
  - Edit nama (backend otomatis menyinkronkan `company_name` dengan `full_name` bila `company_name` tidak dikirim eksplisit) dan edit alamat perusahaan melalui dialog (`PUT /api/users/me`).

---

## Ringkasan API Backend

Dokumentasi interaktif Swagger UI tersedia di endpoint `/api-docs` saat server berjalan.

| Prefix | Method | Endpoint | Akses | Deskripsi |
| :--- | :---: | :--- | :---: | :--- |
| `/api/auth` | `POST` | `/register` | Publik | Registrasi akun `client` atau `supplier` |
| `/api/auth` | `POST` | `/login` | Publik | Login dan penerbitan token JWT (masa berlaku 7 hari) |
| `/api/users` | `GET` | `/me` | Authenticated | Mengambil profil pengguna yang sedang login |
| `/api/users` | `PUT` | `/me` | Authenticated | Memperbarui profil pengguna (dan `suppliers` jika role `supplier`) |
| `/api/products` | `GET` | `/` | Publik | Mengambil semua produk beserta kategori & data supplier |
| `/api/products` | `GET` | `/categories` | Publik | Mengambil semua kategori produk |
| `/api/products` | `GET` | `/my-products` | `supplier` | Mengambil daftar produk milik supplier yang sedang login |
| `/api/products` | `POST` | `/` | `supplier` | Menambahkan produk baru |
| `/api/products` | `PUT` | `/:id` | `supplier` | Memperbarui produk milik supplier |
| `/api/products` | `DELETE` | `/:id` | `supplier` | Menghapus produk milik supplier |
| `/api/cart` | `GET` | `/` | `client` | Mengambil keranjang belanja beserta detail produk |
| `/api/cart` | `POST` | `/add` | `client` | Menambahkan produk ke keranjang |
| `/api/cart` | `PUT` | `/item/:id` | `client` | Memperbarui kuantitas item di keranjang |
| `/api/cart` | `DELETE` | `/item/:id` | `client` | Menghapus item dari keranjang |
| `/api/cart` | `POST` | `/checkout` | `client` | Simulasi checkout dan mengosongkan keranjang |

---

## Arsitektur Folder Android

### Diagram Alur Arsitektur

```mermaid
flowchart TD
    subgraph UI["Presentation / UI Layer (com.example.suplaihub)"]
        Auth["Auth Activities\nSplashActivity • LoginActivity • RegisterActivity"]
        ClientHost["Client Host: MainActivity\nHome • Search • SupplierDetail • Cart • Profile"]
        SupplierHost["Supplier Host: SupplierDashboardActivity\nDashboard • AddProduct • EditProduct • SupplierProfile"]
        Helpers["Navigation Helpers\nClientNavHelper • SupplierNavHelper"]
    end

    subgraph AdapterModel["UI Adapters & Local Models"]
        Adapters["adapter/\nHomeAdapter • CategoryAdapter\nSupplierAdapter • ProductSearchAdapter"]
        UiModels["model/\nCategory • HomeItem • Product • Supplier"]
    end

    subgraph Data["Data Layer (data/)"]
        Repo["data/repository/\nAuth • User • Product • Cart Repository"]
        Api["data/api/\nApiClient • AuthInterceptor • SessionManager\nAuth/User/Product/Cart ApiService"]
        Dto["data/model/\nApiResponse • Auth/User/Product/Cart Models"]
        Util["data/util/\nFormatUtils"]
    end

    subgraph Backend["Backend REST API (Node.js + Express)"]
        Server["http://127.0.0.1:3000/api/*"]
    end

    Auth --> Repo
    ClientHost --> Helpers
    SupplierHost --> Helpers
    ClientHost --> Adapters
    Adapters --> UiModels
    ClientHost --> Repo
    SupplierHost --> Repo
    ClientHost --> Util
    SupplierHost --> Util
    Repo --> Api
    Repo --> Dto
    Api --> Server
```

### Struktur Folder Android

```text
Android/
├── app/
│   ├── build.gradle.kts                      # Konfigurasi SDK, plugin, dan dependency aplikasi
│   └── src/
│       └── main/
│           ├── AndroidManifest.xml           # Registrasi Activity, permission INTERNET, & cleartext traffic
│           ├── java/com/example/suplaihub/
│           │   ├── SplashActivity.kt         # Entry point & pengecekan sesi auto-login
│           │   ├── LoginActivity.kt          # Halaman login
│           │   ├── RegisterActivity.kt       # Halaman registrasi (Client / Supplier)
│           │   ├── MainActivity.kt           # Single-Activity host untuk fitur Client
│           │   ├── HomeFragment.kt           # Beranda Client (kategori & daftar supplier)
│           │   ├── SearchFragment.kt         # Pencarian produk & supplier
│           │   ├── SupplierDetailFragment.kt # Detail supplier & katalog produknya
│           │   ├── CartFragment.kt           # Keranjang belanja & simulasi checkout
│           │   ├── ProfileFragment.kt        # Profil Client (lihat & edit nama/alamat)
│           │   ├── ClientNavHelper.kt        # Helper state aktif bottom navigation Client
│           │   ├── SupplierDashboardActivity.kt # Single-Activity host untuk fitur Supplier
│           │   ├── SupplierDashboardFragment.kt # Dashboard katalog produk milik Supplier
│           │   ├── AddProductFragment.kt     # Form tambah produk baru
│           │   ├── EditProductFragment.kt    # Form ubah produk
│           │   ├── SupplierProfileFragment.kt # Profil Supplier (lihat & edit nama/alamat)
│           │   ├── SupplierNavHelper.kt      # Helper state aktif bottom navigation Supplier
│           │   ├── adapter/                  # Adapter RecyclerView (komponen UI lama/pendukung)
│           │   │   ├── CategoryAdapter.kt
│           │   │   ├── HomeAdapter.kt
│           │   │   ├── ProductSearchAdapter.kt
│           │   │   └── SupplierAdapter.kt
│           │   ├── model/                    # Model UI lokal (non-DTO)
│           │   │   ├── Category.kt
│           │   │   ├── HomeItem.kt
│           │   │   ├── Product.kt
│           │   │   └── Supplier.kt
│           │   └── data/                     # Layer akses data & jaringan
│           │       ├── api/                  # Konfigurasi Retrofit, OkHttp, Session & Endpoint API
│           │       │   ├── ApiClient.kt
│           │       │   ├── AuthInterceptor.kt
│           │       │   ├── SessionManager.kt
│           │       │   ├── AuthApiService.kt
│           │       │   ├── UserApiService.kt
│           │       │   ├── ProductApiService.kt
│           │       │   └── CartApiService.kt
│           │       ├── model/                # DTO Request & Response JSON (Gson)
│           │       │   ├── ApiResponse.kt
│           │       │   ├── AuthModels.kt
│           │       │   ├── UserModels.kt
│           │       │   ├── ProductModels.kt
│           │       │   └── CartModels.kt
│           │       ├── repository/           # Abstraksi pemanggilan API & error handling
│           │       │   ├── AuthRepository.kt
│           │       │   ├── UserRepository.kt
│           │       │   ├── ProductRepository.kt
│           │       │   └── CartRepository.kt
│           │       └── util/
│           │           └── FormatUtils.kt    # Helper format Rupiah, angka, inisial, & tanggal
│           └── res/
│               ├── layout/                   # 30 file XML (activity, fragment, item card, bottom nav)
│               ├── drawable/                 # 97 aset XML shape, selector, & ikon vektor
│               ├── drawable-nodpi/           # 15 gambar PNG (logo Suplaihub & gambar produk/supplier)
│               ├── font/                     # Font Poppins (Regular, Medium, SemiBold, Bold)
│               ├── menu/                     # Definisi menu bottom navigation
│               ├── values/                   # Warna, string, & tema aplikasi
│               ├── values-night/             # Konfigurasi tema dark mode
│               ├── mipmap-*/                 # Launcher icons multi-densitas
│               └── xml/                      # Aturan backup & data extraction
├── gradle/
│   └── libs.versions.toml                    # Version catalog seluruh library Android
├── build.gradle.kts
└── settings.gradle.kts
```

---

## Backend Architecture

This backend strictly adheres to a **Layered Architecture (MVC)** pattern. Each layer has a single responsibility and communicates only with its direct neighbor.

```text
config/       → Environment loading (.env) and Supabase database connection initialization
middlewares/  → JWT verification and role-based access enforcement
controllers/  → HTTP request/response handling, input validation, and response formatting
models/       → Data interface definitions and direct database queries via Supabase
utils/        → Shared helper functions (password hashing, JWT generation & verification, Winston logger)
routes/       → Centralized route declarations and middleware attachment

HTTP Request
  → Global Middleware (CORS, Express JSON Parser, Winston Logger)
  → Route Layer (URL Routing, Auth Middleware / JWT Verification)
  → Controller Layer (Validate Input, Sanitize Payload)
  → Model Layer (Data Abstraction, Business Logic, Ownership Check)
  → Database Client (Supabase JS SDK)
  → Supabase PostgreSQL Database
```
