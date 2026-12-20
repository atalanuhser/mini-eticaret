package siparis;

import bildirim.SiparisGozlemcisi;
import model.Musteri;
import model.SepetKalemi;
import java.util.ArrayList;
import java.util.List;

// Builder (Product) + State (Context) + Observer (Subject)
public class Siparis {
    private static int sayac = 1;
    private final int id;
    private final Musteri musteri;
    private final List<SepetKalemi> kalemler;
    private final String adres;
    private final double toplam;
    private final String odemeYontemi;
    private SiparisDurumu durum = new Hazirlaniyor();
    private final List<SiparisGozlemcisi> gozlemciler = new ArrayList<>();

    // private: sipariş yalnızca Builder ile oluşur
    private Siparis(Builder b) {
        this.id = sayac++;
        this.musteri = b.musteri;
        this.kalemler = List.copyOf(b.kalemler); // sepet boşalınca sipariş etkilenmesin
        this.adres = b.adres;
        this.toplam = b.toplam;
        this.odemeYontemi = b.odemeYontemi;
    }

    // State: işi o anki durum nesnesine devreder
    public void ilerlet() { durum.ilerlet(this); }
    public void iptalEt() { durum.iptalEt(this); }

    void setDurum(SiparisDurumu yeni) { // paket içi: yalnızca durum sınıfları çağırır
        this.durum = yeni;
        bildir();
    }

    // Observer
    public void gozlemciEkle(SiparisGozlemcisi g) { gozlemciler.add(g); }
    private void bildir() { gozlemciler.forEach(g -> g.guncelle(this)); }

    public int getId() { return id; }
    public Musteri getMusteri() { return musteri; }
    public List<SepetKalemi> getKalemler() { return kalemler; }
    public String getAdres() { return adres; }
    public double getToplam() { return toplam; }
    public String getOdemeYontemi() { return odemeYontemi; }
    public SiparisDurumu getDurum() { return durum; }

    // Builder
    public static class Builder {
        private Musteri musteri;
        private List<SepetKalemi> kalemler = new ArrayList<>();
        private String adres;
        private double toplam;
        private String odemeYontemi;

        public Builder musteri(Musteri m) { this.musteri = m; return this; }
        public Builder kalemler(List<SepetKalemi> k) { this.kalemler = k; return this; }
        public Builder adres(String a) { this.adres = a; return this; }
        public Builder toplam(double t) { this.toplam = t; return this; }
        public Builder odemeYontemi(String o) { this.odemeYontemi = o; return this; }

        public Siparis build() {
            if (musteri == null || adres == null || kalemler == null || kalemler.isEmpty())
                throw new IllegalStateException("Müşteri, adres ve en az 1 ürün zorunlu");
            return new Siparis(this);
        }
    }
}
