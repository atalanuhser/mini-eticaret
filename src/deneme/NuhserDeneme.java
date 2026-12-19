package deneme;

import model.Urun;
import urun.*;
import veri.Veritabani;

public class NuhserDeneme {
    public static void main(String[] args) {
        // Singleton: iki çağrı aynı nesneyi vermeli
        System.out.println("Aynı nesne mi? " + (Veritabani.getInstance() == Veritabani.getInstance()));

        // Factory Method: kategoriye göre doğru sınıf oluşmalı
        UrunFabrikasi f1 = new ElektronikFabrikasi();
        UrunFabrikasi f2 = new KitapFabrikasi();
        f1.urunEkle("Test Telefon", 9000, 3);
        f2.urunEkle("Test Kitap", 150, 10);
        for (Urun u : Veritabani.getInstance().urunleriGetir()) System.out.println(u);
    }
}