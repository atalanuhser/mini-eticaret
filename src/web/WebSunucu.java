package web;

import com.sun.net.httpserver.HttpExchange;
import com.sun.net.httpserver.HttpServer;
import facade.SiparisFacade;
import model.Musteri;
import model.SepetKalemi;
import model.Urun;
import odeme.HavaleOdemesi;
import odeme.KapidaOdeme;
import odeme.KrediKartiAdapter;
import odeme.OdemeStratejisi;
import sepet.Fiyatlandirilabilir;
import sepet.HediyePaketi;
import sepet.HizliKargo;
import sepet.IndirimKuponu;
import sepet.Sepet;
import siparis.Siparis;
import urun.ElektronikFabrikasi;
import urun.GiyimFabrikasi;
import urun.KitapFabrikasi;
import urun.UrunFabrikasi;
import veri.Veritabani;

import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.io.InputStream;
import java.io.OutputStream;
import java.io.PrintStream;
import java.net.BindException;
import java.net.InetSocketAddress;
import java.net.URLDecoder;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Set;

/**
 * Web arayüzü (sunum katmanı). Konsoldaki Main'in yerini alır; iş katmanındaki hiçbir sınıf
 * değiştirilmedi. Sipariş SiparisFacade üzerinden, fiyat Decorator zinciriyle, ödeme Strategy
 * (kartta Adapter) ile, durum değişiklikleri State ve Observer ile yürür.
 *
 * Çalıştırma: bu dosyadaki yeşil ▶ düğmesi, sonra tarayıcıda http://localhost:8080
 */
public class WebSunucu {

    private static final Locale TR = Locale.forLanguageTag("tr-TR");
    private static final String KUPON_KODU = "INDIRIM10";

    private final Veritabani db = Veritabani.getInstance();      // Singleton
    private final SiparisFacade facade = new SiparisFacade();    // Facade
    private final Map<Integer, LocalDateTime> tarihler = new HashMap<>();
    private final Map<Integer, String[]> urunBilgisi = new HashMap<>();   // id → {açıklama, ikon}
    private final Map<Integer, String> siparisSahibi = new HashMap<>();   // sipariş no → ziyaretçi
    private final Object kilit = new Object();

    /** Her ziyaretçinin kendi sepeti, ekleri ve bildirimleri olur (tarayıcı çerezi ile ayrılır). */
    private static final class Oturum {
        final String id = java.util.UUID.randomUUID().toString();
        final Sepet sepet = new Sepet();                       // Decorator: ConcreteComponent
        final Set<String> ekler = new LinkedHashSet<>();       // seçili sepet ekleri
        final List<String> bildirimler = new ArrayList<>();    // WebBildirimi'nin yazdığı kutu
        int okunan = 0;
    }

    private final Map<String, Oturum> oturumlar = new java.util.LinkedHashMap<>(16, 0.75f, true) {
        @Override protected boolean removeEldestEntry(Map.Entry<String, Oturum> e) { return size() > 1000; }
    };
    // O anki isteğin ziyaretçisi (istekler sırayla, kilit altında işlenir)
    private Oturum aktif;
    private Sepet sepet;
    private Set<String> ekler;
    private List<String> bildirimler;

    public static void main(String[] args) throws IOException {
        new WebSunucu().baslat();
    }

    private void baslat() throws IOException {
        urunleriOlustur();
        HttpServer sunucu = null;
        int port = 8080;
        String ortamPortu = System.getenv("PORT");           // bulutta (Vercel) çalışırken verilir
        if (ortamPortu != null && !ortamPortu.isBlank()) {
            port = Integer.parseInt(ortamPortu.trim());
            sunucu = HttpServer.create(new InetSocketAddress("0.0.0.0", port), 0);
            port++;
        }
        for (; port <= 8090 && sunucu == null; port++) {
            try { sunucu = HttpServer.create(new InetSocketAddress("localhost", port), 0); }
            catch (BindException e) { /* port dolu, sonrakini dene */ }
        }
        if (sunucu == null) throw new IOException("8080–8090 arası boş port bulunamadı");
        port--;
        sunucu.createContext("/", this::istek);
        sunucu.start();
        String adres = "http://localhost:" + port;
        System.out.println("Web sitesi çalışıyor: " + adres);
        if (ortamPortu != null) return;                       // sunucuda tarayıcı açılmaz
        System.out.println("Durdurmak için IntelliJ'de kırmızı kare (Stop) düğmesine basın.");
        try { java.awt.Desktop.getDesktop().browse(java.net.URI.create(adres)); } catch (Throwable ignored) { }
    }

