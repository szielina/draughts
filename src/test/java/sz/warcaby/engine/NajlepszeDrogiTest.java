package sz.warcaby.engine;

import org.junit.jupiter.api.Test;

import java.util.HashSet;
import java.util.List;
import java.util.Set;

import static org.junit.jupiter.api.Assertions.assertEquals;

class NajlepszeDrogiTest {

	@Test
	void brakBicia() {
		// białe {0}, czarne {}
		Pozycja pozycja = new Pozycja(1 << 0, 0);
		sprawdz(Set.of(), pozycja.drogiPionka(1 << 0, Kolor.BIALE));
	}

	@Test
	void jednoBicie() {
		// białe {5}, czarne {10}
		Pozycja pozycja = new Pozycja(1 << 5, 1 << 10);
		sprawdz(Set.of(List.of(5, 14)),
			pozycja.drogiPionka(1 << 5, Kolor.BIALE));
	}

	@Test
	void seriaBezRozwidlenia() {
		// białe {0}, czarne {4, 13}
		Pozycja pozycja = new Pozycja(1 << 0, 1 << 4 | 1 << 13);
		sprawdz(Set.of(List.of(0, 9, 18)),
			pozycja.drogiPionka(1 << 0, Kolor.BIALE));
	}

	@Test
	void rozwidleniePoPierwszymBiciu() {
		// białe {1}, czarne {5, 13, 14}
		Pozycja pozycja = new Pozycja(1 << 1, 1 << 5 | 1 << 13 | 1 << 14);
		sprawdz(Set.of(List.of(1, 10, 17), List.of(1, 10, 19)),
			pozycja.drogiPionka(1 << 1, Kolor.BIALE));
	}

	@Test
	void powrotNaStartWDwochKierunkach() {
		// białe {1}, czarne {4, 5, 12, 13}
		Pozycja pozycja = new Pozycja(1 << 1, 1 << 4 | 1 << 5 | 1 << 12 | 1 << 13);
		sprawdz(Set.of(List.of(1, 8, 17, 10, 1), List.of(1, 10, 17, 8, 1)),
			pozycja.drogiPionka(1 << 1, Kolor.BIALE));
	}

	@Test
	void czarnyKrotszaDrogaOdpada() {
		// białe {17, 26, 27}, czarne {30}
		// 30 -> 21 -> 12 (2 bicia), 30 -> 23 (1 bicie, odpada)
		Pozycja pozycja = new Pozycja(1 << 17 | 1 << 26 | 1 << 27, 1 << 30);
		sprawdz(Set.of(List.of(30, 21, 12)),
			pozycja.drogiPionka(1 << 30, Kolor.CZARNE));
	}

	private void sprawdz(Set<List<Integer>> oczekiwane, List<List<Integer>> drogi) {
		assertEquals(oczekiwane.size(), drogi.size());
		assertEquals(oczekiwane, new HashSet<>(drogi));
	}

	@Test
	void stronaBezBicia() {
		// białe {0}, czarne {}
		Pozycja pozycja = new Pozycja(1 << 0, 0);
		sprawdz(Set.of(), pozycja.drogi(Kolor.BIALE));
	}

	@Test
	void stronaDluzszaDrogaNaNizszymPolu() {
		// białe {0, 10}, czarne {4, 13}
		// 0 -> 9 -> 18 (2 bicia), 10 -> 17 (1 bicie, odpada)
		Pozycja pozycja = new Pozycja(1 << 0 | 1 << 10, 1 << 4 | 1 << 13);
		sprawdz(Set.of(List.of(0, 9, 18)),
			pozycja.drogi(Kolor.BIALE));
	}

	@Test
	void stronaDluzszaDrogaNaWyzszymPolu() {
		// białe {0, 2}, czarne {4, 6, 14}
		// 0 -> 9 (1 bicie, odpada), 2 -> 11 -> 18 (2 bicia)
		Pozycja pozycja = new Pozycja(1 << 0 | 1 << 2, 1 << 4 | 1 << 6 | 1 << 14);
		sprawdz(Set.of(List.of(2, 11, 18)),
			pozycja.drogi(Kolor.BIALE));
	}

	@Test
	void stronaDwaPionkiZTakaSamaSeria() {
		// białe {0, 2}, czarne {4, 6}
		// 0 -> 9 (1 bicie), 2 -> 11 (1 bicie)
		Pozycja pozycja = new Pozycja(1 << 0 | 1 << 2, 1 << 4 | 1 << 6);
		sprawdz(Set.of(List.of(0, 9), List.of(2, 11)),
			pozycja.drogi(Kolor.BIALE));
	}

	@Test
	void stronaCzarnaDluzszaDroga() {
		// białe {17, 25, 27}, czarne {29, 31}
		// 29 -> 20 -> 13 (2 bicia), 31 -> 22 (1 bicie, odpada)
		Pozycja pozycja = new Pozycja(1 << 17 | 1 << 25 | 1 << 27, 1 << 29 | 1 << 31);
		sprawdz(Set.of(List.of(29, 20, 13)),
			pozycja.drogi(Kolor.CZARNE));
	}

	@Test
	void pustePoleNieJestLiczoneJakoPionek() {
		// białe {3}, czarne {4}
		// biały nie ma bicia; z pustego pola 0 byłby skok 0 -> 9
		Pozycja pozycja = new Pozycja(1 << 3, 1 << 4);
		List<List<Integer>> drogi = pozycja.drogi(Kolor.BIALE);
		assertEquals(0, drogi.size());
	}

	@Test
	void stronaBicieDamka() {
		// biała damka na 9, czarny pionek na 13
		Pozycja pozycja = new Pozycja(0, 1 << 13, 1 << 9, 0, Kolor.BIALE);
		sprawdz(Set.of(List.of(9, 18), List.of(9, 22), List.of(9, 27), List.of(9, 31)),
			pozycja.drogi(Kolor.BIALE));
	}
}