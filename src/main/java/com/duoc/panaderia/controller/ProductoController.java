package com.duoc.panaderia.controller;

import com.duoc.panaderia.dao.ProductoDaoException;
import com.duoc.panaderia.model.Pan;
import com.duoc.panaderia.model.Pastel;
import com.duoc.panaderia.model.Producto;
import com.duoc.panaderia.repository.ProductoRepository;
import com.duoc.panaderia.repository.ProductoRepositoryImpl;
import javafx.beans.property.SimpleStringProperty;
import javafx.collections.FXCollections;
import javafx.fxml.FXML;
import javafx.scene.control.*;
import javafx.scene.control.cell.PropertyValueFactory;
import javafx.scene.layout.HBox;

import java.util.Collections;
import java.util.List;
import java.util.Optional;

public class ProductoController {
    private static final String TIPO_PAN = "Pan";
    private static final String TIPO_PASTEL = "Pastel";

    private Producto productoSeleccionado = null;
    private final ProductoRepository repo;

    public ProductoController() {
        this.repo = new ProductoRepositoryImpl();
    }

    // Controles del Formulario
    @FXML private TextField txtId;
    @FXML private TextField txtDescripcion;
    @FXML private TextField txtStock;
    @FXML private TextField txtPrecio;
    @FXML private TextField txtBuscarId;
    @FXML private ComboBox<String> cmbTipoProducto;
    @FXML private ComboBox<String> cmbTipoPan;
    @FXML private ComboBox<String> cmbSabor;
    @FXML private CheckBox chkVegano;
    @FXML private CheckBox chkIntegral;
    @FXML private CheckBox chkRelleno;
    @FXML private HBox boxPan;
    @FXML private HBox boxPastel;
    @FXML private Label lblModo;
    @FXML private Button btnGuardar;
    @FXML private Button btnActualizar;
    @FXML public Button btnEliminar;

    // Controles de la Tabla (lista la superclase Producto)
    @FXML private TableView<Producto> tableProductos;
    @FXML private TableColumn<Producto, Long> colId;
    @FXML private TableColumn<Producto, String> colDescripcion;
    @FXML private TableColumn<Producto, String> colTipo;
    @FXML private TableColumn<Producto, String> colVegano;
    @FXML private TableColumn<Producto, Integer> colStock;
    @FXML private TableColumn<Producto, Double> colPrecio;
    @FXML private TableColumn<Producto, String> colNivelStock;

    @FXML
    public void initialize() {
        configurarFormulario();
        configurarColumnas();
        cargarTabla();

        // Escucha selección de fila en la tabla
        tableProductos.getSelectionModel().selectedItemProperty().addListener((obs, anterior, seleccionado) -> {
            if (seleccionado != null) {
                cargarProductoEnFormulario(seleccionado);
            }
        });
    }

    private void configurarFormulario() {
        // Los campos String con opciones se cargan en ComboBox y se validan contra la misma lista
        cmbTipoProducto.setItems(FXCollections.observableArrayList(TIPO_PAN, TIPO_PASTEL));
        cmbTipoPan.setItems(FXCollections.observableArrayList(Pan.TIPOS_PAN));
        cmbSabor.setItems(FXCollections.observableArrayList(Pastel.SABORES));

        cmbTipoProducto.valueProperty().addListener((obs, anterior, actual) -> {
            boolean esPan = TIPO_PAN.equals(actual);
            boolean esPastel = TIPO_PASTEL.equals(actual);
            boxPan.setVisible(esPan);
            boxPan.setManaged(esPan);
            boxPastel.setVisible(esPastel);
            boxPastel.setManaged(esPastel);
        });
        cmbTipoProducto.getSelectionModel().selectFirst();
    }

