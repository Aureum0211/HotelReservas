package ui;

import java.time.LocalDate;
import java.util.List;
import exceptions.InvalidDataException;
import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.geometry.Pos;
import javafx.scene.control.Button;
import javafx.scene.control.ComboBox;
import javafx.scene.control.DatePicker;
import javafx.scene.control.Label;
import javafx.scene.control.PasswordField;
import javafx.scene.control.ProgressBar;
import javafx.scene.control.Spinner;
import javafx.scene.control.Tab;
import javafx.scene.control.TabPane;
import javafx.scene.control.TableView;
import javafx.scene.control.TextField;
import javafx.scene.control.ToggleButton;
import javafx.scene.control.ToggleGroup;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Priority;
import javafx.scene.layout.Region;
import javafx.scene.layout.VBox;
import model.Client;
import model.Employee;
import model.Invoice;
import model.ReportRows;
import model.Reservation;
import model.Room;
import service.HotelService;

/** Controlador del panel principal. */
public class PrincipalController {
    private record DatosPrincipal(List<Reservation> reservas, List<Client> clientes, List<Room> habitaciones,
                                  List<Invoice> comprobantes, List<Employee> trabajadores,
                                  ReportRows.BasicReport panel) { }

    // ---- Barra y pestanas
    @FXML private Label lblUsuario;
    @FXML private TabPane tabs;
    @FXML private Tab tabPanel;
    @FXML private Tab tabTrabajadores;
    @FXML private Tab tabReportes;
    @FXML private Tab tabTop;
    @FXML private Tab tabReservas;
    @FXML private Tab tabClientes;
    @FXML private Tab tabHabitaciones;
    @FXML private Tab tabComprobantes;

    // ---- Menu lateral (solo presentacion: elige que seccion se muestra)
    @FXML private ToggleGroup grupoNav;
    @FXML private ToggleButton navPanel;
    @FXML private ToggleButton navReportes;
    @FXML private ToggleButton navTrabajadores;
    @FXML private Label lblNavAdmin;
    @FXML private VBox vbRecientes;

    // ---- Top de habitaciones (controlador de top.fxml, incluido con fx:id="top")
    @FXML private TopHabitacionesController topController;
    @FXML private ClientesController clientesController;
    @FXML private TrabajadoresController trabajadoresController;
    @FXML private ReservasController reservasController;

    // ---- Panel
    @FXML private Label lblTotal;
    @FXML private Label lblOcupadas;
    @FXML private Label lblReservadas;
    @FXML private Label lblLibres;
    @FXML private Label lblMantenimiento;
    @FXML private Label lblNoDisponibles;
    @FXML private Label lblIngresos;
    @FXML private Label lblPendiente;
    @FXML private Label lblPorcentaje;
    @FXML private ProgressBar pbOcupacion;

    // ---- Habitaciones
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

    // ---- Comprobantes
    @FXML private TextField txtAbono;
    @FXML private TableView<Invoice> tblComprobantes;

    private HotelService servicio;
    private Employee usuario;
    private boolean esAdmin;

    private List<Reservation> reservas = List.of();
    private List<Client> clientes = List.of();

    // ------------------------------------------------------------------ inicio

