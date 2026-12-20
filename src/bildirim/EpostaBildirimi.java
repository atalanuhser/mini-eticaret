package bildirim;

import siparis.Siparis;

// ConcreteObserver
public class EpostaBildirimi implements SiparisGozlemcisi {
    @Override public void guncelle(Siparis s) {
        System.out.println("[E-POSTA] " + s.getMusteri().eposta() + " → Sipariş #"
                + s.getId() + " durumu: " + s.getDurum().ad());
    }
}
