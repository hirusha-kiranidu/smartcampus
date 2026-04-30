package com.smartcampus.resources;

import com.smartcampus.datastore.DataStore;
import com.smartcampus.exceptions.LinkedResourceNotFoundException;
import com.smartcampus.models.Room;
import com.smartcampus.models.Sensor;

import jakarta.ws.rs.*;
import jakarta.ws.rs.core.MediaType;
import jakarta.ws.rs.core.Response;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

/*Manages sensor resources at /api/v1/sensors*/

@Path("/sensors")
@Produces(MediaType.APPLICATION_JSON)
@Consumes(MediaType.APPLICATION_JSON)
public class SensorResource {

    private final DataStore store = DataStore.getInstance();

    // GET /api/v1/sensors — List all sensors (optional ?type= filter)
    
    @GET
    public Response getAllSensors(@QueryParam("type") String type) {
        List<Sensor> sensorList = new ArrayList<>(store.getSensors().values());

        // Apply optional filter if 'type' query param is provided
        if (type != null && !type.isBlank()) {
            sensorList = sensorList.stream()
                .filter(s -> s.getType().equalsIgnoreCase(type))
                .collect(Collectors.toList());
        }

        return Response.ok(sensorList).build();
    }

    // POST /api/v1/sensors — Register a new sensor

    @POST
    public Response createSensor(Sensor sensor) {
        // Basic validation
        if (sensor == null || sensor.getId() == null || sensor.getId().isBlank()) {
            return Response.status(Response.Status.BAD_REQUEST)
                .entity(Map.of("error", "Sensor ID is required."))
                .build();
        }
        if (sensor.getRoomId() == null || sensor.getRoomId().isBlank()) {
            return Response.status(Response.Status.BAD_REQUEST)
                .entity(Map.of("error", "roomId is required."))
                .build();
        }
        if (store.sensorExists(sensor.getId())) {
            return Response.status(Response.Status.CONFLICT)
                .entity(Map.of("error", "A sensor with ID '" + sensor.getId() + "' already exists."))
                .build();
        }

        // Validate that the referenced room actually exists
        Room room = store.getRoomById(sensor.getRoomId());
        if (room == null) {
            // Throws → ExceptionMapper → 422 Unprocessable Entity
            throw new LinkedResourceNotFoundException("Room", sensor.getRoomId());
        }

        // Default status if not provided
        if (sensor.getStatus() == null || sensor.getStatus().isBlank()) {
            sensor.setStatus("ACTIVE");
        }

        // Save sensor and link it to the room
        store.addSensor(sensor);
        room.getSensorIds().add(sensor.getId());

        return Response.status(Response.Status.CREATED).entity(sensor).build();
    }

    // GET /api/v1/sensors/{sensorId} — Get a specific sensor
    
    @GET
    @Path("/{sensorId}")
    public Response getSensorById(@PathParam("sensorId") String sensorId) {
        Sensor sensor = store.getSensorById(sensorId);
        if (sensor == null) {
            return Response.status(Response.Status.NOT_FOUND)
                .entity(Map.of("error", "Sensor '" + sensorId + "' not found."))
                .build();
        }
        return Response.ok(sensor).build();
    }

    // Sub-Resource Locator: /api/v1/sensors/{sensorId}/readings
    // This delegates all /readings paths to SensorReadingResource.
  
    @Path("/{sensorId}/readings")
    public SensorReadingResource getReadingsResource(@PathParam("sensorId") String sensorId) {
        // Validate sensor exists before delegating
        Sensor sensor = store.getSensorById(sensorId);
        if (sensor == null) {
            throw new NotFoundException("Sensor '" + sensorId + "' not found.");
        }
        // Pass the sensorId context to the sub-resource
        return new SensorReadingResource(sensorId);
    }
}
