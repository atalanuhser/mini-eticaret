package odeme;

public class HavaleOdemesi implements OdemeStratejisi {
    @Override public boolean ode(double tutar) {
        System.out.println("Havale bekleniyor: " + tutar + " TL");
        return true;
    }
    @Override public String ad() { return "Havale/EFT"; }
}