package model;

import validation.Validator;

/** Datos comunes de clientes y trabajadores. */
public abstract class Person {

    private final int id;
    private final String name;
    private final String documentNumber;
    private final String email;
    private final String phone;
    private final String city;
    private boolean active = true;

    protected Person(int id, String name, String documentNumber, String email, String phone, String city) {
        this.id = Validator.requirePositive(id, "El id de la persona");
        this.name = Validator.requireText(name, "El nombre", 60);
        this.documentNumber = Validator.requireText(documentNumber, "El documento", 15);
        this.email = Validator.requireEmail(email);
        this.phone = Validator.requirePhone(phone);
        this.city = Validator.requireText(city, "La ciudad", 40);
    }

    public void deactivate() { this.active = false; }

    public int getId() { return id; }

    public String getName() { return name; }

    public String getDocumentNumber() { return documentNumber; }

    public String getEmail() { return email; }

    public String getPhone() { return phone; }

    public String getCity() { return city; }

    public boolean isActive() { return active; }

    @Override
    public String toString() { return name + " (" + documentNumber + ")"; }
}
