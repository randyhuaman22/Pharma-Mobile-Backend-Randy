# PharmaSoft Backend (`PharmaBackend`)

Servicio REST desarrollado en **Java 21 + Spring Boot 4.0.7** con autenticación JWT, autorización por permisos/roles, migraciones Flyway y base de datos **Oracle Database XE 21**.

## 1. Requisitos y versiones probadas

| Herramienta | Versión |
| --- | --- |
| Java (JDK) | 21 |
| Maven | Wrapper incluido (`./mvnw` / `mvnw.cmd`) |
| Spring Boot | 4.0.7 |
| Base de datos | Oracle Database XE 21 (`gvenzl/oracle-xe:21-slim-faststart`) |
| Migraciones | Flyway (`classpath:db/migration`) |

---

## 2. Levantar la base de datos y el servicio (Desarrollo)

1. Iniciar el contenedor Oracle desde `docker-compose.yml`:
   ```bash
   docker compose up -d
   ```
   Expone Oracle en el puerto `1522` (`FREEPDB1`).

2. Arrancar el servicio Spring Boot (usa el perfil `dev` por defecto en `application.yaml`, enlazado en `0.0.0.0:8080` para aceptar peticiones desde dispositivos físicos en la red local):
   ```bash
   ./mvnw spring-boot:run
   ```
   En Windows PowerShell:
   ```powershell
   .\mvnw.cmd spring-boot:run
   ```
   > **Red local (dispositivos reales):** Asegúrate de permitir el puerto TCP `8080` de entrada en el Firewall de Windows cuando pruebes desde teléfonos físicos.

3. Verificar que el servicio responde:
   ```bash
   curl http://localhost:8080/api/health
   ```
   Debe responder `200 OK` con el texto `Backend funcionando correctamente`.

---

## 3. Perfil de producción (`prod`) y variables de entorno

El perfil `prod` (`src/main/resources/application-prod.yaml`) no almacena credenciales en el repositorio y requiere definir las siguientes variables de entorno:

* `SERVER_PORT` (por defecto `8080`)
* `DB_URL` (cadena JDBC de Oracle)
* `DB_USERNAME`
* `DB_PASSWORD`
* `JWT_SECRET` (clave HMAC Base64 de al menos 256 bits)
* `JWT_EXPIRACION_MINUTOS` (por defecto `60`)
* `FRONTEND_ORIGINS`

---

## 4. Migraciones y usuarios iniciales (Flyway)

Las migraciones en `src/main/resources/db/migration/` se ejecutan automáticamente al iniciar:
* `V1__esquema_inicial.sql`: tablas `categorias`, `clientes`, `productos`, `ventas`, `detalle_ventas`.
* `V2__seguridad_empleados_usuarios.sql`: tablas `empleados`, `roles` (`ADMIN`, `VENDEDOR`, `ALMACENERO`), `usuarios`, `usuario_roles`.
* `V3__datos_iniciales_seguridad.sql`: categoría inicial `General` (`id = 1`) y usuarios semilla:
  * `admin` (`ADMIN`: acceso total incluyendo `CATALOGO_ESCRIBIR` y `CLIENTES_ESCRIBIR`)
  * `vendedor` (`VENDEDOR`: `CATALOGO_LEER`, `CLIENTES_LEER/ESCRIBIR`, `VENTAS_LEER/REGISTRAR` — sirve para probar rechazo `403` al intentar editar catálogo)
  * `almacen` (`ALMACENERO`: `CATALOGO_LEER/ESCRIBIR`)

---

## 5. Pruebas y empaquetado

```bash
# Pruebas unitarias de servicios y seguridad (sin requerir Oracle levantado)
./mvnw test -Dtest="ProductoServiceImplTest,ClienteServiceImplTest,VentaServiceImplTest,JwtServiceTest"

# Suite completa (incluye contextLoads contra Oracle en localhost:1522)
./mvnw test

# Empaquetado JAR ejecutable
./mvnw package -DskipTests
```
