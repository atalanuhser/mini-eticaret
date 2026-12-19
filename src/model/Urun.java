package model;

public abstract class Urun {
    private static int sayac = 1;
    private final int id;
    private final String ad;
    private final double fiyat;
    private int stok;

    protected Urun(String ad, double fiyat, int stok) {
        this.id = sayac++;
        this.ad = ad;
        this.fiyat = fiyat;
        this.stok = stok;
    }

    public abstract String kategori();

    public int getId() { return id; }
    public String getAd() { return ad; }
    public double getFiyat() { return fiyat; }
    public int getStok() { return stok; }
    public boolean stokYeterli(int adet) { return stok >= adet; }
    public void stokDus(int adet) { stok -= adet; }

    @Override
    public String toString() {
        return id + ") " + ad + " [" + kategori() + "] " + fiyat + " TL, stok: " + stok;
    }
}