package no.topi.fiken.trekktabell;

import static no.topi.fiken.trekktabell.Periode.PERIODE_14_DAGER;
import static no.topi.fiken.trekktabell.Periode.PERIODE_1_DAG;
import static no.topi.fiken.trekktabell.Periode.PERIODE_1_MAANED;
import static no.topi.fiken.trekktabell.Periode.PERIODE_1_UKE;
import static no.topi.fiken.trekktabell.Tabelltype.LONN;
import static no.topi.fiken.trekktabell.Tabelltype.PENSJON;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.List;
import org.junit.jupiter.api.Test;

class TrekktabellTest {

    @Test
    void verifisertMotSkatteetatenTrekk2014til2017() {
        // Verifisert med https://skort.skatteetaten.no/skd/trekk/trekk
        assertEquals(24, Trekktabell.beregnTabelltrekk(2014, "7100", LONN, PERIODE_1_MAANED, 3300));
        assertEquals(10_554, Trekktabell.beregnTabelltrekk(2014, "7100", LONN, PERIODE_1_MAANED, 33_734));
        assertEquals(289, Trekktabell.beregnTabelltrekk(2014, "7114", LONN, PERIODE_1_DAG, 1337));
        assertEquals(27_542, Trekktabell.beregnTabelltrekk(2014, "7209", PENSJON, PERIODE_1_MAANED, 79_700));
        assertEquals(17_504, Trekktabell.beregnTabelltrekk(2014, "0201", LONN, PERIODE_1_UKE, 43_210));

        assertEquals(15, Trekktabell.beregnTabelltrekk(2015, "7100", LONN, PERIODE_1_MAANED, 4100));
        assertEquals(50_653, Trekktabell.beregnTabelltrekk(2015, "0101", LONN, PERIODE_1_MAANED, 133_337));
        assertEquals(31_166, Trekktabell.beregnTabelltrekk(2015, "7209", PENSJON, PERIODE_1_MAANED, 88_000));

        assertEquals(35_647, Trekktabell.beregnTabelltrekk(2016, "6600", LONN, PERIODE_1_MAANED, 133_337));
        assertEquals(2_872, Trekktabell.beregnTabelltrekk(2016, "7116", LONN, PERIODE_1_DAG, 6543));

        assertEquals(42_470, Trekktabell.beregnTabelltrekk(2017, "7100", LONN, PERIODE_1_MAANED, 100_000));
        assertEquals(30_194, Trekktabell.beregnTabelltrekk(2017, "7209", PENSJON, PERIODE_1_MAANED, 88_000));
        assertEquals(17_253, Trekktabell.beregnTabelltrekk(2017, "0201", LONN, PERIODE_1_UKE, 43_210));
    }

    @Test
    void verifisertMotSkatteetatenTrekk2025og2026() {
        // Verifisert med https://tabellkort.app.skatteetaten.no/ og https://trekktabell.formueinntekt.skatt.skatteetaten.no/
        assertEquals(34_063, Trekktabell.beregnTabelltrekk(2025, "7150", LONN, PERIODE_1_MAANED, 100_000));
        assertEquals(2_463, Trekktabell.beregnTabelltrekk(2025, "7170", LONN, PERIODE_1_DAG, 6543));
        assertEquals(20_714, Trekktabell.beregnTabelltrekk(2025, "9180", LONN, PERIODE_1_UKE, 43_210));

        assertEquals(33_456, Trekktabell.beregnTabelltrekk(2026, "7150", LONN, PERIODE_1_MAANED, 100_000));
        assertEquals(2_153, Trekktabell.beregnTabelltrekk(2026, "7300", LONN, PERIODE_1_DAG, 5000));
        assertEquals(177_744, Trekktabell.beregnTabelltrekk(2026, "9320", LONN, PERIODE_1_MAANED, 342_231));
    }

    @Test
    void trekk2027FraTrekkrutinen() {
        // Ikke publisert hos Skatteetaten ennå (7.12.2026). Tallene er fra trekkrutine 2027.
        assertEquals(32_815, Trekktabell.beregnTabelltrekk(2027, "7150", LONN, PERIODE_1_MAANED, 100_000));
        assertEquals(5_716, Trekktabell.beregnTabelltrekk(2027, "8150", LONN, PERIODE_14_DAGER, 25_000));
        assertEquals(177_326, Trekktabell.beregnTabelltrekk(2027, "9320", LONN, PERIODE_1_MAANED, 342_231));
    }

    @Test
    void aarUtenTrekkrutine() {
        assertFalse(Trekktabell.harTrekkrutine(2013));
        assertThrows(IllegalArgumentException.class, () ->
            Trekktabell.beregnTabelltrekk(2013, "7100", LONN, PERIODE_1_MAANED, 10_000)
        );
        IllegalArgumentException e = assertThrows(IllegalArgumentException.class, () ->
            Trekktabell.tabellFinnes(Trekktabell.SISTE_AAR + 1, "8000", LONN)
        );
        assertFalse(e instanceof TabellFinnesIkkeException);
    }

    @Test
    void tabellSomIkkeFinnesForAaret() {
        assertTrue(Trekktabell.tabellFinnes(2024, "7100", LONN));
        assertFalse(Trekktabell.tabellFinnes(2025, "7100", LONN));
        TabellFinnesIkkeException e = assertThrows(TabellFinnesIkkeException.class, () ->
            Trekktabell.beregnTabelltrekk(2025, "7100", LONN, PERIODE_1_MAANED, 10_000)
        );
        assertEquals("Tabellnummer 7100 er ikke tilgjengelig i 2025", e.getMessage());
    }

    @Test
    void pensjonstabellerFinnesBareTil2024() {
        assertTrue(Trekktabell.tabellFinnes(2024, "7100", PENSJON));
        assertEquals(List.of(), Trekktabell.tabeller(2025, PENSJON));
        assertFalse(Trekktabell.tabellFinnes(2025, "8000", PENSJON));
    }

    @Test
    void sjotabeller2014til2016FinnesBareForNoenPerioder() {
        TabellFinnesIkkeException e = assertThrows(TabellFinnesIkkeException.class, () ->
            Trekktabell.beregnTabelltrekk(2015, "0100", LONN, PERIODE_1_DAG, 1000)
        );
        assertEquals("Tabellnummer 0100 er ikke tilgjengelig for perioden i 2015", e.getMessage());
    }

    @Test
    void tabeller() {
        List<String> tabeller2014 = Trekktabell.tabeller(2014, LONN);
        assertEquals(tabeller2014.stream().sorted().toList(), tabeller2014);
        assertTrue(tabeller2014.containsAll(List.of("7100", "7133", "6800", "0201")));
        assertEquals(Trekktabell.tabeller(2014, LONN), Trekktabell.tabeller(2016, LONN));

        List<String> tabeller2027 = Trekktabell.tabeller(2027, LONN);
        assertEquals(96, tabeller2027.size());
        assertTrue(tabeller2027.containsAll(List.of("8000", "8400", "9010", "9400", "7150", "0101")));
    }
}
