package com.example.motorsureft.controller;

import com.example.motorsureft.model.EstadoVehiculo;
import com.example.motorsureft.model.Vehiculo;
import com.example.motorsureft.repository.TallerRepository;
import javafx.beans.property.SimpleStringProperty;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.collections.transformation.FilteredList;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.geometry.Rectangle2D;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.scene.image.Image;
import javafx.scene.image.ImageView;
import javafx.stage.Modality;
import javafx.stage.Screen;
import javafx.stage.Stage;

import java.io.File;
import java.text.NumberFormat;
import java.util.Locale;

public class MainController {

    @FXML private Label lblCuposAutos;
    @FXML private Label lblCuposMotos;
    @FXML private Label lblCuposCamiones;
    @FXML private Label lblTotalVehiculos;
    @FXML private Label lblValorTotal;
    @FXML private TextField txtBuscar;
    @FXML private ComboBox<String> cmbFiltroTipo;

    @FXML private TableView<Vehiculo> tablaVehiculos;
    @FXML private TableColumn<Vehiculo, String> colPatente;
    @FXML private TableColumn<Vehiculo, String> colTipo;
    @FXML private TableColumn<Vehiculo, String> colVehiculo;
    @FXML private TableColumn<Vehiculo, String> colPropietario;
    @FXML private TableColumn<Vehiculo, String> colEstado;
    @FXML private TableColumn<Vehiculo, String> colCosto;

    @FXML private ImageView imgPreview;
    @FXML private Label lblSinImagen;
    @FXML private Label lblDetalleTitulo;
    @FXML private Label lblDetalleTecnico;
    @FXML private Label lblDetallePropietario;
    @FXML private Label lblDetalleFlujo;

    @FXML private Button btnAvanzarEstado;
    @FXML private Button btnEditar;
    @FXML private Button btnEliminar;
    @FXML private Label lblMensajeEstado;

    private final TallerRepository repository = new TallerRepository();
    private final ObservableList<Vehiculo> listaMaestra = FXCollections.observableArrayList();
    private FilteredList<Vehiculo> listaFiltrada;
    private final NumberFormat formatoMoneda = NumberFormat.getCurrencyInstance(new Locale("es", "CL"));

    @FXML
    public void initialize() {
        configurarTabla();
        configurarFiltros();
        cargarDatosDesdeBD();

        tablaVehiculos.getSelectionModel().selectedItemProperty().addListener((obs, oldSel, newSel) -> {
            actualizarPanelDetalle(newSel);
        });
    }

    private void configurarTabla() {
        colPatente.setCellValueFactory(d -> new SimpleStringProperty(d.getValue().getPatente()));
        colTipo.setCellValueFactory(d -> new SimpleStringProperty(d.getValue().getTipo()));
        colVehiculo.setCellValueFactory(d -> new SimpleStringProperty(
                d.getValue().getMarca() + " " + d.getValue().getModelo() + " (" + d.getValue().getAnioFabricacion() + ")"));
        colPropietario.setCellValueFactory(d -> new SimpleStringProperty(
                d.getValue().getPropietario().getNombre() + " [" + d.getValue().getPropietario().getRut() + "]"));
        colEstado.setCellValueFactory(d -> new SimpleStringProperty(d.getValue().getEstado().getEtiqueta()));
        colCosto.setCellValueFactory(d -> new SimpleStringProperty(
                formatoMoneda.format(d.getValue().calcularCostoMantencion())));

        tablaVehiculos.setRowFactory(tv -> new TableRow<>() {
            @Override
            protected void updateItem(Vehiculo item, boolean empty) {
                super.updateItem(item, empty);
                getStyleClass().removeAll("fila-recibido", "fila-reparacion", "fila-listo", "fila-entregado");
                if (!empty && item != null) {
                    switch (item.getEstado()) {
                        case RECIBIDO:
                            getStyleClass().add("fila-recibido");
                            break;
                        case EN_REPARACION:
                            getStyleClass().add("fila-reparacion");
                            break;
                        case LISTO:
                            getStyleClass().add("fila-listo");
                            break;
                        case ENTREGADO:
                            getStyleClass().add("fila-entregado");
                            break;
                    }
                }
            }
        });
    }

