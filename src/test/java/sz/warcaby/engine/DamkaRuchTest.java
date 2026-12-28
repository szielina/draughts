package sz.warcaby.engine;

import org.junit.jupiter.api.Test;
import sz.warcaby.engine.Kolor;
import sz.warcaby.engine.Pozycja;

import java.util.HashSet;
import java.util.List;
import java.util.Set;

import static org.junit.jupiter.api.Assertions.assertEquals;

class DamkaRuchTest {

    @Test
    void bialaDamkaStajePrzedWlasnaBierka() {
        // biała damka na 0, biały pionek na 18
        Pozycja pozycja = new Pozycja(1 << 18, 0, 1 << 0, 0, Kolor.BIALE);

        List<List<Integer>> ruchy = pozycja.listaRuchow(Kolor.BIALE);

        assertEquals(5, ruchy.size());
        assertEquals(Set.of(
                List.of(0, 4), List.of(0, 9), List.of(0, 13),
                List.of(18, 21), List.of(18, 22)
        ), new HashSet<>(ruchy));
    }

    @Test
    void czarnaDamkaStajePrzedBierkaPrzeciwnika() {
        // czarna damka na 31, biały pionek na 13
        Pozycja pozycja = new Pozycja(1 << 13, 0, 0, 1 << 31, Kolor.CZARNE);

        List<List<Integer>> ruchy = pozycja.listaRuchow(Kolor.CZARNE);

        assertEquals(3, ruchy.size());
        assertEquals(Set.of(
                List.of(31, 27), List.of(31, 22), List.of(31, 18)
        ), new HashSet<>(ruchy));
    }

    @Test
    void bialaDamkaPoRuchuZostajeDamka() {
        Pozycja pozycja = new Pozycja(0, 0, 1 << 0, 0, Kolor.BIALE);

        Pozycja po = pozycja.wykonaj(List.of(0, 9));

        assertEquals(1 << 9, po.zajete());
        assertEquals(0, po.pionki());
        assertEquals(1 << 9, po.biale());
        assertEquals(Kolor.CZARNE, po.ruch());
    }

    @Test
    void czarnaDamkaPoRuchuZostajeDamka() {
        Pozycja pozycja = new Pozycja(0, 0, 0, 1 << 31, Kolor.CZARNE);

        Pozycja po = pozycja.wykonaj(List.of(31, 22));

        assertEquals(1 << 22, po.zajete());
        assertEquals(0, po.pionki());
        assertEquals(0, po.biale());
        assertEquals(Kolor.BIALE, po.ruch());
    }
}