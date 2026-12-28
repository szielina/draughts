package sz.warcaby.engine;

import org.junit.jupiter.api.Test;
import sz.warcaby.engine.Kolor;
import sz.warcaby.engine.Pozycja;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static sz.warcaby.engine.Util.log;

class BiciaPionkowTest {

    @Test
    void bialyBijeWPrawoWGore() {
        // białe {5}, czarne {10}
        // 5 -> 14 (przeskok przez 10), lądowania: {14}
        test(1 << 5, 1 << 10, 1 << 14);
    }

    @Test
    void bialyBijeWLewoWGore() {
        // białe {5}, czarne {9}
        // 5 -> 12 (przeskok przez 9), lądowania: {12}
        test(1 << 5, 1 << 9, 1 << 12);
    }

    @Test
    void bialyBijeZRzeduNieparzystego() {
        // białe {1}, czarne {5}
        // 1 -> 10 (przeskok przez 5), lądowania: {10}
        test(1 << 1, 1 << 5, 1 << 10);
    }

    @Test
    void bicieWPrawoZPrawejKrawedziNieIstnieje() {
        // białe {3}, czarne {7}
        // +9 dałoby 12 (zawinięcie przez krawędź), lądowania: {} (pusty zbiór)
        test(1 << 3, 1 << 7, 0);
    }

    @Test
    void bicieWLewoZLewejKrawedziNieIstnieje() {
        // białe {4}, czarne {8}
        // +7 dałoby 11 (zawinięcie przez krawędź), lądowania: {} (pusty zbiór)
        test(1 << 4, 1 << 8, 0);
    }

    @Test
    void zajetePoleZaPrzeciwnikiemBlokujeBicie() {
        // białe {1}, czarne {5, 10}
        // 10 zajęte, lądowania: {}
        test(1 << 1, 1 << 5 | 1 << 10, 0);
    }

    @Test
    void dodatkowyTest_4_9_13() {
        test(1 << 4, 1 << 9, 1 << 13);
    }
    @Test
    void dodatkowyTest_3_6_10() {
        test(1 << 3, 1 << 6, 1 << 10);
    }
    @Test
    void dodatkowyTest_7_12_0() {
        test(1 << 7, 1 << 12, 0);
    }
    @Test
    void dodatkowyTest_0_3_0() {
        test(1 , 1 << 3, 0);
    }

    @Test
    void bicieDoTyluBialyZParzystegoWLewo() {
        test(1 << 14,1 << 10,1 << 5);
    }

    @Test
    void bialyBijeWPrawoWDolZRzeduParzystego() {
        // białe {14}, czarne {11}
        // 14 -> 7 (przeskok przez 11), lądowania: {7}
        test(1 << 14, 1 << 11, 1 << 7);
    }

    @Test
    void bialyBijeWLewoWDolZRzeduNieparzystego() {
        // białe {9}, czarne {4}
        // 9 -> 0 (przeskok przez 4), lądowania: {0}
        test(1 << 9, 1 << 4, 1);
    }

    @Test
    void bialyBijeWPrawoWDolZRzeduNieparzystego() {
        // białe {9}, czarne {5}
        // 9 -> 2 (przeskok przez 5), lądowania: {2}
        test(1 << 9, 1 << 5, 1 << 2);
    }

    @Test
    void bialyMaBiciaWCzterechKierunkach() {
        // białe {9}, czarne {4, 5, 12, 13}
        // lądowania: {0, 2, 16, 18}
        test(1 << 9,
                1 << 4 | 1 << 5 | 1 << 12 | 1 << 13,
                1 | 1 << 2 | 1 << 16 | 1 << 18);
    }

    @Test
    void zajetePoleZaPrzeciwnikiemBlokujeBicieDoTylu() {
        // białe {14}, czarne {5, 10}
        // 5 zajęte, lądowania: {}
        test(1 << 14, 1 << 5 | 1 << 10, 0);
    }

