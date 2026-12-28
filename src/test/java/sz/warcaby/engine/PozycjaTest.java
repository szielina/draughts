package sz.warcaby.engine;

import org.junit.jupiter.api.Test;
import sz.warcaby.engine.Kolor;
import sz.warcaby.engine.Pozycja;

import static org.junit.jupiter.api.Assertions.assertEquals;

class PozycjaTest {

    @Test
    void pozycjaPoczatkowaZajetePola() {
        Pozycja pozycja = Pozycja.poczatkowa();
        assertEquals(0xFFF00FFF, pozycja.zajete()); // bity 0-11 i 20-31
    }

    @Test
    void pozycjaPoczatkowaSaSamePionki() {
        Pozycja pozycja = Pozycja.poczatkowa();
        assertEquals(0xFFF00FFF, pozycja.pionki()); // brak damek
    }

    @Test
    void pozycjaPoczatkowaBialeNaPolachOdZeraDoJedenastu() {
        Pozycja pozycja = Pozycja.poczatkowa();
        assertEquals(0x00000FFF, pozycja.biale()); // bity 0-11
    }

    @Test
    void pozycjaPoczatkowaZaczynajaBiale() {
        Pozycja pozycja = Pozycja.poczatkowa();
        assertEquals(Kolor.BIALE, pozycja.ruch());
    }
}