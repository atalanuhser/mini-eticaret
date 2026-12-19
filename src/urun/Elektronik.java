package urun;

import model.Urun;

public class Elektronik extends Urun {
    public Elektronik(String ad, double fiyat, int stok) { super(ad, fiyat, stok); }
    @Override public String kategori() { return "Elektronik"; }
}