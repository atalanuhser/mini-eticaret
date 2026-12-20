package sepet;

public class HizliKargo extends SepetEki {
    public HizliKargo(Fiyatlandirilabilir s) { super(s); }
    @Override public double tutar() { return sarilan.tutar() + 50; }
    @Override public String aciklama() { return sarilan.aciklama() + " + Hızlı kargo (50 TL)"; }
}