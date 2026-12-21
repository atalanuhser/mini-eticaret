# Mini E-Ticaret Otomasyonu

Fırat Üniversitesi Yazılım Mühendisliği – Yazılım Tasarım ve Mimarisi dersi projesi.
Danışman: Doç. Dr. Bihter DAŞ

Konsol tabanlı küçük bir e-ticaret sistemi. Projenin amacı dokuz GoF tasarım desenini
gerçek bir akış içinde birlikte kullanmaktır.

## Ekip

| Üye | Paketler | Desenler |
|---|---|---|
| Nuhser ATALA | model, veri, urun, facade, Main | Singleton, Factory Method, Facade |
| İlayda MEMİŞ | odeme, sepet | Strategy, Adapter, Decorator |
| Cemre YURTSEVER | siparis, bildirim | Builder, State, Observer |

## Kullanılan desenler

| Kategori | Desen | Projedeki karşılığı |
|---|---|---|
| Oluşturucu | Singleton | `Veritabani`, `Logger` |
| Oluşturucu | Factory Method | `UrunFabrikasi` ve alt sınıfları |
| Oluşturucu | Builder | `Siparis.Builder` |
| Yapısal | Facade | `SiparisFacade` |
| Yapısal | Adapter | `KrediKartiAdapter` → `SanalPosApi` |
| Yapısal | Decorator | `SepetEki`: `HediyePaketi`, `HizliKargo`, `IndirimKuponu` |
| Davranışsal | Strategy | `OdemeStratejisi`: Havale, Kapıda ödeme, Kredi kartı |
| Davranışsal | State | `SiparisDurumu`: Hazırlanıyor, Kargoda, Teslim edildi, İptal edildi |
| Davranışsal | Observer | `SiparisGozlemcisi`: E-posta, SMS, Yönetici paneli |

## Paket yapısı

```
src/
├── model/      Urun, Musteri, SepetKalemi
├── veri/       Veritabani, Logger                 (Singleton)
├── urun/       UrunFabrikasi ve ürün sınıfları    (Factory Method)
├── odeme/      OdemeStratejisi, KrediKartiAdapter (Strategy, Adapter)
├── sepet/      Sepet, SepetEki ve ekler           (Decorator)
├── siparis/    Siparis (+Builder), durumlar       (Builder, State)
├── bildirim/   SiparisGozlemcisi ve gözlemciler   (Observer)
├── facade/     SiparisFacade                      (Facade)
├── deneme/     Her üyenin kendi test sınıfı
└── Main.java   Demo senaryosu
```

## Çalıştırma

Gereksinim: Java 21 (JDK).

- **IntelliJ IDEA:** Projeyi açın, `src/Main.java` dosyasındaki yeşil ▶ düğmesine basın.
- **Komut satırı:**
  ```
  javac -d out $(find src -name "*.java")
  java -cp out Main
  ```

Demo senaryosu üç ürün oluşturur, sepete ekler takar, kredi kartıyla ödeme yapar,
siparişi ilerletir ve kargodaki siparişi iptal etmeyi dener. Dokuz desenin tamamı
tek çalıştırmada görülür.

## Dokümanlar

- `docs/Mini E-Ticaret Otomasyonu Raporu.docx` – proje raporu
- - `docs/uml/` – 14 UML diyagramı (PNG ve PlantUML kaynakları); dosya adları diyagramı hazırlayan kişiyle başlar (nuhser-, ilayda-, cemre-), sistemin geneline ait olanlar ortak- ile başlar
