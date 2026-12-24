# Riesgos técnicos — Vital Salud

| Riesgo | Probabilidad | Impacto | Mitigación |
|---|---|---|---|
| La Central de Prestadores presenta lentitud o indisponibilidad. | Alta | Alto | Configurar timeout de 2 segundos, un único reintento y estado PENDIENTE cuando no se obtiene confirmación. |
| Se generan reservas duplicadas por reintentos o solicitudes repetidas. | Media | Alto | Aplicar Idempotency-Key, controlar la referencia de la autorización y probar los escenarios de timeout y reintento. |
| El historial se degrada al crecer el volumen de autorizaciones. | Media | Alto | Crear índices adecuados, medir tiempos p95, revisar planes de ejecución y ejecutar pruebas con grandes volúmenes. |

## Seguimiento

Los riesgos deben revisarse después de cada cambio en las reglas de cobertura, integración con la Central o consultas de historial.

Se debe prestar especial atención al crecimiento de datos y al comportamiento de los reintentos, porque pueden afectar la disponibilidad del servicio.