package siparis;

// ConcreteState: hazırlanan sipariş kargoya verilebilir ya da iptal edilebilir
public class Hazirlaniyor implements SiparisDurumu {
    @Override public void ilerlet(Siparis s) { s.setDurum(new Kargoda()); }
    @Override public void iptalEt(Siparis s) { s.setDurum(new IptalEdildi()); }
    @Override public String ad() { return "Hazırlanıyor"; }
}
