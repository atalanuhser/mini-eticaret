package veri;

import model.Urun;
import siparis.Siparis;
import java.util.ArrayList;
import java.util.List;

public final class Veritabani {
    private static Veritabani instance;
    private final List<Urun> urunler = new ArrayList<>();
    private final List<Siparis> siparisler = new ArrayList<>();

    private Veritabani() {}

    public static synchronized Veritabani getInstance() {
        if (instance == null) instance = new Veritabani();
        return instance;
    }

    public void urunEkle(Urun u) { urunler.add(u); }
    public List<Urun> urunleriGetir() { return urunler; }
    public Urun urunBul(int id) {
        return urunler.stream().filter(u -> u.getId() == id).findFirst().orElse(null);
    }
    public void siparisKaydet(Siparis s) { siparisler.add(s); }
    public List<Siparis> siparisleriGetir() { return siparisler; }
}