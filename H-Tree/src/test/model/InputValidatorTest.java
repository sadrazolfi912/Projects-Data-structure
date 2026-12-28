package model;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

// Test H-Tree input validation.
class InputValidatorTest {

    // Check valid recursion depths.
    @Test
    void acceptsValidDepth() {
        assertDoesNotThrow(() -> InputValidator.validateDepth(1));
        assertDoesNotThrow(() -> InputValidator.validateDepth(7));
    }

    // Reject invalid recursion depths.
    @Test
    void rejectsInvalidDepth() {
        assertThrows(
                IllegalArgumentException.class,
                () -> InputValidator.validateDepth(0)
        );

        assertThrows(
                IllegalArgumentException.class,
                () -> InputValidator.validateDepth(8)
        );
    }

    // Check valid segment lengths.
    @Test
    void acceptsValidLength() {
        assertDoesNotThrow(() -> InputValidator.validateLength(100));
        assertDoesNotThrow(() -> InputValidator.validateLength(0.5));
    }

    // Reject invalid segment lengths.
    @Test
    void rejectsInvalidLength() {
        assertThrows(
                IllegalArgumentException.class,
                () -> InputValidator.validateLength(0)
        );

        assertThrows(
                IllegalArgumentException.class,
                () -> InputValidator.validateLength(-10)
        );

        assertThrows(
                IllegalArgumentException.class,
                () -> InputValidator.validateLength(Double.NaN)
        );

        assertThrows(
                IllegalArgumentException.class,
                () -> InputValidator.validateLength(Double.POSITIVE_INFINITY)
        );
    }
}
