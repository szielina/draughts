package sz.warcaby.engine;

import java.util.ArrayList;
import java.util.List;
import java.util.function.IntUnaryOperator;

public class Pozycja {

    private static final int BIALE_START = (1 << 12) - 1;          // pola 0-11
    private static final int CZARNE_START = ((1 << 12) - 1) << 20; // pola 20-31

    int zajete;
    int pionki;
    int biale;

    Kolor ruch;
    private static final int dozwoloneNieparzyste = oblicz(0b1110);
    private static final int dozwoloneParzyste = oblicz(0b1110000);
    private static final int dozwoloneBiciaNieparzysteWPrawo = oblicz(0b00000111);
    private static final int dozwoloneBiciaNieparzysteWLewo = oblicz(0b00001110);
    private static final int dozwoloneBiciaParzysteWPrawo = oblicz(0b01110000);
    private static final int dozwoloneBiciaParzysteWLewo = oblicz(0b11100000);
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

    public static Pozycja poczatkowa() {
        return new Pozycja(BIALE_START, CZARNE_START);
    }

    public int zajete() {
        return zajete;
    }

    public int pionki() {
        return pionki;
    }

    public int biale() {
        return biale;
    }

    public Kolor ruch() {
        return ruch;
    }

    public int ruchy(Kolor kolor) {
        if (kolor == Kolor.BIALE) {
            return ~zajete & (
                    ((biale & pionki & dozwoloneNieparzyste) << 3) |
                            (biale & pionki) << 4 |
                            ((biale & pionki & dozwoloneParzyste) << 5)
            );
        } else {
            return ~zajete & (
                    ((zajete & ~biale & pionki & dozwoloneNieparzyste) >>> 5) |
                            (zajete & ~biale & pionki) >>> 4 |
                            ((zajete & ~biale & pionki & dozwoloneParzyste) >>> 3)
            );
        }
    }


