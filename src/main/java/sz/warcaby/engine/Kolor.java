package sz.warcaby.engine;

public enum Kolor {
	BIALE,
	CZARNE;

	Kolor przeciwny() {
		return this == BIALE ? CZARNE : BIALE;
	}

	boolean czyBialy() {
		return this == BIALE;
	}
}
