package cl.bicirapida.controller;

import cl.bicirapida.model.*;
import cl.bicirapida.persistence.EquipoRepository;
import javafx.beans.property.SimpleStringProperty;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.stage.Modality;
import javafx.stage.Stage;

import java.util.List;
import java.util.Locale;

public class PrincipalController {

    @FXML private TextField txtBuscar;
    @FXML private TableView<Equipo> tablaEquipos;
    @FXML private TableColumn<Equipo, String> colCodigo;
    @FXML private TableColumn<Equipo, String> colTipo;
    @FXML private TableColumn<Equipo, String> colModelo;
    @FXML private TableColumn<Equipo, String> colCliente;
    @FXML private TableColumn<Equipo, String> colEstado;
    @FXML private TableColumn<Equipo, String> colCosto;
    @FXML private Label lblEstadoSistema;

    private EquipoRepository repository;
    private final ObservableList<Equipo> datos = FXCollections.observableArrayList();

    public void setRepository(EquipoRepository repository) {
        this.repository = repository;
        cargarDatos();
    }

    @FXML
    public void initialize() {
        colCodigo.setCellValueFactory(c -> new SimpleStringProperty(c.getValue().getCodigo()));
        colTipo.setCellValueFactory(c -> new SimpleStringProperty(c.getValue().getTipoNombre()));
        colModelo.setCellValueFactory(c -> new SimpleStringProperty(c.getValue().getModelo()));
        colCliente.setCellValueFactory(c -> new SimpleStringProperty(
                c.getValue().getCliente() != null ? c.getValue().getCliente().toString() : "Sin cliente"));
        colEstado.setCellValueFactory(c -> new SimpleStringProperty(c.getValue().getEstado()));
        colCosto.setCellValueFactory(c -> new SimpleStringProperty(
                String.format(Locale.US, "$%,.0f", c.getValue().calcularCostoJornada())));

        tablaEquipos.setItems(datos);

        if (txtBuscar != null) {
            txtBuscar.textProperty().addListener((obs, oldVal, newVal) -> filtrar(newVal));
        }
    }

    private void cargarDatos() {
        if (repository == null) return;
        datos.setAll(repository.listarTodos());
        if (lblEstadoSistema != null) {
            lblEstadoSistema.setText("Equipos cargados: " + datos.size());
        }
    }

    private void filtrar(String texto) {
        if (repository == null) return;
        List<Equipo> todos = repository.listarTodos();
        if (texto == null || texto.isBlank()) {
            datos.setAll(todos);
            return;
        }
        String q = texto.trim().toLowerCase();
        datos.setAll(todos.stream().filter(e ->
                (e.getCodigo() != null && e.getCodigo().toLowerCase().contains(q)) ||
                        (e.getModelo() != null && e.getModelo().toLowerCase().contains(q)) ||
                        (e.getCliente() != null && (
                                (e.getCliente().getRut() != null && e.getCliente().getRut().toLowerCase().contains(q)) ||
                                        (e.getCliente().getNombre() != null && e.getCliente().getNombre().toLowerCase().contains(q))
                        ))
        ).toList());
    }

    @FXML
    private void onNuevoEquipo() {
        abrirFormulario(null);
    }

    @FXML
    private void onEditarEquipo() {
        Equipo seleccionado = tablaEquipos.getSelectionModel().getSelectedItem();
        if (seleccionado == null) {
            mostrarAlerta("Selecciona un equipo de la tabla para editar.");
            return;
        }
        abrirFormulario(seleccionado);
    }

    @FXML
    private void onEliminarEquipo() {
        Equipo seleccionado = tablaEquipos.getSelectionModel().getSelectedItem();
        if (seleccionado == null) {
            mostrarAlerta("Selecciona un equipo de la tabla para eliminar.");
            return;
        }
        if (repository != null && repository.eliminar(seleccionado.getCodigo())) {
            cargarDatos();
            if (lblEstadoSistema != null) {
                lblEstadoSistema.setText("Equipo eliminado: " + seleccionado.getCodigo());
            }
        } else {
            mostrarAlerta("No se pudo eliminar el equipo.");
        }
    }

    @FXML
    private void onVerRevision() {
        Equipo seleccionado = tablaEquipos.getSelectionModel().getSelectedItem();
        if (seleccionado == null) {
            mostrarAlerta("Selecciona un equipo para ver su revisión.");
            return;
        }
        String detalle = (seleccionado instanceof IRequeribleRevision rev)
                ? rev.obtenerDetalleRevision()
                : "Sin detalle de revisión.";
        mostrarAlerta(detalle);
    }

    @FXML
    private void onRefrescar() {
        cargarDatos();
    }

    private void abrirFormulario(Equipo equipoEditar) {
        try {
            FXMLLoader loader = new FXMLLoader(getClass().getResource("/cl/bicirapida/view/FormularioEquipoView.fxml"));
            Parent root = loader.load();

            FormularioEquipoController ctrl = loader.getController();
            ctrl.setContexto(repository, equipoEditar);

            Stage stage = new Stage();
            stage.setTitle(equipoEditar == null ? "Nuevo Equipo" : "Editar Equipo");
            stage.initModality(Modality.APPLICATION_MODAL);
            stage.setScene(new Scene(root));
            stage.showAndWait();

            cargarDatos();
        } catch (Exception e) {
            mostrarAlerta("Error al abrir formulario: " + e.getMessage());
        }
    }

    private void mostrarAlerta(String mensaje) {
        Alert alert = new Alert(Alert.AlertType.INFORMATION);
        alert.setHeaderText(null);
        alert.setContentText(mensaje);
        alert.showAndWait();
    }
}