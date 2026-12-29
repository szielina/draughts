package sz.warcaby.engine;

public class StanPlanszy {
	private final int zajete;
	private final int pionki;
	private final int biale;

	public StanPlanszy(int zajete, int pionki, int biale, Kolor ruch) {
		this.zajete = zajete;
		this.pionki = pionki;
		this.biale = biale;
	}

	private boolean zajete(int maskaPola) {
		return (zajete & maskaPola) != 0;
	}

	private boolean biale(int maskaPola) {
		return (biale & maskaPola) != 0;
	}

	private boolean damka(int maskaPola) {
		return (pionki & maskaPola) == 0;
	}


	public Bierka bierkaNa(int pole) {
		int maskaPola = 1 << pole;
		if (!zajete(maskaPola)) {
			return Bierka.PUSTE;
		}
		if (biale(maskaPola)) {
			if (damka(maskaPola)) {
				return Bierka.BIALA_DAMKA;
			} else {
				return Bierka.BIALY_PIONEK;
			}
		} else {
			if (damka(maskaPola)) {
				return Bierka.CZARNA_DAMKA;
			} else {
				return Bierka.CZARNY_PIONEK;
			}
		}
	}
}