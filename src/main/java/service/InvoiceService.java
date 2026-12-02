package service;

import java.math.BigDecimal;
import java.util.List;
import model.Invoice;
import persistence.HotelProcedures;
import persistence.Repository;
import validation.Validator;

/** Casos de uso de comprobantes y pagos. */
public final class InvoiceService {
    private final Repository<Invoice> invoices;
    private final HotelProcedures procedures;

    InvoiceService(Repository<Invoice> invoices, HotelProcedures procedures) {
        this.invoices = invoices;
        this.procedures = procedures;
    }

    public List<Invoice> getInvoices() { return invoices.findAll(); }
    public Invoice issueInvoice(int reservationId, Invoice.PaymentMethod method) {
        Validator.requireNonNull(method, "El método de pago");
        int id = procedures.issueInvoice(reservationId, method);
        return ServiceSupport.getById(invoices, id, "el comprobante");
    }
    public void payInvoice(int invoiceId, double amount) {
        Validator.requirePositive(amount, "El abono");
        procedures.payInvoice(invoiceId, BigDecimal.valueOf(amount));
    }
}
