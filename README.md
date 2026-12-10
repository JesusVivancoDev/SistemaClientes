# SistemaClientes - Comercial San Martín S.A.C.

CRUD de clientes con JavaFX 17 + MySQL + JDBC (Java 17, Maven).

## Pasos
1. Ejecuta `script.sql` en MySQL Workbench (local o RDS).
2. Copia `db.properties.example` a `db.properties` (raíz, junto al pom.xml) y pon tu url, usuario y contraseña.
3. En IntelliJ: abrir el proyecto, "Load Maven Changes", y ejecutar `Main`
   (o `mvn javafx:run`).

## Notas
- Eliminar = eliminación lógica (estado = FALSE); el cliente se conserva en la BD.
- `db.properties` está en `.gitignore`: no subas credenciales a GitHub.
- Repo: `##_VivancoJesus_RC` (cambia ## por tu número de lista; formato ##_ApellidoNombre_RC).