    // Factory Method: ürünler fabrikalardan oluşur ve Singleton Veritabani'ya kaydedilir
    private void urunleriOlustur() {
        UrunFabrikasi elektronik = new ElektronikFabrikasi();
        UrunFabrikasi giyim = new GiyimFabrikasi();
        UrunFabrikasi kitap = new KitapFabrikasi();
        ekle(elektronik.urunEkle("Bluetooth Kulaklık", 1200, 10), "kulaklik",
                "Kablosuz bağlantı, 30 saate kadar pil ömrü ve aktif gürültü engelleme. Katlanabilir yapısıyla çantada yer kaplamaz.");
        ekle(giyim.urunEkle("Kışlık Mont", 2500, 5), "mont",
                "Su itici dış yüzey ve sıcak tutan dolgu. Çıkarılabilir kapüşonlu, iki iç cepli.");
        ekle(kitap.urunEkle("Suç ve Ceza", 180, 20), "kitap",
                "Dostoyevski'nin klasik romanı. Tam metin, ciltsiz baskı, 704 sayfa.");
        ekle(elektronik.urunEkle("Akıllı Saat", 3400, 8), "saat",
                "Nabız ve uyku takibi, adım sayar ve bildirimler. 5 ATM suya dayanıklı.");
        ekle(giyim.urunEkle("Spor Ayakkabı", 1850, 12), "ayakkabi",
                "Hafif taban, nefes alan file yüzey. Günlük kullanım ve yürüyüş için.");
        ekle(kitap.urunEkle("Tasarım Desenleri", 650, 15), "kitap",
                "Nesne yönelimli yazılımda yeniden kullanılabilir tasarımlar üzerine temel başvuru kitabı.");
        ekle(elektronik.urunEkle("Oyun Bilgisayarı", 60000, 2), "bilgisayar",
                "Yüksek performanslı ekran kartı, 32 GB bellek ve 2 TB SSD. Oyun ve video düzenleme için.");
    }

    private void ekle(Urun u, String ikon, String aciklama) {
        urunBilgisi.put(u.getId(), new String[]{aciklama, ikon});
    }

    // ---------------------------------------------------------------- yönlendirme
    private void istek(HttpExchange ex) throws IOException {
        String yol = ex.getRequestURI().getPath();
        try {
            if (!yol.startsWith("/api/")) { dosyaGonder(ex, yol); return; }
            Map<String, String> p = parametreler(ex);
            String govde;
            synchronized (kilit) {
                aktif = oturumAl(ex);
                sepet = aktif.sepet;
                ekler = aktif.ekler;
                bildirimler = aktif.bildirimler;
                ByteArrayOutputStream yakalanan = new ByteArrayOutputStream();
                PrintStream eski = System.out;
                System.setOut(new PrintStream(new Ikili(eski, yakalanan), true, StandardCharsets.UTF_8));
                Sonuc s;
                try {
                    s = calistir(yol, p, yakalanan);
                } catch (IllegalStateException e) {        // Builder: eksik bilgi
                    s = new Sonuc(false, "Lütfen ad soyad ve adres bilgilerini eksiksiz doldurun.");
                } catch (IllegalArgumentException e) {
                    s = new Sonuc(false, e.getMessage());
                } finally {
                    System.setOut(eski);
                }
                govde = durumJson(s, p.containsKey("panel"));
            }
            gonder(ex, 200, "application/json; charset=utf-8", govde.getBytes(StandardCharsets.UTF_8));
        } catch (Exception e) {
            String hata = "{\"ok\":false,\"mesaj\":" + js("Beklenmeyen bir hata oluştu: " + e.getMessage()) + "}";
            gonder(ex, 500, "application/json; charset=utf-8", hata.getBytes(StandardCharsets.UTF_8));
        }
    }

