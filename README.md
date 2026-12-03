# Sistema de gestión de biblioteca

Proyecto final de Servicios Web: una API REST para administrar autores,
categorías, libros y préstamos, acompañada de un cliente web.

## Estructura del proyecto

- [`backend/`](backend/): API con Java 21, Spring Boot, PostgreSQL y autenticación JWT.
- [`frontend/`](frontend/): cliente con React, TypeScript y Vite.

## Desarrollo del cliente web

Desde la raíz del repositorio:

```sh
cd frontend
npm install
npm run dev
```

La API se ejecuta por defecto en el puerto `9090` y sus rutas utilizan el
prefijo `/api/v1`. Su configuración está en
[`application.properties`](backend/src/main/resources/application.properties).
