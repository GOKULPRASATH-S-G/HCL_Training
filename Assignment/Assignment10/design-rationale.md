##  Class Diagrams

### Task 1 – SRP Refactoring Sketch

```text
+--------------------+      uses      +--------------------+
|   StudentService   |--------------->|  StudentValidator  |
+--------------------+                +--------------------+
       |          |
       | uses     | uses
       v          v
+-------------------+    +---------------------+
| StudentRepository |    | StudentEmailService |
+-------------------+    +---------------------+
```

### Task 2, 3 & 4 – Strategy, Constructor Injection, Factory & Adapter Sketch

```text
+----------------------------+      injects      +------------------------+
| StudentNotificationService |------------------>| <<interface>>          |
+----------------------------+                   | NotificationStrategy   |
                                                 +------------------------+
                                                   ^          ^          ^
       +-------------------------------------------+          |          |
       |                                                      |          |
+---------------------------+   +-----------------------------+   +----------------------+
| EmailNotificationStrategy |   | ConsoleNotificationStrategy |   | SmsNotificationAdapter|
+---------------------------+   +-----------------------------+   +----------------------+
                                                                             | wraps
                                                                             v
                                                                   +------------------+
                                                                   | LegacySmsGateway |
                                                                   +------------------+
```

```mermaid
classDiagram
  class StudentService {
    -StudentValidator studentValidator
    -StudentRepository studentRepository
    -StudentEmailService studentEmailService
    +registerStudent(Student)
  }
  StudentService --> StudentValidator
  StudentService --> StudentRepository
  StudentService --> StudentEmailService

  class NotificationStrategy {
    <<interface>>
    +sendNotification(String, String) String
  }
  class EmailNotificationStrategy
  class ConsoleNotificationStrategy
  class SmsNotificationAdapter {
    -LegacySmsGateway legacySmsGateway
  }
  NotificationStrategy <|.. EmailNotificationStrategy
  NotificationStrategy <|.. ConsoleNotificationStrategy
  NotificationStrategy <|.. SmsNotificationAdapter
  SmsNotificationAdapter --> LegacySmsGateway
  StudentNotificationService --> NotificationStrategy
```
