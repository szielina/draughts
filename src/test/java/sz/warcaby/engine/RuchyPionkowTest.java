package sz.warcaby.engine;

import org.junit.jupiter.api.Test;
import sz.warcaby.engine.Kolor;
import sz.warcaby.engine.Pozycja;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static sz.warcaby.engine.Util.log;

class RuchyPionkowTest {

    @Test
    void bialeZPozycjiPoczatkowejMajaSiedemRuchow() {
        // pozycja początkowa, ruch białych
        // ruchy: 8->12, 9->12, 9->13, 10->13, 10->14, 11->14, 11->15
        Pozycja pozycja = Pozycja.poczatkowa();
        log(pozycja.zajete);
        int ruchy = pozycja.ruchy(Kolor.BIALE);
        log(ruchy);
        int expected = 0xF000;
        log(expected);
        assertEquals(expected, ruchy);
    }

    @Test
    void czarneZPozycjiPoczatkowejMajaSiedemRuchow() {
        // pozycja początkowa, ruch czarnych (czarne idą w dół)
        // ruchy: 20->16, 20->17, 21->17, 21->18, 22->18, 22->19, 23->19
        Pozycja pozycja = Pozycja.poczatkowa();
        log(pozycja.zajete, "zajete");
        int ruchy = pozycja.ruchy(Kolor.CZARNE);
        log(ruchy, "ruchy");
        int expected = 0xF0000;
        log(expected, "expected");
        assertEquals(expected, ruchy);
    }

    @Test
    void bialyPionekNaLewejKrawedziRzeduNieparzystegoMaJedenRuch() {
        // sam biały pionek na polu 8
        // tylko 8->12; ruch +3 przeskoczyłby przez krawędź
        int p = 1 << 8;
        log(p);
        Pozycja pozycja = new Pozycja(p, 0);
        int ruchy = pozycja.ruchy(Kolor.BIALE);
        log(ruchy);
        assertEquals(1 << 12, ruchy);
    }

    @Test
    void bialyPionekNaPrawejKrawedziRzeduParzystegoMaJedenRuch() {
        // sam biały pionek na polu 7
        // tylko 7->11; ruch +5 przeskoczyłby przez krawędź
        int p = 1 << 7;
        log(p);
        Pozycja pozycja = new Pozycja(p, 0);
        int ruchy = pozycja.ruchy(Kolor.BIALE);
        log(ruchy);
        assertEquals(1 << 11, ruchy);
    }

    @Test
    void bialyPionekWSrodkuMaDwaRuchy() {
        // sam biały pionek na polu 9
        // ruchy: 9->12, 9->13
        int p = 1 << 9;
        log(p);
        Pozycja pozycja = new Pozycja(p, 0);
        int ruchy = pozycja.ruchy(Kolor.BIALE);
        log(ruchy);
        assertEquals(1 << 12 | 1 << 13, ruchy);
    }

    @Test
    void czarnyPionekWSrodkuMaDwaRuchy() {
        // sam czarny pionek na polu 9
        // ruchy: 9->4, 9->5
        int p = 1 << 9;
        log(p);
        Pozycja pozycja = new Pozycja(0, p);
        int ruchy = pozycja.ruchy(Kolor.CZARNE);
        log(ruchy);
        assertEquals(1 << 4 | 1 << 5, ruchy);
    }

    @Test
    void czarnyPionekNaLewejKrawedziRzeduNieparzystegoMaJedenRuch() {
        // sam czarny pionek na polu 8, ruch czarnych
        // tylko 8->4
        int p = 1 << 8;
        log(p);
        Pozycja pozycja = new Pozycja(0, p);
        int ruchy = pozycja.ruchy(Kolor.CZARNE);
        log(ruchy);
        assertEquals(1 << 4, ruchy);
    }

    @Test
    void czarnyPionekNaPrawejKrawedziRzeduParzystegoMaJedenRuch() {
        // sam czarny pionek na polu 7, ruch czarnych
        // tylko 7->3
        int p = 1 << 7;
        log(p);
        Pozycja pozycja = new Pozycja(0, p);
        int ruchy = pozycja.ruchy(Kolor.CZARNE);
        log(ruchy);
        assertEquals(1 << 3, ruchy);
    }

    @Test
    void wlasnyPionekBlokujeRuch() {
        // białe pionki na polach 0 i 4, ruch białych
        // pionek 0 nie ma ruchu (4 zajęte, +3 niedozwolone z krawędzi)
        // pionek 4 ma ruchy 4->8 i 4->9; razem 2 ruchy
        int p = 1 | 1 << 4;
        log(p);
        Pozycja pozycja = new Pozycja(p, 0);
        int ruchy = pozycja.ruchy(Kolor.BIALE);
        log(ruchy);
        assertEquals(1 << 8 | 1 << 9, ruchy);
    }

    @Test
    void bialaDamkaNieJestLiczonaJakoPionek() {
        // jedyna biała bierka to damka na polu 9, ruch białych
        // generator ruchów zwykłych pionków zwraca 0 ruchów
        int p = 1 << 9;
        log(p);
        Pozycja pozycja = new Pozycja(0, 0, p, 0, Kolor.BIALE);
        int ruchy = pozycja.ruchy(Kolor.BIALE);
        log(ruchy);
        assertEquals(0, ruchy);
    }

    @Test
    void czarnaDamkaNieJestLiczonaJakoPionek() {
        // jedyna czarna bierka to damka na polu 9, ruch czarnych
        // generator ruchów zwykłych pionków zwraca 0 ruchów
        int p = 1 << 9;
        log(p);
        Pozycja pozycja = new Pozycja(0, 0, 0, p, Kolor.CZARNE);
        int ruchy = pozycja.ruchy(Kolor.CZARNE);
        log(ruchy);
        assertEquals(0, ruchy);
    }
}