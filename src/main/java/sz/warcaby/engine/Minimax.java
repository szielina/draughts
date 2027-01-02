package sz.warcaby.engine;

import java.util.ArrayList;
import java.util.List;
import java.util.Random;

class Minimax {
	private static Random RANDOM = new Random();

	int wartosc(Pozycja pozycja, int glebokosc) {

		List<List<Integer>> dozwoloneRuchy = pozycja.dozwoloneRuchy();
		if (dozwoloneRuchy.isEmpty()) {
			return (pozycja.ruch() == Kolor.BIALE ? -9999 - glebokosc : 9999 +  glebokosc);
		}

		Ocena ocena = new OcenaImpl();
		if (glebokosc == 0) {
			return ocena.ocen(pozycja);
		}

		int max = pozycja.ruch() == Kolor.BIALE ? Integer.MIN_VALUE : Integer.MAX_VALUE;
		for (List<Integer> ruchy : dozwoloneRuchy) {
			Pozycja nastepnaPozycja = pozycja.wykonaj(ruchy);

			int wartoscNastepnejPozycji = wartosc(nastepnaPozycja, glebokosc - 1);
			if (pozycja.ruch() == Kolor.BIALE) {
				max = Math.max(max, wartoscNastepnejPozycji);
			} else {
				max = Math.min(max, wartoscNastepnejPozycji);
			}
		}
		return max;
	}

	List<Integer> najlepszyRuch(Pozycja pozycja, int glebokosc) {
		List<List<Integer>> najlepszeRuchy = new ArrayList<>();

		if (glebokosc < 1) {
			throw new IllegalArgumentException("zła głębokość: " + glebokosc);
		}

		List<List<Integer>> dozwoloneRuchy = pozycja.dozwoloneRuchy();
		if (dozwoloneRuchy.isEmpty()) {
			throw new IllegalStateException("gra skończona (brak ruchów)");
		}

		int max = pozycja.ruch() == Kolor.BIALE ? Integer.MIN_VALUE : Integer.MAX_VALUE;
		for (List<Integer> ruch : dozwoloneRuchy) {
			int wartoscRuchu = wartosc(pozycja.wykonaj(ruch), glebokosc - 1);
			if (pozycja.ruch() == Kolor.BIALE) {
				if (wartoscRuchu > max) {
					max = wartoscRuchu;
					najlepszeRuchy.clear();
				}
			} else {
				if (wartoscRuchu < max) {
					max = wartoscRuchu;
					najlepszeRuchy.clear();
				}
			}
			if(wartoscRuchu == max) {
				najlepszeRuchy.add(ruch);
			}
		}

		return najlepszeRuchy.get(RANDOM.nextInt(najlepszeRuchy.size()));
	}
}
