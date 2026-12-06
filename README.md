# Smart Traffic Light Simulator

Aplikasi desktop berbasis **Java Swing** untuk simulasi lampu lalu lintas adaptif pada persimpangan empat arah (Utara, Timur, Selatan, Barat), dikembangkan sesuai dokumen OOA dan OOD.

## Penerapan Konsep PBO
- **Abstraction**: Kelas abstrak `Vehicle` dengan method abstrak `getWeight()` dan `getTypeName()`.
- **Inheritance**: `Car`, `Motorcycle`, `Truck`, dan `EmergencyVehicle` mewarisi kelas `Vehicle`.
- **Polymorphism**: Override `getWeight()` pada tiap subclass (`Motorcycle = 0.5`, `Car = 1.0`, `Truck = 2.0`, `EmergencyVehicle = 3.0`) yang dipanggil secara polimorfik oleh `Lane.getQueueScore()`.
- **Encapsulation**: Seluruh atribut pada kelas model, kontroler, simulasi, laporan, dan repositori menggunakan visibility `private` / `protected` dengan akses melalui method.

## Struktur Paket
- `smarttraffic.model`: `Vehicle`, `Car`, `Motorcycle`, `Truck`, `EmergencyVehicle`, `EmergencyRequest`, `TrafficLight`, `Lane`, `Sensor`, `Intersection`
- `smarttraffic.core`: `SignalController`, `Simulation`, `SimulationReport`, `Operator`
- `smarttraffic.repository`: `HistoryRepository` (penyimpanan riwayat lokal `simulation_history.csv`)
- `smarttraffic.ui`: `MainFrame`, `LaneStatusPanel`
- `smarttraffic.Main`: Entry point aplikasi desktop

## Cara Menjalankan
1. Jalankan `compile.bat` untuk mengompilasi semua file Java ke folder `out\`.
2. Jalankan `run.bat` untuk membuka aplikasi desktop.

## Anggota Kelompok
- Hardiana (257006111150)
- Muhammad Nibras Zahran Irawan (257006111167)
- Machdilhuda Barkah Gumilar (257006111168)
