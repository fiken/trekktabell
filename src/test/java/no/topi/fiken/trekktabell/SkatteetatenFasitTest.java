package no.topi.fiken.trekktabell;

import static org.junit.jupiter.api.Assertions.assertEquals;

import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvFileSource;

/**
 * Fasit hentet 7.12.2026 fra Skatteetatens trekktabell-API
 * (https://trekktabell.formueinntekt.skatt.skatteetaten.no/api/trekktabell/beregn), 2018–2026, alle perioder.
 */
class SkatteetatenFasitTest {

    @ParameterizedTest(name = "{0} {1} {2} {3} {4}")
    @CsvFileSource(resources = "/fasit/skatteetaten-api.csv", numLinesToSkip = 1, delimiter = ';')
    void sammeTrekkSomSkatteetaten(int aar, String tabell, Tabelltype type, Periode periode, long grunnlag, long trekk) {
        assertEquals(trekk, Trekktabell.beregnTabelltrekk(aar, tabell, type, periode, grunnlag));
    }
}
