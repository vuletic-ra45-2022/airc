package rs.immune.facts;

/**
 * Primarna ulazna cinjenica: opisuje antigen koji pokrece imuni odgovor.
 */
public class AntigenFact {

    public enum AntigenType {
        VIRUS,
        INTRACELLULAR_BACTERIA,
        EXTRACELLULAR_BACTERIA,
        PARASITE,
        FUNGUS,
        SELF_PEPTIDE
    }

    public enum Load {
        LOW, MODERATE, HIGH
    }

    public enum MhcClass {
        MHC_I,   // prezentuje CD8 T-celijama (citotoksicni odgovor)
        MHC_II   // prezentuje CD4 T-celijama (pomocni odgovor)
    }

    private final AntigenType type;
    private final Load load;
    private final MhcClass mhcClass;
    private final long timestamp;

    /** Backward-compatible constructor — koristi trenutni sistemski sat. */
    public AntigenFact(AntigenType type, Load load, MhcClass mhcClass) {
        this(type, load, mhcClass, System.currentTimeMillis());
    }

    /** CEP constructor — eksplicitni timestamp za deterministicke testove. */
    public AntigenFact(AntigenType type, Load load, MhcClass mhcClass, long timestamp) {
        this.type      = type;
        this.load      = load;
        this.mhcClass  = mhcClass;
        this.timestamp = timestamp;
    }

    public AntigenType getType()      { return type; }
    public Load        getLoad()      { return load; }
    public MhcClass    getMhcClass()  { return mhcClass; }
    public long        getTimestamp() { return timestamp; }

    @Override
    public String toString() {
        return "AntigenFact{type=" + type + ", load=" + load + ", mhcClass=" + mhcClass + "}";
    }
}
