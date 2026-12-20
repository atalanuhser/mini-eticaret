package siparis;

// ConcreteState: iptal edilmiş siparişte hiçbir işlem yapılamaz
public class IptalEdildi implements SiparisDurumu {
    @Override public void ilerlet(Siparis s) {
        System.out.println("İptal edilmiş siparişte işlem yapılamaz.");
    }
    @Override public void iptalEt(Siparis s) {
        System.out.println("İptal edilmiş siparişte işlem yapılamaz.");
    }
    @Override public String ad() { return "İptal edildi"; }
}
