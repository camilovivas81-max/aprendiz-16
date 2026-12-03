# Simulador 17 (Utilidades)

Proyecto Spring Boot configurado en el puerto `8081` para consumir el servicio proveedor configurado en `proveedor.url` (`http://localhost:8080` por defecto).

## Ejecucion apuntando al proveedor simulado (8090)

```powershell
mvn spring-boot:run -Dspring-boot.run.arguments=--proveedor.url=http://localhost:8090
```

## Respuestas del contrato
- `200`: respuesta exitosa del simulador.
- `400` (`SOLICITUD_INVALIDA`): validacion local fallida sin llamar al proveedor.
- `422` (`DATOS_RECHAZADOS`): el proveedor responde `400`.
- `503` (`PROVEEDOR_NO_DISPONIBLE`): timeout (> 2s), fallo de conexion o error `5xx` del proveedor.
