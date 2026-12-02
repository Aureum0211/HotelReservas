package persistence;

import exceptions.*;
import java.math.*;
import java.sql.*;
import java.time.*;
import java.util.*;
import model.*;
import oracle.jdbc.OracleTypes;

/** Implementación Oracle de las operaciones del área. */
public final class OracleReservationProcedures extends OracleCaller implements ReservationProcedures {
    public OracleReservationProcedures(Connection connection) { super(connection); }

    @Override
    public int createReservation(int clientId, Integer workerId, int roomId, LocalDate checkIn, LocalDate checkOut,
                                 int guests) {
        return runReturningId("crear la reserva",
                "{ call pkg_reservas.sp_crear_reserva(?, ?, ?, ?, ?, ?, ?) }", 7, call -> {
                    call.setInt(1, clientId);
                    if (workerId == null) call.setNull(2, Types.NUMERIC);
                    else call.setInt(2, workerId);
                    call.setInt(3, roomId);
                    call.setString(4, text(checkIn));
                    call.setString(5, text(checkOut));
                    call.setInt(6, guests);
                });
    }

    public void cancelReservation(int reservationId, int workerId) {
        run("cancelar la reserva", "{ call pkg_reservas.sp_cancelar_reserva(?, ?) }", call -> {
            call.setInt(1, reservationId);
            call.setInt(2, workerId);
        });
    }

    public void cancelGuestReservation(int clientId, int reservationId) {
        run("cancelar la reserva", "{ call pkg_reservas.sp_cancelar_reserva_huesped(?, ?) }", call -> {
            call.setInt(1, clientId);
            call.setInt(2, reservationId);
        });
    }

    public void checkIn(int reservationId) {
        run("registrar la llegada", "{ call pkg_reservas.sp_checkin(?) }", call -> call.setInt(1, reservationId));
    }

    public void checkOut(int reservationId) {
        run("registrar la salida", "{ call pkg_reservas.sp_checkout(?) }", call -> call.setInt(1, reservationId));
    }

    @Override
    public int issueInvoice(int reservationId, Invoice.PaymentMethod paymentMethod) {
        return runReturningId("generar el comprobante",
                "{ call pkg_reservas.sp_generar_comprobante(?, ?, ?) }", 3, call -> {
                    call.setInt(1, reservationId);
                    call.setString(2, paymentMethod.name());
                });
    }

    public void payInvoice(int invoiceId, BigDecimal amount) {
        run("registrar el pago", "{ call pkg_reservas.sp_registrar_pago(?, ?) }", call -> {
            call.setInt(1, invoiceId);
            call.setBigDecimal(2, amount);
        });
    }

    @Override
    public BigDecimal calculateTotal(BigDecimal nightlyPrice, int nights, Client.Category category) {
        return callDecimal("calcular el total", "{ ? = call pkg_reservas.fn_calcular_total(?, ?, ?) }", call -> {
            call.setBigDecimal(2, nightlyPrice);
            call.setInt(3, nights);
            call.setString(4, category.name());
        });
    }

    public boolean hasPayments(int reservationId) {
        return callNumber("consultar los pagos", "{ ? = call pkg_reservas.fn_tiene_pagos(?) }",
                call -> call.setInt(2, reservationId)) == 1;
    }

    public List<Room> freeRooms(LocalDate checkIn, LocalDate checkOut, int guests) {
        return queryCursor("buscar habitaciones libres", "{ ? = call pkg_reservas.fn_habitaciones_libres(?, ?, ?) }",
                call -> {
                    call.setString(2, text(checkIn));
                    call.setString(3, text(checkOut));
                    call.setInt(4, guests);
                }, roomMapper::read);
    }
}
