package rs.immune.facts;

public class IntermediateFacts {

    // Nivo 1 pravila

    /** CD4 T-helper putanja je aktivna (MHC II prezentacija) */
    public static class Cd4PathwayActive {
        @Override public String toString() { return "Cd4PathwayActive"; }
    }

    /** CD8 citotoksicna putanja je aktivna (MHC I prezentacija) */
    public static class Cd8PathwayActive {
        @Override public String toString() { return "Cd8PathwayActive"; }
    }

    /** Antigen je intracelijarna pretnja (bakterija ili virus na MHC II) */
    public static class IntracellularThreat {
        @Override public String toString() { return "IntracellularThreat"; }
    }

    /** Visoko antigensko opterecenje - blokira neke putanje (npr. Th17) */
    public static class StrongPrimingSignal {
        @Override public String toString() { return "StrongPrimingSignal"; }
    }

    /** Pacijent ima memorijske celije - ubrzani odgovor */
    public static class RecallResponseMode {
        @Override public String toString() { return "RecallResponseMode"; }
    }

    /** Antigen je sopstveni peptid - rizik od autoimunosti */
    public static class TolerancePathwayCandidate {
        @Override public String toString() { return "TolerancePathwayCandidate"; }
    }

    /** Zastavica: potencijalni autoimuni rizik detektovan na nivou 1 */
    public static class AutoimmuneRiskFlag {
        @Override public String toString() { return "AutoimmuneRiskFlag"; }
    }

    // Nivo 2 pravila

    /** Th1 diferencijacija je odabrana (IL-12 + IFN-g okruzenje) */
    public static class Th1Differentiation {
        @Override public String toString() { return "Th1Differentiation"; }
    }

    /** Inflamatorni bias - pracen uz Th1 */
    public static class InflammatoryBias {
        @Override public String toString() { return "InflammatoryBias"; }
    }

    /** Th2 diferencijacija je odabrana (IL-4, bez IL-12) */
    public static class Th2Differentiation {
        @Override public String toString() { return "Th2Differentiation"; }
    }

    /** Humoralni bias - pracen uz Th2 */
    public static class HumoralBias {
        @Override public String toString() { return "HumoralBias"; }
    }

    /** Th17 diferencijacija je odabrana (IL-6 + TGF-b, umereno opterecenje) */
    public static class Th17Differentiation {
        @Override public String toString() { return "Th17Differentiation"; }
    }

    /** Mukozni odbrambeni bias - pracen uz Th17 */
    public static class MucosalDefenseBias {
        @Override public String toString() { return "MucosalDefenseBias"; }
    }

    /** Treg diferencijacija je odabrana (TGF-b + IL-10, bez IL-6) */
    public static class TregDifferentiation {
        @Override public String toString() { return "TregDifferentiation"; }
    }

    /** Supresioni bias - pracen uz Treg */
    public static class SuppressionBias {
        @Override public String toString() { return "SuppressionBias"; }
    }

    /** CTL (citotoksicni T-limfocit) aktivacija - CD8 + IL-12 */
    public static class CtlActivation {
        @Override public String toString() { return "CtlActivation"; }
    }

    /** Ubrzana B-celijska pomoc - memorijski recall + CD4 */
    public static class AcceleratedBCellHelp {
        @Override public String toString() { return "AcceleratedBCellHelp"; }
    }

    // ── Forward chaining ────────────────────────────────────────────────────

    /** Nivo pretnje, izveden iz L1 indikatora (intracelijarna+opterecenje) */
    public static class ThreatLevel {
        public enum Level { LOW, ELEVATED, HIGH, CRITICAL }
        private final Level level;
        public ThreatLevel(Level level) { this.level = level; }
        public Level getLevel() { return level; }
        @Override public String toString() { return "ThreatLevel{" + level + "}"; }
    }

    /** Cross-armed odgovor: i CTL i Th1 put su istovremeno aktivni */
    public static class CrossArmedResponse {
        @Override public String toString() { return "CrossArmedResponse"; }
    }

    // ── Accumulate ──────────────────────────────────────────────────────────

    /** Izvedeno akumulacijom: >= 2 antigena u radnoj memoriji sesije */
    public static class CoInfectionBurden {
        private final int count;
        public CoInfectionBurden(int count) { this.count = count; }
        public int getCount() { return count; }
        @Override public String toString() { return "CoInfectionBurden{count=" + count + "}"; }
    }

    /** Izvedeno akumulacijom: >= 3 pro-inflamatorna citokin signala */
    public static class CytokineStormRisk {
        private final int count;
        public CytokineStormRisk(int count) { this.count = count; }
        public int getCount() { return count; }
        @Override public String toString() { return "CytokineStormRisk{count=" + count + "}"; }
    }

    // ── CEP ────────────────────────────────────────────────────────────────

    /** Detektovana burst-izlozenost: >= 2 HIGH antigena unutar 10 minuta */
    public static class AntigenBurst {
        private final int count;
        public AntigenBurst(int count) { this.count = count; }
        public int getCount() { return count; }
        @Override public String toString() { return "AntigenBurst{count=" + count + "}"; }
    }
}
