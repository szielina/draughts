package sz.warcaby.engine;

import org.junit.jupiter.api.Test;
import sz.warcaby.engine.Kolor;
import sz.warcaby.engine.Pozycja;

import static org.junit.jupiter.api.Assertions.assertEquals;

class NajwiecejBicTest {

    @Test
    void pustePoleNieJestLiczoneJakoPionek() {
        // białe {3}, czarne {4}
        // biały nie ma bicia; z pustego pola 0 byłby skok 0 -> 9
        Pozycja pozycja = new Pozycja(1 << 3, 1 << 4);
        assertEquals(0, pozycja.najwiecejBic(Kolor.BIALE));
    }

    @Test
    void brakPrzeciwnika() {
        // białe {0}, czarne {}
        Pozycja pozycja = new Pozycja(1 << 0, 0);
        assertEquals(0, pozycja.najwiecejBic(Kolor.BIALE));
    }

    @Test
    void dluzszaSeriaNaNizszymPolu() {
        // białe {0, 10}, czarne {4, 13}
        // pionek 0: 0 -> 9 -> 18 (2 bicia), pionek 10: 10 -> 17 (1 bicie)
        Pozycja pozycja = new Pozycja(1 << 0 | 1 << 10, 1 << 4 | 1 << 13);
        assertEquals(2, pozycja.najwiecejBic(Kolor.BIALE));
    }

    @Test
    void dluzszaSeriaNaWyzszymPolu() {
        // białe {0, 2}, czarne {4, 6, 14}
        // pionek 0: 0 -> 9 (1 bicie), pionek 2: 2 -> 11 -> 18 (2 bicia)
        Pozycja pozycja = new Pozycja(1 << 0 | 1 << 2, 1 << 4 | 1 << 6 | 1 << 14);
        assertEquals(2, pozycja.najwiecejBic(Kolor.BIALE));
    }

    @Test
    void dwaPionkiZTakaSamaSeria() {
        // białe {0, 2}, czarne {4, 6}
        // pionek 0: 0 -> 9 (1 bicie), pionek 2: 2 -> 11 (1 bicie)
        Pozycja pozycja = new Pozycja(1 << 0 | 1 << 2, 1 << 4 | 1 << 6);
        assertEquals(1, pozycja.najwiecejBic(Kolor.BIALE));
    }

    @Test
    void czarnyZRozwidleniem() {
        // białe {17, 26, 27}, czarne {30}
        // 30 -> 21 -> 12 oraz 30 -> 23 (najdłuższa seria: 2 bicia)
        Pozycja pozycja = new Pozycja(1 << 17 | 1 << 26 | 1 << 27, 1 << 30);
        assertEquals(2, pozycja.najwiecejBic(Kolor.CZARNE));
    }

    @Test
    void damkaNieJestLiczonaJakoPionek() {
        // biała damka na 9, czarny pionek na 13
        Pozycja pozycja = new Pozycja(0, 1 << 13, 1 << 9, 0, Kolor.BIALE);
        assertEquals(0, pozycja.najwiecejBic(Kolor.BIALE));
    }
}