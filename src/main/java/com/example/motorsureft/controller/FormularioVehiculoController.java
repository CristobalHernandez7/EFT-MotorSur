package com.example.motorsureft.controller;

import com.example.motorsureft.model.*;
import com.example.motorsureft.repository.TallerRepository;
import javafx.collections.FXCollections;
import javafx.fxml.FXML;
import javafx.scene.control.Alert;
import javafx.scene.control.ComboBox;
import javafx.scene.control.Label;
import javafx.scene.control.TextField;
import javafx.scene.image.Image;
import javafx.scene.image.ImageView;
import javafx.stage.FileChooser;
import javafx.stage.Stage;

import java.io.File;

public class FormularioVehiculoController {

    @FXML private Label lblTituloFormulario;
    @FXML private ComboBox<Propietario> cmbPropietarioExistente;
    @FXML private TextField txtRut;
    @FXML private TextField txtNombreProp;
    @FXML private TextField txtTelefono;

    @FXML private ComboBox<String> cmbTipo;
    @FXML private TextField txtPatente;
    @FXML private TextField txtMarca;
    @FXML private TextField txtModelo;
    @FXML private TextField txtAnio;
    @FXML private TextField txtKilometraje;

    @FXML private TextField txtPuertas;
    @FXML private ComboBox<String> cmbCombustible;
    @FXML private TextField txtCilindrada;
    @FXML private ComboBox<String> cmbTipoUso;
    @FXML private TextField txtCarga;
    @FXML private TextField txtEjes;

    @FXML private ImageView imgFotoForm;
    @FXML private Label lblSinFotoForm;

    private TallerRepository repository;
    private Vehiculo vehiculoEnEdicion;
    private String rutaImagenSeleccionada;
    private boolean guardadoExitoso = false;

    @FXML
    public void initialize() {
        cmbTipo.setItems(FXCollections.observableArrayList("Auto", "Motocicleta", "Camión"));
        cmbCombustible.setItems(FXCollections.observableArrayList(Auto.COMBUSTIBLES_VALIDOS));
        cmbTipoUso.setItems(FXCollections.observableArrayList(Motocicleta.USOS_VALIDOS));

        cmbTipo.valueProperty().addListener((obs, oldVal, newVal) -> habilitarCamposPorTipo(newVal));
        cmbTipo.setValue("Auto");

        cmbPropietarioExistente.valueProperty().addListener((obs, oldVal, prop) -> {
            if (prop != null) {
                txtRut.setText(prop.getRut());
                txtNombreProp.setText(prop.getNombre());
                txtTelefono.setText(prop.getTelefono());
            }
        });
    }

    public void inicializarDatos(TallerRepository repository, Vehiculo vehiculoEditar) {
        this.repository = repository;
        this.vehiculoEnEdicion = vehiculoEditar;

        try {
            cmbPropietarioExistente.setItems(FXCollections.observableArrayList(repository.obtenerTodosLosPropietarios()));
        } catch (Exception ignored) {}

        if (vehiculoEditar != null) {
            lblTituloFormulario.setText("Editar Vehículo — " + vehiculoEditar.getPatente());
            txtRut.setText(vehiculoEditar.getPropietario().getRut());
            txtNombreProp.setText(vehiculoEditar.getPropietario().getNombre());
            txtTelefono.setText(vehiculoEditar.getPropietario().getTelefono());

            cmbTipo.setValue(vehiculoEditar.getTipo());
            cmbTipo.setDisable(true);
            txtPatente.setText(vehiculoEditar.getPatente());
            txtPatente.setDisable(true); // RF4: patente no es editable
            txtMarca.setText(vehiculoEditar.getMarca());
            txtModelo.setText(vehiculoEditar.getModelo());
            txtAnio.setText(String.valueOf(vehiculoEditar.getAnioFabricacion()));
            txtKilometraje.setText(String.valueOf(vehiculoEditar.getKilometraje()));

            if (vehiculoEditar instanceof Auto) {
                Auto a = (Auto) vehiculoEditar;
                txtPuertas.setText(String.valueOf(a.getNumeroPuertas()));
                cmbCombustible.setValue(a.getCombustible());
            } else if (vehiculoEditar instanceof Motocicleta) {
                Motocicleta m = (Motocicleta) vehiculoEditar;
                txtCilindrada.setText(String.valueOf(m.getCilindrada()));
                cmbTipoUso.setValue(m.getTipoUso());
            } else if (vehiculoEditar instanceof Camion) {
                Camion c = (Camion) vehiculoEditar;
                txtCarga.setText(String.valueOf(c.getCapacidadCarga()));
                txtEjes.setText(String.valueOf(c.getCantidadEjes()));
            }

            rutaImagenSeleccionada = vehiculoEditar.getRutaImagen();
            cargarImagenPreview(rutaImagenSeleccionada);
        }
    }

    // Requisito RF6: solo quedan habilitados los datos propios del tipo seleccionado
    private void habilitarCamposPorTipo(String tipo) {
        boolean esAuto = "Auto".equals(tipo);
        boolean esMoto = "Motocicleta".equals(tipo);
        boolean esCamion = "Camión".equals(tipo);

        txtPuertas.setDisable(!esAuto);
        cmbCombustible.setDisable(!esAuto);

        txtCilindrada.setDisable(!esMoto);
        cmbTipoUso.setDisable(!esMoto);

        txtCarga.setDisable(!esCamion);
        txtEjes.setDisable(!esCamion);
    }

