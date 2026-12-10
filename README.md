# ms-moderacion

Microservicio de **moderación** del sistema de foros Tertulia: banear y desbanear temas o comentarios que incumplen las normas.

Generado desde el arquetipo Maven `archetype-ms-tertulia`.

- Puerto: **8083**
- Stack: Spring Boot 4, JPA, Security (valida JWT de `ms-usuarios`), Oracle Cloud
- Acceso: solo rol **ADMIN**

Comparte el schema Oracle `FORO_APP` (tablas `TEMA` y `COMENTARIO`, campo `ESTADO`: `ACTIVO` / `BANEADO`).

## Endpoints

| Método | Ruta | Acceso | Descripción |
|--------|------|--------|-------------|
| GET | `/health` | Público | Health check |
| GET | `/moderacion/temas?estado=` | ADMIN | Listar temas (`ACTIVO`, `BANEADO` o todos) |
| PUT | `/moderacion/temas/{id}/banear` | ADMIN | Marcar tema como `BANEADO` |
| PUT | `/moderacion/temas/{id}/desbanear` | ADMIN | Restaurar tema a `ACTIVO` |
| GET | `/moderacion/comentarios?estado=` | ADMIN | Listar comentarios |
| PUT | `/moderacion/comentarios/{id}/banear` | ADMIN | Banear comentario |
| PUT | `/moderacion/comentarios/{id}/desbanear` | ADMIN | Desbanear comentario |

## Configuración

1. Wallet Oracle en una ruta sin espacios (p. ej. symlink `~/oracle_wallets/foro`).
2. Propiedades locales:
   ```bash
   cp src/main/resources/application.properties.example src/main/resources/application.properties
   ```
3. `jwt.secret` idéntico al de `ms-usuarios` y `ms-foro`.

En Docker/AWS: env `DB_*` / `JWT_*` y wallet desde S3. Playbook: [tertulia-ng](https://github.com/TriniCorvalan/tertulia-ng#despliegue-aws-academy-ec2--playbook).

## Docker

```bash
cp .env.example .env
docker compose up --build
```

## Ejecutar

1. Obtener JWT de admin en `ms-usuarios` (`POST /auth/login`).
2. Arrancar este servicio:
   ```bash
   ./mvnw spring-boot:run
   ```
3. Llamar con header `Authorization: Bearer <token>`.

## Tests y cobertura (JaCoCo)

Meta de examen: **100% líneas y branches** (gate en `verify`).

```bash
export JAVA_HOME="$(/usr/libexec/java_home -v 25)"   # macOS
./mvnw -B clean verify
open target/site/jacoco/index.html
```

### Exclusiones JaCoCo / Sonar

| Clase | Motivo |
|-------|--------|
| `Application` | Bootstrap Spring Boot |
| `OracleWalletBootstrap` | Carga wallet / S3 en arranque |
| `OracleJdbcUrl` | Construcción JDBC con TNS_ADMIN |

### SonarCloud

Workflow `.github/workflows/sonarqube.yml` (OIDC).  
Proyecto: `TriniCorvalan_ms-moderacion`.  
`publish-ecr` depende del quality gate (`needs: sonarqube`).

## Estructura de capas

| Capa | Paquete |
|------|---------|
| Controlador | `controller` |
| Servicio | `service` |
| Repositorio | `repository` |
| Modelo | `model` |
| Seguridad | `security` |
