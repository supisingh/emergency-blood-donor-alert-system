# Emergency Blood Donor Alert System

An MCA project demonstrating an event-driven architecture using Spring Boot + Apache Kafka.

## What this project does

1. A donor registers once with their blood group and city.
2. A hospital raises an urgent request for a blood group in a city.
3. The system automatically finds every matching, available donor and "notifies" them - all
   without the hospital or the donor's app ever calling each other directly. Kafka sits in
   the middle and connects the two sides.
4. The hospital watches a live status page update in real time as donors get matched and notified.

## The three moving parts (in plain English)

- **Request Service** (`RequestController` + `BloodRequestProducer`) - saves the request, then
  drops a message into Kafka. Its job ends there. It does NOT know who will read that message.
- **Matching Service** (`MatchingConsumer`) - sits and waits. The moment a request message
  appears, it searches the donor database and creates one notification message per matched donor.
- **Notification Service** (`NotificationConsumer`) - sits and waits for those notification
  messages, and "sends" the alert (simulated here with a console log + a database record).

This chain (Request -> Kafka -> Matching -> Kafka -> Notification) is the entire point of the
project: each stage is independent and doesn't call the others directly.

## Prerequisites (install these once)

1. **Java 17** - https://adoptium.net/ (choose version 17)
2. **Maven** - usually bundled with your IDE (IntelliJ/Eclipse/VS Code). Check with `mvn -version`
3. **Docker Desktop** - https://www.docker.com/products/docker-desktop/ (this runs Kafka for you,
   no manual Kafka install needed)

## How to run it - step by step

### Step 1: Start Kafka
Open a terminal in this project folder and run:
```
docker-compose up -d
```
This downloads and starts Kafka + Zookeeper in the background. Leave it running.
(To stop it later: `docker-compose down`)

### Step 2: Start the Spring Boot application
Open the project in your IDE (IntelliJ IDEA is recommended - free Community edition works fine),
let it download the Maven dependencies (needs internet, first time only), then run the
`BloodDonorApplication.java` file (right-click -> Run).

Or from terminal:
```
mvn spring-boot:run
```

You should see log lines ending with something like `Started BloodDonorApplication`.

### Step 3: Open the app
Go to **http://localhost:8080** in your browser.

### Step 4: Try the full flow
1. Click "Register as Donor" - register 2-3 donors with the SAME blood group and city
   (e.g. all "O+", all "Indore") so you have something to match against.
2. Click "Raise Blood Request" - raise a request for that same blood group and city.
3. You'll land on a status page that refreshes every 2 seconds - watch the status change from
   `PENDING` -> `MATCHING` -> `DONORS_NOTIFIED`, and watch the donor list fill in live.
4. Check your IDE's console/terminal - you'll see `[PRODUCER]`, `[MATCHING]`, and `[NOTIFY]` log
   lines proving the messages actually flowed through Kafka.

### Bonus: see the raw database
Go to **http://localhost:8080/h2-console**, and use JDBC URL `jdbc:h2:mem:blooddb`,
username `sa`, blank password. You can literally see the `DONORS`, `BLOOD_REQUESTS`, and
`NOTIFICATION_LOGS` tables filling up - great to show in your viva.

## Project structure

```
src/main/java/com/college/blooddonor/
  BloodDonorApplication.java     - starts the app
  model/                         - database tables (Donor, BloodRequest, NotificationLog)
  repository/                    - auto-generated database queries
  dto/                           - the "envelopes" that travel through Kafka
  kafka/
    BloodRequestProducer.java    - sends the first message
    MatchingConsumer.java        - listens, matches donors, sends the second message
    NotificationConsumer.java    - listens, "notifies" the donor
  controller/                    - connects your browser to all of the above
src/main/resources/
  templates/                     - the HTML pages (Thymeleaf)
  static/css/style.css           - styling
  application.properties         - configuration (database + Kafka settings)
```

## Ideas to extend this (for extra marks / Chapter 4 depth)

- Load test with JMeter: raise 100 requests at once and graph how fast donors get notified.
- Add a `donor-responses` topic so donors can click "I'm available" and hospitals see it live.
- Swap H2 for MySQL to show a "production-style" setup (just 3 lines change in application.properties).
- Add a simple map view (donor markers) using the city field.
- Compare this event-driven design against a polling version (hospital's page asks
  "any donors yet?" every 5 seconds) and measure server load difference - strong Chapter 4 content.

## For the viva - things you should be able to explain

- Why Kafka instead of calling the Matching Service directly? -> Loose coupling: the Request
  Service doesn't need to know the Matching Service exists, or wait for it to finish.
- What is a Kafka topic? -> A named mailbox. Producers write to it, consumers read from it.
- What is a consumer group? -> A label that lets Kafka know which consumers are "the same
  logical service" so a message isn't processed twice by accident.
- What happens if the Matching Service is down when a request comes in? -> Kafka holds the
  message safely until the service comes back up and reads it - nothing is lost.
