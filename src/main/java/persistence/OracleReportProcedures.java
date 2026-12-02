package persistence;

import exceptions.*;
import java.math.*;
import java.sql.*;
import java.time.*;
import java.util.*;
import model.*;
import oracle.jdbc.OracleTypes;

/** Implementación Oracle de las operaciones del área. */
public final class OracleReportProcedures extends OracleCaller implements ReportProcedures {
    public OracleReportProcedures(Connection connection) { super(connection); }

    public ReportRows.BasicReport generalStats(int actorId) {
        List<ReportRows.BasicReport> rows = queryCursor("consultar las estadisticas",
                "{ ? = call pkg_reportes.fn_estadisticas_generales(?) }", call -> call.setInt(2, actorId),
                rs -> new ReportRows.BasicReport(rs.getInt("total_habitaciones"), rs.getInt("ocupadas"),
                        rs.getInt("reservadas"), rs.getInt("libres"), rs.getInt("mantenimiento"),
                        rs.getInt("no_disponibles"), rs.getDouble("ingresos"), rs.getDouble("saldo_pendiente")));
        return rows.get(0);
    }

    public List<ReportRows.ReservationsByStatus> reservationsByStatus(int actorId, LocalDate from, LocalDate to) {
        return queryCursor("generar el reporte", "{ ? = call pkg_reportes.fn_reservas_por_estado(?, ?, ?) }",
                rangeBinder(actorId, from, to),
                rs -> new ReportRows.ReservationsByStatus(Reservation.Status.valueOf(rs.getString("estado")),
                        rs.getInt("cantidad"), rs.getDouble("valor_total")));
    }

    public List<ReportRows.MonthlyIncome> monthlyIncome(int actorId, LocalDate from, LocalDate to) {
        return queryCursor("generar el reporte", "{ ? = call pkg_reportes.fn_ingresos_por_mes(?, ?, ?) }",
                rangeBinder(actorId, from, to),
                rs -> new ReportRows.MonthlyIncome(YearMonth.parse(rs.getString("mes")), rs.getInt("comprobantes"),
                        rs.getDouble("cobrado"), rs.getDouble("reembolsado"), rs.getDouble("neto")));
    }

    public List<ReportRows.RoomUsage> roomUsage(int actorId, LocalDate from, LocalDate to) {
        return queryCursor("generar el reporte", "{ ? = call pkg_reportes.fn_uso_habitaciones(?, ?, ?) }",
                rangeBinder(actorId, from, to),
                rs -> new ReportRows.RoomUsage(rs.getString("numero"), Room.Type.valueOf(rs.getString("tipo")),
                        rs.getInt("veces"), rs.getInt("noches"), rs.getDouble("valor")));
    }

    public List<ReportRows.TopClient> topClients(int actorId, LocalDate from, LocalDate to) {
        return queryCursor("generar el reporte", "{ ? = call pkg_reportes.fn_mejores_clientes(?, ?, ?) }",
                rangeBinder(actorId, from, to),
                rs -> new ReportRows.TopClient(rs.getString("nombre"),
                        Client.Category.valueOf(rs.getString("categoria")), rs.getInt("cant_reservas"),
                        rs.getInt("noches"), rs.getDouble("valor")));
    }

    public List<ReportRows.PendingBalance> pendingBalances(int actorId, LocalDate from, LocalDate to) {
        return queryCursor("generar el reporte", "{ ? = call pkg_reportes.fn_saldos_pendientes(?, ?, ?) }",
                rangeBinder(actorId, from, to),
                rs -> new ReportRows.PendingBalance(rs.getInt("comprobante_id"), rs.getString("cliente"),
                        LocalDate.parse(rs.getString("fecha_emision")), rs.getDouble("monto"),
                        rs.getDouble("pagado"), rs.getDouble("saldo"),
                        Invoice.Status.valueOf(rs.getString("estado"))));
    }

    public List<ReportRows.RoomRanking> roomRanking(LocalDate from, Integer limit) {
        return queryCursor("consultar el ranking", "{ ? = call pkg_reportes.fn_top_habitaciones(?, ?) }", call -> {
            call.setString(2, text(from));
            if (limit == null) call.setNull(3, Types.NUMERIC);
            else call.setInt(3, limit);
        }, rs -> new ReportRows.RoomRanking(rs.getInt("id"), rs.getString("numero"),
                Room.Type.valueOf(rs.getString("tipo")), rs.getInt("veces"), rs.getInt("noches")));
    }
}
