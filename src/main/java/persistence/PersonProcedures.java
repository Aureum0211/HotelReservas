package persistence;

import model.Client;
import model.Employee;

/** Operaciones Oracle relacionadas con personas y permisos. */
public interface PersonProcedures {
    void requireAdmin(int workerId);
    int registerClient(String name, String document, String email, String phone, String city, Client.Category category);
    int registerGuest(String name, String document, String email, String phone, String city);
    int registerEmployee(int actorId, String name, String document, String email, String phone,
                         String city, Employee.Role role, String username, String password);
    int login(String username, String password);
    int findClientIdByDocument(String document);
}
