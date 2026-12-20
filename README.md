# Лаб 16: Эцсийн нэгтгэсэн даалгавар

F.CSA313 Программ хангамжийн чанарын баталгаа ба тест (2026 намар)

- Нэр: Г. Тэмүүжин
- Оюутны код: B232270020
- Репо: https://github.com/TemuujinMUST/lab16-sqat

## java -version
```
java version "17" 2021-09-14 LTS
Java(TM) SE Runtime Environment (build 17+35-LTS-2724)
Java HotSpot(TM) 64-Bit Server VM (build 17+35-LTS-2724, mixed mode, sharing)
```

## mvn -version
```
Apache Maven 3.9.10 (5f519b97e944483d878815739f519b2eade0a91d)
Maven home: /opt/homebrew/Cellar/maven/3.9.10/libexec
Java version: 17, vendor: Oracle Corporation, runtime: /Library/Java/JavaVirtualMachines/jdk-17.jdk/Contents/Home
Default locale: en_MN, platform encoding: UTF-8
OS name: "mac os x", version: "26.6", arch: "aarch64", family: "mac"
```

(`results/versions.txt`-ийн гаралт.)

---

## Алхам 1: Эхлэлийн байдал

Кино театрын тасалбарын үнийн логик (`TicketPricing`): спецификаци нь Javadoc-д бичигдсэн, харин хэрэгжүүлэлтэд
хэд хэдэн алдаа нуугдсан.

### Файлууд

| Файл | Агуулга |
|---|---|
| `results/versions.txt` | `java -version`, `mvn -version` |
| `results/mvn-verify-start.txt` | Starter дээрх `mvn -B clean verify` |
| `results/jacoco-start.csv` | Starter-ын JaCoCo хамралт |
| `results/pit-start.txt` | Starter дээрх PIT |

### Тоон дүн

| Үзүүлэлт | Утга | Эх сурвалж |
|---|---|---|
| Тест | **8 run, 0 failures**, BUILD SUCCESS | `mvn-verify-start.txt` |
| Мөрийн хамралт | **18/18 (100%)**, `LINE_MISSED = 0` | `jacoco-start.csv` |
| Салаа хамралт | 15/16 | `jacoco-start.csv` |
| Mutation score | **Generated 31 mutations Killed 23 (74%)**, NO_COVERAGE 0 | `pit-start.txt` |

Мөрийн хамралт 100%, бүх тест ногоон байсан ч код спецификациас 3 газар зөрдөг (доорх алдааны хүснэгт).
Хамралт нь мөр ажилласныг л харуулдаг, үр дүн зөв эсэхийг шалгадаггүй. 8 амьд мутант үүнийг аль хэдийн
анхааруулж байсан.

---

## Хэсэг 1: Тест дизайн (кодоос ӨМНӨ)

Бөглөсөн хүснэгтүүд: [test-design.md](test-design.md). Хүлээгдэх утга бүрийг зөвхөн Javadoc-ийн спецификациас тооцсон.

| Хэсэг | Агуулга | Тоо |
|---|---|---|
| EP: `basePrice` | E1 age < 0, E2 0–5, E3 6–17, E4 18–64, E5 65–120, E6 age > 120 | 6 анги |
| EP: `finalPrice` | F1 weekday, F2 weekend (+20%), F3 groupSize < 1, F4 1–9, F5 >= 10 (−15%), F6 хүчингүй нас | 6 анги |
| Decision table | weekend × groupSize × насны ангилал (жишээ нь том хүн + weekend + 10 хүн = 10200) | 4 × 4 |
| BVA | -1/0, 5/6, 17/18, 64/65, 120/121, groupSize 0/1, 9/10, weekend false/true, weekend × groupSize 10 | 9 зааг |
| Тестийн төлөвлөгөө | T1–T30, мөр бүр EP/BVA эх сурвалжтай | 30 тест |

Дизайныг тестээс ӨМНӨ тусдаа commit-оор оруулсан: `54f9245 docs: test design (EP + BVA) before tests`
(`git log`-оор шалгаж болно).

---

## Хэсэг 2: Репо + хамгаалагдсан main

Ruleset (Settings → Rules → Rulesets, Target: `main`):

| Тохиргоо | Утга |
|---|---|
| Require a pull request before merging | Идэвхтэй, Required approvals 0 (ганцаарчилсан ажил) |
| Require status checks to pass | `build` |
| Block force pushes | Идэвхтэй |
| Bypass list | Хоосон |

