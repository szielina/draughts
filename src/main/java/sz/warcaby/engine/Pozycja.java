package sz.warcaby.engine;

import java.util.ArrayList;
import java.util.List;
import java.util.function.IntUnaryOperator;

public class Pozycja {

	private static final int BIALE_START = (1 << 12) - 1;          // pola 0-11
	private static final int CZARNE_START = ((1 << 12) - 1) << 20; // pola 20-31

	private int zajete;
	private int pionki;
	private int biale;

	private Kolor ruch;
	private static final int dozwoloneNieparzyste = oblicz(0b1110);
	private static final int dozwoloneParzyste = oblicz(0b1110000);
	private static final int rzedyNieparzyste = oblicz(0b00001111);
	private static final int rzedyParzyste = oblicz(0b11110000);

	private static int oblicz(int wzor) {
		int i = 0;
		for (int j = 0; j < 4; j++) {
			i |= wzor << (j * 8);
		}
		return i;
	}

	Pozycja(int bialeStart, int czarneStart) {
		this(bialeStart, czarneStart, 0, 0, Kolor.BIALE);
	}

	Pozycja(int bialeStart, int czarneStart, int bialeDamki, int czarneDamki, Kolor kolor) {
		this.zajete = bialeStart | czarneStart | bialeDamki | czarneDamki;
		this.pionki = bialeStart | czarneStart;
		this.biale = bialeStart | bialeDamki;
		ruch = kolor;
	}

	Pozycja(int zajete, int pionki, int biale, Kolor ruch) {
		this.zajete = zajete;
		this.pionki = pionki;
		this.biale = biale;
		this.ruch = ruch;
	}

	static Pozycja poczatkowa() {
		return new Pozycja(BIALE_START, CZARNE_START);
	}

	int zajete() {
		return zajete;
	}

	int pionki() {
		return pionki;
	}

	int biale() {
		return biale;
	}

	Kolor ruch() {
		return ruch;
	}

	List<List<Integer>> listaRuchow(Kolor kolor) {
		List<List<Integer>> listaPol = new ArrayList<>();
		boolean k = kolor.czyBialy();
		for (int n = 0; n < 32; n++) {
			int pole = 1 << n;
			int b = zajete & pionki & (k ? biale : ~biale) & pole;
			if (b != 0) {
				int x = ruchy(pole, kolor);
				if (x != 0) {
					List<Integer> integers = testBit(x);
					dodajRuchy(n, integers, listaPol);
				}
			}
			int d = zajete & ~pionki & (k ? biale : ~biale) & pole;
			if (d != 0) {
				List<Integer> integers = ruchyDamki(pole);
				dodajRuchy(n, integers, listaPol);
			}
		}
		return listaPol;
	}

	void dodajRuchy(int skad, List<Integer> cele, List<List<Integer>> listaPol) {
		for (Integer integer : cele) {
			ArrayList<Integer> ints = new ArrayList<>();
			ints.add(skad);
			ints.add(integer);
			listaPol.add(ints);
		}
	}

	List<Integer> testBit(int pola) {
		List<Integer> listaPol = new ArrayList<>();
		for (int i = 0; i < 32; i++) {
			if ((pola & 1 << i) == 1 << i) {
				listaPol.add(i);
			}
		}
		return listaPol;
	}

	int ruchy(int pole, Kolor kolor) {
		if (kolor.czyBialy()) {
			return ~zajete & (
				((biale & pionki & dozwoloneNieparzyste & pole) << 3) |
					(biale & pionki & pole) << 4 |
					((biale & pionki & dozwoloneParzyste & pole) << 5)
			);

		} else {
			return ~zajete & (
				((zajete & ~biale & pionki & dozwoloneNieparzyste & pole) >>> 5) |
					(zajete & ~biale & pionki & pole) >>> 4 |
					((zajete & ~biale & pionki & dozwoloneParzyste & pole) >>> 3)
			);
		}
	}

