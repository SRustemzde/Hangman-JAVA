# ⚔️ Adam Asmaca — Java Swing Oyunu

<p align="center">
  <img src="https://img.shields.io/badge/Java-17-orange?style=for-the-badge&logo=java" />
  <img src="https://img.shields.io/badge/Swing-GUI-blue?style=for-the-badge" />
  <img src="https://img.shields.io/badge/Durum-Tamamlandı-brightgreen?style=for-the-badge" />
  <img src="https://img.shields.io/badge/Platform-Windows-lightgrey?style=for-the-badge&logo=windows" />
</p>

---

## 📖 Proje Hakkında

**Adam Asmaca**, Java Swing kütüphanesi kullanılarak geliştirilen grafiksel arayüzlü (GUI) bir kelime tahmin oyunudur.  
Oyuncu, gizli kelimeyi harfleri tahmin ederek bulmaya çalışır. Her yanlış tahminde adam asmaca resmi bir adım ilerler.

Proje; nesne yönelimli programlama (OOP) ilkeleri, dosya işlemleri (I/O), Swing bileşenleri ve olay güdümlü programlama konularını kapsamaktadır.

---

## 🎮 Oyun Özellikleri

| Özellik | Açıklama |
|---|---|
| 🔐 **Şifre Koruması** | Oyuna giriş için şifre gereklidir. İlk kullanımda yeni şifre oluşturulur. Şifre gücü göstergesi mevcuttur. |
| ⚔️ **3 Zorluk Seviyesi** | Kolay (14 hata), Orta (11 hata), Zor (7 hata) |
| ⌨️ **Ekran Klavyesi** | A–Z arası harfler tıklanabilir butonlarla gösterilir; doğru harf yeşil, yanlış harf kırmızıyla işaretlenir. |
| 💡 **İpucu Sistemi** | Oyun başına 3 ipucu hakkı; her ipucu kullanımında +2 yanlış ceza verilir. |
| 🏆 **Skor Hesaplama** | Geçen süre ve yanlış sayısı dikkate alınarak dinamik skor hesaplanır. |
| 📊 **Oyun Geçmişi** | Tüm oyunlar; sonuç, kelime, süre, skor ve zorluk bilgisiyle `oyunlar.txt`'e kaydedilir. |
| 📈 **İstatistik Özeti** | Kazanma oranı, ortalama süre ve en iyi skor otomatik hesaplanır. |
| 📝 **Log Kayıtları** | Giriş denemeleri, oyun sonuçları ve sistem olayları `log.txt`'e tarih damgasıyla kaydedilir. |
| 🔑 **Güvenli Temizleme** | Skor ve log temizleme işlemleri şifre doğrulaması gerektirir. |
| 📂 **Kategorili Kelimeler** | `kelimeler.txt` içinde Şehirler, Hayvanlar, Teknoloji, Doğal, Fiiller, Genel kategorileri bulunur. |

---

## 🖥️ Ekran Görüntüleri

### Giriş Ekranı
> Oyuna girmek için şifre girilir. İlk kullanımda yeni şifre oluşturulur; şifre gücü anlık gösterilir.

### Zorluk Seçimi
> Her yeni oyun başlangıcında zorluk seviyesi seçilir (Kolay / Orta / Zor).

### Oyun Ekranı
> Hangman resmi, ekran klavyesi, skor ve zamanlayıcı aynı anda görüntülenir.

### Skorlar Sekmesi
> Tüm oyun geçmişi tablo hâlinde listelenir; üstte istatistik özeti gösterilir.

### Loglar Sekmesi
> Sistem olayları renkli satırlarla (yeşil = başarılı, kırmızı = hatalı) listelenir.

---

## 📁 Proje Yapısı

```
P2Oyun/
│
├── AdamAsmaca.java          # Ana giriş noktası (main), Look & Feel ayarı
├── SifreEkrani.java         # Şifre giriş / oluşturma ekranı
├── OyunEkrani.java          # Ana oyun ekranı (oyun, skor, log sekmeleri)
├── KelimeYoneticisi.java    # Kelime listesini kategorilere göre yöneten OOP sınıfı
│
├── Resimler/
│   ├── logo.png             # Pencere ikonu
│   ├── 1.jpg – 11.jpg       # Hangman aşama resimleri (11 adım)
│
└── TXTDosyalar/
    ├── kelimeler.txt        # Kategorili kelime listesi
    ├── sifre.txt            # Şifreli giriş bilgisi
    ├── oyunlar.txt          # Oyun geçmişi (otomatik güncellenir)
    └── log.txt              # Sistem log kayıtları (otomatik güncellenir)
```

---

## 🧩 Sınıf Diyagramı (Özet)

