package cl.activafit.controller;

import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.layout.BorderPane;
import java.io.IOException;
import java.io.UncheckedIOException;

public class MainController {
    @FXML private BorderPane raiz;

    @FXML private void initialize() { verMembresias(); }
    @FXML private void verSocios() { mostrar("/view/socios.fxml"); }
    @FXML private void verMembresias() { mostrar("/view/membresias.fxml"); }

    private void mostrar(String ruta) {
        try {
            raiz.setCenter(FXMLLoader.load(getClass().getResource(ruta)));
        } catch (IOException e) {
            throw new UncheckedIOException(e);
        }
    }
}
