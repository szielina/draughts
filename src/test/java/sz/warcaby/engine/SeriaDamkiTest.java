package sz.warcaby.engine;

import org.junit.jupiter.api.Test;
import sz.warcaby.engine.Kolor;
import sz.warcaby.engine.Pozycja;

import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;

class SeriaDamkiTest {

    private static final int DAMKA = 1; // biała damka na polu 0

    private static List<List<Integer>> goraPrawo(int czarnePionki) {
        Pozycja p = new Pozycja(DAMKA | czarnePionki, czarnePionki, DAMKA, Kolor.BIALE);
        return p.seriaDamkiWKierunku(Kolor.BIALE, DAMKA, 0, p.zajete() & ~DAMKA, p::krokGoraPrawo);
    }

    @Test
    void brakBicia() {
        assertEquals(List.of(), goraPrawo(0));
    }

    @Test
    void jednoBicie() {
        assertEquals(List.of(
                List.of(0, 13),
                List.of(0, 18),
                List.of(0, 22),
                List.of(0, 27),
                List.of(0, 31)
        ), goraPrawo(1 << 9));
    }

    @Test
    void dwaBiciaWygrywajaZJednym() {
        assertEquals(List.of(
                List.of(0, 18, 25),
                List.of(0, 18, 28)
        ), goraPrawo(1 << 9 | 1 << 21));
    }
}