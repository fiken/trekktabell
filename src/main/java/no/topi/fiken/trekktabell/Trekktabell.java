package no.topi.fiken.trekktabell;

import java.util.Arrays;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.TreeMap;
import java.util.function.BiPredicate;
import java.util.stream.Collectors;

/**
 * Tabelltrekk for alle år vi har trekkrutine for. Hvert år bruker Skatteetatens trekkrutine for det året, uendret, i
 * sin egen pakke. 2014–2016 er Fikens portering av Skatteetatens Cobol-rutine.
 */
public final class Trekktabell {

    public static final int FORSTE_AAR = 2014;
    public static final int SISTE_AAR = 2027;

    private static final String PREFIKS = "TABELL_";

    private static final Map<Integer, Aarsrutine> RUTINER = new TreeMap<>();

    static {
        for (int aar = 2014; aar <= 2016; aar++) {
            int beregningsaar = aar;
            RUTINER.put(
                aar,
                rutine(
                    no.skatteetaten.fastsetting.formueinntekt.forskudd.trekkrutine2014til2016.Tabellnummer.class,
                    no.skatteetaten.fastsetting.formueinntekt.forskudd.trekkrutine2014til2016.Periode.class,
                    (t, p, g) ->
                        no.skatteetaten.fastsetting.formueinntekt.forskudd.trekkrutine2014til2016.Trekkrutine.beregnTabelltrekk(
                            beregningsaar,
                            t,
                            p,
                            g
                        ),
                    no.skatteetaten.fastsetting.formueinntekt.forskudd.trekkrutine2014til2016.Tabellnummer::finnesFor
                )
            );
        }
        RUTINER.put(
            2017,
            rutine(
                ske.fastsetting.skatt.trekktabell2017.Tabellnummer.class,
                ske.fastsetting.skatt.trekktabell2017.Periode.class,
                ske.fastsetting.skatt.trekktabell2017.Trekkrutine::beregnTabelltrekk
            )
        );
        RUTINER.put(
            2018,
            rutine(
                ske.fastsetting.skatt.trekktabell2018.Tabellnummer.class,
                ske.fastsetting.skatt.trekktabell2018.Periode.class,
                ske.fastsetting.skatt.trekktabell2018.Trekkrutine::beregnTabelltrekk
            )
        );
        RUTINER.put(
            2019,
            rutine(
                ske.fastsetting.skatt.trekkrutine2019.Tabellnummer.class,
                ske.fastsetting.skatt.trekkrutine2019.Periode.class,
                ske.fastsetting.skatt.trekkrutine2019.Trekkrutine::beregnTabelltrekk
            )
        );
        RUTINER.put(
            2020,
            rutine(
                ske.fastsetting.skatt.trekkrutine2020.Tabellnummer.class,
                ske.fastsetting.skatt.trekkrutine2020.Periode.class,
                ske.fastsetting.skatt.trekkrutine2020.Trekkrutine::beregnTabelltrekk
            )
        );
        RUTINER.put(
            2021,
            rutine(
                no.skatteetaten.fastsetting.formueinntekt.forskudd.trekkrutine2021.Tabellnummer.class,
                no.skatteetaten.fastsetting.formueinntekt.forskudd.trekkrutine2021.Periode.class,
                no.skatteetaten.fastsetting.formueinntekt.forskudd.trekkrutine2021.Trekkrutine::beregnTabelltrekk
            )
        );
        RUTINER.put(
            2022,
            rutine(
                no.skatteetaten.fastsetting.formueinntekt.forskudd.trekkrutine2022.Tabellnummer.class,
                no.skatteetaten.fastsetting.formueinntekt.forskudd.trekkrutine2022.Periode.class,
                no.skatteetaten.fastsetting.formueinntekt.forskudd.trekkrutine2022.Trekkrutine::beregnTabelltrekk
            )
        );
        RUTINER.put(
            2023,
            rutine(
                no.skatteetaten.fastsetting.formueinntekt.forskudd.trekkrutine2023.Tabellnummer.class,
                no.skatteetaten.fastsetting.formueinntekt.forskudd.trekkrutine2023.Periode.class,
                no.skatteetaten.fastsetting.formueinntekt.forskudd.trekkrutine2023.Trekkrutine::beregnTabelltrekk
            )
        );
        RUTINER.put(
            2024,
            rutine(
                no.skatteetaten.fastsetting.formueinntekt.forskudd.trekkrutine2024.Tabellnummer.class,
                no.skatteetaten.fastsetting.formueinntekt.forskudd.trekkrutine2024.Periode.class,
                no.skatteetaten.fastsetting.formueinntekt.forskudd.trekkrutine2024.Trekkrutine::beregnTabelltrekk
            )
        );
        RUTINER.put(
            2025,
            rutine(
                no.skatteetaten.fastsetting.formueinntekt.forskudd.trekkrutine2025.Tabellnummer.class,
                no.skatteetaten.fastsetting.formueinntekt.forskudd.trekkrutine2025.Periode.class,
                no.skatteetaten.fastsetting.formueinntekt.forskudd.trekkrutine2025.Trekkrutine::beregnTabelltrekk
            )
        );
        RUTINER.put(
            2026,
            rutine(
                no.skatteetaten.fastsetting.formueinntekt.forskudd.trekkrutine2026.Tabellnummer.class,
                no.skatteetaten.fastsetting.formueinntekt.forskudd.trekkrutine2026.Periode.class,
                no.skatteetaten.fastsetting.formueinntekt.forskudd.trekkrutine2026.Trekkrutine::beregnTabelltrekk
            )
        );
        RUTINER.put(
            2027,
            rutine(
                no.skatteetaten.fastsetting.formueinntekt.forskudd.trekkrutine2027.Tabellnummer.class,
                no.skatteetaten.fastsetting.formueinntekt.forskudd.trekkrutine2027.Periode.class,
                no.skatteetaten.fastsetting.formueinntekt.forskudd.trekkrutine2027.Trekkrutine::beregnTabelltrekk
            )
        );
    }

