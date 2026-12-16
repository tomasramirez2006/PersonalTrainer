# Pruebas del proyecto

## Comprobaciones Java

Ejecuta:

    mvn clean test

El objetivo test compila el proyecto y ejecuta automáticamente PruebasModelo.java (21 comprobaciones existentes, sin MySQL real). Abarca edades límite, clasificación, RUT, teléfono, tarifa, descuento, recargo, duración, sobrecarga, estado, reporte y operaciones del repositorio mediante un DAO de prueba en memoria. El almacenamiento final de la aplicación siempre es MySQL.

## Pruebas de integración

GitHub Actions ejecuta el workflow de validación al subir cambios a desarrollo o main. Prepara MySQL 8 con una base desechable y una pantalla virtual, e importa el script SQL original ajustando el nombre de la base solamente para las pruebas. Ejecuta:

    mvn -P integracion clean verify

Para ejecutar el perfil localmente se requiere MySQL, una pantalla disponible y una base aislada llamada personaltrainer_db_pruebas preparada con el script; configura PERSONALTRAINER_DB_URL, PERSONALTRAINER_DB_USER y PERSONALTRAINER_DB_PASSWORD para esa base. El perfil comprueba el nombre de la base y rechaza la base de trabajo habitual.

- PruebaIntegracionBD: consulta de planes, inserción, ID autogenerado, consulta y descuento, actualización, persistencia, cliente duplicado incompatible, rollback ante una FK inexistente y eliminación.
- PruebaInterfaz: arranque de App, carga de FXML, lectura de datos JDBC, filtro dinámico, selección, vista previa del formulario, edición y cancelación.
- PruebaFlujosInterfaz: pulsa los botones reales y responde a las ventanas y alertas: crear/cancelar, validación de campos, guardar, RUT duplicado, filtrar, editar/cancelar, actualizar, abrir otra sesión y eliminar/cancelar/confirmar, verificando cada cambio mediante una consulta MySQL independiente. También simula un fallo JDBC y verifica la recuperación sin parar el servidor.

Consulta la pestaña Actions del repositorio para comprobar el resultado real. La existencia de los tests o del workflow no demuestra que se hayan ejecutado con éxito.

## Pruebas manuales pendientes con XAMPP

| Acción | Resultado esperado |
|---|---|
| Iniciar MySQL, importar SQL y ejecutar Maven | Abre la vista principal con dos contratos. |
| Buscar Camila o un RUT | La tabla se filtra mientras se escribe. |
| Nuevo contrato con RUT válido, nombre, edad 9, teléfono y plan | Aparece el error y no guarda. |
| Edad 10, Acondicionamiento Funcional, 2 sesiones, 1 mes | Total $55.000. Se registra. |
| Edad 60, Acondicionamiento Funcional, 2 sesiones, 1 mes | Total $44.000. Se registra. |
| Adulto mayor, 3 sesiones, 2 meses, plan $55.000 | Total $104.000. |
| Editar sesiones, meses, plan o estado | Se actualiza el registro y se recalcula el monto. |
| Eliminar y rechazar la confirmación | No se elimina el registro. |
| Eliminar y confirmar | El registro desaparece de MySQL y de la tabla. |
| Cerrar y abrir la aplicación | Los cambios se mantienen en MySQL. |
| Apagar MySQL, pulsar Actualizar | Se muestra una alerta de persistencia. |
| Iniciar MySQL y pulsar Actualizar | Se vuelve a cargar la tabla. |

Las pruebas automatizadas ejercitan los botones y alertas reales de JavaFX. La lista manual permite repetirlas con XAMPP y comprobar la caída física del servidor y la presentación visual en el equipo de entrega.
