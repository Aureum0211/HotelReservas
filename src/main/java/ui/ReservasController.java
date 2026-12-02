package ui;

import java.time.LocalDate;
import java.util.List;
import javafx.fxml.FXML;
import javafx.scene.control.ComboBox;
import javafx.scene.control.DatePicker;
import javafx.scene.control.Label;
import javafx.scene.control.Spinner;
import javafx.scene.control.TableView;
import javafx.scene.control.TextField;
import model.Client;
import model.Employee;
import model.Invoice;
import model.Reservation;
import model.Room;
import service.HotelService;

/** Gestiona la búsqueda y las operaciones de reservas. */
public final class ReservasController {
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

    private final HotelService servicio = Sesion.servicio;
    private final Employee usuario = Sesion.usuario;
    private List<Reservation> reservas = List.of();
    private Runnable alCambiar = () -> { };

    @FXML private void initialize() {
        lblResumenReserva.managedProperty().bind(lblResumenReserva.textProperty().isNotEmpty());
        lblAviso.managedProperty().bind(lblAviso.textProperty().isNotEmpty());
        cmbMetodo.getItems().setAll(Invoice.PaymentMethod.values());
        cmbMetodo.setValue(Invoice.PaymentMethod.CASH);
        cmbMetodo.setConverter(Ui.conversor());
        cmbHabitacion.setConverter(Ui.conversorHabitacion());
        cmbFiltroEstado.getItems().setAll(Reservation.Status.values());
        cmbFiltroEstado.setConverter(new javafx.util.StringConverter<>() {
            @Override public String toString(Reservation.Status value) { return value == null ? "Todos" : Ui.es(value); }
            @Override public Reservation.Status fromString(String value) { return null; }
        });
        dpEntrada.setValue(LocalDate.now());
        dpSalida.setValue(LocalDate.now().plusDays(1));
        dpEntrada.valueProperty().addListener((o, a, b) -> actualizarLibres());
        dpSalida.valueProperty().addListener((o, a, b) -> actualizarLibres());
        spPersonas.valueProperty().addListener((o, a, b) -> actualizarLibres());
        cmbCliente.valueProperty().addListener((o, a, b) -> actualizarResumen());
        cmbHabitacion.valueProperty().addListener((o, a, b) -> actualizarResumen());
        txtBuscarReserva.textProperty().addListener((o, a, b) -> filtrarReservas());
        cmbFiltroEstado.valueProperty().addListener((o, a, b) -> filtrarReservas());
        Ui.columna(tblReservas, 0, Reservation::getId);
        Ui.columna(tblReservas, 1, r -> r.getClient().getName());
        Ui.columna(tblReservas, 2, r -> r.getRoom().getNumber());
        Ui.columna(tblReservas, 3, r -> Ui.fecha(r.getCheckIn()));
        Ui.columna(tblReservas, 4, r -> Ui.fecha(r.getCheckOut()));
        Ui.columna(tblReservas, 5, Reservation::getGuests);
        Ui.columna(tblReservas, 6, r -> Ui.dinero(r.getTotal()));
        Ui.columna(tblReservas, 7, r -> r.getEmployee() == null ? "Huésped" : r.getEmployee().getName());
        Ui.columnaEstado(tblReservas, 8, Reservation::getStatus);
        actualizarLibres();
    }

    void setAlCambiar(Runnable callback) { alCambiar = callback == null ? () -> { } : callback; }

    void setData(List<Reservation> rows, List<Client> clients) {
        reservas = List.copyOf(rows);
        cmbCliente.getItems().setAll(clients.stream().filter(Client::isActive).toList());
        filtrarReservas();
        actualizarLibres();
    }

    private void filtrarReservas() {
        String texto = txtBuscarReserva.getText() == null ? "" : txtBuscarReserva.getText().trim().toLowerCase();
        Reservation.Status estado = cmbFiltroEstado.getValue();
        tblReservas.getItems().setAll(reservas.stream()
                .filter(r -> estado == null || estado == r.getStatus())
                .filter(r -> texto.isEmpty() || r.getClient().getName().toLowerCase().contains(texto)
                        || String.valueOf(r.getRoom().getNumber()).toLowerCase().contains(texto))
                .toList());
    }