	private List<List<Integer>> seriePionka(Kolor kolor, int pole, int zbite, int zajeteBezStartu) {
		int max = 0;
		List<List<Integer>> najdluzsze = new ArrayList<>();

		List<IntUnaryOperator> kroki = List.of(this::krokGoraPrawo, this::krokGoraLewo, this::krokDolPrawo, this::krokDolLewo);
		for (IntUnaryOperator krok : kroki) {
			List<List<Integer>> kandydaci = seriePionkaWKierunku(kolor, pole, zbite, zajeteBezStartu, krok);
			max = dodajJesliNajdluzsze(kandydaci, max, najdluzsze);
		}

		if (najdluzsze.isEmpty()) {
			najdluzsze.add(new ArrayList<>());
			najdluzsze.get(0).add(Integer.numberOfTrailingZeros(pole));
		}
		return najdluzsze;
	}

	private int dodajJesliNajdluzsze(List<List<Integer>> kandydaci, int max, List<List<Integer>> najdluzsze) {
		if (kandydaci.isEmpty()) {
			return max;
		}
		int size = kandydaci.get(0).size();
		if (size > max) {
			max = size;
			najdluzsze.clear();
		}
		if (size == max) {
			najdluzsze.addAll(kandydaci);
		}
		return max;
	}

	private List<List<Integer>> seriePionkaWKierunku(Kolor kolor, int pole, int zbite, int zajeteBezStartu, IntUnaryOperator krok) {
		int przeciwnik = zajeteBezStartu & (kolor.czyBialy() ? ~biale : biale);
		int poleZbijane = krok.applyAsInt(pole);
		int i = krok.applyAsInt(poleZbijane & (przeciwnik & ~zbite)) & ~zajeteBezStartu;
		return kontynuujSerie(kolor, pole, zbite, zajeteBezStartu, i, poleZbijane);
	}

	private List<List<Integer>> kontynuujSerie(Kolor kolor, int pole, int zbite, int zajeteBezStartu, int i, int poleZbijane) {
		if (i != 0) {
			List<List<Integer>> seriePionka = seriePionka(kolor, i, zbite | poleZbijane, zajeteBezStartu);
			for (List<Integer> integers : seriePionka) {
				integers.add(0, Integer.numberOfTrailingZeros(pole));
			}
			return seriePionka;
		}
		return new ArrayList<>();
	}

	public List<List<Integer>> drogiPionka(int pole, Kolor kolor) {
		List<List<Integer>> serie = seriePionka(kolor, pole, 0, zajete & ~pole);
		if (serie.get(0).size() == 1) {
			return new ArrayList<>();
		}
		return serie;
	}

	private List<List<Integer>> drogiDamki(int pole, Kolor kolor) {
		List<List<Integer>> serie = serieDamki(kolor, pole, 0, zajete & ~pole);
		if (serie.get(0).size() == 1) {
			return new ArrayList<>();
		}
		return serie;
	}

	public List<List<Integer>> drogi(Kolor kolor) {
		List<List<Integer>> najdluzszeDrogi = new ArrayList<>();
		int max = 0;

		int maskaKoloruRuchu = kolor.czyBialy() ? biale : ~biale;
		for (int n = 0; n < 32; n++) {
			int pole = 1 << n;
			int wlasneZajetePola = zajete & maskaKoloruRuchu & pole;

			int b = wlasneZajetePola & pionki;
			if (b != 0) {
				List<List<Integer>> x = drogiPionka(pole, kolor);
				max = dodajJesliNajdluzsze(x, max, najdluzszeDrogi);
			}
			int d = wlasneZajetePola & ~pionki;
			if (d != 0) {
				List<List<Integer>> x = drogiDamki(pole, kolor);
				max = dodajJesliNajdluzsze(x, max, najdluzszeDrogi);
			}
		}
		return najdluzszeDrogi;
	}

