package ui;

import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.time.temporal.ChronoUnit;
import java.util.Locale;
import java.util.function.Consumer;
import java.util.function.Function;
import java.util.concurrent.Callable;
import exceptions.InvalidDataException;
import javafx.beans.property.SimpleStringProperty;
import javafx.scene.control.Alert;
import javafx.scene.control.ButtonType;
import javafx.scene.control.Label;
import javafx.scene.control.TableCell;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableView;
import javafx.scene.layout.Region;
import javafx.scene.layout.StackPane;
import javafx.util.StringConverter;
import model.Room;
import model.LabelledEnum;
import model.Invoice;
import model.Reservation;

/** Metodos de apoyo para las pantallas. */
final class Ui {

    private static final Locale CO = Locale.forLanguageTag("es-CO");
    private static final DateTimeFormatter FECHA = DateTimeFormatter.ofPattern("dd/MM/yyyy");

    private Ui() { }

    // ------------------------------------------------------------------ formato

    static String dinero(double valor) {
        return String.format(CO, "$%,.0f", valor);
    }

    static String fecha(LocalDate fecha) {
        return fecha == null ? "" : fecha.format(FECHA);
    }

    static long noches(LocalDate entrada, LocalDate salida) {
        return (entrada == null || salida == null) ? 0 : ChronoUnit.DAYS.between(entrada, salida);
    }

    static String mensaje(Throwable error) {
        return error.getMessage() == null ? error.toString() : error.getMessage();
    }

    static String es(Object valor) {
        return valor instanceof LabelledEnum labelled ? labelled.getLabel() : String.valueOf(valor);
    }

    static <E extends Enum<E>> StringConverter<E> conversor() {
        return new StringConverter<>() {
            @Override
            public String toString(E valor) {
                return valor == null ? "" : es(valor);
            }

            @Override
            public E fromString(String texto) {
                return null;
            }
        };
    }

    static String habitacion(Room r) {
        return r.getNumber() + " - " + es(r.getType()) + " - hasta " + r.getCapacity()
                + " personas - " + dinero(r.getPricePerNight()) + "/noche";
    }

    static StringConverter<Room> conversorHabitacion() {
        return new StringConverter<>() {
            @Override
            public String toString(Room r) {
                return r == null ? "" : habitacion(r);
            }

            @Override
            public Room fromString(String texto) {
                return null;
            }
        };
    }

    // ------------------------------------------------------------------ avisos

    static void info(String mensaje) {
        Alert alerta = new Alert(Alert.AlertType.INFORMATION, mensaje, ButtonType.OK);
        alerta.setHeaderText(null);
        estilizar(alerta, "dialog-icono-info", "ico-check");
        alerta.showAndWait();
    }

    static boolean confirmar(String mensaje) {
        Alert alerta = new Alert(Alert.AlertType.CONFIRMATION, mensaje, ButtonType.YES, ButtonType.NO);
        alerta.setHeaderText(null);
        estilizar(alerta, "dialog-icono-pregunta", "ico-pregunta");
        return alerta.showAndWait().filter(b -> b == ButtonType.YES).isPresent();
    }

    static void ejecutar(Runnable accion) {
        try {
            accion.run();
        } catch (RuntimeException error) {
            Alert alerta = new Alert(Alert.AlertType.WARNING, mensaje(error), ButtonType.OK);
            alerta.setHeaderText("No se pudo completar la acción");
            estilizar(alerta, "dialog-icono-aviso", "ico-alerta");
            alerta.showAndWait();
        }
    }

    static <T> void consultar(Callable<T> consulta, Consumer<T> alCompletar) {
        ejecutar(() -> {
            try {
                alCompletar.accept(consulta.call());
            } catch (Exception error) {
                throw new RuntimeException(mensaje(error), error);
            }
        });
    }

    /** Aplica a una ventana emergente la hoja de estilos de la aplicacion y un icono propio. */
    private static void estilizar(Alert alerta, String claseFondo, String claseIcono) {
        alerta.getDialogPane().getStylesheets().add(Ui.class.getResource("/ui/estilos.css").toExternalForm());
        Region icono = new Region();
        icono.getStyleClass().addAll("ico", "ico-grande", claseIcono);
        StackPane marco = new StackPane(icono);
        marco.getStyleClass().addAll("dialog-icono", claseFondo);
        alerta.setGraphic(marco);
        if (Sesion.ventana != null) {
            alerta.initOwner(Sesion.ventana);
        }
    }

    // ------------------------------------------------------------------ tablas

    static <T> void columna(TableView<T> tabla, int indice, Function<T, Object> valor) {
        @SuppressWarnings("unchecked")
        TableColumn<T, String> col = (TableColumn<T, String>) tabla.getColumns().get(indice);
        col.setCellValueFactory(celda -> new SimpleStringProperty(String.valueOf(valor.apply(celda.getValue()))));
    }

    static <T> void columnaEstado(TableView<T> tabla, int indice, Function<T, Object> valor) {
        @SuppressWarnings("unchecked")
        TableColumn<T, String> col = (TableColumn<T, String>) tabla.getColumns().get(indice);
        col.setCellValueFactory(celda -> new SimpleStringProperty(es(valor.apply(celda.getValue()))));
        col.setCellFactory(c -> new TableCell<>() {
            @Override
            protected void updateItem(String texto, boolean vacio) {
                super.updateItem(texto, vacio);
                if (vacio || texto == null) {
                    setText(null);
                    setGraphic(null);
                    return;
                }
                Label etiqueta = new Label(texto);
                T fila = getTableRow() == null ? null : getTableRow().getItem();
                Object estado = fila == null ? texto : valor.apply(fila);
                etiqueta.getStyleClass().addAll("badge", claseEstado(estado));
                setText(null);
                setGraphic(etiqueta);
            }
        });
    }

    static String claseEstado(Object estado) {
        if (estado instanceof Reservation.Status status) {
            return switch (status) {
                case CHECKED_IN -> "badge-ok";
                case ACTIVE -> "badge-aviso";
                case CHECKED_OUT -> "badge-neutro";
                case CANCELLED -> "badge-malo";
            };
        }
        if (estado instanceof Invoice.Status status) {
            return switch (status) {
                case PAID -> "badge-ok";
                case PENDING -> "badge-aviso";
                case PARTIALLY_PAID -> "badge-medio";
                case REFUNDED, VOIDED -> "badge-neutro";
            };
        }
        String texto = String.valueOf(estado);
        return switch (texto) {
            case "En el hotel", "Pagado", "Disponible", "Operativa" -> "badge-ok";
            case "Confirmada", "Pendiente" -> "badge-aviso";
            case "Pago parcial" -> "badge-medio";
            case "Cancelada", "Anulado", "No disponible" -> "badge-malo";
            case "En mantenimiento" -> "badge-medio";
            default -> "badge-neutro";
        };
    }

    static <T> void conSeleccion(TableView<T> tabla, Consumer<T> accion) {
        T elegido = tabla.getSelectionModel().getSelectedItem();
        if (elegido == null) {
            info("Primero selecciona una fila de la tabla.");
            return;
        }
        ejecutar(() -> accion.accept(elegido));
    }

    static double leerNumero(String texto, String nombre) {
        try {
            return Double.parseDouble(texto.trim().replace(",", "."));
        } catch (RuntimeException error) {
            throw new InvalidDataException(nombre + " debe ser un numero.");
        }
    }
}
