# Demo VisualVM: Memory Leaks en Java y Spring Boot

Proyecto de ejemplo que acompaña al artículo **"Cazando Memory Leaks en Java y Spring Boot con VisualVM (cuando el Garbage Collector pierde el serrucho)"**.

Incluye:
- Un endpoint sano (`/sano`) que genera objetos temporales para observar el patrón de **serrucho** del Garbage Collector.
- Un endpoint con fuga de memoria (`/leak`) que retiene instancias de [`ObjetoEnMemoria`](src/main/java/com/perales/visualvm/model/ObjetoEnMemoria.java) (1 MB cada una) en una lista `static` para reproducir un Memory Leak, analizar **Snapshots**, **Heap Dumps**, **Retained Size** y **Nearest GC Root**.
- Configuración de **JMX + Spring Boot Actuator + HikariCP** con base de datos H2 en memoria y endpoints auxiliares (`/db/consulta`, `/db/lenta`) para inspeccionar en vivo los **MBeans** de `com.zaxxer.hikari` (`PoolPrincipalDB`) y `org.springframework.boot`.

## Prerrequisitos

- **JDK 17** o superior
- **Apache Maven 3.8+**
- **VisualVM** (instalación rápida con [SDKMAN!](https://sdkman.io/sdks/visualvm/)):
  ```bash
  sdk install visualvm
  visualvm
  ```
- *(Opcional)* Extensión para VS Code:
  ```bash
  code --install-extension oracle-labs-graalvm.visualvm-vscode
  ```

## Compilar el proyecto

```bash
mvn clean package
```

Esto generará el ejecutable `target/demo-visualvm.jar`.

## Ejecutar en local (con Heap limitado a 256 MB)

```bash
java -Xmx256m -Dvisualvm.display.name="Demo-Memory-Leak" -jar target/demo-visualvm.jar
```

En VisualVM aparecerá el proceso bajo el nodo **Local** con el nombre `Demo-Memory-Leak`.

## Ejecutar con JMX habilitado (monitoreo remoto o túnel SSH)

```bash
java \
  -Xmx256m \
  -Dvisualvm.display.name="Demo-Memory-Leak" \
  -Dcom.sun.management.jmxremote \
  -Dcom.sun.management.jmxremote.port=9010 \
  -Dcom.sun.management.jmxremote.rmi.port=9010 \
  -Dcom.sun.management.jmxremote.local.only=false \
  -Dcom.sun.management.jmxremote.authenticate=false \
  -Dcom.sun.management.jmxremote.ssl=false \
  -Djava.rmi.server.hostname=127.0.0.1 \
  -jar target/demo-visualvm.jar
```

En VisualVM: clic derecho sobre **Local** (o **Remote**) → **Add JMX Connection...** → `127.0.0.1:9010` (o la IP de tu servidor).

> **Nota de seguridad:** desactivar `authenticate` y `ssl` es únicamente para desarrollo, pruebas locales o a través de un túnel SSH (`ssh -L 9010:localhost:9010 usuario@servidor`). Nunca expongas un puerto JMX sin autenticación a internet.

## Endpoints disponibles

| Método | Ruta | Descripción |
| :--- | :--- | :--- |
| `GET` | `/sano` | Crea 50 instancias temporales de `ObjetoEnMemoria` (~50 MB) que el GC recolecta al terminar la petición (**serrucho sano**). |
| `GET` | `/leak` | Agrega 20 instancias de `ObjetoEnMemoria` (~20 MB) a la lista estática `LISTA_CON_LEAK` que nunca se limpia (**escalera / Memory Leak**). |
| `GET` | `/db/consulta` | Ejecuta una consulta rápida contra H2 usando el pool `PoolPrincipalDB`. |
| `GET` | `/db/lenta?segundos=5` | Mantiene una conexión activa del pool durante `N` segundos (máximo 30) para observar `ActiveConnections`, `IdleConnections` y `ThreadsAwaitingConnection` en MBeans. |

## Pruebas rápidas paso a paso

### 1. Ver el "serrucho" sano del Garbage Collector

Abre la pestaña **Monitor** en VisualVM y ejecuta varias peticiones a `/sano`:

```bash
for i in {1..10}; do
  curl -s http://localhost:8080/sano && echo ""
  sleep 1
done
```

Verás que el **Used Heap** sube y baja limpiamente cada vez que entra el GC.

### 2. Provocar el Memory Leak y cazarlo con Sampler / Heap Dump

Ahora manda varias peticiones a `/leak`:

```bash
for i in {1..6}; do
  curl -s http://localhost:8080/leak && echo ""
  sleep 1
done
```

Observa en VisualVM:
1. **Monitor:** la gráfica sube en escalera de ~20 MB en ~20 MB y al presionar **Perform GC** el piso ya no baja.
2. **Sampler → Memory:** filtra por `ObjetoEnMemoria` (o `com.perales`) para ver `Live Objects` y `Live Bytes` en tiempo real, y usa **Snapshot** para comparar dos momentos distintos.
3. **Heap Dump:** haz clic en **Heap Dump**, ve a **Classes / Objects**, filtra `ObjetoEnMemoria`, pulsa **Compute Retained Sizes** y en una instancia usa **Show Nearest GC Root** para llegar directo a `MemoriaController.LISTA_CON_LEAK`.

### 3. Monitorear HikariCP y Spring Boot en la pestaña MBeans

1. En VisualVM instala el plugin **VisualVM-MBeans** (y opcionalmente **VisualVM-GC**) desde **Tools → Plugins → Available Plugins**.
2. Abre la pestaña **MBeans** del proceso y revisa:
   - `com.zaxxer.hikari` → `Pool (PoolPrincipalDB)` y `PoolConfig (PoolPrincipalDB)`
   - `org.springframework.boot` → `Endpoint` (`Health`, `Env`, `Loggers`, `Beans`, etc.)
3. Para ver moverse `ActiveConnections` y `ThreadsAwaitingConnection` (el pool tiene `maximum-pool-size=5`), lanza 7 peticiones concurrentes:
   ```bash
   for i in {1..7}; do
     curl -s "http://localhost:8080/db/lenta?segundos=8" &
   done
   wait
   ```

## Estructura del proyecto

```text
.
├── pom.xml
└── src
    ├── main
    │   ├── java/com/perales/visualvm
    │   │   ├── DemoVisualVmApplication.java
    │   │   ├── controller
    │   │   │   ├── DatabaseController.java
    │   │   │   └── MemoriaController.java
    │   │   └── model
    │   │       └── ObjetoEnMemoria.java
    │   └── resources
    │       └── application.properties
    └── test
        └── java/com/perales/visualvm
            └── DemoVisualVmApplicationTests.java
```