Шалгалт: `main` руу шууд push хийхийг оролдсон → татгалзсан (`results/direct-push-rejected.txt`,
commit `ddc8666`):

```
remote: - Changes must be made through a pull request.
remote: - Required status check "build" is expected.
 ! [remote rejected] main -> main (push declined due to repository rule violations)
```

---

## Хэсэг 3: PR #1: тестүүд алдааг илчилнэ

### Нэмсэн тестүүд (`TicketPricingTest.java`)

Эхлэлийн 8 тестийг регресс болгож хэвээр үлдээсэн. Төлөвлөгөөний T1–T30-ыг 4 `@ParameterizedTest` болгосон:

| Метод | Төлөвлөгөөний ID | Эх сурвалж | Тохиолдол |
|---|---|---|---|
| `basePriceAtBoundaries` | T2–T9 | `@CsvSource` (age, expected) | 8 |
| `basePriceRejectsInvalidAge` | T1, T10, T11 | `@ValueSource` (-1, 121, 200) | 3 |
| `finalPriceMatchesSpec` | T12, T15–T28 | `@CsvSource` (age, weekend, groupSize, expected) | 15 |
| `finalPriceRejectsInvalidInput` | T13, T14, T29, T30 | `@CsvSource` (age, weekend, groupSize) | 4 |
| **Нийт** | | 8 starter + 30 шинэ | **38** |

Checkstyle тестийн кодыг ч шалгадаг. Метод бүрийн нэр camelCase: `You have 0 Checkstyle violations`.

### Улаан ажиллуулалт (`results/mvn-test-red.txt`)

`mvn -B test` → **Tests run: 38, Failures: 10, Errors: 0**, BUILD FAILURE.

### Унасан тест бүр → алдаа

| # | Тест (`[n]` = `@CsvSource`-ийн мөр) | Дуудлага | Гаралт | Алдаа |
|---|---|---|---|---|
| 1 | `basePriceAtBoundaries[3]` (T4) | `basePrice(6)` | `expected: <5000> but was: <0>` | 1 |
| 2 | `basePriceAtBoundaries[7]` (T8) | `basePrice(65)` | `expected: <4000> but was: <10000>` | 2 |
| 3 | `finalPriceMatchesSpec[15]` (T28) | `finalPrice(65, false, 1)` | `expected: <4000> but was: <10000>` | 2 |
| 4 | `finalPriceMatchesSpec[2]` (T15) | `finalPrice(30, true, 1)` | `expected: <12000> but was: <10500>` | 3 |
| 5 | `finalPriceMatchesSpec[3]` (T16) | `finalPrice(12, true, 1)` | `expected: <6000> but was: <5250>` | 3 |
| 6 | `finalPriceMatchesSpec[4]` (T17) | `finalPrice(70, true, 1)` | `expected: <4800> but was: <4200>` | 3 |
| 7 | `finalPriceMatchesSpec[9]` (T22) | `finalPrice(30, true, 9)` | `expected: <12000> but was: <10500>` | 3 |
| 8 | `finalPriceMatchesSpec[10]` (T23) | `finalPrice(30, true, 10)` | `expected: <10200> but was: <8925>` | 3 |
| 9 | `finalPriceMatchesSpec[11]` (T24) | `finalPrice(12, true, 10)` | `expected: <5100> but was: <4462>` | 3 |
| 10 | `finalPriceMatchesSpec[12]` (T25) | `finalPrice(70, true, 10)` | `expected: <4080> but was: <3570>` | 3 |

**Дүн:** 10 унасан тест = кодын **3 өөр байрлал** дахь 3 алдаа (1 + 2 + 7). Унасан тестийн тоо ≠ алдааны тоо.

### Алдааны хүснэгт

