package com.smartcampus.exceptions;

/*Thrown when trying to post a reading to a sensor that is under MAINTENANCE.*/

public class SensorUnavailableException extends RuntimeException {
    private final String sensorId;
    private final String status;

    public SensorUnavailableException(String sensorId, String status) {
        super("Sensor " + sensorId + " is currently " + status + " and cannot accept new readings.");
        this.sensorId = sensorId;
        this.status = status;
    }

    public String getSensorId() { return sensorId; }
    public String getStatus() { return status; }
}
