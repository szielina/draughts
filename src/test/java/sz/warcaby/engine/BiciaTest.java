package sz.warcaby.engine;

import org.junit.jupiter.api.Test;

import java.util.HashSet;
import java.util.List;
import java.util.Set;

import static org.junit.jupiter.api.Assertions.assertEquals;

class BiciaTest {

	@Test
	void bialyBijeWPrawoWGore() {
		// białe {5}, czarne {10}
		// 5 -> 14 (przeskok przez 10), lądowania: {14}
		Pozycja pozycja = new Pozycja(1 << 5, 1 << 10);
		sprawdz(Set.of(List.of(5, 14)), pozycja.dozwoloneRuchy());
	}

	@Test
	void bialyBijeWLewoWGore() {
		// białe {5}, czarne {9}
		// 5 -> 12 (przeskok przez 9), lądowania: {12}
		Pozycja pozycja = new Pozycja(1 << 5, 1 << 9);
		sprawdz(Set.of(List.of(5, 12)), pozycja.dozwoloneRuchy());
	}

	@Test
	void bialyBijeZRzeduNieparzystego() {
		// białe {1}, czarne {5}
		// 1 -> 10 (przeskok przez 5), lądowania: {10}
		Pozycja pozycja = new Pozycja(1 << 1, 1 << 5);
		sprawdz(Set.of(List.of(1, 10)), pozycja.dozwoloneRuchy());
	}

	@Test
	void bicieWPrawoZPrawejKrawedziNieIstnieje() {
		// białe {3}, czarne {7}
		// +9 dałoby 12 (zawinięcie przez krawędź), lądowania: {} (pusty zbiór)
		Pozycja pozycja = new Pozycja(1 << 3, 1 << 7);
		sprawdz(Set.of(List.of(3, 6)), pozycja.dozwoloneRuchy());
	}

	@Test
	void bicieWLewoZLewejKrawedziNieIstnieje() {
		// białe {4}, czarne {8}
		// +7 dałoby 11 (zawinięcie przez krawędź), lądowania: {} (pusty zbiór)
		Pozycja pozycja = new Pozycja(1 << 4, 1 << 8);
		sprawdz(Set.of(List.of(4, 9)), pozycja.dozwoloneRuchy());
	}

	@Test
	void zajetePoleZaPrzeciwnikiemBlokujeBicie() {
		// białe {1}, czarne {5, 10}
		// 10 zajęte, lądowania: {}
		Pozycja pozycja = new Pozycja(1 << 1, 1 << 5 | 1 << 10);
		sprawdz(Set.of(List.of(1, 4)), pozycja.dozwoloneRuchy());
	}

	@Test
	void bialyBijeWPrawoWGoreZRzeduParzystego() {
		Pozycja pozycja = new Pozycja(1 << 4, 1 << 9);
		sprawdz(Set.of(List.of(4, 13)), pozycja.dozwoloneRuchy());
	}

	@Test
	void bialyBijeWLewoWGoreZRzeduNieparzystego() {
		Pozycja pozycja = new Pozycja(1 << 3, 1 << 6);
		sprawdz(Set.of(List.of(3, 10)), pozycja.dozwoloneRuchy());
	}

	@Test
	void bicieWPrawoWGoreZPrawejKrawedziZRzeduParzystegoNieIstnieje() {
		Pozycja pozycja = new Pozycja(1 << 7, 1 << 12);
		sprawdz(Set.of(List.of(7, 11)), pozycja.dozwoloneRuchy());
	}

	@Test
	void bicieWLewoWGoreZLewejKrawedziZRzeduNieparzystegoNieIstnieje() {
		Pozycja pozycja = new Pozycja(1, 1 << 3);
		sprawdz(Set.of(List.of(0, 4)), pozycja.dozwoloneRuchy());
	}

	@Test
	void bicieDoTyluBialyZParzystegoWLewo() {
		Pozycja pozycja = new Pozycja(1 << 14, 1 << 10);
		sprawdz(Set.of(List.of(14, 5)), pozycja.dozwoloneRuchy());
	}

	@Test
	void bialyBijeWPrawoWDolZRzeduParzystego() {
		// białe {14}, czarne {11}
		// 14 -> 7 (przeskok przez 11), lądowania: {7}
		Pozycja pozycja = new Pozycja(1 << 14, 1 << 11);
		sprawdz(Set.of(List.of(14, 7)), pozycja.dozwoloneRuchy());
	}

