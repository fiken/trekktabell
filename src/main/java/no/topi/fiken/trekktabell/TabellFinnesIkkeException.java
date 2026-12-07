package no.topi.fiken.trekktabell;

/**
 * Tabellen finnes ikke for året, eller (2014–2016) ikke for perioden. Meldingen kan vises til brukeren.
 */
public class TabellFinnesIkkeException extends IllegalArgumentException {

    public TabellFinnesIkkeException(String melding) {
        super(melding);
    }
}
