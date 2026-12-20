package bildirim;

import siparis.Siparis;
import veri.Logger;

// ConcreteObserver: yönetici paneline kayıt düşer (Singleton Logger ile)
public class YoneticiPaneli implements SiparisGozlemcisi {
    @Override public void guncelle(Siparis s) {
        Logger.getInstance().log("Yönetici paneli: Sipariş #" + s.getId() + " → " + s.getDurum().ad());
    }
}
