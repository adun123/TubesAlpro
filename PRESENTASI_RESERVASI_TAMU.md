# Presentasi - Bagian Reservasi & Data Tamu
## StayEase Hotel Management System

---

## 1. Penjelasan Class Diagram (Bagian Saya)

### Class yang menjadi tanggung jawab saya:

```
+------------------+       +------------------+       +--------------------+
|      Tamu        |       |    Reservasi     |       |   <<abstract>>     |
+------------------+       +------------------+       |      Kamar         |
| - idTamu         |       | - idReservasi    |       +--------------------+
| - nama           |       | - tamu: Tamu     |------>| - nomorKamar       |
| - noTelepon      |<------| - kamar: Kamar   |       | - hargaKamar       |
+------------------+       | - tanggalCheckIn |       | - statusKamar      |
| + getIdTamu()    |       | - tanggalCheckOut|       +--------------------+
| + getNama()      |       | - durasiMenginap |       | + hitungTotalHarga()|
| + getNoTelepon() |       | - totalBiaya     |       | + getTipeKamar()   |
| + setNama()      |       | - statusReservasi|       +--------------------+
| + setNoTelepon() |       +------------------+              /       \
+------------------+       | + hitungDurasi() |             /         \
                           | + hitungTotal()  |   +-----------+  +-----------+
                           | + konfirmasi()   |   | KamarStd  |  | KamarVIP  |
                           | + batalkan()     |   +-----------+  +-----------+
                           +------------------+

+--------------------+
| <<enum>>           |
| StatusReservasi    |
+--------------------+
| DIBOOKING          |
| CHECK_IN           |
| CHECK_OUT          |
| DIBATALKAN         |
+--------------------+
```

### Relasi:
- **Reservasi → Tamu** = Association (reservasi menyimpan referensi ke objek Tamu)
- **Reservasi → Kamar** = Association (reservasi menyimpan referensi ke objek Kamar)
- **Reservasi → StatusReservasi** = Dependency (menggunakan enum untuk state)

---

## 2. Implementasi Konsep OOP

### A. Encapsulation

**File:** `model/Tamu.java`

```java
public class Tamu {
    private String idTamu;      // private, tidak bisa diakses langsung
    private String nama;
    private String noTelepon;

    // Akses hanya melalui getter/setter
    public String getIdTamu() { return idTamu; }
    public String getNama() { return nama; }
    public void setNama(String nama) { this.nama = nama; }
}
```

**Penjelasan:** Semua atribut dibuat private. Dunia luar hanya bisa mengakses data melalui method getter dan setter. Ini melindungi data dari perubahan yang tidak sah.

---

### B. Association

**File:** `model/Reservasi.java`

```java
public class Reservasi {
    private Tamu tamu;      // relasi ke class Tamu
    private Kamar kamar;    // relasi ke class Kamar

    public Reservasi(String idReservasi, Tamu tamu, Kamar kamar, 
                     LocalDate tanggalCheckIn, LocalDate tanggalCheckOut) {
        this.tamu = tamu;
        this.kamar = kamar;
        // ...
    }
}
```

**Penjelasan:** Class Reservasi tidak berdiri sendiri. Dia membutuhkan objek Tamu (siapa yang booking) dan objek Kamar (kamar mana yang dibooking). Ini adalah hubungan association — satu reservasi terhubung dengan satu tamu dan satu kamar.

---

### C. Polymorphism

**File:** `model/Reservasi.java`

```java
public void hitungTotalBiaya() {
    this.totalBiaya = kamar.hitungTotalHarga(durasiMenginap);
}
```

**Penjelasan:** Method `hitungTotalHarga()` dipanggil pada objek `kamar`, tapi hasilnya berbeda tergantung tipe kamar:
- **KamarStandard:** `harga × durasi` → misal 350.000 × 3 = 1.050.000
- **KamarVIP:** `(harga + biayaTambahan) × durasi` → misal (750.000 + 150.000) × 3 = 2.700.000

Kita tidak perlu tahu tipe kamarnya apa. Cukup panggil method yang sama, hasilnya otomatis sesuai tipe. Inilah polymorphism.

---

### D. Abstract Class (Dependency ke Abstraksi)

```java
// Reservasi bergantung pada Kamar (abstract), bukan KamarStandard/KamarVIP langsung
private Kamar kamar;  // tipe abstract class
```

**Penjelasan:** Reservasi menyimpan referensi ke abstract class `Kamar`, bukan ke class konkret. Jadi kalau nanti ada tipe kamar baru (misal KamarSuite), Reservasi tidak perlu diubah sama sekali.

---

### E. Enum untuk State Management

**File:** `model/StatusReservasi.java`

```java
public enum StatusReservasi {
    DIBOOKING,    // baru dibuat
    CHECK_IN,     // tamu sudah masuk
    CHECK_OUT,    // tamu sudah keluar
    DIBATALKAN    // reservasi dibatalkan
}
```

**Alur status:**
```
DIBOOKING → CHECK_IN → CHECK_OUT
    ↓
DIBATALKAN
```

