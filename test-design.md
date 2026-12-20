# Лаб 16 — Тест дизайны хүснэгт (Хэсэг 1)

Тест БИЧИХЭЭС ӨМНӨ энэ хүснэгтийг бөглө. Спецификаци — TicketPricing.java-гийн Javadoc.

## 1. Equivalence partitioning — ангиуд

basePrice(age)-ийн оролтын огторгуйг ангиудад хуваа (эхний хоёрыг жишээ болгож бөглөв):

| № | Анги | Муж | Хүлээгдэх үр дүн |
|---|------|-----|------------------|
| E1 | Хүчингүй доод | age < 0 | IllegalArgumentException |
| E2 | Багачууд | 0 <= age <= 5 | 0 |
| E3 | Хүүхэд | 6 <= age <= 17 | 5000 |
| E4 | Том хүн | 18 <= age <= 64 | 10000 |
| E5 | Ахмад | 65 <= age <= 120 | 4000 |
| E6 | Хүчингүй дээд | age > 120 | IllegalArgumentException |

finalPrice-ийн нэмэлт хэмжигдэхүүнүүд (weekend, groupSize) мөн адил:

| № | Анги | Муж/утга | Хүлээгдэх нөлөө |
|---|------|----------|-----------------|
| F1 | Энгийн өдөр | weekend = false | Нэмэгдэлгүй: үнэ = basePrice(age) |
| F2 | Амралтын өдөр | weekend = true | Суурь үнэ дээр 20% нэмэгдэл: үнэ = basePrice × 120 / 100 |
| F3 | Хүчингүй бүлэг | groupSize < 1 | IllegalArgumentException |
| F4 | Жижиг бүлэг / ганц хүн | 1 <= groupSize <= 9 | Хөнгөлөлтгүй |
| F5 | Том бүлэг | groupSize >= 10 | Нэмэгдлийн ДАРААХ үнээс 15% хөнгөлөлт: үнэ × 85 / 100 |
| F6 | Хүчингүй нас (finalPrice-аар) | age ∈ E1 эсвэл E6, groupSize хүчинтэй | IllegalArgumentException (basePrice-аас дамжина) |

weekend × groupSize хослол (decision table, суурь үнэ P = basePrice(age)):

| weekend | groupSize | Томьёо | Том хүн (P = 10000) | Хүүхэд (P = 5000) | Ахмад (P = 4000) | Багачууд (P = 0) |
|---------|-----------|--------|---------------------|-------------------|------------------|------------------|
| false | 1–9 | P | 10000 | 5000 | 4000 | 0 |
| true | 1–9 | P × 120 / 100 | 12000 | 6000 | 4800 | 0 |
| false | >= 10 | P × 85 / 100 | 8500 | 4250 | 3400 | 0 |
| true | >= 10 | (P × 120 / 100) × 85 / 100 | 10200 | 5100 | 4080 | 0 |

Тэмдэглэл: спецификацийн бүх үнэ 100-д хуваагддаг тул int тооцоонд тайрах (truncation) алдагдал
гарахгүй — хүлээгдэх утгууд бүгд яг бүхэл тоо.

## 2. Boundary value analysis — зааг утгууд

Анги бүрийн ЗААГ ба түүний хоёр талын утгуудыг жагсаа (жишээ: E1/E2-ийн зааг = -1, 0):

| Зааг | Тестлэх утгууд | Яагаад |
|------|----------------|--------|
| -1 / 0 | -1, 0 | Хүчингүй/багачуудын зааг (E1 max, E2 min) |
| 5 / 6 | 5, 6 | Багачууд/хүүхдийн зааг (E2 max = 0, E3 min = 5000) |
| 17 / 18 | 17, 18 | Хүүхэд/том хүний зааг (E3 max = 5000, E4 min = 10000) |
| 64 / 65 | 64, 65 | Том хүн/ахмадын зааг (E4 max = 10000, E5 min = 4000) |
| 120 / 121 | 120, 121 | Ахмад/хүчингүй дээд зааг (E5 max = 4000, E6 min = exception) |
| groupSize 0 / 1 | 0, 1 | Хүчингүй/хүчинтэй бүлгийн зааг (F3 max, F4 min) |
| groupSize 9 / 10 | 9, 10 | Хөнгөлөлтгүй/хөнгөлөлттэй бүлгийн зааг (F4 max, F5 min) |
| weekend false / true | false, true | Boolean — хоёр утга хоёулаа зааг; нэмэгдлийн ХЭМЖЭЭГ (яг 20%) шалгана |
| weekend × groupSize 10 | (true, 10) | Нэмэгдэл ба хөнгөлөлт зэрэг үйлчлэх үед дараалал, томьёо зөв эсэх |

