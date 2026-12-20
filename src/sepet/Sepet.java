package sepet;

import model.*;
import java.util.ArrayList;
import java.util.List;

public class Sepet implements Fiyatlandirilabilir {
    private final List<SepetKalemi> kalemler = new ArrayList<>();

    public void ekle(Urun urun, int adet) { kalemler.add(new SepetKalemi(urun, adet)); }
    public void cikar(int urunId) { kalemler.removeIf(k -> k.urun().getId() == urunId); }
    public List<SepetKalemi> getKalemler() { return kalemler; }
    public void bosalt() { kalemler.clear(); }

    @Override public double tutar() {
        return kalemler.stream().mapToDouble(SepetKalemi::araToplam).sum();
    }
    @Override public String aciklama() { return "Sepet (" + kalemler.size() + " kalem)"; }
}