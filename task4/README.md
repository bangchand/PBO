| [Overview](../README.md) | [Task 3 · Bank OOP](../task3/README.md) | ▸ **Task 4 · Inheritance** | [Task 5 · Swing GUI](../task5/README.md) | [Task 6 · Thread & DB](../task6/README.md) |
| :---: | :---: | :---: | :---: | :---: |

# Task 4 — Bangun Datar & Ruang (Inheritance & Polymorphism)

Implementasi **Single Inheritance**, **Multilevel Inheritance**, **Method Overriding** (`@Override`), dan **Polymorphism** menggunakan hierarki kelas `Shape`.

## Hierarki Kelas

```mermaid
classDiagram
    class Shape {
        String color
        getColor() String
        setColor(String)
        printInfo()
    }
    class Square {
        double side
        calculateArea() double
        printInfo()
    }
    class Circle {
        double radius
        calculateArea() double
        printInfo()
    }
    class Cilinder {
        double height
        calculateVolume() double
        printInfo()
    }

    Shape <|-- Square
    Shape <|-- Circle
    Circle <|-- Cilinder
```

- **Single Inheritance:** `Square extends Shape` dan `Circle extends Shape`.
- **Multilevel Inheritance:** `Cilinder extends Circle` (mewarisi `radius`, `calculateArea()`, dan `color` dari `Shape`).
- **Overriding & Polymorphism:** Setiap subclass meng-override `printInfo()`. Pada `Driver.java`, objek `Cilinder` direferensikan sebagai `Circle cilinder = new Cilinder(10, 7, "yellow");`, tetapi method `printInfo()` milik `Cilinder` tetap dipanggil saat runtime.

## Daftar File

| File | Peran |
| --- | --- |
| [`Shape.java`](Shape.java) | Superclass dasar dengan atribut `color` dan method `printInfo()`. |
| [`Square.java`](Square.java) | Subclass `Shape` dengan atribut `side`, method `calculateArea()`, dan override `printInfo()`. |
| [`Circle.java`](Circle.java) | Subclass `Shape` dengan atribut `radius`, method `calculateArea()` (`22.0 / 7.0 * r * r`), dan override `printInfo()`. |
| [`Cilinder.java`](Cilinder.java) | Subclass `Circle` dengan atribut `height`, method `calculateVolume()`, dan override `printInfo()`. |
| [`Driver.java`](Driver.java) | Entry point yang menguji instansiasi dan pemanggilan polymorphic `printInfo()`. |

## Cara Menjalankan

Dari folder `task4/`:

```powershell
javac -d out *.java
java -cp out Driver
```

### Output yang Diharapkan

```text
The red shape
The blue Square, area = 25.0
The green Circle, area = 154.0
The yellow Cilinder, volume = 1540.0
```

---
← [Task 3 · Bank OOP](../task3/README.md) | [Task 5 · Swing GUI](../task5/README.md) →