    @FXML
    private void onLimpiarPropietario() {
        cmbPropietarioExistente.setValue(null);
        txtRut.clear();
        txtNombreProp.clear();
        txtTelefono.clear();
    }

    @FXML
    private void onSeleccionarImagen() {
        FileChooser chooser = new FileChooser();
        chooser.setTitle("Seleccionar imagen del vehículo");
        chooser.getExtensionFilters().add(
                new FileChooser.ExtensionFilter("Imágenes (*.png, *.jpg, *.jpeg)", "*.png", "*.jpg", "*.jpeg")
        );
        File archivo = chooser.showOpenDialog(txtPatente.getScene().getWindow());
        if (archivo != null) {
            rutaImagenSeleccionada = archivo.getAbsolutePath();
            cargarImagenPreview(rutaImagenSeleccionada);
        }
    }

    private void cargarImagenPreview(String ruta) {
        if (ruta != null && !ruta.isBlank()) {
            File f = new File(ruta);
            if (f.exists()) {
                imgFotoForm.setImage(new Image(f.toURI().toString()));
                lblSinFotoForm.setVisible(false);
                return;
            }
        }
        imgFotoForm.setImage(null);
        lblSinFotoForm.setVisible(true);
    }

    @FXML
    private void onGuardar() {
        try {
            if (rutaImagenSeleccionada == null || rutaImagenSeleccionada.isBlank()) {
                throw new IllegalArgumentException("Debe seleccionar una imagen representativa del vehículo (Requisito R3).");
            }

            Propietario propietario = new Propietario(
                    txtRut.getText(),
                    txtNombreProp.getText(),
                    txtTelefono.getText()
            );

            int anio = parsearEntero(txtAnio.getText(), "El año de fabricación debe ser un número entero válido.");
            int km = parsearEntero(txtKilometraje.getText(), "El kilometraje debe ser un número entero válido.");
            String tipo = cmbTipo.getValue();
            int idExistente = (vehiculoEnEdicion != null) ? vehiculoEnEdicion.getId() : 0;
            EstadoVehiculo estadoActual = (vehiculoEnEdicion != null) ? vehiculoEnEdicion.getEstado() : EstadoVehiculo.RECIBIDO;

            Vehiculo vehiculoConstruido;
            switch (tipo) {
                case "Auto":
                    int puertas = parsearEntero(txtPuertas.getText(), "La cantidad de puertas debe ser un número entero.");
                    vehiculoConstruido = new Auto(idExistente, txtPatente.getText(), txtMarca.getText(), txtModelo.getText(),
                            anio, km, estadoActual, rutaImagenSeleccionada, propietario, puertas, cmbCombustible.getValue());
                    break;
                case "Motocicleta":
                    int cc = parsearEntero(txtCilindrada.getText(), "La cilindrada debe ser un número entero en cc.");
                    vehiculoConstruido = new Motocicleta(idExistente, txtPatente.getText(), txtMarca.getText(), txtModelo.getText(),
                            anio, km, estadoActual, rutaImagenSeleccionada, propietario, cc, cmbTipoUso.getValue());
                    break;
                case "Camión":
                    double carga = parsearDouble(txtCarga.getText(), "La capacidad de carga debe ser un número válido en toneladas.");
                    int ejes = parsearEntero(txtEjes.getText(), "La cantidad de ejes debe ser un número entero.");
                    vehiculoConstruido = new Camion(idExistente, txtPatente.getText(), txtMarca.getText(), txtModelo.getText(),
                            anio, km, estadoActual, rutaImagenSeleccionada, propietario, carga, ejes);
                    break;
                default:
                    throw new IllegalArgumentException("Seleccione un tipo de vehículo válido.");
            }

            if (vehiculoEnEdicion == null) {
                repository.registrarVehiculo(vehiculoConstruido);
            } else {
                repository.editarVehiculo(vehiculoConstruido);
            }

            guardadoExitoso = true;
            cerrarVentana();
        } catch (Exception e) {
            Alert alert = new Alert(Alert.AlertType.WARNING);
            alert.setTitle("Validación de datos");
            alert.setHeaderText("Por favor corrija los siguientes datos:");
            alert.setContentText(e.getMessage());
            alert.showAndWait();
        }
    }

    private int parsearEntero(String texto, String mensajeError) {
        try {
            return Integer.parseInt(texto.trim());
        } catch (Exception e) {
            throw new IllegalArgumentException(mensajeError);
        }
    }

    private double parsearDouble(String texto, String mensajeError) {
        try {
            return Double.parseDouble(texto.trim().replace(",", "."));
        } catch (Exception e) {
            throw new IllegalArgumentException(mensajeError);
        }
    }

    @FXML
    private void onCancelar() {
        cerrarVentana();
    }

    private void cerrarVentana() {
        ((Stage) txtPatente.getScene().getWindow()).close();
    }

    public boolean isGuardadoExitoso() {
        return guardadoExitoso;
    }
}
