# Personal Trainer

Sistema de gestión de contratos con Java, JavaFX, Maven y MySQL.

## Requisitos
- JDK 17 o 21 completo (no solamente JRE).
- IntelliJ IDEA o NetBeans con Maven.
- XAMPP con MySQL/MariaDB iniciado.

## Preparar la base de datos

1. Abre XAMPP Control Panel e inicia MySQL. Inicia Apache para usar phpMyAdmin.
2. Abre http://localhost/phpmyadmin/ (ajusta el puerto de Apache si lo cambiaste).
3. En Importar, selecciona scripts/personaltrainer_mysql.sql y ejecútalo una vez.
4. Deben aparecer las tablas clientes, planes_entrenamiento y contratos en personaltrainer_db_final.
5. La base nueva evita borrar datos de la base original personaltrainer_db. No es una migración automática.
6. Si MySQL usa un puerto distinto de 3306 o tiene contraseña, modifica URL, USER y PASSWORD en ConexionBD.java. El puerto de Apache/phpMyAdmin no es el de MySQL.

## Abrir y ejecutar

Descomprime el ZIP y abre la carpeta que contiene pom.xml como proyecto Maven. Selecciona JDK 17 o 21 y deja que Maven descargue las dependencias.

En la terminal del proyecto:
```
mvn clean compile
mvn javafx:run
```

En IntelliJ también puedes abrir la ventana Maven y ejecutar Plugins > javafx > javafx:run. Usa este objetivo de Maven para evitar el mensaje "JavaFX runtime components are missing". Launcher llama a App, que inicia la interfaz principal.

## Reglas de negocio

- Edad mínima para contratar: 10 años.
- Desde los 60 años se aplica un 20% de descuento.
- Las primeras dos sesiones semanales están incluidas. Cada sesión semanal adicional agrega $10.000 al precio mensual.
- El total del contrato es la tarifa mensual por los meses de duración (1 a 24).
- El RUT se verifica con el dígito verificador y el teléfono debe contener de 8 a 15 dígitos.
- Un RUT ya registrado puede contratar otro plan usando sus datos originales; no se sobrescriben los datos de los contratos anteriores.
- Al editar se modifican los datos del contrato, no los del cliente asociado.

## Pruebas

Revisa docs/Pruebas.md. Allí están las pruebas de lógica y las comprobaciones manuales con la interfaz y la base de datos.

La entrega no incluye repositorio, historial de Git, configuración del IDE, dependencias descargadas ni archivos compilados.
