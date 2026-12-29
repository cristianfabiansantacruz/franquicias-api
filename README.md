# API de Franquicias

API reactiva para administrar franquicias, sus sucursales y los productos que ofrece cada sucursal.

- **API desplegada:** http://16.59.148.59, estara disponible hasta validar que supera los creditos gratis de AWS
- **Documentación interactiva (Swagger):** http://16.59.148.59/swagger-ui.html
- **Stack:** Java 21, Spring Boot 4 (WebFlux), R2DBC, PostgreSQL, Flyway, Docker, Terraform y AWS

## Contenido

1. [Ejecutar en local](#ejecutar-en-local)
2. [Endpoints](#endpoints)
3. [Probar la API](#probar-la-api)
4. [Pruebas unitarias](#pruebas-unitarias)
5. [Arquitectura](#arquitectura)
6. [Despliegue en AWS](#despliegue-en-aws)
7. [Decisiones y limitaciones](#decisiones-y-limitaciones)

## Ejecutar en local

### Opción A: Con Docker 

Necesita Docker Compose, y los puertos 8080 y 5432 libres.

```bash
git clone https://github.com/cristianfabiansantacruz/franquicias-api.git
cd franquicias-api
docker compose up -d --build --wait
```

Este comando construye la API, inicia PostgreSQL y crea las tablas. La primera vez puede tardar varios minutos, porque descarga las dependencias.

Compruebar que se encuentra arriba:

```bash
curl http://localhost:8080/actuator/health
```

Debe devolver `"status":"UP"`. La API queda en `http://localhost:8080` y Swagger en `http://localhost:8080/swagger-ui.html`.

```bash
docker compose logs -f api   # ver los logs
docker compose down          # detener y conservar los datos
docker compose down -v       # detener y borrar los datos
```

### Opción B: la API desde el IDE o la terminal

Necesitara ademas de docker Java 21. No hace falta instalar Maven: el proyecto incluye Maven Wrapper.

```bash
docker compose up -d --wait postgres
./mvnw spring-boot:run
```

En Windows usa `.\mvnw.cmd spring-boot:run`. Desde un IDE, ejecuta la clase `FranquiciasApiApplication`.

### Configuración

Los valores por defecto funcionan en local sin configurar nada. Para cambiarlos, definir estas variables de entorno:

| Variable | Valor por defecto | Descripción |
|---|---|---|
| `DB_HOST` | `localhost` | Servidor de PostgreSQL (solo opción B) |
| `DB_PORT` | `5432` | Puerto de PostgreSQL en tu equipo |
| `DB_NAME` | `franquicias` | Base de datos |
| `DB_USER` | `franquicias` | Usuario |
| `DB_PASSWORD` | `franquicias` | Contraseña |
| `DB_SSL_MODE` | `prefer` | Modo SSL de la conexión (solo opción B) |
| `API_PORT` | `8080` | Puerto de la API en tu equipo (solo opción A) |

Con esos mismos datos puede conectarse a la base desde DBeaver u otro cliente.

## Endpoints

| Método | Ruta | Descripción | Éxito |
|---|---|---|---|
| `POST` | `/api/franchises` | Agregar una franquicia | 201 |
| `PATCH` | `/api/franchises/{franchiseId}/name` | Cambiar el nombre de una franquicia | 200 |
| `GET` | `/api/franchises/{franchiseId}/top-stock-products` | Producto con más stock por sucursal | 200 |
| `POST` | `/api/franchises/{franchiseId}/branches` | Agregar una sucursal | 201 |
| `PATCH` | `/api/franchises/{franchiseId}/branches/{branchId}/name` | Cambiar el nombre de una sucursal | 200 |
| `POST` | `/api/franchises/{franchiseId}/branches/{branchId}/products` | Agregar un producto | 201 |
| `DELETE` | `/api/franchises/{franchiseId}/branches/{branchId}/products/{productId}` | Eliminar un producto | 204 |
| `PATCH` | `/api/franchises/{franchiseId}/branches/{branchId}/products/{productId}/stock` | Modificar el stock | 200 |
| `PATCH` | `/api/franchises/{franchiseId}/branches/{branchId}/products/{productId}/name` | Cambiar el nombre de un producto | 200 |

**Cuerpo de las peticiones**

| Operación | JSON |
|---|---|
| Agregar franquicia o sucursal, o cambiar un nombre | `{"name": "Centro"}` |
| Agregar producto | `{"name": "Café", "stock": 50}` |
| Modificar stock | `{"stock": 80}` |

**Reglas de negocio**

- El nombre es obligatorio y tiene un máximo de 100 caracteres.
- Los nombres no se repiten, sin distinguir mayúsculas: las franquicias en todo el sistema, las sucursales dentro de su franquicia y los productos dentro de su sucursal.
- El stock es un entero mayor o igual que cero.
- Si varios productos empatan con el mayor stock de una sucursal, se devuelven todos.
- Las sucursales sin productos no aparecen en la consulta de mayor stock.

**Paginación.** La consulta de mayor stock acepta `page` (desde 0) y `size` (20 por defecto, máximo 100). El total de resultados viaja en el encabezado `X-Total-Count`.

**Errores.** Usan el formato estándar Problem Details (RFC 9457): 400 para datos inválidos, 404 si el recurso no existe o no pertenece a la franquicia o sucursal indicada, 409 si el nombre ya existe y 500 para fallos inesperados.

```json
{
  "title": "Bad Request",
  "status": 400,
  "detail": "Hay campos con datos inválidos",
  "errors": { "name": "El nombre es obligatorio" }
}
```

## Probar la API

### Datos de ejemplo

La base se crea con dos franquicias, con los mismos ids en local y en AWS. Puedes consultar una de inmediato:

```bash
# Local
curl http://localhost:8080/api/franchises/10000000-0000-4000-8000-000000000001/top-stock-products

# AWS
curl http://16.59.148.59/api/franchises/10000000-0000-4000-8000-000000000001/top-stock-products
```

| Franquicia | Sucursal | Productos (stock) |
|---|---|---|
| Café Andino | Centro | Espresso (50), Capuchino (30) |
| Café Andino | Norte | Latte (40), Mocca (40) |
| Café Andino | Aeropuerto | Ninguno |
| Librería Central | Centro | Cuadernos (120), Lápices (80) |

La consulta devuelve Espresso, y Latte y Mocca por estar empatados. Los ids están en [`V3__demo_data.sql`](src/main/resources/db/demo/V3__demo_data.sql).

### Postman

Importa [`postman/franquicias-api.postman_collection.json`](postman/franquicias-api.postman_collection.json) y ejecuta las peticiones en orden: cada una guarda los ids que necesitan las siguientes. Para probar la API en AWS, cambia la variable `baseUrl` de la colección.



## Pruebas unitarias

```bash
./mvnw test
```

Cubren las reglas del dominio, los servicios, la detección de nombres repetidos y los controladores, incluidos los códigos HTTP y el formato de los errores. Además, una prueba comprueba que la aplicación arranca y aplica las migraciones sobre un PostgreSQL temporal, por lo que Docker debe estar en ejecución.

Para ejecutar solo las unitarias, sin Docker:

```bash
./mvnw test -Dtest='!FranquiciasApiApplicationTests'
```

## Arquitectura

El código sigue una arquitectura hexagonal: el negocio no depende de la base de datos ni de HTTP.

```
com.franquicias.api
├── domain                  reglas del negocio
│   ├── model
│   ├── exception
│   └── repository          interfaces de persistencia
├── application/service     interfaces de los casos de uso
│   └── impl
└── infrastructure
    ├── persistence         entidades, mappers y repositorios R2DBC
    └── web                 controladores, DTOs, mappers y manejo de errores
```

- Los controladores dependen de las interfaces de servicio, y los servicios de las interfaces de repositorio.
- Las peticiones se atienden sin bloquear hilos, desde WebFlux hasta PostgreSQL, mediante R2DBC. Flyway usa JDBC, pero solo al arrancar.
- Una franquicia tiene muchas sucursales y una sucursal tiene muchos productos. Las relaciones se garantizan con claves foráneas.

## Despliegue en AWS

```
Internet ──HTTP──> EC2 (API en Docker) ──> RDS PostgreSQL (subred privada)
                     │        │
                     │        └── logs ──> CloudWatch
                     └── imagen <── ECR
```

Terraform crea toda la infraestructura, definida en [`infra/`](infra/). La base solo acepta conexiones de la API, el servidor no abre SSH y la contraseña se genera y se guarda cifrada en Parameter Store.


**Requisitos:** Docker, Terraform 1.11 o superior, y AWS CLI con un perfil llamado `franquicias` con permisos para crear los recursos. La región por defecto es `us-east-2`; se puede cambiar ambos valores en [`infra/variables.tf`](infra/variables.tf).

1. Crea la infraestructura:

   ```bash
   cd infra
   terraform init
   terraform apply
   ```

2. Publica la imagen, sin salir de `infra`:

   ```bash
   REPO=$(terraform output -raw ecr_repository_url)
   aws ecr get-login-password --profile franquicias --region us-east-2 \
     | docker login --username AWS --password-stdin "${REPO%%/*}"
   docker build --platform linux/amd64 -t "$REPO:latest" ..
   docker push "$REPO:latest"
   ```

   El servidor busca la imagen de forma periódica y la inicia cuando la encuentra. El primer arranque puede tardar unos minutos.

3. Obtén la URL pública:

   ```bash
   terraform output api_url
   ```

**Publicar una nueva versión:** repite el paso 2 y reinicia el servicio:

```bash
aws ssm send-command --profile franquicias --region us-east-2 \
  --instance-ids "$(terraform output -raw instance_id)" \
  --document-name AWS-RunShellScript \
  --parameters commands="systemctl restart franquicias-api"
```

**Eliminar todo, incluidos los datos:** `terraform destroy`.

## Decisiones y limitaciones

- **PostgreSQL:** el modelo es relacional, y la consulta de mayor stock se resuelve en la base con `RANK()`, sin cargar todos los productos en memoria.
- **Nombres únicos en la base:** índices únicos evitan duplicados incluso con peticiones simultáneas, algo que una consulta previa no garantiza.
- **Datos de ejemplo:** facilitan la evaluación. En un sistema real se omiten definiendo `SPRING_FLYWAY_LOCATIONS=classpath:db/migration` antes del primer arranque.
- **Ids de franquicia y sucursal en la ruta:** expresan la jerarquía y permiten validar que cada recurso pertenece al indicado.
- **Un solo servidor:** reduce el costo de la prueba. Publicar una versión interrumpe el servicio unos dos minutos; en producción usaría varias instancias detrás de un balanceador.
- **HTTP y sin autenticación:** el enunciado no los pide y la API solo maneja datos de prueba. En producción serían indispensables.
- **Estado de Terraform local:** suficiente para una persona; en equipo lo guardaría en S3.
