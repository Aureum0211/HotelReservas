package service;

import model.Client;
import model.Employee;
import persistence.PersonProcedures;
import persistence.Repository;

/** Casos de uso de clientes, huéspedes y trabajadores. */
public final class PersonService {
    private final Repository<Client> clients;
    private final Repository<Employee> employees;
    private final PersonProcedures procedures;

    PersonService(Repository<Client> clients, Repository<Employee> employees, PersonProcedures procedures) {
        this.clients = clients;
        this.employees = employees;
        this.procedures = procedures;
    }

    public java.util.List<Client> getClients() { return clients.findAll(); }
    public java.util.List<Employee> getEmployees(Employee actor) {
        requireAdmin(actor);
        return employees.findAll();
    }
    public void requireAdmin(Employee actor) { procedures.requireAdmin(ServiceSupport.employeeId(actor)); }

    public Employee login(String username, String password) {
        int id = procedures.login(username, password);
        return ServiceSupport.getById(employees, id, "el trabajador");
    }
    public Client registerClient(String name, String documentNumber, String email,
                                 String phone, String city, Client.Category category) {
        int id = procedures.registerClient(name, documentNumber, email, phone, city, category);
        return ServiceSupport.getById(clients, id, "el cliente");
    }
    public Client registerGuest(String name, String documentNumber, String email, String phone, String city) {
        int id = procedures.registerGuest(name, documentNumber, email, phone, city);
        return ServiceSupport.getById(clients, id, "el cliente");
    }
    public Employee registerEmployee(String name, String documentNumber, String email, String phone,
                                     String city, Employee.Role role, String username, String password,
                                     Employee actor) {
        int id = procedures.registerEmployee(ServiceSupport.employeeId(actor), name, documentNumber,
                email, phone, city, role, username, password);
        return ServiceSupport.getById(employees, id, "el trabajador");
    }
    public Client findClientByDocument(String documentNumber) {
        return ServiceSupport.getById(clients, procedures.findClientIdByDocument(documentNumber), "el cliente");
    }
}
