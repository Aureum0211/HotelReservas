package persistence;

import exceptions.*;
import java.math.*;
import java.sql.*;
import java.time.*;
import java.util.*;
import model.*;
import oracle.jdbc.OracleTypes;

/** Implementación Oracle de las operaciones del área. */
public final class OraclePersonProcedures extends OracleCaller implements PersonProcedures {
    public OraclePersonProcedures(Connection connection) { super(connection); }

    public void requireAdmin(int workerId) {
        run("comprobar permisos", "{ call sp_exigir_admin(?) }", call -> call.setInt(1, workerId));
    }

    @Override
    public int registerClient(String name, String document, String email, String phone, String city,
                              Client.Category category) {
        return runReturningId("registrar el cliente",
                "{ call pkg_personas.sp_registrar_cliente(?, ?, ?, ?, ?, ?, ?) }", 7, call -> {
                    call.setString(1, name);
                    call.setString(2, document);
                    call.setString(3, email);
                    call.setString(4, phone);
                    call.setString(5, city);
                    call.setString(6, category.name());
                });
    }

    public int registerGuest(String name, String document, String email, String phone, String city) {
        return runReturningId("registrar al huesped",
                "{ call pkg_personas.sp_registrar_huesped(?, ?, ?, ?, ?, ?) }", 6, call -> {
                    call.setString(1, name);
                    call.setString(2, document);
                    call.setString(3, email);
                    call.setString(4, phone);
                    call.setString(5, city);
                });
    }

    @Override
    public int registerEmployee(int actorId, String name, String document, String email, String phone,
                                String city, Employee.Role role, String username, String password) {
        return runReturningId("registrar el trabajador",
                "{ call pkg_personas.sp_registrar_trabajador(?, ?, ?, ?, ?, ?, ?, ?, ?, ?) }", 10, call -> {
                    call.setInt(1, actorId);
                    call.setString(2, name);
                    call.setString(3, document);
                    call.setString(4, email);
                    call.setString(5, phone);
                    call.setString(6, city);
                    call.setString(7, role.name());
                    call.setString(8, username);
                    call.setString(9, password);
                });
    }

    public int login(String username, String password) {
        return callNumber("iniciar sesion", "{ ? = call pkg_personas.fn_login(?, ?) }", call -> {
            call.setString(2, username);
            call.setString(3, password);
        });
    }

    public int findClientIdByDocument(String document) {
        return callNumber("buscar al cliente",
                "{ ? = call pkg_personas.fn_buscar_cliente_por_documento(?) }", call -> call.setString(2, document));
    }
}
