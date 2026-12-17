package cl.activafit.controller;

import cl.activafit.model.*;
import cl.activafit.repository.MembresiaRepository;
import cl.activafit.repository.SocioRepository;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.collections.transformation.FilteredList;
import javafx.fxml.FXML;
import javafx.scene.control.*;
import javafx.scene.layout.GridPane;
import java.time.LocalDate;
import java.util.HashMap;
import java.util.Map;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.stage.Stage;
import javafx.stage.Modality;
import java.io.IOException;
import java.net.URL;

public class MembresiaController {
    @FXML
    private ComboBox<Socio> socio;
    @FXML
    private ComboBox<Estado> estado;
    @FXML
    private ComboBox<String> tipo, disciplina, filtroEstado;
    @FXML
    private ComboBox<Jornada> jornada;
    @FXML
    private ComboBox<Integer> minutos;
    @FXML
    private TextField codigo, meses, clases, sesiones, buscar;
    @FXML
    private DatePicker inicio;
    @FXML
    private CheckBox locker;
    @FXML
    private GridPane panelLibre, panelClases, panelPersonalizada;
    @FXML
    private TableView<Membresia> tabla;

    private final MembresiaRepository repository = new MembresiaRepository();
    private final SocioRepository socios = new SocioRepository();
    private final ObservableList<Membresia> datos = FXCollections.observableArrayList();
    private final FilteredList<Membresia> filtrados = new FilteredList<>(datos);

    private Map<Integer, Integer> cantidades = new HashMap<>();

    @FXML
    private void initialize() {
        estado.getItems().setAll(Estado.values());
        tipo.getItems().setAll("Libre", "Clases", "Personalizada");
        disciplina.getItems().setAll("SPINNING", "FUNCIONAL", "PILATES");
        jornada.getItems().setAll(Jornada.values());
        minutos.getItems().setAll(30, 45, 60);
        filtroEstado.getItems().setAll("Todos", "REGISTRADA", "ACTIVA", "FINALIZADA");
        filtroEstado.setValue("Todos");
        tipo.valueProperty().addListener((o, a, t) -> mostrarCampos(t));

        tabla.setItems(filtrados);
        Vistas.columna(tabla, "Código", Membresia::getCodigo);
        Vistas.columna(tabla, "Socio", m -> m.getSocio().getNombre());
        Vistas.columna(tabla, "Tipo", Membresia::getTipo);
        Vistas.columna(tabla, "Detalle", Membresia::getDetalle);
        Vistas.columna(tabla, "Inicio", m -> m.getFechaInicio().toString());
        Vistas.columna(tabla, "Meses", m -> String.valueOf(m.getDuracionMeses()));
        Vistas.columna(tabla, "Estado", m -> m.getEstadoMembresia().name());
        Vistas.columna(tabla, "Costo base", m -> pesos(m.calcularCostoFinal()));
        Vistas.columna(tabla, "Costo final", m -> pesos(m.calcularCostoFinal(cantidades.getOrDefault(m.getSocio().getId(), 0))));

        buscar.textProperty().addListener((o, a, t) -> filtrar());
        filtroEstado.valueProperty().addListener((o, a, t) -> filtrar());
        tabla.getSelectionModel().selectedItemProperty().addListener((o, a, m) -> cargar(m));
        limpiar();
        Vistas.ejecutar(this::refrescar);
    }

    @FXML
    private void registrar() {
        Vistas.ejecutar(() -> abrirFormulario(null));
    }


    @FXML
    private void editar() {

        Vistas.ejecutar(() -> {

            Membresia seleccionada =
                    tabla.getSelectionModel().getSelectedItem();

            if (seleccionada == null) {
                throw new IllegalArgumentException(
                        "Selecciona una membresía antes de editar.");
            }

            abrirFormulario(seleccionada);
        });
    }


    @FXML
    private void eliminar() {
        Vistas.ejecutar(() -> {
            Membresia m = tabla.getSelectionModel().getSelectedItem();
            if (m == null) throw new IllegalArgumentException("Selecciona una membresía antes de eliminar.");
            if (!Vistas.confirmar("¿Eliminar la membresía " + m.getCodigo() + "?")) return;
            repository.eliminar(m.getCodigo());
            limpiar();
            refrescar();
        });
    }

