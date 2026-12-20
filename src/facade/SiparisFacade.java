package facade;

import bildirim.*;
import model.*;
import odeme.OdemeStratejisi;
import sepet.*;
import siparis.Siparis;
import veri.*;

public class SiparisFacade {
    private final Veritabani db = Veritabani.getInstance();
    private final Logger log = Logger.getInstance();

    public Siparis siparisVer(Musteri musteri, Sepet sepet, Fiyatlandirilabilir sonTutar,
                              OdemeStratejisi odeme, String adres) {
        // 1. Stok kontrolü
        for (SepetKalemi k : sepet.getKalemler()) {
            if (!k.urun().stokYeterli(k.adet())) {
                log.log("Stok yetersiz: " + k.urun().getAd());
                return null;
            }
        }
        // 2. Ödeme (Strategy)
        double tutar = sonTutar.tutar();
        if (!odeme.ode(tutar)) { log.log("Ödeme reddedildi"); return null; }
        // 3. Sipariş nesnesi (Builder)
        Siparis s = new Siparis.Builder()
                .musteri(musteri).kalemler(sepet.getKalemler())
                .adres(adres).toplam(tutar).odemeYontemi(odeme.ad())
                .build();
        // 4. Bildirimler (Observer)
        s.gozlemciEkle(new EpostaBildirimi());
        s.gozlemciEkle(new SmsBildirimi());
        s.gozlemciEkle(new YoneticiPaneli());
        // 5. Stok düş, kaydet, sepeti boşalt
        sepet.getKalemler().forEach(k -> k.urun().stokDus(k.adet()));
        db.siparisKaydet(s);
        sepet.bosalt();
        log.log("Sipariş oluşturuldu: #" + s.getId());
        return s;
    }
}