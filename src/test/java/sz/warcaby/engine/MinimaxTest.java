package sz.warcaby.engine;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;

class MinimaxTest {

	@Test
	void bijaBiale() {
		Pozycja p = new Pozycja(1 << 5 | 1, 1 << 10 | 1 << 23, 0, 0, Kolor.BIALE);
		Minimax m = new Minimax();
		OcenaImpl ocena = new OcenaImpl();

		assertEquals(0, ocena.ocen(p));
		int wartosc = m.wartosc(p, 1);
		assertEquals(1, wartosc);
	}

	@Test
	void bijaBialeIWygrywaja() {
		Pozycja p = new Pozycja(1 << 5 | 1, 1 << 10, 0, 0, Kolor.BIALE);
		Minimax m = new Minimax();
		OcenaImpl ocena = new OcenaImpl();

		assertEquals(1, ocena.ocen(p));
		int wartosc = m.wartosc(p, 1);
		assertEquals(9999, wartosc);
	}

	@Test
	void bijaCzarne() {
		Pozycja p = new Pozycja(1 << 5 | 1, 1 << 10 | 1 << 23, 0, 0, Kolor.CZARNE);
		Minimax m = new Minimax();
		OcenaImpl ocena = new OcenaImpl();

		assertEquals(0, ocena.ocen(p));
		int wartosc = m.wartosc(p, 1);
		assertEquals(-3, wartosc);
	}

}