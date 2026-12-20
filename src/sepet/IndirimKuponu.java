package sepet;

public class IndirimKuponu extends SepetEki {
    public IndirimKuponu(Fiyatlandirilabilir s) { super(s); }
    @Override public double tutar() { return sarilan.tutar() * 0.90; }
    @Override public String aciklama() { return sarilan.aciklama() + " + %10 kupon"; }
}