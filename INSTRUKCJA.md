# Instrukcja uruchomienia — Warcaby (Iteracja 1)

Otwórz **3 terminale** w głównym katalogu projektu:

## 1. Serwer (Terminal 1)
Domyślny port to `58901`:
```bash
mvn compile exec:java -Pserver
```
Lub z wybranym portem:
```bash
mvn compile exec:java -Pserver -Dexec.args="58901"
```

## 2. Gracz 1 — Białe (Terminal 2)
```bash
mvn exec:java -Pclient
```
Lub z podaniem adresu i portu:
```bash
mvn exec:java -Pclient -Dexec.args="localhost 58901"
```

## 3. Gracz 2 — Czarne (Terminal 3)
```bash
mvn exec:java -Pclient
```

## Obsługa klienta konsolowego

- `A3-B4` (wielkość liter nie ma znaczenia) — wykonanie ruchu z pola `A3` na `B4`,
- `quit` — opuszczenie gry.
