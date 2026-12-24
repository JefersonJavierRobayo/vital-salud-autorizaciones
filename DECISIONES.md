# Registro de decisiones — DS-BE-20261222-kx4m

Inicio: [HH:MM] · Fin de la Parte 1: [HH:MM] · Fin: [HH:MM]

## Supuestos

| # | Supuesto | Por qué lo asumí | Qué cambiaría si es falso |
|---|---|---|---|
| 1 | La Central de Prestadores se simula dentro del proyecto. | El enunciado no requiere conectarse a un proveedor real. | Se reemplazaría el cliente simulado por un cliente HTTP configurado. |
| 2 | H2 es suficiente para la demostración. | Se permite utilizar una base embebida. | Se migraría a Oracle o a la base definida para producción. |
| 3 | Los tokens de prueba se leen de configuración. | El enunciado solicita tokens fijos por perfil. | Se integraría un proveedor de autenticación real si el alcance cambiara. |
| 4 | Las reglas de cobertura se evalúan con la fecha del servicio. | Así lo establece el glosario. | Se ajustaría únicamente si producto modifica formalmente la regla. |

## Decisiones

### D-01 Stack tecnológico
- **Tema:** stack.
- **Contexto:** construir un servicio backend mantenible.
- **Alternativas consideradas:** Java con Spring Boot o una aplicación Java sin framework.
- **Decisión:** Java 21 y Spring Boot.
- **Por qué:** Spring Boot facilita la construcción de API REST, integración con JPA y pruebas automatizadas.
- **Consecuencias y trade-offs:** facilita la organización del proyecto, aunque incorpora dependencias y configuración.
- **Dónde se ve:** `pom.xml` y clases principales.

### D-02 Persistencia
- **Tema:** datos.
- **Contexto:** almacenar afiliados, servicios y autorizaciones.
- **Alternativas consideradas:** base de datos externa o H2.
- **Decisión:** H2 para la demostración.
- **Por qué:** el enunciado permite una base embebida.
- **Consecuencias y trade-offs:** simplifica la ejecución local, pero no reproduce completamente las condiciones de producción.
- **Dónde se ve:** configuración de base de datos y repositorios.

### D-03 Separación por capas
- **Tema:** arquitectura.
- **Contexto:** facilitar el mantenimiento de reglas que cambian frecuentemente.
- **Alternativas consideradas:** lógica en controladores o separación entre controlador, servicio y repositorio.
- **Decisión:** separar responsabilidades.
- **Por qué:** permite modificar reglas sin mezclar lógica HTTP y persistencia.
- **Consecuencias y trade-offs:** requiere más clases, pero mejora la mantenibilidad.
- **Dónde se ve:** paquetes `controller`, `service` y `repository`.

### D-04 Integración con la Central
- **Tema:** patrón.
- **Contexto:** la Central puede responder 201, 422, 503 o tardar más de dos segundos.
- **Alternativas consideradas:** una única llamada o timeout con un reintento.
- **Decisión:** aplicar el comportamiento de timeout y reintento definido en el enunciado.
- **Por qué:** permite manejar indisponibilidad temporal sin esperar indefinidamente.
- **Consecuencias y trade-offs:** puede dejar autorizaciones PENDIENTES que requieren seguimiento.
- **Dónde se ve:** `CentralPrestadoresClient` y `AutorizacionService`.

### D-05 Idempotencia
- **Tema:** diseño.
- **Contexto:** evitar crear varias autorizaciones ante solicitudes repetidas.
- **Alternativas consideradas:** no controlar repetición o identificar solicitudes mediante `Idempotency-Key`.
- **Decisión:** utilizar `Idempotency-Key`.
- **Por qué:** el contrato exige que las solicitudes con la misma clave devuelvan la misma autorización.
- **Consecuencias y trade-offs:** requiere persistir y consultar la clave.
- **Dónde se ve:** entidad `Autorizacion`, repositorio y servicio.

### D-06 Seguridad
- **Tema:** seguridad.
- **Contexto:** existen dos perfiles y el diagnóstico es información sensible.
- **Alternativas consideradas:** acceso sin distinción de perfiles o control por perfil.
- **Decisión:** separar permisos CLINICA y ASESOR mediante tokens de configuración.
- **Por qué:** cumple el alcance de seguridad solicitado.
- **Consecuencias y trade-offs:** los tokens fijos son únicamente apropiados para la prueba.
- **Dónde se ve:** configuración y componentes de seguridad.

### D-07 Pruebas automatizadas
- **Tema:** pruebas.
- **Contexto:** demostrar el comportamiento del servicio.
- **Alternativas consideradas:** pruebas manuales o pruebas automatizadas.
- **Decisión:** utilizar JUnit y Mockito.
- **Por qué:** permiten verificar escenarios sin depender de una Central real.
- **Consecuencias y trade-offs:** los mocks no sustituyen las pruebas de integración y contrato.
- **Dónde se ve:** `AutorizacionServiceTest`.

### D-08 Rendimiento
- **Tema:** rendimiento.
- **Contexto:** el historial debe responder en menos de 300 ms.
- **Alternativas consideradas:** confiar únicamente en pruebas funcionales o medir el endpoint con datos representativos.
- **Decisión:** medir el historial y revisar las consultas ejecutadas.
- **Por qué:** el incidente muestra que el volumen de datos puede afectar la base de datos.
- **Consecuencias y trade-offs:** la medición local no garantiza el mismo resultado en producción.
- **Dónde se ve:** README y resultados de medición.

### D-09 Diagnóstico del incidente
- **Tema:** operación.
- **Contexto:** identificar la causa de la degradación del Autorizador.
- **Alternativas consideradas:** atribuir el problema al despliegue o analizar tipos de datos, plan de ejecución y métricas.
- **Decisión:** identificar la conversión implícita de `DOCUMENTO` como causa raíz.
- **Por qué:** las líneas 25 a 32 evidencian la diferencia de tipos y el filtro convertido.
- **Consecuencias y trade-offs:** se requiere validar el plan de ejecución después de corregir la función.
- **Dónde se ve:** `INCIDENTE.md`.

### D-10 Alcance
- **Tema:** proceso.
- **Contexto:** tiempo limitado de la prueba.
- **Alternativas consideradas:** agregar funcionalidades adicionales o concentrarse en los requisitos solicitados.
- **Decisión:** no desarrollar interfaz gráfica ni despliegue en la nube.
- **Por qué:** están expresamente fuera del alcance.
- **Consecuencias y trade-offs:** se entrega un servicio backend ejecutable localmente.
- **Dónde se ve:** estructura general del proyecto.

## Lo que dejé fuera y por qué

- Interfaz gráfica: no es requerida.
- Despliegue en la nube: no es requerido.
- Integración con proveedores reales de autenticación: se solicitan tokens fijos de prueba.
- Conexión con una Central real: se solicita una simulación.

## Si tuviera más tiempo

- Ejecutaría pruebas de carga con un volumen cercano al esperado en producción.
- Agregaría métricas y trazabilidad de autorizaciones pendientes.
- Validaría escenarios de concurrencia para la idempotencia.
- Automatizaría pruebas de seguridad y contrato.
- Evaluaría la persistencia y los índices con un volumen representativo.