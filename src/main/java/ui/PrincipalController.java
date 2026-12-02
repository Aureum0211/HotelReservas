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
                                  ReportRows.BasicReport panel, List<Room> libres) { }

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

    // ---- Reservas
    @FXML private ComboBox<Client> cmbCliente;
    @FXML private DatePicker dpEntrada;
    @FXML private DatePicker dpSalida;
    @FXML private Spinner<Integer> spPersonas;
    @FXML private ComboBox<Room> cmbHabitacion;
    @FXML private Label lblResumenReserva;
    @FXML private Label lblAviso;
    @FXML private TextField txtBuscarReserva;
    @FXML private ComboBox<Reservation.Status> cmbFiltroEstado;
    @FXML private ComboBox<Invoice.PaymentMethod> cmbMetodo;
    @FXML private TableView<Reservation> tblReservas;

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
        // Los avisos vacios no ocupan espacio.
        lblResumenReserva.managedProperty().bind(lblResumenReserva.textProperty().isNotEmpty());
        lblAviso.managedProperty().bind(lblAviso.textProperty().isNotEmpty());
        // Seccion inicial: el administrador entra al Panel; el recepcionista, a Reservas.
        mostrarSeccion(esAdmin ? "panel" : "reservas");
        btnAgregarHab.setDisable(!esAdmin);
        btnMantenimiento.setDisable(!esAdmin);

        // Listas desplegables.
        cmbMetodo.getItems().addAll(Invoice.PaymentMethod.values());
        cmbMetodo.setValue(Invoice.PaymentMethod.CASH);
        cmbMetodo.setConverter(Ui.conversor());
        cmbTipo.getItems().addAll(Room.Type.values());
        cmbTipo.setValue(Room.Type.SINGLE);
        cmbTipo.setConverter(Ui.conversor());
        cmbHabitacion.setConverter(Ui.conversorHabitacion());
        cmbFiltroEstado.getItems().addAll(Reservation.Status.values());
        cmbFiltroEstado.setConverter(new javafx.util.StringConverter<>() {
            @Override public String toString(Reservation.Status status) { return status == null ? "Todos" : Ui.es(status); }
            @Override public Reservation.Status fromString(String text) { return null; }
        });
        cmbFiltroEstado.setValue(null);

        // Fechas por defecto.
        dpEntrada.setValue(LocalDate.now());
        dpSalida.setValue(LocalDate.now().plusDays(1));
        dpDesde.setValue(LocalDate.now());
        dpHasta.setValue(LocalDate.now().plusDays(1));

        // Interactividad: se recalcula todo al cambiar fechas, personas, habitacion o filtros.
        dpEntrada.valueProperty().addListener((o, a, b) -> actualizarLibres());
        dpSalida.valueProperty().addListener((o, a, b) -> actualizarLibres());
        spPersonas.valueProperty().addListener((o, a, b) -> actualizarLibres());
        cmbHabitacion.valueProperty().addListener((o, a, b) -> actualizarResumen());
        txtBuscarReserva.textProperty().addListener((o, a, b) -> filtrarReservas());
        cmbFiltroEstado.valueProperty().addListener((o, a, b) -> filtrarReservas());

        // Que muestra cada columna (en el mismo orden que en el .fxml).
        Ui.columna(tblReservas, 0, r -> r.getId());
        Ui.columna(tblReservas, 1, r -> r.getClient().getName());
        Ui.columna(tblReservas, 2, r -> r.getRoom().getNumber());
        Ui.columna(tblReservas, 3, r -> Ui.fecha(r.getCheckIn()));
        Ui.columna(tblReservas, 4, r -> Ui.fecha(r.getCheckOut()));
        Ui.columna(tblReservas, 5, r -> r.getGuests());
        Ui.columna(tblReservas, 6, r -> Ui.dinero(r.getTotal()));
        Ui.columna(tblReservas, 7, r -> r.getEmployee() == null ? "Huésped" : r.getEmployee().getName());
        Ui.columnaEstado(tblReservas, 8, Reservation::getStatus);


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

    // ------------------------------------------------------------------ reservas

    @FXML
    private void crearReserva() {
        Client cliente = cmbCliente.getValue();
        Room habitacion = cmbHabitacion.getValue();
        if (cliente == null || habitacion == null) {
            Ui.ejecutar(() -> { throw new InvalidDataException("Elige un cliente y una habitacion."); });
            return;
        }
        LocalDate entrada = dpEntrada.getValue(), salida = dpSalida.getValue();
        int personas = spPersonas.getValue();
        Ui.consultar(() -> servicio.createReservation(cliente.getId(), habitacion.getId(),
                entrada, salida, personas, usuario), r -> {
            Ui.info("Reserva #" + r.getId() + " creada correctamente.\n\n"
                    + "Noches: " + r.nights() + "\n"
                    + "Total a pagar: " + Ui.dinero(r.getTotal()));
            refrescar();
        });
    }

    @FXML
    private void registrarLlegada() {
        Reservation reserva = tblReservas.getSelectionModel().getSelectedItem();
        if (reserva == null) { Ui.info("Primero selecciona una fila de la tabla."); return; }
        Ui.consultar(() -> { servicio.checkIn(reserva.getId()); return null; }, ignored -> {
            Ui.info("Llegada registrada. La habitación queda ocupada.");
            refrescar();
        });
    }

    @FXML
    private void registrarSalida() {
        Reservation reserva = tblReservas.getSelectionModel().getSelectedItem();
        if (reserva == null) { Ui.info("Primero selecciona una fila de la tabla."); return; }
        Ui.consultar(() -> {
            servicio.checkOut(reserva.getId());
            return servicio.hasPayments(reserva.getId());
        }, tienePagos -> {
            Ui.info("Salida registrada. La habitación queda libre."
                    + (tienePagos ? "" : "\n\nAviso: esta reserva no tiene abonos registrados."));
            refrescar();
        });
    }

    @FXML
    private void cancelarReserva() {
        Reservation reserva = tblReservas.getSelectionModel().getSelectedItem();
        if (reserva == null) { Ui.info("Primero selecciona una fila de la tabla."); return; }
        if (!Ui.confirmar("Cancelar la reserva #" + reserva.getId() + " de " + reserva.getClient().getName() + "?")) return;
        Ui.consultar(() -> {
            boolean conPagos = servicio.hasPayments(reserva.getId());
            servicio.cancelReservation(reserva.getId(), usuario);
            return conPagos;
        }, conPagos -> {
            Ui.info("Reserva cancelada."
                    + (conPagos ? "\n\nEl comprobante pagado permanece registrado. No se realiza un reembolso automático." : ""));
            refrescar();
        });
    }

    @FXML
    private void generarComprobante() {
        Reservation reserva = tblReservas.getSelectionModel().getSelectedItem();
        if (reserva == null) { Ui.info("Primero selecciona una fila de la tabla."); return; }
        Invoice.PaymentMethod metodo = cmbMetodo.getValue();
        Ui.consultar(() -> servicio.issueInvoice(reserva.getId(), metodo), factura -> {
            Ui.info("Comprobante #" + factura.getId() + " generado por " + Ui.dinero(factura.getAmount()) + ".");
            refrescar();
        });
    }

    private void filtrarReservas() {
        String texto = txtBuscarReserva.getText() == null ? "" : txtBuscarReserva.getText().trim().toLowerCase();
        Reservation.Status estado = cmbFiltroEstado.getValue();
        tblReservas.getItems().setAll(reservas.stream()
                .filter(r -> estado == null || estado == r.getStatus())
                .filter(r -> texto.isEmpty()
                        || r.getClient().getName().toLowerCase().contains(texto)
                        || String.valueOf(r.getRoom().getNumber()).toLowerCase().contains(texto))
                .toList());
    }

    private void actualizarLibres() {
        LocalDate entrada = dpEntrada.getValue();
        LocalDate salida = dpSalida.getValue();
        Integer personas = spPersonas.getValue();
        if (entrada == null || salida == null || !salida.isAfter(entrada) || personas == null || personas <= 0) {
            cmbHabitacion.getItems().clear();
            lblAviso.setText("");
            actualizarResumen();
            return;
        }
        Ui.consultar(() -> servicio.findAvailableRooms(entrada, salida, personas), libres -> {
            cmbHabitacion.getItems().setAll(libres);
            lblAviso.setText(cmbHabitacion.getItems().isEmpty() ? "No hay habitaciones libres para esos datos." : "");
            actualizarResumen();
        });
    }

    private void actualizarResumen() {
        Room h = cmbHabitacion.getValue();
        long noches = Ui.noches(dpEntrada.getValue(), dpSalida.getValue());
        if (h == null || noches <= 0) {
            lblResumenReserva.setText("");
            return;
        }
        Client cliente = cmbCliente.getValue();
        if (cliente == null) {
            lblResumenReserva.setText("");
            return;
        }
        int numeroNoches = Math.toIntExact(noches);
        Client.Category categoria = cliente.getCategory();
        lblResumenReserva.setText("Consultando total estimado…");
        Ui.consultar(() -> servicio.calculateTotal(h.getPricePerNight(), numeroNoches, categoria),
                total -> lblResumenReserva.setText(noches + " noche(s) · total estimado: " + Ui.dinero(total)));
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
        LocalDate entrada = dpEntrada.getValue();
        LocalDate salida = dpSalida.getValue();
        int personas = spPersonas.getValue();
        Ui.consultar(() -> new DatosPrincipal(servicio.getReservations(), servicio.getClients(), servicio.getRooms(),
                        servicio.getInvoices(), esAdmin ? servicio.getEmployees(usuario) : List.of(),
                        esAdmin ? servicio.getBasicReport(usuario) : null,
                        entrada != null && salida != null && salida.isAfter(entrada)
                                ? servicio.findAvailableRooms(entrada, salida, personas) : List.of()), datos -> {
            reservas = datos.reservas();
            clientes = datos.clientes();
            clientesController.setClientes(clientes);
            filtrarReservas();
            tblHabitaciones.getItems().setAll(datos.habitaciones());
            tblComprobantes.getItems().setAll(datos.comprobantes());
            cmbCliente.getItems().setAll(clientes.stream().filter(Client::isActive).toList());
            cmbHabitacion.getItems().setAll(datos.libres());
            lblAviso.setText(datos.libres().isEmpty() ? "No hay habitaciones libres para esos datos." : "");
            actualizarResumen();
            topController.actualizar();
            if (esAdmin) {
                trabajadoresController.setTrabajadores(datos.trabajadores());
                actualizarRecientes();
                mostrarPanel(datos.panel());
            }
        });
    }
}
