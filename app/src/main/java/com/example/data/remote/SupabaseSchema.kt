package com.example.data.remote

object SupabaseSchema {
    val POSTGRESQL_DDL = """
-- =====================================================================
-- PRIME CUTS BARBER STUDIO (YEREMY BARBER) - SUPABASE POSTGRESQL SCHEMA
-- Ejecuta este script completo en SQL Editor de Supabase
-- =====================================================================

CREATE TABLE IF NOT EXISTS configuracion_sistema (
    id INTEGER PRIMARY KEY DEFAULT 1,
    tasa_bcv_bs NUMERIC(12, 2) NOT NULL DEFAULT 46.50,
    nombre_barberia TEXT NOT NULL DEFAULT 'Prime Cuts Barber Studio',
    total_cortes_historicos INTEGER NOT NULL DEFAULT 1842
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
    cliente_id BIGINT REFERENCES clientes(id) ON DELETE SET NULL,
    barbero_id BIGINT REFERENCES barberos(id) ON DELETE SET NULL DEFAULT 1,
    cliente_nombre TEXT NOT NULL DEFAULT '',
    cliente_telefono TEXT NOT NULL DEFAULT '',
    servicio_resumen TEXT NOT NULL DEFAULT '',
    fecha_hora_inicio TIMESTAMPTZ NOT NULL,
    fecha_hora_fin TIMESTAMPTZ NOT NULL,
    monto_usd NUMERIC(10, 2) NOT NULL,
    monto_bs NUMERIC(12, 2) NOT NULL,
    metodo_pago TEXT CHECK (metodo_pago IN ('EFECTIVO_USD', 'PAGO_MOVIL', 'EFECTIVO_BS', 'FIADO')),
    estado TEXT NOT NULL DEFAULT 'PENDIENTE' CHECK (estado IN ('PENDIENTE', 'PAGADO', 'FIADO', 'REPROGRAMAR', 'CANCELADA')),
    fiado_saldado BOOLEAN NOT NULL DEFAULT FALSE,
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
    cliente_id BIGINT REFERENCES clientes(id) ON DELETE SET NULL,
    cliente_nombre TEXT NOT NULL DEFAULT 'Cliente',
    calificacion INTEGER NOT NULL CHECK (calificacion BETWEEN 1 AND 5),
    comentario TEXT NOT NULL,
    aprobado BOOLEAN NOT NULL DEFAULT TRUE
);

CREATE TABLE IF NOT EXISTS galeria_cortes (
    id BIGSERIAL PRIMARY KEY,
    titulo TEXT NOT NULL,
    categoria TEXT NOT NULL DEFAULT 'Degradados',
    image_url TEXT
);

-- Asegurar columnas si las tablas ya existían previamente
ALTER TABLE configuracion_sistema ADD COLUMN IF NOT EXISTS total_cortes_historicos INTEGER NOT NULL DEFAULT 1842;
ALTER TABLE citas ADD COLUMN IF NOT EXISTS cliente_nombre TEXT NOT NULL DEFAULT '';
ALTER TABLE citas ADD COLUMN IF NOT EXISTS cliente_telefono TEXT NOT NULL DEFAULT '';
ALTER TABLE citas ADD COLUMN IF NOT EXISTS servicio_resumen TEXT NOT NULL DEFAULT '';
ALTER TABLE citas ADD COLUMN IF NOT EXISTS fiado_saldado BOOLEAN NOT NULL DEFAULT FALSE;
ALTER TABLE testimonios ADD COLUMN IF NOT EXISTS cliente_nombre TEXT NOT NULL DEFAULT 'Cliente';

-- Desactivar RLS y otorgar permisos completos para rol anon/authenticated
ALTER TABLE configuracion_sistema DISABLE ROW LEVEL SECURITY;
ALTER TABLE barberos DISABLE ROW LEVEL SECURITY;
ALTER TABLE servicios DISABLE ROW LEVEL SECURITY;
ALTER TABLE clientes DISABLE ROW LEVEL SECURITY;
ALTER TABLE citas DISABLE ROW LEVEL SECURITY;
ALTER TABLE bloqueos_agenda DISABLE ROW LEVEL SECURITY;
ALTER TABLE testimonios DISABLE ROW LEVEL SECURITY;
ALTER TABLE galeria_cortes DISABLE ROW LEVEL SECURITY;

GRANT USAGE ON SCHEMA public TO anon, authenticated;
GRANT SELECT, INSERT, UPDATE, DELETE ON TABLE public.configuracion_sistema TO anon, authenticated;
GRANT SELECT, INSERT, UPDATE, DELETE ON TABLE public.barberos TO anon, authenticated;
GRANT SELECT, INSERT, UPDATE, DELETE ON TABLE public.servicios TO anon, authenticated;
GRANT SELECT, INSERT, UPDATE, DELETE ON TABLE public.clientes TO anon, authenticated;
GRANT SELECT, INSERT, UPDATE, DELETE ON TABLE public.citas TO anon, authenticated;
GRANT SELECT, INSERT, UPDATE, DELETE ON TABLE public.bloqueos_agenda TO anon, authenticated;
GRANT SELECT, INSERT, UPDATE, DELETE ON TABLE public.testimonios TO anon, authenticated;
GRANT SELECT, INSERT, UPDATE, DELETE ON TABLE public.galeria_cortes TO anon, authenticated;
GRANT USAGE, SELECT ON ALL SEQUENCES IN SCHEMA public TO anon, authenticated;

-- Semilla inicial para Yeremy Barber
INSERT INTO configuracion_sistema (id, tasa_bcv_bs, nombre_barberia, total_cortes_historicos)
VALUES (1, 46.50, 'Prime Cuts Barber Studio', 1842)
ON CONFLICT (id) DO NOTHING;

INSERT INTO barberos (id, nombre, telefono, email)
VALUES (1, 'Yeremy Barber', '04121059594', 'yeremy@primecuts.studio')
ON CONFLICT (id) DO NOTHING;

-- Recargar caché de esquema en PostgREST
NOTIFY pgrst, 'reload schema';
    """.trimIndent()
}
