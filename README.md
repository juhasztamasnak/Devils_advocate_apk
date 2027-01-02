# Ördög ügyvédje – 0.6.0

Az ismétlésvédelem alapból aktív. A megjelent lapokat a telefon helyben tárolja, új játék vagy újraindítás után is. A Vegyes és a külön kategóriák közös listát használnak. A kiválasztott pakli kifogyáskor újraindul. A Kártyaelőzmények alatt egyenként törölhetők a kategóriák. Kikapcsolt védelemnél a lista változatlan.

[Terv](ROADMAP.md) · [Változások](CHANGELOG.md) · [Felépítés](docs/architecture.md) · [Tesztek](docs/testing.md) · [Kiadás](docs/release.md)

Helyi, magyar nyelvű Android társasjáték egy közös telefonra.

## Színpadi játékmódok

A kezdőlapon válasszatok 1:1, 2:2 vagy 3:3 felállást. A titkos küldetések bármelyik módban bekapcsolhatók.

- Csapatvitában legalább 4 vagy 6 játékos kell. A kimaradók szavaznak, ha mindenki vitázik, külső bíró kell. A csapatoknak közösen 60 másodpercük van felkészülni, amit átugorhatnak.
- A két oldal felváltva beszél, csapaton belül a kiírt sorrendben. Rövid vitában minden csapattag egyszer, hosszúban kétszer kap 30 másodpercet. A győztes csapat minden tagja 1 pontot kap.
- Küldetéseknél a telefont egyenként adjátok át a megnevezett vitázónak. Mindenki csak a saját feladatát nézze meg, majd rejtse el. A szavazás után tippeljetek, majd fedjétek fel a feladatokat. A zsűri az észrevétlen teljesítésért egyéni bónuszpontot adhat a vesztes oldalon is.

## Páros vita és alapbeállítások

- A játék elején 2–20 különböző játékosnevet kell megadni, soronként egyet, majd a vita hosszát és kategóriáját.
- A sorsolás véletlenszerű, de előnyben részesíti a kevesebbszer szereplő és régebben nem vitázó játékosokat. A létszám felének felfelé kerekített számú kihagyott vita után elsőbbséget ad a legrégebben kimaradóknak. Nincs merev körforgás; egymást követő szereplés is lehet.
- A PRO/KONTRA szerepek újrasorsolhatók a vita tényleges indítása előtt. Az ekkor elfogadott páros számít bele az előzményekbe. A többi játékos a zsűri; két résztvevőnél külső bíró szükséges.
- A PRO kezd. Rövid vitában fejenként kétszer, hosszúban háromszor kerülnek sorra; minden megszólalás külön indítható és 30 másodperces. A két tükörszámláló együtt működik.
- A 330 állítás 11 kategóriában érhető el. A Vegyes pakli nem tartalmazza az Erős kategóriát.
- A zsűritagok egyesével szavaznak. A győztes 1 pontot kap, döntetlennél a Főbíró dönt. A ranglista a teljes játék alatt megmarad. Új játék indításakor csak a pontok és a szereposztások nullázódnak.

## Narráció (Sprint 4.2)

Az APK a kártyaszöveg SHA-256 lenyomata alapján keresi az MP3-at az android/assets/narration mappában. A felolvasás gomb a szerepkiosztásnál és a tükrözött vitaképernyőn is elérhető. Az automatikus felolvasás opcionális; az időmérő indítása leállítja a narrációt. Hangfájl hiányában az alkalmazás jelzi a hiányt, a játék tovább használható.

Egyetlen új hangminta tesztelésére a Hangteszt.cmd használható. Windows alatt teljes generáláshoz indítsd a projekt gyökerében a **Hanggeneralas.cmd** fájlt. Ez rejtve kéri az API-kulcsot, lehetőséget ad három alapértelmezett hang összehasonlítására vagy saját (lehetőleg magyar anyanyelvű) ElevenLabs Voice ID megadására. A magyar nyelvet támogató Flash v2.5 modell használatával a kiválasztott hangból három minta készül. A teljes generálás csak az IGEN jóváhagyás után indul. Megszakításkor az 5. menüponttal folytatható. A kész 330 MP3 után a program az eredeti aláírókulccsal automatikusan új APK-t épít.

Helyi PowerShell-parancsok a hangok előkészítéséhez (nem kell kulcsot GitHubra vagy az APK-ba tenni):

```powershell
.\tools\generate-narration.ps1 -Plan
.\tools\generate-narration.ps1 -VoiceId 'VOICE_ID' -Sample
.\tools\generate-narration.ps1 -VoiceId 'VOICE_ID'
```

A generátor az ELEVENLABS_API_KEY környezeti változót használja, vagy biztonságos helyi bevitelt kér. A -Sample három hangmintát tesz a dist/narrator-samples mappába. A teljes generálás csak a hiányzó fájlokat készíti el, azonos hang- és modellbeállítások esetén. A Sprint 4 mind a 330 állításának hanganyaga elkészült az M336tBVZHWWiWb4R54ui hanggal. Az APK az összes MP3-at tartalmazza; a futtatásához nem kell API-kulcs vagy internetkapcsolat. Új vagy módosított állítások hanggenerálása után újra kell buildelni az APK-t.

## APK készítése Windowson

A buildhez Android SDK Platform 35, Android SDK Build-Tools 35.0.0 és JDK kell. Az Android Studio saját JDK-ja is használható. A script a helyi eszközökkel, hálózat nélkül készít tesztaláírással ellátott APK-t.

```powershell
.\build-android.ps1 -Sdk 'C:\Android\Sdk' -Java 'C:\Program Files\Android\Android Studio\jbr'
```

A paraméterek elhagyhatók, ha az SDK és a JDK az alapértelmezett helyen található, vagy az ANDROID_HOME és JAVA_HOME változók meg vannak adva. Az APK a dist mappába kerül, és Android 8.0 vagy újabb rendszeren telepíthető. A későbbi tesztverziók frissítéséhez ugyanazt a helyi tesztaláíró kulcsot kell használni.

