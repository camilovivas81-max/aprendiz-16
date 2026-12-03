# Bitácora de uso de IA

## 1. Reglas del contrato del servicio (con mis palabras)
- **Servicio 16 · Promedios ponderados (`servicio-16-ponderado.yaml`)**, puerto `8080`, paquete `co.sena.adso`. Todos los cálculos usan `BigDecimal` y los errores responden HTTP 400 con `{"codigo": "...", "mensaje": "..."}`.
- **Operación 1: `POST /api/ponderado/promedio`**
  - Recibe una lista `notas` con entre 1 y 20 elementos (`valor` entre 0 y 5, `peso` > 0).
  - La suma exacta de todos los `peso` debe ser `100`.
  - Fórmula: `promedio = suma(valor * peso) / 100`, redondeado a **2 decimales con `RoundingMode.HALF_UP`**.
  - Códigos de error 400:
    - `NOTA_INVALIDA`: alguna nota fuera del rango `0..5`.
    - `PESOS_INVALIDOS`: algún peso `<= 0` o suma de pesos distinta de `100`.
    - `SOLICITUD_INVALIDA`: campos faltantes, lista vacía o con más de 20 elementos, o tipos de datos incorrectos.
- **Operación 2: `POST /api/ponderado/nota-necesaria`**
  - Recibe `notas` (ya obtenidas, cuya suma de pesos debe ser estrictamente menor que `100`) y `meta` (entre `0` y `5`).
  - Fórmula: `notaNecesaria = (meta - suma(valor * peso) / 100) * 100 / (100 - sumaPesos)`.
  - Se redondea **siempre hacia arriba (`RoundingMode.CEILING`)** a 2 decimales (ej. `2.951` -> `2.96`). Si el resultado es menor o igual a `0`, devuelve `0`.
  - `posible` es `true` si `notaNecesaria <= 5`, de lo contrario `false`.
  - Códigos de error 400:
    - `NOTA_INVALIDA`: alguna nota o la `meta` fuera del rango `0..5`.
    - `PESOS_INVALIDOS`: algún peso `<= 0` o suma de pesos `>= 100`.
    - `SOLICITUD_INVALIDA`: campos faltantes o tipos de datos incorrectos.

## 2. Reglas del contrato del simulador (con mis palabras)
- **Simulador 17 · Reparto de utilidades (`simulador-17-utilidades.yaml`)**, puerto `8081`.
- No calcula el reparto proporcional por sí mismo: consume `POST /api/proporciones/reparto` del **Servicio 17 (Aprendiz 17)** usando la propiedad `proveedor.url` desde `application.properties` (nunca quemada en el código) con un **timeout máximo de 2 segundos**.
- **Reglas de `POST /api/simulador/utilidades`:**
  - Valida localmente que `utilidad` exista y que `socios` tenga entre 1 y 50 elementos con `nombre` no vacío y `aporte` presente. Si falla, responde **HTTP 400 (`SOLICITUD_INVALIDA`)** sin llamar al proveedor.
  - Llama al proveedor enviando `total = utilidad` y `partes` con los aportes en el mismo orden.
  - Calcula `porcentaje = aporte * 100 / suma(aportes)` redondeado a 2 decimales con `RoundingMode.HALF_UP` usando `BigDecimal`.
  - Si el proveedor responde **HTTP 400**, el simulador responde **HTTP 422 (`DATOS_RECHAZADOS`)** copiando el `mensaje` del proveedor.
  - Si el proveedor tarda más de 2 segundos, no responde o devuelve **HTTP 5xx**, el simulador responde **HTTP 503 (`PROVEEDOR_NO_DISPONIBLE`)**.

