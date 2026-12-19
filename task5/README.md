| [Overview](../README.md) | [Task 3 · Bank OOP](../task3/README.md) | [Task 4 · Inheritance](../task4/README.md) | ▸ **Task 5 · Swing GUI** | [Task 6 · Thread & DB](../task6/README.md) |
| :---: | :---: | :---: | :---: | :---: |

# Task 5 — Generator Password GUI (Java Swing)

Aplikasi GUI Java Swing sederhana 1 halaman untuk membuat password acak menggunakan [`PasswordGeneratorGUI.java`](PasswordGeneratorGUI.java).

## Preview

![Tampilan Aplikasi Generator Password](assets/preview.png)

## Eksplorasi Komponen GUI

| Requirement | Implementasi di `PasswordGeneratorGUI.java` |
| --- | --- |
| **Top-Level Container Class** | `JFrame` (`frame`, baris 41) |
| **Intermediate Container Class** | `JPanel` (`root`, `opsiPanel`, `panjangPanel`, `bawahPanel`, `tombolPanel`) |
| **Atomic Component Class** | `JLabel`, `JComboBox`, `JCheckBox`, `JTextField`, `JButton` |
| **Layout Classes (min. 2)** | 3 layout: `BorderLayout`, `GridLayout`, dan `FlowLayout` |
| **Event Listener (Method Override)** | `implements ActionListener` (baris 18), didaftarkan dengan `addActionListener(this)` (baris 81–82), dan override `@Override public void actionPerformed(ActionEvent e)` (baris 99–106) |

## Daftar File

| File | Peran |
| --- | --- |
| [`PasswordGeneratorGUI.java`](PasswordGeneratorGUI.java) | Aplikasi GUI Swing generator password dengan opsi panjang, huruf besar, angka, simbol, indikator kekuatan, dan tombol salin. |
| [`assets/preview.png`](assets/preview.png) | Tangkapan layar tampilan aplikasi Generator Password. |

## Cara Menjalankan

Dari folder `task5/`:

```powershell
javac -d out PasswordGeneratorGUI.java
java -cp out PasswordGeneratorGUI
```

---
← [Task 4 · Inheritance](../task4/README.md) | [Task 6 · Thread & DB](../task6/README.md) →
