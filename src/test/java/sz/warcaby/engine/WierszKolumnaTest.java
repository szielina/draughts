package sz.warcaby.engine;

import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;
import sz.warcaby.engine.Pozycja;

public class WierszKolumnaTest {

    @ParameterizedTest
    @CsvSource({
            "0, 0, 0",
            "3, 6, 0",
            "4, 1, 1",
            "31, 7, 7"
    })
    public void wierszTest(int n, int ex, int ey) {

        Assertions.assertEquals(ex, Pozycja.podajKolumne(n));
        Assertions.assertEquals(ey, Pozycja.podajWiersz(n));
    }
}
