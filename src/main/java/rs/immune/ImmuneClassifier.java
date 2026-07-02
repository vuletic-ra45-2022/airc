package rs.immune;

import org.kie.api.KieServices;
import org.kie.api.runtime.KieContainer;
import org.kie.api.runtime.KieSession;
import org.kie.api.runtime.KieSessionConfiguration;
import org.kie.api.runtime.conf.ClockTypeOption;

import rs.immune.facts.AntigenFact;
import rs.immune.facts.AntigenFact.*;
import rs.immune.facts.CytokineEnvironment;
import rs.immune.facts.PatientHistory;
import rs.immune.facts.PatientHistory.ExposureStatus;
import rs.immune.results.ImmuneResponse;

/**
 * Glavni pokretac sistema.
 *
 * Demonstrira cetiri scenarija:
 *   1. Th1  – intracelularna bakterija, IL-12 + IFN-g okruzenje
 *   2. Th2  – parazit, IL-4 okruzenje bez IL-12
 *   3. Th17 – gljivica, IL-6 + TGF-b, umereno opterecenje
 *   4. CD8  – virusna infekcija, MHC I prezentacija + IL-12
 */
public class ImmuneClassifier {

    private final KieContainer kieContainer;

    public ImmuneClassifier() {
        KieServices ks = KieServices.Factory.get();
        this.kieContainer = ks.getKieClasspathContainer();
    }

    /**
     * Pokrece jednu sesiju klasifikatora za dati skup ulaza.
     * Svaka sesija je nezavisna – working memory se ne deli izmedju scenarija.
     */
    public ImmuneResponse classify(AntigenFact antigen,
                                   CytokineEnvironment cytokines,
                                   PatientHistory history) {

        // Otvoriti novu stateful sesiju (svaki poziv dobija svoju kopiju WM)
        KieSession session = kieContainer.newKieSession("ImmuneKSession");

        ImmuneResponse response = new ImmuneResponse();

        try {
            session.insert(antigen);
            session.insert(cytokines);
            session.insert(history);
            session.insert(response);

            int rulesFired = session.fireAllRules();
            System.out.println("[ENGINE] Ukupno aktiviranih pravila: " + rulesFired);

        } finally {
            session.dispose();
        }

        return response;
    }

    // New overload that accepts multiple antigens so a single session can reason
    // about co-occurring antigens (useful to demonstrate rule chaining like R3.6)
    public ImmuneResponse classify(AntigenFact[] antigens,
                                   CytokineEnvironment cytokines,
                                   PatientHistory history) {
        KieSession session = kieContainer.newKieSession("ImmuneKSession");
        ImmuneResponse response = new ImmuneResponse();

        try {
            for (AntigenFact a : antigens) {
                session.insert(a);
            }
            session.insert(cytokines);
            session.insert(history);
            session.insert(response);

            int rulesFired = session.fireAllRules();
            System.out.println("[ENGINE] Ukupno aktiviranih pravila: " + rulesFired);

        } finally {
            session.dispose();
        }

        return response;
    }

    /**
     * Kreira novu KieSession sa PSEUDO satom za deterministicne CEP testove.
     * Pozivalac mora da pozove session.dispose() kada zavrsi.
     * Koristiti SessionPseudoClock clock = session.getSessionClock() za napredovanje vremena.
     */
    public KieSession newCepSession() {
        KieServices ks = KieServices.Factory.get();
        KieSessionConfiguration conf = ks.newKieSessionConfiguration();
        conf.setOption(ClockTypeOption.get("pseudo"));
        return kieContainer.newKieSession("ImmuneKSession", conf);
    }

