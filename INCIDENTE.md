# Análisis del incidente — Autorizador

## 1. Resumen

El 14 de diciembre de 2026 se presentó una degradación severa del endpoint de consulta de historial. El aumento de solicitudes provocó una saturación progresiva de la base de datos y del pool de conexiones de la aplicación.

La causa raíz fue una conversión implícita de tipos en el filtro de la consulta: la columna `AUTORIZACION.DOCUMENTO` es `VARCHAR2(20)`, mientras que la función `f_historial` recibe el parámetro `p_documento` como `NUMBER`.

Oracle convirtió el valor de la columna mediante `TO_NUMBER(DOCUMENTO)`, lo que impidió aprovechar adecuadamente el índice existente.

## 2. Evidencia de los registros

- Líneas 01 y 02: se cargaron 6.400.000 registros en la tabla `AUTORIZACION`.
- Línea 03: se actualizaron las estadísticas de la tabla.
- Línea 04: se desplegó la versión 2.14.0, cuyos cambios registrados eran únicamente textos del portal y pie de página.
- Líneas 06 a 10: aumentaron las solicitudes, el tiempo de respuesta y las conexiones activas.
- Líneas 17 y 18: la base de datos tenía 30 sesiones activas, con espera principal `db file scattered read`, sin bloqueos entre sesiones.
- Líneas 19 a 21: se identificó la consulta de `PKG_AUTORIZACIONES.F_HISTORIAL`, con 148.200 bloques leídos en promedio y un plan que ejecutaba `TABLE ACCESS FULL AUTORIZACION`.
- Líneas 22 y 23: el 7 de diciembre la misma consulta leía 4.860 bloques y tardaba 62 ms en promedio.
- Líneas 25 a 27: se confirmó que `DOCUMENTO` es `VARCHAR2(20)` y que el índice `IX_AUT_DOCUMENTO` estaba válido y visible, pero el filtro aplicaba `TO_NUMBER(DOCUMENTO)`.
- Líneas 29 a 32: se encontró la definición de la función y su comparación entre una columna de texto y un parámetro numérico.
- Líneas 35 y 36: aumentar el pool de 30 a 60 conexiones empeoró la saturación de la base de datos.
- Líneas 37 a 39: volver a la versión anterior no resolvió inmediatamente el problema; la carga disminuyó posteriormente.

## 3. ¿Qué hace f_historial?

La función `f_historial` recibe un documento y devuelve un cursor con las autorizaciones asociadas, ordenadas desde la fecha de servicio más reciente hasta la más antigua.

Su consulta filtra por documento, recupera el identificador, servicio, fecha y estado de la autorización.

## 4. ¿Qué cambió entre el 7 y el 14 de diciembre?

El volumen de datos aumentó considerablemente después de la carga del convenio colectivo.

El 7 de diciembre la consulta tardaba 62 ms y leía 4.860 bloques. El 14 de diciembre tardaba 3.900 ms y leía 148.200 bloques en promedio.

Aunque el plan registrado seguía mostrando un acceso completo a la tabla, el volumen de bloques leídos aumentó considerablemente. El crecimiento de los datos hizo evidente el costo de esa consulta.

## 5. ¿La versión 2.14.0 fue la causa?

No hay evidencia suficiente para atribuir el incidente a la versión 2.14.0. El registro indica que sus cambios fueron textos del portal y pie de página.

El tamaño del pool tampoco fue la causa raíz. Inicialmente estaba configurado en 30 conexiones. Al aumentarlo a 60, se permitió mayor concurrencia sobre una consulta costosa y la CPU de base de datos llegó al 100 %.

Por tanto, el pool fue un factor que amplificó el problema, no su origen.

## 6. Causa raíz

La causa raíz fue la incompatibilidad de tipos de datos entre el parámetro `NUMBER` de la función y la columna `DOCUMENTO`, definida como `VARCHAR2(20)`.

La conversión implícita produjo el filtro `TO_NUMBER(DOCUMENTO) = :B1`. Esto dificultó el aprovechamiento del índice sobre `DOCUMENTO` y ocasionó lecturas masivas de bloques.

## 7. Corrección propuesta

La función debe recibir el documento como texto y comparar directamente dos valores del mismo tipo.

```sql
CREATE OR REPLACE FUNCTION f_historial(
    p_documento IN VARCHAR2
) RETURN SYS_REFCURSOR
IS
    c SYS_REFCURSOR;
BEGIN
    OPEN c FOR
        SELECT id,
               servicio,
               fecha_servicio,
               estado
          FROM autorizacion
         WHERE documento = p_documento
         ORDER BY fecha_servicio DESC;

    RETURN c;
END;
/
```

El código que invoque la función también debe enviar el documento como texto, sin convertirlo a número.

## 8. ¿Cómo comprobar la corrección?

1. Compilar la función y comprobar que su estado sea `VALID`.
2. Ejecutar una consulta de historial con un documento de prueba.
3. Revisar el plan de ejecución mediante `DBMS_XPLAN.DISPLAY_CURSOR`.
4. Confirmar que el predicado use `DOCUMENTO = :B1` y no `TO_NUMBER(DOCUMENTO)`.
5. Verificar si Oracle utiliza `IX_AUT_DOCUMENTO` para el volumen y distribución de datos evaluados.
6. Medir nuevamente el tiempo de respuesta y los bloques leídos.
7. Comparar los resultados con los valores anteriores al cambio.

La validación debe hacerse con datos representativos y estadísticas actualizadas. El uso del índice debe confirmarse en el plan real, no asumirse únicamente por su existencia.

## 9. Prevención

- Mantener consistencia de tipos entre parámetros PL/SQL y columnas.
- Revisar planes de ejecución de consultas críticas.
- Probar el rendimiento con volúmenes de datos representativos.
- Monitorear bloques leídos, CPU de base de datos y tiempos p95.
- No aumentar el pool de conexiones sin evaluar primero la capacidad de la base de datos.