-- Migración no destructiva para PANADERIA.PRODUCTOS.
-- Ejecutar conectado como PANADERIA en FREEPDB1. No inserta, actualiza ni borra filas.
-- Agrega columnas nullable para conservar los registros existentes de Pan y Pastel,
-- extiende la categoría y aplica las reglas de Galleta solo cuando correspondan.
-- El script puede repetirse: comprueba las columnas y restricciones antes de crearlas.

WHENEVER SQLERROR EXIT SQL.SQLCODE
SET DEFINE OFF

DECLARE
    v_table_count PLS_INTEGER;

    PROCEDURE add_column_if_missing(p_name VARCHAR2, p_definition VARCHAR2) IS
        v_count PLS_INTEGER;
    BEGIN
        SELECT COUNT(*) INTO v_count
          FROM user_tab_columns
         WHERE table_name = 'PRODUCTOS'
           AND column_name = UPPER(p_name);

        IF v_count = 0 THEN
            EXECUTE IMMEDIATE 'ALTER TABLE PRODUCTOS ADD (' || p_name || ' ' || p_definition || ')';
        END IF;
    END;

    PROCEDURE add_check_if_missing(p_name VARCHAR2, p_expression VARCHAR2) IS
        v_count PLS_INTEGER;
    BEGIN
        SELECT COUNT(*) INTO v_count
          FROM user_constraints
         WHERE table_name = 'PRODUCTOS'
           AND constraint_name = UPPER(p_name)
           AND constraint_type = 'C';

        IF v_count = 0 THEN
            EXECUTE IMMEDIATE 'ALTER TABLE PRODUCTOS ADD CONSTRAINT ' || p_name
                    || ' CHECK (' || p_expression || ')';
        END IF;
    END;
BEGIN
    SELECT COUNT(*) INTO v_table_count
      FROM user_tables
     WHERE table_name = 'PRODUCTOS';

    IF v_table_count = 0 THEN
        RAISE_APPLICATION_ERROR(-20001,
            'No existe PRODUCTOS en el esquema actual. Conéctate como PANADERIA a FREEPDB1.');
    END IF;

    add_column_if_missing('TIPOGALLETA', 'VARCHAR2(20)');
    add_column_if_missing('SINAZUCAR', 'NUMBER(1)');
    add_column_if_missing('UNIDADESPORPAQUETE', 'NUMBER(3)');
    add_column_if_missing('PESOGRAMOS', 'BINARY_DOUBLE');

    -- Se añade primero la regla ampliada; así siempre hay una regla de categoría activa.
    add_check_if_missing('CK_PRODUCTOS_CAT_GALLETAS',
        'CATEGORIA IN (''pan'', ''pastel'', ''galleta'')');

    -- Retira la antigua regla restrictiva de categoría, si todavía existe con ese nombre.
    -- No elimina filas; la nueva restricción ya fue creada y admite las tres categorías.
    FOR c IN (
        SELECT constraint_name, search_condition_vc
          FROM user_constraints
         WHERE table_name = 'PRODUCTOS'
           AND constraint_type = 'C'
           AND UPPER(search_condition_vc) LIKE '%CATEGORIA%'
           AND UPPER(search_condition_vc) LIKE '%PAN%'
           AND UPPER(search_condition_vc) LIKE '%PASTEL%'
           AND UPPER(search_condition_vc) NOT LIKE '%GALLETA%'
    ) LOOP
        EXECUTE IMMEDIATE 'ALTER TABLE PRODUCTOS DROP CONSTRAINT "'
                || REPLACE(c.constraint_name, '"', '""') || '"';
    END LOOP;

    add_check_if_missing('CK_PRODUCTOS_SINAZUCAR',
        'SINAZUCAR IS NULL OR SINAZUCAR IN (0, 1)');
    add_check_if_missing('CK_PRODUCTOS_UNIDADES_GALLET',
        'UNIDADESPORPAQUETE IS NULL OR UNIDADESPORPAQUETE BETWEEN 1 AND 100');
    add_check_if_missing('CK_PRODUCTOS_PESO_GALLETA',
        'PESOGRAMOS IS NULL OR (PESOGRAMOS > 0 AND PESOGRAMOS <= 5000)');
    add_check_if_missing('CK_PRODUCTOS_GALLETA',
        'CATEGORIA <> ''galleta'' OR '
        || '(NVL(CASE WHEN TIPOGALLETA IN (''Avena'', ''Chocolate'', ''Mantequilla'') THEN 1 ELSE 0 END, 0) = 1 '
        || 'AND NVL(CASE WHEN SINAZUCAR IN (0, 1) THEN 1 ELSE 0 END, 0) = 1 '
        || 'AND NVL(CASE WHEN UNIDADESPORPAQUETE BETWEEN 1 AND 100 THEN 1 ELSE 0 END, 0) = 1 '
        || 'AND NVL(CASE WHEN PESOGRAMOS > 0 AND PESOGRAMOS <= 5000 THEN 1 ELSE 0 END, 0) = 1)');
END;
/

PROMPT Migración Galleta aplicada. No se modificaron ni eliminaron filas.
