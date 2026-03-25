# javaWithSap

API base en **Java + Spring Boot** para consumir servicios SAP mediante **SOAP** y exponer un flujo simple para un dev junior.

## ¿Qué incluye?
- Endpoint REST para enviar un request SOAP a SAP.
- Mapeo simple de objetos Java ↔ XML usando `jackson-dataformat-xml`.
- DTO de ejemplo para request/response (`CustomerUpsertRequest`, `CustomerUpsertResponse`).
- Manejo de errores de validación y de parsing.

## Estructura
- `SapSoapController`: endpoints REST (`/api/sap/soap/send` y `/api/sap/soap/sample-request`).
- `SapSoapClientService`: construye envelope SOAP, hace POST y mapea la respuesta XML.
- `XmlConfig`: configuración central de `XmlMapper`.

## Ejecutar
```bash
mvn spring-boot:run
```

## Endpoint principal
`POST /api/sap/soap/send`

### Body (JSON)
```json
{
  "endpoint": "https://sap.example.com",
  "odataServicePath": "/sap/opu/odata/sap/Z_CUSTOMER_SRV",
  "soapAction": "urn:UpsertCustomer",
  "payload": {
    "customerId": "C-100",
    "name": "Juan Pérez",
    "email": "juan.perez@email.com"
  }
}
```

### Respuesta
Regresa:
- URL invocada
- SOAP request generado
- SOAP response crudo
- response mapeado a `CustomerUpsertResponse`

## Nota para adaptar a tu SAP real
1. Ajusta los DTO XML (`src/main/java/com/example/javasap/dto/xml`) con el esquema real de SAP.
2. Ajusta namespaces y estructura del envelope si el servicio lo requiere.
3. Si hay autenticación (Basic, OAuth, certificados), configúrala en `HttpClientConfig`.
