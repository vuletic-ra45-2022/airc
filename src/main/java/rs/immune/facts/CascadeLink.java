package rs.immune.facts;

/**
 * Predstavlja jednu vezu u grafu imunolooske kaskade signala.
 * Koristi se za rekurzivni backward chaining upit canReach/2.
 */
public class CascadeLink {
    private final String source;
    private final String target;

    public CascadeLink(String source, String target) {
        this.source = source;
        this.target = target;
    }

    public String getSource() { return source; }
    public String getTarget() { return target; }

    @Override
    public String toString() {
        return "CascadeLink{" + source + " -> " + target + "}";
    }
}
