package cl.bicirapida.controller;

import cl.bicirapida.model.*;
import cl.bicirapida.persistence.EquipoRepository;
import javafx.collections.FXCollections;
import javafx.fxml.FXML;
import javafx.scene.control.*;
import javafx.stage.Stage;

public class FormularioEquipoController {

    @FXML private ComboBox<String> cmbTipo;
    @FXML private TextField txtCodigo;
    @FXML private TextField txtModelo;
    @FXML private TextField txtPeso;
    @FXML private TextField txtTarifa;
    @FXML private ComboBox<String> cmbEstado;

    @FXML private TextField txtCambios;
    @FXML private ComboBox<String> cmbTipoFreno;

    @FXML private TextField txtAutonomia;
    @FXML private TextField txtPotencia;

    @FXML private ComboBox<Cliente> cmbClienteExistente;
    @FXML private TextField txtRutCliente;
    @FXML private TextField txtNombreCliente;
    @FXML private TextField txtTelefonoCliente;

    @FXML private Label lblError;

    private EquipoRepository repository;
    private Equipo equipoEdicion;

    @FXML
    public void initialize() {
        cmbTipo.setItems(FXCollections.observableArrayList(
                ConstantesNegocio.TIPO_BICICLETA,
                ConstantesNegocio.TIPO_SCOOTER
        ));
        cmbEstado.setItems(FXCollections.observableArrayList(
                ConstantesNegocio.ESTADO_DISPONIBLE,
                ConstantesNegocio.ESTADO_ARRENDADO,
                ConstantesNegocio.ESTADO_MANTENCION,
                ConstantesNegocio.ESTADO_CERRADO
        ));
        cmbTipoFreno.setItems(FXCollections.observableArrayList(
                "Disco hidráulico",
                "Disco mecánico",
                "V-Brake",
                "Tambor"
        ));

        cmbTipo.getSelectionModel().selectedItemProperty().addListener((obs, oldVal, newVal) -> actualizarCamposTipo(newVal));
        cmbClienteExistente.getSelectionModel().selectedItemProperty().addListener((obs, oldVal, cli) -> {
            if (cli != null) {
                txtRutCliente.setText(cli.getRut());
                txtNombreCliente.setText(cli.getNombre());
                txtTelefonoCliente.setText(cli.getTelefono());
            }
        });
    }

    public void setContexto(EquipoRepository repository, Equipo equipoEdicion) {
        this.repository = repository;
        this.equipoEdicion = equipoEdicion;

        if (repository != null) {
            cmbClienteExistente.setItems(FXCollections.observableArrayList(repository.listarClientes()));
        }

        if (equipoEdicion == null) {
            cmbTipo.getSelectionModel().select(ConstantesNegocio.TIPO_BICICLETA);
            cmbEstado.getSelectionModel().select(ConstantesNegocio.ESTADO_DISPONIBLE);
            cmbTipoFreno.getSelectionModel().selectFirst();
            actualizarCamposTipo(ConstantesNegocio.TIPO_BICICLETA);
        } else {
            cargarEquipoParaEditar(equipoEdicion);
        }
    }

    private void cargarEquipoParaEditar(Equipo eq) {
        cmbTipo.getSelectionModel().select(eq.getTipoNombre());
        cmbTipo.setDisable(true);

        txtCodigo.setText(eq.getCodigo());
        txtCodigo.setDisable(true);

        txtModelo.setText(eq.getModelo());
        txtPeso.setText(String.valueOf(eq.getPesoKg()));
        txtTarifa.setText(String.valueOf(eq.getTarifaBaseJornada()));
        cmbEstado.getSelectionModel().select(eq.getEstado());

        if (eq instanceof Bicicleta b) {
            txtCambios.setText(String.valueOf(b.getCantidadCambios()));
            cmbTipoFreno.getSelectionModel().select(b.getTipoFreno());
        } else if (eq instanceof Scooter s) {
            txtAutonomia.setText(String.valueOf(s.getAutonomiaKm()));
            txtPotencia.setText(String.valueOf(s.getPotenciaWatts()));
        }

        if (eq.getCliente() != null) {
            txtRutCliente.setText(eq.getCliente().getRut());
            txtNombreCliente.setText(eq.getCliente().getNombre());
            txtTelefonoCliente.setText(eq.getCliente().getTelefono());
        }
        actualizarCamposTipo(eq.getTipoNombre());
    }

