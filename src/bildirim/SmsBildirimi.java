package bildirim;

import siparis.Siparis;

// ConcreteObserver
public class SmsBildirimi implements SiparisGozlemcisi {
    @Override public void guncelle(Siparis s) {
        System.out.println("[SMS] " + s.getMusteri().telefon() + " → Sipariş #"
                + s.getId() + " durumu: " + s.getDurum().ad());
    }
}
