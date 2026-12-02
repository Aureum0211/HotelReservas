package ui;

import java.util.List;
import javafx.fxml.FXML;
import javafx.geometry.Pos;
import javafx.scene.control.Label;
import javafx.scene.control.ProgressBar;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Priority;
import javafx.scene.layout.VBox;
import model.Employee;
import model.ReportRows;
import model.Reservation;
import service.HotelService;

/** Presenta los indicadores y las reservas recientes del panel. */
public final class PanelController {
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
    @FXML private VBox vbRecientes;
    private final HotelService servicio = Sesion.servicio;
    private final Employee usuario = Sesion.usuario;

    void setData(List<Reservation> reservas, ReportRows.BasicReport reporte) {
        mostrarReservas(reservas);
        mostrarPanel(reporte);
    }
    @FXML private void actualizarPanel() {
        Ui.consultar(() -> servicio.getBasicReport(usuario), this::mostrarPanel);
    }
    private void mostrarPanel(ReportRows.BasicReport r) {
        if (r == null) return;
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
    private void mostrarReservas(List<Reservation> reservas) {
        vbRecientes.getChildren().clear();
        if (reservas.isEmpty()) {
            Label vacio = new Label("Todavía no hay reservas registradas.");
            vacio.getStyleClass().add("nota"); vbRecientes.getChildren().add(vacio); return;
        }
        reservas.stream().sorted((a,b) -> Integer.compare(b.getId(),a.getId())).limit(6).forEach(r -> {
            Label titulo = new Label(r.getClient().getName()+"  ·  Hab. "+r.getRoom().getNumber());
            titulo.getStyleClass().add("reciente-titulo");
            Label fechas = new Label(Ui.fecha(r.getCheckIn())+" → "+Ui.fecha(r.getCheckOut()));
            fechas.getStyleClass().add("nota");
            VBox texto = new VBox(2,titulo,fechas); HBox.setHgrow(texto,Priority.ALWAYS);
            Label estado = new Label(Ui.es(r.getStatus())); estado.getStyleClass().addAll("badge",Ui.claseEstado(r.getStatus()));
            HBox fila = new HBox(8,texto,estado); fila.setAlignment(Pos.CENTER_LEFT); fila.getStyleClass().add("reciente-fila");
            vbRecientes.getChildren().add(fila);
        });
    }
}
