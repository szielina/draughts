package sz.warcaby.engine;

import org.junit.jupiter.api.Test;
import sz.warcaby.engine.Kolor;
import sz.warcaby.engine.Pozycja;

import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;

class PromocjaTest {

    @Test
    void bialyPionekPoZwyklymRuchuZostajeDamka() {
        Pozycja pozycja = biale(1 << 24, 0);

        Pozycja wynik = pozycja.wykonaj(List.of(24, 28));

        sprawdz(wynik, 1 << 28, 0, 1 << 28, Kolor.CZARNE);
    }

    @Test
    void czarnyPionekPoZwyklymRuchuZostajeDamka() {
        Pozycja pozycja = czarne(0, 1 << 7);

        Pozycja wynik = pozycja.wykonaj(List.of(7, 3));

        sprawdz(wynik, 1 << 3, 0, 0, Kolor.BIALE);
    }

    @Test
    void bialyPionekPrzedOstatnimRzedemZostajePionkiem() {
        Pozycja pozycja = biale(1 << 20, 0);

        Pozycja wynik = pozycja.wykonaj(List.of(20, 24));

        sprawdz(wynik, 1 << 24, 1 << 24, 1 << 24, Kolor.CZARNE);
    }

    @Test
    void czarnyPionekPrzedOstatnimRzedemZostajePionkiem() {
        Pozycja pozycja = czarne(0, 1 << 8);

        Pozycja wynik = pozycja.wykonaj(List.of(8, 4));

        sprawdz(wynik, 1 << 4, 1 << 4, 0, Kolor.BIALE);
    }

    @Test
    void bialyPionekPoBiciuZostajeDamka() {
        Pozycja pozycja = biale(1 << 21, 1 << 25);

        Pozycja wynik = pozycja.wykonaj(List.of(21, 28));

        sprawdz(wynik, 1 << 28, 0, 1 << 28, Kolor.CZARNE);
    }

    @Test
    void czarnyPionekPoBiciuZostajeDamka() {
        Pozycja pozycja = czarne(1 << 4, 1 << 9);

        Pozycja wynik = pozycja.wykonaj(List.of(9, 0));

        sprawdz(wynik, 1, 0, 0, Kolor.BIALE);
    }

    @Test
    void bialyPionekPrzechodzacyPrzezOstatniRzadZostajePionkiem() {
        Pozycja pozycja = biale(1 << 20, 1 << 25 | 1 << 26);

        Pozycja wynik = pozycja.wykonaj(List.of(20, 29, 22));

        sprawdz(wynik, 1 << 22, 1 << 22, 1 << 22, Kolor.CZARNE);
    }

    private static Pozycja biale(int bialePionki, int czarnePionki) {
        return new Pozycja(bialePionki, czarnePionki, 0, 0, Kolor.BIALE);
    }

    private static Pozycja czarne(int bialePionki, int czarnePionki) {
        return new Pozycja(bialePionki, czarnePionki, 0, 0, Kolor.CZARNE);
    }

    private static void sprawdz(Pozycja wynik, int zajete, int pionki, int biale, Kolor ruch) {
        assertEquals(zajete, wynik.zajete(), "zajete");
        assertEquals(pionki, wynik.pionki(), "pionki");
        assertEquals(biale, wynik.biale(), "biale");
        assertEquals(ruch, wynik.ruch(), "ruch");
    }
}