# Modelo entidad-relación (3FN)

## PLANES_ENTRENAMIENTO
- id_plan: PK, INT, AUTO_INCREMENT
- nombre_plan: VARCHAR(80), UNIQUE, NOT NULL
- descripcion: VARCHAR(255), NOT NULL
- valor_base_mensual: INT, NOT NULL, mayor a 0

## CLIENTES
- rut: PK, VARCHAR(12)
- nombre_completo: VARCHAR(100), NOT NULL
- edad: INT, NOT NULL, entre 10 y 110
- telefono: VARCHAR(20), NOT NULL

## CONTRATOS
- id_contrato: PK, INT, AUTO_INCREMENT
- rut_cliente: FK -> CLIENTES.rut, VARCHAR(12), NOT NULL
- id_plan: FK -> PLANES_ENTRENAMIENTO.id_plan, INT, NOT NULL
- sesiones_semanales: INT, NOT NULL, entre 1 y 7
- meses_duracion: INT, NOT NULL, entre 1 y 24
- monto_total: INT, NOT NULL, mayor a 0
- estado: VARCHAR(20), NOT NULL

## Relaciones

CLIENTES (1) -------- (0..N) CONTRATOS (0..N) -------- (1) PLANES_ENTRENAMIENTO

El cliente y el plan pueden existir sin contratos; cada contrato debe asociarse con exactamente un cliente y un plan.

## Normalización

- 1FN: los atributos son atómicos y cada tabla cuenta con una clave primaria.
- 2FN: las claves primarias no son compuestas, por lo que no hay dependencias parciales.
- 3FN: los datos personales y del plan se guardan en sus propias tablas. El tipo de cliente se determina en Java según la edad, de modo que no se almacena un dato derivado duplicado. El monto total se conserva como precio acordado al registrar o modificar el contrato; no es el precio actual del plan.
