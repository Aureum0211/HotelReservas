package ui;

import java.time.LocalDate;
import java.util.List;
import javafx.fxml.FXML;
import javafx.scene.control.Button;
import javafx.scene.control.ComboBox;
import javafx.scene.control.DatePicker;
import javafx.scene.control.Spinner;
import javafx.scene.control.TableView;
import javafx.scene.control.TextField;
import model.Employee;
import model.Room;
import service.HotelService;

/** Gestiona consulta, registro y mantenimiento de habitaciones. */
public final class HabitacionesController {
    @FXML private DatePicker dpDesde;
    @FXML private DatePicker dpHasta;
    @FXML private Spinner<Integer> spPersonasBuscar;
    @FXML private TextField txtNumero;
    @FXML private ComboBox<Room.Type> cmbTipo;
    @FXML private Spinner<Integer> spCapacidad;
    @FXML private TextField txtPrecio;
    @FXML private Button btnAgregarHab;
    @FXML private Button btnMantenimiento;
    @FXML private TableView<Room> tblHabitaciones;
    private final HotelService servicio = Sesion.servicio;
    private final Employee usuario = Sesion.usuario;
    private final boolean esAdmin = usuario.getRole().isAtLeast(Employee.Role.ADMIN);
    private Runnable alCambiar = () -> { };

    @FXML private void initialize() {
        dpDesde.setValue(LocalDate.now()); dpHasta.setValue(LocalDate.now().plusDays(1));
        cmbTipo.getItems().setAll(Room.Type.values()); cmbTipo.setValue(Room.Type.SINGLE); cmbTipo.setConverter(Ui.conversor());
        btnAgregarHab.setDisable(!esAdmin); btnMantenimiento.setDisable(!esAdmin);
        Ui.columna(tblHabitaciones, 0, Room::getId);
        Ui.columna(tblHabitaciones, 1, Room::getNumber);
        Ui.columna(tblHabitaciones, 2, r -> Ui.es(r.getType()));
        Ui.columna(tblHabitaciones, 3, Room::getCapacity);
        Ui.columna(tblHabitaciones, 4, r -> Ui.dinero(r.getPricePerNight()));
        Ui.columnaEstado(tblHabitaciones, 5, r -> r.isAvailable() ? "Disponible" : "No disponible");
        Ui.columnaEstado(tblHabitaciones, 6, r -> r.isUnderMaintenance() ? "En mantenimiento" : "Operativa");
    }
    void setAlCambiar(Runnable callback) { alCambiar = callback == null ? () -> { } : callback; }
    void setData(List<Room> rows) { tblHabitaciones.getItems().setAll(rows); }
    @FXML private void buscarLibres() {
        LocalDate desde=dpDesde.getValue(), hasta=dpHasta.getValue(); int personas=spPersonasBuscar.getValue();
        Ui.consultar(() -> servicio.findAvailableRooms(desde,hasta,personas), this::setData);
    }
    @FXML private void verTodas() { Ui.consultar(servicio::getRooms, this::setData); }
    @FXML private void agregarHabitacion() {
        String numero=txtNumero.getText(); Room.Type tipo=cmbTipo.getValue(); int capacidad=spCapacidad.getValue();
        double precio=Ui.leerNumero(txtPrecio.getText(),"El precio");
        Ui.consultar(() -> servicio.registerRoom(numero,tipo,capacidad,precio,usuario), room -> {txtNumero.clear();txtPrecio.clear();alCambiar.run();});
    }
    @FXML private void mantenimiento() {
        Room habitacion=tblHabitaciones.getSelectionModel().getSelectedItem();
        if(habitacion==null){Ui.info("Primero selecciona una fila de la tabla.");return;}
        Ui.consultar(() -> {servicio.setRoomMaintenance(habitacion.getId(),!habitacion.isUnderMaintenance(),usuario);return null;}, v -> alCambiar.run());
    }
}
