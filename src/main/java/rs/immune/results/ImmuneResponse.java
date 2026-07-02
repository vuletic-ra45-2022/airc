package rs.immune.results;

import java.util.ArrayList;
import java.util.List;

/**
 * Insertuje se prazan na pocetku sesije, a pravila ga modifikuju
 * pozivajuci setter metode
 */
public class ImmuneResponse {

    public enum Phenotype {
        TH1_RESPONSE,
        TH2_RESPONSE,
        TH17_RESPONSE,
        TREG_RESPONSE,
        CD8_CYTOTOXIC_RESPONSE,
        UNRESOLVED
    }

    private Phenotype phenotype = Phenotype.UNRESOLVED;
    private String pathogenTarget = "unknown";
    private String memoryStatus = "naive_priming";

    private final List<String> expectedEffectors   = new ArrayList<>();
    private final List<String> alarms              = new ArrayList<>();
    private final List<String> recommendations     = new ArrayList<>();

    public void setPhenotype(Phenotype p)       { this.phenotype = p; }
    public void setPathogenTarget(String t)     { this.pathogenTarget = t; }
    public void setMemoryStatus(String s)       { this.memoryStatus = s; }

    public void addEffector(String e)           { expectedEffectors.add(e); }
    public void addAlarm(String a)              { alarms.add(a); }
    public void addRecommendation(String r)     { recommendations.add(r); }

    public Phenotype     getPhenotype()          { return phenotype; }
    public String        getPathogenTarget()     { return pathogenTarget; }
    public String        getMemoryStatus()       { return memoryStatus; }
    public List<String>  getExpectedEffectors()  { return expectedEffectors; }
    public List<String>  getAlarms()             { return alarms; }
    public List<String>  getRecommendations()    { return recommendations; }

    @Override
    public String toString() {
        return "\n========================================" +
               "\n  IMUNI ODGOVOR – KLASIFIKACIJA" +
               "\n=========================================" +
               "\n  Fenotip         : " + phenotype +
               "\n  Cilj patogena   : " + pathogenTarget +
               "\n  Memorijski status: " + memoryStatus +
               "\n  Efektori        : " + expectedEffectors +
               "\n  Alarmi          : " + (alarms.isEmpty() ? "nema" : alarms) +
               "\n  Preporuke       : " + recommendations +
               "\n========================================\n";
    }
}
