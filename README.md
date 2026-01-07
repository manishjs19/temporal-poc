# Temporal Demo Application

A Spring Boot 4.0.1 application with Java 21 demonstrating Temporal.io workflow orchestration with retry policies, state management, and message queue integration.

## Features

- **Temporal Workflow Orchestration**: Manages workflow state and execution using Temporal.io
- **Retry Mechanism**: Exponential backoff retry policy with max 3 attempts
- **In-Memory State Tracking**: H2 database stores workflow execution state
- **REST API Integration**: Calls JSONPlaceholder API for dummy data
- **Message Queue**: Sends messages to ActiveMQ
- **Workflow Monitoring**: Track workflow status via REST API

## Architecture

### Temporal Workflow
- **Workflow Interface**: `DemoWorkflow` - defines the workflow contract
- **Workflow Implementation**: `DemoWorkflowImpl` - orchestrates activities with retry logic
- **Activities**: `DemoActivities` - encapsulates business logic (API calls, MQ messaging)

### Retry Policy
- Initial interval: 1 second
- Backoff coefficient: 2.0 (exponential)
- Maximum interval: 30 seconds
- Maximum attempts: 3

### State Management
- Workflow states stored in H2 in-memory database
- States: STARTED, COMPLETED, FAILED
- Tracks workflow ID, run ID, result, errors, and timestamps

## Requirements

- Java 21
- Maven 3.6+
- Temporal Server (running on localhost:7233)

## Running Temporal Server

Before starting the application, ensure Temporal server is running:

```bash
# Using Docker
docker run -p 7233:7233 -p 8233:8233 temporalio/auto-setup
```

Or install Temporal CLI and run:

```bash
temporal server start-dev
```

## Building the Application

```bash
mvn clean install
```

## Running the Application

```bash
mvn spring-boot:run
```

The application will start on `http://localhost:8080`

## API Endpoints

### Start Workflow
Initiates a new Temporal workflow execution.

```bash
POST http://localhost:8080/api/workflow/execute
```

Response:
```json
{
  "message": "Workflow started successfully",
  "workflowId": "demo-workflow-<uuid>"
}
```

### Check Workflow Status
Retrieves the current state of a workflow.

```bash
GET http://localhost:8080/api/workflow/status/{workflowId}
```

Response:
```json
{
  "id": 1,
  "workflowId": "demo-workflow-<uuid>",
  "runId": "<run-id>",
  "status": "COMPLETED",
  "result": "Workflow completed successfully",
  "error": null,
  "createdAt": "2026-01-06T18:00:00",
  "updatedAt": "2026-01-06T18:00:05",
  "completedAt": "2026-01-06T18:00:05"
}
```

## Workflow Execution Flow

1. Client calls `/api/workflow/execute`
2. Temporal workflow is started with unique ID
3. Workflow state saved to H2 database (status: STARTED)
4. **Activity 1**: Call dummy API (with retry on failure)
5. **Activity 2**: Send message to MQ (with retry on failure)
6. Workflow state updated to COMPLETED or FAILED
7. Client can query workflow status using workflow ID

## Configuration

All configuration is in `src/main/resources/application.properties`:

### Temporal Configuration
```properties
temporal.server.host=localhost
temporal.server.port=7233
temporal.namespace=default
temporal.task.queue=demo-task-queue
```

### Database Configuration
```properties
spring.datasource.url=jdbc:h2:mem:workflowdb
spring.h2.console.enabled=true
spring.h2.console.path=/h2-console
```

Access H2 console at: `http://localhost:8080/h2-console`
- JDBC URL: `jdbc:h2:mem:workflowdb`
- Username: `sa`
- Password: (empty)

### ActiveMQ Configuration
```properties
spring.activemq.broker-url=vm://localhost?broker.persistent=false
mq.topic.name=dummy-topic
```

### API Configuration
```properties
api.dummy.url=https://jsonplaceholder.typicode.com/posts/1
```

## Project Structure

```
src/main/java/com/example/demo/
├── config/
│   └── TemporalConfig.java              # Temporal client & worker configuration
├── controller/
│   └── WorkflowController.java          # REST API endpoints
├── entity/
│   └── WorkflowState.java               # JPA entity for workflow state
├── model/
│   └── DummyApiResponse.java            # API response model
├── repository/
│   └── WorkflowStateRepository.java     # JPA repository
├── service/
│   ├── ApiService.java                  # HTTP client service
│   ├── MessageService.java              # JMS message service
│   └── TemporalWorkflowService.java     # Workflow orchestration service
├── temporal/
│   ├── activity/
│   │   ├── DemoActivities.java          # Activity interface
│   │   └── DemoActivitiesImpl.java      # Activity implementation
│   └── workflow/
│       ├── DemoWorkflow.java            # Workflow interface
│       └── DemoWorkflowImpl.java        # Workflow implementation with retry
└── DemoApplication.java                 # Spring Boot application
```

## Error Handling

- If an activity fails, Temporal automatically retries based on the retry policy
- After 3 failed attempts, the workflow is marked as FAILED
- Error details are stored in the workflow state
- All errors are logged with full stack traces

## Monitoring

- View workflow history in Temporal UI: `http://localhost:8233` (Temporal server)
- Check workflow states in H2 console: `http://localhost:8080/h2-console`
- Application logs show detailed execution flow
- Spring Boot Actuator endpoints available for health checks

## Technologies Used

- Spring Boot 4.0.1
- Java 21
- Temporal SDK 1.25.2
- Spring Data JPA
- H2 Database
- Spring Web
- Spring JMS
- ActiveMQ
- Maven
