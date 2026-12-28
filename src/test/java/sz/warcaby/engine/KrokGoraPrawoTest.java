package sz.warcaby.engine;

import org.junit.jupiter.api.Test;
import sz.warcaby.engine.Pozycja;

import static org.junit.jupiter.api.Assertions.assertEquals;

class KrokGoraPrawoTest {

    private final Pozycja pozycja = Pozycja.poczatkowa();

    private void sprawdz(int skad, int dokad) {
        assertEquals(1 << dokad, pozycja.krokGoraPrawo(1 << skad), "z pola " + skad);
    }

    private void sprawdzBrzeg(int skad) {
        assertEquals(0, pozycja.krokGoraPrawo(1 << skad), "z pola " + skad);
    }

    @Test
    void rzedyJakZPolem8() {
        sprawdz(0, 4);
        sprawdz(3, 7);
        sprawdz(8, 12);
        sprawdz(24, 28);
    }

    @Test
    void rzedyJakZPolem12() {
        sprawdz(4, 9);
        sprawdz(12, 17);
        sprawdz(22, 27);
    }

    @Test
    void prawyBrzeg() {
        sprawdzBrzeg(7);
        sprawdzBrzeg(15);
        sprawdzBrzeg(23);
    }

    @Test
    void gornyBrzeg() {
        sprawdzBrzeg(28);
        sprawdzBrzeg(30);
        sprawdzBrzeg(31);
    }
}