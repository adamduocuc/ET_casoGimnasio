package cl.activafit.controller;

import cl.activafit.repository.RepositoryException;
import javafx.beans.property.ReadOnlyStringWrapper;
import javafx.scene.control.*;
import java.util.function.Function;

final class Vistas {
    private Vistas() { }

    static void ejecutar(Runnable accion) {
        try {
            accion.run();
        } catch (IllegalArgumentException e) {
            new Alert(Alert.AlertType.WARNING, e.getMessage()).showAndWait();
        } catch (RepositoryException e) {
            new Alert(Alert.AlertType.ERROR, e.getMessage()).showAndWait();
        }
    }

    static boolean confirmar(String pregunta) {
        return new Alert(Alert.AlertType.CONFIRMATION, pregunta).showAndWait()
                .filter(r -> r == ButtonType.OK).isPresent();
    }

    static <T> void columna(TableView<T> tabla, String titulo, Function<T, String> valor) {
        TableColumn<T, String> c = new TableColumn<>(titulo);
        c.setCellValueFactory(d -> new ReadOnlyStringWrapper(valor.apply(d.getValue())));
        tabla.getColumns().add(c);
    }
}