    // demonstracioni scenariji
    public static void main(String[] args) {
        ImmuneClassifier classifier = new ImmuneClassifier();

        // Scenario 1: Th1 odgovor
        //  Mycobacterium tuberculosis (intracelularna bakterija)
        //  prezentovana na MHC II, umereno opterecenje.
        //  IL-12 i IFN-gama prisutni (aktivirani makrofagi/NK celije).
        System.out.println("\n\n=== SCENARIO 1: Intracelularna bakterija (ocekujemo Th1) ===");

        AntigenFact ag1 = new AntigenFact(
            AntigenType.INTRACELLULAR_BACTERIA,
            Load.MODERATE,
            MhcClass.MHC_II
        );
        CytokineEnvironment cy1 = new CytokineEnvironment(
            true,   // IL-12
            true,   // IFN-g
            false,  // IL-4
            false,  // IL-6
            false,  // TGF-b
            false   // IL-10
        );
        PatientHistory ph1 = new PatientHistory(ExposureStatus.NAIVE);

        ImmuneResponse r1 = classifier.classify(ag1, cy1, ph1);
        System.out.println(r1);

        // Scenario 2: Th2 odgovor
        //  Helmint (parazit) prezentovan na MHC II.
        //  IL-4 prisutan, IL-12 odsutan.
        System.out.println("\n\n=== SCENARIO 2: Parazit (ocekujemo Th2) ===");

        AntigenFact ag2 = new AntigenFact(
            AntigenType.PARASITE,
            Load.MODERATE,
            MhcClass.MHC_II
        );
        CytokineEnvironment cy2 = new CytokineEnvironment(
            false,  // IL-12
            false,  // IFN-g
            true,   // IL-4
            false,  // IL-6
            false,  // TGF-b
            false   // IL-10
        );
        PatientHistory ph2 = new PatientHistory(ExposureStatus.NAIVE);

        ImmuneResponse r2 = classifier.classify(ag2, cy2, ph2);
        System.out.println(r2);

        // Scenario 3: Th17 odgovor
        //  Candida (gljivica) na MHC II, UMERENO opterecenje (vazno!).
        //  IL-6 + TGF-b prisutni. Nema IL-12 koji bi dominirao.
        //  Da je opterecenje HIGH, R1.4 bi asertovao StrongPrimingSignal
        //  i R2.3 bi bio blokiran.
        System.out.println("\n\n=== SCENARIO 3: Gljivica, umereno opterecenje (ocekujemo Th17) ===");

        AntigenFact ag3 = new AntigenFact(
            AntigenType.FUNGUS,
            Load.MODERATE,      // HIGH bi blokirao Th17!
            MhcClass.MHC_II
        );
        CytokineEnvironment cy3 = new CytokineEnvironment(
            false,  // IL-12
            false,  // IFN-g
            false,  // IL-4
            true,   // IL-6
            true,   // TGF-b
            false   // IL-10
        );
        PatientHistory ph3 = new PatientHistory(ExposureStatus.NAIVE);

        ImmuneResponse r3 = classifier.classify(ag3, cy3, ph3);
        System.out.println(r3);

        // Scenario 4: CD8 citotoksicni odgovor
        //  Influenza virus na MHC I, visoko opterecenje.
        //  IL-12 prisutan (NK celije aktivne).
        System.out.println("\n\n=== SCENARIO 4: Virusna infekcija na MHC I (ocekujemo CD8) ===");

        AntigenFact ag4 = new AntigenFact(
            AntigenType.VIRUS,
            Load.HIGH,
            MhcClass.MHC_I
        );
        CytokineEnvironment cy4 = new CytokineEnvironment(
            true,   // IL-12
            false,  // IFN-g
            false,  // IL-4
            false,  // IL-6
            false,  // TGF-b
            false   // IL-10
        );
        PatientHistory ph4 = new PatientHistory(ExposureStatus.NAIVE);

        ImmuneResponse r4 = classifier.classify(ag4, cy4, ph4);
        System.out.println(r4);

        // Scenario 5: Recall + CD4 + Th1 cytokines -> memorija konsolidovana (R3.7)
        //  Pokazuje lancanje: R1.5 (RecallResponseMode) + R1.2/R1.2b (Cd4PathwayActive)
        //  -> R2.6 (AcceleratedBCellHelp) + R2.1 (Th1Differentiation) -> R3.7 (memorija konsolidovana)
        System.out.println("\n\n==== SCENARIO 5: Imunoloska memorija + CD4 antigen + Th1 citokini (ocekujemo R3.7) ===");

        AntigenFact ag5 = new AntigenFact(
            AntigenType.INTRACELLULAR_BACTERIA,
            Load.MODERATE,
            MhcClass.MHC_II
        );
        CytokineEnvironment cy5 = new CytokineEnvironment(
            true,   // IL-12 (Th1)
            true,   // IFN-g (Th1)
            false,  // IL-4
            false,  // IL-6
            false,  // TGF-b
            false   // IL-10
        );
        PatientHistory ph5 = new PatientHistory(ExposureStatus.MEMORY); // R1.5 -> RecallResponseMode

        ImmuneResponse r5 = classifier.classify(ag5, cy5, ph5);
        System.out.println(r5);

        // Scenario 6: Prezentacija domacinskog peptida uz infektivni CD4 antigen -> autoimuni alarm (R3.6)
        //  Dodajemo dva antigena u istoj sesiji: SELF_PEPTIDE (R1.3 -> AutoimmuneRiskFlag)
        //  i INTRACELLULAR_BACTERIA prezentovan na MHC II (R1.2b -> Cd4PathwayActive); zajedno sa
        //  Th1 citokinima (IL-12 + IFN-g) trebalo bi da vodi do Th1Differentiation + AutoimmuneRiskFlag -> R3.6
        System.out.println("\n\n=== SCENARIO 6: Domacinski peptid + strani CD4 antigen + Th1 citokini (ocekujemo R3.6 alarm) ===");

        AntigenFact ag6_self = new AntigenFact(
            AntigenType.SELF_PEPTIDE,
            Load.MODERATE,
            MhcClass.MHC_II
        );
        AntigenFact ag6_foreign = new AntigenFact(
            AntigenType.INTRACELLULAR_BACTERIA,
            Load.MODERATE,
            MhcClass.MHC_II
        );
        CytokineEnvironment cy6 = new CytokineEnvironment(
            true,   // IL-12
            true,   // IFN-g
            false,  // IL-4
            false,  // IL-6
            false,  // TGF-b
            false   // IL-10
        );
        PatientHistory ph6 = new PatientHistory(ExposureStatus.NAIVE);

        ImmuneResponse r6 = classifier.classify(new AntigenFact[]{ ag6_self, ag6_foreign }, cy6, ph6);
        System.out.println(r6);
    }
}
