package exceptions;

/** Error al consultar o modificar datos en un sistema externo. */
public final class DataAccessException extends HotelException {
    public DataAccessException(String message) {
        super(message);
    }

    public DataAccessException(String message, Throwable cause) {
        super(message, cause);
    }
}