	public Pozycja wykonaj(List<Integer> ruchy) {
		Pozycja pozycja = new Pozycja(zajete, pionki, biale, ruch.przeciwny());
		for (int j = 0, ruchySize = ruchy.size(); j < ruchySize - 1; j++) {
			int skad = ruchy.get(j);
			int dokad = ruchy.get(j + 1);

			int sx = podajKolumne(skad);
			int sy = podajWiersz(skad);
			int dx = podajKolumne(dokad);
			int dy = podajWiersz(dokad);

			int zx = (dx - sx) / Math.abs(dx - sx);
			int zy = (dy - sy) / Math.abs(dy - sy);
			int qx = sx;
			int qy = sy;
			while (qx != dx) {
				qx = qx + zx;
				qy = qy + zy;

				int nrPola = qy * 4 + qx / 2;
				zdejmij(pozycja, nrPola);
			}
			przestaw(pozycja, skad, dokad);
		}
		int ostatniePole = ruchy.get(ruchy.size() - 1);
		if (ostatniePole > 27 && ruch.czyBialy()) {
			int i = 1 << ostatniePole;
			pozycja.pionki &= ~i;
		}
		if (ostatniePole < 4 && ruch == Kolor.CZARNE) {
			int i = 1 << ostatniePole;
			pozycja.pionki &= ~i;
		}
		return pozycja;
	}

	private static void zdejmij(Pozycja pozycja, int pole) {
		int i = 1 << pole;
		pozycja.zajete &= ~i;
		pozycja.pionki &= ~i;
		pozycja.biale &= ~i;
	}

	private void przestaw(Pozycja pozycja, int skad, int dokad) {
		int skadMaska = ~(1 << skad);
		int q = pozycja.pionki & (1 << skad);
		pozycja.zajete = pozycja.zajete & skadMaska;
		pozycja.pionki = pozycja.pionki & skadMaska;
		pozycja.biale = pozycja.biale & skadMaska;

		int dokadMaska = 1 << dokad;
		pozycja.zajete = pozycja.zajete | dokadMaska;
		if (q != 0) {
			pozycja.pionki = pozycja.pionki | dokadMaska;
		}
		if (ruch.czyBialy()) {
			pozycja.biale = pozycja.biale | dokadMaska;
		}
	}

	public List<List<Integer>> dozwoloneRuchy() {
		List<List<Integer>> drogi = drogi(ruch);
		if (!drogi.isEmpty()) {
			return drogi;
		}

		return listaRuchow(ruch);
	}

	int krokGoraPrawo(int pole) {
		if ((pole & dozwoloneParzyste) != 0) {
			return pole << 5;
		} else if ((pole & rzedyNieparzyste) != 0) {
			return pole << 4;
		} else {
			return 0;
		}
	}

	List<Integer> drogaGoraPrawo(int pole) {
		return droga(pole, this::krokGoraPrawo);
	}

	public int krokGoraLewo(int pole) {
		if ((pole & dozwoloneNieparzyste) != 0) {
			return pole << 3;
		} else if ((pole & rzedyParzyste) != 0) {
			return pole << 4;
		} else {
			return 0;
		}
	}

	public List<Integer> drogaGoraLewo(int pole) {
		return droga(pole, this::krokGoraLewo);
	}

	public int krokDolPrawo(int pole) {
		if ((pole & rzedyNieparzyste) != 0) {
			return pole >>> 4;
		} else if ((pole & dozwoloneParzyste) != 0) {
			return pole >>> 3;
		} else {
			return 0;
		}
	}

	public List<Integer> drogaDolPrawo(int pole) {
		return droga(pole, this::krokDolPrawo);
	}

	public int krokDolLewo(int pole) {
		if ((pole & dozwoloneNieparzyste) != 0) {
			return pole >>> 5;
		} else if ((pole & rzedyParzyste) != 0) {
			return pole >>> 4;
		} else {
			return 0;
		}
	}

	public List<Integer> drogaDolLewo(int pole) {
		return droga(pole, this::krokDolLewo);
	}

	private List<Integer> droga(int pole, IntUnaryOperator krok) {
		return droga(pole, krok, zajete);
	}

