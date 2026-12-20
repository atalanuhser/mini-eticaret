package deneme;

import bildirim.EpostaBildirimi;
import bildirim.SmsBildirimi;
import bildirim.YoneticiPaneli;
import model.Musteri;
import model.SepetKalemi;
import siparis.Siparis;
import urun.Elektronik;
import java.util.List;

public class CemreDeneme {
    public static void main(String[] args) {
        Musteri m = new Musteri("Test Müşteri", "test@ornek.com", "0555 111 11 11");
        List<SepetKalemi> kalemler = List.of(new SepetKalemi(new Elektronik("Test Ürün", 100, 5), 2));

        // Builder: eksiksiz sipariş
        Siparis s = new Siparis.Builder().musteri(m).kalemler(kalemler)
                .adres("Elazığ").toplam(200).odemeYontemi("Havale/EFT").build();
        System.out.println("Sipariş #" + s.getId() + " durumu: " + s.getDurum().ad());

        // Builder: adres eksik → hata vermeli
        try {
            new Siparis.Builder().musteri(m).kalemler(kalemler).build();
        } catch (IllegalStateException e) {
            System.out.println("Beklenen hata: " + e.getMessage());
        }

        // Observer: üç gözlemci abone olur
        s.gozlemciEkle(new EpostaBildirimi());
        s.gozlemciEkle(new SmsBildirimi());
        s.gozlemciEkle(new YoneticiPaneli());

        // State: geçişler ve kurallar
        s.ilerlet();   // Kargoda
        s.iptalEt();   // Kargodaki sipariş iptal edilemez.
        s.ilerlet();   // Teslim edildi
        s.iptalEt();   // iade talebi açın
        System.out.println("Son durum: " + s.getDurum().ad());

        // State: hazırlanırken iptal edilebilir, sonra işlem yapılamaz
        Siparis s2 = new Siparis.Builder().musteri(m).kalemler(kalemler)
                .adres("Elazığ").toplam(200).odemeYontemi("Kapıda ödeme").build();
        s2.gozlemciEkle(new EpostaBildirimi());
        s2.iptalEt();  // İptal edildi
        s2.ilerlet();  // İptal edilmiş siparişte işlem yapılamaz.
    }
}
