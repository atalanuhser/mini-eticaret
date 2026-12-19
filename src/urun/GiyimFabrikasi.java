package urun;

import model.Urun;

public class GiyimFabrikasi extends UrunFabrikasi {
    @Override
    protected Urun urunOlustur(String ad, double fiyat, int stok) {
        return new Giyim(ad, fiyat, stok);
    }
}