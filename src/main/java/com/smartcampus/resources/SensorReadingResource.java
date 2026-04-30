package com.smartcampus.resources;

import com.smartcampus.datastore.DataStore;
import com.smartcampus.exceptions.SensorUnavailableException;
import com.smartcampus.models.Sensor;
import com.smartcampus.models.SensorReading;

import jakarta.ws.rs.*;
import jakarta.ws.rs.core.MediaType;
import jakarta.ws.rs.core.Response;
import java.util.List;
import java.util.Map;

/*Sub-resource for sensor readings at /api/v1/sensors/{sensorId}/readings*/

@Produces(MediaType.APPLICATION_JSON)
@Consumes(MediaType.APPLICATION_JSON)
public class SensorReadingResource {

    private final DataStore store = DataStore.getInstance();
    private final String sensorId;  // Injected by SensorResource locator

    public SensorReadingResource(String sensorId) {
        this.sensorId = sensorId;
    }

    // GET /api/v1/sensors/{sensorId}/readings — Get all readings for a sensor
  
    @GET
    public Response getReadings() {
        List<SensorReading> readings = store.getReadingsForSensor(sensorId);
        return Response.ok(readings).build();
    }

    // POST /api/v1/sensors/{sensorId}/readings — Add a new reading
    
    @POST
    public Response addReading(SensorReading reading) {
        Sensor sensor = store.getSensorById(sensorId);

        // Block readings for sensors under MAINTENANCE
        if ("MAINTENANCE".equalsIgnoreCase(sensor.getStatus())) {
            throw new SensorUnavailableException(sensorId, sensor.getStatus());  // → 403
        }

        // Validate the incoming reading
        if (reading == null) {
            return Response.status(Response.Status.BAD_REQUEST)
                .entity(Map.of("error", "Reading body is required."))
                .build();
        }

        // Create a proper reading with auto-generated ID and timestamp
        SensorReading newReading = new SensorReading(reading.getValue());

        // Save the reading
        store.addReadingForSensor(sensorId, newReading);

        // Side effect: update the sensor's currentValue for data consistency
        sensor.setCurrentValue(newReading.getValue());

        return Response.status(Response.Status.CREATED).entity(newReading).build();
    }
}
