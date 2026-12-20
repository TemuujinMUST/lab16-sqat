package mn.edu.must.sqat;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;
import org.junit.jupiter.params.provider.ValueSource;

/**
 * ЭХЛЭЛИЙН тестүүд — ангиудын ДУНДААС авсан "аюулгүй" утгууд.
 *
 * <p>Эдгээр бүгд ногоон. Гэхдээ Лаб 9, 11-ийн сургамжийг сана:
 * хамралт өндөр, тест ногоон байлаа гээд код зөв гэсэн үг БИШ.
 * Таны ажил: спецификациас ЗААГ утгын тестүүд нэмж зөрүүг илрүүлэх.</p>
 */
class TicketPricingTest {

    private final TicketPricing tp = new TicketPricing();

    @Test
    @DisplayName("basePrice: багачууд (3 нас) үнэгүй")
    void toddlerFree() {
        assertEquals(0, tp.basePrice(3));
    }

    @Test
    @DisplayName("basePrice: хүүхэд (12 нас) 5000")
    void childPrice() {
        assertEquals(5000, tp.basePrice(12));
    }

    @Test
    @DisplayName("basePrice: том хүн (30 нас) 10000")
    void adultPrice() {
        assertEquals(10000, tp.basePrice(30));
    }

    @Test
    @DisplayName("basePrice: ахмад (70 нас) 4000")
    void seniorPrice() {
        assertEquals(4000, tp.basePrice(70));
    }

    @Test
    @DisplayName("basePrice: сөрөг нас exception")
    void negativeAgeThrows() {
        assertThrows(IllegalArgumentException.class, () -> tp.basePrice(-1));
    }

    @Test
    @DisplayName("finalPrice: groupSize 0 exception")
    void zeroGroupThrows() {
        assertThrows(IllegalArgumentException.class, () -> tp.finalPrice(30, false, 0));
    }

    @Test
    @DisplayName("finalPrice: амралтын өдөр үнэ нэмэгддэг (СУЛ тест!)")
    void weekendCostsMore() {
        // Лаб 11-ийн 'сул assert'-ын жишээ: чиглэлийг л шалгаж байна, ХЭМЖЭЭГ биш.
        // Спецификаци яг хэд гэж хэлж байгааг тестээр шалгах нь ТАНЫ даалгавар.
        assertTrue(tp.finalPrice(30, true, 1) > tp.finalPrice(30, false, 1));
    }

    @Test
    @DisplayName("finalPrice: 10 хүний бүлэг, энгийн өдөр 8500")
    void groupDiscountWeekday() {
        assertEquals(8500, tp.finalPrice(30, false, 10));
    }

    // ------------------------------------------------------------------
    // СПЕЦИФИКАЦИЙН тестүүд (test-design.md, Хэсэг 3-ын төлөвлөгөө T1-T30).
    // Хүлээгдэх утга бүрийг Javadoc-ийн спецификациас тооцсон — кодоос БИШ.
    // ------------------------------------------------------------------

    /** T2-T9: ангиудын ЗААГ утгууд (BVA) — анги бүрийн min ба max. */
    @ParameterizedTest(name = "basePrice({0}) = {1}")
    @CsvSource({
        "0,   0",      // T2  E2 min
        "5,   0",      // T3  E2 max  (5/6 зааг)
        "6,   5000",   // T4  E3 min  (5/6 зааг)
        "17,  5000",   // T5  E3 max  (17/18 зааг)
        "18,  10000",  // T6  E4 min  (17/18 зааг)
        "64,  10000",  // T7  E4 max  (64/65 зааг)
        "65,  4000",   // T8  E5 min  (64/65 зааг)
        "120, 4000"    // T9  E5 max  (120/121 зааг)
    })
    @DisplayName("basePrice: насны ангиудын зааг утгууд")
    void basePriceAtBoundaries(int age, int expected) {
        assertEquals(expected, tp.basePrice(age));
    }

    /** T1, T10, T11: хүчингүй нас (E1, E6) — зааг ба төлөөлөгч утга. */
    @ParameterizedTest(name = "basePrice({0}) -> IllegalArgumentException")
    @ValueSource(ints = {-1, 121, 200})
    @DisplayName("basePrice: 0-120-аас гадуурх нас exception")
    void basePriceRejectsInvalidAge(int age) {
        assertThrows(IllegalArgumentException.class, () -> tp.basePrice(age));
    }

    /** T12, T15-T28: weekend нэмэгдэл (яг 20%) ба бүлгийн хөнгөлөлт (15%, нэмэгдлийн дараа). */
    @ParameterizedTest(name = "finalPrice({0}, {1}, {2}) = {3}")
    @CsvSource({
        "30,  false, 1,  10000",  // T12 F1 + F4 min (groupSize 0/1 зааг)
        "30,  true,  1,  12000",  // T15 F2: 10000 * 1.20
        "12,  true,  1,  6000",   // T16 F2 + хүүхэд: 5000 * 1.20
        "70,  true,  1,  4800",   // T17 F2 + ахмад: 4000 * 1.20
        "3,   true,  1,  0",      // T18 F2 + багачууд: 0 * 1.20
        "30,  false, 9,  10000",  // T19 F4 max (9/10 зааг)
        "30,  false, 10, 8500",   // T20 F5 min (9/10 зааг)
        "30,  false, 50, 8500",   // T21 F5 төлөөлөгч утга
        "30,  true,  9,  12000",  // T22 F2 + F4 max: зөвхөн нэмэгдэл
        "30,  true,  10, 10200",  // T23 F2 + F5: 12000 * 0.85
        "12,  true,  10, 5100",   // T24 F2 + F5 + хүүхэд: 6000 * 0.85
        "70,  true,  10, 4080",   // T25 F2 + F5 + ахмад: 4800 * 0.85
        "12,  false, 10, 4250",   // T26 F1 + F5 + хүүхэд: 5000 * 0.85
        "5,   false, 1,  0",      // T27 5/6 зааг finalPrice-аар
        "65,  false, 1,  4000"    // T28 64/65 зааг finalPrice-аар
    })
    @DisplayName("finalPrice: weekend ба groupSize-ийн хослол")
    void finalPriceMatchesSpec(int age, boolean weekend, int groupSize, int expected) {
        assertEquals(expected, tp.finalPrice(age, weekend, groupSize));
    }

    /** T13, T14, T29, T30: хүчингүй groupSize (F3) ба хүчингүй нас (F6). */
    @ParameterizedTest(name = "finalPrice({0}, {1}, {2}) -> IllegalArgumentException")
    @CsvSource({
        "30,  false, 0",   // T13 F3 max (0/1 зааг)
        "30,  false, -5",  // T14 F3 төлөөлөгч утга
        "-1,  false, 1",   // T29 F6 + E1
        "121, true,  10"   // T30 F6 + E6
    })
    @DisplayName("finalPrice: хүчингүй groupSize эсвэл нас exception")
    void finalPriceRejectsInvalidInput(int age, boolean weekend, int groupSize) {
        assertThrows(IllegalArgumentException.class, () -> tp.finalPrice(age, weekend, groupSize));
    }
}
