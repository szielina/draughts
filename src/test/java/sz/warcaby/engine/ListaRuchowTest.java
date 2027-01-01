package sz.warcaby.engine;

import org.junit.jupiter.api.Test;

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

	@Test
	void bialyPionekNaLewejKrawedziRzeduNieparzystegoMaJedenRuch() {
		// 8 -> 12; ruch +3 przeskoczyłby przez krawędź
		Pozycja pozycja = new Pozycja(1 << 8, 0);

		sprawdz(Set.of(List.of(8, 12)), pozycja.dozwoloneRuchy());
	}

	@Test
	void bialyPionekNaPrawejKrawedziRzeduParzystegoMaJedenRuch() {
		// sam biały pionek na polu 7
		// tylko 7->11; ruch +5 przeskoczyłby przez krawędź
		Pozycja pozycja = new Pozycja(1 << 7, 0);

		sprawdz(Set.of(List.of(7, 11)), pozycja.dozwoloneRuchy());
	}

	@Test
	void bialyPionekWSrodkuMaDwaRuchy() {
		// sam biały pionek na polu 9
		// ruchy: 9->12, 9->13
		Pozycja pozycja = new Pozycja(1 << 9, 0);

		sprawdz(Set.of(List.of(9, 12), List.of(9, 13)), pozycja.dozwoloneRuchy());
	}

	@Test
	void czarnyPionekWSrodkuMaDwaRuchy() {
		// sam czarny pionek na polu 9
		// ruchy: 9->4, 9->5
		Pozycja pozycja = new Pozycja(0, 1 << 9, 0, 0, Kolor.CZARNE);

		sprawdz(Set.of(List.of(9, 4), List.of(9, 5)), pozycja.dozwoloneRuchy());
	}

	@Test
	void czarnyPionekNaLewejKrawedziRzeduNieparzystegoMaJedenRuch() {
		// sam czarny pionek na polu 8, ruch czarnych
		// tylko 8->4
		Pozycja pozycja = new Pozycja(0, 1 << 8, 0, 0, Kolor.CZARNE);

		sprawdz(Set.of(List.of(8, 4)), pozycja.dozwoloneRuchy());
	}

	@Test
	void czarnyPionekNaPrawejKrawedziRzeduParzystegoMaJedenRuch() {
		// sam czarny pionek na polu 7, ruch czarnych
		// tylko 7->3
		Pozycja pozycja = new Pozycja(0, 1 << 7, 0, 0, Kolor.CZARNE);

		sprawdz(Set.of(List.of(7, 3)), pozycja.dozwoloneRuchy());
	}

	@Test
	void wlasnyPionekBlokujeRuch() {
		// białe pionki na polach 0 i 4, ruch białych
		// pionek 0 nie ma ruchu (4 zajęte, +3 niedozwolone z krawędzi)
		// pionek 4 ma ruchy 4->8 i 4->9; razem 2 ruchy
		Pozycja pozycja = new Pozycja(1 | 1 << 4, 0, 0, 0, Kolor.BIALE);

		sprawdz(Set.of(List.of(4, 8), List.of(4, 9)), pozycja.dozwoloneRuchy());
	}

	private void sprawdz(Set<List<Integer>> oczekiwane, List<List<Integer>> ruchy) {
		// rozmiar wyłapuje duplikaty, zbiór pomija kolejność
		assertEquals(oczekiwane.size(), ruchy.size());
		assertEquals(oczekiwane, new HashSet<>(ruchy));
	}
}