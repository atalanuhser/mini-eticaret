package urun;

import model.Urun;

public class ElektronikFabrikasi extends UrunFabrikasi {
    @Override
    protected Urun urunOlustur(String ad, double fiyat, int stok) {
        return new Elektronik(ad, fiyat, stok);
    }
}