    private Trekktabell() {}

    public static boolean harTrekkrutine(int aar) {
        return RUTINER.containsKey(aar);
    }

    /**
     * Tabellnumrene for året, sortert, uten {@code TABELL_}-prefiks og {@code P}-suffiks.
     */
    public static List<String> tabeller(int aar, Tabelltype tabelltype) {
        return rutineFor(aar)
            .tabellnavn()
            .stream()
            .filter(navn -> navn.endsWith("P") == (tabelltype == Tabelltype.PENSJON))
            .map(navn -> navn.substring(PREFIKS.length(), PREFIKS.length() + 4))
            .sorted()
            .toList();
    }

    /**
     * Ser bort fra perioden: i 2014–2016 finnes noen tabeller (sjø, pensjon) ikke for alle perioder, og da kaster
     * {@link #beregnTabelltrekk} selv om denne gir {@code true}.
     *
     * @throws IllegalArgumentException når vi ikke har trekkrutine for året
     */
    public static boolean tabellFinnes(int aar, String tabell, Tabelltype tabelltype) {
        return rutineFor(aar).tabellnavn().contains(enumNavn(tabell, tabelltype));
    }

    /**
     * Grunnlaget må være ikke-negativt: årsrutinene håndterer negativt grunnlag ulikt (2014–2016 kaster, 2027 gir 0).
     *
     * @throws IllegalArgumentException når vi ikke har trekkrutine for året
     * @throws TabellFinnesIkkeException når tabellen ikke finnes for året eller perioden
     */
    public static long beregnTabelltrekk(
        int aar,
        String tabell,
        Tabelltype tabelltype,
        Periode periode,
        long trekkgrunnlag
    ) {
        Aarsrutine rutine = rutineFor(aar);
        String navn = enumNavn(tabell, tabelltype);
        if (!rutine.tabellnavn().contains(navn)) {
            throw new TabellFinnesIkkeException("Tabellnummer " + tabell + " er ikke tilgjengelig i " + aar);
        }
        if (!rutine.finnesFor(navn, periode)) {
            throw new TabellFinnesIkkeException(
                "Tabellnummer " + tabell + " er ikke tilgjengelig for perioden i " + aar
            );
        }
        return rutine.beregn(navn, periode, trekkgrunnlag);
    }

    private static Aarsrutine rutineFor(int aar) {
        Aarsrutine rutine = RUTINER.get(aar);
        if (rutine == null) {
            throw new IllegalArgumentException("Har ikke trekkrutine for " + aar);
        }
        return rutine;
    }

    private static String enumNavn(String tabell, Tabelltype tabelltype) {
        return PREFIKS + tabell + (tabelltype == Tabelltype.PENSJON ? "P" : "");
    }

    @FunctionalInterface
    private interface Beregning<T extends Enum<T>, P extends Enum<P>> {
        long beregn(T tabell, P periode, long trekkgrunnlag);
    }

    private record Aarsrutine(Set<String> tabellnavn, Beregner beregner, BiPredicate<String, Periode> finnes) {
        long beregn(String navn, Periode periode, long trekkgrunnlag) {
            return beregner.beregn(navn, periode, trekkgrunnlag);
        }

        boolean finnesFor(String navn, Periode periode) {
            return finnes.test(navn, periode);
        }
    }

    @FunctionalInterface
    private interface Beregner {
        long beregn(String navn, Periode periode, long trekkgrunnlag);
    }

    private static <T extends Enum<T>, P extends Enum<P>> Aarsrutine rutine(
        Class<T> tabeller,
        Class<P> perioder,
        Beregning<T, P> beregning
    ) {
        return rutine(tabeller, perioder, beregning, (t, p) -> true);
    }

    private static <T extends Enum<T>, P extends Enum<P>> Aarsrutine rutine(
        Class<T> tabeller,
        Class<P> perioder,
        Beregning<T, P> beregning,
        BiPredicate<T, P> finnesFor
    ) {
        Set<String> navn = Arrays.stream(tabeller.getEnumConstants())
            .map(Enum::name)
            .collect(Collectors.toUnmodifiableSet());
        return new Aarsrutine(
            navn,
            (n, p, g) -> beregning.beregn(Enum.valueOf(tabeller, n), Enum.valueOf(perioder, p.name()), g),
            (n, p) -> finnesFor.test(Enum.valueOf(tabeller, n), Enum.valueOf(perioder, p.name()))
        );
    }
}
