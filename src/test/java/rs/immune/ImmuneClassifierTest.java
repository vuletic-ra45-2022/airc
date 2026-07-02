package rs.immune;

import org.junit.jupiter.api.*;
import static org.junit.jupiter.api.Assertions.*;

import org.kie.api.runtime.KieSession;
import org.kie.api.runtime.rule.QueryResults;
import org.drools.core.time.impl.PseudoClockScheduler;

import rs.immune.facts.AntigenFact;
import rs.immune.facts.AntigenFact.*;
import rs.immune.facts.CytokineEnvironment;
import rs.immune.facts.PatientHistory;
import rs.immune.facts.PatientHistory.ExposureStatus;
import rs.immune.results.ImmuneResponse;
import rs.immune.results.ImmuneResponse.Phenotype;

import java.util.concurrent.TimeUnit;

@DisplayName("Klasifikator adaptivnog imunog odgovora")
class ImmuneClassifierTest {

    private static ImmuneClassifier classifier;

    @BeforeAll
    static void setup() {
        classifier = new ImmuneClassifier();
    }

    // ─────────────────────────────────────────────────────────────────────
    // Scenario 1 – Th1 odgovor
    // ─────────────────────────────────────────────────────────────────────
    @Test
    @DisplayName("Sc1: Intracelularna bakterija + IL-12 + IFN-g → Th1")
    void testTh1Response() {
        AntigenFact ag = new AntigenFact(
            AntigenType.INTRACELLULAR_BACTERIA, Load.MODERATE, MhcClass.MHC_II);
        CytokineEnvironment cy = new CytokineEnvironment(
            true, true, false, false, false, false);
        PatientHistory ph = new PatientHistory(ExposureStatus.NAIVE);

        ImmuneResponse r = classifier.classify(ag, cy, ph);

        assertEquals(Phenotype.TH1_RESPONSE, r.getPhenotype());
        assertTrue(r.getExpectedEffectors().contains("macrophage_activation"));
        assertTrue(r.getExpectedEffectors().contains("IgG_opsonization"));
        assertTrue(r.getAlarms().isEmpty(), "Ne sme biti alarma za normalnu Th1");
    }

    // ─────────────────────────────────────────────────────────────────────
    // Scenario 2 – Th2 odgovor
    // ─────────────────────────────────────────────────────────────────────
    @Test
    @DisplayName("Sc2: Parazit + IL-4 (bez IL-12) → Th2")
    void testTh2Response() {
        AntigenFact ag = new AntigenFact(
            AntigenType.PARASITE, Load.MODERATE, MhcClass.MHC_II);
        CytokineEnvironment cy = new CytokineEnvironment(
            false, false, true, false, false, false);
        PatientHistory ph = new PatientHistory(ExposureStatus.NAIVE);

        ImmuneResponse r = classifier.classify(ag, cy, ph);

        assertEquals(Phenotype.TH2_RESPONSE, r.getPhenotype());
        assertTrue(r.getExpectedEffectors().contains("IgE_production"));
        assertTrue(r.getExpectedEffectors().contains("eosinophil_recruitment"));
    }

    // ─────────────────────────────────────────────────────────────────────
    // Scenario 3 – Th17 odgovor
    // ─────────────────────────────────────────────────────────────────────
    @Test
    @DisplayName("Sc3: Gljivica + IL-6 + TGF-b, umereno opterecenje → Th17")
    void testTh17Response() {
        AntigenFact ag = new AntigenFact(
            AntigenType.FUNGUS, Load.MODERATE, MhcClass.MHC_II);
        CytokineEnvironment cy = new CytokineEnvironment(
            false, false, false, true, true, false);
        PatientHistory ph = new PatientHistory(ExposureStatus.NAIVE);

        ImmuneResponse r = classifier.classify(ag, cy, ph);

        assertEquals(Phenotype.TH17_RESPONSE, r.getPhenotype());
        assertTrue(r.getExpectedEffectors().contains("neutrophil_recruitment"));
    }

    // ─────────────────────────────────────────────────────────────────────
    // Scenario 3b – blokiranje Th17 visokim opterecenjem (R2.3 NOT uslov)
    // ─────────────────────────────────────────────────────────────────────
    @Test
    @DisplayName("Sc3b: Iste gljivice + VISOKO opterecenje → Th17 blokiran (UNRESOLVED)")
    void testTh17BlockedByHighLoad() {
        AntigenFact ag = new AntigenFact(
            AntigenType.FUNGUS, Load.HIGH, MhcClass.MHC_II); // HIGH blokira Th17
        CytokineEnvironment cy = new CytokineEnvironment(
            false, false, false, true, true, false);
        PatientHistory ph = new PatientHistory(ExposureStatus.NAIVE);

        ImmuneResponse r = classifier.classify(ag, cy, ph);

        // StrongPrimingSignal je asertovan → R2.3 ne okida → nema Th17 klasifikacije
        assertNotEquals(Phenotype.TH17_RESPONSE, r.getPhenotype(),
            "Visoko opterecenje mora blokirati Th17 putanju");
    }

