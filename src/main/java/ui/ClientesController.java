package ui;

import java.util.List;
import javafx.fxml.FXML;
import javafx.scene.control.ComboBox;
import javafx.scene.control.TableView;
import javafx.scene.control.TextField;
import model.Client;
import service.HotelService;

/** Controla el listado y registro de clientes. */
public final class ClientesController {
    @FXML private TextField txtBuscarCliente;
    @FXML private TableView<Client> tblClientes;
    @FXML private TextField txtNombre;
    @FXML private TextField txtDocumento;
    @FXML private TextField txtCorreo;
    @FXML private TextField txtTelefono;
    @FXML private TextField txtCiudad;
    @FXML private ComboBox<Client.Category> cmbCategoria;

    private final HotelService servicio = Sesion.servicio;
    private List<Client> clientes = List.of();
    private Runnable alCambiar = () -> { };

    @FXML
    private void initialize() {
        cmbCategoria.getItems().addAll(Client.Category.values());
        cmbCategoria.setValue(Client.Category.NEW);
        cmbCategoria.setConverter(Ui.conversor());
        Ui.columna(tblClientes, 0, Client::getId);
        Ui.columna(tblClientes, 1, Client::getName);
        Ui.columna(tblClientes, 2, Client::getDocumentNumber);
        Ui.columna(tblClientes, 3, Client::getEmail);
        Ui.columna(tblClientes, 4, Client::getPhone);
        Ui.columna(tblClientes, 5, Client::getCity);
        Ui.columna(tblClientes, 6, client -> Ui.es(client.getCategory()));
        txtBuscarCliente.textProperty().addListener((o, a, b) -> filtrar());
    }

    void setAlCambiar(Runnable callback) { alCambiar = callback == null ? () -> { } : callback; }

    void setClientes(List<Client> values) {
        clientes = List.copyOf(values);
        filtrar();
    }

    private void filtrar() {
        String texto = txtBuscarCliente.getText() == null ? "" : txtBuscarCliente.getText().trim().toLowerCase();
        tblClientes.getItems().setAll(clientes.stream()
                .filter(c -> texto.isEmpty() || c.getName().toLowerCase().contains(texto)
                        || c.getDocumentNumber().toLowerCase().contains(texto)
                        || c.getEmail().toLowerCase().contains(texto))
                .toList());
    }

    @FXML
    private void registrarCliente() {
        String nombre = txtNombre.getText(), documento = txtDocumento.getText(), correo = txtCorreo.getText();
        String telefono = txtTelefono.getText(), ciudad = txtCiudad.getText();
        Client.Category categoria = cmbCategoria.getValue();
        Ui.consultar(() -> servicio.registerClient(nombre, documento, correo, telefono, ciudad, categoria), creado -> {
            txtNombre.clear(); txtDocumento.clear(); txtCorreo.clear(); txtTelefono.clear(); txtCiudad.clear();
            cmbCategoria.setValue(Client.Category.NEW);
            Ui.info("Cliente registrado.");
            alCambiar.run();
        });
    }
}
