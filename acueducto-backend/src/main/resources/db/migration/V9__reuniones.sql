-- Reuniones con llamado a lista (KAN-46). La asistencia se registra escaneando el QR del recibo (token del
-- portal) o a mano con una observación. Al cerrar se guarda el quórum y al liquidar se le programa a cada
-- inasistente la multa como una cuota de su próxima factura. Solo agrega tablas.
CREATE TABLE IF NOT EXISTS acueducto.reuniones (
    id BIGSERIAL PRIMARY KEY,
    titulo VARCHAR(150) NOT NULL,
    fecha DATE NOT NULL,
    valor_multa DOUBLE PRECISION NOT NULL,
    porcentaje_quorum INTEGER NOT NULL,
    estado VARCHAR(20) NOT NULL,
    creada_por VARCHAR(100),
    fecha_creacion TIMESTAMP NOT NULL,
    abierta_por VARCHAR(100),
    fecha_apertura TIMESTAMP,
    cerrada_por VARCHAR(100),
    fecha_cierre TIMESTAMP,
    -- Foto del quórum al cerrar: no cambia si después se activan o desactivan usuarios
    convocados_cierre INTEGER,
    asistentes_cierre INTEGER,
    liquidada_por VARCHAR(100),
    fecha_liquidacion TIMESTAMP,
    cancelada_por VARCHAR(100),
    fecha_cancelacion TIMESTAMP,
    motivo_cancelacion VARCHAR(500),
    CONSTRAINT ck_reuniones_estado CHECK (estado IN ('PROGRAMADA', 'ABIERTA', 'CERRADA', 'LIQUIDADA', 'CANCELADA')),
    CONSTRAINT ck_reuniones_multa CHECK (valor_multa >= 0),
    CONSTRAINT ck_reuniones_quorum CHECK (porcentaje_quorum BETWEEN 0 AND 99)
);

-- Un registro por usuario y reunión: asistió o presentó excusa. Guarda el nombre de ese día para el acta.
CREATE TABLE IF NOT EXISTS acueducto.reunion_asistencias (
    id BIGSERIAL PRIMARY KEY,
    reunion_id BIGINT NOT NULL REFERENCES acueducto.reuniones(id),
    usuario_id BIGINT NOT NULL REFERENCES acueducto.usuarios(id),
    usuario_nombre VARCHAR(100) NOT NULL,
    tipo VARCHAR(20) NOT NULL,
    metodo VARCHAR(20) NOT NULL,
    canal VARCHAR(20) NOT NULL,
    observacion VARCHAR(500),
    estado_excusa VARCHAR(20),
    revisada_por VARCHAR(100),
    fecha_revision TIMESTAMP,
    nota_revision VARCHAR(500),
    registrada_por VARCHAR(100),
    fecha_registro TIMESTAMP NOT NULL,
    CONSTRAINT uk_reunion_asistencias_usuario UNIQUE (reunion_id, usuario_id),
    CONSTRAINT ck_reunion_asistencias_tipo CHECK (tipo IN ('ASISTIO', 'EXCUSA')),
    CONSTRAINT ck_reunion_asistencias_metodo CHECK (metodo IN ('QR', 'MANUAL')),
    CONSTRAINT ck_reunion_asistencias_canal CHECK (canal IN ('WEB', 'APP')),
    CONSTRAINT ck_reunion_asistencias_observacion CHECK (metodo = 'QR' OR observacion IS NOT NULL),
    CONSTRAINT ck_reunion_asistencias_excusa CHECK (
        (tipo = 'ASISTIO' AND estado_excusa IS NULL)
        OR (tipo = 'EXCUSA' AND estado_excusa IN ('PENDIENTE', 'APROBADA', 'RECHAZADA')))
);

-- Multas programadas al liquidar. cuota_id es la cuota que la lleva a la factura; si la cuota se elimina, la
-- multa queda en el acta sin ella.
CREATE TABLE IF NOT EXISTS acueducto.reunion_multas (
    id BIGSERIAL PRIMARY KEY,
    reunion_id BIGINT NOT NULL REFERENCES acueducto.reuniones(id),
    usuario_id BIGINT NOT NULL REFERENCES acueducto.usuarios(id),
    usuario_nombre VARCHAR(100) NOT NULL,
    valor DOUBLE PRECISION NOT NULL,
    cuota_id BIGINT REFERENCES acueducto.cuotas(id) ON DELETE SET NULL,
    CONSTRAINT uk_reunion_multas_usuario UNIQUE (reunion_id, usuario_id)
);