    private void configurarColumnas() {
        colId.setCellValueFactory(new PropertyValueFactory<>("id"));
        colDescripcion.setCellValueFactory(new PropertyValueFactory<>("descripcion"));
        colStock.setCellValueFactory(new PropertyValueFactory<>("stock"));
        colPrecio.setCellValueFactory(new PropertyValueFactory<>("precio"));

        colVegano.setCellValueFactory(cellData ->
                new SimpleStringProperty(cellData.getValue().getVegano() ? "Sí" : "No"));

        colTipo.setCellValueFactory(cellData -> {
            Producto p = cellData.getValue();
            if (p instanceof Pan) {
                Pan pan = (Pan) p;
                return new SimpleStringProperty("Pan " + pan.getTipoPan() + (pan.isEsIntegral() ? " (integral)" : ""));
            } else if (p instanceof Pastel) {
                Pastel pastel = (Pastel) p;
                return new SimpleStringProperty("Pastel " + pastel.getSabor()
                        + (pastel.isLlevaRelleno() ? " (con relleno)" : " (sin relleno)"));
            }
            return new SimpleStringProperty("Otro");
        });

        // Columna calculada: NO se persiste en la base de datos
        colNivelStock.setCellValueFactory(cellData ->
                new SimpleStringProperty(calcularNivelStock(cellData.getValue().getStock())));
        colNivelStock.setCellFactory(col -> new TableCell<Producto, String>() {
            @Override
            protected void updateItem(String nivel, boolean vacio) {
                super.updateItem(nivel, vacio);
                if (vacio || nivel == null) {
                    setText(null);
                    setStyle("");
                    return;
                }
                setText(nivel);
                if ("Crítico".equals(nivel)) {
                    setStyle("-fx-text-fill: #ff617b; -fx-font-weight: bold;");
                } else if ("Bajo".equals(nivel)) {
                    setStyle("-fx-text-fill: #ffbd83; -fx-font-weight: bold;");
                } else {
                    setStyle("-fx-text-fill: #8edfc1;");
                }
            }
        });
    }

    // Stock menor a 5 'Crítico', menor a 20 'Bajo', en otro caso 'Normal'
    private String calcularNivelStock(int stock) {
        if (stock < 5) {
            return "Crítico";
        } else if (stock < 20) {
            return "Bajo";
        }
        return "Normal";
    }

    private void cargarProductoEnFormulario(Producto producto) {
        this.productoSeleccionado = producto;
        txtId.setText(String.valueOf(producto.getId()));
        txtDescripcion.setText(producto.getDescripcion());
        txtStock.setText(String.valueOf(producto.getStock()));
        txtPrecio.setText(String.valueOf(producto.getPrecio()));
        chkVegano.setSelected(producto.getVegano());

        if (producto instanceof Pan) {
            Pan pan = (Pan) producto;
            cmbTipoProducto.setValue(TIPO_PAN);
            cmbTipoPan.setValue(pan.getTipoPan());
            chkIntegral.setSelected(pan.isEsIntegral());
        } else if (producto instanceof Pastel) {
            Pastel pastel = (Pastel) producto;
            cmbTipoProducto.setValue(TIPO_PASTEL);
            cmbSabor.setValue(pastel.getSabor());
            chkRelleno.setSelected(pastel.isLlevaRelleno());
        }

        cmbTipoProducto.setDisable(true);
        lblModo.setText("MODO: EDITANDO ID #" + producto.getId());
        btnGuardar.setDisable(true);
        btnActualizar.setDisable(false);
        btnEliminar.setDisable(false);
    }

    // ------------------------------------------------------------------
    // CRUD
    // ------------------------------------------------------------------

    @FXML
    public void guardarProducto() {
        if (productoSeleccionado != null) {
            mostrarAlerta("Aviso", "Hay un producto seleccionado. Use 'Actualizar Producto' o 'Limpiar / Nuevo'.");
            return;
        }
        String resultadoReglasDeNegocio = this.reglasDeNegocio();
        // Si no es un texto vacio, entonces entro a una regla de negocio que no se cumplio y el flujo se corta
        if (!resultadoReglasDeNegocio.equals("")) {
            mostrarAlerta("Error", resultadoReglasDeNegocio);
            return;
        }
        try {
            Producto nuevo = construirProducto(null);
            repo.crearProducto(nuevo);
            mostrarInformacion("Producto creado", "Se creó el producto con ID " + nuevo.getId() + ".");
            limpiarFormulario();
            cargarTabla();
        } catch (IllegalArgumentException e) {
            mostrarAlerta("Datos inválidos", e.getMessage());
        } catch (ProductoDaoException e) {
            mostrarAlerta("Error de base de datos", e.getMessage());
        }
    }