    private void configurarFiltros() {
        cmbFiltroTipo.setItems(FXCollections.observableArrayList("Todos", "Auto", "Motocicleta", "Camión"));
        cmbFiltroTipo.setValue("Todos");

        listaFiltrada = new FilteredList<>(listaMaestra, p -> true);
        tablaVehiculos.setItems(listaFiltrada);

        txtBuscar.textProperty().addListener((obs, oldVal, newVal) -> aplicarFiltros());
        cmbFiltroTipo.valueProperty().addListener((obs, oldVal, newVal) -> aplicarFiltros());
    }

    private void aplicarFiltros() {
        String texto = (txtBuscar.getText() == null) ? "" : txtBuscar.getText().trim().toLowerCase();
        String tipoSeleccionado = cmbFiltroTipo.getValue();

        listaFiltrada.setPredicate(v -> {
            boolean coincideTipo = "Todos".equals(tipoSeleccionado) || v.getTipo().equalsIgnoreCase(tipoSeleccionado);
            boolean coincideBusqueda = texto.isEmpty()
                    || v.getPatente().toLowerCase().contains(texto)
                    || v.getPropietario().getNombre().toLowerCase().contains(texto)
                    || v.getPropietario().getRut().toLowerCase().contains(texto);
            return coincideTipo && coincideBusqueda;
        });
    }

    public void cargarDatosDesdeBD() {
        try {
            listaMaestra.setAll(repository.obtenerTodosLosVehiculos());
            actualizarIndicadores();
            actualizarPanelDetalle(tablaVehiculos.getSelectionModel().getSelectedItem());
        } catch (Exception e) {
            mostrarError("Error de conexión con la base de datos", "No se pudieron cargar los datos: " + e.getMessage());
        }
    }

    private void actualizarIndicadores() {
        int total = listaMaestra.size();
        double sumaCostos = listaMaestra.stream().mapToDouble(Vehiculo::calcularCostoMantencion).sum();
        lblTotalVehiculos.setText("Vehículos registrados: " + total);
        lblValorTotal.setText("Total estimado: " + formatoMoneda.format(sumaCostos));

        long autosActivos = listaMaestra.stream()
                .filter(v -> v.getEstado() != EstadoVehiculo.ENTREGADO && "Auto".equals(v.getTipo())).count();
        long motosActivas = listaMaestra.stream()
                .filter(v -> v.getEstado() != EstadoVehiculo.ENTREGADO && "Motocicleta".equals(v.getTipo())).count();
        long camionesActivos = listaMaestra.stream()
                .filter(v -> v.getEstado() != EstadoVehiculo.ENTREGADO && "Camión".equals(v.getTipo())).count();

        lblCuposAutos.setText("Autos: " + autosActivos + "/10");
        lblCuposMotos.setText("Motocicletas: " + motosActivas + "/6");
        lblCuposCamiones.setText("Camiones: " + camionesActivos + "/3");
    }

    private void actualizarPanelDetalle(Vehiculo v) {
        if (v == null) {
            imgPreview.setImage(null);
            lblSinImagen.setVisible(true);
            lblDetalleTitulo.setText("Sin selección");
            lblDetalleTecnico.setText("—");
            lblDetallePropietario.setText("—");
            btnAvanzarEstado.setDisable(true);
            btnEditar.setDisable(true);
            btnEliminar.setDisable(true);
            return;
        }

        lblDetalleTitulo.setText(v.getPatente() + " — " + v.getTipo() + " (" + v.getEstado().getEtiqueta() + ")");
        lblDetalleTecnico.setText(v.generarDetalleOrden() + " | Km: " + v.getKilometraje());
        lblDetallePropietario.setText("Propietario: " + v.getPropietario().getNombre() + " | Tel: " + v.getPropietario().getTelefono());

        boolean editable = v.esEditableOEliminable();
        btnAvanzarEstado.setDisable(!editable);
        btnEditar.setDisable(!editable);
        btnEliminar.setDisable(!editable);

        if (v.getRutaImagen() != null && !v.getRutaImagen().isBlank()) {
            File archivo = new File(v.getRutaImagen());
            if (archivo.exists()) {
                imgPreview.setImage(new Image(archivo.toURI().toString()));
                lblSinImagen.setVisible(false);
                return;
            }
        }
        imgPreview.setImage(null);
        lblSinImagen.setVisible(true);
    }

