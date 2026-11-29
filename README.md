# PMA 2026 – Programování mobilních aplikací

Repozitář k předmětu **Programování mobilních aplikací** (TUL, 2026/2027).

| Složka | Obsah |
|---|---|
| [`MySimpleApp001/`](MySimpleApp001) | **Uhodni číslo** – první aplikace podle [wiki 01 ‐ Příprava prostředí](https://github.com/zizanek/github-tz-pma-2026/wiki/01-%E2%80%90-P%C5%99%C3%ADprava-prost%C5%99ed%C3%AD) (Empty Views Activity, XML + Kotlin) |
| [`MyApp001aDiceThrowXML/`](MyApp001aDiceThrowXML) | **Hoď kostkou** – XML + Kotlin, přístup k prvkům přes `findViewById` ([úkol 003](https://github.com/zizanek/github-tz-pma-2026/issues/3)) |
| [`MyApp001bDiceThrowCOMPOSE/`](MyApp001bDiceThrowCOMPOSE) | **Hoď kostkou** – Jetpack Compose, rozhraní definované v Kotlinu ([úkol 003](https://github.com/zizanek/github-tz-pma-2026/issues/3)) |
| [`MyApp004Objednavka/`](MyApp004Objednavka) | **Objednávka nože** – LinearLayout, View Binding, lokalizace EN/CS/DE, výpočet ceny ([úkol 004](https://github.com/zizanek/github-tz-pma-2026/issues/4)) |
| [`MyApp005ObjednavkaV2/`](MyApp005ObjednavkaV2) | **Objednávka nože V2** – ConstraintLayout, dvě aktivity, předání dat přes Intent, ScrollView ([úkol 005](https://github.com/zizanek/github-tz-pma-2026/issues/5)) |
| [`MyApp007aFragments/`](MyApp007aFragments) | **Fragmenty** – dvě tlačítka přepínají dva prázdné fragmenty ([úkol 007](https://github.com/zizanek/github-tz-pma-2026/issues/7)) |
| [`MyApp007bFragmentsExample1/`](MyApp007bFragmentsExample1) | **Katalog nožů CS2** – jedna aktivita, tři fragmenty (seznam, detail, info), předání dat přes `Bundle` ([úkol 007](https://github.com/zizanek/github-tz-pma-2026/issues/7)) |
| [`MyApp008aSharedPref/`](MyApp008aSharedPref) | **Hráčský profil** – ukládání přes SharedPreferences, blokující `Thread.sleep` a Toast ([úkol 008](https://github.com/zizanek/github-tz-pma-2026/issues/8)) |
| [`MyApp008bDataStore/`](MyApp008bDataStore) | **Hráčský profil** – ukládání přes DataStore v coroutine, `delay` a Snackbar ([úkol 008](https://github.com/zizanek/github-tz-pma-2026/issues/8)) |
| [`MyApp009aMyNoteHub/`](MyApp009aMyNoteHub) | **MyNoteHub** – poznámkovník s Room databází: CRUD, kategorie, štítky, vyhledávání a filtr, EN/CS ([úkol 009](https://github.com/zizanek/github-tz-pma-2026/issues/9)) |

---

## Úkol 003 – Hoď kostkou (XML a Jetpack Compose)

Dvě aplikace se stejnou funkcí: po stisku **Hodit** se kostka desetkrát náhodně změní
(prodleva 250 ms) a pak ukáže výsledný hod. Během animace je tlačítko zakázané,
obsah je vystředěný a odsazený od systémových lišt.

| XML + Kotlin | Jetpack Compose |
|:---:|:---:|
| <img src="MyApp001aDiceThrowXML/screenshots/xml.png" width="260" alt="XML verze"> | <img src="MyApp001bDiceThrowCOMPOSE/screenshots/compose.png" width="260" alt="Compose verze"> |

### Jak každá varianta aktualizuje zobrazenou kostku

**XML (imperativně)** – vzhled je v `activity_main.xml`, kód si prvek najde
a jeho text **ručně přepíše**:

```kotlin
tvDice = findViewById(R.id.tvDice)
// ...
tvDice.text = diceSymbols[diceValue - 1]   // přepíše text kostky
btnRoll.isEnabled = false                  // ručně vypne tlačítko
```

Každou změnu musí kód do UI promítnout sám – i statistiky se po hodu
aktualizují voláním `updateStatistics()`.

**Compose (deklarativně)** – UI je funkce, která popisuje, jak obrazovka vypadá
pro aktuální **stav**. Kód mění jen stavové proměnné, překreslení zařídí Compose sám:

```kotlin
var diceValue by rememberSaveable { mutableStateOf(1) }
// ...
Text(text = diceSymbols[diceValue - 1])     // kostka je odvozená ze stavu
Button(enabled = !isRolling, ...)           // tlačítko také
// ...
diceValue = (1..6).random()                 // změna stavu → automatické překreslení
```

| | XML + `findViewById` | Jetpack Compose |
|---|---|---|
| Kde je vzhled | `activity_main.xml` | `@Composable` funkce v Kotlinu |
| Změna kostky | `tvDice.text = …` | `diceValue = …` (stav) |
| Zakázání tlačítka | `btnRoll.isEnabled = false` | `enabled = !isRolling` |
| Animace | `lifecycleScope.launch` + `delay` | `rememberCoroutineScope()` + `delay` |
| Odsazení od lišt | `setOnApplyWindowInsetsListener` | `Modifier.safeDrawingPadding()` |
| Stav při otočení telefonu | `onSaveInstanceState` | `rememberSaveable` |

### Vylepšení (návazný úkol)

V obou verzích navíc:

- **statistiky** – počet hodů, součet a průměr všech hodů,
- **četnost** – kolikrát padla která hodnota,
- **historie** – posledních 10 hodů (nejnovější vlevo) a tlačítko *Vymazat historii*,
- **zachování stavu** při otočení telefonu,
- jednotné barvy (`#352060` na `#F5F3FF`), v XML verzi definované v `colors.xml`.

---

## Úkol 004 – Objednávka nože

Jednoduchý objednávkový systém na vlastní téma: **nože z Counter-Strike 2**
(Butterfly, Karambit, Skeleton – skin Fade). Postup a commity: issue [#4](https://github.com/tomaslansky/github-tl-pma-2026/issues/4).

| Čeština | English (výchozí) | Deutsch |
|:---:|:---:|:---:|
| <img src="MyApp004Objednavka/screenshots/objednavka_cs.png" width="240" alt="Česká verze"> | <img src="MyApp004Objednavka/screenshots/objednavka_en.png" width="240" alt="Anglická verze"> | <img src="MyApp004Objednavka/screenshots/objednavka_de.png" width="240" alt="Německá verze"> |

### Základ aplikace

- **LinearLayout** (vertikální): nadpis, `RadioGroup` s výběrem nože, `CheckBox`y s doplňky
  (StatTrak™, Name Tag, Factory New), tlačítko **Objednat**, žlutý souhrn objednávky a obrázek.
- **RadioButton mění obrázek** nože (`binding.ivKnife.setImageResource(...)`).
- **Objednat** vypíše souhrn (vybraný nůž + zaškrtnuté doplňky) a zobrazí `Toast`.
- **View Binding** místo `findViewById` – `buildFeatures { viewBinding = true }`,
  ke všem prvkům se přistupuje přes `binding.<id>`.
- Obrázky pojmenované podle konvence `img_knife_*.png` ([wiki 000d](https://github.com/zizanek/github-tz-pma-2026/wiki/000d-%E2%80%90-Pravidla-a-konvence-pro-pojmenov%C3%A1n%C3%AD-soubor%C5%AF-ve-slo%C5%BEce-%60drawable%60)).

### Lokalizace

| Složka | Jazyk |
|---|---|
| `res/values/strings.xml` | angličtina – výchozí jazyk (fallback pro všechny ostatní jazyky) |
| `res/values-cs/strings.xml` | čeština |
| `res/values-de/strings.xml` | němčina |

V layoutu ani v kódu nejsou žádné texty natvrdo. Dynamické texty (souhrn, Toast, cena)
se skládají přes `getString()` se zástupnými znaky, takže slovosled určuje překlad:

```xml
<string name="order_summary">Souhrn objednávky: %1$s\nCena celkem: %2$,d Kč</string>
```

```kotlin
binding.tvOrder.text = getString(R.string.order_summary, items, price)
```

Ověřeno změnou jazyka aplikace v emulátoru (snímky výše).

### Vlastní rozšíření – výpočet ceny

- Každý nůž i doplněk má cenu (orientační ceny ze Steam Marketu v Kč).
- **Aktuální cena** se přepočítá při každé změně výběru (`setOnCheckedChangeListener`
  na `RadioGroup` i všech `CheckBox`ech).
- Celková cena je i v **souhrnu** a v **Toastu** po odeslání objednávky.
- Formát `%,d` odděluje tisíce podle jazyka: `69 000 Kč` / `69,000 CZK` / `69.000 CZK`.

---

## Úkol 005 – Objednávka V2

Navazuje na úkol 004 (stejné téma – nože z CS2), ale je to nový projekt se dvěma obrazovkami.
Postup a commity: issue [#5](https://github.com/tomaslansky/github-tl-pma-2026/issues/5).

| Výběr a kalkulace | Rekapitulace | Konec rekapitulace |
|:---:|:---:|:---:|
| <img src="MyApp005ObjednavkaV2/screenshots/objednavka.png" width="240" alt="Hlavní obrazovka"> | <img src="MyApp005ObjednavkaV2/screenshots/rekapitulace.png" width="240" alt="Rekapitulace"> | <img src="MyApp005ObjednavkaV2/screenshots/rekapitulace_konec.png" width="240" alt="Konec rekapitulace s tlačítkem Zpět"> |

- **MainActivity** – `ConstraintLayout`, `RadioGroup` pro výběr nože a `CheckBox`y pro příplatkovou výbavu.
  Cena se přepočítá při každé změně (lambda v `setOnCheckedChangeListener`).
  **Objednat** pošle výběr a cenu přes `Intent` (`putExtra`) do `SummaryActivity`.
- **SummaryActivity** – `ScrollView` (`fillViewport="true"`) s vnitřním `ConstraintLayout`em.
  Data z Intentu (`getStringExtra`, `getBooleanExtra`) složí do přehledu, pod ním jsou dlouhé
  obchodní podmínky (kvůli scrollování) a tlačítko **Zpět k úpravě** (`finish()`) ukotvené dole.
  Po návratu zůstane výběr na první obrazovce zachovaný.
- K prvkům se přistupuje jen přes **ViewBinding**, žádné `findViewById`.

### Návazný úkol – jak objednávky trvale ukládat

| Možnost | K čemu se hodí |
|---|---|
| `SharedPreferences` / DataStore | jednoduché hodnoty klíč–hodnota (třeba poslední objednávka), na seznam objednávek se moc nehodí |
| soubor (např. JSON) v interním úložišti | malý seznam, když nejsou potřeba žádné dotazy |
| SQLite (`SQLiteOpenHelper`) | tabulka objednávek, SQL se píše ručně |
| **Room** | doporučuje ho Google – vrstva nad SQLite (`@Entity`, `@Dao`, `@Database`), SQL dotazy se kontrolují už při překladu |
| Firebase Firestore / vlastní server | když objednávky musí vidět i obchod nebo se mají synchronizovat mezi zařízeními |

Pro tuhle aplikaci by asi nejvíc dávalo smysl **Room**: tabulka `orders` (nůž, výbava, cena, datum),
po stisku **Objednat** by se objednávka uložila a šla by zobrazit historie objednávek.

---

## Úkol 007 – Fragmenty

Postup a commity: issue [#7](https://github.com/tomaslansky/github-tl-pma-2026/issues/7).

### MyApp007aFragments

Podle [wiki 007](https://github.com/zizanek/github-tz-pma-2026/wiki/007-%E2%80%90-Fragmenty) – nahoře dvě tlačítka,
pod nimi `FragmentContainerView`. Každé tlačítko přes `supportFragmentManager.beginTransaction().replace(...)`
vloží do kontejneru jiný fragment (`FragmentA` / `FragmentB`, rozlišené barvou pozadí).

| Fragment A | Fragment B |
|:---:|:---:|
| <img src="MyApp007aFragments/screenshots/fragment_a.png" width="240" alt="Fragment A"> | <img src="MyApp007aFragments/screenshots/fragment_b.png" width="240" alt="Fragment B"> |

### MyApp007bFragmentsExample1 – Katalog nožů CS2

Vlastní nápad, navazuje na téma z úkolů 004 a 005 (nože z CS2, skin Fade).
Jedna `MainActivity` a v ní se střídají tři fragmenty, menu dole (**Nože** / **Info**) je pořád vidět.

| Seznam | Detail | Info |
|:---:|:---:|:---:|
| <img src="MyApp007bFragmentsExample1/screenshots/seznam.png" width="240" alt="Seznam nožů"> | <img src="MyApp007bFragmentsExample1/screenshots/detail.png" width="240" alt="Detail nože"> | <img src="MyApp007bFragmentsExample1/screenshots/info.png" width="240" alt="Informace"> |

- **KnivesFragment** – `ListView` s noži a cenami (`ArrayAdapter`). Kliknutí zavolá `showDetail(position)` v aktivitě.
- **DetailFragment** – obrázek, název, cena a popis nože. Pozici nože dostane v `arguments` (`Bundle`),
  takže se vybraný nůž zachová i po otočení displeje.
- **InfoFragment** – pár vět o skinu Fade a o aplikaci.
- Detail se otevírá s `addToBackStack(null)` – systémové **Zpět** i tlačítko **Zpět na seznam**
  (`popBackStack()`) vrátí seznam. Přepnutí z menu historii vymaže, aby se Zpět nevracelo do starého detailu.
- Ve fragmentech je ViewBinding (`_binding` se v `onDestroyView` nuluje).

---

## Úkol 008 – Ukládání dat (SharedPreferences vs. DataStore)

Postup a commity: issue [#8](https://github.com/tomaslansky/github-tl-pma-2026/issues/8).

Obě aplikace mají stejné UI: jedna `MainActivity`, nahoře tlačítka **Dashboard** / **Nastavení**
a pod nimi se střídají dva fragmenty. Dashboard vypíše uloženou přezdívku a Hardcore režim,
v Nastavení je formulář (přezdívka, přepínač), tlačítko Uložit a načítací kolečko.

- **MyApp008aSharedPref** – data se ukládají přes `SharedPreferences` a `commit()` přímo na hlavním vlákně,
  před tím `Thread.sleep(3000)` jako simulace pomalé práce. Aplikace na tu dobu úplně zamrzne, pak se ukáže **Toast**.
- **MyApp008bDataStore** – ukládání je v `viewLifecycleOwner.lifecycleScope.launch`, místo `Thread.sleep`
  je `delay(3000)` a zápis přes `dataStore.edit { }`. Kolečko se točí a po uložení se ukáže **Snackbar** s tlačítkem **Zpět**.

**Navazující úkol:** pod kolečkem je tlačítko **Klikni** s počítadlem, které s ukládáním nijak nesouvisí.
Ve verzi A během ukládání na kliknutí nereaguje (kliky se zpracují až po skončení `Thread.sleep`),
ve verzi B počítadlo jde nahoru hned, i když se ukládá.

| A – SharedPreferences (3 kliky, počítadlo stojí) | B – DataStore (5 kliků během ukládání) |
|:---:|:---:|
| <img src="MyApp008aSharedPref/screenshots/zaseknuti.png" width="240" alt="Zaseknutá aplikace"> | <img src="MyApp008bDataStore/screenshots/ukladani.png" width="240" alt="Počítadlo běží během ukládání"> |

---

## Úkol 009 – Aplikace využívající Room DB

Postup a commity: issue [#9](https://github.com/tomaslansky/github-tl-pma-2026/issues/9).

Poznámkovník **MyNoteHub** podle wiki 009a–009i. Poznámky se ukládají do databáze přes **Room 3**
(`Note` = entita, `NoteDao` = dotazy, `NoteHubDatabase` + `NoteHubDatabaseInstance` = singleton databáze).

- **CRUD** – přidání (`AddNoteActivity`), seznam v `RecyclerView` (`MainActivity` + `NoteAdapter`),
  editace (`EditNoteActivity`, nahoře ID poznámky) a smazání s potvrzovacím dialogem.
- **Migrace 1 → 2** – nové sloupce `createdAt` (datum vytvoření) a `category` (kategorie ze Spinneru).
  V Room 3 dostane migrace `SQLiteConnection` místo `SupportSQLiteDatabase` z wiki.
- **Migrace 2 → 3** – nový sloupec `tag` (štítek), zadává se textovým polem při přidání i editaci.
- **Vyhledávání a filtr** – `SearchView` hledá v názvu a obsahu, pod ním dva Spinnery filtrují podle
  kategorie a štítku. Všechno řeší jeden dotaz `filterNotes(search, category, tag)` v DAO,
  seznam štítků ve filtru se plní z databáze (`SELECT DISTINCT tag`).
- **Dvě jazykové verze** – výchozí angličtina (`values/strings.xml`) a čeština (`values-cs/strings.xml`).
  Kategorie se do databáze ukládají pořád stejně, přeložený je jen popisek (pole `note_categories`).

| Seznam s filtrem podle štítku | Přidání poznámky | Anglická verze |
|:---:|:---:|:---:|
| <img src="MyApp009aMyNoteHub/screenshots/seznam.png" width="240" alt="Seznam poznámek s filtrem"> | <img src="MyApp009aMyNoteHub/screenshots/pridani.png" width="240" alt="Přidání poznámky se štítkem"> | <img src="MyApp009aMyNoteHub/screenshots/seznam_en.png" width="240" alt="Seznam v angličtině"> |
