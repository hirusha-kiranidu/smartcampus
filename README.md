# Smart Campus Sensor & Room Management API

A RESTful API built with JAX-RS (Jersey) for the University of Westminster Smart Campus initiative.

---

## API Overview

The Smart Campus API manages three core entities:

| Entity | Description |
|---|---|
| Room | A physical room on campus (e.g., LIB-301) |
| Sensor | An IoT sensor deployed in a room (Temperature, CO2, Occupancy) |
| SensorReading | A timestamped historical data point from a sensor |

**Base URL:** `http://localhost:8080/smartcampus/api/v1`

**Resource Hierarchy:**
/api/v1
/rooms
/{roomId}
/sensors
/{sensorId}
/{sensorId}/readings

---

## How to Build and Run

### Prerequisites
- JDK 17
- NetBeans 18
- GlassFish 7

### Steps
1. Open NetBeans
2. Click File → Open Project → select the smartcampus folder
3. Right-click project → Clean and Build
4. Wait for BUILD SUCCESS
5. Right-click project → Run
6. Open browser at: http://localhost:8080/smartcampus/api/v1

---

## Sample curl Commands

**1. Get API discovery info**
```bash
curl -X GET http://localhost:8080/smartcampus/api/v1
```

**2. Get all rooms**
```bash
curl -X GET http://localhost:8080/smartcampus/api/v1/rooms
```

**3. Create a new room**
```bash
curl -X POST http://localhost:8080/smartcampus/api/v1/rooms \
  -H "Content-Type: application/json" \
  -d '{"id":"CONF-201","name":"Conference Room A","capacity":20}'
```

**4. Filter sensors by type**
```bash
curl -X GET "http://localhost:8080/smartcampus/api/v1/sensors?type=Temperature"
```

**5. Add a sensor reading**
```bash
curl -X POST http://localhost:8080/smartcampus/api/v1/sensors/TEMP-001/readings \
  -H "Content-Type: application/json" \
  -d '{"value":24.3}'
```

**6. Delete room with sensors (409 error)**
```bash
curl -X DELETE http://localhost:8080/smartcampus/api/v1/rooms/LIB-301
```

**7. Create sensor with invalid roomId (422 error)**
```bash
curl -X POST http://localhost:8080/smartcampus/api/v1/sensors \
  -H "Content-Type: application/json" \
  -d '{"id":"BAD-001","type":"CO2","status":"ACTIVE","currentValue":0.0,"roomId":"FAKE-999"}'
```

---

## Report: Answers to Coursework Questions

### Part 1.1 — JAX-RS Resource Class Lifecycle

By default, JAX-RS creates a new instance of each Resource class for every incoming HTTP request (request-scoped). This means instance fields are reset on every request, causing stored data to be lost. To prevent this, shared data is stored in a Singleton DataStore class using a static final instance. All Resource classes call DataStore.getInstance() to access the same shared HashMap and ArrayList collections, ensuring data persists across requests. For thread safety in production, ConcurrentHashMap would be used to prevent race conditions.

### Part 1.2 — HATEOAS and Hypermedia Links

HATEOAS (Hypermedia as the Engine of Application State) means including navigation links inside API responses so clients can discover available actions dynamically. Clients do not need to hardcode URLs — they follow links provided in the response. The API becomes self-documenting from a single entry point. When URLs change on the server, clients that follow links adapt automatically. Compared to static documentation which becomes outdated quickly, HATEOAS always reflects the current API state.

### Part 2.1 — Full Objects vs IDs in List Responses

Returning only IDs uses minimal bandwidth but forces the client to make N additional GET requests to fetch details for each room, creating an N+1 request problem. Returning full Room objects uses more bandwidth for the initial response but the client has everything needed in one request. For this project, returning full objects is better because the data is small and reduces the number of round-trips needed.

### Part 2.2 — DELETE Idempotency

Yes, DELETE is idempotent in this implementation. The first DELETE on an existing room removes it and returns 204 No Content. The second DELETE on the same room returns 404 Not Found because the room is already gone. The definition of idempotency is that the server state is the same after one or multiple identical requests. After both calls, the room does not exist in the system, so the state is identical. Returning 404 on a second delete is correct behaviour and does not violate idempotency.

### Part 3.1 — @Consumes(MediaType.APPLICATION_JSON) Consequences

If a client sends a request with Content-Type text/plain or application/xml to a method annotated with @Consumes(MediaType.APPLICATION_JSON), JAX-RS automatically rejects the request with HTTP 415 Unsupported Media Type. The request never reaches our resource method — the framework handles the content type mismatch before our code runs. This ensures type safety without requiring manual validation in every method.

### Part 3.2 — @QueryParam vs Path Segment for Filtering

Query parameter approach (?type=CO2) is superior for filtering because it clearly signals an optional modifier on a collection, not a unique resource identifier. The path /sensors/type/CO2 implies CO2 is a sub-resource or entity, which is semantically incorrect. Multiple filters combine naturally with query params: ?type=CO2&status=ACTIVE. The base resource URL /sensors remains consistent for caching. REST convention is that path segments identify resources while query params filter or modify them.

### Part 4.1 — Sub-Resource Locator Pattern Benefits

The Sub-Resource Locator pattern separates concerns so SensorResource handles sensor CRUD while SensorReadingResource handles readings. This avoids god classes with hundreds of methods for deeply nested paths. Each class has one responsibility, making it easier to read and test independently. Adding new nested resources requires creating a new class and one locator method rather than modifying a large existing class. The nesting in code mirrors the nesting in the URL, making the codebase easier to navigate.

### Part 5.2 — HTTP 422 vs 404 for Missing Reference in Payload

HTTP 422 Unprocessable Entity is more semantically accurate than 404 Not Found when a valid JSON payload contains a reference to a non-existent resource. 404 means the endpoint you requested was not found, but here the endpoint /sensors was found correctly. 422 means the request was understood and syntactically valid, but the semantics of the payload are incorrect. The roomId field is valid JSON but references a resource that does not exist. Using 404 would mislead the client into thinking the API endpoint itself does not exist.

### Part 5.4 — Security Risk of Exposing Stack Traces

Exposing raw Java stack traces is a significant security risk. Class and package names reveal the internal code structure, giving attackers a map of the codebase. Library names and versions expose the technology stack so attackers can look up known CVEs for those exact versions. File paths and line numbers show exactly where an error occurred, helping attackers pinpoint and exploit specific vulnerabilities. Exception messages sometimes include sensitive data like connection strings. The GlobalExceptionMapper addresses this by logging the full exception on the server while returning only a generic safe message to the client.

### Part 5.5 — Why Use Filters for Logging

Using JAX-RS filters for logging is superior to manually inserting Logger.info() in every resource method. One filter class handles logging for every endpoint automatically with no code duplication. Filters apply even if a developer adds a new endpoint and forgets to add logging. Resource methods contain only business logic making them easier to read and test. Changing the log format requires editing one class not dozens of methods. All log entries follow the same pattern automatically, ensuring consistent format across the entire API.