| [Overview](../README.md) | [Task 3 · Bank OOP](../task3/README.md) | [Task 4 · Inheritance](../task4/README.md) | [Task 5 · Swing GUI](../task5/README.md) | ▸ **Task 6 · Thread & DB** |
| :---: | :---: | :---: | :---: | :---: |

# Task 6 — Instabase Post Manager (Java Thread + JDBC DAO + Swing GUI)

Studi kasus integrasi **Java Thread**, **JDBC (MySQL)**, **DAO Pattern dengan Transaction**, dan **Java Swing GUI** menggunakan database MySQL `instabase_db`.

> **Catatan database:** Di MySQL lokal terdapat `instabase` (kosong), `insta_db` (kosong), dan **`instabase_db`** (17 tabel lengkap berisi data, termasuk `user`, `song`, `post`, `text_post`, `image_post`, `story_post`, `like_activity`, dan `comment_activity`). Project ini terhubung ke `instabase_db`.

## Struktur Project

```text
task6/
├── .vscode/
│   └── settings.json                        # Referenced Libraries (lib/*.jar)
├── examples/
│   ├── DBConnectTest.java                   # Demo awal pengujian koneksi JDBC
│   └── StudentGUI.java                      # Demo awal Swing + JDBC tanpa DAO/Thread
├── lib/
│   └── mysql-connector-j-26.10.0.jar        # MySQL JDBC Driver (Referenced Library)
├── out/                                     # Bytecode hasil kompilasi (diabaikan git)
├── src/
│   ├── model/
│   │   ├── User.java                        # Model tabel `user`
│   │   ├── Song.java                        # Model tabel `song`
│   │   └── Post.java                        # Model gabungan `post` + subtype + hitung like/comment
│   ├── dao/
│   │   ├── DBUtil.java                      # Konfigurasi koneksi JDBC ke `instabase_db`
│   │   ├── UserDAO.java                     # READ daftar user (PreparedStatement + ResultSet)
│   │   ├── SongDAO.java                     # READ daftar lagu (PreparedStatement + ResultSet)
│   │   ├── PostDAO.java                     # CRUD transactional (commit/rollback) multi-tabel
│   │   └── PostDAOTest.java                 # Automated test non-destruktif DAO & rollback
│   └── gui/
│       └── InstabaseGUI.java                # Swing GUI dengan background Thread + invokeLater
└── README.md
```

## Setup MySQL Connector JAR di VS Code

1. `mysql-connector-j-26.10.0.jar` tersimpan rapi di [`lib/mysql-connector-j-26.10.0.jar`](lib/mysql-connector-j-26.10.0.jar) (folder arsip hasil ekstrak sudah dibersihkan).
2. Konfigurasi `java.project.referencedLibraries` sudah diatur di:
   - [`../.vscode/settings.json`](../.vscode/settings.json) (`task6/lib/*.jar`)
   - [`.vscode/settings.json`](.vscode/settings.json) (`lib/*.jar`)
3. Di VS Code, buka panel **JAVA PROJECTS → Referenced Libraries** untuk memastikan `mysql-connector-j-26.10.0.jar` terdaftar.

## Arsitektur DAO & Transaction (`PostDAO`)

- **Connection & Driver:** [`DBUtil.getConnection()`](src/dao/DBUtil.java) memakai `com.mysql.cj.jdbc.Driver` ke `jdbc:mysql://localhost:3306/instabase_db?useSSL=false&allowPublicKeyRetrieval=true&serverTimezone=UTC` (`root` / `root`).
- **PreparedStatement & ResultSet:** Seluruh query pencarian, filter, dan CRUD menggunakan `PreparedStatement` untuk mencegah SQL Injection dan memetakan baris dari `ResultSet`.
- **Transaction (`setAutoCommit(false)` → `commit()` / `rollback()`):**
  - **CREATE (`insertPost`):** Mengambil `MAX(Post_id) + 1` dengan `FOR UPDATE` (karena `Post_id` bukan `AUTO_INCREMENT`), menyisipkan ke `post`, lalu menyisipkan ke tabel subtype (`text_post` / `image_post` / `story_post`) dalam satu transaksi.
  - **UPDATE (`updatePost`):** Memperbarui `post`, menghapus baris subtype lama (menangani pergantian tipe `text` / `image` / `story`), lalu menyisipkan subtype baru (sambil mempertahankan `Expiration_timestamp` story bila sudah ada).
  - **DELETE (`deletePost`):** Memutus referensi self-FK `Parent_comment_id`, menghapus baris anak (`comment_activity`, `like_activity`, `repost_activity`, `tag_activity`, `highlight_post`, `text_post`, `image_post`, `story_post`), lalu menghapus baris induk `post` secara atomik.

## Pola Threading + Swing GUI (`InstabaseGUI`)

Setiap aksi database di [`InstabaseGUI.java`](src/gui/InstabaseGUI.java) mengikuti alur:

```text
Click handler (EDT)
  → Validasi input & ambil snapshot nilai form
  → Disable tombol & tampilkan label status ("Saving..." / "Updating..." / "Deleting..." / "Loading...")
  → Jalankan DAO di background Thread ("DB-Save-1", "DB-Load-2", ...)
  → Kembali ke EDT via SwingUtilities.invokeLater(...)
  → Update JTable, reset form, aktifkan kembali tombol, dan tampilkan bukti nama thread
```

Checkbox **Simulate DB delay (1.2s)** aktif secara default agar status `"Saving..."`, progress bar, tombol yang nonaktif, dan UI yang tetap responsif mudah diamati pada MySQL localhost yang cepat.

## Cara Compile & Run

Jalankan dari folder `task6/`:

### 1. Compile

```powershell
javac -cp "lib\mysql-connector-j-26.10.0.jar" -d "out" src\model\*.java src\dao\*.java src\gui\*.java
```

### 2. Jalankan Pengujian DAO & Transaction

```powershell
java -cp "out;lib\mysql-connector-j-26.10.0.jar" dao.PostDAOTest
```

### 3. Jalankan Aplikasi Swing GUI

```powershell
java -cp "out;lib\mysql-connector-j-26.10.0.jar" gui.InstabaseGUI
```

---
← [Task 5 · Swing GUI](../task5/README.md) | [Back to Overview](../README.md) ⤴
