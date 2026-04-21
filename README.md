# Smart Campus API

A RESTful API built with JAX-RS (Jersey) for managing Rooms and Sensors across a university Smart Campus infrastructure.

## API Overview

Base URL: http://localhost:8080/SmartCampus/api/v1

The API manages:
- Rooms - Campus rooms with capacity and sensor tracking
- Sensors - Environmental sensors deployed in rooms
- Sensor Readings - Historical data logged by each sensor

## Technology Stack

- Java 11+
- JAX-RS Jersey 2.41
- Maven
- In memory storage using HashMap and ArrayList
- GlassFish servlet container

## How to Build and Run

1. Clone the repository:
git clone https://github.com/Akshaiaan/SmartCampus.git

2. Open NetBeans and go to File → Open Project → Select SmartCampus folder

3. Right click project → Clean and Build

4. Right click project → Run

5. API will be available at http://localhost:8080/SmartCampus/api/v1

## API Endpoints

### Discovery
GET /api/v1 - API metadata and resource links

### Rooms
GET /api/v1/rooms - Get all rooms
POST /api/v1/rooms - Create a new room
GET /api/v1/rooms/{roomId} - Get room by ID
DELETE /api/v1/rooms/{roomId} - Delete a room

### Sensors
GET /api/v1/sensors - Get all sensors
GET /api/v1/sensors?type=CO2 - Filter sensors by type
POST /api/v1/sensors - Register a new sensor

### Sensor Readings
GET /api/v1/sensors/{sensorId}/readings - Get reading history
POST /api/v1/sensors/{sensorId}/readings - Add new reading

## Sample curl Commands

1. Get API Discovery
curl -X GET http://localhost:8080/SmartCampus/api/v1

2. Get All Rooms
curl -X GET http://localhost:8080/SmartCampus/api/v1/rooms

3. Create a New Room
curl -X POST http://localhost:8080/SmartCampus/api/v1/rooms -H "Content-Type: application/json" -d "{\"id\":\"HALL-101\",\"name\":\"Main Hall\",\"capacity\":100}"

4. Create a New Sensor
curl -X POST http://localhost:8080/SmartCampus/api/v1/sensors -H "Content-Type: application/json" -d "{\"id\":\"TEMP-002\",\"type\":\"Temperature\",\"status\":\"ACTIVE\",\"currentValue\":21.0,\"roomId\":\"HALL-101\"}"

5. Get Sensors Filtered by Type
curl -X GET "http://localhost:8080/SmartCampus/api/v1/sensors?type=Temperature"

6. Add a Sensor Reading
curl -X POST http://localhost:8080/SmartCampus/api/v1/sensors/TEMP-001/readings -H "Content-Type: application/json" -d "{\"value\":23.5}"

7. Delete a Room with sensors - expect 409 Conflict
curl -X DELETE http://localhost:8080/SmartCampus/api/v1/rooms/LIB-301

## Report Answers

### Part 1.1 - JAX-RS Resource Lifecycle
By default JAX-RS creates a new instance of a resource class for every incoming HTTP request. This means each request gets its own object. Because of this shared data cannot be stored as instance variables inside resource classes as doing so would cause data loss between requests. To handle this a Singleton DataStore class is used which holds all in-memory data in HashMaps shared across all requests. This ensures data persists between requests while keeping the resource classes stateless.

### Part 1.2 - HATEOAS
HATEOAS means that API responses include links to related resources and available actions. This makes the API self-documenting so clients can discover what they can do next without reading external documentation. For example a response for a room could include a link to its sensors. This reduces coupling between client and server meaning the server can change URLs without breaking clients that follow the links dynamically.

### Part 2.1 - ID-only vs Full Object Returns
Returning only IDs in a list reduces network bandwidth significantly when there are thousands of rooms but forces the client to make additional requests to fetch details for each room. Returning full objects increases payload size but reduces the number of requests needed. For large collections returning IDs is generally preferred to avoid overwhelming the network while a separate detail endpoint handles full data retrieval.

### Part 2.2 - DELETE Idempotency
The DELETE operation is idempotent in this implementation. The first DELETE request removes the room and returns 200 OK. Any subsequent DELETE request for the same room ID will return 404 Not Found because the room no longer exists. The server state does not change after the first deletion so the room remains absent regardless of how many times the request is repeated. This satisfies the definition of idempotency.

### Part 3.1 - @Consumes Annotation
If a client sends data in a format other than application/json to an endpoint annotated with @Consumes(MediaType.APPLICATION_JSON) JAX-RS will automatically reject the request and return an HTTP 415 Unsupported Media Type response. The resource method will never be invoked. This protects the API from receiving unexpected data formats that it cannot deserialize.

### Part 3.2 - QueryParam vs PathParam for Filtering
Using @QueryParam for filtering is superior because query parameters are optional by nature so the endpoint works with or without them. Path parameters imply a fixed resource hierarchy making them harder to extend with multiple filters. Query parameters allow combining multiple filters easily without changing the URL structure which is the standard REST convention for searching and filtering collections.

### Part 4.1 - Sub-Resource Locator Pattern
The Sub-Resource Locator pattern delegates handling of nested paths to separate dedicated classes. Instead of defining all endpoints in one massive controller each resource has its own class with focused responsibilities. This improves maintainability readability and testability. In large APIs with dozens of nested resources this pattern prevents controllers from becoming unmanageable.

### Part 5.2 - Cybersecurity Risks of Stack Traces
Exposing internal Java stack traces to API consumers is a serious security risk. Stack traces reveal internal package names and class structure, library names and versions which can be cross-referenced with known vulnerabilities, file paths on the server, and the exact line of code where the error occurred. An attacker can use this information to identify outdated libraries with known exploits and craft targeted attacks. The global exception mapper prevents this by returning only a generic 500 message.

### Part 5.3 - Why Use Filters for Cross-Cutting Concerns
Using JAX-RS filters for logging is far superior to inserting Logger statements in every resource method. Filters are applied automatically to every request and response without modifying business logic. This follows the Separation of Concerns principle where resource methods focus purely on their logic while filters handle observability. It also means logging behaviour can be changed in one place without touching dozens of resource methods.