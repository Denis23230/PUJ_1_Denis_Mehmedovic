# PawPal Kartoteka

Desktop aplikacija razvijena u Javi (Java Swing) povezana s lokalnom MongoDB bazom podataka (`pawpal_kartoteka`), namijenjena za vođenje evidencije pasa u azilu.

## Ključne funkcionalnosti
* **Unos novog kartona:** Dodavanje psa s imenom, dobi, pasminom, statusom i veličinom uz validaciju unosa.
* **Pregled i ažuriranje:** Prikaz svih pasa u tabeli (`JTable`) i izmjena postojećih podataka odabirom reda.
* **Udomljavanje psa:** Brza promjena statusa odabranog psa u *"Udomljen"* jednim klikom.
* **Brisanje kartona:** Uklanjanje zapisa iz baze uz dijalog potvrde.
* **Izvoz izvještaja:** Generisanje statističkog pregleda broja pasa po statusu i veličini u `izvjestaj.csv` datoteku.

## Tehnologije
* Java (Swing GUI)