	@Test
	void bialyBijeWLewoWDolZRzeduNieparzystego() {
		// białe {9}, czarne {4}
		// 9 -> 0 (przeskok przez 4), lądowania: {0}
		Pozycja pozycja = new Pozycja(1 << 9, 1 << 4);
		sprawdz(Set.of(List.of(9, 0)), pozycja.dozwoloneRuchy());
	}

	@Test
	void bialyBijeWPrawoWDolZRzeduNieparzystego() {
		// białe {9}, czarne {5}
		// 9 -> 2 (przeskok przez 5), lądowania: {2}
		Pozycja pozycja = new Pozycja(1 << 9, 1 << 5);
		sprawdz(Set.of(List.of(9, 2)), pozycja.dozwoloneRuchy());
	}

	@Test
	void bialyMaBiciaWCzterechKierunkach() {
		// białe {9}, czarne {4, 5, 12, 13}
		// lądowania: {0, 2, 16, 18}
		Pozycja pozycja = new Pozycja(1 << 9, 1 << 4 | 1 << 5 | 1 << 12 | 1 << 13);
		sprawdz(Set.of(List.of(9, 0), List.of(9, 2), List.of(9, 16), List.of(9, 18)), pozycja.dozwoloneRuchy());
	}

	@Test
	void zajetePoleZaPrzeciwnikiemBlokujeBicieDoTylu() {
		// białe {14}, czarne {5, 10}
		// 5 zajęte, lądowania: {}
		Pozycja pozycja = new Pozycja(1 << 14, 1 << 5 | 1 << 10);
		sprawdz(Set.of(List.of(14, 18), List.of(14, 19)), pozycja.dozwoloneRuchy());
	}

	@Test
	void bialyNieBijeWlasnegoPionka() {
		// białe {10, 14}, czarne {}
		// lądowania: {}
		Pozycja pozycja = new Pozycja(1 << 10 | 1 << 14, 0);
		sprawdz(Set.of(List.of(10, 13), List.of(14, 18), List.of(14, 19)), pozycja.dozwoloneRuchy());
	}

	@Test
	void brakBiciaDoTyluZaDolnaKrawedz() {
		// białe {5}, czarne {1}
		// za polem 1 nie ma już planszy, lądowania: {}
		Pozycja pozycja = new Pozycja(1 << 5, 1 << 1);
		sprawdz(Set.of(List.of(5, 9), List.of(5, 10)), pozycja.dozwoloneRuchy());
	}

	@Test
	void bicieWLewoWDolZLewejKrawedziZRzeduNieparzystegoNieIstnieje() {
		// białe {16}, czarne {11}
		// -9 dałoby 7 (zawinięcie przez krawędź), lądowania: {} (pusty zbiór)
		Pozycja pozycja = new Pozycja(1 << 16, 1 << 11);
		sprawdz(Set.of(List.of(16, 20)), pozycja.dozwoloneRuchy());
	}

	@Test
	void bicieWLewoWDolZLewejKrawedziZRzeduParzystegoNieIstnieje() {
		// białe {12}, czarne {8}
		// -9 dałoby 3 (zawinięcie przez krawędź), lądowania: {} (pusty zbiór)
		Pozycja pozycja = new Pozycja(1 << 12, 1 << 8);
		sprawdz(Set.of(List.of(12, 16), List.of(12, 17)), pozycja.dozwoloneRuchy());
	}

	@Test
	void bicieWPrawoWDolZPrawejKrawedziZRzeduNieparzystegoNieIstnieje() {
		// białe {11}, czarne {7}
		// -7 dałoby 4 (zawinięcie przez krawędź), lądowania: {} (pusty zbiór)
		Pozycja pozycja = new Pozycja(1 << 11, 1 << 7);
		sprawdz(Set.of(List.of(11, 14), List.of(11, 15)), pozycja.dozwoloneRuchy());
	}

	@Test
	void bicieWPrawoWDolZPrawejKrawedziZRzeduParzystegoNieIstnieje() {
		// białe {15}, czarne {12}
		// -7 dałoby 8 (zawinięcie przez krawędź), lądowania: {} (pusty zbiór)
		Pozycja pozycja = new Pozycja(1 << 15, 1 << 12);
		sprawdz(Set.of(List.of(15, 19)), pozycja.dozwoloneRuchy());
	}

	@Test
	void czarnyBijeWLewoWDol() {
		// białe {10}, czarne {14}, lądowania: {5}
		Pozycja pozycja = new Pozycja(1 << 10, 1 << 14, 0, 0, Kolor.CZARNE);
		sprawdz(Set.of(List.of(14, 5)), pozycja.dozwoloneRuchy());
	}

