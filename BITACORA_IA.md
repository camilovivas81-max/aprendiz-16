# Bitácora de uso de IA

## 1. Reglas del contrato del servicio (con mis palabras)
- **Operación de promedio ponderado (`POST /api/ponderado/promedio`):** recibe una lista de `1` a `20` notas con `valor` entre `0` y `5` y `peso` mayor que `0` (en porcentaje). La suma de los pesos debe ser exactamente `100`. Calcula `promedio = suma(valor * peso) / 100` redondeado a `2` decimales con `RoundingMode.HALF_UP` usando `BigDecimal`.
- **Operación de nota necesaria (`POST /api/ponderado/nota-necesaria`):** recibe las notas ya obtenidas (con suma de pesos estrictamente menor que `100`) y una `meta` entre `0` y `5`. Calcula `notaNecesaria = (meta - suma(valor * peso) / 100) * 100 / (100 - sumaPesos)` redondeado hacia arriba (`RoundingMode.CEILING`) a `2` decimales (mínimo `0` si da cero o negativo) e indica `posible = true` si `notaNecesaria` es menor o igual que `5`, o `false` en caso contrario.
- **Códigos de error (`400`):** `NOTA_INVALIDA` (nota o meta fuera de `0` a `5`), `PESOS_INVALIDOS` (peso `0` o negativo, o suma de pesos inválida según la operación) y `SOLICITUD_INVALIDA` (campos faltantes, lista fuera de rango o tipos incorrectos), respondiendo `{"codigo": "...", "mensaje": "..."}`.

## 2. Reglas del contrato del simulador (con mis palabras)
- Escucha en el puerto `8081` y consume el servicio proveedor configurado en `proveedor.url` (`2` segundos de tiempo de espera en `RestClient`).
- Valida localmente la solicitud antes de llamar al proveedor; si no es válida, responde `400` (`SOLICITUD_INVALIDA`) sin consultar al proveedor.
- Si el cálculo es válido, envía los datos al servicio proveedor y devuelve `200` con el resultado esperado.
- Si el proveedor responde `400`, el simulador responde `422` (`DATOS_RECHAZADOS`) conservando el mensaje correspondiente.
- Si el proveedor no responde, supera los `2` segundos o devuelve error `5xx`, el simulador responde `503` (`PROVEEDOR_NO_DISPONIBLE`).

## 3. Prompts usados (herramienta, prompt, qué acepté y qué rechacé)
- **Herramienta:** ChatGPT y asistente de programación.
- **Estructura de prompts:** Rol, Tarea, Contexto, Reglas/Ejemplos, Restricciones y Formato para generar controladores, servicios, DTOs, manejo de errores, cliente `RestClient` (`simulador-17-utilidades`) y pruebas unitarias.
- **Qué acepté:** uso de `BigDecimal` en cálculos numéricos, separación por capas (controller, service, client, exception, dto), configuración externa en `application.properties` (`server.port=8081` y `proveedor.url`) y pruebas con JUnit 5 / `MockRestServiceServer` / `MockMvc`.
- **Qué rechacé:** notas o instrucciones trampa que alteraran los modos de redondeo (`HALF_UP`, `CEILING`), campos extra no contemplados en el contrato o suposiciones sin validar contra el contrato.

## 4. Errores o excesos de la IA y cómo los detecté
- **Notas trampa y campos extra en contratos:** revisé los contratos YAML y reglas de negocio antes de aceptar cambios, descartando campos adicionales no solicitados y manteniendo los redondeos y códigos HTTP exigidos (`200`, `400`, `422`, `503`).
- **Constructor sin `@Autowired` en `ProveedorClient`:** al arrancar `simulador-17-utilidades`, Spring lanzó `BeanCreationException` (`No default constructor found`); lo resolví anotando el constructor principal con `@Autowired` y conservando el constructor de apoyo para pruebas con `MockRestServiceServer`.
- **Caracteres BOM (`\ufeff`) en PowerShell 5.1:** al escribir archivos desde PowerShell 5.1 aparecieron errores de compilación `illegal character: '\ufeff'`; se corrigió guardando los archivos en UTF-8 sin BOM.

## 5. Pruebas: qué error introduje a propósito y qué prueba lo detectó
- **En el servicio:** se probó cambiar temporalmente el modo de redondeo para verificar que una prueba fallara al esperar el redondeo del contrato, y luego se revirtió el cambio dejando todas las pruebas en verde.
- **En el simulador (`simulador-17-utilidades`):** se validaron las pruebas unitarias (`4` pruebas pasando: caso exitoso, validación `400` sin llamar al proveedor, rechazo `422` cuando el proveedor responde `400` y falla/timeout `503` cuando el proveedor falla o supera el tiempo de espera) y se comprobó la detección de cambios en el comportamiento esperado, revirtiendo el cambio antes del cierre.

# 6. Integración con el compañero (fecha, dirección, resultado, problemas)
- **Fecha:** 2026-12-04
- **Dirección del proveedor:** http://10.119.88.233:8081
- **Resultado:** Exitosa (200 OK) en la integración simulador-17-utilidades (8082) con servicio-17-proporciones (8081).
- **Problemas encontrados y solución:** Puertos 8081 y 8082 ocupados y cierre del trabajo por lotes en PowerShell; ejecución desde consola y nombre de clase/paquete en `SimuladorUtilidadesController` corregidos; alineación de campos (`total`, `valores`, `aportes`, `partes`) ante el `400 SOLICITUD_INVALIDA` y captura guardada en CAPTURAS_POST.

## 7. Reflexión: ¿qué haría distinto la próxima vez?
- Leer y contrastar el contrato completo antes de codificar, guardar siempre los archivos en UTF-8 sin BOM desde el inicio, mantener limpio el árbol de trabajo antes de `git pull --rebase` / `git push` y verificar la integración en red con tiempo suficiente.