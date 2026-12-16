# Pruebas del proyecto

## Comprobaciones Java
La clase src/test/java/cl/duoc/personaltrainer/PruebasModelo.java es una prueba ejecutable sin dependencias externas. Desde una terminal con JDK y Maven, compila con:

    mvn test-compile
    java -cp "target/classes;target/test-classes" cl.duoc.personaltrainer.PruebasModelo

En Linux o macOS cambia el punto y coma del classpath por dos puntos.

Las 20 comprobaciones abarcan edades límite, clasificación, RUT, tarifa, descuento, recargo por sesión, duración, sobrecarga, estado, reporte y operaciones del repositorio mediante un DAO de prueba. El DAO de prueba no forma parte de la aplicación ni se usa para persistencia final.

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

La lógica y el repositorio de prueba se comprobaron localmente. No se pudo ejecutar Maven, JavaFX ni el servidor MySQL/MariaDB en el entorno de revisión, por lo que estas pruebas de integración deben realizarse en el computador con XAMPP antes de entregar.
