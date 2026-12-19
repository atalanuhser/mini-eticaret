package urun;

import model.Urun;

public class KitapFabrikasi extends UrunFabrikasi {
    @Override
    protected Urun urunOlustur(String ad, double fiyat, int stok) {
        return new Kitap(ad, fiyat, stok);
    }
}