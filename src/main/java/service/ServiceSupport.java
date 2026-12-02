package service;

import exceptions.InvalidDataException;
import exceptions.ResourceNotFoundException;
import java.util.Optional;
import model.Employee;
import persistence.Repository;

/** Helpers compartidos por los servicios de dominio. */
final class ServiceSupport {
    private ServiceSupport() { }

    static int employeeId(Employee employee) {
        if (employee == null) throw new InvalidDataException("El trabajador es obligatorio.");
        return employee.getId();
    }

    static <T> T getById(Repository<T> repository, int id, String entity) {
        Optional<T> result = repository.findById(id);
        return result.orElseThrow(() -> new ResourceNotFoundException("No existe " + entity + " #" + id));
    }
}
