package cl.activafit.controller;

import cl.activafit.model.Socio;
import cl.activafit.model.Validador;
import cl.activafit.repository.SocioRepository;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.collections.transformation.FilteredList;
import javafx.fxml.FXML;
import javafx.scene.control.*;

public class SocioController {
    @FXML private TextField nombre, telefono, buscar;
    @FXML private TableView<Socio> tabla;
    private final SocioRepository repository = new SocioRepository();
    private final ObservableList<Socio> datos = FXCollections.observableArrayList();

    @FXML private void initialize() {
        FilteredList<Socio> filtrados = new FilteredList<>(datos);
        tabla.setItems(filtrados);
        Vistas.columna(tabla, "ID", s -> String.valueOf(s.getId()));
        Vistas.columna(tabla, "Nombre", Socio::getNombre);
        Vistas.columna(tabla, "Teléfono", Socio::getTelefono);
        buscar.textProperty().addListener((o, a, t) ->
                filtrados.setPredicate(s -> s.toString().toLowerCase().contains(t.toLowerCase().trim())));
        tabla.getSelectionModel().selectedItemProperty().addListener((o, a, s) -> {
            if (s == null) return;
            nombre.setText(s.getNombre());
            telefono.setText(s.getTelefono());
        });
        Vistas.ejecutar(this::refrescar);
    }

    @FXML private void registrar() {
        Vistas.ejecutar(() -> guardar(0));
    }

    @FXML private void editar() {
        Vistas.ejecutar(() -> guardar(seleccionado().getId()));
    }

    @FXML private void eliminar() {
        Vistas.ejecutar(() -> {
            Socio s = seleccionado();
            if (!Vistas.confirmar("¿Eliminar al socio " + s + "?")) return;
            repository.eliminar(s);
            limpiar();
            refrescar();
        });
    }

    @FXML private void limpiar() {
        tabla.getSelectionModel().clearSelection();
        nombre.clear();
        telefono.clear();
    }

    private void guardar(int id) {
        repository.guardar(new Socio(id, Validador.nombre(nombre.getText()), Validador.telefono(telefono.getText())));
        limpiar();
        refrescar();
    }

    private Socio seleccionado() {
        Socio s = tabla.getSelectionModel().getSelectedItem();
        if (s == null) throw new IllegalArgumentException("Selecciona un socio en la tabla.");
        return s;
    }

    private void refrescar() { datos.setAll(repository.listar()); }
}
