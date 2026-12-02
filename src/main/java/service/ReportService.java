package service;

import java.time.LocalDate;
import java.util.List;
import model.Employee;
import model.ReportRows;
import persistence.ReportProcedures;
import validation.Validator;

/** Casos de uso de reportes y ranking. */
public final class ReportService {
    private final ReportProcedures procedures;

    ReportService(ReportProcedures procedures) { this.procedures = procedures; }

    public ReportRows.BasicReport getBasicReport(Employee actor) {
        return procedures.generalStats(ServiceSupport.employeeId(actor));
    }
    public List<ReportRows.ReservationsByStatus> reservationsByStatus(Employee actor, LocalDate from, LocalDate to) {
        Validator.requireOptionalPeriod(from, to);
        return procedures.reservationsByStatus(ServiceSupport.employeeId(actor), from, to);
    }
    public List<ReportRows.MonthlyIncome> monthlyIncome(Employee actor, LocalDate from, LocalDate to) {
        Validator.requireOptionalPeriod(from, to);
        return procedures.monthlyIncome(ServiceSupport.employeeId(actor), from, to);
    }
    public List<ReportRows.RoomUsage> roomUsage(Employee actor, LocalDate from, LocalDate to) {
        Validator.requireOptionalPeriod(from, to);
        return procedures.roomUsage(ServiceSupport.employeeId(actor), from, to);
    }
    public List<ReportRows.TopClient> topClients(Employee actor, LocalDate from, LocalDate to) {
        Validator.requireOptionalPeriod(from, to);
        return procedures.topClients(ServiceSupport.employeeId(actor), from, to);
    }
    public List<ReportRows.PendingBalance> pendingBalances(Employee actor, LocalDate from, LocalDate to) {
        Validator.requireOptionalPeriod(from, to);
        return procedures.pendingBalances(ServiceSupport.employeeId(actor), from, to);
    }
    public List<ReportRows.RoomRanking> getRoomRanking(LocalDate from, Integer limit) {
        return procedures.roomRanking(from, limit);
    }
}
