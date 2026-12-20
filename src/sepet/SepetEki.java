package sepet;

public abstract class SepetEki implements Fiyatlandirilabilir {
    protected final Fiyatlandirilabilir sarilan;
    protected SepetEki(Fiyatlandirilabilir sarilan) { this.sarilan = sarilan; }
}