	@Test
	void czarnyBijeWPrawoWDol() {
		// białe {11}, czarne {14}, lądowania: {7}
		Pozycja pozycja = new Pozycja(1 << 11, 1 << 14, 0, 0, Kolor.CZARNE);
		sprawdz(Set.of(List.of(14, 7)), pozycja.dozwoloneRuchy());
	}

	@Test
	void czarnyBijeWPrawoWGore() {
		// białe {10}, czarne {5}, lądowania: {14}
		Pozycja pozycja = new Pozycja(1 << 10, 1 << 5, 0, 0, Kolor.CZARNE);
		sprawdz(Set.of(List.of(5, 14)), pozycja.dozwoloneRuchy());
	}

	@Test
	void czarnyBijeWLewoWGore() {
		// białe {9}, czarne {5}, lądowania: {12}
		Pozycja pozycja = new Pozycja(1 << 9, 1 << 5, 0, 0, Kolor.CZARNE);
		sprawdz(Set.of(List.of(5, 12)), pozycja.dozwoloneRuchy());
	}

	@Test
	void czarnyMaBiciaWCzterechKierunkach() {
		// białe {4, 5, 12, 13}, czarne {9}, lądowania: {0, 2, 16, 18}
		Pozycja pozycja = new Pozycja(1 << 4 | 1 << 5 | 1 << 12 | 1 << 13, 1 << 9, 0, 0, Kolor.CZARNE);
		sprawdz(Set.of(List.of(9, 0), List.of(9, 2), List.of(9, 16), List.of(9, 18)), pozycja.dozwoloneRuchy());
	}

	@Test
	void zajetePoleBlokujeBicieCzarnego() {
		// białe {10}, czarne {5, 14}, lądowania: {}
		Pozycja pozycja = new Pozycja(1 << 10, 1 << 5 | 1 << 14, 0, 0, Kolor.CZARNE);
		sprawdz(Set.of(List.of(5, 1), List.of(5, 2), List.of(14, 11)), pozycja.dozwoloneRuchy());
	}

	@Test
	void czarnyNieBijeWlasnegoPionka() {
		// białe {}, czarne {10, 14}, lądowania: {}
		Pozycja pozycja = new Pozycja(0, 1 << 10 | 1 << 14, 0, 0, Kolor.CZARNE);
		sprawdz(Set.of(List.of(10, 5), List.of(10, 6), List.of(14, 11)), pozycja.dozwoloneRuchy());
	}

	@Test
	void czarnyNieBijePrzezKrawedz() {
		// białe {7}, czarne {3}, lądowania: {}
		Pozycja pozycja = new Pozycja(1 << 7, 1 << 3, 0, 0, Kolor.CZARNE);
		sprawdz(Set.of(), pozycja.dozwoloneRuchy());
	}

	private void sprawdz(Set<List<Integer>> oczekiwane, List<List<Integer>> ruchy) {
		// rozmiar wyłapuje duplikaty, zbiór pomija kolejność
		assertEquals(oczekiwane.size(), ruchy.size());
		assertEquals(oczekiwane, new HashSet<>(ruchy));
	}

	@Test
	void bialyBijeWPrawoWGoreParzysty() {
		Pozycja pozycja = new Pozycja(1 << 4, 1 << 9 | 1 << 18);
		sprawdz(Set.of(List.of(4, 13, 22)), pozycja.dozwoloneRuchy());
	}

	@Test
	void bialyBijeWPrawoWGoreWDolNieparzysty() {
		Pozycja pozycja = new Pozycja(1, 1 << 4 | 1 << 5);
		sprawdz(Set.of(List.of(0, 9, 2)), pozycja.dozwoloneRuchy());
	}

	@Test
	void czarnySeriaTrzechBic() {
		Pozycja pozycja = new Pozycja(1 << 27 | 1 << 18 | 1 << 9, 1 << 31, 0, 0, Kolor.CZARNE);
		sprawdz(Set.of(List.of(31, 22, 13, 4)), pozycja.dozwoloneRuchy());
	}

	@Test
	void czarnyPowrotNaPoleStartowe() {
		Pozycja pozycja = new Pozycja(1 << 27 | 1 << 26 | 1 << 19 | 1 << 18, 1 << 30, 0, 0, Kolor.CZARNE);
		sprawdz(Set.of(List.of(30, 21, 14, 23, 30), List.of(30, 23, 14, 21, 30)), pozycja.dozwoloneRuchy());
	}
}