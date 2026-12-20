package odeme;

public class KrediKartiAdapter implements OdemeStratejisi {
    private final SanalPosApi pos = new SanalPosApi();
    private final String kartNo;

    public KrediKartiAdapter(String kartNo) { this.kartNo = kartNo; }

    @Override public boolean ode(double tutar) {
        long kurus = Math.round(tutar * 100);            // TL → kuruş
        String sonuc = pos.cekimYap(kartNo, kurus);
        System.out.println("Sanal POS: " + kurus + " kuruş çekim → " + sonuc);
        return sonuc.equals("ONAY");                    // metin → boolean
    }
    @Override public String ad() { return "Kredi kartı"; }
}