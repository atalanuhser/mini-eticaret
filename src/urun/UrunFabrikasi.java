package urun;

import model.Urun;
import veri.Logger;
import veri.Veritabani;

public abstract class UrunFabrikasi {
    // Factory Method: hangi sınıfın oluşacağına alt sınıf karar verir
    protected abstract Urun urunOlustur(String ad, double fiyat, int stok);

    // Ortak iş: oluştur → kaydet → logla
    public Urun urunEkle(String ad, double fiyat, int stok) {
        Urun u = urunOlustur(ad, fiyat, stok);
        Veritabani.getInstance().urunEkle(u);
        Logger.getInstance().log("Ürün eklendi: " + u.getAd());
        return u;
    }
}