package sepet;

public class HediyePaketi extends SepetEki {
    public HediyePaketi(Fiyatlandirilabilir s) { super(s); }
    @Override public double tutar() { return sarilan.tutar() + 25; }
    @Override public String aciklama() { return sarilan.aciklama() + " + Hediye paketi (25 TL)"; }
}