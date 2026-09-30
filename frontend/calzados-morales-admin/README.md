# Panel Administrativo - Calzados Morales

## Requisitos

- Node.js 24.x
- Angular CLI
- Java compatible con el backend
- MySQL
- Spring Tools Suite o IDE equivalente

## Backend

1. Crear/importar la base de datos `calzados_morales_db`.
2. Configurar `application.properties`(debe quedar asi:

spring.application.name=ProyectoCalzadosMorales

server.port=8080

spring.datasource.url=jdbc:mysql://localhost:3306/calzados_morales_db?serverTimezone=America/Lima&characterEncoding=UTF-8&allowPublicKeyRetrieval=true&useSSL=false
spring.datasource.username=${DB_USERNAME:root}

spring.datasource.password=${DB_PASSWORD:}

spring.datasource.driver-class-name=com.mysql.cj.jdbc.Driver

spring.jpa.hibernate.ddl-auto=update
spring.jpa.show-sql=true
spring.jpa.properties.hibernate.format_sql=true

cloudinary.cloud-name=${CLOUDINARY_CLOUD_NAME:}
cloudinary.api-key=${CLOUDINARY_API_KEY:}
cloudinary.api-secret=${CLOUDINARY_API_SECRET:}


spring.servlet.multipart.max-file-size=10MB
spring.servlet.multipart.max-request-size=30MB

)
3. Ejecutar Spring Boot.
4. Verificar en Postman:

http://localhost:8080/api/categorias

## Frontend

Entrar a la carpeta Angular(en mi caso lo tengo en el disco D: y solo abro el CMD y pongo 
cd D:\Front-CalzMorales\calzados-morales-admin) luego :

npm install para instalar la carpeta node_modules

Luego:

ng serve para ejecutar angular

Abrir:

http://localhost:4200  te llevara al login

credendicales: 
Usuario: admin
Clave: admin123
Usuario: cmendoza
Clave: 123456

## Importante

No eliminar:

import 'zone.js';

del archivo `src/main.ts`.

El frontend espera que Spring funcione en el puerto 8080.



## Estado actual

- Categorías: OK
- Colores: OK
- Tallas: OK
- Materiales: OK
- Productos: OK
- Imágenes: OK
- Stock por talla: OK
- Dashboard: ok
- Ventas: ok
- usuarios: ok
- clientes: ok