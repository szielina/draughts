package sz.warcaby.engine;

import org.junit.jupiter.api.Test;
import sz.warcaby.engine.Kolor;
import sz.warcaby.engine.Pozycja;

import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;

class WykonajRuchTest {

    @Test
    void bialyZwyklyRuch() {
        // białe {9}, czarne {22}, ruch 9 -> 12
        Pozycja przed = new Pozycja(1 << 9, 1 << 22);

        Pozycja po = przed.wykonaj(List.of(9, 12));

        assertEquals(1 << 12 | 1 << 22, po.zajete());
        assertEquals(1 << 12 | 1 << 22, po.pionki());
        assertEquals(1 << 12, po.biale());
        assertEquals(Kolor.CZARNE, po.ruch());
    }

    @Test
    void czarnyZwyklyRuch() {
        // białe {9}, czarne {22}, ruch 22 -> 18
        Pozycja przed = new Pozycja(1 << 9, 1 << 22, 0, 0, Kolor.CZARNE);

        Pozycja po = przed.wykonaj(List.of(22, 18));

        assertEquals(1 << 9 | 1 << 18, po.zajete());
        assertEquals(1 << 9 | 1 << 18, po.pionki());
        assertEquals(1 << 9, po.biale());
        assertEquals(Kolor.BIALE, po.ruch());
    }

    @Test
    void staraPozycjaSieNieZmienia() {
        // białe {9}, czarne {22}, ruch 9 -> 12
        Pozycja przed = new Pozycja(1 << 9, 1 << 22);

        przed.wykonaj(List.of(9, 12));

        assertEquals(1 << 9 | 1 << 22, przed.zajete());
        assertEquals(1 << 9 | 1 << 22, przed.pionki());
        assertEquals(1 << 9, przed.biale());
        assertEquals(Kolor.BIALE, przed.ruch());
    }

    @Test
    void bialyJednoBicie() {
        // białe {5}, czarne {10}, ruch 5 -> 14
        Pozycja przed = new Pozycja(1 << 5, 1 << 10);

        Pozycja po = przed.wykonaj(List.of(5, 14));

        assertEquals(1 << 14, po.zajete());
        assertEquals(1 << 14, po.pionki());
        assertEquals(1 << 14, po.biale());
        assertEquals(Kolor.CZARNE, po.ruch());
    }

    @Test
    void bialyDwaBicia() {
        // białe {0}, czarne {4, 13}, ruch 0 -> 9 -> 18
        Pozycja przed = new Pozycja(1 << 0, 1 << 4 | 1 << 13);

        Pozycja po = przed.wykonaj(List.of(0, 9, 18));

        assertEquals(1 << 18, po.zajete());
        assertEquals(1 << 18, po.pionki());
        assertEquals(1 << 18, po.biale());
        assertEquals(Kolor.CZARNE, po.ruch());
    }

    @Test
    void czarnyJednoBicie() {
        // białe {10}, czarne {14}, ruch 14 -> 5
        Pozycja przed = new Pozycja(1 << 10, 1 << 14, 0, 0, Kolor.CZARNE);

        Pozycja po = przed.wykonaj(List.of(14, 5));

        assertEquals(1 << 5, po.zajete());
        assertEquals(1 << 5, po.pionki());
        assertEquals(0, po.biale());
        assertEquals(Kolor.BIALE, po.ruch());
    }
}