package rs.immune.facts;

/**
 * Jedan aktiviran citokin-signal, dekomponovan iz CytokineEnvironment.
 * Individualnim instancama omogucavamo accumulate brojanje u DRL-u
 * bez promene API-ja CytokineEnvironment klase.
 */
public class CytokineSignal {
    private final String  name;
    private final boolean proInflammatory;

    public CytokineSignal(String name, boolean proInflammatory) {
        this.name            = name;
        this.proInflammatory = proInflammatory;
    }

    public String  getName()           { return name; }
    public boolean isProInflammatory() { return proInflammatory; }

    @Override
    public String toString() {
        return "CytokineSignal{" + name + ", proInflam=" + proInflammatory + "}";
    }
}