    private Oturum oturumAl(HttpExchange ex) {
        String cerez = ex.getRequestHeaders().getFirst("Cookie");
        if (cerez != null) {
            for (String c : cerez.split(";")) {
                String[] kv = c.trim().split("=", 2);
                if (kv.length == 2 && kv[0].equals("vitrin")) {
                    Oturum o = oturumlar.get(kv[1]);
                    if (o != null) return o;
                }
            }
        }
        Oturum yeni = new Oturum();
        oturumlar.put(yeni.id, yeni);
        ex.getResponseHeaders().add("Set-Cookie", "vitrin=" + yeni.id + "; Path=/; HttpOnly; SameSite=Lax; Max-Age=2592000");
        return yeni;
    }

    private record Sonuc(boolean ok, String mesaj, int siparisId) {
        Sonuc(boolean ok, String mesaj) { this(ok, mesaj, 0); }
    }

    private Sonuc calistir(String yol, Map<String, String> p, ByteArrayOutputStream konsol) {
        switch (yol) {
            case "/api/durum":
                return new Sonuc(true, null);
            case "/api/sepet/ekle": {
                Urun u = urunBul(p);
                int adet = Math.max(1, sayi(p.get("adet")));
                int toplam = sepettekiAdet(u.getId()) + adet;
                if (toplam > u.getStok())
                    return new Sonuc(false, u.getAd() + " için stokta yalnızca " + u.getStok() + " adet var.");
                adetAyarla(u, toplam);
                return new Sonuc(true, u.getAd() + " sepete eklendi.");
            }
            case "/api/sepet/adet": {
                Urun u = urunBul(p);
                int adet = sayi(p.get("adet"));
                if (adet > u.getStok())
                    return new Sonuc(false, u.getAd() + " için stokta yalnızca " + u.getStok() + " adet var.");
                adetAyarla(u, adet);
                return new Sonuc(true, null);
            }
            case "/api/sepet/cikar":
                sepet.cikar(sayi(p.get("urun")));
                return new Sonuc(true, "Ürün sepetten çıkarıldı.");
            case "/api/sepet/ek": {
                String ad = p.getOrDefault("ad", "");
                if (!ad.equals("hediye") && !ad.equals("kargo")) throw new IllegalArgumentException("Geçersiz seçenek");
                if ("true".equals(p.get("acik"))) ekler.add(ad); else ekler.remove(ad);
                return new Sonuc(true, null);
            }
            case "/api/sepet/kupon": {
                String kod = p.getOrDefault("kod", "").trim().replace('ı', 'i').replace('İ', 'I').toUpperCase(Locale.ROOT);
                if (kod.isEmpty()) { ekler.remove("kupon"); return new Sonuc(true, "Kupon kaldırıldı."); }
                if (!kod.equals(KUPON_KODU)) return new Sonuc(false, "Bu kupon kodu geçerli değil.");
                ekler.add("kupon");
                return new Sonuc(true, "Kupon uygulandı: %10 indirim.");
            }
            case "/api/siparis":
                return siparisVer(p, konsol);
            case "/api/siparis/iptal": {
                Siparis s = siparisBul(p);
                if (!aktif.id.equals(siparisSahibi.get(s.getId()))) throw new IllegalArgumentException("Sipariş bulunamadı");
                return durumDegistir(s, false, konsol);
            }
            case "/api/siparis/ilerlet":
                return durumDegistir(siparisBul(p), true, konsol);
            case "/api/bildirim/okundu":
                aktif.okunan = bildirimler.size();
                return new Sonuc(true, null);
            default:
                throw new IllegalArgumentException("Sayfa bulunamadı");
        }
    }