    List<List<Integer>> listaRuchow(Kolor kolor) {
        List<List<Integer>> listaPol = new ArrayList<>();
        boolean k = kolor == Kolor.BIALE;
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

    public int ruchy(int pole, Kolor kolor) {
        if (kolor == Kolor.BIALE) {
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


    public int bicia(Kolor kolor) {
        return ~zajete & (
                biciaWGore(dozwoloneBiciaNieparzysteWPrawo, 4, 5, kolor) |
                        biciaWGore(dozwoloneBiciaParzysteWPrawo, 5, 4, kolor) |
                        biciaWGore(dozwoloneBiciaNieparzysteWLewo, 3, 4, kolor) |
                        biciaWGore(dozwoloneBiciaParzysteWLewo, 4, 3, kolor) |
                        biciaWDol(dozwoloneBiciaNieparzysteWLewo, 5, 4, kolor) |
                        biciaWDol(dozwoloneBiciaParzysteWLewo, 4, 5, kolor) |
                        biciaWDol(dozwoloneBiciaNieparzysteWPrawo, 4, 3, kolor) |
                        biciaWDol(dozwoloneBiciaParzysteWPrawo, 3, 4, kolor)
        );
    }

    private int biciaWGore(int dozwoloneBicia, int prz1, int prz2, Kolor kolor) {
        boolean x = kolor == Kolor.BIALE;
        int nasze = x ? biale & pionki : ~biale & pionki;
        int przeciwnik = x ? zajete & ~biale : biale;
        return ((((
                nasze & dozwoloneBicia) << prz1)
                & przeciwnik) << prz2) & ~zajete;
    }

    private int biciaWDol(int dozwoloneBicia, int prz1, int prz2, Kolor kolor) {
        boolean x = kolor == Kolor.BIALE;
        int nasze = x ? biale & pionki : ~biale & pionki;
        int przeciwnik = x ? zajete & ~biale : biale;
        return ((((
                nasze & dozwoloneBicia) >>> prz1)
                & przeciwnik) >>> prz2) & ~zajete;
    }

    private List<List<Integer>> xbicia(Kolor kolor, int pole, int zbite, int zajeteBezStartu) {
        int max = 0;
        List<List<Integer>> lists = new ArrayList<>();
        List<List<Integer>> l = xbiciaWGore(dozwoloneBiciaNieparzysteWPrawo, 4, 5, kolor, pole, zbite, zajeteBezStartu);
        max = b(l, max, lists);
        l = xbiciaWGore(dozwoloneBiciaParzysteWPrawo, 5, 4, kolor, pole, zbite, zajeteBezStartu);
        max = b(l, max, lists);
        l = xbiciaWGore(dozwoloneBiciaNieparzysteWLewo, 3, 4, kolor, pole, zbite, zajeteBezStartu);
        max = b(l, max, lists);
        l = xbiciaWGore(dozwoloneBiciaParzysteWLewo, 4, 3, kolor, pole, zbite, zajeteBezStartu);
        max = b(l, max, lists);
        l = xbiciaWDol(dozwoloneBiciaNieparzysteWLewo, 5, 4, kolor, pole, zbite, zajeteBezStartu);
        max = b(l, max, lists);
        l = xbiciaWDol(dozwoloneBiciaParzysteWLewo, 4, 5, kolor, pole, zbite, zajeteBezStartu);
        max = b(l, max, lists);
        l = xbiciaWDol(dozwoloneBiciaNieparzysteWPrawo, 4, 3, kolor, pole, zbite, zajeteBezStartu);
        max = b(l, max, lists);
        l = xbiciaWDol(dozwoloneBiciaParzysteWPrawo, 3, 4, kolor, pole, zbite, zajeteBezStartu);
        max = b(l, max, lists);
        if (lists.isEmpty()) {
            lists.add(new ArrayList<>());
            lists.get(0).add(Integer.numberOfTrailingZeros(pole));
        }
        return lists;
    }

    private int b(List<List<Integer>> l, int max, List<List<Integer>> lists) {
        List<Integer> integers1 = l.isEmpty() ? new ArrayList<>() : l.get(0);

        if (integers1.size() > max) {
            max = integers1.size();
            lists.clear();
        }
        if (integers1.size() == max) {
            for (List<Integer> integers : l) {
                lists.add(integers);
            }
        }
        return max;
    }

    private List<List<Integer>> xbiciaWGore(int dozwoloneBicia, int prz1, int prz2, Kolor kolor, int pole, int zbite, int zajeteBezStartu) {
        boolean x = kolor == Kolor.BIALE;
        int przeciwnik = x ? zajeteBezStartu & ~biale : biale;
        int poleZbijane = (pole & dozwoloneBicia) << prz1;
        int i = ((poleZbijane & (przeciwnik & ~zbite)) << prz2) & ~zajeteBezStartu;
        if (i != 0) {
            List<List<Integer>> xbicia = xbicia(kolor, i, zbite | poleZbijane, zajeteBezStartu);
            for (List<Integer> integers : xbicia) {
                integers.add(0, Integer.numberOfTrailingZeros(pole));
            }

            return xbicia;
        }
        return new ArrayList<>();
    }

    private List<List<Integer>> xbiciaWDol(int dozwoloneBicia, int prz1, int prz2, Kolor kolor, int pole, int zbite, int zajeteBezStartu) {
        boolean x = kolor == Kolor.BIALE;
        int przeciwnik = x ? zajeteBezStartu & ~biale : biale;
        int poleZbijane = (pole & dozwoloneBicia) >>> prz1;
        int i = ((poleZbijane & (przeciwnik & ~zbite)) >>> prz2) & ~zajeteBezStartu;
        if (i != 0) {
            List<List<Integer>> xbicia = xbicia(kolor, i, zbite | poleZbijane, zajeteBezStartu);
            for (List<Integer> integers : xbicia) {
                integers.add(0, Integer.numberOfTrailingZeros(pole));
            }
            return xbicia;
        }
        return new ArrayList<>();
    }

    int ile(int pole, Kolor kolor) {
        List<List<Integer>> xbicia = xbicia(kolor, pole, 0, zajete & ~pole);

        return xbicia.get(0).size() - 1;
    }

    int najwiecejBic(Kolor kolor) {
        int max = 0;

        for (int n = 0; n < 32; n++) {
            int pole = 1 << n;
            boolean k = kolor == Kolor.BIALE;
            int b = zajete & pionki & (k ? biale : ~biale) & pole;
            if (b != 0) {
                int x = ile(pole, kolor);
                if (x > max) {
                    max = x;
                }
            }
        }
        return max;
    }

    public List<List<Integer>> drogi(int pole, Kolor kolor) {
        List<List<Integer>> xbicia = xbicia(kolor, pole, 0, zajete & ~pole);
        if (xbicia.get(0).size() == 1) {
            return new ArrayList<>();
        }
        return xbicia;
    }

    public List<List<Integer>> drogi(Kolor kolor) {
        List<List<Integer>> najdluzszeDrogi = new ArrayList<>();
        int max = 0;

        for (int n = 0; n < 32; n++) {
            int pole = 1 << n;
            boolean k = kolor == Kolor.BIALE;
            int b = zajete & pionki & (k ? biale : ~biale) & pole;
            if (b != 0) {
                List<List<Integer>> x = drogi(pole, kolor);
                if (!x.isEmpty()) {
                    int size = x.get(0).size();
                    if (size > max) {
                        max = size;
                        najdluzszeDrogi.clear();
                    }
                    if (size == max) {
                        najdluzszeDrogi.addAll(x);
                    }
                }
            }
            int d = zajete & ~pionki & (k ? biale : ~biale) & pole;
            if (d != 0) {
                List<List<Integer>> x = seriaDamki(kolor, pole, 0, zajete & ~pole);
                if (x.get(0).size() - 1 > 0) {
                    int size = x.get(0).size();
                    if (size > max) {
                        max = size;
                        najdluzszeDrogi.clear();
                    }
                    if (size == max) {
                        najdluzszeDrogi.addAll(x);
                    }
                }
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
        if (ostatniePole > 27 && ruch == Kolor.BIALE) {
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
        if (ruch == Kolor.BIALE) {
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

    List<Integer> biciaDamki(int pole, Kolor kolor) {
        List<Integer> ladowania = new ArrayList<>();
        ladowania.addAll(ladowaniaDamki(pole, kolor, this::krokGoraLewo));
        ladowania.addAll(ladowaniaDamki(pole, kolor, this::krokGoraPrawo));
        ladowania.addAll(ladowaniaDamki(pole, kolor, this::krokDolLewo));
        ladowania.addAll(ladowaniaDamki(pole, kolor, this::krokDolPrawo));

        return ladowania;
    }

    List<Integer> ladowaniaDamki(int pole, Kolor kolor, IntUnaryOperator krok) {
        List<Integer> droga = droga(pole, krok);
        int pole1 = Integer.numberOfTrailingZeros(pole);
        if (!droga.isEmpty()) {
            pole1 = droga.get(droga.size() - 1);
        }

        int x = krok.applyAsInt(1 << pole1);

        boolean przeciwnik = (zajete & x & (kolor == Kolor.BIALE ? ~biale : biale)) != 0;
        if (przeciwnik) {
            List<Integer> droga2 = droga(x, krok);
            return droga2;
        }

        return new ArrayList<>();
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

    List<List<Integer>> seriaDamki(Kolor kolor, int pole, int zbite, int zajeteBezStartu) {
        int max = 0;
        List<List<Integer>> lists = new ArrayList<>();

        List<List<Integer>> l = seriaDamkiWKierunku(kolor, pole, zbite, zajeteBezStartu, this::krokGoraLewo);
        max = b(l, max, lists);
        l = seriaDamkiWKierunku(kolor, pole, zbite, zajeteBezStartu, this::krokGoraPrawo);
        max = b(l, max, lists);
        l = seriaDamkiWKierunku(kolor, pole, zbite, zajeteBezStartu, this::krokDolLewo);
        max = b(l, max, lists);
        l = seriaDamkiWKierunku(kolor, pole, zbite, zajeteBezStartu, this::krokDolPrawo);
        max = b(l, max, lists);

        if (lists.isEmpty()) {
            lists.add(new ArrayList<>());
            lists.get(0).add(Integer.numberOfTrailingZeros(pole));
        }
        return lists;
    }

    List<List<Integer>> seriaDamkiWKierunku(Kolor kolor,
                                            int pole, int zbite, int zajeteBezStartu, IntUnaryOperator krok) {
        List<Integer> droga = droga(pole, krok, zajeteBezStartu);
        int pole1 = Integer.numberOfTrailingZeros(pole);
        if (!droga.isEmpty()) {
            pole1 = droga.get(droga.size() - 1);
        }

        int x = krok.applyAsInt(1 << pole1);

        boolean przeciwnik = (zajeteBezStartu & x & (kolor == Kolor.BIALE ? ~biale : biale) & ~zbite) != 0;
        if (przeciwnik) {
            int max = 0;
            ArrayList<List<Integer>> lista = new ArrayList<>();
            List<Integer> droga2 = droga(x, krok, zajeteBezStartu);
            for (Integer i : droga2) {
                List<List<Integer>> lists = seriaDamki(kolor, 1 << i, zbite | x, zajeteBezStartu);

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
}