| Алдаа № | Мөр/код (`TicketPricing.java`) | Спецификаци юу гэдэг | Тест яаж барив (`results/mvn-test-red.txt`) | Төрөл |
|---|---|---|---|---|
| 1 | 36: `if (age <= 6)` | 0-5 нас → 0, **6-17 нас → 5000** (6 нь хүүхдийн ангид) | `basePriceAtBoundaries[3]` (age = 6): `expected: <5000> but was: <0>` | Зааг (off-by-one, BVA 5/6) |
| 2 | 42: `if (age > 65)` | **65-120 нас → 4000** (65 нь ахмадын ангид) | `basePriceAtBoundaries[7]` (age = 65): `expected: <4000> but was: <10000>`; `finalPriceMatchesSpec[15]`: мөн адил | Зааг (`>` ба `>=` андуурсан, BVA 64/65) |
| 3 | 55: `price = price + price / 20;` | weekend үнэн бол суурь үнэ дээр **20%** нэмэгдэл (`price / 20` = 5%) | `finalPriceMatchesSpec[2]` (30, true, 1): `expected: <12000> but was: <10500>`; нийт 7 тест | Тогтмол (буруу хувь/хуваагч) |

### Starter-ын тестүүд яагаад барьсангүй

| Алдаа | Хамгийн ойрын starter тест | Яагаад ногоон байсан |
|---|---|---|
| 1 (нас 6) | `toddlerFree` (3), `childPrice` (12) | Ангийн дундах утга, 5/6 заагийг шалгаагүй |
| 2 (нас 65) | `adultPrice` (30), `seniorPrice` (70) | Ангийн дундах утга, 64/65 заагийг шалгаагүй |
| 3 (20%) | `weekendCostsMore` | Сул assert: `10500 > 10000` үнэн. Зөвхөн чиглэлийг шалгаж, хэмжээг шалгадаггүй (Лаб 11) |

`groupDiscountWeekday` (8500) нь weekend-гүй тул алдаа 3-ын замаар ороогүй.

### Засвар: алдаа бүрд нэг commit, зөвхөн `src/main`

| Алдаа | Commit | Өөрчлөлт (`TicketPricing.java`) | Дараах `mvn -B test` |
|---|---|---|---|
| 1 | `9b829cb fix: bug 1 - age 6 belongs to child class (age <= 5)` | 36: `age <= 6` → `age <= 5` | 38 run, **9** failures |
| 2 | `e8ffbdb fix: bug 2 - age 65 belongs to senior class (age >= 65)` | 42: `age > 65` → `age >= 65` | 38 run, **7** failures |
| 3 | `baf4989 fix: bug 3 - weekend surcharge is 20% (price * 120 / 100)` | 55: `price + price / 20` → `price * 120 / 100` | 38 run, **0** failures |

Тестийг нэг ч өөрчлөөгүй: хүлээгдэх утгууд спецификациас тооцоологдсон тул кодыг л засав. Алдаа 3-ын засварт
`price * 120 / 100` хэлбэрийг сонгосон нь спецификацийн «20% нэмэгдэл»-тэй шууд таарч, дараагийн мөрийн
`price * 85 / 100` хөнгөлөлттэй ижил хэлбэртэй. Суурь үнэ бүр (0, 4000, 5000, 10000) 100-д хуваагддаг тул int
тооцоонд тайралт гарахгүй.

### Ногоон ажиллуулалт (`results/mvn-verify-fixed.txt`)

`mvn -B clean verify` → бүх гурван хаалга давсан:

| Хаалга | Үр дүн |
|---|---|
| 1. Checkstyle | `You have 0 Checkstyle violations.` |
| 2. Тест | **Tests run: 38, Failures: 0, Errors: 0** |
| 3. JaCoCo (мөр >= 80%) | `All coverage checks have been met.` Мөр 18/18 (100%), салаа **16/16** (эхэнд 15/16) |
| Нийт | **BUILD SUCCESS** |

PR #1-ийн Checks түүхэнд CI улаан (тест commit) → ногоон (алдаа 3-ын засвар) болсон нь үлдсэн.

---

## Хэсэг 4: PR #2: mutation score (PIT)

### Файлууд

| Файл | Агуулга |
|---|---|
| `results/pit-before.txt` | PR #1 merge хийсний дараа, `feature/mutation` дээр PIT (`STRONGER` mutator, `pom.xml`-ийн тохиргоо) |
| `results/pit-after.txt` | Шинжилгээний дараах давтан ажиллуулалт, ижил команд |
| `results/pit-all-mutators.txt` | Нэмэлт шалгалт: `-Dmutators=ALL` (PIT-ийн бүх mutator) |

### Score: өмнө / дараа