---

## 3. Demo yang Ditunjukkan

### Langkah demo:

1. **Login** sebagai admin/resepsionis
2. **Data Tamu** → klik menu, tambah tamu baru (isi nama & no telepon)
3. **Reservasi** → buat reservasi baru:
   - Pilih tamu yang sudah diinput
   - Pilih kamar yang tersedia
   - Isi tanggal check-in dan check-out
   - Submit → reservasi berhasil, kamar otomatis jadi DIBOOKING
4. **Validasi error** → coba input tanggal check-out ≤ check-in → muncul pesan error
5. **Batalkan reservasi** → klik batal, status jadi DIBATALKAN, kamar kembali TERSEDIA

---

## 4. Contoh Narasi Presentasi (3-5 menit)

> "Bagian saya adalah sistem Reservasi dan Data Tamu.
>
> Di class diagram, bisa dilihat class Reservasi memiliki relasi association ke class Tamu dan class Kamar. Artinya setiap reservasi pasti terhubung dengan satu tamu dan satu kamar.
>
> Untuk implementasi OOP:
>
> Pertama, **encapsulation** — semua atribut di class Tamu dan Reservasi dibuat private, diakses melalui getter/setter.
>
> Kedua, **association** — Reservasi menyimpan objek Tamu dan Kamar sebagai atributnya. Ini menunjukkan hubungan antar class.
>
> Ketiga, **polymorphism** — saat menghitung total biaya, Reservasi memanggil method hitungTotalHarga() dari Kamar. Karena Kamar itu abstract class, method ini punya implementasi berbeda di KamarStandard dan KamarVIP. Jadi harga otomatis dihitung sesuai tipe kamar tanpa perlu if-else.
>
> Keempat, **abstract class** — Reservasi bergantung pada abstraksi Kamar, bukan class konkret. Ini membuat sistem lebih fleksibel.
>
> Saya demo: [tunjukkan tambah tamu, buat reservasi, tunjukkan validasi error, dan batalkan reservasi]"

---

## 5. Kemungkinan Pertanyaan Dosen & Jawaban

**Q: Kenapa Reservasi menggunakan tipe Kamar (abstract) dan bukan KamarStandard langsung?**
> Karena dengan menggunakan abstract class, Reservasi tidak perlu tahu detail tipe kamar. Ini menerapkan prinsip dependency ke abstraksi. Kalau ada tipe kamar baru, kita tinggal tambah class baru tanpa ubah Reservasi.

**Q: Bagaimana cara validasi agar satu kamar tidak double-booking?**
> Di ReservasiController ada method `kamarSedangDipakai()` yang mengecek apakah tanggal reservasi baru bentrok dengan reservasi aktif yang sudah ada. Dia membandingkan range tanggal check-in dan check-out.

**Q: Apa bedanya association dan composition?**
> Association artinya Reservasi "menggunakan" Tamu dan Kamar, tapi Tamu dan Kamar bisa exist tanpa Reservasi. Kalau composition, child tidak bisa exist tanpa parent. Di sini kita pakai association karena Tamu tetap ada meskipun reservasinya dibatalkan.

**Q: Kenapa pakai enum untuk status?**
> Enum membatasi nilai yang valid. Kalau pakai String biasa, bisa typo (misal "check_in" vs "CHECK_IN"). Dengan enum, compiler yang menjaga konsistensi nilainya.


---

## 6. Kemungkinan Test Coding dari Dosen

### Test 1: "Coba tambahkan atribut baru di class Tamu, misalnya alamat"

**Jawaban:**

Di `model/Tamu.java`:
```java
public class Tamu {
    private String idTamu;
    private String nama;
    private String noTelepon;
    private String alamat;  // tambah atribut baru

    public Tamu(String idTamu, String nama, String noTelepon, String alamat) {
        this.idTamu = idTamu;
        this.nama = nama;
        this.noTelepon = noTelepon;
        this.alamat = alamat;
    }

    // tambah getter & setter
    public String getAlamat() { return alamat; }
    public void setAlamat(String alamat) { this.alamat = alamat; }
}
```

---

### Test 2: "Coba ubah status reservasi menjadi CHECK_IN secara manual lewat kode"

**Jawaban:**

```java
Reservasi reservasi = dataStore.cariReservasi("R001");
reservasi.setStatusReservasi(StatusReservasi.CHECK_IN);
```

---

### Test 3: "Jelaskan kenapa bisa panggil hitungTotalHarga() padahal Kamar itu abstract?"

**Jawaban:**

> Karena yang dipanggil sebenarnya bukan method di class Kamar langsung, tapi method override di class anaknya (KamarStandard atau KamarVIP). Saat runtime, Java otomatis tahu objek kamar itu tipe apa dan menjalankan method yang sesuai. Ini yang disebut dynamic dispatch / polymorphism.

---

### Test 4: "Coba tambahkan validasi di Tamu supaya noTelepon tidak boleh kosong"

**Jawaban:**

