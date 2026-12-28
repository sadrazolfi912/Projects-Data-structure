package model;

// Validate H-Tree user inputs.
public final class InputValidator {

    // Define the safe recursion depth range.
    public static final int MIN_DEPTH = 1;
    public static final int MAX_DEPTH = 7;

    // Prevent object creation.
    private InputValidator() {
    }

    // Validate the recursion depth.
    public static void validateDepth(int depth) {
        if (depth < MIN_DEPTH || depth > MAX_DEPTH) {
            throw new IllegalArgumentException(
                    "Depth must be between 1 and 7."
            );
        }
    }

    // Validate the initial segment length.
    public static void validateLength(double length) {
        if (!Double.isFinite(length) || length <= 0) {
            throw new IllegalArgumentException(
                    "Length must be a positive finite number."
            );
        }
    }
}