package sz.warcaby.engine;

import org.junit.jupiter.api.Test;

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
		assertEquals(List.of(4, 9, 13, 18, 22, 27, 31), pozycja.droga(1 << 0, Pozycja::krokGoraPrawo));
		assertEquals(List.of(12, 17, 21, 26, 30), pozycja.droga(1 << 8, Pozycja::krokGoraPrawo));
		assertEquals(List.of(), pozycja.droga(1 << 15, Pozycja::krokGoraPrawo));
		assertEquals(List.of(), pozycja.droga(1 << 28, Pozycja::krokGoraPrawo));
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
		assertEquals(List.of(6, 10, 13, 17, 20, 24), pozycja.droga(1 << 3, Pozycja::krokGoraLewo));
		assertEquals(List.of(13, 17, 20, 24), pozycja.droga(1 << 10, Pozycja::krokGoraLewo));
		assertEquals(List.of(), pozycja.droga(1 << 8, Pozycja::krokGoraLewo));
		assertEquals(List.of(), pozycja.droga(1 << 29, Pozycja::krokGoraLewo));
	}

	@Test
	void drogaGoraPrawoStajePrzedBierka() {
		assertEquals(List.of(12, 17), new Pozycja(0, 1 << 21).droga(1 << 8, Pozycja::krokGoraPrawo));
		assertEquals(List.of(), new Pozycja(1 << 12, 0).droga(1 << 8, Pozycja::krokGoraPrawo));
	}

	@Test
	void drogaGoraLewoStajePrzedBierka() {
		assertEquals(List.of(6, 10, 13), new Pozycja(0, 1 << 17).droga(1 << 3, Pozycja::krokGoraLewo));
		assertEquals(List.of(), new Pozycja(1 << 6, 0).droga(1 << 3, Pozycja::krokGoraLewo));
	}
}
