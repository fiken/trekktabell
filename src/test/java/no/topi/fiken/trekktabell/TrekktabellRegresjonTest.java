package no.topi.fiken.trekktabell;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.util.ArrayList;
import java.util.HexFormat;
import java.util.List;
import java.util.Map;
import java.util.stream.LongStream;
import java.util.stream.Stream;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.MethodSource;

/**
 * Alle tabeller, alle perioder og grunnlag 0–300 000 (steg 997) pluss 1 000 000 per år, hashet. Fasiten er laget fra
 * de publiserte enkeltårs-jarene (trekkrutine-2014-2016:0, trekktabell:v0-fiken.0 (2017), trekktabell-2018:0,
 * trekkrutine-2019:0 … trekkrutine-2026:1) og trekkrutine-2027 fra Skatteetaten-commit f61c496, med samme strøm som
 * under. Endres en trekkrutine for et avsluttet år, feiler testen.
 */
class TrekktabellRegresjonTest {

    private static final Map<Integer, String> FASIT = Map.ofEntries(
        Map.entry(2014, "b7f9108d43c55cd06fec4791072c321e5ec9ddb8c3d73f6a18869b0391128a53"),
        Map.entry(2015, "181cd126d5aa377627d3c70d485b2200d31e84d80d419f41b6621d7e07c836de"),
        Map.entry(2016, "48b9c6ee2fd9eac378a4d42566aae84ecda14dc0a5b74b663590bb614f4d28d7"),
        Map.entry(2017, "b6d18dc920229866005f57f6bf63c3fc3b283bcfdd7111e4d1f2f301774f1a5a"),
        Map.entry(2018, "3334e4f02a8621ad1e2c2138dfe38bdcbbfedabf2dad4a46cea1009e77b0519b"),
        Map.entry(2019, "dcfa68f8e54ebb811a7e2d3aa3f70ea6108ebf729df47a42e106145d3b96cb9a"),
        Map.entry(2020, "69744fded0ffb1e0c1976c3a43042ed57990cb66f9a120b79fbcc58eddea121e"),
        Map.entry(2021, "8ba27fcfb5bfda642225b6935ec1a595932e44af3b5a539e18fd6297342debdc"),
        Map.entry(2022, "75fe72fd0bfcf9e2f822a5ffe619b2b8733067f50073a78684f56a08877bd35b"),
        Map.entry(2023, "7bb6736612f5d1561912b361bb5ade2c6ffa41c28195fd3908fbd335c030b33a"),
        Map.entry(2024, "81c636dde84e2491d4a262dc3c64ed4f4b629e13fc5c22cca20bb459460dc2e5"),
        Map.entry(2025, "89adeff93409758a4504699acb55b1bf11848031e3c40df64d81becd766fac05"),
        Map.entry(2026, "a7219ea29b6096a9ebf0acae2e30ebdfe6f618b730354c3333bc8a171e87bc4b"),
        Map.entry(2027, "d0dd3a87283f3f2285df86fbd323c44febda1ae88825103933f33214d58758c7")
    );

    private static final long[] GRUNNLAG = LongStream.concat(
        LongStream.iterate(0, g -> g <= 300_000, g -> g + 997),
        LongStream.of(1_000_000)
    ).toArray();

    static Stream<Integer> aar() {
        return FASIT.keySet().stream().sorted();
    }

    @ParameterizedTest
    @MethodSource("aar")
    void sammeTrekkSomDePublisertejarene(int aar) throws Exception {
        List<String> navn = new ArrayList<>();
        Trekktabell.tabeller(aar, Tabelltype.LONN).forEach(t -> navn.add("TABELL_" + t));
        Trekktabell.tabeller(aar, Tabelltype.PENSJON).forEach(t -> navn.add("TABELL_" + t + "P"));
        navn.sort(null);

        MessageDigest md = MessageDigest.getInstance("SHA-256");
        for (String n : navn) {
            String tabell = n.substring(7, 11);
            Tabelltype type = n.endsWith("P") ? Tabelltype.PENSJON : Tabelltype.LONN;
            for (Periode periode : Periode.values()) {
                for (long g : GRUNNLAG) {
                    String verdi;
                    try {
                        verdi = String.valueOf(Trekktabell.beregnTabelltrekk(aar, tabell, type, periode, g));
                    } catch (TabellFinnesIkkeException e) {
                        verdi = "-";
                    } catch (RuntimeException e) {
                        verdi = "E";
                    }
                    md.update((n + ";" + periode.name() + ";" + g + ";" + verdi + "\n").getBytes(StandardCharsets.UTF_8));
                }
            }
        }
        assertEquals(FASIT.get(aar), HexFormat.of().formatHex(md.digest()));
    }

    @Test
    void alleAarMedTrekkrutineHarFasit() {
        for (int aar = Trekktabell.FORSTE_AAR; aar <= Trekktabell.SISTE_AAR; aar++) {
            assertTrue(FASIT.containsKey(aar), "Mangler fasit for " + aar);
        }
        assertFalse(Trekktabell.harTrekkrutine(Trekktabell.FORSTE_AAR - 1));
        assertFalse(Trekktabell.harTrekkrutine(Trekktabell.SISTE_AAR + 1));
    }
}
