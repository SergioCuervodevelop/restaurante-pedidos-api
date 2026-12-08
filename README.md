# Restaurante · API de pedidos

API REST para manejar el día a día de un restaurante: carta, mesas, pedidos y cuentas.

Nació de mi experiencia trabajando como mesero y cajero: el flujo de la API es el mismo que se vive en el salón. El mesero abre la mesa, toma el pedido, lo envía a cocina, lo sirve y al final cobra la cuenta, con propina y, si los clientes lo piden, dividida entre varias personas.

## Tecnologías

- Java 17 y Spring Boot 4
- Spring Web MVC, Spring Data JPA y Bean Validation
- PostgreSQL 17 y Flyway para las migraciones
- JUnit 5, Mockito, MockMvc y H2 para las pruebas
- Docker y Docker Compose

## Cómo ejecutarlo

### Con Docker (recomendado)

```bash
docker compose up --build
```

Esto levanta PostgreSQL y la API. Flyway crea las tablas y carga una carta de ejemplo y 5 mesas.

- API: `http://localhost:8080/api`
- PostgreSQL: `localhost:5433`

Las credenciales tienen valores por defecto para desarrollo. Para cambiarlas, copia `.env.example` como `.env` y edítalo (el `.env` no se sube al repositorio).

### Sin Docker

Necesitas una base de datos PostgreSQL vacía. Configúrala con variables de entorno y ejecuta:

```bash
DB_URL=jdbc:postgresql://localhost:5432/restaurante DB_USERNAME=... DB_PASSWORD=... ./mvnw spring-boot:run
```

### Pruebas

```bash
./mvnw test
```

No necesitan PostgreSQL: usan H2 en memoria con las mismas migraciones de Flyway.

## Reglas del negocio

**Mesas**
- Una mesa se ocupa al abrir un pedido y se libera cuando el pedido se paga o se cancela.
- No se pueden abrir dos pedidos en la misma mesa.

**Pedidos**
- Estados: `OPEN` → `IN_KITCHEN` → `SERVED` → `PAID`. Un pedido `OPEN` también puede pasar a `CANCELLED`.
- Solo se agregan productos mientras el pedido está abierto, y solo productos disponibles.
- Si se pide dos veces el mismo producto con las mismas notas, se suma la cantidad en lugar de crear otra línea.
- No se envía a cocina un pedido vacío.
- Solo se cobra un pedido que ya fue servido.
- Cada línea guarda el nombre y el precio del momento en que se pidió: si después cambia la carta, la cuenta no se altera.

**Cuenta**
- Propina entre 0% y 30% (por defecto se sugiere 10%).
- La cuenta se puede dividir entre varias personas. Los centavos que sobran se reparten entre los primeros, así la suma siempre da el total exacto (por ejemplo, 100,00 entre 3 → 33,34 + 33,33 + 33,33).

**Carta**
- No puede haber dos productos con el mismo nombre.
- Un producto se puede marcar como no disponible (por ejemplo, cuando se agota) sin borrarlo.

## Endpoints

### Carta

| Método | Ruta | Descripción |
|---|---|---|
| GET | `/api/menu-items?onlyAvailable=true` | Lista la carta |
| GET | `/api/menu-items/{id}` | Consulta un producto |
| POST | `/api/menu-items` | Crea un producto |
| PUT | `/api/menu-items/{id}` | Modifica un producto |
| PATCH | `/api/menu-items/{id}/availability` | Marca disponible / agotado |

### Mesas

| Método | Ruta | Descripción |
|---|---|---|
| GET | `/api/tables` | Lista las mesas y su estado |
| POST | `/api/tables` | Crea una mesa |
| GET | `/api/tables/{number}/active-order` | Pedido sin pagar de la mesa (404 si está libre) |

### Pedidos

| Método | Ruta | Descripción |
|---|---|---|
| POST | `/api/orders` | Abre un pedido en una mesa |
| GET | `/api/orders/{id}` | Consulta un pedido |
| GET | `/api/orders?status=IN_KITCHEN` | Lista pedidos por estado (pantalla de cocina) |
| POST | `/api/orders/{id}/items` | Agrega un producto |
| PATCH | `/api/orders/{id}/send-to-kitchen` | Envía a cocina |
| PATCH | `/api/orders/{id}/serve` | Marca como servido |
| PATCH | `/api/orders/{id}/cancel` | Cancela un pedido abierto |
| GET | `/api/orders/{id}/bill?tipPercentage=10&splitBetween=3` | Muestra la cuenta antes de pagar |
| POST | `/api/orders/{id}/pay` | Cobra el pedido |

### Ejemplo de un pedido completo

