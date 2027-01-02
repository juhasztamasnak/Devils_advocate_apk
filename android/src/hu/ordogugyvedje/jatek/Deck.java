package hu.ordogugyvedje.jatek;

import java.util.ArrayList;
import java.util.Random;

final class Deck {
    static final String MIXED = "Vegyes";
    static final String EVERYDAY = "Hétköznapok";
    static final String MONEY = "Munka és pénz";
    static final String TECH = "Technológia és AI";
    static final String HUNGARY = "Magyarország";
    static final String STRONG = "Erős";
    static final String RELATIONSHIPS = "Párkapcsolat és barátok";
    static final String FOOD = "Ételek és ízlések";
    static final String ABSURD = "Abszurd viták";
    static final String TRAVEL = "Utazás és kaland";
    static final String GAMES = "Játékok, filmek és popkultúra";
    static final String AWKWARD = "Kínos helyzetek";
    static final String[] OPTIONS = {MIXED, EVERYDAY, MONEY, TECH, HUNGARY, STRONG, RELATIONSHIPS, FOOD, ABSURD, TRAVEL, GAMES, AWKWARD};

    static final class Card {
        final String category;
        final String statement;

        Card(String category, String statement) {
            this.category = category;
            this.statement = statement;
        }
    }

    static final Card[] CARDS = {
        new Card(EVERYDAY, "Ha az esküvő miatt szállást kell foglalniuk, a vendégek adhassanak kisebb nászajándékot."),
        new Card(EVERYDAY, "Közös nyaraláson az fizessen többet a szállásért, aki a legjobb szobát kapja."),
        new Card(EVERYDAY, "Aki az utolsó pillanatban mondja le a közös programot, fizesse ki a rá eső, már lefoglalt részt."),
        new Card(MONEY, "Közös kasszánál mindenki a fizetése arányában szálljon be a közös költségekbe."),
        new Card(MONEY, "A kollégáknak joguk legyen tudni, mennyit keresnek az azonos munkakörben dolgozók."),
        new Card(MONEY, "Az otthoni munkavégzésről a dolgozó dönthessen, ha a feladatait teljesen el tudja látni távolról."),
        new Card(TECH, "Elfogadható AI-jal megíratni egy bocsánatkérést, ha az üzenet pontosan kifejezi, amit mondani szeretnénk."),
        new Card(TECH, "Nyilvánosan lehessen álnéven kommentelni, de a platform ellenőrizze minden kommentelő valódi személyazonosságát."),
        new Card(TECH, "Egy cég csak akkor utasíthasson el egy álláspályázatot, ha egy ember is átnézte az AI döntését."),
        new Card(HUNGARY, "A balatoni strandokra a helyieknek és a turistáknak is ingyenes legyen a belépés, a fenntartást pedig az önkormányzat fizesse."),
        new Card(HUNGARY, "Budapest belvárosában kapjanak elsőbbséget az utcai parkolásnál azok, akiknek ott van az állandó lakcímük."),
        new Card(HUNGARY, "A magyar falvakban akkor is maradjon személyes postai ügyintézés, ha kevés ügyfél használja."),
        new Card(STRONG, "A magánszemélyek fegyvertartása kivételes engedélyhez legyen kötve, akkor is, ha ez korlátozza az önvédelem lehetőségét."),
        new Card(STRONG, "A szándékos emberölés legsúlyosabb eseteiben a bíróság kiszabhasson halálbüntetést."),
        new Card(STRONG, "A törvény akkor is tilthassa egy kisebbség nyilvános megalázását, ha a megszólalás nem uszít erőszakra."),
        new Card(STRONG, "A terhesség megszakításáról az első harmadban kizárólag a várandós nő dönthessen."),
        new Card(STRONG, "Az állam háború idején behívhassa azokat is, akik lelkiismereti okból megtagadják a katonai szolgálatot."),
        new Card(STRONG, "Egy állami vezető akkor is megkegyelmezhessen egy elítéltnek, ha az áldozat családja ezt ellenzi."),
        new Card(STRONG, "Egy diktatúra vezető köztisztviselőit a rendszerváltás után akkor is ki lehessen zárni a közhivatalokból, ha személyesen nem követtek el bűncselekményt."),
        new Card(STRONG, "Egy döntésképes felnőtt kérhessen orvosi segítséget az élete befejezéséhez akkor is, ha súlyos, gyógyíthatatlan betegsége nem halálos."),

        // EVERYDAY
        new Card(EVERYDAY, "Az utolsó szelet pizzát az kapja, aki először kéri, nem az, aki kiérdemelte."),
        new Card(EVERYDAY, "A vendégnek joga van tíz után hazamenni, még akkor is, ha a buli csak akkor indul be."),
        new Card(EVERYDAY, "A késő vendéget nem kell megvárni a vacsorával."),
        new Card(EVERYDAY, "A liften egy emeletet utazni társadalmilag elfogadhatatlan."),
        new Card(EVERYDAY, "A lakótársak közül az választhassa a filmet, aki aznap főzött."),
        new Card(EVERYDAY, "A cipőlevétel vendégségben legyen kötelező."),
        new Card(EVERYDAY, "A közös nyaralást annak kell megszerveznie, aki a legválogatósabb."),
        new Card(EVERYDAY, "A mosogatógépbe pakolás módjáról a házigazda szava döntsön."),
        new Card(EVERYDAY, "A hétvégi ébresztőóra használata önmagunk elleni bűntett."),
        new Card(EVERYDAY, "A társasházban vasárnap délelőtt is megengedett legyen a fúrás."),
        new Card(EVERYDAY, "A bevásárlólistától eltérni csak akkor szabad, ha akciós a termék."),
        new Card(EVERYDAY, "Aki a hűtőbe üres tejesdobozt tesz vissza, vegye a következő tejet."),
        new Card(EVERYDAY, "A vendég jogosan kérhet jelszót a Wi-Fihez, mielőtt leül."),
        new Card(EVERYDAY, "A társasozás közben az is tiszteletlen, ha valaki csak az üzeneteit nézi."),
        new Card(EVERYDAY, "Az otthonról elhozott sütemény maradéka a házigazdát illesse."),
        new Card(EVERYDAY, "A születésnapi ajándékot jobb előre egyeztetni, mint meglepetésnek szánni."),
        new Card(EVERYDAY, "A szomszédnak joga van szólni, ha valaki túl hangosan nevet."),
        new Card(EVERYDAY, "Közös autózáskor mindig a sofőr válassza a zenét."),
        new Card(EVERYDAY, "A ruhavásárláshoz párkapcsolatban sem kell egymás véleménye."),
        new Card(EVERYDAY, "Aki vendégségbe háziállatot hoz, annak kell előbb engedélyt kérnie."),
        new Card(EVERYDAY, "A házimunkát ne feladatonként, hanem időráfordítás alapján osszuk el."),
        new Card(EVERYDAY, "Egy családi ünnepen a felnőtteknek is joguk van a gyerekasztalhoz ülni."),
        new Card(EVERYDAY, "A másnapi maradék ebéd gyakran jobb, mint a frissen főzött vacsora."),
        new Card(EVERYDAY, "A nyaraláson tilos legyen munkahelyi üzeneteket nézni."),
        new Card(EVERYDAY, "A közös lakásban mindenkinek járjon egy polc, amelybe a másik nem szólhat bele."),
        new Card(EVERYDAY, "Aki elrontotta a közös társasjáték szabálymagyarázatát, fogadja el a téves szabályt arra a körre."),
        new Card(EVERYDAY, "A váratlan látogatás inkább udvariatlanság, mint kedves meglepetés."),

        // MONEY
        new Card(MONEY, "Minden álláshirdetésben kötelező legyen feltüntetni a fizetési sávot."),
        new Card(MONEY, "A négynapos munkahét legyen az alapértelmezett, változatlan fizetéssel."),
        new Card(MONEY, "A munkahelyi csapatépítő programot munkaidőben kell tartani."),
        new Card(MONEY, "Az irodai nyílt tér több problémát okoz, mint amennyit megold."),
        new Card(MONEY, "A vezetők fizetésének egy része a beosztottak elégedettségétől függjön."),
        new Card(MONEY, "Az ebédszünet számítson bele a fizetett munkaidőbe."),
        new Card(MONEY, "A bejárás idejének egy részét a munkáltató fizesse."),
        new Card(MONEY, "Aki gyorsabban végez a feladatával, hamarabb mehessen haza."),
        new Card(MONEY, "A próbaidő alatt a dolgozó is adjon írásbeli értékelést a főnökének."),
        new Card(MONEY, "A borravalót szüntessük meg, és legyen minden szolgáltatásnak teljes ára."),
        new Card(MONEY, "A családi vállalkozásban a rokonok is ugyanazon a kiválasztáson menjenek át."),
        new Card(MONEY, "A legjobban keresők ne kapjanak automatikusan több jutalmat."),
        new Card(MONEY, "A munkahelyváltás néhány évente egészségesebb, mint a hosszú vállalati hűség."),
        new Card(MONEY, "A szakmai tapasztalat többet ér, mint a diploma."),
        new Card(MONEY, "Az éves teljesítményértékelést töröljük el a rendszeres visszajelzés javára."),
        new Card(MONEY, "A kollégáknak nem kötelességük barátkozni egymással."),
        new Card(MONEY, "A munkahelyi születésnapozás legyen teljesen önkéntes."),
        new Card(MONEY, "Aki meetinget szervez, legyen köteles indokolni, miért nem elég egy üzenet."),
        new Card(MONEY, "A pénzjutalom jobb motiváció, mint a céges ajándékok."),
        new Card(MONEY, "A vállalatok inkább a dolgozók fejlődésére költsenek, mint látványos irodára."),
        new Card(MONEY, "A fizetetlen gyakornoki helyeket meg kellene szüntetni."),
        new Card(MONEY, "A munkáltató ne láthassa a dolgozó közösségi médiás profilját a felvétel során."),
        new Card(MONEY, "A fizetésemelésről évente mindenki automatikusan tárgyalhasson."),
        new Card(MONEY, "A közös nyaraláson mindenki külön fizesse a saját ételét, még jó barátok között is."),
        new Card(MONEY, "A legértékesebb munka az, amelynek eredményét másnap is látjuk."),
        new Card(MONEY, "A jobb munkahelyi hangulat megér egy kisebb fizetést."),
        new Card(MONEY, "Aki rendszeresen túlórázik, nem feltétlenül jobb dolgozó."),

        // TECH
        new Card(TECH, "A gyerekek csak középiskolától kapjanak saját okostelefont."),
        new Card(TECH, "Az AI által készített reklámokat kötelező legyen megjelölni."),
        new Card(TECH, "Családi fotókról csak minden érintett engedélyével készülhessen AI-változat."),
        new Card(TECH, "Az iskolákban az AI használatát tanítani kell, nem tiltani."),
        new Card(TECH, "Egy robotporszívónak is járjon keresztnév."),
        new Card(TECH, "A telefonok gyárilag korlátozzák a végtelen görgetést."),
        new Card(TECH, "A közösségi oldalak szüntessék meg a nyilvános követőszámokat."),
        new Card(TECH, "A készpénz nélküli üzleteket ne engedélyezzük."),
        new Card(TECH, "Az okosotthon akkor is hasznos, ha a villanykapcsolóval egyszerűbb felkapcsolni a lámpát."),
        new Card(TECH, "A jelszavak helyett mindenhol legyen választható biztonságos belépés jelszó nélkül."),
        new Card(TECH, "Az AI által készített filmek ugyanolyan művészi értékűek lehetnek, mint az emberiek."),
        new Card(TECH, "Egy AI-tanár olcsóbb kiegészítőként jobb lehet, mint egy különóra."),
        new Card(TECH, "A játékokban az online ranglisták inkább rontják a szórakozást."),
        new Card(TECH, "A munkahelyen az AI használata legyen látható a dokumentum készítője mellett."),
        new Card(TECH, "A telefonoknak legalább tíz évig javíthatónak kellene maradniuk."),
        new Card(TECH, "Az autók érintőképernyője helyett legyenek fizikai gombok."),
        new Card(TECH, "A társkereső algoritmusok helyett jobb volna véletlenszerűen párosítani."),
        new Card(TECH, "Az e-könyv ugyanakkora értékű ajándék, mint a nyomtatott könyv."),
        new Card(TECH, "A gyerekekről készült fotókat a szülők ne tegyék nyilvánossá."),
        new Card(TECH, "A mobiltelefon használata legyen tilos éttermi asztalnál, ha társaságban vagyunk."),
        new Card(TECH, "Egy digitális másolat nem helyettesíti a valódi emléket."),
        new Card(TECH, "Az interneten a reklámmentességért jobb fizetni, mint elfogadni a reklámokat."),
        new Card(TECH, "A munkahelyi chat státusza ne legyen a teljesítmény mércéje."),
        new Card(TECH, "Az okoseszközöknek internet nélkül is tudniuk kellene az alapfunkcióikat."),
        new Card(TECH, "Egy játékban a grafika kevésbé fontos, mint a jó történet."),
        new Card(TECH, "Az AI ne válaszolhasson automatikusan a személyes üzeneteinkre."),
        new Card(TECH, "Egy embernek is joga legyen kijavítani a navigációt, még ha téved is."),

        // HUNGARY
        new Card(HUNGARY, "A vasárnapi családi ebéd a magyar kultúra egyik legfontosabb hagyománya."),
        new Card(HUNGARY, "A balatoni lángosnak legyen nem hivatalos árplafonja."),
        new Card(HUNGARY, "A vidéki kisvárosokban több vonzó szórakozási lehetőség kellene, mint új bevásárlóközpont."),
        new Card(HUNGARY, "Budapest és vidék külön turisztikai kampányt érdemel."),
        new Card(HUNGARY, "Minden magyar iskolás tanuljon meg legalább egy hagyományos ételt elkészíteni."),
        new Card(HUNGARY, "A magyar tömegközlekedésben a jegyvásárlás legyen egységes országos rendszeren."),
        new Card(HUNGARY, "A lakótelepi erkélyek virágosítása legyen önkormányzatilag támogatott."),
        new Card(HUNGARY, "A hosszú hétvégéket ne kelljen ledolgozós szombatokkal kompenzálni."),
        new Card(HUNGARY, "A helyi termelői piac fontosabb egy településnek, mint egy új gyorsétterem."),
        new Card(HUNGARY, "A magyar szinkron gyakran jobb, mint az eredeti filmhang."),
        new Card(HUNGARY, "A balatoni nyaralás hangulata felülmúlja a legtöbb külföldi tengerpartot."),
        new Card(HUNGARY, "A magyar esküvőn a menyasszonytánc legyen elhagyható."),
        new Card(HUNGARY, "A magyar vendégszeretetnek nem feltétele, hogy háromszor kínáljunk ételt."),
        new Card(HUNGARY, "A gyalogosok kapjanak több teret Budapest belvárosában."),
        new Card(HUNGARY, "A települések központjában legyen több nyilvános mosdó."),
        new Card(HUNGARY, "A vidéki élet minőségben felülmúlhatja a fővárosit."),
        new Card(HUNGARY, "Minden település kapjon szabadtéri közösségi sportteret."),
        new Card(HUNGARY, "A kerületi lomtalanítás helyett egész évben legyen könnyű leadni a felesleges bútorokat."),
        new Card(HUNGARY, "A magyar nyaralóknak inkább belföldön kellene felfedezniük új helyeket."),
        new Card(HUNGARY, "A termálfürdő jobb közösségi találkozóhely, mint a pláza."),
        new Card(HUNGARY, "A hagyományos magyar ételeknek modernebb változatokra van szükségük."),
        new Card(HUNGARY, "A helyi ünnepségeken több élőzenét és kevesebb beszédet kellene tartani."),
        new Card(HUNGARY, "A parkolásnál a nagyobb autók fizessenek magasabb díjat."),
        new Card(HUNGARY, "A magyar iskolákban legyen kötelező a pénzügyi alapismeret."),
        new Card(HUNGARY, "A helyi könyvtárak legyenek vasárnap is nyitva."),
        new Card(HUNGARY, "A magyar vonatokon legyen külön csendes kocsi."),
        new Card(HUNGARY, "A bográcsozás fontosabb nyári program, mint a fesztiválozás."),

        // STRONG
        new Card(STRONG, "A szavazáson való részvétel legyen kötelező."),
        new Card(STRONG, "Az állami tisztségviselők teljes vagyonnyilatkozata ellenőrizhető legyen a nyilvánosság számára."),
        new Card(STRONG, "A súlyos közéleti döntéseket szakértőknek kellene meghozniuk népszavazás helyett."),
        new Card(STRONG, "A hozzátartozók ellátását elsősorban az állam biztosítsa, ne a család."),
        new Card(STRONG, "Az állatokat érintő tudományos kísérleteket csak akkor engedélyezzék, ha nincs más megoldás."),
        new Card(STRONG, "A nagyon nagy örökségeket magasabb adó terhelje."),
        new Card(STRONG, "Az állam biztosítson azonos alapjövedelmet minden nagykorú állampolgárnak."),
        new Card(STRONG, "A börtönök elsődleges célja a rehabilitáció legyen, ne a megtorlás."),
        new Card(STRONG, "A szülők ne választhassák meg gyermekeik genetikai tulajdonságait."),
        new Card(STRONG, "A szervadományozás alapértelmezetten engedélyezett legyen, tiltakozási lehetőséggel."),
        new Card(STRONG, "Az állam korlátozhassa a lakóingatlanok befektetési célú felhalmozását."),
        new Card(STRONG, "A közösségi platformok jogilag feleljenek a saját ajánlóalgoritmusaikért."),
        new Card(STRONG, "A szélsőségesen környezetszennyező luxustermékeket különadó terhelje."),
        new Card(STRONG, "A mesterséges intelligenciával helyettesített munka után a cégek fizessenek társadalmi hozzájárulást."),
        new Card(STRONG, "Az állam ne finanszírozzon egyházi intézményeket külön jogcím alapján."),
        new Card(STRONG, "A közügyekben hazudó politikusokat meghatározott időre el lehessen tiltani a tisztségektől."),
        new Card(STRONG, "A közösségi érdek bizonyos esetekben felülírhatja az egyéni tulajdonjogot."),
        new Card(STRONG, "A közintézményekben a kamerás megfigyelés csak szigorú kivételekkel legyen megengedett."),
        new Card(STRONG, "A szolgáltatásokhoz való hozzáférésben a lakóhely ne jelentsen hátrányt."),
        new Card(STRONG, "A tudatos politikai dezinformáció terjesztése járjon szigorú jogi következményekkel."),
        new Card(STRONG, "A közpénzből fejlesztett találmányok legyenek bárki számára hasznosíthatók."),
        new Card(STRONG, "Egy állampolgárnak joga legyen anonim módon adományozni politikai célra."),

        // RELATIONSHIPS
        new Card(RELATIONSHIPS, "A párkapcsolatban minden félnek járjon heti egy teljesen saját este."),
        new Card(RELATIONSHIPS, "A barátok előtt nem szabad a párunkkal kapcsolatos vitákat kitárgyalni."),
        new Card(RELATIONSHIPS, "Az együttélés előtt legalább egy közös hosszabb nyaralás kötelező próbának számítson."),
        new Card(RELATIONSHIPS, "A párok mindent beszéljenek meg, még azt is, mennyit költöttek apróságokra."),
        new Card(RELATIONSHIPS, "A születésnapi ajándék árát előre érdemes meghatározni."),
        new Card(RELATIONSHIPS, "A jó barát akkor is őszinte, ha tudja, hogy megsértődünk."),
        new Card(RELATIONSHIPS, "A barátságban a kapcsolattartás gyakorisága nem számít."),
        new Card(RELATIONSHIPS, "A közös nyaralásra nem kell minden barátot meghívni."),
        new Card(RELATIONSHIPS, "Az első randin elfogadható előre megbeszélt időkorlátot szabni."),
        new Card(RELATIONSHIPS, "A párkapcsolati évforduló fontosabb, mint a Valentin-nap."),
        new Card(RELATIONSHIPS, "A baráti kölcsönöknek is legyen írásos nyoma."),
        new Card(RELATIONSHIPS, "A jó barát ne próbálja megoldani a problémánkat, amíg nem kérjük."),
        new Card(RELATIONSHIPS, "Közös lakásban külön hálószoba is lehet a boldog párkapcsolat jele."),
        new Card(RELATIONSHIPS, "A párunk kedvenc sorozatát nélküle folytatni kisebb árulás."),
        new Card(RELATIONSHIPS, "A barátoknak joguk van szólni, ha nem kedvelik a párunkat."),
        new Card(RELATIONSHIPS, "Az esküvőre csak azokat hívjuk meg, akikkel jelenleg is kapcsolatban vagyunk."),
        new Card(RELATIONSHIPS, "A váratlan romantikus meglepetés jobb, mint az előre egyeztetett ajándék."),
        new Card(RELATIONSHIPS, "A közös hobbi kevésbé fontos, mint egymás külön hobbijainak tisztelete."),
        new Card(RELATIONSHIPS, "A házasság után is legyen mindkét félnek saját költőpénze."),
        new Card(RELATIONSHIPS, "A baráti társaságban nem kell mindig mindenkinek ugyanazt a programot választania."),
        new Card(RELATIONSHIPS, "Aki mindig késik, annak adjunk meg korábbi találkozási időpontot."),
        new Card(RELATIONSHIPS, "A közös fotókat ne tegye ki senki engedély nélkül."),
        new Card(RELATIONSHIPS, "A családi ebédre érkező pár együtt távozzon, akkor is, ha egyikük tovább maradna."),
        new Card(RELATIONSHIPS, "A barátságban a szívességeket nem érdemes számon tartani."),
        new Card(RELATIONSHIPS, "Aki először mondta, hogy nincs kedve programhoz, később már ne változtasson a társaság tervén."),
        new Card(RELATIONSHIPS, "A párunknak nem kell minden barátunkat kedvelnie."),
        new Card(RELATIONSHIPS, "A fiú- és lánybúcsút a barátok helyett az ünnepelt terveihez igazítsuk."),
        new Card(RELATIONSHIPS, "Egy jó párkapcsolatban nem kell minden este együtt vacsorázni."),
        new Card(RELATIONSHIPS, "A családi hagyományokat az újonnan érkező családtagok is alakíthassák."),
        new Card(RELATIONSHIPS, "A humorérzék fontosabb a párválasztásban, mint a közös zenei ízlés."),

        // FOOD
        new Card(FOOD, "A pizzán az ananász teljesen legitim feltét."),
        new Card(FOOD, "A rántott sajt tartármártás nélkül nem teljes értékű fogás."),
        new Card(FOOD, "A reggelihez a másnapi hideg pizza tökéletes választás."),
        new Card(FOOD, "A leves nem számít önálló vacsorának."),
        new Card(FOOD, "A jó étteremben a kis adag inkább hiba, mint elegancia."),
        new Card(FOOD, "A palacsinta széle értékesebb, mint a közepe."),
        new Card(FOOD, "A túrós csusza cukorral is elfogadható."),
        new Card(FOOD, "A szakács döntse el, kerüljön-e só az ételbe, ne a vendég."),
        new Card(FOOD, "Születésnapon a torta ízét az ünnepelt változtathatatlanul válassza."),
        new Card(FOOD, "A burger olyan magasra építése, hogy nem lehet beleharapni, gasztronómiai kudarc."),
        new Card(FOOD, "A ketchup tésztán is legitim szósz."),
        new Card(FOOD, "A tejeskávé ugyanolyan komoly kávé, mint az eszpresszó."),
        new Card(FOOD, "A maradék pörkölt másnap jobb, mint aznap."),
        new Card(FOOD, "Az éttermi fogások megosztása jobb élmény, mint külön választani."),
        new Card(FOOD, "A csoki hűtőben tárolva finomabb."),
        new Card(FOOD, "A lecsóban a kolbász opcionális, de a paprika nem."),
        new Card(FOOD, "A rántott húsra citromot tenni nem szentségtörés."),
        new Card(FOOD, "Aki a sörhabot nem szereti, még szeretheti a sör ízét."),
        new Card(FOOD, "A saját készítésű ajándék sütemény többet ér a drága bonbonnál."),
        new Card(FOOD, "Az éttermi desszertet rendeljük meg előre, hogy biztosan jusson neki hely."),
        new Card(FOOD, "A hagymát külön kérni a hamburgerből teljesen jogos."),
        new Card(FOOD, "A fagyit télen is ugyanolyan élvezetes enni."),
        new Card(FOOD, "Az ebédre készült szendvics nem rosszabb választás egy meleg ételnél."),
        new Card(FOOD, "A kenyér héja a kenyér legjobb része."),
        new Card(FOOD, "A házi pizzán nem kell követni az olasz szabályokat."),
        new Card(FOOD, "A mártogatóshoz minden falatot csak egyszer szabad belemártani."),
        new Card(FOOD, "Aki főzött, annak jár az első kóstolás."),
        new Card(FOOD, "A jó fűszerezés fontosabb, mint a drága alapanyagok."),
        new Card(FOOD, "A baráti vacsorán a desszert a legfontosabb fogás."),
        new Card(FOOD, "A töltött káposzta nyári ételként is megállja a helyét."),

        // ABSURD
        new Card(ABSURD, "A macskák jobb társasházi közös képviselők lennének, mint az emberek."),
        new Card(ABSURD, "A zokni szandállal a divat csúcsa."),
        new Card(ABSURD, "Minden esküvőn kötelező legyen a karaokeverseny."),
        new Card(ABSURD, "A Monopoly csak barátságstressztesztként legyen forgalmazható."),
        new Card(ABSURD, "A hétfőt hivatalosan törölni kellene a naptárból."),
        new Card(ABSURD, "Aki tüsszentés után nem mond köszönetet, kapjon egy sárga lapot."),
        new Card(ABSURD, "A babzsákfotel legyen hivatalos irodai vezetői szék."),
        new Card(ABSURD, "A közgyűléseket kő-papír-olló döntse el."),
        new Card(ABSURD, "A kutyák és macskák születésnapja legyen családi munkaszüneti nap."),
        new Card(ABSURD, "A rossz vicceket előzetesen engedélyeztetni kellene."),
        new Card(ABSURD, "Minden felnőtt kapjon évente egy napot, amelyen csak pizsamában lehet ügyet intézni."),
        new Card(ABSURD, "A bevásárlókocsiknak járjon rendszám és műszaki vizsga."),
        new Card(ABSURD, "A liftben kötelező legyen egy véletlenszerű dalt közösen elénekelni."),
        new Card(ABSURD, "A zoknipároknak válási jogot kell biztosítani."),
        new Card(ABSURD, "A lakásban élő pókok fizessenek jelképes albérleti díjat."),
        new Card(ABSURD, "Az ébresztőórák is kapjanak éves szabadságot."),
        new Card(ABSURD, "A szendvicseket tartóssági versenyen kelljen minősíteni."),
        new Card(ABSURD, "Aki hangosan eszi a chipset, automatikusan legyen a társaság hangmérnöke."),
        new Card(ABSURD, "A tárgyalótermekben minden vita egy perc tánccal kezdődjön."),
        new Card(ABSURD, "A vízforraló csipogása számítson hivatalos zenei előadásnak."),
        new Card(ABSURD, "Az üres befőttesüvegeknek saját múzeumot kellene alapítani."),
        new Card(ABSURD, "Aki elalszik egy filmen, utólag is értékelhesse szakértőként."),
        new Card(ABSURD, "A párnákat célszerű személyiségteszt alapján kiosztani."),
        new Card(ABSURD, "A bevásárlás olimpiai sportág legyen."),
        new Card(ABSURD, "A hűtőszekrénynek joga legyen nemet mondani egy újabb doboz maradékra."),
        new Card(ABSURD, "A dugóban álló autósok kapjanak közös kvízfeladatot."),
        new Card(ABSURD, "A társasjáték-kockáknak joguk van szabadságra menni."),
        new Card(ABSURD, "A növényeknek minden reggel motivációs beszéd jár."),
        new Card(ABSURD, "Aki egy csomag kekszet egyedül elfogyaszt, nevezze ki magát minőségellenőrnek."),
        new Card(ABSURD, "A hét minden napját egy-egy tésztafajtáról kellene elnevezni."),

        // TRAVEL
        new Card(TRAVEL, "A nyaralás első napján tilos programot szervezni."),
        new Card(TRAVEL, "A spontán utazás több élményt ad, mint a részletes útiterv."),
        new Card(TRAVEL, "Egy jó szállás fontosabb, mint a látnivalók száma."),
        new Card(TRAVEL, "A reptéri háromórás várakozás a nyaralás része."),
        new Card(TRAVEL, "A kézipoggyász elegendő egy kéthetes útra."),
        new Card(TRAVEL, "A nyaraláson a helyi tömegközlekedést érdemes előnyben részesíteni."),
        new Card(TRAVEL, "A tengerpart helyett inkább hegyekben töltsük a szabadságot."),
        new Card(TRAVEL, "A turistaattrakcióknál fizetett idegenvezető megéri az árát."),
        new Card(TRAVEL, "A nyaralás alatt mindenkinek joga van egyedül tölteni fél napot."),
        new Card(TRAVEL, "Egy országot sokkal jobban megismerünk a kisvárosokban, mint a fővárosában."),
        new Card(TRAVEL, "Aki az útitervet készíti, ő válassza ki az első éttermet."),
        new Card(TRAVEL, "A szuvenír helyett jobb egy közös élményre költeni."),
        new Card(TRAVEL, "A nyaraláson nem érdemes hajnalban kelni egyetlen fotó kedvéért."),
        new Card(TRAVEL, "A szállodai reggeli fontosabb, mint a szálloda medencéje."),
        new Card(TRAVEL, "A hosszú vonatút jobb élmény, mint a rövid repülőút."),
        new Card(TRAVEL, "A baráti nyaraláson mindenkinek saját szoba járjon, ha megoldható."),
        new Card(TRAVEL, "A turista ne akarjon minden nap új városba átutazni."),
        new Card(TRAVEL, "A térképet néha ki kell kapcsolni, és céltalanul sétálni."),
        new Card(TRAVEL, "A nyaralás alatt nem kell minden étkezést helyi fogásra cserélni."),
        new Card(TRAVEL, "A repülőn az ablakhely értékesebb, mint a folyosó melletti ülés."),
        new Card(TRAVEL, "Aki az autóban elalszik, kimaradjon a következő megálló kiválasztásából."),
        new Card(TRAVEL, "Az utazási fotókon a hely legyen a főszereplő, ne az utazó."),
        new Card(TRAVEL, "A turistának érdemes legalább öt szót megtanulnia a helyi nyelven."),
        new Card(TRAVEL, "A csomagolást csak az indulás előtti estén érdemes elkezdeni."),
        new Card(TRAVEL, "A drága utazási élmény nem feltétlenül jobb az olcsónál."),
        new Card(TRAVEL, "Az utazótársaknak saját ébresztőidő járjon."),
        new Card(TRAVEL, "A legjobb utazások során néha szándékosan kihagyunk híres látnivalókat."),
        new Card(TRAVEL, "A reptéri ajándékboltok helyett helyi élelmiszerboltban érdemes szuvenírt venni."),
        new Card(TRAVEL, "Nyaraláskor jobb egy helyen visszatérő vendéggé válni, mint mindennap újat kipróbálni."),
        new Card(TRAVEL, "A hazatérés után kell egy teljes szabadnap, mielőtt újra dolgozunk."),

        // GAMES
        new Card(GAMES, "A társasjátékban a győzelem helyett az élmény legyen az első."),
        new Card(GAMES, "A szabálykönyvet felolvasni rosszabb, mint menet közben megtanulni a játékot."),
        new Card(GAMES, "A játék elején hibázó kezdő egyszer visszavonhassa a lépését."),
        new Card(GAMES, "A kooperatív társasjátékok jobb barátságokat építenek, mint a versengők."),
        new Card(GAMES, "Egy hosszú társasjátéknál kötelező legyen szünetet tartani."),
        new Card(GAMES, "A videojátékok története ugyanolyan értékű lehet, mint egy regényé."),
        new Card(GAMES, "A filmelőzetes többet árul el, mint amennyit kellene."),
        new Card(GAMES, "A rossz játék szabályait házilag is szabad módosítani."),
        new Card(GAMES, "A társasjáték gyűjtése önálló hobbi, akkor is, ha nem játszunk mindegyikkel."),
        new Card(GAMES, "A szerencsejáték-elemet tartalmazó társasjáték is lehet stratégiai."),
        new Card(GAMES, "Egy régi videojáték jobb grafikával nem feltétlenül lesz jobb játék."),
        new Card(GAMES, "Aki megnyeri a társasjátékot, ő pakolja el."),
        new Card(GAMES, "A filmeket az eredeti nyelvükön jobb nézni."),
        new Card(GAMES, "A társasjáték-kiegészítőt csak az alapjáték alapos megismerése után vegyük elő."),
        new Card(GAMES, "A képernyő előtti közös játék éppolyan közösségi program, mint egy társasjátékest."),
        new Card(GAMES, "A társaság legjobb játékosa magyarázza el a szabályokat."),
        new Card(GAMES, "Egy film rossz befejezése az egész filmet elronthatja."),
        new Card(GAMES, "A sorozatok heti megjelenése jobb, mint az egész évad egyszerre történő kiadása."),
        new Card(GAMES, "A társasjátékban az alkudozás a játék része, nem személyeskedés."),
        new Card(GAMES, "A szomorú történet maradandóbb élményt nyújt, mint a boldog befejezés."),
        new Card(GAMES, "Egy jó kvízben a vicces tipp legalább annyit számít a hangulat szempontjából, mint a helyes válasz."),
        new Card(GAMES, "A játékok ne jutalmazzák a napi bejelentkezést."),
        new Card(GAMES, "A folytatásoknak nem kell mindenáron nagyobbaknak lenniük az eredetinél."),
        new Card(GAMES, "A társasozáshoz előre meghatározott köridő jobb, mint a korlátlan gondolkodás."),
        new Card(GAMES, "Egy játék nehézsége legyen teljesen egyéni igény szerint állítható."),
        new Card(GAMES, "A mozit nem helyettesíti egy drága otthoni tévé."),
        new Card(GAMES, "Aki már látta a filmet, ne mutassa az arcával, mikor jön a fordulat."),
        new Card(GAMES, "A játékbeli trófeák fölöslegesen terelik el a figyelmet a játék élményéről."),
        new Card(GAMES, "A játékest végén a vesztes válassza ki a következő alkalom játékát."),
        new Card(GAMES, "A rövid, emlékezetes játék jobb, mint egy százórás, de ismétlődő kaland."),

        // AWKWARD
        new Card(AWKWARD, "Ha valaki rossz néven szólít, a harmadik alkalom után már nem érdemes kijavítani."),
        new Card(AWKWARD, "A telefonálást imitálni elfogadható, ha nem akarunk hosszasan beszélgetni egy ismerőssel."),
        new Card(AWKWARD, "Aki nem emlékszik egy ismerős nevére, mutatkoztassa be valaki másnak, és reménykedjen."),
        new Card(AWKWARD, "A liftbe beszálló ismeretlennek akkor is köszönni kell, ha csak két emeletet utazunk."),
        new Card(AWKWARD, "Ha valakit véletlenül megölelünk kézfogás helyett, akkor az ölelés legyen a hivatalos üdvözlés."),
        new Card(AWKWARD, "A rosszul sikerült hajvágást a barátoknak őszintén meg kell mondaniuk."),
        new Card(AWKWARD, "A vendégségben kapott csúnya dísztárgyat csak akkor kell elővenni, ha az ajándékozó jön."),
        new Card(AWKWARD, "Ha valaki nem érti a viccet, jobb visszakérdezni, mint együtt nevetni."),
        new Card(AWKWARD, "Az utolsó falatot nem illik udvariasságból a tányéron hagyni."),
        new Card(AWKWARD, "A boltban véletlenül felénk integető idegennek kötelező visszaintegetni."),
        new Card(AWKWARD, "Ha valaki egy régi fotón előnytelenül néz ki, kérhesse a kép eltávolítását a családi albumból."),
        new Card(AWKWARD, "Aki elrontotta a köszönést és búcsúzáskor jó reggelt mondott, ne próbálja javítani."),
        new Card(AWKWARD, "A fizetési terminálnál nem kell bocsánatot kérni, ha elsőre nem sikerül a fizetés."),
        new Card(AWKWARD, "Aki nem hallotta, mit mondtunk, harmadszor is kérdezzen vissza a bólogatás helyett."),
        new Card(AWKWARD, "Ha a vendégsereg egyik tagja rossz ajtón megy be, a többieknek is úgy kell tenniük, mintha az volna a bejárat."),
        new Card(AWKWARD, "Egy rosszul sikerült meglepetésbulit jobb előre bevallani, mint végigjátszani."),
        new Card(AWKWARD, "Aki elfelejtette a másik születésnapját, inkább vállalja be, mint hogy a naptárat hibáztassa."),
        new Card(AWKWARD, "A fotózáskor mindig becsukódó szemű embernek jár egyéni újrapróbálkozás."),
        new Card(AWKWARD, "A félrehallott dalszöveget továbbra is szabad énekelni, ha viccesebb az eredetinél."),
        new Card(AWKWARD, "A túl korán érkező vendég segítsen az előkészületekben."),
        new Card(AWKWARD, "A sokadik csoportképet már jogunkban áll megtagadni."),
        new Card(AWKWARD, "Aki az étteremben véletlenül más ételét kezdi enni, fizesse ki azt is."),
        new Card(AWKWARD, "Ha egy társaságban csak egy ember nevet a saját viccén, a többieknek nem kell kisegíteni."),
        new Card(AWKWARD, "A beszélgetés közben hirtelen elfelejtett történetnek jár egy perces gondolkodási idő."),
        new Card(AWKWARD, "A telefonbeszélgetés végén a második elköszönés már felesleges."),
        new Card(AWKWARD, "Ha ismeretlennek küldünk véletlenül szívecskét, nem kell hozzá magyarázatot írni."),
        new Card(AWKWARD, "Az éttermi asztalnál a félreértett rendelésért azt terheli a felelősség, aki nem kérdezett vissza."),
        new Card(AWKWARD, "A szelfin rosszul sikerült kép törlésében mindenkinek vétójoga legyen."),
        new Card(AWKWARD, "A vendégségben elfogadható nemet mondani a harmadszor felkínált süteményre."),
        new Card(AWKWARD, "Aki beszállt a rossz sorba, büszkén beismerhesse a tévedést, ne várakozzon csak azért, hogy ne tűnjön fel.")
    };

