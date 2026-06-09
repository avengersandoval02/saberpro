-- ================================================================
-- SaberPro UTS — Script de inicialización de base de datos
-- ================================================================

CREATE DATABASE IF NOT EXISTS saberpro_db
  CHARACTER SET utf8mb4
  COLLATE utf8mb4_unicode_ci;

USE saberpro_db;

-- ----------------------------------------------------------------
-- NOTA: JPA/Hibernate crea las tablas automáticamente (ddl-auto=update)
-- Este script solo inserta los datos de prueba del Excel
-- Ejecutar DESPUÉS de arrancar la app por primera vez
-- ----------------------------------------------------------------

-- Los usuarios Admin, Coordinador y Estudiante de prueba
-- son creados automáticamente por DataInitializer.java al arrancar.
-- Las contraseñas están hasheadas con BCrypt.

-- Si deseas reiniciar los datos, trunca las tablas en este orden:
-- TRUNCATE resultados_saber_pro;
-- TRUNCATE estudiantes;
-- TRUNCATE coordinadores;
-- DELETE FROM usuarios WHERE rol != 'ADMIN';

-- ================================================================
-- DATOS REALES DEL EXCEL: INFORME_SABER_PRO_2026_Parcial.xlsx
-- Para cargar masivamente, usa la función "Importar Excel" en la app
-- y sube el archivo INFORME_SABER_PRO_2026_Parcial.xlsx
-- ================================================================

-- Resumen de los 35 estudiantes con resultados válidos:
-- BARBOSA    EK20183007722  Puntaje: 200 (Nivel 4)
-- QUINTERO   EK20183140703  Puntaje: 165 (Nivel 3)
-- PARRA      EK20183040545  Puntaje: 164 (Nivel 3)
-- ANAYA      EK20183025381  Puntaje: 160 (Nivel 3)
-- FLOR       EK20183025335  Puntaje: 160 (Nivel 3)
-- GARCIA     EK20183122648  Puntaje: 157 (Nivel 3)
-- MANOSALVA  EK20183064605  Puntaje: 153 (Nivel 2)
-- MENDOZA    EK20183187351  Puntaje: 151 (Nivel 2)
-- BELTRAN    EK20183233820  Puntaje: 150 (Nivel 2)
-- SANTAMARIA EK20183030016  Puntaje: 150 (Nivel 2)
-- SANCHEZ    EK20183047073  Puntaje: 149 (Nivel 2)
-- ROMERO     EK20183236451  Puntaje: 146 (Nivel 2)
-- LUNA       EK20183041714  Puntaje: 141 (Nivel 2)
-- TRIANA     EK20183187801  Puntaje: 141 (Nivel 2)
-- SUAREZ     EK20183176566  Puntaje: 140 (Nivel 2)
-- GARCIA     EK20183204427  Puntaje: 139 (Nivel 2)
-- PINZON     EK20183196280  Puntaje: 138 (Nivel 2)
-- JAIMES     EK20183173799  Puntaje: 137 (Nivel 2)
-- NINO       EK20183009565  Puntaje: 134 (Nivel 2)
-- FABIAN     EK20183117756  Puntaje: 133 (Nivel 2)
-- HERNANDEZ  EK20183044579  Puntaje: 132 (Nivel 2)
-- LARIOS     EK20183045760  Puntaje: 131 (Nivel 2)
-- CALDERON   EK20183034044  Puntaje: 130 (Nivel 2)
-- VILLARREAL EK20183041521  Puntaje: 129 (Nivel 2)
-- RESTREPO   EK20183027436  Puntaje: 126 (Nivel 2)
-- CACERES    EK20183031592  Puntaje: 125 (Nivel 1)
-- TABARES    EK20183004153  Puntaje: 124 (Nivel 1)
-- NARANJO    EK20183030783  Puntaje: 122 (Nivel 1)
-- PRADA      EK20183024754  Puntaje: 122 (Nivel 1)
-- VARGAS     EK20183186200  Puntaje: 114 (Nivel 1)
-- TORRES     EK20183182410  Puntaje: 113 (Nivel 1)
-- ORTIZ      EK20183213735  Puntaje: 107 (Nivel 1)
-- VILLAMIZAR EK20183065220  Puntaje: 106 (Nivel 1)
-- RESTREPO   EK20183028123  Puntaje:  96 (Nivel 1)
-- HIGUERA    EK20183207870  → ANULADO
-- MATIZ      EK20183144329  → ANULADO

-- Promedio global: 141.5 pts
-- Con beneficio (>=126): 25 estudiantes
-- Sin beneficio (<126):  10 estudiantes
-- Anulados: 2

-- ================================================================
-- CRITERIOS DE BENEFICIO (Resolución UTS)
-- ================================================================
-- Puntaje > 241  → Superior → Beca 100% + Nota TG 5.0
-- 191 - 240      → Nivel 4  → Beca 75%  + Nota TG 4.5
-- 156 - 190      → Nivel 3  → Beca 50%  + Nota TG 4.0
-- 126 - 155      → Nivel 2  → Beca 25%  + Nota TG 3.5
-- 0   - 125      → Nivel 1  → Sin beneficio
-- Vigencia: 1 año desde fecha del examen
-- ================================================================
