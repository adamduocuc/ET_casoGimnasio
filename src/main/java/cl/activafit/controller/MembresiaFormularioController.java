package cl.activafit.controller;

import cl.activafit.model.*;
import cl.activafit.repository.MembresiaRepository;
import cl.activafit.repository.SocioRepository;
import javafx.fxml.FXML;
import javafx.scene.control.*;
import javafx.scene.layout.GridPane;
import javafx.scene.layout.VBox;
import javafx.stage.Stage;

import java.time.LocalDate;

public class MembresiaFormularioController {
    @FXML private Label tituloFormulario;
    @FXML private ComboBox<Socio> socio;
    @FXML private CheckBox nuevoSocio;
    @FXML private VBox panelSocioExistente, panelSocioNuevo;
    @FXML private TextField nombreNuevo, telefonoNuevo;
    @FXML private ComboBox<Estado> estado;
    @FXML private ComboBox<String> tipo, disciplina;
    @FXML private ComboBox<Jornada> jornada;
    @FXML private ComboBox<Integer> minutos;
    @FXML private TextField codigo, meses, clases, sesiones;
    @FXML private DatePicker inicio;
    @FXML private CheckBox locker;
    @FXML private GridPane panelLibre, panelClases, panelPersonalizada;

    private final SocioRepository socioRepository = new SocioRepository();
    private final MembresiaRepository membresiaRepository = new MembresiaRepository();
    private Membresia original;
    private Runnable alGuardar;

    @FXML private void initialize() {
        estado.getItems().setAll(Estado.values());
        tipo.getItems().setAll("Libre", "Clases", "Personalizada");
        disciplina.getItems().setAll("SPINNING", "FUNCIONAL", "PILATES");
        jornada.getItems().setAll(Jornada.values());
        minutos.getItems().setAll(30, 45, 60);
        tipo.valueProperty().addListener((obs, anterior, actual) -> mostrarCampos(actual));
        nuevoSocio.selectedProperty().addListener((obs, anterior, actual) -> cambiarSocio(actual));

        inicio.setValue(LocalDate.now());
        estado.setValue(Estado.REGISTRADA);
        tipo.setValue("Libre");
        jornada.setValue(Jornada.MANANA);
        disciplina.setValue("SPINNING");
        minutos.setValue(30);
        cambiarSocio(false);
    }


    public void configurar(Membresia actual, Runnable alGuardar) {
        this.original = actual;
        this.alGuardar = alGuardar;
        socio.getItems().setAll(socioRepository.listar());
        if (actual == null) {
            tituloFormulario.setText("Nueva membresía");
            estado.setValue(Estado.REGISTRADA);
            estado.setDisable(true); // C6: todo registro nuevo comienza en REGISTRADA.
            return;
        }
        tituloFormulario.setText("Editar membresía");
        nuevoSocio.setSelected(false);
        nuevoSocio.setDisable(true);
        codigo.setText(actual.getCodigo());
        codigo.setDisable(true);
        tipo.setValue(actual.getTipo());
        tipo.setDisable(true);
        inicio.setValue(actual.getFechaInicio());
        meses.setText(String.valueOf(actual.getDuracionMeses()));
        estado.setValue(actual.getEstadoMembresia());
        for (Socio s : socio.getItems()) {
            if (s.getId() == actual.getSocio().getId()) {
                socio.setValue(s);
                break;
            }
        }
        if (actual instanceof MembresiaLibre libre) {
            jornada.setValue(libre.getJornada());
            locker.setSelected(libre.isIncluyeLocker());
        } else if (actual instanceof MembresiaClases grupal) {
            clases.setText(String.valueOf(grupal.getClasesMensuales()));
            disciplina.setValue(grupal.getTipoClase());
        } else if (actual instanceof MembresiaPersonalizada personalizada) {
            sesiones.setText(String.valueOf(personalizada.getSesionesMensuales()));
            minutos.setValue(personalizada.getDuracionSesion());
        }
    }

    @FXML private void guardar() {
        Vistas.ejecutar(() -> {
            Membresia actual = leerFormulario();
            if (original == null) {
                if (nuevoSocio.isSelected()) {
                    membresiaRepository.registrarConSocioNuevo(actual);
                } else {
                    membresiaRepository.registrar(actual);
                }
            } else {
                membresiaRepository.actualizar(actual);
            }
            alGuardar.run();
            cerrar();
        });
    }

    @FXML private void cancelar() { cerrar(); }

    private void cerrar() {
        ((Stage) tituloFormulario.getScene().getWindow()).close();
    }

    private Membresia leerFormulario() {
        String cod = original == null ? Validador.codigo(codigo.getText()) : original.getCodigo();
        Socio elegido;
        if (nuevoSocio.isSelected() && original == null) {
            elegido = new Socio(Validador.nombre(nombreNuevo.getText()),
                    Validador.telefono(telefonoNuevo.getText()));
        } else {
            elegido = socio.getValue();
            if (elegido == null) throw new IllegalArgumentException("Selecciona un socio o marca 'Registrar socio nuevo'.");
        }
        if (inicio.getValue() == null) throw new IllegalArgumentException("Selecciona la fecha de inicio.");
        int cantidadMeses = Validador.entero(meses.getText(), 1, 12,
                "La duración debe estar entre 1 y 12 meses.");
        Estado estadoElegido = original == null ? Estado.REGISTRADA : estado.getValue();
        if (estadoElegido == null) throw new IllegalArgumentException("Selecciona el estado de la membresía.");
        if (tipo.getValue() == null) throw new IllegalArgumentException("Selecciona el tipo de membresía.");
        return switch (tipo.getValue()) {
            case "Libre" -> {
                if (jornada.getValue() == null) throw new IllegalArgumentException("Selecciona una jornada.");
                yield new MembresiaLibre(cod, elegido, inicio.getValue(), cantidadMeses,
                        estadoElegido, jornada.getValue(), locker.isSelected());
            }
            case "Clases" -> {
                String claseElegida = disciplina.getValue();
                if (claseElegida == null) throw new IllegalArgumentException("Selecciona una disciplina.");
                yield new MembresiaClases(cod, elegido, inicio.getValue(), cantidadMeses,
                        estadoElegido, Validador.entero(clases.getText(), 1, 20,
                        "Ingresa una cantidad de clases entre 1 y 20."), claseElegida);
            }
            default -> {
                if (minutos.getValue() == null) throw new IllegalArgumentException("Selecciona la duración de la sesión.");
                yield new MembresiaPersonalizada(cod, elegido, inicio.getValue(), cantidadMeses,
                        estadoElegido, Validador.entero(sesiones.getText(), 1, 12,
                        "Ingresa una cantidad de sesiones entre 1 y 12."), minutos.getValue());
            }
        };
    }

    private void cambiarSocio(boolean registrarNuevo) {
        panelSocioExistente.setManaged(!registrarNuevo);
        panelSocioExistente.setVisible(!registrarNuevo);
        panelSocioNuevo.setManaged(registrarNuevo);
        panelSocioNuevo.setVisible(registrarNuevo);
    }

    private void mostrarCampos(String seleccionado) {
        GridPane[] paneles = {panelLibre, panelClases, panelPersonalizada};
        String[] tipos = {"Libre", "Clases", "Personalizada"};
        for (int i = 0; i < paneles.length; i++) {
            boolean mostrar = tipos[i].equals(seleccionado);
            paneles[i].setManaged(mostrar);
            paneles[i].setVisible(mostrar);
        }
    }
}
