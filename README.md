# Task 5 - Generator Password GUI

Aplikasi GUI Java Swing sederhana 1 halaman untuk membuat password acak menggunakan [PasswordGeneratorGUI.java](task5/PasswordGeneratorGUI.java).

## Preview

![Tampilan Aplikasi Generator Password](image.png)

## Eksplorasi Komponen GUI

| Requirement | Implementasi di `PasswordGeneratorGUI.java` |
| --- | --- |
| **Top-Level Container Class** | `JFrame` (`frame`, baris 41) |
| **Intermediate Container Class** | `JPanel` (`root`, `opsiPanel`, `panjangPanel`, `bawahPanel`, `tombolPanel`) |
| **Atomic Component Class** | `JLabel`, `JComboBox`, `JCheckBox`, `JTextField`, `JButton` |
| **Layout Classes (min. 2)** | 3 layout: `BorderLayout`, `GridLayout`, dan `FlowLayout` |
| **Event Listener (Method Override)** | `implements ActionListener` (baris 18), didaftarkan dengan `addActionListener(this)` (baris 81–82), dan override `@Override public void actionPerformed(ActionEvent e)` (baris 99–106) |

## Cara Menjalankan

```bash
cd task5
javac PasswordGeneratorGUI.java
java PasswordGeneratorGUI
```
