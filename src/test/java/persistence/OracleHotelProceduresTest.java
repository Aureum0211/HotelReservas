package persistence;

import static org.junit.jupiter.api.Assertions.assertEquals;
import org.junit.jupiter.api.Test;

class OracleHotelProceduresTest {
    @Test
    void extractsTheOracleApplicationMessage() {
        assertEquals("No existe la reserva.", OracleHotelProcedures.oracleMessage(
                "ORA-20030: No existe la reserva.\nORA-06512: línea 1", 20030));
    }
}
