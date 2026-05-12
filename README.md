# Casino App — Genios Traviesos

Punto de venta (POS) del casino del colegio, primer entregable del proyecto **"Compras en Casino"**. Permite identificar a un estudiante por su tarjeta QR, ver su saldo y procesar la venta de productos o el canje de almuerzos prepagados.

## Stack técnico

- **Java 8** (cumple la restricción del caso)
- **Swing** para la interfaz gráfica de escritorio
- **SQLite** embebida vía driver `sqlite-jdbc` (no se requiere servidor de BD)
- **Maven** para gestionar dependencias y empaquetar el JAR

## Requisitos previos

1. JDK 8 instalado y configurado en el `PATH` (verifica con `java -version` y `javac -version`).
2. Apache Maven 3.6+ (verifica con `mvn -version`).

## Estructura del proyecto

```
casino-app/
├── pom.xml
├── README.md
├── run.bat                 (Windows)
├── run.sh                  (macOS / Linux)
└── src/main/
    ├── resources/
    │   ├── schema.sql      (creación de tablas)
    │   └── seed.sql        (datos demo: 5 estudiantes y 12 productos)
    └── java/cl/geniostraviesos/casino/
        ├── Main.java                       (entrada)
        ├── db/Database.java                (conexión + init SQLite)
        ├── model/                          (Estudiante, Producto, Transaccion…)
        ├── dao/                            (acceso a datos JDBC)
        ├── service/VentaService.java       (lógica de negocio del POS)
        ├── util/Formato.java
        └── ui/                             (Swing: Frame y paneles)
```

## Cómo ejecutar

### Opción 1 · Desde la línea de comandos

**Windows:**

```bat
cd casino-app
run.bat
```

**macOS / Linux:**

```bash
cd casino-app
chmod +x run.sh
./run.sh
```

### Opción 2 · Desde un IDE (IntelliJ / Eclipse / NetBeans)

1. "Abrir proyecto" → seleccionar la carpeta `casino-app` (se reconoce automáticamente como proyecto Maven).
2. Configurar el SDK del proyecto en **Java 8**.
3. Ejecutar la clase `cl.geniostraviesos.casino.Main`.

La primera ejecución creará el archivo `casino.db` en la carpeta actual y lo cargará con los datos demo.

## Reglas de negocio implementadas

1. La tarjeta del estudiante debe estar **activa**; si está bloqueada, no se procesa venta.
2. **Saldo general**: dinero recargado por el apoderado, sirve para cualquier producto del casino.
3. **Saldo de almuerzos prepagados**: cuando el apoderado compra almuerzos por adelantado, esos sólo se pueden canjear por productos de categoría `ALMUERZO`. Si se intenta usar para una golosina, bebida o colación, el sistema rechaza la venta (cumpliendo el requisito explícito del caso).
4. No se permite saldo negativo: si la venta excede el saldo disponible, se rechaza con mensaje claro.
5. Toda la venta se ejecuta en una **transacción JDBC**: si algo falla durante la persistencia, se hace rollback completo.
6. Se descuenta el stock del producto al confirmar la venta.

## Datos demo cargados

**Estudiantes** (todos con tarjeta activa):

| QR Token   | Nombre               | Curso         | Saldo $   | Almuerzos |
|------------|----------------------|---------------|-----------|-----------|
| QR-GT-0001 | Sofía Rojas Vera     | 7° Básico A   | $12.500   | 5         |
| QR-GT-0002 | Matías Pizarro Lagos | 8° Básico B   | $8.000    | 3         |
| QR-GT-0003 | Antonia Salazar Ruiz | 1° Medio A    | $15.000   | 0         |
| QR-GT-0004 | Diego Muñoz Espinoza | 2° Medio A    | $3.500    | 10        |
| QR-GT-0005 | Catalina Pérez Torres| 6° Básico C   | $6.000    | 2         |

**Productos**: 2 almuerzos, 4 colaciones, 3 bebidas, 3 golosinas.

## Cómo usar la app (flujo del demo)

1. Pestaña **Punto de Venta**.
2. Ingresa un QR (por ejemplo `QR-GT-0001`) y presiona Enter o "Buscar". Verás los datos y saldos del estudiante.
3. Filtra por categoría y haz clic en los productos para agregarlos al carrito. Puedes ajustar cantidad con los botones `+1` / `-1`.
4. Selecciona el tipo de pago:
   - **Pagar con saldo general**: cualquier producto del carrito.
   - **Canjear almuerzo prepagado**: sólo si todo el carrito son productos de categoría ALMUERZO y el estudiante tiene almuerzos disponibles.
5. Presiona **Cobrar**. Se muestra el comprobante y se actualizan los saldos.
6. Pestaña **Historial**: muestra las últimas transacciones con su detalle.
7. Pestaña **Estudiantes**: vista de los saldos actualizados.

## Notas para la presentación

- El lector QR físico simplemente "escribe" el token en el campo de texto al leer una tarjeta; el comportamiento de la app es exactamente el mismo. Para la demo, escribe el token manualmente y presiona Enter.
- El archivo `casino.db` se puede inspeccionar con cualquier cliente SQLite (DB Browser for SQLite, DBeaver, etc.) para mostrar las transacciones en tablas reales.
- Para reiniciar los datos demo, borra el archivo `casino.db` y vuelve a ejecutar la app.

## Próximas iteraciones (fuera del alcance de esta entrega)

- Módulo del apoderado para recargar saldo y comprar almuerzos prepagados.
- Módulo de administración para emitir credenciales con QR e imprimirlas.
- Reportes consolidados de consumo por curso y por fecha.
- Modo offline con cola local y sincronización (mitigación del riesgo R04 del plan).
- Tokens QR dinámicos firmados con HMAC (mitigación del riesgo R09).

## 🔨 Instalar Apache Maven

1. Descargar Maven desde:

https://maven.apache.org/download.cgi

2. Descargar:

```text
Binary zip archive
```

3. Descomprimir el archivo.

Ejemplo:

```text
C:\Program Files\Apache\Maven
```

4. Agregar al PATH la carpeta:

```text
C:\Program Files\Apache\Maven\apache-maven-3.9.15\bin
```

5. Reiniciar PowerShell.

6. Verificar instalación:

```powershell
mvn -v
```

---