	private List<Integer> droga(int pole, IntUnaryOperator krok, int przeszkody) {
		List<Integer> droga = new ArrayList<>();
		int i;
		while ((i = krok.applyAsInt(pole)) != 0 && (i & przeszkody) == 0) {
			droga.add(Integer.numberOfTrailingZeros(i));
			pole = i;
		}
		return droga;
	}

	List<Integer> ruchyDamki(int pole) {
		List<Integer> pola = new ArrayList<>();
		pola.addAll(drogaGoraPrawo(pole));
		pola.addAll(drogaGoraLewo(pole));
		pola.addAll(drogaDolPrawo(pole));
		pola.addAll(drogaDolLewo(pole));
		return pola;
	}

	private List<List<Integer>> serieDamki(Kolor kolor, int pole, int zbite, int zajeteBezStartu) {
		int max = 0;
		List<List<Integer>> najdluzsze = new ArrayList<>();

		List<IntUnaryOperator> kroki = List.of(this::krokGoraPrawo, this::krokGoraLewo, this::krokDolPrawo, this::krokDolLewo);
		for (IntUnaryOperator krok : kroki) {
			List<List<Integer>> kandydaci = serieDamkiWKierunku(kolor, pole, zbite, zajeteBezStartu, krok);
			max = dodajJesliNajdluzsze(kandydaci, max, najdluzsze);
		}

		if (najdluzsze.isEmpty()) {
			najdluzsze.add(new ArrayList<>());
			najdluzsze.get(0).add(Integer.numberOfTrailingZeros(pole));
		}
		return najdluzsze;
	}

	List<List<Integer>> serieDamkiWKierunku(Kolor kolor,
											int pole, int zbite, int zajeteBezStartu, IntUnaryOperator krok) {
		List<Integer> droga = droga(pole, krok, zajeteBezStartu);
		int pole1 = Integer.numberOfTrailingZeros(pole);
		if (!droga.isEmpty()) {
			pole1 = droga.get(droga.size() - 1);
		}

		int x = krok.applyAsInt(1 << pole1);

		boolean przeciwnik = (zajeteBezStartu & x & (kolor.czyBialy() ? ~biale : biale) & ~zbite) != 0;
		if (przeciwnik) {
			int max = 0;
			ArrayList<List<Integer>> lista = new ArrayList<>();
			List<Integer> droga2 = droga(x, krok, zajeteBezStartu);
			for (Integer i : droga2) {
				List<List<Integer>> lists = serieDamki(kolor, 1 << i, zbite | x, zajeteBezStartu);

				int size = lists.get(lists.size() - 1).size();
				if (size > max) {
					max = size;
					lista.clear();
				}
				if (size == max) {
					for (List<Integer> integers : lists) {
						integers.add(0, Integer.numberOfTrailingZeros(pole));
					}

					lista.addAll(lists);
				}
			}

			return lista;
		}

		return new ArrayList<>();
	}

	static int podajWiersz(int nrPola) {
		int i = nrPola;
		return i / 4;
	}

	/**
	 * i % 4 to które z kolei ciemne pole w rzędzie (0-3), a mnożenie przez 2,
	 * bo ciemne pola leżą co drugie. (i / 4) % 2 to 0 w rzędach parzystych
	 * i 1 w nieparzystych, czyli przesunięcie o jedno pole w prawo,
	 * bo w szachownicy co drugi rząd zaczyna się od jasnego pola.
	 */
	static int podajKolumne(int nrPola) {
		int i = nrPola;
		return 2 * (i % 4) + (i / 4) % 2;
	}

	Bierka bierkaNa(int pole) {
		int maska = 1 << pole;
		if ((zajete() & maska) == 0) {
			return Bierka.PUSTE;
		}
		boolean damka = (pionki() & maska) == 0;
		if ((biale() & maska) != 0) {
			return damka ? Bierka.BIALA_DAMKA : Bierka.BIALY_PIONEK;
		}
		return damka ? Bierka.CZARNA_DAMKA : Bierka.CZARNY_PIONEK;
	}
}