| Ажиллуулалт | Тест | Generated | Killed | Survived | Score |
|---|---|---|---|---|---|
| Starter (`pit-start.txt`) | 8 starter | 31 | 23 | 8 | **74%** |
| PR #1-ийн дараа (`pit-before.txt`) | 38 | 31 | 31 | 0 | **100%** |
| Дахин ажиллуулсан (`pit-after.txt`) | 38 | 31 | 31 | 0 | **100%** |
| Бүх mutator (`pit-all-mutators.txt`) | 38 | 57 | 57 | 0 | **100%** |

`pit-before.txt` ба `pit-after.txt`: `>> Generated 31 mutations Killed 31 (100%)`, `Mutations with no coverage 0`.

### Яагаад шинэ тест нэмээгүй вэ

`pit-before.txt`-д амьд мутант **0** тул алах мутант үлдээгүй. Илүү хүчтэй `ALL` mutator-ийн багцаар (57
мутант) шалгахад ч бүгд үхсэн. Тиймээс энэ PR-д шинэ тест нэмэхгүй, харин starter-ын 8 амьд мутантыг PR #1-ийн
аль тест алсныг PIT-ийн `fullMutationMatrix`-аар тогтоож доор баримтжууллаа. Мутант алахгүй тест нэмбэл зөвхөн
тестийн тоо өснө, тестийн хүч өсөхгүй.

### Starter-ын 8 амьд мутант → PR #1-ийн аль тест алсан

Мөрийн дугаар `TicketPricing.java`-гийнх. `[n]` = `@CsvSource` / `@ValueSource`-ийн мөр.

| # | Мөр | Мутант (PIT) | Starter яагаад алаагүй | Алсан тест (PR #1) |
|---|---|---|---|---|
| 1 | 33 | `age < 0` → `age <= 0` (conditional boundary) | 0 насыг шалгаагүй | `basePriceAtBoundaries[1]` (age 0, T2) |
| 2 | 33 | `age > 120` → `age >= 120` (conditional boundary) | 120 насыг шалгаагүй | `basePriceAtBoundaries[8]` (age 120, T9) |
| 3 | 33 | `age > 120` нөхцөлийг устгасан (replaced with false) | 120-оос дээш насыг шалгаагүй, зөвхөн -1 | `basePriceRejectsInvalidAge[2]`, `[3]` (121, 200: T10, T11), `finalPriceRejectsInvalidInput[4]` (T30) |
| 4 | 36 | `age <= 5` → `age < 5` (conditional boundary) | 5/6 заагийг шалгаагүй | `basePriceAtBoundaries[2]` (age 5, T3), `finalPriceMatchesSpec[14]` (T27) |
| 5 | 39 | `age <= 17` → `age < 17` (conditional boundary) | 17/18 заагийг шалгаагүй | `basePriceAtBoundaries[4]` (age 17, T5) |
| 6 | 42 | `age >= 65` → `age > 65` (conditional boundary) | 64/65 заагийг шалгаагүй | `basePriceAtBoundaries[7]` (age 65, T8), `finalPriceMatchesSpec[15]` (T28) |
| 7 | 55 | weekend мөрийн `/` → `*` (Replaced integer division with multiplication) | `weekendCostsMore` зөвхөн `>`-ийг шалгадаг: аливаа өсөлт тэнцэнэ | `finalPriceMatchesSpec[2]`, `[3]`, `[4]`, `[9]`–`[12]` (weekend-тэй 7 тест: T15–T17, T22–T25) |
| 8 | 57 | `groupSize >= 10` → `true` (нөхцөлийг устгасан) | groupSize < 10-тай `finalPrice`-ийн яг утгыг шалгаагүй | `finalPriceMatchesSpec[1]` (30, false, 1 → 10000, T12), `[6]` (groupSize 9, T19) г.м. |

Мутант 4, 6, 7 нь starter-ын кодын яг **алдаа 1, 2, 3-ын мөр** дээр амьд үлдсэн байсан (тухайн үед `age <= 6`,
`age > 65`, `price / 20`). Тухайн мөрийн `<` ба `<=`-ийг ялгах тест байхгүй гэдэг нь off-by-one алдаа нуугдах
боломжтой гэсэн үг. Тиймээс starter-ын 74% score нь алдаа хаана байгааг аль хэдийн зааж байсан, харин 100%
мөрийн хамралт юу ч заагаагүй.

### Хязгаарлалт

