package sz.warcaby.engine;

import org.junit.jupiter.api.Test;
import sz.warcaby.engine.Kolor;
import sz.warcaby.engine.Pozycja;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static sz.warcaby.engine.Util.log;

public class BiciaWielokrotnePionkowTest {

    @Test
    void bialyBijeWPrawoWGoreNieparzysty() {
        testBiale(1, 1 << 4 | 1 << 13, 2);
    }

    @Test
    void bialyBijeWPrawoWGoreParzysty() {
        testBiale(1 << 4, 1 << 9 | 1 << 18, 2);
    }

    @Test
    void bialyBijeWPrawoWGoreWDolNieparzysty() {
        testBiale(1, 1 << 4 | 1 << 5, 2);
    }

    @Test
    void bialyPowrotNaPoleStartowe() {
        testBiale(1 << 1, 1 << 4 | 1 << 5 | 1 << 12 | 1 << 13, 4);
    }

    @Test
    void brakPrzeciwnika() {
        testBiale(1 << 0, 0, 0);
    }
    @Test
    void poleLadowaniaZajete() {
        testBiale(1 << 0, 1 << 4 | 1 << 9, 0);
    }

    void testBiale(int p1, int p2, int expected) {
        log(p1);
        log(p2);
        Pozycja pozycja = new Pozycja(p1, p2);
        int bicia = pozycja.ile(p1, Kolor.BIALE);
        log(bicia);
        assertEquals(expected, bicia);
    }

    @Test
    void czarnyBijeWPrawoWGoreNieparzysty() {
        testCzarne(1 << 27 | 1 << 18 | 1 << 9, 1 << 31, 3);
    }

    @Test
    void czarnyBijeRozwidlenie() {
        testCzarne(1 << 27 | 1 << 26 | 1 << 17, 1 << 30, 2);
    }

    @Test
    void czarnyPowrotNaPoleStartowe() {
        testCzarne(1 << 27 | 1 << 26 | 1 << 19 | 1 << 18, 1 << 30, 4);
    }

    void testCzarne(int p1, int p2, int expected) {
        log(p1);
        log(p2);
        Pozycja pozycja = new Pozycja(p1, p2);
        int bicia = pozycja.ile(p2, Kolor.CZARNE);
        log(bicia);
        assertEquals(expected, bicia);
    }
}
