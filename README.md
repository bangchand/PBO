| ▸ **Overview** | [Task 3 · Bank OOP](task3/README.md) | [Task 4 · Inheritance](task4/README.md) | [Task 5 · Swing GUI](task5/README.md) | [Task 6 · Thread & DB](task6/README.md) |
| :---: | :---: | :---: | :---: | :---: |

# Pemrograman Berorientasi Objek (PBO) — Java

Repositori kumpulan tugas dan studi kasus mata kuliah **Pemrograman Berorientasi Objek (PBO)** menggunakan Java. Gunakan **tab di bagian atas** untuk berpindah antar dokumentasi setiap tugas.

## Daftar Tugas

| Task | Topik Utama | Entry Point | Dokumentasi |
| --- | --- | --- | --- |
| **Task 3** | Encapsulation, Object Composition & Dynamic Array | `task3/BankDemo.java` | [Buka Tab →](task3/README.md) |
| **Task 4** | Single & Multilevel Inheritance, Overriding & Polymorphism | `task4/Driver.java` | [Buka Tab →](task4/README.md) |
| **Task 5** | Java Swing GUI & Event Handling (`ActionListener`) | `task5/PasswordGeneratorGUI.java` | [Buka Tab →](task5/README.md) |
| **Task 6** | Java Thread, JDBC DAO, Transaction & Swing GUI (`instabase_db`) | `task6/src/gui/InstabaseGUI.java` | [Buka Tab →](task6/README.md) |

## Struktur Repositori

```text
PBO/
├── .gitignore
├── .vscode/
│   └── settings.json                  # Referenced Libraries (task6/lib/*.jar)
├── README.md                          # Overview (halaman ini)
├── task3/
│   ├── README.md                      # Tab Task 3 · Bank OOP
│   ├── Account.java
│   ├── Bank.java
│   ├── BankDemo.java
│   └── Customer.java
├── task4/
│   ├── README.md                      # Tab Task 4 · Inheritance
│   ├── Cilinder.java
│   ├── Circle.java
│   ├── Driver.java
│   ├── Shape.java
│   └── Square.java
├── task5/
│   ├── README.md                      # Tab Task 5 · Swing GUI
│   ├── assets/
│   │   └── preview.png                # Screenshot tampilan GUI
│   └── PasswordGeneratorGUI.java
└── task6/
    ├── .vscode/
    │   └── settings.json              # Referenced Libraries lokal (lib/*.jar)
    ├── README.md                      # Tab Task 6 · Thread & DB
    ├── examples/
    │   ├── DBConnectTest.java         # Demo koneksi JDBC dasar
    │   └── StudentGUI.java            # Demo Swing + JDBC sederhana
    ├── lib/
    │   └── mysql-connector-j-26.10.0.jar
    ├── out/                           # Bytecode hasil kompilasi (diabaikan git)
    └── src/
        ├── model/ (User.java, Song.java, Post.java)
        ├── dao/   (DBUtil.java, UserDAO.java, SongDAO.java, PostDAO.java, PostDAOTest.java)
        └── gui/   (InstabaseGUI.java)
```

## Prasyarat

- **JDK 17+** (`java` dan `javac` tersedia di `PATH`)
- **MySQL 8.0** + **MySQL Connector/J** (`task6/lib/mysql-connector-j-26.10.0.jar`) khusus untuk **Task 6**
- File hasil kompilasi (`*.class`, `**/out/`) otomatis diabaikan oleh [`.gitignore`](.gitignore) agar folder source tetap bersih.
