package rs.immune.facts;

/**
 * Citokinsko okruzenje u trenutku diferencijacije T-celija.
 * Svaki boolean odgovara pitanju "da li je ovaj citokin prisutan?"
 */
public class CytokineEnvironment {

    // Pro-Th1 citokini
    private final boolean il12Present;   // Interleukin-12  -> pokrece Th1 diferencijaciju
    private final boolean ifngPresent;   // Interferon-gama -> pojacava Th1 bias

    // Pro-Th2 citokini
    private final boolean il4Present;    // Interleukin-4 -> pokrece Th2 diferencijaciju

    // Pro-Th17 / pro-Treg citokini (kontekstno-zavisni)
    private final boolean il6Present;    // Interleukin-6 -> zajedno s TGF-b -> Th17
    private final boolean tgfbPresent;   // TGF-beta      -> zajedno s IL-6 -> Th17; bez IL-6 -> Treg

    // Antiinflamatorni / regulatorni
    private final boolean il10Present;   // Interleukin-10 -> supresorni Treg

    public CytokineEnvironment(boolean il12Present, boolean ifngPresent,
                                boolean il4Present,  boolean il6Present,
                                boolean tgfbPresent, boolean il10Present) {
        this.il12Present  = il12Present;
        this.ifngPresent  = ifngPresent;
        this.il4Present   = il4Present;
        this.il6Present   = il6Present;
        this.tgfbPresent  = tgfbPresent;
        this.il10Present  = il10Present;
    }

    public boolean isIl12Present()  { return il12Present; }
    public boolean isIfngPresent()  { return ifngPresent; }
    public boolean isIl4Present()   { return il4Present; }
    public boolean isIl6Present()   { return il6Present; }
    public boolean isTgfbPresent()  { return tgfbPresent; }
    public boolean isIl10Present()  { return il10Present; }

    @Override
    public String toString() {
        return "CytokineEnvironment{IL-12=" + il12Present +
               ", IFN-g=" + ifngPresent +
               ", IL-4="  + il4Present  +
               ", IL-6="  + il6Present  +
               ", TGF-b=" + tgfbPresent +
               ", IL-10=" + il10Present + "}";
    }
}
