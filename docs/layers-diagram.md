# Diagrama de capas de HotelReservas

Este diagrama muestra el recorrido general de una solicitud. `HotelService` se conserva como una entrada común para los controladores, pero delega el trabajo en servicios separados por función.

```mermaid
flowchart TD
    UI[JavaFX: pantallas y controladores] --> HS[HotelService]
    HS --> PS[PersonService]
    HS --> RS[RoomService]
    HS --> RVS[ReservationService]
    HS --> IS[InvoiceService]
    HS --> RPS[ReportService]

    PS --> REPO[Repositorios JDBC]
    RS --> REPO
    RVS --> REPO
    IS --> REPO
    PS --> PI[PersonProcedures]
    RS --> RI[RoomProcedures y ReservationProcedures]
    RVS --> RI
    IS --> RI
    RPS --> RPI[ReportProcedures]

    PI --> OP[OraclePersonProcedures]
    RI --> OR[OracleRoomProcedures y OracleReservationProcedures]
    RPI --> ORP[OracleReportProcedures]
    REPO --> DB[(Oracle Database)]
    OP --> DB
    OR --> DB
    ORP --> DB
    DB --> PL[Paquetes PL/SQL, funciones y triggers]
    PL --> TAB[Tablas del sistema]
```

- Los controladores JavaFX reciben las acciones del usuario y muestran los resultados.
- `HotelService` organiza el acceso a los servicios de personas, habitaciones, reservas, comprobantes y reportes.
- Las interfaces de persistencia separan los servicios de las clases concretas que llaman a Oracle.
- Los repositorios se usan principalmente para consultar y mapear registros. Las operaciones de negocio que modifican datos se envían a los paquetes PL/SQL.
- `OracleCaller` contiene funciones comunes que usan las clases `Oracle...Procedures`, incluido el manejo de errores de JDBC.
