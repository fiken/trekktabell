# Trekktabell

Tabelltrekk for alle år fra 2014, i én avhengighet: `no.topi.fiken.trekktabell:trekktabell`.

Hvert år bruker Skatteetatens trekkrutine for det året, uendret, i sin egen pakke. Fiken kaller bare det felles
API-et:

```java
long trekk = Trekktabell.beregnTabelltrekk(2027, "8150", Tabelltype.LONN, Periode.PERIODE_1_MAANED, 50_000);
Trekktabell.harTrekkrutine(2027);           // true
Trekktabell.tabellFinnes(2025, "7100", LONN); // false, 71xx ble 80xx–94xx i 2025
Trekktabell.tabeller(2024, PENSJON);        // pensjonstabeller finnes bare til og med 2024
```

- Ukjent år: `IllegalArgumentException`.
- Tabellen finnes ikke for året, eller for perioden (sjøtabeller 2014–2016): `TabellFinnesIkkeException`. Meldingen kan
  vises til brukeren.
- Antall dager, 18–24 dager-regelen og negative beløp håndteres av den som kaller.

## Kildene

| År | Pakke | Kilde |
|----|-------|-------|
| 2014–2016 | `no.skatteetaten…trekkrutine2014til2016` | Fikens portering av Skatteetatens Cobol-rutine (tag `trekkrutine-2014-2016-0`) |
| 2017 | `ske.fastsetting.skatt.trekktabell2017` | tag `v0-fiken.0` |
| 2018 | `ske.fastsetting.skatt.trekktabell2018` | Skatteetaten-commit `20d480d` (release `trekktabell-2018-0`) |
| 2019–2020 | `ske.fastsetting.skatt.trekkrutineÅÅÅÅ` | tag `trekkrutine-ÅÅÅÅ-N` |
| 2021–2027 | `no.skatteetaten.fastsetting.formueinntekt.forskudd.trekkrutineÅÅÅÅ` | tag `trekkrutine-ÅÅÅÅ-N`, 2027 fra Skatteetaten-commit `f61c496` |

Eneste endring i Skatteetatens kode: en ubrukt `javafx`-import i 2019 er fjernet, og likhetstestene for 2017–2019 heter
`…LikhetsTest` så surefire finner dem. Referansefilene ligger i `src/test/resources/<år>/`.

## Nytt år

Skatteetaten publiserer trekkrutinen for neste år i desember, på master i
[Skatteetaten/trekktabell](https://github.com/Skatteetaten/trekktabell). Den har samme pakke- og klassenavn som før,
bare med nytt årstall.

1. Kopier `src/main/java` og `src/test/java` fra Skatteetatens master inn her. Bare den nye pakken kommer til.
2. Legg til året i `Trekktabell` (`RUTINER` og `SISTE_AAR`).
3. Legg til fasit for året i `TrekktabellRegresjonTest`. Testen skriver den faktiske hashen når den feiler.
4. Når Skatteetaten har lagt året inn i trekktabell.formueinntekt.skatt.skatteetaten.no, hent fasit derfra inn i
   `src/test/resources/fasit/skatteetaten-api.csv` (`/api/trekktabell/beregn?tabell=&inntektstype=LONN&periode=&bruttoloenn=&iaar=`).
5. Release med fiken-release og oppdater versjonen i fiken-web.

Avsluttede år skal ikke endres. `TrekktabellRegresjonTest` feiler hvis ett eneste trekk endres for et år med fasit.

## Testene

- `TrekktabellRegresjonTest`: alle tabeller og perioder, grunnlag 0–300 000, hashet per år. Fasiten er laget fra de
  publiserte enkeltårs-jarene.
- `SkatteetatenFasitTest`: 1 624 trekk hentet fra Skatteetatens trekktabell-API 7.12.2026 (2018–2026).
- `TrekktabellTest`: API-et, og tall verifisert mot Skatteetaten for 2014–2017, 2025 og 2026.
- Skatteetatens egne tester per år, med likhetstester mot Skatteetatens referansetabeller for 2017–2023.

Da biblioteket ble laget, ble 186 millioner trekk (alle tabeller, alle perioder, grunnlag 0–400 000 og noen store)
sammenlignet med de publiserte enkeltårs-jarene, både direkte og gjennom `Trekktabell`. Alle var like.

## Release

`.fiken` har `release-style=lib`, så biblioteket releases med fiken-release og havner i flexus.
