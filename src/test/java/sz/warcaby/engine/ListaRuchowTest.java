package sz.warcaby.engine;

import org.junit.jupiter.api.Test;
import sz.warcaby.engine.Kolor;
import sz.warcaby.engine.Pozycja;

import java.util.HashSet;
import java.util.List;
import java.util.Set;

import static org.junit.jupiter.api.Assertions.assertEquals;

class ListaRuchowTest {

    @Test
    void listaRuchowBiale() {
        // 8->12, 9->12, 9->13, 10->13, 10->14, 11->14, 11->15
        Pozycja pozycja = Pozycja.poczatkowa();

        Set<List<Integer>> oczekiwane = Set.of(
                List.of(8, 12),
                List.of(9, 12),
                List.of(9, 13),
                List.of(10, 13),
                List.of(10, 14),
                List.of(11, 14),
                List.of(11, 15)
        );

        sprawdz(oczekiwane, pozycja.listaRuchow(Kolor.BIALE));
    }

    @Test
    void listaRuchowCzarne() {
        // 20->16, 20->17, 21->17, 21->18, 22->18, 22->19, 23->19
        Pozycja pozycja = Pozycja.poczatkowa();

        Set<List<Integer>> oczekiwane = Set.of(
                List.of(20, 16),
                List.of(20, 17),
                List.of(21, 17),
                List.of(21, 18),
                List.of(22, 18),
                List.of(22, 19),
                List.of(23, 19)
        );

        sprawdz(oczekiwane, pozycja.listaRuchow(Kolor.CZARNE));
    }

    private void sprawdz(Set<List<Integer>> oczekiwane, List<List<Integer>> ruchy) {
        // rozmiar wyłapuje duplikaty, zbiór pomija kolejność
        assertEquals(oczekiwane.size(), ruchy.size());
        assertEquals(oczekiwane, new HashSet<>(ruchy));
    }
}