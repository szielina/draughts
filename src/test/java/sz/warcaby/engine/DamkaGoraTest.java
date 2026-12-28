package sz.warcaby.engine;

import org.junit.jupiter.api.Test;
import sz.warcaby.engine.Pozycja;

import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;

class DamkaGoraTest {

    private final Pozycja pozycja = new Pozycja(0, 0);

    private void sprawdzKrokLewo(int skad, int dokad) {
        assertEquals(1 << dokad, pozycja.krokGoraLewo(1 << skad), "z pola " + skad);
    }

    private void sprawdzBrzegLewo(int skad) {
        assertEquals(0, pozycja.krokGoraLewo(1 << skad), "z pola " + skad);
    }

    @Test
    void drogaGoraPrawo() {
        assertEquals(List.of(4, 9, 13, 18, 22, 27, 31), pozycja.drogaGoraPrawo(1 << 0));
        assertEquals(List.of(12, 17, 21, 26, 30), pozycja.drogaGoraPrawo(1 << 8));
        assertEquals(List.of(), pozycja.drogaGoraPrawo(1 << 15));
        assertEquals(List.of(), pozycja.drogaGoraPrawo(1 << 28));
    }

    @Test
    void krokLewoRzedyJakZPolem8() {
        sprawdzKrokLewo(1, 4);
        sprawdzKrokLewo(3, 6);
        sprawdzKrokLewo(9, 12);
        sprawdzKrokLewo(25, 28);
    }

    @Test
    void krokLewoRzedyJakZPolem12() {
        sprawdzKrokLewo(4, 8);
        sprawdzKrokLewo(13, 17);
        sprawdzKrokLewo(23, 27);
    }

    @Test
    void krokLewoLewyBrzeg() {
        sprawdzBrzegLewo(0);
        sprawdzBrzegLewo(8);
        sprawdzBrzegLewo(16);
        sprawdzBrzegLewo(24);
    }

    @Test
    void krokLewoGornyBrzeg() {
        sprawdzBrzegLewo(28);
        sprawdzBrzegLewo(29);
        sprawdzBrzegLewo(31);
    }

    @Test
    void drogaGoraLewo() {
        assertEquals(List.of(6, 10, 13, 17, 20, 24), pozycja.drogaGoraLewo(1 << 3));
        assertEquals(List.of(13, 17, 20, 24), pozycja.drogaGoraLewo(1 << 10));
        assertEquals(List.of(), pozycja.drogaGoraLewo(1 << 8));
        assertEquals(List.of(), pozycja.drogaGoraLewo(1 << 29));
    }

    @Test
    void drogaGoraPrawoStajePrzedBierka() {
        assertEquals(List.of(12, 17), new Pozycja(0, 1 << 21).drogaGoraPrawo(1 << 8));
        assertEquals(List.of(), new Pozycja(1 << 12, 0).drogaGoraPrawo(1 << 8));
    }

    @Test
    void drogaGoraLewoStajePrzedBierka() {
        assertEquals(List.of(6, 10, 13), new Pozycja(0, 1 << 17).drogaGoraLewo(1 << 3));
        assertEquals(List.of(), new Pozycja(1 << 6, 0).drogaGoraLewo(1 << 3));
    }
}
