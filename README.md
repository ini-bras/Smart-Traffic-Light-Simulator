# Smart Traffic Light Simulator

Aplikasi desktop berbasis Java Swing untuk simulasi lampu lalu lintas adaptif pada persimpangan empat arah (Utara, Timur, Selatan, Barat).

## Penerapan Konsep
- **Abstraction**: Kelas abstrak `Vehicle` dengan method abstrak `getWeight()` dan `getTypeName()`.
- **Inheritance**: `Car`, `Motorcycle`, `Truck`, dan `EmergencyVehicle` mewarisi kelas `Vehicle`.
- **Polymorphism**: Override `getWeight()` pada tiap subclass (`Motorcycle = 0.5`, `Car = 1.0`, `Truck = 2.0`, `EmergencyVehicle = 3.0`) yang dipanggil secara polimorfik oleh `Lane.getQueueScore()`.
- **Encapsulation**: Seluruh atribut pada kelas model, kontroler, simulasi, laporan, dan repositori menggunakan visibility `private` / `protected` dengan akses melalui method.

## Cara Menjalankan
1. Jalankan `compile.bat` untuk mengompilasi semua file Java ke folder `out\`.
2. Jalankan `run.bat` untuk membuka aplikasi desktop.

## Anggota Kelompok
Project ini dikembangkan oleh:
- Hardiana (257006111150)
- Muhammad Nibras Zahran Irawan (257006111167)
- Machdilhuda Barkah Gumilar (257006111168)
