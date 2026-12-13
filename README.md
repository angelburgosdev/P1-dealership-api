# Dealership API

Autor: Ángel Burgos Sobas · 2º DAW · DWES · Proyecto 1

## Tema

API para gestionar el stock de una red de concesionarios. El recurso principal es el **concesionario** (`Dealership`) y el secundario es el **coche** (`Car`). Cada coche pertenece a un concesionario y guarda su id en `dealershipId`. Un concesionario puede tener muchos coches.

- `Dealership`: `name` (único), `city`, `foundedYear`, `type` (enum `NEW`, `USED`, `MULTIBRAND`), `active`.
- `Car`: `brand`, `model`, `fuelType` (enum `GASOLINE`, `DIESEL`, `HYBRID`, `ELECTRIC`), `year`, `price`, `km`, `status` (enum `AVAILABLE`, `RESERVED`, `SOLD`), `dealershipId`.

## Cómo arrancarla

```
./mvnw spring-boot:run        (en PowerShell: .\mvnw.cmd spring-boot:run)
```

La API queda en http://localhost:8080. Los datos de ejemplo se cargan al arrancar: 5 concesionarios (el 5 no tiene coches) y 10 coches.

La colección Bruno está en la carpeta `bruno/`. Las peticiones están numeradas y hay que ejecutarlas en orden con la aplicación recién arrancada: cada una comprueba el código de estado que indica su nombre.

## Endpoints

| Método | Ruta | Qué hace | Respuestas |
|---|---|---|---|
| GET | /api/v1/dealerships | Lista todos los concesionarios | 200 (sin concesionarios: `[]`) |
| GET | /api/v1/dealerships/{id} | Un concesionario | 200 · 404 |
| POST | /api/v1/dealerships | Crea un concesionario | 201 + Location · 409 si el nombre ya existe · 400 sin nombre o sin tipo |
| PUT | /api/v1/dealerships/{id} | Reemplaza todos los datos de un concesionario | 200 · 404 · 409 si el nombre es de otro concesionario · 400 |
| DELETE | /api/v1/dealerships/{id} | Borra un concesionario | 204 · 404 · 409 si tiene coches |
| GET | /api/v1/dealerships/{id}/cars | Los coches de un concesionario | 200 · 404 si el concesionario no existe |
| GET | /api/v1/cars?fuelType=DIESEL&dealershipId=1 | Lista los coches. Los dos filtros son opcionales; sin ellos salen todos | 200 · 400 si el `fuelType` no existe |
| GET | /api/v1/cars/{id} | Un coche | 200 · 404 |
| POST | /api/v1/cars | Crea un coche en un concesionario (`dealershipId` va en el cuerpo) | 201 + Location · 404 si el concesionario no existe · 400 |
| DELETE | /api/v1/cars/{id} | Borra un coche | 204 · 404 |
| PATCH | /api/v1/cars/{id} | Cambia solo el estado: `{ "status": "SOLD" }` | 200 · 404 · 400 sin estado |
| PUT | /api/v1/cars/{id} | Reemplaza los datos de un coche (mantiene su estado) | 200 · 404 (coche o concesionario) · 400 |
| GET | /api/v1/dealerships/{id}/stats | Resumen: nº de coches, disponibles, coches por combustible y precio medio | 200 · 404 |

## Reglas de negocio

- 409 al crear o modificar un concesionario con un nombre que ya tiene otro (sin distinguir mayúsculas).
- 409 al borrar un concesionario que todavía tiene coches.
- 404 al crear o modificar un coche con un `dealershipId` que no existe.
- 400 al crear o modificar un coche si:
  - el precio no es mayor que 0,
  - los kilómetros son negativos,
  - el año no está entre 1990 y el año actual,
  - faltan la marca, el modelo, el combustible o el `dealershipId`.
- Todo coche nuevo empieza en estado `AVAILABLE`.

## Ampliaciones hechas

- PATCH que cambia solo el estado de un coche (`PATCH /api/v1/cars/{id}`).
- Endpoint de resumen calculado con Streams (`GET /api/v1/dealerships/{id}/stats`).
- PUT del recurso secundario (`PUT /api/v1/cars/{id}`), con sus 404 y 400.
- Dos filtros opcionales combinados (`GET /api/v1/cars?fuelType=...&dealershipId=...`), que funcionan por separado y juntos.

## Decisiones

- **Tema:** me dedico a la compraventa de coches, así que conozco bien los datos que importan de un coche de stock: precio, kilómetros, año, combustible y si está disponible, reservado o vendido.
- **Nombre único:** el nombre del concesionario no se puede repetir porque es como lo identifica un cliente. La comparación no distingue mayúsculas, para que "automad stock" cuente como repetido.
- **Año mínimo 1990:** es una regla de stock razonable. El año máximo es el actual porque un coche no puede ser de un año futuro.
- **El `status` no va en `CarRequest`:** al crear, el coche siempre está disponible, y el estado solo se cambia con el PATCH. Así el PUT no puede marcar un coche como vendido por error.
- **`CarResponse` incluye `dealershipName`:** el cliente ve a qué concesionario pertenece el coche sin hacer otra petición. El nombre lo busca el servicio y se lo pasa al mapper, porque el mapper no usa repositorios.
- **Excepción base `DomainException`:** todas las excepciones del dominio heredan de ella, y cada una lleva `@ResponseStatus` con su código.
- **`server.error.include-message: always`** en `application.yml`: hace que el cuerpo de error de Spring Boot muestre nuestro mensaje en español.
- **El 400 de `?fuelType=PETROL`:** lo devuelve Spring automáticamente, porque no puede convertir el texto al enum.
