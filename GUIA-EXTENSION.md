# Guía de extensión — Vital Salud

## Estructura del proyecto

El proyecto está organizado por responsabilidades:

- `model`: entidades y enumeraciones del dominio.
- `repository`: acceso a datos mediante Spring Data JPA.
- `service`: reglas de negocio y lógica de autorizaciones.
- `controller`: endpoints REST.
- `integration`: comunicación simulada con la Central de Prestadores.
- `src/test`: pruebas unitarias y de integración.

## Cómo extender el servicio

Para agregar una nueva funcionalidad:

1. Revisar primero las entidades y servicios existentes para reutilizar la lógica.
2. Definir el contrato de entrada y salida del nuevo endpoint.
3. Implementar la operación en la capa de servicio.
4. Mantener el controlador como responsable de recibir solicitudes y devolver respuestas HTTP.
5. Validar los datos de entrada y controlar los errores.
6. Agregar pruebas unitarias para los casos exitosos y los escenarios de error.
7. Verificar los permisos del perfil CLINICA o ASESOR.
8. Actualizar el README con la nueva operación.

## Reglas importantes

- No implementar reglas de negocio directamente en el controlador.
- No registrar documentos ni diagnósticos en logs.
- No guardar tokens ni secretos en el repositorio.
- Mantener la idempotencia en las operaciones que creen autorizaciones.
- Evitar consultas innecesarias y revisar el rendimiento del historial.
- Documentar los cambios en DECISIONES.md.

## Verificación

Ejecutar desde la raíz:

```cmd
mvnw.cmd clean test
```

Antes de entregar, comprobar que las pruebas pasen y que los endpoints mantengan el contrato definido.