# KinoFilmai – testavimo strategija

## 1. Testavimo tikslas ir apimtis

Testavimo tikslas – patikrinti, ar pagrindinės „KinoFilmai“ serverio funkcijos veikia teisingai, ar REST API grąžina laukiamus atsakymus ir ar pakeitimai nesugadina jau veikiančių funkcijų.

Daugiausia dėmesio skiriame Spring Boot serverio logikai ir REST API. Vienetų testuose repozitorijos ir OMDb atsakymai imituojami, kad serverio logiką būtų galima tikrinti atskirai nuo išorinių priklausomybių. API užklausos papildomai tikrinamos Postman kolekcija.

Į šio projekto testavimo apimtį neįtraukti React naudotojo sąsajos UI/E2E, apkrovos ir saugumo testai. Aplikacijos konteksto testas patikrina, ar programa pasileidžia, tačiau nepatikrina filmų įrašymo ir nuskaitymo MySQL duomenų bazėje.

## 2. Rizika paremtas testavimas

| Kritinė sritis | Rizika ir poveikis | Kaip tikrinama |
|---|---|---|
| Filmų REST API ir serverio logika | Klaida gali sutrukdyti gauti, ieškoti, pridėti, atnaujinti ar ištrinti filmą arba grąžinti netinkamą HTTP būseną. | Pagrindinės logikos vienetų testai su JUnit 5 ir Mockito. Postman kolekcija papildomai tikrina REST API užklausas, būsenas ir atsakymų duomenis. Tikrinami sėkmingi, nerasto filmo, tuščios paieškos ir dalinio atnaujinimo atvejai. |
| OMDb išorinės API atsakymai | Pasikeitęs ar netikėtas atsakymas gali būti neteisingai apdorotas ir pateikti klaidingą filmo informaciją. | Vienetų testuose imituojami OMDb atsakymai. Atskirai tikrinamas atsakymo DTO, duomenų sudarymo ir apdorojimo kodas. Tikras išorinės paslaugos veikimas šiais testais netikrinamas. |
| MySQL konfigūracija ir duomenų bazės schema | Netinkama konfigūracija ar schemos pakeitimas gali neleisti programai pasileisti arba tinkamai dirbti su duomenimis. | `KinoFilmaiApplicationTests` su `@SpringBootTest` tikrina programos konteksto pasileidimą. GitHub Actions aplinkoje paruošiama MySQL 8.0 duomenų bazė. Atskirų filmų įrašymo, nuskaitymo, atnaujinimo ir trynimo integracinių testų nėra. |

## 3. Testų piramidė

### Vienetų testai – pagrindas

Projektas turi **69 vienetų testus**, parašytus su JUnit 5 ir Mockito. Jais atskirai tikrinami valdikliai, paslaugos, modeliai ir OMDb duomenų apdorojimo dalys. Priklausomybės, pavyzdžiui, repozitorijos ar išorinės paslaugos atsakymai, prireikus imituojami su Mockito.

### Programos konteksto testas

Yra **1 programos konteksto testas**. Jis patikrina, ar Spring Boot aplikacijos kontekstas pasileidžia. Šis testas nėra MySQL duomenų išsaugojimo ir nuskaitymo integracinis testas.

### REST API testai

Postman kolekcijoje yra **14 užklausų ir 25 patikrinimai**. Jais tikrinami REST API galiniai taškai, HTTP atsakymų būsenos ir atsakymų duomenys. Kolekcija vykdoma atskirai per Postman, ji nėra paleidžiama pateiktame GitHub Actions workflow.

### UI, E2E ir apkrovos testai

React naudotojo sąsajos UI/E2E, apkrovos ir saugumo testai šiame projekte neatliekami.

## 4. Testavimo atvejai

Testuose tikrinami:

- sėkmingi atvejai, kai filmas randamas arba veiksmas atliekamas;
- neigiami atvejai, kai filmo nėra arba paieška nieko neranda;
- ribiniai atvejai, pavyzdžiui, tušti paieškos rezultatai ir dalinis filmo atnaujinimas;
- OMDb atsakymų apdorojimas naudojant imituotus atsakymus.

## 5. Kokybės kriterijai

Projektas atliekamas trijų studentų grupėje, todėl pagal užduoties reikalavimą taikomas vienas iš kriterijų: bent **80 % kodo eilučių padengimas** arba bent **50 prasmingų vienetų testų**.

Projekte nustatyta JaCoCo taisyklė reikalauja mažiausiai **80 % eilučių padengimo**. Paskutinėje pateiktoje ataskaitoje nurodyta **99,4 % (507 iš 510 eilučių)**. Pagrindinės šakos patikroje buvo **70 Maven testų, 0 nesėkmingų**: 69 vienetų testai ir 1 programos konteksto testas.

Kokybės patikros kriterijai:

- visi Maven testai turi praeiti;
- JaCoCo eilučių padengimas turi siekti bent 80 %;
- pagrindinė logika turi turėti sėkmingų, neigiamų ir ribinių atvejų patikras;
- Postman užklausos turi grąžinti numatytas būsenas ir duomenis.

## 6. Automatizuotas testų vykdymas

GitHub Actions workflow yra faile `.github/workflows/ci.yml`. Jis vykdomas po `push` ir `pull request`. CI aplinkoje paleidžiama MySQL 8.0 paslauga ir vykdoma:

```bash
./mvnw -B clean verify
```

Ši komanda paleidžia Maven testus, sukuria JaCoCo ataskaitą ir patikrina nustatytą padengimo ribą. JaCoCo ataskaita įkeliama kaip GitHub Actions vykdymo artefaktas.

Postman kolekcija paleidžiama atskirai, ne per šį workflow.

## 7. Testų paleidimas lokaliai

PowerShell terminale, projekto šakniniame aplanke:

```powershell
cd backend
.\mvnw.cmd clean verify
```

JaCoCo ataskaita sukuriama:

```text
backend/target/site/jacoco/index.html
```

Prieš paleidžiant testus turi veikti MySQL ir būti nustatyti prisijungimo duomenys faile `backend/src/main/resources/application.properties`.

