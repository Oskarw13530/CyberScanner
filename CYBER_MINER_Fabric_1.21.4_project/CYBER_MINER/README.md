# CYBER MINER — Fabric 1.21.4

Pierwszy etap projektu: klientowy mod z GUI i zapisywaniem ustawień.

## Co działa w tej wersji
- Otwieranie GUI klawiszem R (domyślnie).
- Cztery kategorie: Dashboard, Generatory, Bezpieczeństwo, Ustawienia.
- Przełączniki generatorów i opcji bezpieczeństwa.
- Suwak progu HP: zielona i szara część jednego paska, biała kulka nachodząca na pasek, napis `/20 HP` po prawej.
- Włączanie/wyłączanie głównego systemu.
- Zmiana klawisza aktywacji.
- Zapisywanie ustawień w pliku konfiguracyjnym.

## Ważne
To jest etap GUI. Automatyczne wykrywanie generatorów, latanie Elytrą, kopanie, ucieczka i leczenie nie są jeszcze zaimplementowane.

## Budowanie
Wymagane: Java 21 i Gradle 8.11.1 lub zgodny z Fabric Loom 1.9.

W katalogu projektu uruchom:
```bash
gradle build
```
Gotowy mod będzie w:
`build/libs/cyber-miner-1.0.0.jar`

Plik JAR wrzuć do folderu `mods` razem z Fabric API dla Minecrafta 1.21.4.
