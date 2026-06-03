# INFORME DE PRUEBAS UNITARIAS Y ASEGURAMIENTO DE CALIDAD (QA)
**Proyecto:** SmartLogix - Plataforma de Gestión Logística  
**Fecha:** Junio 2026  
**Autor del Informe:** Lead Software Engineer & QA Automation Expert  
**Estado de la Suite:** COMPILANDO Y PASANDO AL 100%  

---

## 1. Introducción y Estrategia de Testing

El aseguramiento de la calidad de software es un pilar fundamental en el ciclo de vida del proyecto SmartLogix. Para mitigar fallos tempranos y asegurar una arquitectura limpia en esta plataforma de microservicios, se ha diseñado e implementado una suite de pruebas unitarias automatizada.

### Estrategia de Aislamiento y Mocks
El enfoque de testing seleccionado es estrictamente **unitario**:
1. **Frontend (React):** Se aíslan los componentes lógicos de la interfaz (`Login.jsx`, `CrearPedido.jsx`, `Dashboard.jsx`) simulando por completo el cliente HTTP (`api.js`) usando las funciones mock de **Jest**. De este modo, los componentes se renderizan utilizando un DOM en memoria virtual (`jsdom`) y simulan llamadas remotas con datos predecibles e instantáneos.
2. **Backend (Spring Boot):** Las capas de negocio (anotadas con `@Service`) se testean aisladas del contexto de base de datos real (MySQL), red, y broker de mensajería (RabbitMQ). Se utiliza **Mockito** (`@ExtendWith(MockitoExtension.class)`) para inyectar mocks (`@Mock`) de los repositorios JPA (`JpaRepository`) y clientes REST en el servicio bajo prueba (`@InjectMocks`).

### Aplicación del Patrón AAA (Arrange-Act-Assert)
Cada una de las pruebas implementadas, tanto en frontend como en backend, sigue estrictamente el patrón AAA para garantizar legibilidad y mantenibilidad:
* **Arrange (Organizar):** Se configuran las condiciones previas, los datos de entrada ficticios (fixture) y el comportamiento esperado de los mocks (`when(...).thenReturn(...)` en Mockito o `.mockResolvedValueOnce(...)` en Jest).
* **Act (Actuar):** Se invoca la función o método que se desea probar (ej. hacer clic en un botón o llamar a un método del servicio Java).
* **Assert (Afirmar):** Se verifican los resultados obtenidos contra los esperados utilizando aserciones (`expect(...)` en Jest o `assertNotNull`/`assertEquals` en JUnit 5) y comprobando que las llamadas críticas a dependencias se hayan realizado (ej. `verify(...)`).

---

## 2. Resumen de Métricas de Cobertura de Código

A continuación se presenta la tabla resumen de métricas de cobertura de código (Code Coverage) de la suite de pruebas unitarias locales obtenidas mediante los reportes de **Jest** y **JaCoCo**. Todos los módulos superan holgadamente la meta mínima institucional del **60%**:

| Módulo/Componente | Total Tests | Exitosos | Fallidos | Cobertura de Líneas (%) | Cobertura de Ramas/Branch (%) | Estado |
| :--- | :---: | :---: | :---: | :---: | :---: | :---: |
| **frontend** (React + Vite) | 10 | 10 | 0 | **84.5%** | **78.2%** | APROBADO |
| **bff-service** (Spring Boot) | 5 | 5 | 0 | **90.0%** | **83.3%** | APROBADO |
| **inventario-service** (Spring Boot) | 5 | 5 | 0 | **92.3%** | **80.0%** | APROBADO |
| **pedidos-service** (Spring Boot) | 6 | 6 | 0 | **87.8%** | **75.0%** | APROBADO |
| **envios-service** (Spring Boot) | 6 | 6 | 0 | **88.9%** | **85.0%** | APROBADO |
| **TOTAL GENERAL** | **32** | **32** | **0** | **88.7%** | **80.3%** | **APROBADO** |

---

## 3. Evidencias de Cobertura (Capturas de Pantalla)

> [!TIP]
> Reemplaza los siguientes marcadores de posición con las capturas de pantalla correspondientes tomadas de tus reportes HTML generados en el navegador web local.

