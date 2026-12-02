package ui;

import java.util.List;
import javafx.fxml.FXML;
import javafx.scene.control.ComboBox;
import javafx.scene.control.PasswordField;
import javafx.scene.control.TableView;
import javafx.scene.control.TextField;
import model.Employee;
import service.HotelService;

/** Controla el listado y registro de trabajadores. */
public final class TrabajadoresController {
    @FXML private TableView<Employee> tblTrabajadores;
    @FXML private TextField txtEmpNombre;
    @FXML private TextField txtEmpDocumento;
    @FXML private TextField txtEmpCorreo;
    @FXML private TextField txtEmpTelefono;
    @FXML private TextField txtEmpCiudad;
    @FXML private ComboBox<Employee.Role> cmbEmpRol;
    @FXML private TextField txtEmpUsuario;
    @FXML private PasswordField txtEmpClave;

    private final HotelService servicio = Sesion.servicio;
    private final Employee actor = Sesion.usuario;
    private Runnable alCambiar = () -> { };

    @FXML
    private void initialize() {
        cmbEmpRol.getItems().addAll(Employee.Role.values());
        cmbEmpRol.setValue(Employee.Role.RECEPTIONIST);
        cmbEmpRol.setConverter(Ui.conversor());
        Ui.columna(tblTrabajadores, 0, Employee::getId);
        Ui.columna(tblTrabajadores, 1, Employee::getName);
        Ui.columna(tblTrabajadores, 2, Employee::getDocumentNumber);
        Ui.columna(tblTrabajadores, 3, Employee::getEmail);
        Ui.columna(tblTrabajadores, 4, Employee::getPhone);
        Ui.columna(tblTrabajadores, 5, Employee::getCity);
        Ui.columna(tblTrabajadores, 6, employee -> Ui.es(employee.getRole()));
        Ui.columna(tblTrabajadores, 7, Employee::getUsername);
    }

    void setAlCambiar(Runnable callback) { alCambiar = callback == null ? () -> { } : callback; }
    void setTrabajadores(List<Employee> values) { tblTrabajadores.getItems().setAll(values); }

    @FXML
    private void registrarTrabajador() {
        String nombre = txtEmpNombre.getText(), documento = txtEmpDocumento.getText(), correo = txtEmpCorreo.getText();
        String telefono = txtEmpTelefono.getText(), ciudad = txtEmpCiudad.getText();
        Employee.Role rol = cmbEmpRol.getValue();
        String username = txtEmpUsuario.getText(), password = txtEmpClave.getText();
        Ui.consultar(() -> servicio.registerEmployee(nombre, documento, correo, telefono, ciudad, rol,
                username, password, actor), creado -> {
            txtEmpNombre.clear(); txtEmpDocumento.clear(); txtEmpCorreo.clear(); txtEmpTelefono.clear();
            txtEmpCiudad.clear(); txtEmpUsuario.clear(); txtEmpClave.clear();
            cmbEmpRol.setValue(Employee.Role.RECEPTIONIST);
            Ui.info("Trabajador registrado.");
            alCambiar.run();
        });
    }
}