    private void actualizarCamposTipo(String tipo) {
        boolean esBici = ConstantesNegocio.TIPO_BICICLETA.equals(tipo);
        boolean esScooter = ConstantesNegocio.TIPO_SCOOTER.equals(tipo);

        txtCambios.setDisable(!esBici);
        cmbTipoFreno.setDisable(!esBici);

        txtAutonomia.setDisable(!esScooter);
        txtPotencia.setDisable(!esScooter);
    }

    @FXML
    private void onGuardar() {
        lblError.setText("");
        if (repository == null) {
            lblError.setText("Repositorio no inicializado.");
            return;
        }

        String tipo = cmbTipo.getValue();
        String codigo = txtCodigo.getText() != null ? txtCodigo.getText().trim().toUpperCase() : "";
        String modelo = txtModelo.getText() != null ? txtModelo.getText().trim() : "";
        String estado = cmbEstado.getValue();

        double peso = parseDoubleSeguro(txtPeso.getText(), -1.0);
        double tarifa = parseDoubleSeguro(txtTarifa.getText(), -1.0);

        Cliente selCli = cmbClienteExistente.getValue();
        int idCli = (selCli != null) ? selCli.getId() : 0;
        String rut = txtRutCliente.getText() != null ? txtRutCliente.getText().trim() : "";
        String nombre = txtNombreCliente.getText() != null ? txtNombreCliente.getText().trim() : "";
        String telefono = txtTelefonoCliente.getText() != null ? txtTelefonoCliente.getText().trim() : "";

        Cliente cliente = new Cliente(idCli, rut, nombre, telefono);
        String errCliente = cliente.validar();
        if (!errCliente.isEmpty()) {
            lblError.setText(errCliente);
            return;
        }

        Equipo nuevoEquipo = null;
        if (ConstantesNegocio.TIPO_BICICLETA.equals(tipo)) {
            int cambios = parseIntSeguro(txtCambios.getText(), -1);
            String freno = cmbTipoFreno.getValue();
            nuevoEquipo = new Bicicleta(codigo, modelo, peso, tarifa, estado, cliente, cambios, freno);
        } else if (ConstantesNegocio.TIPO_SCOOTER.equals(tipo)) {
            int autonomia = parseIntSeguro(txtAutonomia.getText(), -1);
            int potencia = parseIntSeguro(txtPotencia.getText(), -1);
            nuevoEquipo = new Scooter(codigo, modelo, peso, tarifa, estado, cliente, autonomia, potencia);
        } else {
            lblError.setText("Selecciona un tipo de equipo.");
            return;
        }

        String resultado;
        if (equipoEdicion == null) {
            resultado = repository.registrar(nuevoEquipo, cliente);
        } else {
            resultado = repository.actualizar(nuevoEquipo);
        }

        if (resultado != null && !resultado.isEmpty()) {
            lblError.setText(resultado);
            return;
        }

        cerrarVentana();
    }

    @FXML
    private void onCancelar() {
        cerrarVentana();
    }

    private void cerrarVentana() {
        Stage stage = (Stage) txtCodigo.getScene().getWindow();
        stage.close();
    }

    private int parseIntSeguro(String val, int porDefecto) {
        if (val == null || val.trim().isEmpty()) return porDefecto;
        try {
            return Integer.parseInt(val.trim());
        } catch (Exception e) {
            return porDefecto;
        }
    }

    private double parseDoubleSeguro(String val, double porDefecto) {
        if (val == null || val.trim().isEmpty()) return porDefecto;
        try {
            return Double.parseDouble(val.trim().replace(",", "."));
        } catch (Exception e) {
            return porDefecto;
        }
    }
}