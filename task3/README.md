| [Overview](../README.md) | ▸ **Task 3 · Bank OOP** | [Task 4 · Inheritance](../task4/README.md) | [Task 5 · Swing GUI](../task5/README.md) | [Task 6 · Thread & DB](../task6/README.md) |
| :---: | :---: | :---: | :---: | :---: |

# Task 3 — Simulasi Bank (OOP & Dynamic Array)

Implementasi konsep dasar **Encapsulation**, **Object Composition** (`Bank` → `Customer` → `Account`), dan perluasan array dinamis secara manual menggunakan `System.arraycopy`.

## Konsep yang Diterapkan

- **Encapsulation:** Atribut `balance`, `firstName`, `lastName`, `account`, dan array `customers` bersifat `private` dengan akses melalui getter/setter serta method tervalidasi (`deposit`, `withdraw`).
- **Object Composition:** Objek `Bank` menampung kumpulan objek `Customer`, dan setiap `Customer` memiliki satu objek `Account`.
- **Dynamic Array Expansion:** `Bank` memulai kapasitas array `Customer[10]` dan menggandakan ukurannya otomatis dengan `System.arraycopy` saat penuh.
- **Constructor Overloading:** `Customer` menyediakan konstruktor 2 parameter (`firstName`, `lastName`) dan 3 parameter (`firstName`, `lastName`, `account`).

## Daftar File

| File | Peran |
| --- | --- |
| [`Account.java`](Account.java) | Menyimpan `balance` dan menyediakan method `deposit(double)` serta `withdraw(double)` dengan pengecekan saldo. |
| [`Customer.java`](Customer.java) | Merepresentasikan nasabah (`firstName`, `lastName`) yang terhubung ke satu `Account`. |
| [`Bank.java`](Bank.java) | Mengelola array dinamis `Customer[]`, method `addCustomer`, `getCustomer`, dan `getNumOfCustomers`. |
| [`BankDemo.java`](BankDemo.java) | Entry point untuk mensimulasikan pembuatan nasabah, deposit, dan penarikan saldo. |

## Cara Menjalankan

Dari folder `task3/`:

```powershell
javac -d out *.java
java -cp out BankDemo
```

### Output yang Diharapkan

```text
Customer 1: Anas Amrullah
Saldo: Rp 100000.0
Deposit 500000 -> Saldo: Rp 600000.0
Withdraw 150000 -> Saldo: Rp 450000.0

Customer 2: Asep Setiawan
Saldo: Rp 500000.0

Total nasabah: 2
```

---
← [Overview](../README.md) | [Task 4 · Inheritance](../task4/README.md) →