    private Sonuc siparisVer(Map<String, String> p, ByteArrayOutputStream konsol) {
        if (sepet.getKalemler().isEmpty()) return new Sonuc(false, "Sepetiniz boş.");
        String ad = bosIseNull(p.get("ad"));
        String adres = bosIseNull(p.get("adres"));
        String sehir = bosIseNull(p.get("sehir"));
        if (adres != null && sehir != null) adres = adres + ", " + sehir;
        Musteri musteri = ad == null ? null
                : new Musteri(ad, p.getOrDefault("eposta", "").trim(), p.getOrDefault("telefon", "").trim());
        Fiyatlandirilabilir son = ekleriTak();                                   // Decorator
        OdemeStratejisi odeme = odemeSec(p.get("odeme"), p.get("kartNo"));      // Strategy (+ Adapter)

        Siparis s = facade.siparisVer(musteri, sepet, son, odeme, adres);       // Facade (+ Builder)
        if (s == null) {
            String k = konsol.toString(StandardCharsets.UTF_8);
            if (k.contains("Stok yetersiz")) return new Sonuc(false, "Sepetinizdeki bazı ürünlerin stoğu yetersiz.");
            if (k.contains("Ödeme reddedildi"))
                return new Sonuc(false, "Ödeme alınamadı: bankanız işlemi onaylamadı. Başka bir ödeme yöntemi deneyin.");
            return new Sonuc(false, "Sipariş oluşturulamadı.");
        }
        s.gozlemciEkle(new WebBildirimi(bildirimler));   // Observer: yeni gözlemci, Siparis değişmedi
        tarihler.put(s.getId(), LocalDateTime.now());
        siparisSahibi.put(s.getId(), aktif.id);
        ekler.clear();
        return new Sonuc(true, "Siparişiniz alındı.", s.getId());
    }

    // State: aynı çağrı, siparişin o anki durumuna göre farklı sonuç verir
    private Sonuc durumDegistir(Siparis s, boolean ilerlet, ByteArrayOutputStream konsol) {
        String once = s.getDurum().ad();
        if (ilerlet) s.ilerlet(); else s.iptalEt();
        String sonra = s.getDurum().ad();
        if (!once.equals(sonra)) return new Sonuc(true, "Sipariş #" + s.getId() + " durumu: " + sonra);
        String neden = konsol.toString(StandardCharsets.UTF_8).trim();
        if (neden.isEmpty()) neden = "Bu siparişte işlem yapılamaz.";
        return new Sonuc(false, neden.lines().reduce((a, b) -> b).orElse(neden));
    }

    // Decorator: seçilen ekler sepetin üstüne iç içe takılır
    private Fiyatlandirilabilir ekleriTak() {
        Fiyatlandirilabilir f = sepet;
        if (ekler.contains("hediye")) f = new HediyePaketi(f);
        if (ekler.contains("kargo")) f = new HizliKargo(f);
        if (ekler.contains("kupon")) f = new IndirimKuponu(f);
        return f;
    }

    // Kullanıcının seçimini Strategy nesnesine çevirir; Facade hangisi olduğunu bilmez
    private OdemeStratejisi odemeSec(String secim, String kartNo) {
        if ("havale".equals(secim)) return new HavaleOdemesi();
        if ("kapida".equals(secim)) return new KapidaOdeme();
        String no = bosIseNull(kartNo);
        return new KrediKartiAdapter(no == null ? "TEST-KART-0001" : no.replace(" ", ""));
    }

    private int sepettekiAdet(int urunId) {
        return sepet.getKalemler().stream().filter(k -> k.urun().getId() == urunId).mapToInt(SepetKalemi::adet).sum();
    }

    private void adetAyarla(Urun u, int adet) {
        sepet.cikar(u.getId());
        if (adet > 0) sepet.ekle(u, adet);
    }

    private Urun urunBul(Map<String, String> p) {
        Urun u = db.urunBul(sayi(p.get("urun")));
        if (u == null) throw new IllegalArgumentException("Ürün bulunamadı");
        return u;
    }

    private Siparis siparisBul(Map<String, String> p) {
        int id = sayi(p.get("id"));
        return db.siparisleriGetir().stream().filter(s -> s.getId() == id).findFirst()
                .orElseThrow(() -> new IllegalArgumentException("Sipariş bulunamadı"));
    }