    private void actualizarLibres() {
        LocalDate entrada = dpEntrada.getValue(), salida = dpSalida.getValue();
        Integer personas = spPersonas.getValue();
        if (entrada == null || salida == null || !salida.isAfter(entrada) || personas == null || personas <= 0) {
            cmbHabitacion.getItems().clear(); lblAviso.setText(""); actualizarResumen(); return;
        }
        Ui.consultar(() -> servicio.findAvailableRooms(entrada, salida, personas), libres -> {
            cmbHabitacion.getItems().setAll(libres);
            lblAviso.setText(libres.isEmpty() ? "No hay habitaciones libres para esos datos." : "");
            actualizarResumen();
        });
    }

    private void actualizarResumen() {
        Room habitacion = cmbHabitacion.getValue(); Client cliente = cmbCliente.getValue();
        long noches = Ui.noches(dpEntrada.getValue(), dpSalida.getValue());
        if (habitacion == null || cliente == null || noches <= 0) { lblResumenReserva.setText(""); return; }
        lblResumenReserva.setText("Consultando total estimado…");
        Ui.consultar(() -> servicio.calculateTotal(habitacion.getPricePerNight(), Math.toIntExact(noches), cliente.getCategory()),
                total -> lblResumenReserva.setText(noches + " noche(s) · total estimado: " + Ui.dinero(total)));
    }

    @FXML private void crearReserva() {
        Client cliente = cmbCliente.getValue(); Room habitacion = cmbHabitacion.getValue();
        if (cliente == null || habitacion == null) { Ui.ejecutar(() -> { throw new exceptions.InvalidDataException("Elige un cliente y una habitación."); }); return; }
        LocalDate entrada = dpEntrada.getValue(), salida = dpSalida.getValue(); int personas = spPersonas.getValue();
        Ui.consultar(() -> servicio.createReservation(cliente.getId(), habitacion.getId(), entrada, salida, personas, usuario), reserva -> {
            Ui.info("Reserva #" + reserva.getId() + " creada. Total a pagar: " + Ui.dinero(reserva.getTotal())); alCambiar.run();
        });
    }

    private Reservation seleccionada() {
        Reservation reserva = tblReservas.getSelectionModel().getSelectedItem();
        if (reserva == null) Ui.info("Primero selecciona una fila de la tabla.");
        return reserva;
    }
    @FXML private void registrarLlegada() {
        Reservation r = seleccionada(); if (r == null) return;
        Ui.consultar(() -> { servicio.checkIn(r.getId()); return null; }, v -> { Ui.info("Llegada registrada."); alCambiar.run(); });
    }
    @FXML private void registrarSalida() {
        Reservation r = seleccionada(); if (r == null) return;
        Ui.consultar(() -> { servicio.checkOut(r.getId()); return servicio.hasPayments(r.getId()); }, pagada -> {
            Ui.info("Salida registrada." + (pagada ? "" : " Aviso: no tiene abonos registrados.")); alCambiar.run();
        });
    }
    @FXML private void cancelarReserva() {
        Reservation r = seleccionada(); if (r == null) return;
        if (!Ui.confirmar("¿Cancelar la reserva #" + r.getId() + " de " + r.getClient().getName() + "?")) return;
        Ui.consultar(() -> { servicio.cancelReservation(r.getId(), usuario); return null; }, v -> { Ui.info("Reserva cancelada."); alCambiar.run(); });
    }
    @FXML private void generarComprobante() {
        Reservation r = seleccionada(); if (r == null) return;
        Ui.consultar(() -> servicio.issueInvoice(r.getId(), cmbMetodo.getValue()), comprobante -> {
            Ui.info("Comprobante #" + comprobante.getId() + " generado por " + Ui.dinero(comprobante.getAmount()) + "."); alCambiar.run();
        });
    }
}
