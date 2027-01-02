package presentation;

import model.*;
import simulation.Station;
import java.util.*;

public record Scenario(int pumps, List<Vehicle> cars) {
    public static final int LIMIT = 500;
    public static final List<String> DEFAULTS = List.of("3","50","2","8","5","15","42");

    public Scenario {
        if (pumps < 1 || pumps > 64) throw new IllegalArgumentException("Use 1 to 64 pumps");
        cars = List.copyOf(cars);
        if (cars.size() > LIMIT) throw new IllegalArgumentException("At most 500 vehicles");
    }

    public Station station() {
        var units = new ArrayList<Pump>();
        for (int i = 1; i <= pumps; i++) units.add(new FuelPump(i));
        return new Station(cars, units);
    }

    public record Validation(Scenario scenario, Map<Integer,String> errors) {}

    /** A non-null script selects the R03 explicit input mode, including an empty run. */
    public static Validation validate(List<String> fields, String script) {
        var errors = new LinkedHashMap<Integer,String>();
        long[] numbers = new long[7];
        int[] lower = {1,1,0,0,1,1};
        int[] upper = {64,LIMIT,86400,86400,86400,86400};
        for (int i = 0; i < (script == null ? 7 : 1); i++) {
            try {
                long n = Long.parseLong(fields.get(i).strip());
                if (i < 6 && (n < lower[i] || n > upper[i]))
                    errors.put(i, "Enter a value from " + lower[i] + " to " + upper[i]);
                numbers[i] = n;
            } catch (NumberFormatException ex) {
                errors.put(i, i == 6 ? "Seed must be a signed 64-bit integer" : "Enter a whole number");
            }
        }
        for (int i : new int[]{2,4})
            if (!errors.containsKey(i) && !errors.containsKey(i+1) && numbers[i] > numbers[i+1])
                errors.put(i, "Minimum cannot exceed maximum");
        if (!errors.isEmpty()) return new Validation(null, errors);
        try {
            var cars = script == null ? generate(numbers) : parse(script);
            var scenario = new Scenario((int)numbers[0], cars);
            if (script != null) scenario.station(); // Check duplicate IDs and all accumulated times.
            return new Validation(scenario, Map.of());
        } catch (ArithmeticException ex) {
            errors.put(7, "Time or statistics exceed the 64-bit limit");
        } catch (IllegalArgumentException ex) {
            errors.put(7, ex.getMessage());
        }
        return new Validation(null, errors);
    }

    private static List<Vehicle> generate(long[] values) {
        var random = new Random(values[6]);
        var result = new ArrayList<Vehicle>();
        long time = 0;
        for (int i = 1; i <= values[1]; i++) {
            if (i > 1) time += random.nextInt((int)values[2], (int)values[3]+1);
            result.add(new Vehicle(i, time, random.nextInt((int)values[4], (int)values[5]+1)));
        }
        return result;
    }

    private static List<Vehicle> parse(String text) {
        if (text.length() > 32768) throw new IllegalArgumentException("Manual input exceeds 32 KiB of text");
        var result = new ArrayList<Vehicle>();
        for (String line : text.lines().toList()) {
            if (line.isBlank()) continue;
            var parts = line.strip().split(":", 4);
            try {
                if (parts.length != 3) throw new NumberFormatException();
                result.add(new Vehicle(Integer.parseInt(parts[0].strip()), Long.parseLong(parts[1].strip()), Long.parseLong(parts[2].strip())));
            } catch (NumberFormatException ex) {
                throw new IllegalArgumentException("Use id:arrival:duration, one vehicle per line");
            }
        }
        return result;
    }
}
