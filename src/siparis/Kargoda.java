package siparis;

// ConcreteState: kargodaki sipariş teslim edilir, iptal edilemez
public class Kargoda implements SiparisDurumu {
    @Override public void ilerlet(Siparis s) { s.setDurum(new TeslimEdildi()); }
    @Override public void iptalEt(Siparis s) {
        System.out.println("Kargodaki sipariş iptal edilemez.");
    }
    @Override public String ad() { return "Kargoda"; }
}
