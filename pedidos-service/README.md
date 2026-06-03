# Pedidos Service - Aseguramiento de Calidad (QA)

Este microservicio gestiona el ciclo de vida de los pedidos y se integra con RabbitMQ para notificar eventos de envíos.

## Aseguramiento de Calidad (QA)

Se han implementado pruebas unitarias para la capa de negocio (`@Service`) para validar la lógica de creación, actualización y eliminación de pedidos de forma aislada, mockeando la interacción con base de datos y la cola de mensajería.

### 1. Dependencias de Desarrollo Requeridas
Las pruebas hacen uso de las siguientes librerías incluidas en `spring-boot-starter-test` (definidas en el `pom.xml`):
* `JUnit 5 (Jupiter)` (Framework de ejecución de pruebas)
* `Mockito` (Framework de simulación y mocks)
* `JaCoCo Maven Plugin` (Herramienta de medición de cobertura)

### 2. Comando para Ejecutar los Tests Locales
Para compilar y ejecutar la suite de pruebas unitarias locales, abre tu terminal en la carpeta `./pedidos-service` y ejecuta:
```bash
mvn clean test
```
*(O utilizando el wrapper del directorio superior si no tienes Maven instalado globalmente: `..\mvnw.cmd clean test`)*

### 3. Reporte de Cobertura de Código (Code Coverage)
El reporte HTML interactivo de cobertura se autogenera tras ejecutar las pruebas de Maven. La ruta local para visualizarlo en tu navegador es:
```
target/site/jacoco/index.html
```
