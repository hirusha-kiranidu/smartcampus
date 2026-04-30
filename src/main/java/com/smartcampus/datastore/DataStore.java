package com.smartcampus.datastore;

import com.smartcampus.models.Room;
import com.smartcampus.models.Sensor;
import com.smartcampus.models.SensorReading;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * Centralized in-memory data store for the Smart Campus API.
 *
 * Uses a Singleton pattern so all Resource instances (which are request-scoped
 * by default in JAX-RS) share the same data. This prevents data loss between requests.
 *
 * Thread Safety Note: In a production system, you would use ConcurrentHashMap and
 * synchronization. For this coursework, HashMap is sufficient for single-threaded testing.
 */
public class DataStore {

    // --- Singleton Instance ---
    private static final DataStore INSTANCE = new DataStore();

    public static DataStore getInstance() {
        return INSTANCE;
    }

    // --- In-Memory Storage ---
    private final Map<String, Room> rooms = new HashMap<>();
    private final Map<String, Sensor> sensors = new HashMap<>();

    // Key: sensorId -> List of readings for that sensor
    private final Map<String, List<SensorReading>> sensorReadings = new HashMap<>();

    // --- Private Constructor (Singleton) ---
    private DataStore() {
        seedSampleData();
    }

    /**
     * Pre-loads some sample data so the API is not empty on first launch.
     */
    private void seedSampleData() {
        // Sample Rooms
        Room r1 = new Room("LIB-301", "Library Quiet Study", 50);
        Room r2 = new Room("LAB-101", "Computer Science Lab", 30);
        rooms.put(r1.getId(), r1);
        rooms.put(r2.getId(), r2);

        // Sample Sensors
        Sensor s1 = new Sensor("TEMP-001", "Temperature", "ACTIVE", 22.5, "LIB-301");
        Sensor s2 = new Sensor("CO2-001", "CO2", "ACTIVE", 412.0, "LAB-101");
        Sensor s3 = new Sensor("OCC-001", "Occupancy", "MAINTENANCE", 0.0, "LAB-101");

        sensors.put(s1.getId(), s1);
        sensors.put(s2.getId(), s2);
        sensors.put(s3.getId(), s3);

        // Link sensors to rooms
        r1.getSensorIds().add(s1.getId());
        r2.getSensorIds().add(s2.getId());
        r2.getSensorIds().add(s3.getId());

        // Sample Readings
        List<SensorReading> readings1 = new ArrayList<>();
        readings1.add(new SensorReading(21.0));
        readings1.add(new SensorReading(22.5));
        sensorReadings.put(s1.getId(), readings1);

        List<SensorReading> readings2 = new ArrayList<>();
        readings2.add(new SensorReading(400.0));
        sensorReadings.put(s2.getId(), readings2);
    }

    // --- Room Operations ---

    public Map<String, Room> getRooms() { return rooms; }

    public Room getRoomById(String id) { return rooms.get(id); }

    public void addRoom(Room room) { rooms.put(room.getId(), room); }

    public boolean deleteRoom(String id) {
        if (rooms.containsKey(id)) {
            rooms.remove(id);
            return true;
        }
        return false;
    }

    public boolean roomExists(String id) { return rooms.containsKey(id); }

    // --- Sensor Operations ---

    public Map<String, Sensor> getSensors() { return sensors; }

    public Sensor getSensorById(String id) { return sensors.get(id); }

    public void addSensor(Sensor sensor) { sensors.put(sensor.getId(), sensor); }

    public boolean sensorExists(String id) { return sensors.containsKey(id); }

    // --- Sensor Reading Operations ---

    public List<SensorReading> getReadingsForSensor(String sensorId) {
        return sensorReadings.getOrDefault(sensorId, new ArrayList<>());
    }

    public void addReadingForSensor(String sensorId, SensorReading reading) {
        sensorReadings.computeIfAbsent(sensorId, k -> new ArrayList<>()).add(reading);
    }
}
