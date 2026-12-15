package com.example.data.remote

object SupabaseSchema {
    val POSTGRESQL_DDL = """
-- =====================================================================
-- PRIME CUTS BARBER STUDIO (YEREMY BARBER) - SUPABASE POSTGRESQL SCHEMA
-- =====================================================================

CREATE TABLE IF NOT EXISTS configuracion_sistema (
    id INTEGER PRIMARY KEY DEFAULT 1,
    tasa_bcv_bs NUMERIC(12, 2) NOT NULL DEFAULT 46.50,
    nombre_barberia TEXT NOT NULL DEFAULT 'Prime Cuts Barber Studio'
);

CREATE TABLE IF NOT EXISTS barberos (
    id BIGSERIAL PRIMARY KEY,
    nombre TEXT NOT NULL,
    telefono TEXT NOT NULL,
    email TEXT
);

CREATE TABLE IF NOT EXISTS servicios (
    id BIGSERIAL PRIMARY KEY,
    nombre TEXT NOT NULL,
    descripcion TEXT NOT NULL,
    precio_usd NUMERIC(10, 2) NOT NULL,
    precio_bs NUMERIC(12, 2) NOT NULL,
    duracion_minutos INTEGER NOT NULL DEFAULT 30
);

CREATE TABLE IF NOT EXISTS clientes (
    id BIGSERIAL PRIMARY KEY,
    nombre TEXT NOT NULL,
    telefono TEXT NOT NULL,
    email TEXT,
    total_cortes INTEGER NOT NULL DEFAULT 0
);

CREATE TABLE IF NOT EXISTS citas (
    id BIGSERIAL PRIMARY KEY,
    cliente_id BIGINT NOT NULL REFERENCES clientes(id) ON DELETE CASCADE,
    barbero_id BIGINT NOT NULL REFERENCES barberos(id) ON DELETE RESTRICT,
    fecha_hora_inicio TIMESTAMPTZ NOT NULL,
    fecha_hora_fin TIMESTAMPTZ NOT NULL,
    monto_usd NUMERIC(10, 2) NOT NULL,
    monto_bs NUMERIC(12, 2) NOT NULL,
    metodo_pago TEXT CHECK (metodo_pago IN ('EFECTIVO_USD', 'PAGO_MOVIL', 'EFECTIVO_BS', 'FIADO')),
    estado TEXT NOT NULL DEFAULT 'PENDIENTE' CHECK (estado IN ('PENDIENTE', 'PAGADO', 'FIADO', 'REPROGRAMAR', 'CANCELADA')),
    token_reprogramacion TEXT UNIQUE
);

CREATE TABLE IF NOT EXISTS bloqueos_agenda (
    id BIGSERIAL PRIMARY KEY,
    fecha_inicio TIMESTAMPTZ NOT NULL,
    fecha_fin TIMESTAMPTZ NOT NULL,
    motivo TEXT NOT NULL
);

CREATE TABLE IF NOT EXISTS testimonios (
    id BIGSERIAL PRIMARY KEY,
    cliente_id BIGINT NOT NULL REFERENCES clientes(id) ON DELETE CASCADE,
    calificacion INTEGER NOT NULL CHECK (calificacion BETWEEN 1 AND 5),
    comentario TEXT NOT NULL,
    aprobado BOOLEAN NOT NULL DEFAULT TRUE
);

-- Semilla inicial para Yeremy Barber
INSERT INTO configuracion_sistema (id, tasa_bcv_bs, nombre_barberia)
VALUES (1, 46.50, 'Prime Cuts Barber Studio')
ON CONFLICT (id) DO NOTHING;

INSERT INTO barberos (nombre, telefono, email)
VALUES ('Yeremy Barber', '04121059594', 'yeremy@primecuts.studio');
    """.trimIndent()
}
