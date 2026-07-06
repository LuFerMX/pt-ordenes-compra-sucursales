# Instrucciones

Dado el siguiente diagrama Entidad Relación Correspondiente al modelado de Órdenes de Compra en 
las sucursales.

````mermaid
---
title: Diagrama Sucursales, Ordenes, Compras
---
erDiagram
    Sucursales {
        int sucursal_id PK
        String nombre
    }
    Ordenes {
        int orden_id PK
        int sucursal_id FK
        date fecha
        decimal total
    }
    Productos {
        int producto_id PK
        int orden_id FK
        string codigo
        string descripcion
        decimal precio
    }
    Sucursales ||--o{ Ordenes : places
    Ordenes ||--o{ Productos : contains
````

Realizar las siguientes actividades:

1. Crea un proyecto Spring Boot haciendo usos de las siguientes librerías: 
H2 Database, Spring WEB, Spring Data JPA
2. Mapear Modelo Entidad Relación a Clases de Negocio Java (ORM) haciendo uso de anotaciones JPA, 
realizar mapeo de Clases de Negocio a Base de Datos.
3. Crea un servicio POST que guarde una Orden De Compra de la sucursal CDMX 
con los siguientes productos: 18156 – Esmeriladora angular - $625 y 
17193 – Pala redonda- $100.50
4. Crear servicio GET que Obtenga la Orden de Compra guardada en el punto 3
5. Crear servicio PUT que actualice el Precio del Producto 17193 por $99.99
6. Proteger el consumo de servicios RESTful con JWT
7. Por medio de un aspecto implementa un log que mida el tiempo de la ejecución de cada servicio.

Adicional no obligatorio

1. Consumir servicios con AngularJS o ReactJS
