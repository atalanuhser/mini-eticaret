package siparis;

// ConcreteState: son durum, iptal yerine iade gerekir
public class TeslimEdildi implements SiparisDurumu {
    @Override public void ilerlet(Siparis s) {
        System.out.println("Sipariş zaten teslim edildi.");
    }
    @Override public void iptalEt(Siparis s) {
        System.out.println("Teslim edilen sipariş iptal edilemez, iade talebi açın.");
    }
    @Override public String ad() { return "Teslim edildi"; }
}
