package controller;

import javafx.collections.FXCollections;
import javafx.fxml.FXML;
import javafx.scene.control.*;
import javafx.scene.control.cell.PropertyValueFactory;
import model.Cliente;
import model.ClienteDAO;

import java.sql.SQLException;
import java.util.List;
import java.util.Optional;

public class ClienteController {

    @FXML private TextField txtDni, txtNombres, txtApellidos, txtTelefono, txtCorreo, txtDireccion, txtBuscar;
    @FXML private ComboBox<String> cmbEstado;
    @FXML private TableView<Cliente> tblClientes;
    @FXML private TableColumn<Cliente, Integer> colId;
    @FXML private TableColumn<Cliente, String> colDni, colNombres, colApellidos, colTelefono,
            colCorreo, colDireccion, colEstado;

    private final ClienteDAO dao = new ClienteDAO();

    @FXML
    public void initialize() {
        colId.setCellValueFactory(new PropertyValueFactory<>("idCliente"));
        colDni.setCellValueFactory(new PropertyValueFactory<>("dni"));
        colNombres.setCellValueFactory(new PropertyValueFactory<>("nombres"));
        colApellidos.setCellValueFactory(new PropertyValueFactory<>("apellidos"));
        colTelefono.setCellValueFactory(new PropertyValueFactory<>("telefono"));
        colCorreo.setCellValueFactory(new PropertyValueFactory<>("correo"));
        colDireccion.setCellValueFactory(new PropertyValueFactory<>("direccion"));
        colEstado.setCellValueFactory(new PropertyValueFactory<>("estadoTexto"));

        cmbEstado.setItems(FXCollections.observableArrayList("Activo", "Inactivo"));
        cmbEstado.getSelectionModel().selectFirst();

        // Al seleccionar una fila, se cargan los datos en el formulario
        tblClientes.getSelectionModel().selectedItemProperty().addListener((obs, anterior, c) -> {
            if (c != null) cargarFormulario(c);
        });

        cargarTabla(null);
    }

    // ---------- Acciones de los botones ----------

    @FXML
    private void onNuevo() {
        limpiarFormulario();
        txtDni.requestFocus();
    }

    @FXML
    private void onGuardar() {
        if (!validar()) return;
        try {
            Cliente c = leerFormulario(0);
            if (dao.existeDni(c.getDni(), 0)) {
                alerta(Alert.AlertType.WARNING, "Ya existe un cliente con el DNI " + c.getDni() + ".");
                return;
            }
            dao.insertar(c);
            alerta(Alert.AlertType.INFORMATION, "Cliente registrado correctamente.");
            limpiarFormulario();
            cargarTabla(null);
        } catch (SQLException e) {
            errorBD(e);
        }
    }

    @FXML
    private void onActualizar() {
        Cliente sel = tblClientes.getSelectionModel().getSelectedItem();
        if (sel == null) {
            alerta(Alert.AlertType.WARNING, "Seleccione un cliente de la tabla antes de actualizar.");
            return;
        }
        if (!validar()) return;
        try {
            Cliente c = leerFormulario(sel.getIdCliente());
            if (dao.existeDni(c.getDni(), c.getIdCliente())) {
                alerta(Alert.AlertType.WARNING, "Ya existe otro cliente con el DNI " + c.getDni() + ".");
                return;
            }
            dao.actualizar(c);
            alerta(Alert.AlertType.INFORMATION, "Cliente actualizado correctamente.");
            limpiarFormulario();
            cargarTabla(null);
        } catch (SQLException e) {
            errorBD(e);
        }
    }

