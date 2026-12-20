package odeme;

public class SanalPosApi {
    public String cekimYap(String kartNo, long kurus) {
        return kurus <= 5_000_000 ? "ONAY" : "RED"; // 50.000 TL üstü reddedilir
    }
}