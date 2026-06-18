# Guía Rápida de Ejecución de Pruebas y Configuración de Entorno (SmartLogix)

Esta guía contiene los comandos necesarios para ejecutar la suite de pruebas unitarias y configurar las herramientas de desarrollo en cualquier equipo.

---

## 1. Pruebas de Frontend (React + Jest)

Las pruebas del frontend simulan la interfaz de usuario. Asegúrate de estar dentro de la carpeta `frontend`:

```bash
# Navegar a la carpeta del frontend
cd smartlogix/frontend

# Instalar dependencias (solo la primera vez)
npm install

# Ejecutar pruebas unitarias en consola
npm run test

# Ejecutar pruebas y generar reporte de cobertura
npm run test:coverage
```

* **Reporte de Cobertura Visual (HTML):** Abre en tu navegador de internet el archivo local:  
  `smartlogix/frontend/coverage/lcov-report/index.html`

---

## 2. Pruebas de Backend (Java + Spring Boot)

Cada microservicio se ejecuta de manera independiente usando el Maven Wrapper (`mvnw`). Entra al microservicio que deseas probar (por ejemplo, `inventario-service`):

```bash
# Navegar al microservicio
cd smartlogix/inventario-service

# Compilar, ejecutar tests y generar reporte de cobertura
../mvnw clean test
```

* **Reporte de Cobertura Visual (JaCoCo HTML):** Abre en tu navegador el archivo local:  
  `smartlogix/[nombre-microservicio]/target/site/jacoco/index.html`

*Para probar otro microservicio, navega a su carpeta y repite el comando:*
```bash
cd ../pedidos-service
../mvnw clean test
```

---

## 3. Comandos de Configuración de Terminal (Git Bash)

Usa estos comandos si la consola no reconoce comandos como `npm`, `node`, `java` o `mvnw` debido a variables de entorno faltantes.

### A. Configuración Permanente (Recomendado - Solo se hace una vez)
Copia y ejecuta estas líneas en tu terminal Git Bash. Configurarán las rutas de Node.js y Java 21 para todas tus sesiones futuras:

```bash
# Agregar Node.js (npm) al PATH de forma permanente
echo 'export PATH=$PATH:"/c/Program Files/nodejs"' >> ~/.bashrc

# Agregar Java 21 al PATH y crear JAVA_HOME de forma permanente
echo 'export JAVA_HOME="/c/Program Files/Eclipse Adoptium/jdk-21.0.11.10-hotspot"' >> ~/.bashrc
echo 'export PATH=$JAVA_HOME/bin:$PATH' >> ~/.bashrc

# Aplicar los cambios inmediatamente a la terminal actual
source ~/.bashrc
```

### B. Configuración Temporal (Solo aplica para la pestaña de terminal abierta actualmente)
Si no deseas cambiar la configuración del sistema de forma definitiva:

* **Para activar `npm` temporalmente en la pestaña actual:**
  ```bash
  export PATH=$PATH:"/c/Program Files/nodejs"
  ```

* **Para activar `Java 21` temporalmente en la pestaña actual:**
  ```bash
  export JAVA_HOME="/c/Program Files/Eclipse Adoptium/jdk-21.0.11.10-hotspot"
  export PATH=$JAVA_HOME/bin:$PATH
  ```
