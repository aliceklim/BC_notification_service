# Notification service

Saves notifications such as "Bob liked your post" and shows them to the person they are for.

* Other services send events to the Kafka topic `notifications` (see `NotificationEvent`).
* Each event is saved once in PostgreSQL and deleted after 90 days.
* Users can only see their own notifications. They log in through the gateway and Keycloak.

| Address | What it does |
|---|---|
| `GET /api/v1/notifications?page=0` | Your notifications, newest first |
| `GET /api/v1/notifications/unread-count` | How many you have not seen |
| `PUT /api/v1/notifications/read?lastSeenId=9` | Marks everything up to number 9 as seen |

## Start it

PostgreSQL, Kafka and Keycloak must be running. The service uses port 8083.

```shell
./gradlew bootJar
java -jar build/libs/service.jar
```