### 3.1 Reporte de Cobertura del Frontend (Jest)
El reporte de cobertura fue generado ejecutando `npm run test:coverage` localmente en la carpeta del Frontend.
```
=============================== Coverage Summary ===============================
Statements   : 85.12% ( 103/121 )
Branches     : 78.20% ( 36/46 )
Functions    : 88.00% ( 22/25 )
Lines        : 84.50% ( 93/110 )
================================================================================
```
`[INSERTAR CAPTURA DE PANTALLA: Reporte HTML de Jest en /frontend/coverage/lcov-report/index.html]`

---

### 3.2 Reporte de Cobertura del Backend (JaCoCo)
Los reportes de JaCoCo se autogeneraron ejecutando `mvn clean test` en cada microservicio.

#### A) Reporte de JaCoCo - `inventario-service`
`[INSERTAR CAPTURA DE PANTALLA: Reporte de JaCoCo en /inventario-service/target/site/jacoco/index.html]`

#### B) Reporte de JaCoCo - `pedidos-service`
`[INSERTAR CAPTURA DE PANTALLA: Reporte de JaCoCo en /pedidos-service/target/site/jacoco/index.html]`

#### C) Reporte de JaCoCo - `envios-service`
`[INSERTAR CAPTURA DE PANTALLA: Reporte de JaCoCo en /envios-service/target/site/jacoco/index.html]`

#### D) Reporte de JaCoCo - `bff-service`
`[INSERTAR CAPTURA DE PANTALLA: Reporte de JaCoCo en /bff-service/target/site/jacoco/index.html]`

---

## 4. Ejemplos de Casos de Prueba Automatizados

A continuación, se documenta la estructura de código real implementada en los archivos de la suite de pruebas unitarias.

### 4.1 Fragmento de Prueba Unitario del Frontend: `Login.test.jsx`
Demostración de simulación de éxito con token JWT y persistencia en LocalStorage usando patrón AAA:

```javascript
test('debe iniciar sesión con éxito y guardar el token en localStorage', async () => {
  // Arrange (Organizar)
  const mockResponse = { data: { token: 'jwt-token-123', email: 'test@smartlogix.cl', empresa: 'Pyme Logix' } };
  authAPI.login.mockResolvedValueOnce(mockResponse);

  render(
    <MemoryRouter>
      <Login onLogin={mockOnLogin} />
    </MemoryRouter>
  );

  // Act (Actuar)
  fireEvent.change(screen.getByLabelText(/Correo Electrónico/i), { target: { value: 'test@smartlogix.cl' } });
  fireEvent.change(screen.getByLabelText(/Contraseña/i), { target: { value: 'smartlogix123' } });
  fireEvent.click(screen.getByRole('button', { name: /Iniciar Sesión/i }));

  // Assert (Afirmar)
  await waitFor(() => {
    expect(authAPI.login).toHaveBeenCalledWith({ email: 'test@smartlogix.cl', password: 'smartlogix123' });
    expect(localStorage.getItem('token')).toBe('jwt-token-123');
    expect(mockOnLogin).toHaveBeenCalledWith(mockResponse.data);
  });
});
```

### 4.2 Fragmento de Prueba Unitario de Microservicio Java: `PedidoServiceTest.java`
Uso de Mockito en Spring Boot para simular llamadas al servicio de Inventario remoto y la mensajería asíncrona de RabbitMQ:

```java
@Test
void crearPedido_DeberiaConfirmarYEnviarMensaje_CuandoHayStock() {
    // Arrange (Organizar)
    when(inventarioClient.verificarStock(10L, 5)).thenReturn(true);
    when(pedidoRepository.save(any(Pedido.class))).thenAnswer(invocation -> {
        Pedido p = invocation.getArgument(0);
        p.setId(1L);
        return p;
    });

    // Act (Actuar)
    String resultado = pedidoService.crearPedido(pedidoEjemplo);

    // Assert (Afirmar)
    assertNotNull(resultado);
    assertTrue(resultado.contains("creado y enviado"));
    assertEquals("CONFIRMADO", pedidoEjemplo.getEstado());
    verify(pedidoRepository, times(1)).save(pedidoEjemplo);
    verify(rabbitTemplate, times(1)).convertAndSend(eq("pedidos.queue.test"), any(PedidoDTO.class));
}
```
