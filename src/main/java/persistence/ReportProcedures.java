package persistence;

import java.time.LocalDate;
import java.util.List;
import model.ReportRows;

/** Operaciones Oracle que devuelven reportes y rankings. */
public interface ReportProcedures {
    ReportRows.BasicReport generalStats(int actorId);
    List<ReportRows.ReservationsByStatus> reservationsByStatus(int actorId, LocalDate from, LocalDate to);
    List<ReportRows.MonthlyIncome> monthlyIncome(int actorId, LocalDate from, LocalDate to);
    List<ReportRows.RoomUsage> roomUsage(int actorId, LocalDate from, LocalDate to);
    List<ReportRows.TopClient> topClients(int actorId, LocalDate from, LocalDate to);
    List<ReportRows.PendingBalance> pendingBalances(int actorId, LocalDate from, LocalDate to);
    List<ReportRows.RoomRanking> roomRanking(LocalDate from, Integer limit);
}