    @FXML
    private void limpiar() {
        tabla.getSelectionModel().clearSelection();
        codigo.clear();
        meses.clear();
        clases.clear();
        sesiones.clear();
        codigo.setDisable(false);
        tipo.setDisable(false);
        socio.setValue(null);
        inicio.setValue(LocalDate.now());
        estado.setValue(Estado.REGISTRADA);
        tipo.setValue("Libre");
        jornada.setValue(Jornada.MANANA);
        disciplina.setValue("SPINNING");
        minutos.setValue(30);
        locker.setSelected(false);
    }

    private Membresia leerFormulario() {
        String cod = Validador.codigo(codigo.getText());
        Socio s = socio.getValue();
        if (s == null) throw new IllegalArgumentException("Selecciona un socio.");
        LocalDate f = inicio.getValue();
        if (f == null) throw new IllegalArgumentException("Selecciona la fecha de inicio.");
        int m = Validador.entero(meses.getText(), 1, 12, "La duración debe estar entre 1 y 12 meses.");
        Estado e = estado.getValue();
        return switch (tipo.getValue()) {
            case "Libre" -> new MembresiaLibre(cod, s, f, m, e, jornada.getValue(), locker.isSelected());
            case "Clases" -> new MembresiaClases(cod, s, f, m, e,
                    Validador.entero(clases.getText(), 1, 20, "Ingresa una cantidad entera entre 1 y 20."),
                    disciplina.getValue());
            default -> new MembresiaPersonalizada(cod, s, f, m, e,
                    Validador.entero(sesiones.getText(), 1, 12, "Ingresa una cantidad entera entre 1 y 12."),
                    minutos.getValue());
        };
    }

    private void cargar(Membresia m) {
        if (m == null) return;
        for (Socio s : socio.getItems())
            if (s.getId() == m.getSocio().getId()) socio.setValue(s);
        codigo.setText(m.getCodigo());
        codigo.setDisable(true);
        tipo.setValue(m.getTipo());
        tipo.setDisable(true);
        inicio.setValue(m.getFechaInicio());
        meses.setText(String.valueOf(m.getDuracionMeses()));
        estado.setValue(m.getEstadoMembresia());
        if (m instanceof MembresiaLibre l) {
            jornada.setValue(l.getJornada());
            locker.setSelected(l.isIncluyeLocker());
        } else if (m instanceof MembresiaClases k) {
            clases.setText(String.valueOf(k.getClasesMensuales()));
            disciplina.setValue(k.getTipoClase());
        } else if (m instanceof MembresiaPersonalizada p) {
            sesiones.setText(String.valueOf(p.getSesionesMensuales()));
            minutos.setValue(p.getDuracionSesion());
        }
    }

    private void mostrarCampos(String t) {
        GridPane[] paneles = {panelLibre, panelClases, panelPersonalizada};
        for (int i = 0; i < paneles.length; i++) {
            boolean visible = tipo.getItems().indexOf(t) == i;
            paneles[i].setVisible(visible);
            paneles[i].setManaged(visible);
        }
    }

    private void filtrar() {
        String t = buscar.getText().toLowerCase().trim();
        String e = filtroEstado.getValue();
        filtrados.setPredicate(m -> (m.getCodigo() + " " + m.getSocio().getNombre() + " " + m.getTipo())
                .toLowerCase().contains(t) && (e.equals("Todos") || m.getEstadoMembresia().name().equals(e)));
    }

    private void refrescar() {
        socio.getItems().setAll(socios.listar());
        var lista = repository.listar();
        cantidades = repository.contarPorSocio(lista);
        datos.setAll(lista);
        tabla.refresh();
    }

    private static String pesos(int valor) {
        return "$" + String.format("%,d", valor).replace(',', '.');
    }

    private void abrirFormulario(Membresia actual) {

        try {
            URL ruta = getClass().getResource(
                    "/view/membresia-form.fxml");

            if (ruta == null) {
                throw new IllegalArgumentException(
                        "No se encontró membresia-form.fxml");
            }

            FXMLLoader loader = new FXMLLoader(ruta);

            Parent root = loader.load();

            MembresiaFormularioController formulario =
                    loader.getController();


            formulario.configurar(actual, this::refrescar);

            Stage ventana = new Stage();

            ventana.initOwner(tabla.getScene().getWindow());

            ventana.initModality(Modality.WINDOW_MODAL);

            ventana.setTitle(
                    actual == null
                            ? "ActivaFit - Nueva membresía"
                            : "ActivaFit - Editar membresía"
            );

            ventana.setScene(new Scene(root, 650, 685));

            ventana.showAndWait();

        } catch (IOException e) {
            throw new IllegalArgumentException(
                    "Error al abrir el formulario: " + e.getMessage(), e);
        }
    }

}

