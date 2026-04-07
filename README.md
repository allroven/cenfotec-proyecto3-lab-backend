# Biblioteca Digital — Backend

API REST construida con **Spring Boot 3.4.1** y **Java 21** para la gestión de una biblioteca digital. Permite administrar libros, usuarios y préstamos con autenticación HTTP Basic y control de roles.

---

## Requisitos previos

| Herramienta | Versión mínima |
|-------------|----------------|
| Java (JDK)  | 21             |
| Maven       | 3.9+           |
| PostgreSQL  | 14+            |

---

## Configuración de la base de datos

Crear la base de datos y el usuario en PostgreSQL antes de arrancar:

```sql
CREATE USER biblioteca_user WITH PASSWORD 'biblioteca_pass';
CREATE DATABASE bibliotecadb OWNER biblioteca_user;
GRANT ALL PRIVILEGES ON DATABASE bibliotecadb TO biblioteca_user;
```

La aplicación usa **Hibernate con `ddl-auto=update`**, por lo que las tablas se crean automáticamente al primer arranque.

### Parámetros de conexión (`application.properties`)

```
Host:      localhost
Puerto:    5432
Base de datos: bibliotecadb
Usuario:   biblioteca_user
Contraseña: biblioteca_pass
```

---

## Cómo arrancar

### Opción 1 — Maven Wrapper (recomendado)

```bash
# Desde la raíz del proyecto
./mvnw spring-boot:run
```

### Opción 2 — Maven instalado globalmente

```bash
mvn spring-boot:run
```

### Opción 3 — Generar JAR y ejecutar

```bash
./mvnw clean package -DskipTests
java -jar target/biblioteca-0.0.1-SNAPSHOT.jar
```

El servidor arranca en:

```
http://localhost:8081/api/v1
```

---

## Datos iniciales (DataInitializer)

Al arrancar por primera vez, la aplicación inserta automáticamente un usuario administrador y 10 libros de ejemplo. Los datos **no se duplican** en reinicios posteriores.

### Usuario administrador por defecto

| Campo      | Valor                   |
|------------|-------------------------|
| Nombre     | Administrador           |
| Cédula     | `0000000000`            |
| Contraseña | `admin123`              |
| Email      | admin@biblioteca.com    |
| Rol        | `ADMIN`                 |

> **Nota:** Este usuario tiene acceso completo a todos los endpoints incluyendo creación, edición y gestión de préstamos.

### Libros de ejemplo

Se insertan 10 libros verificando por ISBN para evitar duplicados:

| # | Título                        | Autor                      | ISBN          | Categoría  | Disponibles |
|---|-------------------------------|----------------------------|---------------|------------|-------------|
| 1 | El origen de las especies     | Charles Darwin             | 9788437604947 | CIENCIA    | 4 |
| 2 | Una breve historia del tiempo | Stephen Hawking            | 9788423687001 | CIENCIA    | 3 |
| 3 | El cosmos                     | Carl Sagan                 | 9788467227638 | CIENCIA    | 5 |
| 4 | Cien años de soledad          | Gabriel García Márquez     | 9788439720778 | LITERATURA | 6 |
| 5 | Don Quijote de la Mancha      | Miguel de Cervantes        | 9788437604060 | LITERATURA | 2 |
| 6 | El principito                 | Antoine de Saint-Exupéry  | 9788426132897 | LITERATURA | 8 |
| 7 | Sapiens: De animales a dioses | Yuval Noah Harari          | 9788499422916 | HISTORIA   | 5 |
| 8 | El arte de la guerra          | Sun Tzu                    | 9788447350847 | HISTORIA   | 4 |
| 9 | Clean Code                    | Robert C. Martin           | 9780132350884 | TECNOLOGIA | 3 |
| 10 | The Pragmatic Programmer     | David Thomas y Andrew Hunt | 9780135957059 | TECNOLOGIA | 3 |

---

## Endpoints principales

La base de todas las rutas es `/api/v1`.

### Autenticación

| Método | Ruta                  | Acceso | Descripción             |
|--------|-----------------------|--------|-------------------------|
| POST   | `/auth/registro`      | Público | Registrar nuevo usuario |

La autenticación utiliza **HTTP Basic Auth**. Enviar cédula y contraseña en cada request protegido.

### Libros

| Método | Ruta            | Acceso     | Descripción                  |
|--------|-----------------|------------|------------------------------|
| GET    | `/libros`       | Autenticado | Listar todos los libros      |
| GET    | `/libros/{id}`  | Autenticado | Ver detalle de un libro      |
| POST   | `/libros`       | ADMIN       | Crear un libro               |
| PUT    | `/libros/{id}`  | ADMIN       | Actualizar un libro          |
| PATCH  | `/libros/{id}`  | ADMIN       | Actualizar parcialmente      |

### Préstamos

| Método | Ruta                              | Acceso     | Descripción                   |
|--------|-----------------------------------|------------|-------------------------------|
| GET    | `/prestamos`                      | Autenticado | Listar todos los préstamos    |
| GET    | `/prestamos/usuario/{cedula}`     | Autenticado | Préstamos de un usuario       |
| POST   | `/prestamos`                      | ADMIN       | Registrar un préstamo         |
| PATCH  | `/prestamos/{id}/devolver`        | Autenticado | Devolver un libro             |

---

## Roles

| Rol     | Permisos                                                       |
|---------|----------------------------------------------------------------|
| `ADMIN` | Acceso completo: crear libros, gestionar préstamos             |
| `USER`  | Consultar libros, ver sus préstamos, devolver libros           |

---

## Stack tecnológico

- **Spring Boot 3.4.1**
- **Spring Security 6** — HTTP Basic Auth con roles
- **Spring Data JPA** + **Hibernate**
- **PostgreSQL 14+**
- **Lombok**
- **Java 21**