```
AdamAsmaca
    └── SifreEkrani  (JFrame)
            ├── logYaz()          → log.txt'e kayıt
            ├── logoAyarla()      → pencere ikonu
            └── oyunuAc()
                    └── OyunEkrani  (JFrame)
                            ├── KelimeYoneticisi  ← kelimeler.txt okur
                            ├── Zorluk (enum)     ← KOLAY / ORTA / ZOR
                            ├── Oyun sekmesi      ← ekran klavyesi, ipucu, skor
                            ├── Skorlar sekmesi   ← oyunlar.txt, istatistik
                            └── Loglar sekmesi    ← log.txt
```

---

## ⚙️ Kurulum ve Çalıştırma

### Gereksinimler
- **Java 17** veya üzeri (JDK)
- Windows işletim sistemi

### Adım 1 — Projeyi İndirin
```bash
git clone https://github.com/SRustemzde/Hangman-JAVA.git
cd Hangman-JAVA
```

### Adım 2 — Derleyin
```bash
javac -encoding UTF-8 KelimeYoneticisi.java SifreEkrani.java OyunEkrani.java AdamAsmaca.java
```

### Adım 3 — Çalıştırın

**Yöntem A — BAT Dosyası (Önerilen):**
```
AdamAsmacaBaslat.bat dosyasına çift tıklayın.
```

**Yöntem B — Komut Satırı:**
```bash
java -cp . AdamAsmaca
```

> İlk çalıştırmada şifre oluşturma ekranı açılır. Bir şifre belirleyip kaydedin.

---

## 🎯 Nasıl Oynanır?

1. Şifrenizi girerek oyuna giriş yapın.
2. Zorluk seviyesi seçin (Kolay / Orta / Zor).
3. Ekranda gizli kelimenin harf sayısı `*` sembolüyle gösterilir.
4. **Ekran klavyesindeki** harflere tıklayarak ya da **Kelime Tahmini** alanına doğrudan kelime yazarak tahmin yapın.
5. Her yanlış tahminde hangman resmi bir adım ilerler.
6. **💡 İpucu Al** butonu ile (3 hakka kadar) bir harf açılabilir; her ipucu +2 yanlış sayar.
7. Tüm harfleri bulmadan veya hata hakkınız dolmadan önce kelimeyi bulursanız **kazanırsınız!**

---

## 🏅 Skor Hesaplama

```
Skor = 1000 − (Geçen Süre) − (Yanlış Sayısı × 60)
```

| Durum | Etki |
|---|---|
| Hızlı tamamlama | Yüksek skor |
| Yanlış harf tahmini | −60 puan |
| İpucu kullanımı | −120 puan (2 yanlış × 60) |

---

## 📊 Dosya Formatları

**oyunlar.txt** — Her satır bir oyun kaydıdır:
```
[KAZANDI]  Kelime: KARTAL  |  Sure: 45 saniye  |  Tarih: 2025-06-01 14:22:10  |  Skor: 820  |  Zorluk: Orta
```

**log.txt** — Her satır bir sistem olayıdır:
```
[BASARILI_GIRIS] 2025-06-01 14:21:55
[YENI_OYUN: Orta | 6 harf] 2025-06-01 14:22:00
[OYUN_KAZANILDI: KARTAL | Skor: 820 | Sure: 45sn] 2025-06-01 14:22:10
```

---

## 🛠️ Kullanılan Teknolojiler

- **Java 17** — Programlama dili
- **Java Swing** — Grafiksel kullanıcı arayüzü (GUI)
- **Java I/O** — Dosya okuma/yazma işlemleri
- **Java Collections** — `LinkedHashSet`, `ArrayList`, `Map` yapıları
- **javax.swing.Timer** — Oyun zamanlayıcısı
- **Nimbus Look & Feel** — Modern görünüm

---

## 📋 OOP Kavramları

| Kavram | Kullanım |
|---|---|
| **Kalıtım** | `SifreEkrani` ve `OyunEkrani` → `JFrame`'den türetilmiştir |
| **Kapsülleme** | Tüm oyun durumu `private` alanlarla korunmaktadır |
| **enum** | `Zorluk` (KOLAY, ORTA, ZOR) sabit değerleri için kullanılmıştır |
| **İç sınıf** | Anonim `ActionListener` ve `TableCellRenderer` sınıfları |
| **Bağımlılık** | `OyunEkrani`, `KelimeYoneticisi`'ni ve `SifreEkrani`'ın statik üyelerini kullanır |

---

## 📌 Notlar

- `kelimeler.txt` dosyasına `[KATEGORI_ADI]` başlığı altında yeni kelimeler eklenebilir.
- Şifre `sifre.txt`'te düz metin olarak tutulur; güvenlik amacıyla yalnızca yerel kullanım için tasarlanmıştır.
- Tüm dosya yolları `SifreEkrani` sınıfındaki dinamik `BASE_DIR` değişkeniyle belirlenir; farklı bilgisayarlarda kod değişikliği gerekmez.

---

<p align="center">
  Java Swing ile geliştirilmiştir &nbsp;|&nbsp; Nesne Yönelimli Programlama Dersi Projesi
</p>