Di `model/Tamu.java`, ubah setter:
```java
public void setNoTelepon(String noTelepon) {
    if (noTelepon == null || noTelepon.isBlank()) {
        throw new IllegalArgumentException("Nomor telepon tidak boleh kosong");
    }
    this.noTelepon = noTelepon;
}
```

Atau validasi di constructor:
```java
public Tamu(String idTamu, String nama, String noTelepon) {
    if (noTelepon == null || noTelepon.isBlank()) {
        throw new IllegalArgumentException("Nomor telepon tidak boleh kosong");
    }
    this.idTamu = idTamu;
    this.nama = nama;
    this.noTelepon = noTelepon;
}
```

---

### Test 5: "Coba tambahkan enum baru di StatusReservasi, misalnya EXPIRED"

**Jawaban:**

Di `model/StatusReservasi.java`:
```java
public enum StatusReservasi {
    DIBOOKING,
    CHECK_IN,
    CHECK_OUT,
    DIBATALKAN,
    EXPIRED       // tambah nilai baru
}
```

---

### Test 6: "Coba buat objek Reservasi baru langsung di kode (tanpa lewat form)"

**Jawaban:**

```java
Tamu tamu = new Tamu("T010", "Budi Santoso", "081111222333");
Kamar kamar = new KamarStandard("301", 400000, StatusKamar.TERSEDIA);

Reservasi reservasi = new Reservasi(
    "R010",
    tamu,
    kamar,
    LocalDate.of(2026, 6, 25),
    LocalDate.of(2026, 6, 28)
);

// Otomatis: durasi = 3 hari, totalBiaya = 400000 * 3 = 1.200.000
System.out.println(reservasi.getDurasiMenginap());  // 3
System.out.println(reservasi.getTotalBiaya());      // 1200000.0
```

Kalau pakai KamarVIP:
```java
Kamar kamarVip = new KamarVIP("401", 750000, StatusKamar.TERSEDIA, 150000);

Reservasi reservasiVip = new Reservasi(
    "R011",
    tamu,
    kamarVip,
    LocalDate.of(2026, 6, 25),
    LocalDate.of(2026, 6, 28)
);

// totalBiaya = (750000 + 150000) * 3 = 2.700.000
System.out.println(reservasiVip.getTotalBiaya());   // 2700000.0
```

---

### Test 7: "Apa yang terjadi kalau reservasi dibatalkan? Tunjukkan di kode"

**Jawaban:**

```java
reservasi.batalkanReservasi();
```

Method `batalkanReservasi()` di class Reservasi:
```java
public void batalkanReservasi() {
    this.statusReservasi = StatusReservasi.DIBATALKAN;   // ubah status
    this.kamar.setStatusKamar(StatusKamar.TERSEDIA);    // kamar kembali tersedia
}
```

Efeknya:
- Status reservasi → DIBATALKAN
- Status kamar → TERSEDIA (bisa dibooking orang lain)

---

### Test 8: "Tunjukkan contoh association di kode kamu"

**Jawaban:**

```java
public class Reservasi {
    private Tamu tamu;    // <-- association ke Tamu
    private Kamar kamar;  // <-- association ke Kamar
}
```

> Reservasi tidak mewarisi (extend) Tamu atau Kamar, tapi "memiliki hubungan" dengan menyimpan objek mereka sebagai atribut. Ini berbeda dari inheritance. Association = "has-a", Inheritance = "is-a".

---

### Test 9: "Bagaimana cara cek apakah kamar bentrok tanggal?"

**Jawaban:**

Di `ReservasiController.java`:
```java
private boolean tanggalBentrok(LocalDate mulaiBaru, LocalDate selesaiBaru,
                               LocalDate mulaiLama, LocalDate selesaiLama) {
    return mulaiBaru.isBefore(selesaiLama) && selesaiBaru.isAfter(mulaiLama);
}
```

Logikanya: dua rentang tanggal bentrok kalau awal reservasi baru < akhir reservasi lama DAN akhir reservasi baru > awal reservasi lama.

Contoh:
- Reservasi lama: 25 Juni - 28 Juni
- Reservasi baru: 27 Juni - 30 Juni
- 27 < 28 ✓ DAN 30 > 25 ✓ → BENTROK

---

### Test 10: "Coba jelaskan alur dari user klik tombol 'Buat Reservasi' sampai data tersimpan"

**Jawaban:**

1. User isi form (pilih tamu, kamar, tanggal) → klik submit
2. Browser kirim POST request ke `/reservasi/add`
3. `ReservasiController.add()` dipanggil oleh Spring
4. Controller validasi: tamu ada? kamar ada? tanggal valid? kamar tidak bentrok?
5. Kalau valid → buat objek `new Reservasi(...)` 
6. Di constructor Reservasi, otomatis hitung durasi dan total biaya
7. Reservasi disimpan ke `dataStore.getDaftarReservasi()`
8. Status kamar diubah jadi `DIBOOKING`
9. Redirect ke halaman reservasi dengan pesan sukses
