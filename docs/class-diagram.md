# Diagrama de clases de HotelReservas

El diagrama resume las clases principales del modelo y la separación que existe entre los servicios y el acceso a datos. No muestra todos los métodos del proyecto para que sea más fácil de leer.

```mermaid
classDiagram
    direction TB

    class Person {
        <<abstract>>
        id
        name
        documentNumber
        email
        phone
        city
        active
    }
    class Client {
        category
    }
    class Employee {
        role
        username
    }
    class Room {
        number
        type
        capacity
        pricePerNight
        available
        underMaintenance
    }
    class Reservation {
        client
        employee opcional
        room
        checkIn
        checkOut
        guests
        total
        status
    }
    class Invoice {
        reservation
        amount
        paymentMethod
        status
        paidAmount
        refundAmount
    }
    class ReportRows {
        resultados de reportes
    }

    Person <|-- Client
    Person <|-- Employee
    Reservation --> Client
    Reservation --> Employee
    Reservation --> Room
    Invoice --> Reservation

    class HotelService {
        fachada para la interfaz
    }
    class PersonService
    class RoomService
    class ReservationService
    class InvoiceService
    class ReportService
    HotelService *-- PersonService
    HotelService *-- RoomService
    HotelService *-- ReservationService
    HotelService *-- InvoiceService
    HotelService *-- ReportService
    ReportService --> ReportRows

    class Repository~T~ {
        <<interface>>
        findById
        findAll
    }
    class JdbcRepository~T~
    class ReservationRepository {
        <<interface>>
        findByClientId
    }
    class JdbcReservationRepository
    class CachingRepository~T~
    class CachingReservationRepository
    Repository <|.. JdbcRepository
    Repository <|.. CachingRepository
    Repository <|-- ReservationRepository
    JdbcRepository <|-- JdbcReservationRepository
    ReservationRepository <|.. JdbcReservationRepository
    ReservationRepository <|.. CachingReservationRepository
```

`Employee` contiene el rol y el nombre de usuario, pero no una propiedad para la contraseña. La autenticación se realiza a través de la operación correspondiente de Oracle.
