package validation;

import static org.junit.jupiter.api.Assertions.assertDoesNotThrow;
import static org.junit.jupiter.api.Assertions.assertThrows;
import exceptions.InvalidDataException;
import java.time.LocalDate;
import org.junit.jupiter.api.Test;

class ValidatorTest {
    @Test
    void acceptsOnlyOrderedReservationDates() {
        assertDoesNotThrow(() -> Validator.requireDateRange(LocalDate.of(2026, 1, 1), LocalDate.of(2026, 1, 2)));
        assertThrows(InvalidDataException.class,
                () -> Validator.requireDateRange(LocalDate.of(2026, 1, 2), LocalDate.of(2026, 1, 2)));
        assertThrows(InvalidDataException.class,
                () -> Validator.requireDateRange(null, LocalDate.of(2026, 1, 2)));
    }
}
