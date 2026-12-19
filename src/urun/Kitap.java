package urun;

import model.Urun;

public class Kitap extends Urun {
    public Kitap(String ad, double fiyat, int stok) { super(ad, fiyat, stok); }
    @Override public String kategori() { return "Kitap"; }
}