//TIP To <b>Run</b> code, press <shortcut actionId="Run"/> or
// click the <icon src="AllIcons.Actions.Execute"/> icon in the gutter.
import facade.SiparisFacade;
import model.*;
import odeme.*;
import sepet.*;
import siparis.Siparis;
import urun.*;
import veri.Veritabani;

public class Main {
    public static void main(String[] args) {
        // 1. Ürünler → Factory Method + Singleton
        UrunFabrikasi elektronik = new ElektronikFabrikasi();
        UrunFabrikasi giyim = new GiyimFabrikasi();
        UrunFabrikasi kitap = new KitapFabrikasi();
        Urun kulaklik = elektronik.urunEkle("Bluetooth Kulaklık", 1200, 10);
        giyim.urunEkle("Kışlık Mont", 2500, 5);
        Urun roman = kitap.urunEkle("Suç ve Ceza", 180, 20);
        Veritabani.getInstance().urunleriGetir().forEach(System.out::println);

        // 2. Sepet + ekler → Decorator
        Sepet sepet = new Sepet();
        sepet.ekle(kulaklik, 1);
        sepet.ekle(roman, 2);
        Fiyatlandirilabilir son = new IndirimKuponu(new HizliKargo(new HediyePaketi(sepet)));
        System.out.println(son.aciklama() + " = " + son.tutar() + " TL");

        // 3. Ödeme seçimi → Strategy + Adapter
        OdemeStratejisi odeme = new KrediKartiAdapter("TEST-KART-0001");

        // 4. Sipariş → Facade (içinde Builder + Observer)
        Musteri m = new Musteri("Ayşe Yılmaz", "ayse@ornek.com", "0555 000 00 00");
        Siparis s = new SiparisFacade().siparisVer(m, sepet, son, odeme, "Elazığ, Merkez");

        // 5. Durum değişimi → State, her değişimde Observer bildirimi
        s.ilerlet();  // Hazırlanıyor → Kargoda
        s.iptalEt();  // Kargodaki sipariş iptal edilemez
        s.ilerlet();  // Kargoda → Teslim edildi
    }
}