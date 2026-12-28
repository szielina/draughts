package sz.warcaby.engine;

import org.junit.jupiter.api.Test;
import sz.warcaby.engine.Kolor;
import sz.warcaby.engine.Pozycja;

import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;

class DozwoloneRuchyTest {

    @Test
    void bezBiciaSaZwykleRuchy() {
        Pozycja pozycja = new Pozycja(1 << 8, 1 << 28);

        assertEquals(List.of(List.of(8, 12)), pozycja.dozwoloneRuchy());
    }

    @Test
    void biciePrzedZwyklymRuchem() {
        Pozycja pozycja = new Pozycja(1 << 8 | 1 << 9, 1 << 13);

        assertEquals(List.of(List.of(9, 18)), pozycja.dozwoloneRuchy());
    }

    @Test
    void tylkoNajdluzszeBicie() {
        Pozycja pozycja = new Pozycja(1 | 1 << 2, 1 << 4 | 1 << 6 | 1 << 13);

        assertEquals(List.of(List.of(0, 9, 18)), pozycja.dozwoloneRuchy());
    }

    @Test
    void ruchyStronyKtoraMaRuch() {
        Pozycja pozycja = new Pozycja(1, 1 << 24, 0, 0, Kolor.CZARNE);

        assertEquals(List.of(List.of(24, 20)), pozycja.dozwoloneRuchy());
    }

    @Test
    void zablokowanyPionekNieMaRuchow() {
        Pozycja pozycja = new Pozycja(1, 1 << 4 | 1 << 9);

        assertEquals(List.of(), pozycja.dozwoloneRuchy());
    }
}