Спецификаци «нэмэгдлийн ДАРААХ үнээс хөнгөлөлт» гэдэг ч суурь үнэ бүр 100-д хуваагддаг тул
`(P × 120 / 100) × 85 / 100` ба `(P × 85 / 100) × 120 / 100` ижил үр дүн өгнө. Энэ дарааллыг ямар ч тест
(болон PIT-ийн мутант) ялгаж чадахгүй: одоогийн оролтын огторгуйд хоёр хувилбар нь эквивалент.

---

## PR-ууд ба review

| PR | Branch | Агуулга | CI | Merge |
|---|---|---|---|---|
| #1 | `feature/spec-tests` | Тест дизайн, спецификацийн 30 тест, 3 алдааны засвар | Улаан (`95d9977`) → ногоон (`baf4989`) | `320ba0f` (merge commit) |
| #2 | `feature/mutation` | PIT өмнө/дараа, амьд мутантын шинжилгээ | Ногоон | `c2531cc` (merge commit) |
| #3 | `docs/final-readme` | README-ийн дүгнэлт | Ногоон | merge commit |

Self-review: PR #1 дээр `review-checklist.md`-ийн 1. Зөв байдал, 2. Тестүүд, 3. Уншигдах байдал чиглэлээр 3 inline
сэтгэгдэл бичсэн. Commit-уудын түүхийг хадгалахын тулд бүх PR-ыг squash биш «Create a merge commit»-оор нэгтгэж,
branch-уудыг устгаагүй.

---

## Дүгнэлт

BVA нь алдаа 1 ба 2-ыг барьсан: тэдгээр нь яг ангийн ирмэг дээр (6 ба 65 нас) нуугдсан off-by-one алдаа байсан
тул зөвхөн зааг утгын тест (T4, T8) л тэднийг илрүүлэх боломжтой байв. Алдаа 3-ыг (5% нэмэгдэл) EP болон
weekend × groupSize decision table барьсан: хүлээгдэх утгыг спецификациас яг тооцсон тул `12000`-ын оронд `10500`
гарсныг шууд харсан. Starter-ын 8 тест юу ч олоогүйн шалтгаан нь тэд ангийн дундах утгуудыг (3, 12, 30, 70 нас)
сонгосон, тэнд алдаатай ба зөв код ижил үр дүн өгдөг, мөн `weekendCostsMore` зөвхөн «үнэ өссөн эсэх»-ийг
шалгаж, хэр хэмжээгээр өссөнийг шалгаагүй. Starter 100% мөрийн хамралттай байсан ч 3 алдаатай байсан нь хамралт
зөвхөн мөр ажилласныг хэмждэг, үр дүн зөв эсэхийг хэмждэггүйг харуулсан. Харин mutation score (74%, 8 амьд
мутант) нь тестийн сул талыг зөв зааж байсан: амьд мутантуудын 3 нь яг алдаа 1, 2, 3-ын мөр дээр байв. PR #1-ийн
дараа мөрийн хамралт 100% хэвээр байхад mutation score 74%-иас 100% (31/31, `ALL` mutator-оор 57/57) болсон нь
тестийн тоо биш, хүч нь өссөнийг илтгэнэ. Гэхдээ 100% score ч бүх зүйлийг батлахгүй: нэмэгдэл ба хөнгөлөлтийн
дарааллыг ямар ч тест ялгаж чадахгүй хэвээр үлдсэн, тиймээс эцсийн «үнэний эх сурвалж» нь хэмжүүр биш,
спецификаци юм. Бодит ажилд энэ урсгалыг ингэж хэрэглэнэ: спецификациас EP/BVA хүснэгтийг кодоос өмнө гаргаж
review хийлгэх, алдааг эхлээд улаан тестээр баримтжуулаад дараа нь тусдаа commit-оор засах. Branch protection ба
заавал ногоон CI нь шалгагдаагүй кодыг main руу орохоос сэргийлж, улаанаас ногоон болсон түүхийг аудит хийх
боломжтой үлдээдэг. Хамралтыг CI-д доод босго болгон, PIT-ийг тестийн хүчийг шалгах, сул assert олох хэрэгсэл
болгон тогтмол ажиллуулах нь зөв.

---

## Ажиллуулах

```bash
mvn -B verify                                                  # 3 хаалга: checkstyle + тест + хамралт (>= 80%)
mvn -B test-compile org.pitest:pitest-maven:mutationCoverage   # тайлан: target/pit-reports/index.html
```

PIT-ийг заавал `test-compile`-тэй, бүх тест ногоон үед ажиллуулна.
