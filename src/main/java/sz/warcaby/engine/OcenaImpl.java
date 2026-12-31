package sz.warcaby.engine;

public class OcenaImpl implements Ocena {

	public static final int WARTOSC_DAMKI = 3;

	@Override
	public int ocen(Pozycja pozycja) {
		int ocena = 0;
		for (int pole = 0; pole < 32; pole++) {
			Bierka bierka = pozycja.bierkaNa(pole);
			switch (bierka) {
				case PUSTE -> {
				}
				case BIALY_PIONEK -> {
					ocena++;
				}
				case BIALA_DAMKA -> {
					ocena = ocena + WARTOSC_DAMKI;
				}
				case CZARNY_PIONEK -> {
					ocena--;
				}
				case CZARNA_DAMKA -> {
					ocena = ocena - WARTOSC_DAMKI;
				}
			}
		}
		return ocena;
	}
}
