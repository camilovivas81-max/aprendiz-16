## 1. Reglas del contrato del servicio (con mis palabras)
- **Servicio 16 · Promedios ponderados (`servicio-16-ponderado.yaml`)**, puerto `8080`, paquete `co.sena.adso`. Todos los cálculos usan `BigDecimal` y los errores responden HTTP 400 con `{"codigo": "...", "mensaje": "..."}`.
- **Operación 1: `POST /api/ponderado/promedio`**
    - Recibe una lista `notas` con entre 1 y 20 elementos (`valor` entre 0 y 5, `peso` > 0).
    - La suma exacta de todos los `peso` debe ser `100`.
    - Fórmula: `promedio = suma(valor * peso) / 100`, redondeado a **2 decimales con `HALF_UP`**.
    - Códigos de error 400: `NOTA_INVALIDA` (nota fuera de 0..5), `PESOS_INVALIDOS` (peso <= 0 o suma != 100), `SOLICITUD_INVALIDA` (campos faltantes, lista vacía o > 20 elementos, tipos incorrectos).
- **Operación 2: `POST /api/ponderado/nota-necesaria`**
    - Recibe `notas` (ya obtenidas, cuya suma de pesos debe ser estrictamente menor que `100`) y `meta` (entre 0 y 5).
    - Fórmula: `notaNecesaria = (meta - suma(valor * peso) / 100) * 100 / (100 - sumaPesos)`.
    - Se redondea **siempre hacia arriba (`RoundingMode.CEILING`)** a 2 decimales (ej. `2.951` -> `2.96`). Si el resultado es menor o igual a `0`, devuelve `0`.
    - `posible` es `true` si `notaNecesaria <= 5`, de lo contrario `false`.
    - Códigos de error 400: `NOTA_INVALIDA` (alguna nota o la meta fuera de 0..5), `PESOS_INVALIDOS` (peso <= 0 o suma >= 100), `SOLICITUD_INVALIDA` (campos faltantes o tipos incorrectos).

## 2. Reglas del contrato del simulador (con mis palabras)
- **Simulador 17 · Reparto de utilidades (`simulador-17-utilidades.yaml`)**, puerto `8081`.
- No realiza el reparto proporcional por sí mismo: consume `POST /api/proporciones/reparto` del **Servicio 17 (Aprendiz 17)** usando la propiedad `proveedor.url` desde `application.properties` (nunca quemada en el código) con un **timeout máximo de 2 segundos**.
- **Reglas de `POST /api/simulador/utilidades`:**
    - Valida localmente que `utilidad` exista y que `socios` tenga entre 1 y 50 elementos con `nombre` no vacío y `aporte` presente. Si falla, responde **400 (`SOLICITUD_INVALIDA`)** sin llamar al proveedor.
    - Llama al proveedor enviando `total = utilidad` y `partes` con los aportes en el mismo orden.
    - Calcula `porcentaje = aporte * 100 / suma(aportes)` redondeado a 2 decimales con `HALF_UP` usando `BigDecimal`.
    - Si el proveedor responde **400**, el simulador responde **422 (`DATOS_RECHAZADOS`)** copiando el `mensaje` del proveedor.
    - Si el proveedor tarda más de 2 segundos, no responde o devuelve **5xx**, el simulador responde **503 (`PROVEEDOR_NO_DISPONIBLE`)**.