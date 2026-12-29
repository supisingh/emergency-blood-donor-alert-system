# Emergency Blood Donor Alert System

A Java Spring Boot based web application that helps hospitals find registered blood donors during emergencies using blood group and city matching.

This is an academic prototype demonstrating donor registration, blood request processing, donor matching and simulated notification handling using Apache Kafka.

## Project Overview

The application connects two main users:

- **Donors:** Register with their name, phone number, blood group and city.
- **Hospitals:** Raise blood requests by entering the hospital name, required blood group and city.

The system searches for available donors matching the required blood group and city, processes notification events and displays the request status.

## Key Features

- Donor registration
- Blood request submission
- Automatic donor matching based on blood group and city
- Asynchronous event processing using Apache Kafka
- Simulated donor notification processing
- Request status tracking
- Notification logs stored in the database

## Technologies Used

| Technology | Purpose |
|---|---|
| Java 17 | Backend programming |
| Spring Boot | Backend application development |
| Spring MVC | Handles web requests |
| Spring Data JPA | Database operations |
| H2 Database | Stores application data |
| Thymeleaf | Dynamic HTML pages |
| HTML and CSS | Frontend design |
| JavaScript | Fetches and updates request status |
| Apache Kafka | Asynchronous event processing |
| Maven | Dependency and build management |
| Docker Compose | Runs Kafka and Zookeeper |

## How the System Works

1. A donor registers on the website by entering their details.
2. Donor information is saved in the `donors` table.
3. A hospital submits a blood request.
4. The request is saved in the `blood_requests` table with an initial status of `PENDING`.
5. `BloodRequestProducer` publishes a request event to the `blood-request-events` Kafka topic.
6. `MatchingConsumer` receives the event and searches for donors with the same blood group and city, whose availability is true.
7. For every matching donor, a notification event is published to the `donor-notification-events` topic.
8. `NotificationConsumer` processes these events, prints a simulated alert in the console and saves notification records in the `notification_logs` table.
9. The status API returns the request details and notification logs to the frontend.
10. JavaScript refreshes the status information every two seconds.

## Kafka Event Processing

The project uses two Kafka topics:

**1. blood-request-events**
- Receives blood request events.
- Consumed by `MatchingConsumer`.

**2. donor-notification-events**
- Receives donor notification events.
- Consumed by `NotificationConsumer`.

This event-driven approach separates request submission, donor matching and notification processing.

## Database Tables

The application uses three main tables:

- `donors` – Stores donor details and availability.
- `blood_requests` – Stores hospital blood requests and their status.
- `notification_logs` – Stores simulated notification records.

**Database:** H2 In-Memory Database

**JDBC URL:** `jdbc:h2:mem:blooddb`

## Project Structure

```text
src/
 └── main/
     ├── java/com/college/blooddonor/
     │   ├── controller/
     │   ├── model/
     │   ├── repository/
     │   ├── dto/
     │   ├── kafka/
     │   └── BloodDonorApplication.java
     │
     └── resources/
         ├── templates/
         ├── static/css/
         └── application.properties

docker-compose.yml
pom.xml
README.md
.gitignore
```

## Prerequisites

- Java 17
- Maven
- Docker Engine and Docker Compose
- IntelliJ IDEA or another Java IDE

## How to Run the Project

**Step 1: Start Kafka and Zookeeper**

Open a terminal in the project folder and run:

```bash
docker compose up -d
```

On Ubuntu, if your Docker user permissions require it, use:

```bash
sudo docker compose up -d
```

**Step 2: Start the Spring Boot application**

Run the following command:

```bash
mvn spring-boot:run
```

You can also run `BloodDonorApplication.java` directly from IntelliJ IDEA.

**Step 3: Open the application**

Open the browser and visit:

`http://localhost:8080`

**Step 4: Test the application**

1. Register donors with the same blood group and city.
2. Raise a blood request using the same blood group and city.
3. Open the request status page.
4. Check the status and matched donor details.
5. Check the application console for Kafka processing logs.

## H2 Database Console

Open:

`http://localhost:8080/h2-console`

Use the following details:

- JDBC URL: `jdbc:h2:mem:blooddb`
- Username: `sa`
- Password: 

You can view the donor, blood request and notification log records using SQL queries.

## Limitations

- Notifications are simulated through console logs and database records. Real SMS, WhatsApp or email delivery is not implemented.
- H2 is an in-memory database, so data is temporary and gets cleared when the application stops.
- The application does not include a complete authentication and authorization system.
- Medical eligibility verification and direct hospital integration are not implemented.
- Donor availability is based on the stored availability field.

## Future Scope

- Integrate real SMS, WhatsApp and email notification services.
- Use a permanent database such as MySQL or PostgreSQL.
- Add secure user authentication and role-based access.
- Add donor verification and availability updates.
- Integrate with hospitals and blood banks.
- Add donor response tracking.

## Note

This project is an academic prototype developed to demonstrate a basic emergency blood donor matching workflow using Java, Spring Boot and Apache Kafka. It is not a production-ready medical or blood donation platform.
