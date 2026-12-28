package sz.warcaby.engine;

import org.junit.jupiter.api.Test;
import sz.warcaby.engine.Pozycja;

import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;

class DamkaDolTest {

    private final Pozycja pozycja = new Pozycja(0, 0);

    private void sprawdzKrokPrawo(int skad, int dokad) {
        assertEquals(1 << dokad, pozycja.krokDolPrawo(1 << skad), "z pola " + skad);
    }

    private void sprawdzKrokLewo(int skad, int dokad) {
        assertEquals(1 << dokad, pozycja.krokDolLewo(1 << skad), "z pola " + skad);
    }

    @Test
    void krokPrawoRzedyNieparzyste() {
        sprawdzKrokPrawo(8, 4);
        sprawdzKrokPrawo(11, 7);
        sprawdzKrokPrawo(24, 20);
    }

    @Test
    void krokPrawoRzedyParzyste() {
        sprawdzKrokPrawo(4, 1);
        sprawdzKrokPrawo(12, 9);
        sprawdzKrokPrawo(28, 25);
    }

    @Test
    void krokPrawoBrzegi() {
        for (int skad : new int[]{0, 1, 3, 7, 15, 23, 31}) {
            assertEquals(0, pozycja.krokDolPrawo(1 << skad), "z pola " + skad);
        }
    }

    @Test
    void drogaDolPrawo() {
        assertEquals(List.of(20, 17, 13, 10, 6, 3), pozycja.drogaDolPrawo(1 << 24));
        assertEquals(List.of(25, 21, 18, 14, 11, 7), pozycja.drogaDolPrawo(1 << 28));
        assertEquals(List.of(), pozycja.drogaDolPrawo(1 << 7));
        assertEquals(List.of(), pozycja.drogaDolPrawo(1 << 2));
    }

    @Test
    void krokLewoRzedyNieparzyste() {
        sprawdzKrokLewo(9, 4);
        sprawdzKrokLewo(11, 6);
        sprawdzKrokLewo(25, 20);
    }

    @Test
    void krokLewoRzedyParzyste() {
        sprawdzKrokLewo(4, 0);
        sprawdzKrokLewo(13, 9);
        sprawdzKrokLewo(31, 27);
    }

    @Test
    void krokLewoBrzegi() {
        for (int skad : new int[]{0, 1, 3, 8, 16, 24}) {
            assertEquals(0, pozycja.krokDolLewo(1 << skad), "z pola " + skad);
        }
    }

    @Test
    void drogaDolLewo() {
        assertEquals(List.of(27, 22, 18, 13, 9, 4, 0), pozycja.drogaDolLewo(1 << 31));
        assertEquals(List.of(11, 6, 2), pozycja.drogaDolLewo(1 << 15));
        assertEquals(List.of(), pozycja.drogaDolLewo(1 << 8));
        assertEquals(List.of(), pozycja.drogaDolLewo(1 << 3));
    }

    @Test
    void drogaDolPrawoStajePrzedBierka() {
        assertEquals(List.of(20, 17), new Pozycja(0, 1 << 13).drogaDolPrawo(1 << 24));
        assertEquals(List.of(), new Pozycja(1 << 20, 0).drogaDolPrawo(1 << 24));
    }

    @Test
    void drogaDolLewoStajePrzedBierka() {
        assertEquals(List.of(27, 22), new Pozycja(0, 1 << 18).drogaDolLewo(1 << 31));
        assertEquals(List.of(), new Pozycja(1 << 27, 0).drogaDolLewo(1 << 31));
    }
}