## 3. Тестийн төлөвлөгөө

Мөр бүр нэг JUnit тест болно:

| ID | Дуудлага | Хүлээгдэх үр дүн | EP/BVA эх |
|----|----------|------------------|-----------|
| T1 | basePrice(-1) | IllegalArgumentException | E1, BVA -1/0 |
| T2 | basePrice(0) | 0 | E2 зааг (min) |
| T3 | basePrice(5) | 0 | E2 зааг (max), BVA 5/6 |
| T4 | basePrice(6) | 5000 | E3 зааг (min), BVA 5/6 |
| T5 | basePrice(17) | 5000 | E3 зааг (max), BVA 17/18 |
| T6 | basePrice(18) | 10000 | E4 зааг (min), BVA 17/18 |
| T7 | basePrice(64) | 10000 | E4 зааг (max), BVA 64/65 |
| T8 | basePrice(65) | 4000 | E5 зааг (min), BVA 64/65 |
| T9 | basePrice(120) | 4000 | E5 зааг (max), BVA 120/121 |
| T10 | basePrice(121) | IllegalArgumentException | E6 зааг (min), BVA 120/121 |
| T11 | basePrice(200) | IllegalArgumentException | E6 төлөөлөгч утга |
| T12 | finalPrice(30, false, 1) | 10000 | F1 + F4 min, BVA groupSize 0/1 |
| T13 | finalPrice(30, false, 0) | IllegalArgumentException | F3 зааг (max), BVA groupSize 0/1 |
| T14 | finalPrice(30, false, -5) | IllegalArgumentException | F3 төлөөлөгч утга |
| T15 | finalPrice(30, true, 1) | 12000 | F2 — нэмэгдэл яг 20% |
| T16 | finalPrice(12, true, 1) | 6000 | F2 + E3 (хүүхэд) |
| T17 | finalPrice(70, true, 1) | 4800 | F2 + E5 (ахмад) |
| T18 | finalPrice(3, true, 1) | 0 | F2 + E2 (0-ийн 20% = 0) |
| T19 | finalPrice(30, false, 9) | 10000 | F4 зааг (max), BVA 9/10 |
| T20 | finalPrice(30, false, 10) | 8500 | F5 зааг (min), BVA 9/10 |
| T21 | finalPrice(30, false, 50) | 8500 | F5 төлөөлөгч утга (хөнгөлөлт 15%-иас өсөхгүй) |
| T22 | finalPrice(30, true, 9) | 12000 | F2 + F4 max — хөнгөлөлтгүй, зөвхөн нэмэгдэл |
| T23 | finalPrice(30, true, 10) | 10200 | F2 + F5 — нэмэгдлийн ДАРААХ үнээс 15% |
| T24 | finalPrice(12, true, 10) | 5100 | F2 + F5 + E3 |
| T25 | finalPrice(70, true, 10) | 4080 | F2 + F5 + E5 |
| T26 | finalPrice(12, false, 10) | 4250 | F1 + F5 + E3 |
| T27 | finalPrice(5, false, 1) | 0 | BVA 5/6, finalPrice basePrice-ийг ашиглаж буй эсэх |
| T28 | finalPrice(65, false, 1) | 4000 | BVA 64/65, finalPrice basePrice-ийг ашиглаж буй эсэх |
| T29 | finalPrice(-1, false, 1) | IllegalArgumentException | F6 + E1 |
| T30 | finalPrice(121, true, 10) | IllegalArgumentException | F6 + E6 |

JUnit-д хэрэгжүүлэх төлөвлөгөө: T2–T9 → нэг `@ParameterizedTest` + `@CsvSource` (age, expected);
T1, T10, T11 → exception-ий `@ParameterizedTest` + `@ValueSource`; T12, T15–T28 → `@CsvSource`
(age, weekend, groupSize, expected); T13, T14, T29, T30 → exception-ий `@ParameterizedTest`.
Эхлэлийн 8 тест регресс болж хэвээр үлдэнэ.

АНХААР: хүлээгдэх үр дүнг СПЕЦИФИКАЦИАС тооц — кодоос БИШ!
Код спецификациас зөрвөл тест улаан гарна — энэ бол алдаа олдлоо гэсэн үг (Лаб 14-ийн сургамж).
