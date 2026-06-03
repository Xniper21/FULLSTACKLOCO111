# SmartLogix Frontend - Aseguramiento de Calidad (QA)

Este módulo contiene la interfaz de usuario web desarrollada en React, Vite y Tailwind CSS.

## Aseguramiento de Calidad (QA)

Se han implementado pruebas unitarias automatizadas con **Jest** y **React Testing Library** para asegurar el correcto funcionamiento de las vistas principales del sistema.

### 1. Dependencias de Desarrollo Requeridas
Para ejecutar las pruebas en un entorno ES Modules, se requieren las siguientes dependencias de desarrollo (ya declaradas en el `package.json`):
* `jest` (Framework de testing)
* `jest-environment-jsdom` (Entorno de simulación de navegador)
* `@testing-library/react` (Utilidades de renderizado y consulta de componentes React)
* `@testing-library/jest-dom` (Matchers personalizados para el DOM)
* `@testing-library/user-event` (Simulación de eventos de usuario)
* `babel-jest`, `@babel/core`, `@babel/preset-env`, `@babel/preset-react` (Transpilación)

### 2. Comando para Ejecutar los Tests Locales
Para ejecutar toda la suite de pruebas unitarias en el Frontend, abre tu terminal en la carpeta `./frontend` y ejecuta:
```bash
npm run test
```

### 3. Reporte de Cobertura de Código (Code Coverage)
Para generar y visualizar el reporte detallado de cobertura de código, ejecuta:
```bash
npm run test:coverage
```
El reporte se generará en la carpeta `./coverage/lcov-report/index.html`. Puedes abrir este archivo HTML en tu navegador web favorito para inspeccionar la cobertura por líneas, funciones y ramas de cada archivo.