    // ---------------------------------------------------------------- JSON
    private String durumJson(Sonuc s, boolean panel) {
        StringBuilder j = new StringBuilder("{");
        j.append("\"ok\":").append(s.ok()).append(",\"mesaj\":").append(js(s.mesaj()))
         .append(",\"siparisId\":").append(s.siparisId());

        j.append(",\"urunler\":[");
        List<Urun> urunler = db.urunleriGetir();
        for (int i = 0; i < urunler.size(); i++) {
            if (i > 0) j.append(',');
            j.append(urunJson(urunler.get(i), 0));
        }
        j.append("],\"sepet\":[");
        List<SepetKalemi> kalemler = sepet.getKalemler();
        int sepetAdet = 0;
        for (int i = 0; i < kalemler.size(); i++) {
            SepetKalemi k = kalemler.get(i);
            if (i > 0) j.append(',');
            j.append(urunJson(k.urun(), k.adet()));
            sepetAdet += k.adet();
        }
        j.append("],\"sepetAdet\":").append(sepetAdet);

        // Decorator zinciri adım adım: her ekin tutara etkisi
        boolean bos = kalemler.isEmpty();
        Fiyatlandirilabilir f = sepet;
        double araToplam = f.tutar();
        j.append(",\"araToplam\":").append(araToplam).append(",\"adimlar\":[");
        boolean ilk = true;
        if (!bos && ekler.contains("hediye")) { double o = f.tutar(); f = new HediyePaketi(f); ilk = adim(j, ilk, "Hediye paketi", f.tutar() - o); }
        if (!bos && ekler.contains("kargo")) { double o = f.tutar(); f = new HizliKargo(f); ilk = adim(j, ilk, "Hızlı kargo", f.tutar() - o); }
        if (!bos && ekler.contains("kupon")) { double o = f.tutar(); f = new IndirimKuponu(f); adim(j, ilk, "Kupon indirimi (%10)", f.tutar() - o); }
        j.append("],\"toplam\":").append(f.tutar());
        j.append(",\"ekler\":{\"hediye\":").append(ekler.contains("hediye")).append(",\"kargo\":")
         .append(ekler.contains("kargo")).append(",\"kupon\":").append(ekler.contains("kupon")).append('}');

        j.append(",\"siparisler\":[");
        List<Siparis> sip = db.siparisleriGetir().stream()      // satıcı paneli hepsini, müşteri kendi siparişlerini görür
                .filter(o -> panel || aktif.id.equals(siparisSahibi.get(o.getId()))).toList();
        DateTimeFormatter fmt = DateTimeFormatter.ofPattern("d MMMM yyyy, HH:mm", TR);
        for (int i = sip.size() - 1; i >= 0; i--) {
            Siparis o = sip.get(i);
            if (i < sip.size() - 1) j.append(',');
            LocalDateTime t = tarihler.get(o.getId());
            j.append("{\"id\":").append(o.getId()).append(",\"durum\":").append(js(o.getDurum().ad()))
             .append(",\"tarih\":").append(js(t == null ? "" : t.format(fmt)))
             .append(",\"toplam\":").append(o.getToplam()).append(",\"odeme\":").append(js(o.getOdemeYontemi()))
             .append(",\"musteri\":").append(js(o.getMusteri().ad())).append(",\"adres\":").append(js(o.getAdres()))
             .append(",\"kalemler\":[");
            for (int k = 0; k < o.getKalemler().size(); k++) {
                if (k > 0) j.append(',');
                j.append(urunJson(o.getKalemler().get(k).urun(), o.getKalemler().get(k).adet()));
            }
            j.append("]}");
        }
        j.append("],\"bildirimler\":[");
        for (int i = bildirimler.size() - 1, n = 0; i >= 0 && n < 20; i--, n++) {
            if (n > 0) j.append(',');
            j.append(js(bildirimler.get(i)));
        }
        j.append("],\"okunmamis\":").append(bildirimler.size() - aktif.okunan);
        return j.append('}').toString();
    }

    private String urunJson(Urun u, int adet) {
        String[] b = urunBilgisi.getOrDefault(u.getId(), new String[]{"", "kutu"});
        StringBuilder j = new StringBuilder();
        j.append("{\"id\":").append(u.getId()).append(",\"ad\":").append(js(u.getAd()))
         .append(",\"kategori\":").append(js(u.kategori())).append(",\"fiyat\":").append(u.getFiyat())
         .append(",\"stok\":").append(u.getStok()).append(",\"aciklama\":").append(js(b[0]))
         .append(",\"ikon\":").append(js(b[1]));
        if (adet > 0) j.append(",\"adet\":").append(adet).append(",\"araToplam\":").append(u.getFiyat() * adet);
        return j.append('}').toString();
    }