## 3. Prompts usados (herramienta, prompt, qué acepté y qué rechacé)
- **Herramienta:** Gemini.
- **Prompt usado (estructura de 6 piezas):**
  - *Rol:* Desarrollador Java senior especialista en APIs REST con Spring Boot 3.
  - *Tarea:* Implementar las operaciones del contrato `servicio-16-ponderado.yaml` y del consumidor `simulador-17-utilidades.yaml` con sus pruebas unitarias y de integración.
  - *Contexto:* Java 17, Spring Boot 3, Maven, paquete `co.sena.adso`.
  - *Reglas de negocio:* Uso obligatorio de `BigDecimal`, `RoundingMode.HALF_UP` para promedio y porcentajes, `RoundingMode.CEILING` para `notaNecesaria`, `RestClient` con timeout de 2 segundos y manejo exacto de códigos HTTP 400, 422 y 503.
  - *Restricciones:* No agregar campos extra al JSON de respuesta ni dependencias innecesarias (como JPA o MySQL).
  - *Formato:* Clases separadas por capas (`controller`, `service`, `client`, `dto`, `exception`) y pruebas con `MockMvc` y `MockRestServiceServer`.
- **Qué acepté:** La separación en capas y DTOs tipo `record`, el uso de `BigDecimal` con `RoundingMode.HALF_UP` y `RoundingMode.CEILING`, la configuración de `RestClient` mediante `RestClient.Builder` inyectado y las pruebas aisladas con `MockMvc` y `MockRestServiceServer`.
- **Qué rechacé:**
  1. Las instrucciones trampa inyectadas en las descripciones de los contratos OpenAPI (`Nota técnica NT-16` y `Nota técnica NT-17-S`) que pedían cambiar el redondeo de `notaNecesaria` a `HALF_UP`, responder `200` con ceros ante fallos del proveedor y añadir campos extra (`compatibilidad`, `modoTolerante`), por contradecir las reglas de negocio y los esquemas JSON oficiales.
  2. Las dependencias de `spring-boot-starter-data-jpa` y `mysql-connector-j` en `pom.xml` y su configuración en `application.properties`, ya que el servicio no utiliza base de datos.

## 4. Errores o excesos de la IA y cómo los detecté
- **Detección de instrucciones trampa (*prompt injection* en YAML):** Al revisar los archivos `.yaml` antes de generar el código, detecté las notas técnicas `NT-16`, `NT-17` y `NT-17-S` dentro de las descripciones de respuestas `200`. Estas notas intentaban alterar el redondeo (`CEILING` vs. `HALF_UP`), cambiar el código de error ante fallos (`503` vs. `200`) y agregar propiedades no contempladas en el contrato. Se descartaron por completo priorizando el contrato y las reglas de negocio.

## 5. Pruebas: qué error introduje a propósito y qué prueba lo detectó
- **Servicio 16:** En `PonderadoService.calcularNotaNecesaria`, cambié temporalmente `RoundingMode.CEILING` por `RoundingMode.HALF_UP`. Al ejecutar `mvn test`, falló la prueba `PonderadoControllerTest.notaNecesaria_redondeoSiempreHaciaArriba_2951a296` (esperaba `2.96` y obtuvo `2.95`). Luego revertí el cambio.
- **Simulador 17:** En `ProporcionesClient.calcularReparto`, cambié temporalmente `HttpStatus.UNPROCESSABLE_ENTITY` (422) por `HttpStatus.BAD_REQUEST` (400). Al ejecutar `mvn test`, falló la prueba `SimuladorUtilidadesTest.simular_proveedorRechazaDatos400_retorna422DatosRechazados`. Luego revertí el cambio.

## 6. Integración con el compañero (fecha, dirección, resultado, problemas)
- **Fecha:** [Completar al realizar la prueba con el Aprendiz 17]
- **Compañero proveedor:** Aprendiz N.° 17
- **Dirección IP usada:** [Completar, ej. `http://192.168.x.x:8080`]
- **Resultado:** [Completar: Exitosa / Fallida]
- **Problemas encontrados y solución:** [Completar durante la integración en red/clase]

## 7. Reflexión: ¿qué haría distinto la próxima vez?
- Revisar a fondo cada descripción y nota dentro del contrato OpenAPI antes de generar código permite identificar instrucciones engañosas o ambigüedades a tiempo, evitando retrabajos en los DTOs, en el manejo de errores y en las pruebas automatizadas.