    @Test
    void bialyNieBijeWlasnegoPionka() {
        // białe {10, 14}, czarne {}
        // lądowania: {}
        test(1 << 10 | 1 << 14, 0, 0);
    }

    @Test
    void brakBiciaDoTyluZaDolnaKrawedz() {
        // białe {5}, czarne {1}
        // za polem 1 nie ma już planszy, lądowania: {}
        test(1 << 5, 1 << 1, 0);
    }

    @Test
    void bicieWLewoWDolZLewejKrawedziZRzeduNieparzystegoNieIstnieje() {
        // białe {16}, czarne {11}
        // -9 dałoby 7 (zawinięcie przez krawędź), lądowania: {} (pusty zbiór)
        test(1 << 16, 1 << 11, 0);
    }

    @Test
    void bicieWLewoWDolZLewejKrawedziZRzeduParzystegoNieIstnieje() {
        // białe {12}, czarne {8}
        // -9 dałoby 3 (zawinięcie przez krawędź), lądowania: {} (pusty zbiór)
        test(1 << 12, 1 << 8, 0);
    }

    @Test
    void bicieWPrawoWDolZPrawejKrawedziZRzeduNieparzystegoNieIstnieje() {
        // białe {11}, czarne {7}
        // -7 dałoby 4 (zawinięcie przez krawędź), lądowania: {} (pusty zbiór)
        test(1 << 11, 1 << 7, 0);
    }

    @Test
    void bicieWPrawoWDolZPrawejKrawedziZRzeduParzystegoNieIstnieje() {
        // białe {15}, czarne {12}
        // -7 dałoby 8 (zawinięcie przez krawędź), lądowania: {} (pusty zbiór)
        test(1 << 15, 1 << 12, 0);
    }

    @Test
    void czarnyBijeWLewoWDol() {
        // białe {10}, czarne {14}, lądowania: {5}
        testCzarne(1 << 10, 1 << 14, 1 << 5);
    }

    @Test
    void czarnyBijeWPrawoWDol() {
        // białe {11}, czarne {14}, lądowania: {7}
        testCzarne(1 << 11, 1 << 14, 1 << 7);
    }

    @Test
    void czarnyBijeWPrawoWGore() {
        // białe {10}, czarne {5}, lądowania: {14}
        testCzarne(1 << 10, 1 << 5, 1 << 14);
    }

    @Test
    void czarnyBijeWLewoWGore() {
        // białe {9}, czarne {5}, lądowania: {12}
        testCzarne(1 << 9, 1 << 5, 1 << 12);
    }

    @Test
    void czarnyMaBiciaWCzterechKierunkach() {
        // białe {4, 5, 12, 13}, czarne {9}, lądowania: {0, 2, 16, 18}
        testCzarne(1 << 4 | 1 << 5 | 1 << 12 | 1 << 13,
                1 << 9,
                1 | 1 << 2 | 1 << 16 | 1 << 18);
    }

    @Test
    void zajetePoleBlokujeBicieCzarnego() {
        // białe {10}, czarne {5, 14}, lądowania: {}
        testCzarne(1 << 10, 1 << 5 | 1 << 14, 0);
    }

    @Test
    void czarnyNieBijeWlasnegoPionka() {
        // białe {}, czarne {10, 14}, lądowania: {}
        testCzarne(0, 1 << 10 | 1 << 14, 0);
    }

    @Test
    void czarnyNieBijePrzezKrawedz() {
        // białe {7}, czarne {3}, lądowania: {}
        testCzarne(1 << 7, 1 << 3, 0);
    }

    void testCzarne(int biale, int czarne, int expected) {
        Pozycja pozycja = new Pozycja(biale, czarne);
        int bicia = pozycja.bicia(Kolor.CZARNE);
        log(bicia);
        assertEquals(expected, bicia);
    }

    void test(int p1, int p2, int expected) {
        log(p1);
        log(p2);
        Pozycja pozycja = new Pozycja(p1, p2);
        int bicia = pozycja.bicia(Kolor.BIALE);
        log(bicia);
        assertEquals(expected, bicia);
    }
}