    // ─────────────────────────────────────────────────────────────────────
    // Scenario 4 – CD8 citotoksicni odgovor
    // ─────────────────────────────────────────────────────────────────────
    @Test
    @DisplayName("Sc4: Virus + MHC I + IL-12 → CD8 citotoksicni")
    void testCd8Response() {
        AntigenFact ag = new AntigenFact(
            AntigenType.VIRUS, Load.HIGH, MhcClass.MHC_I);
        CytokineEnvironment cy = new CytokineEnvironment(
            true, false, false, false, false, false);
        PatientHistory ph = new PatientHistory(ExposureStatus.NAIVE);

        ImmuneResponse r = classifier.classify(ag, cy, ph);

        assertEquals(Phenotype.CD8_CYTOTOXIC_RESPONSE, r.getPhenotype());
        assertTrue(r.getExpectedEffectors().contains("perforin_granzyme_release"));
        assertTrue(r.getExpectedEffectors().contains("target_cell_killing"));
    }

    // ─────────────────────────────────────────────────────────────────────
    // Scenario 5 – Autoimuni alarm (sopstveni peptid + Th1 okruzenje)
    // ─────────────────────────────────────────────────────────────────────
    @Test
    @DisplayName("Sc5: Sopstveni peptid + IL-12 + IFN-g → Th1 + AUTOIMMUNE_RISK alarm")
    void testAutoimmuneAlarm() {
        AntigenFact ag = new AntigenFact(
            AntigenType.SELF_PEPTIDE, Load.MODERATE, MhcClass.MHC_II);
        CytokineEnvironment cy = new CytokineEnvironment(
            true, true, false, false, false, false);
        PatientHistory ph = new PatientHistory(ExposureStatus.NAIVE);

        ImmuneResponse r = classifier.classify(ag, cy, ph);

        assertEquals(Phenotype.TH1_RESPONSE, r.getPhenotype());
        assertTrue(
            r.getAlarms().stream().anyMatch(a -> a.contains("AUTOIMMUNE_RISK_HIGH")),
            "Mora postojati autoimuni alarm kada se Th1 okida na sopstveni peptid"
        );
    }

    // ─────────────────────────────────────────────────────────────────────
    // Scenario 6 – Memorijski recall + Th1 → konsolidovana memorija
    // ─────────────────────────────────────────────────────────────────────
    @Test
    @DisplayName("Sc6: Ista bakterija + MEMORY status → memorija konsolidovana")
    void testMemoryRecall() {
        AntigenFact ag = new AntigenFact(
            AntigenType.INTRACELLULAR_BACTERIA, Load.MODERATE, MhcClass.MHC_II);
        CytokineEnvironment cy = new CytokineEnvironment(
            true, true, false, false, false, false);
        PatientHistory ph = new PatientHistory(ExposureStatus.MEMORY);

        ImmuneResponse r = classifier.classify(ag, cy, ph);

        assertEquals(Phenotype.TH1_RESPONSE, r.getPhenotype());
        assertEquals("recall_consolidated", r.getMemoryStatus());
        assertTrue(r.getRecommendations().stream()
            .anyMatch(rec -> rec.contains("pojacivac")));
    }

    // ─────────────────────────────────────────────────────────────────────
    // Scenario 7 – FORWARD CHAINING
    // Intracelularna bakterija + HIGH opterecenje → 4-hop lanac:
    //   R1.2b(Cd4PathwayActive+IntracellularThreat) → R1.4(StrongPrimingSignal)
    //   → R1b.1(ThreatLevel.CRITICAL) → R2.1(Th1Differentiation)
    //   → R3.8(CRITICAL_INTRACELLULAR_THREAT alarm)
    // ─────────────────────────────────────────────────────────────────────
    @Test
    @DisplayName("Sc7: Intracelularna bakterija + HIGH load + IL-12 + IFN-g → ThreatLevel(CRITICAL) alarm")
    void testForwardChaining() {
        AntigenFact ag = new AntigenFact(
            AntigenType.INTRACELLULAR_BACTERIA, Load.HIGH, MhcClass.MHC_II);
        CytokineEnvironment cy = new CytokineEnvironment(
            true, true, false, false, false, false); // IL-12 + IFN-g → Th1
        PatientHistory ph = new PatientHistory(ExposureStatus.NAIVE);

        ImmuneResponse r = classifier.classify(ag, cy, ph);

        assertEquals(Phenotype.TH1_RESPONSE, r.getPhenotype(),
            "Th1 fenotip ocekivan sa Th1 citokinima");
        assertTrue(r.getAlarms().stream()
            .anyMatch(a -> a.contains("CRITICAL_INTRACELLULAR_THREAT")),
            "Forward chain Hop 4 mora da doda CRITICAL_INTRACELLULAR_THREAT alarm");
    }

