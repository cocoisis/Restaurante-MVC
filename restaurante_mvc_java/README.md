# Restaurante MVC Java + PostgreSQL

Proyecto funcional con arquitectura MVC:

- **Modelo:** clases de datos en `model`.
- **DAO:** acceso a PostgreSQL en `dao`.
- **Controlador:** lógica intermedia en `controller`.
- **Vista:** interfaz gráfica Swing en `view`.

## Requisitos

- Java JDK 17 o superior
- Maven
- PostgreSQL

## Configurar base de datos

1. Crea la base:

```sql
CREATE DATABASE restaurante;
```

2. Ejecuta el script:

```bash
psql -U postgres -d restaurante -f db/restaurante.sql
```

3. Edita tus credenciales en:

```txt
src/main/resources/db.properties
```

Por defecto:

```properties
db.url=jdbc:postgresql://localhost:5432/restaurante
db.user=postgres
db.password=postgres
```

## Ejecutar

```bash
mvn clean package
java -jar target/restaurante-mvc-java-1.0.0.jar
```

También puedes abrir la carpeta en IntelliJ, NetBeans o Eclipse como proyecto Maven.

## Funciones incluidas

- CRUD Meseros
- CRUD Mesas
- CRUD Clientes
- CRUD Productos
- Crear pedidos con detalle
- Ver pedidos y total automático
- Actualizar estado de pedido
- Asignar meseros a mesas