```bash
# 1. Abrir la mesa 2
curl -X POST localhost:8080/api/orders -H "Content-Type: application/json" -d '{"tableNumber": 2}'

# 2. Agregar 2 bandejas paisas y 2 limonadas (ids de la carta de ejemplo)
curl -X POST localhost:8080/api/orders/1/items -H "Content-Type: application/json" -d '{"menuItemId": 3, "quantity": 2}'
curl -X POST localhost:8080/api/orders/1/items -H "Content-Type: application/json" -d '{"menuItemId": 8, "quantity": 2, "notes": "sin hielo"}'

# 3. Cocina y servicio
curl -X PATCH localhost:8080/api/orders/1/send-to-kitchen
curl -X PATCH localhost:8080/api/orders/1/serve

# 4. Ver la cuenta dividida entre 2 y cobrar con 10% de propina
curl "localhost:8080/api/orders/1/bill?tipPercentage=10&splitBetween=2"
curl -X POST localhost:8080/api/orders/1/pay -H "Content-Type: application/json" -d '{"tipPercentage": 10}'
```

### Errores

Los errores siguen el formato estándar `ProblemDetail` (RFC 9457):

```json
{
  "status": 409,
  "title": "Regla de negocio",
  "detail": "Solo se puede pagar un pedido que ya fue servido (estado actual: IN_KITCHEN)",
  "instance": "/api/orders/1/pay"
}
```

| Código | Cuándo |
|---|---|
| 400 | Datos inválidos en la petición |
| 404 | El pedido, la mesa o el producto no existen |
| 409 | Se rompe una regla del negocio o una restricción de la base de datos |

## Arquitectura

Arquitectura hexagonal (puertos y adaptadores):

```text
src/main/java/com/sergiocuervo/restaurant
├── domain                  Reglas del negocio, sin dependencias de frameworks
│   ├── model               Order, OrderItem, Bill, RestaurantTable, MenuItem
│   ├── exception           BusinessRuleException, NotFoundException
│   └── port                Interfaces de repositorio (puertos de salida)
├── application
│   ├── port/in             Casos de uso (puertos de entrada)
│   └── service             Implementación de los casos de uso
└── infrastructure
    ├── persistence         Entidades JPA, repositorios Spring Data y adaptadores
    ├── web                 Controladores REST, DTOs y manejo de errores
    └── config              Conexión de dependencias, transacciones y CORS
```

Las reglas viven en el dominio (`Order`, `Bill`), no en los servicios ni en los controladores. Por eso se pueden probar con pruebas unitarias simples, sin Spring ni base de datos.

### Decisiones de diseño

- **Capa de aplicación sin Spring.** Los servicios son clases Java normales. Spring las crea en `BeanConfiguration`.
- **Transacciones con un decorador.** `TransactionalOrderUseCase` envuelve el servicio de pedidos y le agrega `@Transactional`. Así, pagar un pedido y liberar la mesa ocurren en una sola transacción (atomicidad), sin meter Spring en la capa de aplicación.
- **Precio congelado en el pedido.** `OrderItem` copia nombre y precio del producto.
- **Dinero con `BigDecimal`.** Nunca `double`, para evitar errores de redondeo.
- **Esquema versionado con Flyway.** Hibernate solo valida (`ddl-auto=validate`): la base de datos se define con SQL explícito, con llaves foráneas y restricciones `CHECK`.

### Patrones utilizados

- **Puertos y adaptadores (hexagonal):** el dominio define interfaces y la infraestructura las implementa.
- **Repository:** acceso a datos detrás de una interfaz.
- **Decorator:** transacciones sin modificar el servicio.
- **DTO:** las peticiones y respuestas de la API están separadas del modelo de dominio.
- **Factory method:** `Order.openFor(...)`, `MenuItem.create(...)`, `Bill.of(...)`.

## Pruebas

| Tipo | Clase | Qué cubre |
|---|---|---|
| Dominio | `OrderTest`, `BillTest` | Ciclo de vida del pedido, propina y división de la cuenta |
| Aplicación | `OrderServiceTest` | Casos de uso con repositorios simulados (Mockito) |
| Integración | `OrderFlowIntegrationTest` | Peticiones HTTP reales contra la API completa con H2 y Flyway |

## Git

Se sigue git flow:

- `main`: versiones publicadas, cada una con su etiqueta (`v1.0.0`, `v1.1.0`, ...).
- `develop`: integración del trabajo en curso.
- `feature/...`: una rama por funcionalidad, que se integra a `develop`.

## Frontend

La interfaz web está en [restaurante-pedidos-web](https://github.com/SergioCuervodevelop/restaurante-pedidos-web).

## Autor

Sergio Cuervo · [GitHub](https://github.com/SergioCuervodevelop)
