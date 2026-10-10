# Morales Inventory System

Sistema web de gestión comercial e inventario desarrollado como evolución de una arquitectura monolítica hacia microservicios.

El proyecto nació como un backend monolítico y se ha ido descomponiendo en servicios independientes (con su propia base de datos) que se comunican de forma sincrónica (OpenFeign + Eureka) y asincrónica (RabbitMQ). Todo el tráfico proveniente del frontend entra por un único punto (API Gateway) que enruta hacia los microservicios según el contexto.

## Tecnologías

### Backend
- Java
- Spring Boot
- Spring Cloud
- Spring Cloud Gateway
- Netflix Eureka
- OpenFeign
- RabbitMQ
- Spring Security
- JWT
- Spring Data JPA
- Hibernate
- MySQL

### Frontend
- Angular
- TypeScript

## Arquitectura actual

La estructura del repositorio es:

```
CALZADOSMORALES-DAWII/
├── backend/
│   ├── gateway-service/
│   ├── eureka-server/
│   ├── auth-service/
│   ├── catalog-service/
│   ├── sales-service/
│   └── notification-service/
└── frontend/
```

### Responsabilidad de cada servicio

| Servicio | Responsabilidad |
| --- | --- |
| **gateway-service** | API Gateway: punto único de entrada del frontend (puerto 8080). Enruta el tráfico hacia los microservicios por contexto y centraliza la configuración CORS. |
| **eureka-server** | Service discovery: servidor Eureka central donde se registran el resto de servicios (puerto 8761). |
| **auth-service** | Autenticación y gestión de usuarios y roles. Emite los tokens JWT usados por el resto de servicios. |
| **catalog-service** | Catálogo de productos, tallas, categorías, colores, materiales e imágenes; control de stock por producto-talla. |
| **sales-service** | Gestión de ventas, clientes (personas naturales y jurídicas) y comprobantes; consume catálogo y auth vía OpenFeign y publica eventos de venta en RabbitMQ. |
| **notification-service** | Consume los eventos de venta desde RabbitMQ y genera las notificaciones correspondientes (sin base de datos). |

## Estado del proyecto

El proyecto continúa en desarrollo.

### Próximos pasos (candidatos)
- Resiliencia de circuitos (Resilience4j)
- Métricas y monitoreo (Spring Boot Actuator)
- Contenedores y despliegue con Docker