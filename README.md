# HotelReservas

HotelReservas es una aplicación de escritorio para apoyar algunas tareas de un hotel. Permite gestionar huéspedes, trabajadores, habitaciones, reservas, comprobantes y reportes. Se desarrolló como proyecto académico con Java, JavaFX y Oracle Database.

## Funciones principales

- Inicio de sesión de trabajadores y acceso de huéspedes.
- Registro de clientes, trabajadores y habitaciones.
- Consulta de habitaciones disponibles y creación o cancelación de reservas.
- Registro de llegadas, salidas, comprobantes y abonos.
- Control del mantenimiento de habitaciones.
- Consulta de reportes y exportación a CSV.

## Tecnologías

- Java 17 y JavaFX para la aplicación de escritorio.
- JDBC para la conexión con Oracle Database.
- PL/SQL para las operaciones y reglas principales del sistema.
- Maven para administrar dependencias y ejecutar la aplicación.
- JUnit 5 para algunas pruebas de las clases Java.

## Organización del código

El código se divide en paquetes para separar sus responsabilidades:

- `ui`: ventanas JavaFX y sus controladores.
- `service`: `HotelService` sirve como entrada para los controladores y coordina servicios más pequeños, como `PersonService`, `RoomService`, `ReservationService`, `InvoiceService` y `ReportService`.
- `persistence`: conexión JDBC, consultas, mapeo de resultados y llamadas a Oracle.
- `model`: clases de personas, habitaciones, reservas, comprobantes e informes.
- `validation` y `exceptions`: validaciones y errores utilizados por la aplicación.
- `oracle`: script de instalación del esquema de la base de datos.

En general, una solicitud pasa de la interfaz a `HotelService`, luego al servicio correspondiente y a la capa de persistencia. Las consultas se hacen mediante repositorios JDBC. Las operaciones del negocio que cambian información y varias validaciones se ejecutan en Oracle usando paquetes PL/SQL.

## Requisitos

- JDK 17 o superior.
- Apache Maven.
- Una instancia de Oracle Database accesible desde el equipo.
- El esquema de HotelReservas instalado en esa instancia.

## Preparar la base de datos

1. Crear un usuario/esquema para el proyecto en Oracle.
2. Abrir [`oracle/HotelReservas_Esquema_Simplificado.sql`](./oracle/HotelReservas_Esquema_Simplificado.sql) desde SQL Developer y ejecutarlo conectado con ese esquema.
3. Confirmar que la ejecución del script finalice correctamente antes de iniciar la aplicación.

El script crea las tablas y objetos PL/SQL necesarios. Debe ejecutarse una vez para instalar el esquema; no se ejecuta automáticamente desde Java.

## Configurar y ejecutar

1. Copiar [`db.properties.example`](./db.properties.example) en la carpeta principal del proyecto y llamar a la copia `db.properties`.
2. Editar `db.properties` con la dirección de Oracle, el nombre del servicio, el usuario y la contraseña del esquema. El archivo debe quedar al mismo nivel que `pom.xml`.
3. En NetBeans, abrir el proyecto como proyecto Maven, esperar a que cargue sus dependencias y elegir **Run** para iniciar la aplicación.

También se puede iniciar con Maven desde la carpeta del proyecto:

```bash
mvn javafx:run
```

No se debe subir `db.properties` al repositorio porque contiene credenciales. La plantilla de configuración no contiene una contraseña real.

## Pruebas

Hay pruebas JUnit en `src/test/java`. En NetBeans se pueden ejecutar desde la opción **Test** del proyecto. Si el IDE marca como desconocidas las clases de JUnit, primero hay que recargar las dependencias del proyecto Maven. Las pruebas Java no reemplazan la comprobación de conexión con Oracle ni la revisión manual de las pantallas.

## Documentación

- [Descripción del diseño](./docs/analisis.md)
- [Diagrama de clases](./docs/class-diagram.md)
- [Diagrama de capas](./docs/layers-diagram.md)
- [Diagrama de jerarquías](./docs/hierarchy-diagram.md)
- [Documento del proyecto](./docs/HotelReservas_Documentacion_Parte_I_estudiante.docx)
