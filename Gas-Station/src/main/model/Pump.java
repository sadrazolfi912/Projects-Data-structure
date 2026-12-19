
package model;

// Represents one gas station pump.
public class Pump {

    // Stores the pump ID and current status.
    private final int id;
    private boolean busy;
    private String currentVehicleId;

    // Stores service start and end times in seconds.
    private double serviceStartTime;
    private double serviceEndTime;

    // Creates a new free pump.
    public Pump(int id) {
        if (id <= 0) {
            throw new IllegalArgumentException("Pump ID must be positive.");
        }

        this.id = id;
        this.busy = false;
        this.currentVehicleId = null;
        this.serviceStartTime = 0;
        this.serviceEndTime = 0;
    }

    // Returns the pump ID.
    public int getId() {
        return id;
    }

    // Checks if the pump is busy.
    public boolean isBusy() {
        return busy;
    }

    // Returns the current vehicle ID.
    public String getCurrentVehicleId() {
        return currentVehicleId;
    }

    // Returns the service start time.
    public double getServiceStartTime() {
        return serviceStartTime;
    }

    // Returns the service end time.
    public double getServiceEndTime() {
        return serviceEndTime;
    }

    // Starts serving a vehicle.
    public void startService(String vehicleId,
                             double startTime,
                             double serviceDuration) {

        if (busy) {
            throw new IllegalStateException("Pump is already busy.");
        }

        if (vehicleId == null || vehicleId.isBlank()) {
            throw new IllegalArgumentException("Vehicle ID is required.");
        }

        if (!Double.isFinite(startTime) || startTime < 0) {
            throw new IllegalArgumentException("Invalid start time.");
        }

        if (!Double.isFinite(serviceDuration) || serviceDuration <= 0) {
            throw new IllegalArgumentException("Invalid service duration.");
        }

        this.busy = true;
        this.currentVehicleId = vehicleId;
        this.serviceStartTime = startTime;
        this.serviceEndTime = startTime + serviceDuration;
    }

    // Finishes the current service and frees the pump.
    public void finishService(double currentTime) {

        if (!busy) {
            throw new IllegalStateException("Pump is not busy.");
        }

        if (!Double.isFinite(currentTime) || currentTime < serviceEndTime) {
            throw new IllegalArgumentException("Service is not finished yet.");
        }

        this.busy = false;
        this.currentVehicleId = null;
    }
}
