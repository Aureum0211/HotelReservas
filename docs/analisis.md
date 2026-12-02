# Diseño del sistema HotelReservas

## Propósito

HotelReservas es una aplicación de escritorio para organizar algunas operaciones de un hotel. Permite trabajar con huéspedes, trabajadores, habitaciones, reservas, comprobantes y reportes. JavaFX muestra las pantallas y Oracle Database conserva la información.

## Clases principales

- `Person` es la clase abstracta con los datos que comparten clientes y trabajadores.
- `Client` hereda de `Person` y guarda la categoría del huésped.
- `Employee` hereda de `Person` y guarda el rol y el nombre de usuario. La contraseña no forma parte del objeto Java.
- `Room` representa una habitación, con su tipo, capacidad, tarifa y estado.
- `Reservation` relaciona un cliente, una habitación, las fechas de estadía y el trabajador que la registró cuando aplica.
- `Invoice` representa el comprobante de una reserva y sus datos de pago.
- `ReportRows` contiene resultados que se muestran en los reportes.

## Organización del programa

1. **Interfaz (`ui`):** las pantallas FXML y sus controladores reciben acciones y muestran información.
2. **Servicios (`service`):** `HotelService` ofrece una entrada común a la interfaz y delega tareas en `PersonService`, `RoomService`, `ReservationService`, `InvoiceService` y `ReportService`.
3. **Persistencia (`persistence`):** los repositorios realizan consultas y las clases `Oracle...Procedures` llaman las operaciones disponibles en PL/SQL.
4. **Base de datos (`oracle`):** las tablas guardan los registros. Los paquetes, funciones y triggers realizan varias validaciones, cálculos y cambios de datos.

Las clases de servicios no se conectan directamente a las pantallas ni contienen las consultas SQL. `HotelPersistence` prepara la conexión, los repositorios y las implementaciones para Oracle al iniciar el programa.

## Base de datos

El esquema incluye las tablas de clientes, trabajadores, habitaciones, reservas, comprobantes y auditoría de reservas. El archivo [`HotelReservas_Esquema_Simplificado.sql`](../oracle/HotelReservas_Esquema_Simplificado.sql) instala las tablas y los objetos PL/SQL del proyecto.

Las clases `OraclePersonProcedures`, `OracleRoomProcedures`, `OracleReservationProcedures` y `OracleReportProcedures` implementan interfaces pequeñas para las llamadas desde Java. `OracleCaller` contiene código compartido para ejecutar llamadas JDBC y traducir errores de Oracle a excepciones del proyecto.

## Configuración

La conexión se configura en un archivo local llamado `db.properties`, ubicado junto a `pom.xml`. El repositorio incluye [`db.properties.example`](../db.properties.example) como plantilla. Allí se indica la dirección JDBC, el usuario del esquema y la contraseña. No se debe compartir el archivo real si contiene credenciales.

## Alcance y limitaciones

- Es una aplicación JavaFX de escritorio; no incluye una versión web ni una API.
- Los equipos que la ejecuten deben poder conectarse a una instancia Oracle común.
- Los pagos se registran en el sistema, pero no se procesan mediante un banco o una pasarela de pago.
- La autenticación y el almacenamiento de credenciales dependen del esquema actual de Oracle; esta versión académica requiere mejoras antes de un uso productivo.

Para ver el flujo entre componentes, consulta el [diagrama de capas](./layers-diagram.md). Para ver las entidades y servicios principales, consulta el [diagrama de clases](./class-diagram.md).
