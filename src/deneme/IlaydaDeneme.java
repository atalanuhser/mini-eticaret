package deneme;

import model.Urun;
import odeme.*;
import sepet.*;
import urun.*;

public class IlaydaDeneme {
    public static void main(String[] args) {
        Urun kulaklik = new ElektronikFabrikasi().urunEkle("Kulaklık", 1200, 10);
        Urun roman = new KitapFabrikasi().urunEkle("Roman", 180, 20);
        Sepet sepet = new Sepet();
        sepet.ekle(kulaklik, 1);
        sepet.ekle(roman, 2);
        System.out.println(sepet.aciklama() + " = " + sepet.tutar());

        // Strategy: aynı tutar, üç farklı yöntem, aynı çağrı
        OdemeStratejisi[] yontemler = {new HavaleOdemesi(), new KapidaOdeme(),
                new KrediKartiAdapter("TEST-KART-0001")};
        for (OdemeStratejisi o : yontemler) System.out.println(o.ad() + " → " + o.ode(sepet.tutar()));

        // Adapter: 50.000 TL üstü reddedilmeli
        System.out.println("Büyük tutar → " + new KrediKartiAdapter("TEST-KART-0001").ode(60000));
        // Decorator: sepet → hediye paketi → hızlı kargo → kupon
        Fiyatlandirilabilir son = new IndirimKuponu(new HizliKargo(new HediyePaketi(sepet)));
        System.out.println(son.aciklama() + " = " + son.tutar());
    }
}
