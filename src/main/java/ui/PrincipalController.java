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

    // ---- Top de habitaciones (controlador de top.fxml, incluido con fx:id="top")
    @FXML private TopHabitacionesController topController;
    @FXML private ClientesController clientesController;
    @FXML private TrabajadoresController trabajadoresController;
    @FXML private ReservasController reservasController;

    @FXML private PanelController panelController;
    @FXML private HabitacionesController habitacionesController;
    @FXML private ComprobantesController comprobantesController;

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
        habitacionesController.setAlCambiar(this::refrescar);
        comprobantesController.setAlCambiar(this::refrescar);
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
            habitacionesController.setData(datos.habitaciones());
            comprobantesController.setData(datos.comprobantes());
            topController.actualizar();
            if (esAdmin) {
                trabajadoresController.setTrabajadores(datos.trabajadores());
                panelController.setData(reservas, datos.panel());
            }
        });
    }
}
