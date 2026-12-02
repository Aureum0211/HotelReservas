package model;

import validation.Validator;

/** Datos de un cliente del hotel. */
public class Client extends Person {

    /** Categorias de los clientes. */
    public enum Category implements LabelledEnum {
        NEW("Nuevo"), FREQUENT("Frecuente"), VIP("VIP");

        private final String label;
        Category(String label) { this.label = label; }
        @Override public String getLabel() { return label; }
    }

    private final Category category;

    public Client(int id, String name, String documentNumber, String email, String phone,
                  String city, Category category) {
        super(id, name, documentNumber, email, phone, city);
        this.category = Validator.requireNonNull(category, "La categoria");
    }

    public Category getCategory() { return category; }

}