    static int draw(String category, ArrayList<Integer> used, Random random) {
        ArrayList<Integer> eligible = new ArrayList<>();
        for (int i = 0; i < CARDS.length; i++) {
            String cardCategory = CARDS[i].category;
            boolean matches = MIXED.equals(category) ? !STRONG.equals(cardCategory) : category.equals(cardCategory);
            if (matches) {
                eligible.add(i);
            }
        }

        ArrayList<Integer> available = new ArrayList<>(eligible);
        available.removeAll(used);
        if (available.isEmpty()) {
            int last = -1;
            for (int i = used.size()-1; i >= 0; i--) {
                if (eligible.contains(used.get(i))) { last = used.get(i); break; }
            }
            used.removeAll(eligible);
            available.addAll(eligible);
            if (available.size() > 1) {
                available.remove(Integer.valueOf(last));
            }
        }
        int selected = available.get(random.nextInt(available.size()));
        used.add(selected);
        return selected;
    }

    static int draw(String category, ArrayList<Integer> used, Random random, boolean protect) {
        return draw(category, protect ? used : new ArrayList<>(), random);
    }

    static void clearCategory(ArrayList<Integer> used, String category) {
        used.removeIf(i -> CARDS[i].category.equals(category));
    }

    static String encode(ArrayList<Integer> used) {
        StringBuilder out = new StringBuilder();
        for (int i : used) out.append(CARDS[i].statement).append('\n');
        return out.toString();
    }

    static ArrayList<Integer> decode(String stored) {
        java.util.HashMap<String,Integer> index = new java.util.HashMap<>();
        for (int i = 0; i < CARDS.length; i++) index.put(CARDS[i].statement, i);
        ArrayList<Integer> used = new ArrayList<>();
        for (String line : stored.split("\\n")) {
            Integer id = index.get(line);
            if (id != null && !used.contains(id)) used.add(id);
        }
        return used;
    }

    private Deck() {}
}