    @FXML
    private void initialize() {
        if (Sesion.usuario == null || Sesion.servicio == null) {
            AppFxml.irBienvenida();
            return;
        }
        servicio = Sesion.servicio;
        usuario = Sesion.usuario;
        esAdmin = usuario.getRole().isAtLeast(Employee.Role.ADMIN);
        clientesController.setAlCambiar(this::refrescar);
        reservasController.setAlCambiar(this::refrescar);
        trabajadoresController.setAlCambiar(this::refrescar);
        String rol = Ui.es(usuario.getRole());
        lblUsuario.setText(usuario.getName().equalsIgnoreCase(rol) ? rol : usuario.getName() + "  ·  " + rol);

        // Lo exclusivo del administrador se oculta o se bloquea para el recepcionista.
        if (!esAdmin) {
            tabs.getTabs().remove(tabPanel);
            tabs.getTabs().remove(tabTrabajadores);
            tabs.getTabs().remove(tabReportes);
            for (javafx.scene.Node nodo : List.of(navPanel, navReportes, navTrabajadores, lblNavAdmin)) {
                nodo.setVisible(false);
                nodo.setManaged(false);
            }
        }
        // Seccion inicial: el administrador entra al Panel; el recepcionista, a Reservas.
        mostrarSeccion(esAdmin ? "panel" : "reservas");
        btnAgregarHab.setDisable(!esAdmin);
        btnMantenimiento.setDisable(!esAdmin);

        // Lista desplegable de tipos de habitación.
        cmbTipo.getItems().addAll(Room.Type.values());
        cmbTipo.setValue(Room.Type.SINGLE);
        cmbTipo.setConverter(Ui.conversor());

        // Fechas por defecto.
        dpDesde.setValue(LocalDate.now());
        dpHasta.setValue(LocalDate.now().plusDays(1));

        Ui.columna(tblHabitaciones, 0, h -> h.getId());
        Ui.columna(tblHabitaciones, 1, h -> h.getNumber());
        Ui.columna(tblHabitaciones, 2, h -> Ui.es(h.getType()));
        Ui.columna(tblHabitaciones, 3, h -> h.getCapacity());
        Ui.columna(tblHabitaciones, 4, h -> Ui.dinero(h.getPricePerNight()));
        Ui.columnaEstado(tblHabitaciones, 5, h -> h.isAvailable() ? "Disponible" : "No disponible");
        Ui.columnaEstado(tblHabitaciones, 6, h -> h.isUnderMaintenance() ? "En mantenimiento" : "Operativa");

        Ui.columna(tblComprobantes, 0, i -> i.getId());
        Ui.columna(tblComprobantes, 1, i -> i.getReservation().getId());
        Ui.columna(tblComprobantes, 2, i -> i.getReservation().getClient().getName());
        Ui.columna(tblComprobantes, 3, i -> Ui.fecha(i.getIssueDate()));
        Ui.columna(tblComprobantes, 4, i -> Ui.dinero(i.getAmount()));
        Ui.columna(tblComprobantes, 5, i -> Ui.dinero(i.getPaidAmount()));
        Ui.columna(tblComprobantes, 6, i -> Ui.dinero(i.getBalance()));
        Ui.columna(tblComprobantes, 7, i -> Ui.es(i.getPaymentMethod()));
        Ui.columnaEstado(tblComprobantes, 8, Invoice::getStatus);

        refrescar();
    }

    // ------------------------------------------------------------------ menu lateral

    /** Se ejecuta al pulsar un boton del menu lateral. */
    @FXML
    private void irSeccion(ActionEvent evento) {
        ToggleButton boton = (ToggleButton) evento.getSource();
        mostrarSeccion(String.valueOf(boton.getUserData()));
    }

    /** Muestra la seccion indicada y marca su boton en el menu. */
    private void mostrarSeccion(String clave) {
        Tab tab = switch (clave) {
            case "panel" -> tabPanel;
            case "top" -> tabTop;
            case "reservas" -> tabReservas;
            case "clientes" -> tabClientes;
            case "habitaciones" -> tabHabitaciones;
            case "comprobantes" -> tabComprobantes;
            case "reportes" -> tabReportes;
            case "trabajadores" -> tabTrabajadores;
            default -> null;
        };
        if (tab == null || !tabs.getTabs().contains(tab)) {
            return;
        }
        tabs.getSelectionModel().select(tab);
        for (javafx.scene.control.Toggle toggle : grupoNav.getToggles()) {
            toggle.setSelected(clave.equals(String.valueOf(((ToggleButton) toggle).getUserData())));
        }
    }

    // ------------------------------------------------------------------ panel

    /** Muestra las 6 reservas mas recientes (las de id mas alto), con los datos que ya existen. */
    private void actualizarRecientes() {
        vbRecientes.getChildren().clear();
        if (reservas.isEmpty()) {
            Label vacio = new Label("Todavía no hay reservas registradas.");
            vacio.getStyleClass().add("nota");
            vbRecientes.getChildren().add(vacio);
            return;
        }
        reservas.stream()
                .sorted((a, b) -> Integer.compare(b.getId(), a.getId()))
                .limit(6)
                .forEach(r -> {
                    Label titulo = new Label(r.getClient().getName() + "  ·  Hab. " + r.getRoom().getNumber());
                    titulo.getStyleClass().add("reciente-titulo");
                    Label fechas = new Label(Ui.fecha(r.getCheckIn()) + " → " + Ui.fecha(r.getCheckOut()));
                    fechas.getStyleClass().add("nota");
                    VBox texto = new VBox(2, titulo, fechas);
                    HBox.setHgrow(texto, Priority.ALWAYS);
                    String estado = Ui.es(r.getStatus());
                    Label etiqueta = new Label(estado);
                    etiqueta.getStyleClass().addAll("badge", Ui.claseEstado(r.getStatus()));
                    HBox fila = new HBox(8, texto, etiqueta);
                    fila.setAlignment(Pos.CENTER_LEFT);
                    fila.getStyleClass().add("reciente-fila");
                    vbRecientes.getChildren().add(fila);
                });
    }

