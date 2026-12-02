package ui;

import java.util.List;
import javafx.fxml.FXML;
import javafx.scene.control.TableView;
import javafx.scene.control.TextField;
import model.Employee;
import model.Invoice;
import service.HotelService;

/** Gestiona la consulta y el pago de comprobantes. */
public final class ComprobantesController {
    @FXML private TextField txtAbono;
    @FXML private TableView<Invoice> tblComprobantes;
    private final HotelService servicio = Sesion.servicio;
    private Runnable alCambiar = () -> { };

    @FXML private void initialize() {
        Ui.columna(tblComprobantes,0,Invoice::getId);
        Ui.columna(tblComprobantes,1,i -> i.getReservation().getId());
        Ui.columna(tblComprobantes,2,i -> i.getReservation().getClient().getName());
        Ui.columna(tblComprobantes,3,i -> Ui.fecha(i.getIssueDate()));
        Ui.columna(tblComprobantes,4,i -> Ui.dinero(i.getAmount()));
        Ui.columna(tblComprobantes,5,i -> Ui.dinero(i.getPaidAmount()));
        Ui.columna(tblComprobantes,6,i -> Ui.dinero(i.getBalance()));
        Ui.columna(tblComprobantes,7,i -> Ui.es(i.getPaymentMethod()));
        Ui.columnaEstado(tblComprobantes,8,Invoice::getStatus);
    }
    void setAlCambiar(Runnable callback) { alCambiar = callback == null ? () -> { } : callback; }
    void setData(List<Invoice> rows) { tblComprobantes.getItems().setAll(rows); }
    @FXML private void registrarAbono() {
        Invoice factura=tblComprobantes.getSelectionModel().getSelectedItem();
        if(factura==null){Ui.info("Primero selecciona una fila de la tabla.");return;}
        double monto=Ui.leerNumero(txtAbono.getText(),"El abono");
        Ui.consultar(() -> {servicio.payInvoice(factura.getId(),monto);return null;},v -> {txtAbono.clear();alCambiar.run();});
    }
}
