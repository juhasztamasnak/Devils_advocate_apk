# Devils_advocate_apk – ellenőrzés

A gyökérből, Bash alatt, tiszta tesztpéldányban futtasd. Python 3.12 mellett JDK 17 szükséges. Az APK fordításához Android SDK 35 és Build Tools 35.0.0 kell. A CI csak ideiglenes tesztkulcsot használ.

```bash
set -e
python3 scripts/verify_release.py
mkdir -p build/check
javac -encoding UTF-8 -d build/check android/src/hu/ordogugyvedje/jatek/{Deck,Party,Narration,Debate}.java tests/*.java
java -cp build/check hu.ordogugyvedje.jatek.DeckTest
java -cp build/check hu.ordogugyvedje.jatek.PartyTest
java -ea -cp build/check hu.ordogugyvedje.jatek.DebateTest
```

## Kézi átvétel

Hat játékosnál sorsolj kétszer, majd fogadd el a második párost. Csak az elfogadott kör számítson. Ellenőrizd a tükrözött időzítőt, a titkos szavazást, a döntetlent és az egyetlen jóváírást.

Jegyezd fel a commitot, az eszközt, a várt és a tényleges eredményt. Sikertelen teszt után ne publikálj.

Az APK hangjainak ellenőrzéséhez add meg a DebateTest utolsó argumentumaként az APK fájlútvonalát. Próbáld ki a 2:2 és 3:3 felállást, a feladatok elrejtését és az egyéni bónuszpontokat is.
