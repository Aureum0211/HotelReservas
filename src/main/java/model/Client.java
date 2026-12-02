package model;

import validation.Validator;

/** Datos de un cliente del hotel. */
public class Client extends Person {

    /** Categorias de los clientes. */
    public enum Category {
        
        NEW,
        
        FREQUENT,
        
        VIP
    }

    private final Category category;

    public Client(int id, String name, String documentNumber, String email, String phone,
                  String city, Category category) {
        super(id, name, documentNumber, email, phone, city);
        this.category = Validator.requireNonNull(category, "La categoria");
    }

    public Category getCategory() { return category; }

}
