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
6. Si MySQL usa otro puerto o contraseña, define PERSONALTRAINER_DB_URL, PERSONALTRAINER_DB_USER y PERSONALTRAINER_DB_PASSWORD como variables de entorno. No guardes contraseñas reales en Git. El puerto de Apache/phpMyAdmin no es el de MySQL.

## Abrir y ejecutar

Descomprime el ZIP y abre la carpeta que contiene pom.xml como proyecto Maven. Selecciona JDK 17 o 21 y deja que Maven descargue las dependencias.

En la terminal del proyecto:
```
mvn clean test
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

Revisa docs/Pruebas.md. Maven ejecuta las pruebas del modelo automáticamente. El perfil integracion y GitHub Actions prueban JDBC y JavaFX en una base desechable; consulta el resultado de Actions antes de dar la integración por validada.

La entrega final debe incluir la carpeta .git con el historial completo, el script SQL, el MER y la URL del repositorio. Excluir target, .idea y dependencias descargadas. Las contribuciones de cada integrante deben realizarse desde su propia cuenta.