    // ─────────────────────────────────────────────────────────────────────
    // Scenario 8 – ACCUMULATE: ko-infekcija (vise antigena u sesiji)
    // ─────────────────────────────────────────────────────────────────────
    @Test
    @DisplayName("Sc8: Dva antigena u sesiji → accumulate detektuje ko-infekciju")
    void testAccumulate() {
        AntigenFact ag1 = new AntigenFact(
            AntigenType.INTRACELLULAR_BACTERIA, Load.MODERATE, MhcClass.MHC_II);
        AntigenFact ag2 = new AntigenFact(
            AntigenType.EXTRACELLULAR_BACTERIA, Load.MODERATE, MhcClass.MHC_II);
        CytokineEnvironment cy = new CytokineEnvironment(
            true, true, false, false, false, false);
        PatientHistory ph = new PatientHistory(ExposureStatus.NAIVE);

        ImmuneResponse r = classifier.classify(new AntigenFact[]{ ag1, ag2 }, cy, ph);

        assertTrue(r.getAlarms().stream()
            .anyMatch(a -> a.contains("CO_INFECTION_DETECTED")),
            "Accumulate mora da detektuje ko-infekciju kada su >= 2 antigena u sesiji");
    }

    // ─────────────────────────────────────────────────────────────────────
    // Scenario 9 – CEP: burst detekcija putem klizajuceg vremenskog prozora
    // ─────────────────────────────────────────────────────────────────────
    @Test
    @DisplayName("Sc9: 2 HIGH antigena u 5 min (pseudo-sat) → CEP detektuje AntigenBurst")
    void testCepBurstDetection() throws Exception {
        KieSession session = classifier.newCepSession();
        PseudoClockScheduler clock = session.getSessionClock();

        ImmuneResponse response = new ImmuneResponse();
        CytokineEnvironment cy = new CytokineEnvironment(
            true, false, false, false, false, false);
        PatientHistory ph = new PatientHistory(ExposureStatus.NAIVE);

        try {
            session.insert(cy);
            session.insert(ph);
            session.insert(response);

            long t0 = clock.getCurrentTime();
            session.insert(new AntigenFact(AntigenType.VIRUS, Load.HIGH, MhcClass.MHC_I, t0));
            session.fireAllRules();

            // +5 minuta: oba dogadjaja unutar 10-minutnog prozora
            clock.advanceTime(5, TimeUnit.MINUTES);
            long t1 = clock.getCurrentTime();
            session.insert(new AntigenFact(AntigenType.VIRUS, Load.HIGH, MhcClass.MHC_I, t1));
            session.fireAllRules();

        } finally {
            session.dispose();
        }

        assertTrue(response.getAlarms().stream()
            .anyMatch(a -> a.contains("ACUTE_ANTIGEN_BURST")),
            "CEP sliding window mora da detektuje 2 HIGH antigena u 10 minuta");
    }

    // ─────────────────────────────────────────────────────────────────────
    // Scenario 10 – BACKWARD CHAINING: query verifikacija putanje
    // ─────────────────────────────────────────────────────────────────────
    @Test
    @DisplayName("Sc10: Th1 scenario → backward chaining query verifikuje putanju i kaskadu")
    void testBackwardChaining() {
        AntigenFact ag = new AntigenFact(
            AntigenType.INTRACELLULAR_BACTERIA, Load.MODERATE, MhcClass.MHC_II);
        CytokineEnvironment cy = new CytokineEnvironment(
            true, true, false, false, false, false); // IL-12 + IFN-g → Th1
        PatientHistory ph = new PatientHistory(ExposureStatus.NAIVE);

        ImmuneResponse r = classifier.classify(ag, cy, ph);

        assertEquals(Phenotype.TH1_RESPONSE, r.getPhenotype());

        // R_Q.1 poziva pathwayComplete("TH1") query unazad i dodaje preporuku
        assertTrue(r.getRecommendations().stream()
            .anyMatch(rec -> rec.equals("pathway_verified_by_query")),
            "Backward chaining query pathwayComplete(TH1) mora biti dokazan i preporuka dodata");

        // R_Q.2 poziva rekurzivni canReach("ANTIGEN_DETECT","IFNg_AMP") i dodaje preporuku
        assertTrue(r.getRecommendations().stream()
            .anyMatch(rec -> rec.equals("ifng_cascade_confirmed")),
            "Rekurzivni backward chaining canReach mora dokazati IFNg_AMP dostiznost");
    }
}
