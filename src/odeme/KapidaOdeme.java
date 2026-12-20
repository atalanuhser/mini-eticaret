package odeme;

public class KapidaOdeme implements OdemeStratejisi {
    @Override public boolean ode(double tutar) {
        System.out.println("Kapıda ödeme: kurye " + tutar + " TL tahsil edecek");
        return true;
    }
    @Override public String ad() { return "Kapıda ödeme"; }
}