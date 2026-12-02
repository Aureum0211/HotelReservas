# Diagrama de jerarquías de HotelReservas

El diagrama muestra algunas relaciones de herencia e implementación presentes en el código.

```mermaid
classDiagram
    class Person {
        <<abstract>>
    }
    class Client
    class Employee
    Person <|-- Client
    Person <|-- Employee

    class Repository~T~ {
        <<interface>>
    }
    class JdbcRepository~T~
    class CachingRepository~T~
    Repository <|.. JdbcRepository
    Repository <|.. CachingRepository

    class ReservationRepository {
        <<interface>>
    }
    class JdbcReservationRepository
    class CachingReservationRepository
    Repository <|-- ReservationRepository
    JdbcRepository <|-- JdbcReservationRepository
    ReservationRepository <|.. JdbcReservationRepository
    ReservationRepository <|.. CachingReservationRepository

    class HotelException {
        <<abstract>>
    }
    class BusinessRuleException
    class DataAccessException
    class InvalidDataException
    class ResourceNotFoundException
    HotelException <|-- BusinessRuleException
    HotelException <|-- DataAccessException
    HotelException <|-- InvalidDataException
    HotelException <|-- ResourceNotFoundException
```