    @FXML
    private void onEliminar() {
        Cliente sel = tblClientes.getSelectionModel().getSelectedItem();
        if (sel == null) {
            alerta(Alert.AlertType.WARNING, "Seleccione un cliente de la tabla para eliminar.");
            return;
        }
        Alert conf = new Alert(Alert.AlertType.CONFIRMATION,
                "¿Desea eliminar al cliente " + sel.getNombres() + " " + sel.getApellidos() + "?",
                ButtonType.YES, ButtonType.NO);
        conf.setHeaderText("Confirmar eliminación");
        Optional<ButtonType> r = conf.showAndWait();
        if (r.isPresent() && r.get() == ButtonType.YES) {
            try {
                dao.eliminar(sel.getIdCliente()); // eliminación lógica: queda Inactivo
                alerta(Alert.AlertType.INFORMATION, "Cliente eliminado (queda como Inactivo en la base de datos).");
                limpiarFormulario();
                cargarTabla(null);
            } catch (SQLException e) {
                errorBD(e);
            }
        }
    }

    @FXML
    private void onLimpiar() {
        limpiarFormulario();
        txtBuscar.clear();
        cargarTabla(null);
    }

    @FXML
    private void onBuscar() {
        cargarTabla(txtBuscar.getText());
    }

    // ---------- Apoyo ----------

    private void cargarTabla(String filtro) {
        try {
            List<Cliente> datos = (filtro == null || filtro.isBlank()) ? dao.listar() : dao.buscar(filtro);
            tblClientes.setItems(FXCollections.observableArrayList(datos));
        } catch (SQLException e) {
            errorBD(e);
        }
    }

    private void cargarFormulario(Cliente c) {
        txtDni.setText(c.getDni());
        txtNombres.setText(c.getNombres());
        txtApellidos.setText(c.getApellidos());
        txtTelefono.setText(c.getTelefono());
        txtCorreo.setText(c.getCorreo() == null ? "" : c.getCorreo());
        txtDireccion.setText(c.getDireccion());
        cmbEstado.getSelectionModel().select(c.isEstado() ? "Activo" : "Inactivo");
    }

    private Cliente leerFormulario(int id) {
        String correo = txtCorreo.getText().trim();
        return new Cliente(id,
                txtDni.getText().trim(),
                txtNombres.getText().trim(),
                txtApellidos.getText().trim(),
                txtTelefono.getText().trim(),
                correo.isEmpty() ? null : correo,
                txtDireccion.getText().trim(),
                "Activo".equals(cmbEstado.getValue()));
    }

    private void limpiarFormulario() {
        txtDni.clear();
        txtNombres.clear();
        txtApellidos.clear();
        txtTelefono.clear();
        txtCorreo.clear();
        txtDireccion.clear();
        cmbEstado.getSelectionModel().selectFirst();
        tblClientes.getSelectionModel().clearSelection();
    }

    // RF06 - Validaciones y reglas de negocio
    private boolean validar() {
        String dni = txtDni.getText().trim();
        String tel = txtTelefono.getText().trim();
        String correo = txtCorreo.getText().trim();

        if (!dni.matches("\\d{8}")) {
            alerta(Alert.AlertType.WARNING, "El DNI debe contener exactamente 8 dígitos.");
            return false;
        }
        if (txtNombres.getText().isBlank()) {
            alerta(Alert.AlertType.WARNING, "Los nombres son obligatorios.");
            return false;
        }
        if (txtApellidos.getText().isBlank()) {
            alerta(Alert.AlertType.WARNING, "Los apellidos son obligatorios.");
            return false;
        }
        if (!tel.matches("\\d{9}")) {
            alerta(Alert.AlertType.WARNING, "El teléfono debe contener exactamente 9 dígitos.");
            return false;
        }
        if (txtDireccion.getText().isBlank()) {
            alerta(Alert.AlertType.WARNING, "La dirección es obligatoria.");
            return false;
        }
        if (!correo.isEmpty() && !correo.matches("^[\\w.+-]+@[\\w-]+(\\.[\\w-]+)+$")) {
            alerta(Alert.AlertType.WARNING, "El correo electrónico no tiene un formato válido.");
            return false;
        }
        return true;
    }

    private void alerta(Alert.AlertType tipo, String mensaje) {
        Alert a = new Alert(tipo, mensaje);
        a.setHeaderText(null);
        a.showAndWait();
    }

    private void errorBD(SQLException e) {
        alerta(Alert.AlertType.ERROR, "Error de base de datos: " + e.getMessage());
    }
}
