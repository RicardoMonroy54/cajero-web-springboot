# Cajero Web - Spring Boot

Sistema de cajero automático desarrollado con **Spring Boot, JPA y base de datos H2**.  
La aplicación permite simular operaciones básicas de un cajero automático desde un navegador web.

---

# Objetivo del proyecto

Desarrollar un servicio web tipo **Spring Boot** conectado a una base de datos utilizando **JDBC / Hibernate**, permitiendo gestionar clientes y operaciones de un cajero automático.

---

# Tecnologías utilizadas

- Java 17
- Spring Boot
- Spring Data JPA
- Hibernate
- Base de datos H2
- Maven
- HTML
- CSS
- JavaScript

---

# Funcionalidades del sistema

El sistema permite:

- Inicio de sesión por documento y clave
- Consulta de saldo
- Retiro de dinero
- Transferencia entre clientes
- Inventario de billetes del cajero
- Bloqueo después de 3 intentos fallidos
- Cierre automático de sesión por inactividad

---

# Usuarios de prueba

| Documento | Nombre | Saldo | Clave |
|----------|------|------|------|
| 1001 | Ruddy | 120000 | 1234 |
| 1002 | Ricardo | 50000 | 1111 |
| 1003 | Alejandro | 10000 | 2222 |

---

# Ejecución del proyecto

Ejecutar la aplicación desde la terminal o desde IntelliJ:

```
mvn spring-boot:run
```

Luego abrir en el navegador:

```
http://localhost:8080
```

---

# Consola de base de datos H2

Para visualizar la base de datos:

```
http://localhost:8080/h2-console
```

Configuración:

```
JDBC URL: jdbc:h2:mem:cajero-db
User: sa
Password:
```

---

# Arquitectura del proyecto

El proyecto sigue una arquitectura **MVC con Spring Boot**.

```
src
 └ main
    ├ java
    │  └ com.ricardo.cajero
    │     ├ controller
    │     ├ model
    │     ├ repository
    │     └ service
    └ resources
       ├ static
       ├ templates
       └ application.properties
```

---

# Autor

Proyecto desarrollado por:

**Ricardo Monroy**

Tecnólogo en Desarrollo de Software
