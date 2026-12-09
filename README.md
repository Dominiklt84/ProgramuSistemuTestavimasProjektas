# KinoFilmai

## Apie projektą

„KinoFilmai“ – filmų informacinė sistema, skirta filmų katalogui peržiūrėti ir tvarkyti. Naudotojas gali ieškoti filmų pagal pavadinimą ar ID, pridėti, redaguoti ir ištrinti filmus, taip pat peržiūrėti populiariausius dienos bei mėnesio filmus. Papildomai filmų informacijai naudojama OMDb API.

Sistemą sudaro React naudotojo sąsaja, Spring Boot REST API ir MySQL duomenų bazė.

## Komandos nariai ir atsakomybės

- **Dominik Alencinovič** – vienetų testai su JUnit 5 ir Mockito.
- **Modestas Blackus** – REST API patikra su Postman; kolekcija su 14 užklausų ir 25 patikrinimais.
- **Titas P. Saviščevas** – README.md ir QUALITY_STRATEGY.md dokumentacija, pristatymo skaidrės, GitHub Actions vykdymo ir JaCoCo ataskaitos rezultatų peržiūra.

## Naudotos technologijos

- **Backend:** Java 25, Spring Boot 4.0.6, Maven Wrapper.
- **Duomenų bazė:** MySQL 8.0, Liquibase.
- **Frontend:** React, Vite 8.0.14.
- **Testavimas:** JUnit 5, Mockito, Postman.
- **Padengimas ir automatizavimas:** JaCoCo 0.8.16, GitHub Actions.

## Reikalavimai prieš paleidžiant

- Java 25.
- MySQL 8.0 ir duomenų bazė `saityno_paslaugos_filmai`.
- Node.js 20.19 ar naujesnė 20.x versija arba 22.12 ar naujesnė versija, taip pat npm. Šios versijos atitinka projekte naudojamą Vite.
- Git, jei projektą klonuoji iš GitHub.

Prieš paleisdamas backend, įsitikink, kad MySQL veikia per `localhost:3306`, duomenų bazė `saityno_paslaugos_filmai` sukurta, o prisijungimo duomenys nustatyti faile `backend/src/main/resources/application.properties`. Duomenų bazės lenteles paleidimo metu sukuria Liquibase.

OMDb API raktą nustatyk savo vietinėje konfigūracijoje. Neskelbk slaptažodžių ar API raktų viešoje GitHub saugykloje.

## Paleidimas lokaliai

### Backend

Pirmiausia paleisk MySQL. Tada PowerShell terminale, projekto šakniniame aplanke, vykdyk:

```powershell
cd backend
.\mvnw.cmd spring-boot:run
```

Backend veikia adresu http://localhost:8099.

### Frontend

Atidaryk kitą terminalą projekto šakniniame aplanke ir vykdyk:

```powershell
cd frontend
npm ci
npm run dev
```

Vite terminale parodys frontend adresą. Pagal numatytus nustatymus jis yra http://localhost:5173.

## Testų paleidimas

PowerShell terminale iš projekto šakninio aplanko vykdyk:

```powershell
cd backend
.\mvnw.cmd clean verify
```

Ši komanda paleidžia Maven testus, sugeneruoja JaCoCo ataskaitą ir patikrina, ar eilučių padengimas siekia nustatytą 80 % ribą.

JaCoCo HTML ataskaita sukuriama faile:

```text
backend/target/site/jacoco/index.html
```

Postman kolekcija paleidžiama atskirai per Postman programą.

## Testų ir padengimo rezultatai

Pagrindinės šakos patikroje:

- Iš viso – **70 testų**: 69 vienetų testai ir 1 programos konteksto testas.
- Nepavykusių testų – **0**.
- Eilučių padengimas – **99,4 % (507 iš 510 eilučių)**.
- Minimali JaCoCo nustatyta riba – **80 %**.
- Postman kolekcijoje – **14 užklausų ir 25 patikrinimai**; ji vykdoma atskirai.

## GitHub Actions

Workflow konfigūracija yra faile `.github/workflows/ci.yml`. Ji paleidžia Maven patikrą po kodo `push` arba sukūrus `pull request`. CI aplinkoje paruošiama MySQL 8.0 duomenų bazė, paleidžiama `mvnw clean verify`, o JaCoCo ataskaita įkeliama kaip vykdymo artefaktas.

[Peržiūrėti GitHub Actions vykdymus](https://github.com/Dominiklt84/ProgramuSistemuTestavimasProjektas/actions).

## Testavimo strategija

Testų lygiai, svarbiausios projekto rizikos ir jų tikrinimo būdai aprašyti atskirame faile [QUALITY_STRATEGY.md](QUALITY_STRATEGY.md).

