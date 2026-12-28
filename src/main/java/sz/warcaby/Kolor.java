package sz.warcaby;

public enum Kolor {
    BIALE,
    CZARNE;

    Kolor przeciwny() {
        return this == BIALE ? CZARNE : BIALE;
    }
}
