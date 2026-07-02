package rs.immune.facts;

/**
 * Istorija pacijenta relevantna za imuni odgovor.
 */
public class PatientHistory {

    public enum ExposureStatus {
        NAIVE,   // prvi susret s antigenom
        MEMORY   // memorijske celije vec postoje
    }

    private final ExposureStatus priorExposure;

    public PatientHistory(ExposureStatus priorExposure) {
        this.priorExposure = priorExposure;
    }

    public ExposureStatus getPriorExposure() { return priorExposure; }

    public boolean isNaive()  { return priorExposure == ExposureStatus.NAIVE; }
    public boolean isMemory() { return priorExposure == ExposureStatus.MEMORY; }

    @Override
    public String toString() {
        return "PatientHistory{priorExposure=" + priorExposure + "}";
    }
}