    @FXML
    private void actualizarPanel() {
        if (!esAdmin) {
            return;
        }
        Ui.consultar(() -> servicio.getBasicReport(usuario), this::mostrarPanel);
    }

    private void mostrarPanel(ReportRows.BasicReport r) {
        lblTotal.setText(String.valueOf(r.totalRooms()));
        lblOcupadas.setText(String.valueOf(r.occupiedRooms()));
        lblReservadas.setText(String.valueOf(r.reservedRooms()));
        lblLibres.setText(String.valueOf(r.freeRooms()));
        lblMantenimiento.setText(String.valueOf(r.maintenanceRooms()));
        lblNoDisponibles.setText(String.valueOf(r.unavailableRooms()));
        lblIngresos.setText(Ui.dinero(r.income()));
        lblPendiente.setText(Ui.dinero(r.pendingBalance()));
        double ocupacion = r.totalRooms() == 0 ? 0 : (double) r.occupiedRooms() / r.totalRooms();
        pbOcupacion.setProgress(ocupacion);
        lblPorcentaje.setText(String.format("%.0f%% de las habitaciones ocupadas hoy", ocupacion * 100));
    }

    // ------------------------------------------------------------------ habitaciones

    @FXML
    private void buscarLibres() {
        LocalDate desde = dpDesde.getValue(), hasta = dpHasta.getValue();
        int personas = spPersonasBuscar.getValue();
        Ui.consultar(() -> servicio.findAvailableRooms(desde, hasta, personas), libres -> tblHabitaciones.getItems().setAll(libres));
    }

    @FXML
    private void verTodas() {
        Ui.consultar(servicio::getRooms, habitaciones -> tblHabitaciones.getItems().setAll(habitaciones));
    }

    @FXML
    private void agregarHabitacion() {
        String numero = txtNumero.getText();
        Room.Type tipo = cmbTipo.getValue();
        int capacidad = spCapacidad.getValue();
        double precio = Ui.leerNumero(txtPrecio.getText(), "El precio");
        Ui.consultar(() -> servicio.registerRoom(numero, tipo, capacidad, precio, usuario), ignorado -> {
            txtNumero.clear();
            txtPrecio.clear();
            refrescar();
        });
    }

    @FXML
    private void mantenimiento() {
        Room habitacion = tblHabitaciones.getSelectionModel().getSelectedItem();
        if (habitacion == null) { Ui.info("Primero selecciona una fila de la tabla."); return; }
        Ui.consultar(() -> {
            servicio.setRoomMaintenance(habitacion.getId(), !habitacion.isUnderMaintenance(), usuario);
            return null;
        }, ignored -> {
            refrescar();
        });
    }

    // ------------------------------------------------------------------ comprobantes

    @FXML
    private void registrarAbono() {
        Invoice factura = tblComprobantes.getSelectionModel().getSelectedItem();
        if (factura == null) { Ui.info("Primero selecciona una fila de la tabla."); return; }
        double monto = Ui.leerNumero(txtAbono.getText(), "El abono");
        Ui.consultar(() -> { servicio.payInvoice(factura.getId(), monto); return null; }, ignorado -> {
            txtAbono.clear();
            refrescar();
        });
    }

    // ------------------------------------------------------------------ general

    @FXML
    private void cerrarSesion() {
        Sesion.usuario = null;
        AppFxml.irBienvenida();
    }

    private void refrescar() {
        Ui.consultar(() -> new DatosPrincipal(servicio.getReservations(), servicio.getClients(), servicio.getRooms(),
                        servicio.getInvoices(), esAdmin ? servicio.getEmployees(usuario) : List.of(),
                        esAdmin ? servicio.getBasicReport(usuario) : null), datos -> {
            reservas = datos.reservas();
            clientes = datos.clientes();
            clientesController.setClientes(clientes);
            reservasController.setData(reservas, clientes);
            tblHabitaciones.getItems().setAll(datos.habitaciones());
            tblComprobantes.getItems().setAll(datos.comprobantes());
            topController.actualizar();
            if (esAdmin) {
                trabajadoresController.setTrabajadores(datos.trabajadores());
                actualizarRecientes();
                mostrarPanel(datos.panel());
            }
        });
    }
}
