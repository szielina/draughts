package sz.warcaby.engine;

import org.junit.jupiter.api.Test;
import sz.warcaby.engine.Kolor;
import sz.warcaby.engine.Pozycja;

import static org.junit.jupiter.api.Assertions.assertEquals;

class RuchyJednegoPionkaTest {

    @Test
    void bialyPionekNaDziewiatceMaDwaRuchy() {
        // białe {9, 10}, pytamy o pionek 9
        // ruchy: 9->12, 9->13
        Pozycja pozycja = new Pozycja(1 << 9 | 1 << 10, 0);
        assertEquals(1 << 12 | 1 << 13, pozycja.ruchy(1 << 9, Kolor.BIALE));
    }

    @Test
    void bialyPionekNaDziesiatceMaDwaRuchy() {
        // białe {9, 10}, pytamy o pionek 10
        // ruchy: 10->13, 10->14
        Pozycja pozycja = new Pozycja(1 << 9 | 1 << 10, 0);
        assertEquals(1 << 13 | 1 << 14, pozycja.ruchy(1 << 10, Kolor.BIALE));
    }

    @Test
    void bialyPionekZablokowanyNieMaRuchu() {
        // białe {0, 4}, pytamy o pionek 0
        // 4 zajęte, z pola 0 nie ma innego ruchu
        Pozycja pozycja = new Pozycja(1 << 0 | 1 << 4, 0);
        assertEquals(0, pozycja.ruchy(1 << 0, Kolor.BIALE));
    }

    @Test
    void czarnyPionekNaDziewiatceMaDwaRuchy() {
        // czarne {9}
        // ruchy: 9->4, 9->5
        Pozycja pozycja = new Pozycja(0, 1 << 9);
        assertEquals(1 << 4 | 1 << 5, pozycja.ruchy(1 << 9, Kolor.CZARNE));
    }
}
