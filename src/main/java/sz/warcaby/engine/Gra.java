package sz.warcaby.engine;

import java.util.List;

public class Gra {

	private Pozycja pozycja = Pozycja.poczatkowa();
	private List<List<Integer>> ruchy = pozycja.dozwoloneRuchy();

	public List<List<Integer>> getRuchy() {
		return ruchy;
	}

	public Kolor kolorAktualnegoRuchu() {
		return pozycja.ruch();
	}

	public void wykonajWybrany(List<Integer> wybrane) {
		if (!ruchy.contains(wybrane)) {
			throw new IllegalArgumentException("próba nieprzewidzianego ruchu " + wybrane);
		}

		pozycja = pozycja.wykonaj(wybrane);
		ruchy = pozycja.dozwoloneRuchy();
		wybrane.clear();
	}

	public StanPlanszy getStanPlanszy() {
		return new StanPlanszy(pozycja.zajete(), pozycja.pionki(), pozycja.biale(), pozycja.ruch());
	}

	public StatusGry getStatusGry() {
		if (getRuchy().isEmpty()) {
			return kolorAktualnegoRuchu() == Kolor.BIALE ? StatusGry.CZARNE_WYGRALY : StatusGry.BIALE_WYGRALY;
		}
		return StatusGry.TRWA;
	}
}
