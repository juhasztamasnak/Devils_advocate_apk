# Ördög ügyvédje - Sprint 2

Helyi, magyar nyelvű Android-játék egy közös telefonra. A Főbíró megadja a két vitázó nevét, a vita hosszát és a témakategóriát. A játék kisorsol egy állítást, és kiosztja a PRO és KONTRA szerepeket.

A PRO kezd, aztán felváltva beszélnek. Rövid vitában fejenként kétszer, hosszúban fejenként háromszor kerülnek sorra. A Főbíró minden megszólalás elején külön indítja a 30 másodpercet. Lejáratkor hangjelzés szól a telefon médiahangerején.

Vita közben a telefont a játékosok közé lehet tenni. A PRO és a KONTRA a saját oldaláról olvassa ugyanazt az állítást. A középső sávban két nagy számláló mutatja ugyanazt az időt, az egyik 0°-ban, a másik 180°-ban áll. A **Szó átadása** gomb futó időnél mindkét oldalról lezárja a megszólalást, a következő időt külön kell elindítani. Az utolsó megszólalásnál a gomb felirata **Vita lezárása**.

A 20 állításból 12 a Vegyes pakliban van, négy témakategóriában. Az Erős kategóriában további nyolc állítás szerepel.

A Főbíró a vita előtt megadja a szavazó bírók számát. A vita után a bírók egyesével megkapják a telefont, és a PRO vagy a KONTRA játékosra szavaznak. Az összesítés az utolsó szavazat után jelenik meg. A legtöbb szavazatot kapó vitázó 1 pontot kap. Döntetlennél a Főbíró választja ki, hogy ki kapja a pontot.

## APK készítése Windowson

A buildhez Android SDK Platform 35, Android SDK Build-Tools 35.0.0 és JDK kell. Az Android Studio saját JDK-ja is használható. A script a helyi eszközökkel, hálózat nélkül készít tesztaláírással ellátott APK-t.

```powershell
.\build-android.ps1 -Sdk 'C:\Android\Sdk' -Java 'C:\Program Files\Android\Android Studio\jbr'
```

A paraméterek elhagyhatók, ha az SDK és a JDK az alapértelmezett helyen található, vagy az ANDROID_HOME és JAVA_HOME változók meg vannak adva. Az APK a dist mappába kerül, és Android 8.0 vagy újabb rendszeren telepíthető. A későbbi tesztverziók frissítéséhez ugyanazt a helyi tesztaláíró kulcsot kell használni.

