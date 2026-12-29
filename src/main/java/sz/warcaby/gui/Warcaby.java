package sz.warcaby.gui;

import javafx.animation.PauseTransition;
import javafx.application.Application;
import javafx.scene.Scene;
import javafx.scene.canvas.Canvas;
import javafx.scene.canvas.GraphicsContext;
import javafx.scene.control.Button;
import javafx.scene.control.CheckBox;
import javafx.scene.control.Label;
import javafx.scene.control.ToggleButton;
import javafx.scene.layout.HBox;
import javafx.scene.layout.VBox;
import javafx.scene.paint.Color;
import javafx.stage.Stage;
import javafx.util.Duration;
import sz.warcaby.engine.*;

import java.util.ArrayList;
import java.util.List;
import java.util.Random;

public class Warcaby extends Application {

    private static final int POLE = 70;

    private final Canvas plansza = new Canvas(8 * POLE, 8 * POLE);
    private final Label status = new Label();
    private final List<Integer> wybrane = new ArrayList<>();

    private final CheckBox bialeAutomat = new CheckBox("Białe: automat");
    private final CheckBox czarneAutomat = new CheckBox("Czarne: automat");
    private final ToggleButton pauza = new ToggleButton("Pauza");
    private final Button reset = new Button("Reset");
    private final PauseTransition zegar = new PauseTransition(Duration.millis(600));
    private final Random losowe = new Random();

    private Gra gra = new Gra();

    @Override
    public void start(Stage stage) {
        status.setStyle("-fx-font-size: 18px; -fx-padding: 8px;");
        plansza.setOnMouseClicked(e -> klikniecie(e.getX(), e.getY()));
        bialeAutomat.setOnAction(e -> zmianaUstawien());
        czarneAutomat.setOnAction(e -> zmianaUstawien());
        pauza.setOnAction(e -> zmianaUstawien());
        reset.setOnAction(e -> nowaGra());
        zegar.setOnFinished(e -> ruchAutomatu());
        rysuj();

        HBox pasek = new HBox(16, bialeAutomat, czarneAutomat, pauza, reset);
        pasek.setStyle("-fx-padding: 8px; -fx-alignment: center-left;");

        stage.setTitle("Warcaby");
        stage.setScene(new Scene(new VBox(pasek, plansza, status)));
        stage.setResizable(false);
        stage.show();
    }

    private boolean kolejAutomatu() {
        CheckBox przelacznik = gra.kolorAktualnegoRuchu() == Kolor.BIALE ? bialeAutomat : czarneAutomat;
        return przelacznik.isSelected();
    }

    /** Uruchamia odliczanie do ruchu automatu albo je zatrzymuje. */
    private void zaplanuj() {
        zegar.stop();
        if (kolejAutomatu() && !pauza.isSelected() && gra.getStatusGry() == StatusGry.TRWA) {
            zegar.playFromStart();
        }
    }

    private void ruchAutomatu() {
        wybrane.clear();
        wybrane.addAll(gra.getRuchy().get(losowe.nextInt(gra.getRuchy().size())));
        wykonajWybrany();
        rysuj();
        zaplanuj();
    }

    private void zmianaUstawien() {
        wybrane.clear();
        rysuj();
        zaplanuj();
    }

    private void nowaGra() {
        gra = new Gra();
        zmianaUstawien();
    }

    private void klikniecie(double x, double y) {
        if (kolejAutomatu()) {
            return;
        }
        int kolumna = (int) (x / POLE);
        int rzad = 7 - (int) (y / POLE);
        if (kolumna > 7 || rzad < 0 || (kolumna + rzad) % 2 != 0) {
            return;
        }
        int pole = rzad * 4 + kolumna / 2;

        if (nastepnePola().contains(pole)) {
            wybrane.add(pole);
            if (gra.getRuchy().contains(wybrane)) {
                wykonajWybrany();
            }
        } else {
            wybrane.clear();
            if (nastepnePola().contains(pole)) {
                wybrane.add(pole);
            }
        }
        rysuj();
        zaplanuj();
    }

    private void wykonajWybrany() {
        gra.wykonajWybrany(wybrane);
    }

    /** Pola, które można teraz kliknąć: pionki do wyboru albo kolejny krok drogi. */
    private List<Integer> nastepnePola() {
        int krok = wybrane.size();
        return gra.getRuchy().stream()
                .filter(ruch -> ruch.size() > krok && ruch.subList(0, krok).equals(wybrane))
                .map(ruch -> ruch.get(krok))
                .distinct()
                .toList();
    }

    private void rysuj() {
        GraphicsContext g = plansza.getGraphicsContext2D();

        for (int rzad = 0; rzad < 8; rzad++) {
            for (int kolumna = 0; kolumna < 8; kolumna++) {
                boolean ciemne = (kolumna + rzad) % 2 == 0;
                g.setFill(ciemne ? Color.SIENNA : Color.BEIGE);
                g.fillRect(kolumna * POLE, (7 - rzad) * POLE, POLE, POLE);
            }
        }

        for (int pole : wybrane) {
            obramuj(g, pole, Color.GOLD);
        }
        if (!kolejAutomatu()) {
            for (int pole : nastepnePola()) {
                obramuj(g, pole, Color.LIMEGREEN);
            }
        }
        for (int pole = 0; pole < 32; pole++) {
            rysujBierke(g, pole);
        }

        status.setText(opisStanu());
    }

    private void rysujBierke(GraphicsContext g, int pole) {
        StanPlanszy stanPlanszy = gra.getStanPlanszy();
        Bierka bierka = stanPlanszy.bierkaNa(pole);

        if (bierka == Bierka.PUSTE) {
            return;
        }
        boolean biala = bierka == Bierka.BIALA_DAMKA || bierka == Bierka.BIALY_PIONEK;
        boolean damka = bierka == Bierka.BIALA_DAMKA || bierka == Bierka.CZARNA_DAMKA;

        g.setFill(biala ? Color.WHITE : Color.BLACK);
        g.fillOval(x(pole) + 10, y(pole) + 10, POLE - 20, POLE - 20);

        if (damka) {
            g.setStroke(Color.GOLD);
            g.setLineWidth(5);
            g.strokeOval(x(pole) + 24, y(pole) + 24, POLE - 48, POLE - 48);
        }
    }

    private void obramuj(GraphicsContext g, int pole, Color kolor) {
        g.setStroke(kolor);
        g.setLineWidth(4);
        g.strokeRect(x(pole) + 2, y(pole) + 2, POLE - 4, POLE - 4);
    }

    private int x(int pole) {
        int rzad = pole / 4;
        return (2 * (pole % 4) + rzad % 2) * POLE;
    }

    private int y(int pole) {
        return (7 - pole / 4) * POLE;
    }

    private String opisStanu() {
        StatusGry statusGry = gra.getStatusGry();

        return switch (statusGry) {
            case TRWA -> {
                boolean biale = gra.kolorAktualnegoRuchu() == Kolor.BIALE;
                String opis = "Ruch: " + (biale ? "białe" : "czarne");
                yield kolejAutomatu() && pauza.isSelected() ? opis + " (pauza)" : opis;
            }
            case BIALE_WYGRALY -> "Koniec gry. Wygrywają białe.";
            case CZARNE_WYGRALY -> "Koniec gry. Wygrywają czarne.";
        };
    }
}
