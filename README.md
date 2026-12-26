# Tofaş Yıllık Net Kâr Tahmini: Yapay Sinir Ağı

Bulanık Mantık ve Yapay Sinir Ağlarına Giriş / 2. Ödev

## Projenin Amacı

[1. ödevde geliştirilen bulanık mantık modelinin](https://github.com/HansinEvrenTasel/tofas-kar-tahmini-bulanik-mantik) girdi-çıktı ilişkisini bir **yapay sinir ağına** öğretmek. Bulanık model 4.000 satırlık veri üretir; çok katmanlı bir ağ bu veriyle eğitilir ve Tofaş'ın yıllık net kârını üretim, çalışan sayısı ve pazar büyüklüğünden tahmin eder.

Projede ayrıca 10 farklı ağ ayarı ile momentumlu ve momentumsuz geri yayılım karşılaştırılır.

## Kullanılan Teknolojiler

| Alan | Teknoloji | Projedeki kullanımı |
|---|---|---|
| Dil | Java 17+ | Konsol uygulaması |
| Yapay sinir ağı | Neuroph 2.98 | Çok katmanlı algılayıcı (MLP), geri yayılım |
| Bulanık mantık | jFuzzyLogic, FCL | Veri setini üreten model |
| Grafik | Java AWT / Swing | Epoch-hata eğrileri |
| Geliştirme ortamı | Eclipse | Proje yapısı |

## Yöntem

1. **Veri üretimi:** Girdiler tanım aralıklarında rastgele seçildi, kâr değeri bulanık modelden alındı (4.000 satır, sabit tohum).
2. **Normalizasyon:** Tüm değişkenler min-max ile 0–1 aralığına getirildi.
3. **Bölme:** Rastgele %75 eğitim (3.000 satır), %25 test (1.000 satır).
4. **Eğitim:** Sigmoid aktivasyonlu MLP, momentumlu ve momentumsuz geri yayılım, 500 epoch.
5. **Değerlendirme:** Ortalama kare hata (MSE) ve K-Fold çapraz doğrulama.

## Sonuçlar

10 deneme aynı veri bölmesinde, momentumlu geri yayılımla ve 500 epoch eğitildi:

| Deneme | Topoloji | Öğrenme oranı | Momentum | Eğitim MSE | Test MSE |
|---|---|---:|---:|---:|---:|
| D1 | 3-4-1 | 0,20 | 0,70 | 0,014468 | 0,014390 |
| D2 | 3-8-1 | 0,20 | 0,70 | 0,009561 | 0,009036 |
| D3 | 3-16-1 | 0,20 | 0,70 | 0,009339 | 0,008667 |
| D4 | 3-32-1 | 0,20 | 0,70 | 0,008260 | 0,007877 |
| D5 | 3-8-8-1 | 0,20 | 0,70 | 0,004605 | 0,004093 |
| D6 | 3-16-8-1 | 0,20 | 0,70 | 0,005320 | 0,004880 |
| **D7** | **3-16-16-1** | **0,20** | **0,70** | **0,003124** | **0,002935** |
| D8 | 3-32-16-1 | 0,20 | 0,70 | 0,003109 | 0,003125 |
| D9 | 3-16-16-1 | 0,05 | 0,90 | 0,003511 | 0,003394 |
| D10 | 3-16-16-1 | 0,50 | 0,30 | 0,003371 | 0,003116 |

- **En iyi ağ D7:** Test hatası yaklaşık 1,61 milyar TL (RMSE).
- **İkinci gizli katman** hatayı belirgin biçimde düşürdü.
- **Momentum:** Örnek bir çalıştırmada test MSE'si 0,006893'ten 0,003675'e indi (yaklaşık %47).
- **5-Fold doğrulama:** Ortalama test MSE 0,004041.

Ağırlıklar ve veri bölmesi rastgele olduğundan sonuçlar her çalıştırmada biraz değişir.

![10 ağın epoch - test hatası eğrileri](sonuclar/epoch_test_hata_grafigi.png)

## Kütüphanelerde Bulunan ve Düzeltilen Hatalar

- **jFuzzyLogic, MOM durulama:** `DefuzzifierMeanMax` maksimum noktaları toplamak yerine son noktayı atıyor. MOM, `BulanikModel` sınıfında doğru biçimde hesaplanıyor.
- **Neuroph 2.98, momentum:** Önceki ağırlık değişimi her örnekten sonra sıfırlandığı için momentum terimi etkisiz kalıyor. `DuzeltilmisMomentumBP` sınıfı bunu düzeltiyor.

## Program Menüsü

```
1- Agi Egit ve Test Et (Momentumlu)
2- Agi Egit ve Test Et (Momentumsuz)
3- Agi Egit Epoch Goster
4- Agi Egit ve Tekli Test (Momentumlu)
5- K-Fold Test
0- Cikis
```

Tekli test, kullanıcının girdiği değerler için ağın tahminini bulanık modelin sonucuyla yan yana gösterir.

## Dosyalar

```
├── src/
│   ├── Main.java                   # Menülü ana program
│   ├── TopolojiDeneyi.java         # 10 ağ denemesi, tablo ve grafikler
│   ├── VeriSetiOlustur.java        # Veri setini üretir
│   ├── BulanikModel.java           # 1. ödevdeki bulanık model
│   ├── Ag.java                     # Ağ kurulumu, eğitim, MSE
│   ├── VeriSeti.java               # Okuma, normalizasyon, bölme, K-Fold
│   ├── DuzeltilmisMomentumBP.java  # Düzeltilmiş momentumlu geri yayılım
│   └── Grafik.java                 # Epoch-hata grafikleri
├── tofas.fcl                       # Bulanık model tanımı
├── veri/tofas_veri.csv             # 4.000 satırlık veri seti
├── sonuclar/                       # Deney tabloları ve grafikler
└── lib/                            # Kütüphaneler
```

## Çalıştırma

**Komut satırı** (proje klasöründe):

```bash
javac -encoding UTF-8 -cp "lib/*" -d bin src/*.java

# Windows
java -cp "bin;lib/*" Main

# Linux / macOS
java -cp "bin:lib/*" Main
```

Diğer programlar için `Main` yerine `TopolojiDeneyi` veya `VeriSetiOlustur` yazın.

**Eclipse:** `File > Import > General > Existing Projects into Workspace` ile klasörü seçin, ardından `Main.java` dosyasını çalıştırın. Kütüphaneler projeye bağlıdır.

## Sınırlar

- Ağ gerçek şirket verisini değil, bulanık modelin çıktısını öğrenir; tahminleri o modelin varsayımlarıyla sınırlıdır.
- MOM durulaması basamaklı bir çıktı ürettiği için sigmoid ağ ani geçişleri yumuşatır. Kalan hatanın önemli bir kısmı buradan gelir.

## Projeyi Geliştirenler

- Hansın Evren Taşel
- Atalay Muhsin Baysal