    @FXML
    public void actualizarProducto() {
        if (productoSeleccionado == null) {
            mostrarAlerta("Sin selección", "Seleccione un producto de la tabla.");
            return;
        }
        String resultadoReglasDeNegocio = this.reglasDeNegocio();
        if (!resultadoReglasDeNegocio.equals("")) {
            mostrarAlerta("Error", resultadoReglasDeNegocio);
            return;
        }
        try {
            Long id = productoSeleccionado.getId();
            Producto actualizado = construirProducto(id);

            Alert confirmacion = new Alert(Alert.AlertType.CONFIRMATION);
            confirmacion.setTitle("Confirmar actualización");
            confirmacion.setHeaderText("¿Desea guardar los cambios de '" + productoSeleccionado.getDescripcion() + "'?");
            confirmacion.setContentText("Se actualizará el producto con ID " + id + ".");
            Optional<ButtonType> resultado = confirmacion.showAndWait();

            if (resultado.isPresent() && resultado.get() == ButtonType.OK) {
                repo.actualizarProducto(id, actualizado);
                limpiarFormulario();
                cargarTabla();
            }
        } catch (IllegalArgumentException e) {
            mostrarAlerta("Datos inválidos", e.getMessage());
        } catch (ProductoDaoException e) {
            mostrarAlerta("Error de base de datos", e.getMessage());
        }
    }

    @FXML
    public void eliminarProducto() {
        if (productoSeleccionado == null) {
            mostrarAlerta("Sin selección", "Seleccione un producto de la tabla.");
            return;
        }
        Alert eliminarAlerta = new Alert(Alert.AlertType.CONFIRMATION);
        eliminarAlerta.setTitle("Confirmar eliminación");
        eliminarAlerta.setHeaderText("¿Estás seguro de eliminar '" + productoSeleccionado.getDescripcion() + "'?");
        eliminarAlerta.setContentText("Esta acción no se puede deshacer.");

        Optional<ButtonType> resultado = eliminarAlerta.showAndWait();

        if (resultado.isPresent() && resultado.get() == ButtonType.OK) {
            try {
                repo.eliminarProductoPorId(productoSeleccionado.getId());
                limpiarFormulario();
                cargarTabla();
            } catch (ProductoDaoException e) {
                mostrarAlerta("Error de base de datos", e.getMessage());
            }
        }
    }

    // Mostrar por ID
    @FXML
    public void buscarProducto() {
        String texto = txtBuscarId.getText().trim();
        if (texto.isEmpty()) {
            mostrarAlerta("Datos inválidos", "Ingrese un ID para buscar.");
            return;
        }
        try {
            Long id = Long.parseLong(texto);
            if (id <= 0) {
                mostrarAlerta("Datos inválidos", "El ID debe ser un número positivo.");
                return;
            }
            Producto encontrado = repo.obtenerProductoPorId(id);
            if (encontrado == null) {
                mostrarInformacion("Sin resultados", "No existe un producto con ID " + id + ".");
                return;
            }
            // Deja solo el producto encontrado en la tabla y lo selecciona (carga el formulario)
            limpiarFormulario();
            tableProductos.setItems(FXCollections.observableArrayList(Collections.singletonList(encontrado)));
            tableProductos.getSelectionModel().selectFirst();
        } catch (NumberFormatException e) {
            mostrarAlerta("Datos inválidos", "El ID debe ser un número entero.");
        } catch (ProductoDaoException e) {
            mostrarAlerta("Error de base de datos", e.getMessage());
        }
    }

    @FXML
    public void listarProductos() {
        limpiarFormulario();
        txtBuscarId.clear();
        cargarTabla();
    }

    @FXML
    public void limpiarFormulario() {
        productoSeleccionado = null;
        txtId.clear();
        txtDescripcion.clear();
        txtStock.clear();
        txtPrecio.clear();
        chkVegano.setSelected(false);
        chkIntegral.setSelected(false);
        chkRelleno.setSelected(false);
        cmbTipoPan.setValue(null);
        cmbSabor.setValue(null);
        cmbTipoProducto.setDisable(false);
        cmbTipoProducto.getSelectionModel().selectFirst();
        tableProductos.getSelectionModel().clearSelection();

        lblModo.setText("MODO: NUEVO PRODUCTO");
        btnGuardar.setDisable(false);
        btnActualizar.setDisable(true);
        btnEliminar.setDisable(true);
    }

