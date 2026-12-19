package model;

public record SepetKalemi(Urun urun, int adet) {
    public double araToplam() { return urun.getFiyat() * adet; }
}