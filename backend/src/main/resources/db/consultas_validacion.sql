\echo '== Tablas de la base minimusic =='
\dt
\echo '== Estado actual de cada demo (ultimo registro de logs_estado) =='
SELECT d.id_demo, d.nombre_demo, p.nombre_arts AS artista, g.nombre_genero AS genero, e.nombre_estado AS estado_actual
FROM demo d
JOIN persona p ON p.id_persona = d.id_persona
JOIN genero g ON g.id_genero = d.id_genero
JOIN LATERAL (SELECT l.id_estado FROM logs_estado l WHERE l.id_demo = d.id_demo
              ORDER BY l.fecha_cambio DESC, l.id_log DESC LIMIT 1) u ON true
JOIN estado e ON e.id_estado = u.id_estado
ORDER BY d.id_demo;
\echo '== Archivos guardados (tabla archivo) =='
SELECT id_archivo, nombre_original, tipo_mime, tamanio_bytes, categoria, fecha_subida FROM archivo ORDER BY id_archivo;