    private void cargarTabla() {
        try {
            List<Producto> lista = repo.obtenerProductos();
            tableProductos.setItems(FXCollections.observableArrayList(lista));
        } catch (ProductoDaoException e) {
            mostrarAlerta("Error de base de datos", e.getMessage());
        }
    }

    // ------------------------------------------------------------------
    // Validaciones del formulario y construcción del modelo
    // ------------------------------------------------------------------

    private Producto construirProducto(Long id) {
        String descripcion = txtDescripcion.getText().trim();
        int stock = Integer.parseInt(txtStock.getText().trim());
        double precio = Double.parseDouble(txtPrecio.getText().trim().replace(',', '.'));
        boolean vegano = chkVegano.isSelected();

        // Los setters del modelo vuelven a validar (segunda barrera)
        if (TIPO_PAN.equals(cmbTipoProducto.getValue())) {
            return new Pan(id, vegano, descripcion, stock, precio, chkIntegral.isSelected(), cmbTipoPan.getValue());
        }
        return new Pastel(id, vegano, descripcion, stock, precio, chkRelleno.isSelected(), cmbSabor.getValue());
    }

    private String reglasDeNegocio() {
        String mensaje = "";

        String tipo = cmbTipoProducto.getValue();
        if (tipo == null || !(TIPO_PAN.equals(tipo) || TIPO_PASTEL.equals(tipo))) {
            mensaje += "Debe seleccionar el tipo de producto (Pan o Pastel).\n";
        }

        String descripcion = txtDescripcion.getText().trim();
        if (descripcion.isEmpty()) {
            mensaje += "Descripcion no puede estar vacia.\n";
        } else if (descripcion.length() > 100) {
            mensaje += "Descripcion no puede superar los 100 caracteres.\n";
        }

        try {
            int stock = Integer.parseInt(txtStock.getText().trim());
            if (stock < 0 || stock > 999999) {
                mensaje += "Stock solo puede estar entre 0 y 999999.\n";
            }
        } catch (NumberFormatException e) {
            mensaje += "Stock debe ser un numero entero (ej: 10).\n";
        }

        try {
            double precio = Double.parseDouble(txtPrecio.getText().trim().replace(',', '.'));
            if (Double.isNaN(precio) || Double.isInfinite(precio) || precio <= 0) {
                mensaje += "Precio debe ser un numero mayor que 0.\n";
            }
        } catch (NumberFormatException e) {
            mensaje += "Precio debe ser un numero (ej: 1250.5).\n";
        }

        // Los ComboBox se validan contra la lista de opciones
        if (TIPO_PAN.equals(tipo) && (cmbTipoPan.getValue() == null || !Pan.TIPOS_PAN.contains(cmbTipoPan.getValue()))) {
            mensaje += "Seleccione un tipo de pan valido " + Pan.TIPOS_PAN + ".\n";
        }
        if (TIPO_PASTEL.equals(tipo) && (cmbSabor.getValue() == null || !Pastel.SABORES.contains(cmbSabor.getValue()))) {
            mensaje += "Seleccione un sabor valido " + Pastel.SABORES + ".\n";
        }
        return mensaje.trim();
    }

    // ------------------------------------------------------------------
    // Alertas
    // ------------------------------------------------------------------

    private void mostrarAlerta(String titulo, String mensaje) {
        Alert alert = new Alert(Alert.AlertType.WARNING);
        alert.setTitle(titulo);
        alert.setHeaderText(null);
        alert.setContentText(mensaje);
        alert.showAndWait();
    }

    private void mostrarInformacion(String titulo, String mensaje) {
        Alert alert = new Alert(Alert.AlertType.INFORMATION);
        alert.setTitle(titulo);
        alert.setHeaderText(null);
        alert.setContentText(mensaje);
        alert.showAndWait();
    }
}
