# Devils_advocate_apk – kiadás

A perjeles utasításokat a fejlesztői asszisztens értelmezi. Nincs automatikus publikálás.

1. /accepted után csak a kipróbált ágat olvaszd be zöld [tesztekkel](testing.md). A helyi main ágat csak tiszta munkafában, gyors előreléptetéssel szinkronizáld.
2. /release esetén válaszd ki a következő javító, funkció- vagy főverziót. A /release vX.Y.Z konkrét verziót kér. Ellenőrizd, hogy a címke még szabad.
3. Ellenőrizd a kiadásra szánt main commitot és a teszteket. A README szerinti natív fordítást használd. Ellenőrizd a manifest verzióját és az aláírót az `apksigner verify --verbose --print-certs` paranccsal a korábbi kiadáshoz képest. A CI tesztcsomagját ne terjeszd.
4. Ellenőrizd a 330 állítás hangját és a telepíthetőséget külön tesztkészüléken.
5. Készíts magyar kiadási jegyzetet az előző címke óta elfogadott változásokból. A címkét és a GitHub Release csomagot csak külön kiadási kérésre publikáld, majd töltsd vissza és ellenőrizd.
6. Hiba esetén állj meg, őrizd meg az előző kiadást és dokumentáld az eltérést.
