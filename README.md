# Vital Salud — Servicio de Autorizaciones

Prueba técnica DS-BE-20261222-kx4m.

## Tecnologías

- Java 21.
- Spring Boot.
- Maven.
- Spring Data JPA.
- H2.
- JUnit 5.
- Mockito.

## Requisitos

- JDK 21.
- Windows o sistema compatible con Maven Wrapper.

## Ejecución

Desde la raíz del proyecto:

```cmd
mvnw.cmd spring-boot:run
```

La aplicación se ejecuta en:

```text
http://localhost:8080
```

## Pruebas automatizadas

Ejecutar:

```cmd
mvnw.cmd clean test
```

Última ejecución registrada:

- Pruebas ejecutadas: 6.
- Fallos: 0.
- Errores: 0.
- Resultado: BUILD SUCCESS.

## Base de datos

Motor: H2 en memoria.

Consola:

```text
http://localhost:8080/h2-console
```

Configuración utilizada:

```text
JDBC URL: jdbc:h2:mem:vitalsalud
User Name: sa
Password: (vacío)
```

## Endpoints requeridos

### Crear autorización

```http
POST /v1/autorizaciones
Idempotency-Key: KEY-001
Content-Type: application/json
```

Cuerpo:

```json
{
  "idAfiliado": "AF-01",
  "codigoServicio": "CONS-ESP",
  "fechaServicio": "2026-12-23",
  "diagnostico": "A123"
}
```

### Consultar autorización

```http
GET /v1/autorizaciones/{id}
```

### Consultar historial

```http
GET /v1/afiliados/{idAfiliado}/autorizaciones?pagina=0&tamano=10
```

Verificar los nombres definitivos de los parámetros según la implementación.

## Seguridad

Los perfiles de prueba son CLINICA y ASESOR. Los tokens deben configurarse fuera del repositorio y no deben registrarse en logs.

## Integración

La Central de Prestadores se simula dentro del proyecto. El servicio debe manejar respuestas 201, 422 y 503, además de timeout y un único reintento.

## Medición de rendimiento

Endpoint evaluado:

```text
GET /v1/afiliados/{idAfiliado}/autorizaciones
```

Filas utilizadas: [completar]

Tiempo promedio: [completar]

Tiempo p95: [completar]

Resultado frente al objetivo de 300 ms: [cumple / no cumple]

Comando, herramienta y procedimiento utilizado: [completar]

## Documentación adicional

- `DECISIONES.md`
- `INCIDENTE.md`
- `RIESGOS.md`
- `GUIA-EXTENSION.md`