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

2. Arrancar el servicio Spring Boot (usa el perfil `dev` por defecto en `application.yaml`):
   ```bash
   ./mvnw spring-boot:run
   ```
   En Windows PowerShell:
   ```powershell
   .\mvnw.cmd spring-boot:run
   ```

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

## 4. Datos iniciales (Flyway)

Las migraciones en `src/main/resources/db/migration/` (`V1`, `V2`, `V3`) crean el esquema, roles (`ADMIN`, `VENDEDOR`, `ALMACENERO`), permisos granulares y datos iniciales de prueba.

---

## 5. Pruebas

```bash
./mvnw test
```
*(Nota: `PharmaBackendApplicationTests.contextLoads` requiere la instancia de Oracle disponible en el puerto configurado en `application-dev.yaml`; las pruebas unitarias de servicios se ejecutan de forma aislada con Mockito).*