    @FXML
    private void onNuevoVehiculo() {
        abrirFormularioModal(null);
    }

    @FXML
    private void onEditarVehiculo() {
        Vehiculo seleccionado = tablaVehiculos.getSelectionModel().getSelectedItem();
        if (seleccionado == null) return;
        abrirFormularioModal(seleccionado);
    }


    private void abrirFormularioModal(Vehiculo vehiculoEditar) {
        try {
            FXMLLoader loader = new FXMLLoader(
                    getClass().getResource(
                            "/com/example/motorsureft/formulario-vehiculo.fxml"
                    )
            );

            Parent root = loader.load();

            FormularioVehiculoController controller = loader.getController();
            controller.inicializarDatos(repository, vehiculoEditar);

            Stage stage = new Stage();
            stage.setTitle(
                    vehiculoEditar == null
                            ? "Registrar Vehículo — MotorSur"
                            : "Editar Vehículo — MotorSur"
            );

            stage.initModality(Modality.APPLICATION_MODAL);
            stage.initOwner(tablaVehiculos.getScene().getWindow());

            Rectangle2D pantalla = Screen.getPrimary().getVisualBounds();

            double anchoModal = Math.min(780, pantalla.getWidth() * 0.92);
            double altoModal = Math.min(640, pantalla.getHeight() * 0.88);

            Scene scene = new Scene(root, anchoModal, altoModal);

            var css = getClass().getResource(
                    "/com/example/motorsureft/estilos.css"
            );

            if (css != null) {
                scene.getStylesheets().add(css.toExternalForm());
            }

            stage.setScene(scene);
            stage.setResizable(true);
            stage.showAndWait();

            if (controller.isGuardadoExitoso()) {
                cargarDatosDesdeBD();

                lblMensajeEstado.setText(
                        vehiculoEditar == null
                                ? "Vehículo registrado correctamente."
                                : "Vehículo actualizado correctamente."
                );
            }

        } catch (Exception e) {
            e.printStackTrace();
            mostrarError("Error al abrir formulario", e.getMessage());
        }
    }


    @FXML
    private void onAvanzarEstado() {
        Vehiculo seleccionado = tablaVehiculos.getSelectionModel().getSelectedItem();
        if (seleccionado == null) return;

        try {
            repository.avanzarEstadoVehiculo(seleccionado);
            cargarDatosDesdeBD();
            lblMensajeEstado.setText("Estado de " + seleccionado.getPatente() + " actualizado a: " + seleccionado.getEstado().getEtiqueta());
        } catch (Exception e) {
            mostrarError("No se puede avanzar estado", e.getMessage());
        }
    }

    @FXML
    private void onEliminarVehiculo() {
        Vehiculo seleccionado = tablaVehiculos.getSelectionModel().getSelectedItem();
        if (seleccionado == null) return;

        Alert confirmacion = new Alert(Alert.AlertType.CONFIRMATION);
        confirmacion.setTitle("Confirmar eliminación");
        confirmacion.setHeaderText("¿Eliminar el vehículo " + seleccionado.getPatente() + "?");
        confirmacion.setContentText("Esta acción eliminará permanentemente el registro de la base de datos.");

        if (confirmacion.showAndWait().orElse(ButtonType.CANCEL) == ButtonType.OK) {
            try {
                repository.eliminarVehiculo(seleccionado);
                cargarDatosDesdeBD();
                lblMensajeEstado.setText("Vehículo " + seleccionado.getPatente() + " eliminado.");
            } catch (Exception e) {
                mostrarError("Error al eliminar", e.getMessage());
            }
        }
    }

    private void mostrarError(String titulo, String mensaje) {
        Alert alert = new Alert(Alert.AlertType.ERROR);
        alert.setTitle(titulo);
        alert.setHeaderText(titulo);
        alert.setContentText(mensaje);
        alert.showAndWait();
    }
}