    private static boolean adim(StringBuilder j, boolean ilk, String ad, double fark) {
        if (!ilk) j.append(',');
        j.append("{\"ad\":").append(js(ad)).append(",\"tutar\":").append(fark).append('}');
        return false;
    }

    private static String js(String s) {
        if (s == null) return "null";
        StringBuilder b = new StringBuilder("\"");
        for (char c : s.toCharArray()) {
            switch (c) {
                case '"' -> b.append("\\\"");
                case '\\' -> b.append("\\\\");
                case '\n' -> b.append("\\n");
                case '\r' -> b.append("\\r");
                case '\t' -> b.append("\\t");
                default -> { if (c < 0x20) b.append(String.format("\\u%04x", (int) c)); else b.append(c); }
            }
        }
        return b.append('"').toString();
    }

    // ---------------------------------------------------------------- dosyalar ve yardımcılar
    private static final Map<String, String> TURLER = Map.of(
            "html", "text/html; charset=utf-8", "css", "text/css; charset=utf-8",
            "js", "application/javascript; charset=utf-8", "svg", "image/svg+xml");

    private void dosyaGonder(HttpExchange ex, String yol) throws IOException {
        String ad = yol.equals("/") ? "index.html" : yol.substring(1);
        if (!ad.matches("[a-z0-9-]+\\.(html|css|js|svg)")) { bulunamadi(ex); return; }
        byte[] veri = null;
        try (InputStream in = WebSunucu.class.getResourceAsStream(ad)) {
            if (in != null) veri = in.readAllBytes();
        }
        if (veri == null) {
            Path p = Path.of("src", "web", ad);
            if (Files.exists(p)) veri = Files.readAllBytes(p);
        }
        if (veri == null) { bulunamadi(ex); return; }
        gonder(ex, 200, TURLER.get(ad.substring(ad.lastIndexOf('.') + 1)), veri);
    }

    private static void bulunamadi(HttpExchange ex) throws IOException {
        byte[] b = "<h1>Sayfa bulunamadı</h1><p><a href=\"/\">Ana sayfaya dön</a></p>".getBytes(StandardCharsets.UTF_8);
        gonder(ex, 404, "text/html; charset=utf-8", b);
    }

    private static void gonder(HttpExchange ex, int kod, String tur, byte[] veri) throws IOException {
        ex.getResponseHeaders().set("Content-Type", tur);
        ex.getResponseHeaders().set("Cache-Control", "no-store");
        ex.sendResponseHeaders(kod, veri.length);
        try (OutputStream os = ex.getResponseBody()) { os.write(veri); }
    }

    private static Map<String, String> parametreler(HttpExchange ex) throws IOException {
        Map<String, String> m = new HashMap<>();
        ayristir(ex.getRequestURI().getRawQuery(), m);
        if ("POST".equalsIgnoreCase(ex.getRequestMethod()))
            ayristir(new String(ex.getRequestBody().readAllBytes(), StandardCharsets.UTF_8), m);
        return m;
    }

    private static void ayristir(String s, Map<String, String> m) {
        if (s == null || s.isEmpty()) return;
        for (String parca : s.split("&")) {
            int i = parca.indexOf('=');
            String k = URLDecoder.decode(i < 0 ? parca : parca.substring(0, i), StandardCharsets.UTF_8);
            String v = i < 0 ? "" : URLDecoder.decode(parca.substring(i + 1), StandardCharsets.UTF_8);
            m.put(k, v);
        }
    }

    private static int sayi(String s) {
        try { return Integer.parseInt(s.trim()); } catch (Exception e) { return -1; }
    }

    private static String bosIseNull(String s) {
        return s == null || s.isBlank() ? null : s.trim();
    }

    /** System.out'a yazılanı hem konsola hem tampona yazar (State ve Facade mesajlarını okumak için). */
    private static final class Ikili extends OutputStream {
        private final OutputStream a, b;
        Ikili(OutputStream a, OutputStream b) { this.a = a; this.b = b; }
        @Override public void write(int x) throws IOException { a.write(x); b.write(x); }
        @Override public void write(byte[] d, int o, int l) throws IOException { a.write(d, o, l); b.write(d, o, l); }
        @Override public void flush() throws IOException { a.flush(); b.flush(); }
    }
}
