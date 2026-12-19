package urun;

import model.Urun;

public class Giyim extends Urun {
    public Giyim(String ad, double fiyat, int stok) { super(ad, fiyat, stok); }
    @Override public String kategori() { return "Giyim"; }
}