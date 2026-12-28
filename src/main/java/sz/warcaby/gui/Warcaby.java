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
import sz.warcaby.engine.Kolor;
import sz.warcaby.engine.Pozycja;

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

    private Pozycja pozycja = Pozycja.poczatkowa();
    private List<List<Integer>> ruchy = pozycja.dozwoloneRuchy();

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
        CheckBox przelacznik = pozycja.ruch() == Kolor.BIALE ? bialeAutomat : czarneAutomat;
        return przelacznik.isSelected();
    }

    /** Uruchamia odliczanie do ruchu automatu albo je zatrzymuje. */
    private void zaplanuj() {
        zegar.stop();
        if (kolejAutomatu() && !pauza.isSelected() && !ruchy.isEmpty()) {
            zegar.playFromStart();
        }
    }

    private void ruchAutomatu() {
        wybrane.clear();
        wybrane.addAll(ruchy.get(losowe.nextInt(ruchy.size())));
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
        pozycja = Pozycja.poczatkowa();
        ruchy = pozycja.dozwoloneRuchy();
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
            if (ruchy.contains(wybrane)) {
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
        pozycja = pozycja.wykonaj(wybrane);
        ruchy = pozycja.dozwoloneRuchy();
        wybrane.clear();
    }

    /** Pola, które można teraz kliknąć: pionki do wyboru albo kolejny krok drogi. */
    private List<Integer> nastepnePola() {
        int krok = wybrane.size();
        return ruchy.stream()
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
        int bit = 1 << pole;
        if ((pozycja.zajete() & bit) == 0) {
            return;
        }
        boolean biala = (pozycja.biale() & bit) != 0;
        boolean damka = (pozycja.pionki() & bit) == 0;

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
        boolean biale = pozycja.ruch() == Kolor.BIALE;
        if (ruchy.isEmpty()) {
            return "Koniec gry. Wygrywają " + (biale ? "czarne." : "białe.");
        }
        String opis = "Ruch: " + (biale ? "białe" : "czarne");
        return kolejAutomatu() && pauza.isSelected() ? opis + " (pauza)" : opis;
    }
}
