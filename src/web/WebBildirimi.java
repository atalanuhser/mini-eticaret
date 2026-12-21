package web;

import bildirim.SiparisGozlemcisi;
import siparis.Siparis;

import java.time.LocalTime;
import java.util.List;

// Observer (ConcreteObserver): sipariş durumu değişince bildirim web sitesine düşer.
// Siparis sınıfında ve diğer gözlemcilerde hiçbir değişiklik yapılmadan eklendi (OCP).
public class WebBildirimi implements SiparisGozlemcisi {
    private final List<String> kutu;

    public WebBildirimi(List<String> kutu) { this.kutu = kutu; }

    @Override
    public void guncelle(Siparis s) {
        kutu.add(LocalTime.now().withNano(0).toString().substring(0, 5)
                + "|#" + s.getId() + " numaralı siparişinizin durumu: " + s.getDurum().ad());
    }
}
