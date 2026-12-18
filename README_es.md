# GitToolBox Lite

Idioma: [简体中文](README.md) | [繁體中文](README_zh_TW.md) | [English](README_EN.md) | [日本語](README_ja.md) | [한국어](README_ko.md) | [Русский](README_ru.md) | [Español](README_es.md) | [Português](README_pt.md)

Un complemento ligero de Git para IntelliJ IDEA, inspirado en las funciones principales de [GitToolBox](https://plugins.jetbrains.com/plugin/7499-gittoolbox) y diseñado para instalación sin conexión. La interfaz admite inglés, chino simplificado, chino tradicional, japonés, coreano, ruso, español y portugués.

## Instalación sin conexión

Paquete: `GitToolBoxLite-1.3.0.zip` (SHA-256: `c380005c4c3827364cdcc8fe68e2e057ccd2b901449dadc452213a94bc57f152`)

1. Abra IntelliJ IDEA y vaya a **Settings / Preferences → Plugins**.
2. Haga clic en el icono de engranaje de la barra de herramientas de Plugins → **Install Plugin from Disk...**.
3. Seleccione `GitToolBoxLite-1.3.0.zip` y haga clic en **OK**.
4. Reinicie el IDE cuando se le solicite.

Requisitos:

- IntelliJ IDEA **2026.2 – 2026.3.x** (`since-build = 262`, `until-build = 263.*`; compilado, verificado y probado en IntelliJ IDEA Ultimate 2026.2.2 / build 262.10315.125 y 2026.3.1 / build 263.8311.190 con JDK 25).
- El complemento **Git** integrado debe estar habilitado.
- El cliente de línea de comandos `git` debe estar instalado (se usa primero la ruta de Git configurada en IDEA; si no se encuentra, el `git` del PATH).

### Aviso tras la primera instalación en 2026.3 (no es un fallo de instalación)

En IntelliJ IDEA 2026.3, después de instalar un complemento desde disco, el IDE muestra una notificación única:

> Cannot update plugin — Unable to identify where GitToolBox Lite was installed from. Choose where it came from to receive updates.

Se trata del nuevo aviso de «origen de actualizaciones» introducido en 2026.3: **no significa que la instalación haya fallado**. El complemento ya está cargado y funcionando. Puede gestionarlo de cualquiera de estas formas:

- Haga clic en **Choose where to get updates from** en la notificación y complete el asistente (si lo usa sin conexión, puede ignorarla o cerrarla).
- O ejecute **Help → Find Action → Registry...**, desmarque `platform.enable.plugin.update.source.feature` y reinicie el IDE.

### Coexistencia con el GitToolBox oficial

Desde la versión 1.0.1, todos los ID de grupos de acciones, página de configuración, widget de la barra de estado y grupos de notificaciones usan el prefijo `LocalGitToolBox.*`. Esto corrige el conflicto de ID del grupo de acciones `GitToolBox.Menu` con el complemento oficial GitToolBox (`zielu.gittoolbox`), que provocaba una `PluginException` en 2026.3. Ambos complementos pueden instalarse y iniciarse juntos, pero sus funciones se solapan (barra de estado, blame en línea, colores y decoración de rama en la vista Project). Desactive uno si no necesita ambos para evitar la duplicación en la interfaz.

## Funciones

### 1. Blame en línea en el editor

Al final de la línea donde está el cursor se muestran en cursiva gris los datos del último commit de esa línea, por ejemplo:

```
Alice, 1 year ago • Initial commit
```

- Se actualiza al mover el cursor; se refresca al cambiar de archivo, guardar cambios, cambiar de rama o hacer commit.
- Los cambios sin confirmar se muestran como `You, just now • Uncommitted changes` (en la interfaz en español: `Tú, ahora mismo • Cambios sin confirmar`).
- Se pueden activar o desactivar por separado autor, fecha y mensaje del commit, además del formato de tiempo relativo/absoluto y la longitud máxima del mensaje.

### 2. Widget de la barra de estado

La barra de estado muestra el repositorio activo y la información de la línea actual, por ejemplo:

```
Git: main ↑1 ● | Bob, 1 day ago • Add greeting helper and demo output
```

- Nombre de la rama, recuentos ahead ↑ / behind ↓ y `●` cuando el árbol de trabajo tiene cambios.
- Después de la barra vertical: resumen de blame de la línea del cursor.
- La información emergente muestra: rama upstream, ahead/behind, archivos modificados, último commit y blame de la línea actual.
- Al hacer clic en el widget se abre un panel rápido con:
  - Rama, upstream, ahead/behind, archivos modificados, último commit y blame de la línea actual
  - Botones `Fetch` / `Pull` / `Push` / `Blame` / `Log` / `Settings`
  - Interruptor `Show inline blame`

### 3. Menú Tools

En **Tools → GitToolBox**:

- **Fetch All Repositories**: ejecuta `git fetch --all --prune` en todos los repositorios del proyecto
- **Pull**: ejecuta `git pull` en el repositorio actual
- **Push**: ejecuta `git push` en el repositorio actual
- **Show File Blame**: diálogo en tabla con el blame línea a línea del archivo actual (línea, autor, fecha, commit, resumen, línea de código)
- **Show Repository Log**: diálogo de texto con el grafo de commits recientes (`git log --graph --decorate --oneline --all`)
- **Inline Blame**: activa o desactiva el blame en línea
- **Settings...**: abre la configuración del complemento

### 4. Rama y estado de push/pull en la vista Project

El nodo raíz del proyecto (y cualquier nodo de directorio que sea la raíz de un repositorio Git) en el árbol Project muestra la rama actual, los commits por enviar, las actualizaciones por recibir y la marca de cambios del árbol de trabajo, por ejemplo:

```
sample-repo  main ↑1 ↓1 ●
```

- Nombre de rama en naranja y negrita (con HEAD separado se muestra el commit corto con `(detached)`).
- `↑N`: commits por delante del upstream (por enviar); se muestra en gris cuando es 0.
- `↓N`: commits por detrás del upstream (actualizaciones por recibir); se muestra en gris cuando es 0.
- `●`: se muestra cuando el árbol de trabajo tiene cambios sin confirmar.
- La información emergente muestra rama, upstream, To push (por enviar), Updates to pull (actualizaciones por recibir) y archivos modificados.
- Se actualiza automáticamente tras fetch / pull / push / cambio de rama / commit.
- Se puede activar o desactivar por separado en la configuración.

### 5. Colores de estado de archivos en la vista Project

Los nombres de archivo en la vista Project se colorean según el estado del árbol de trabajo de Git:

| Estado | Color |
| --- | --- |
| Modified | Azul |
| Added | Verde |
| Untracked | Marrón amarillento |
| Deleted | Gris |
| Renamed | Verde azulado |
| Conflict | Rojo |

### 6. Internacionalización (i18n)

- Todos los textos de la interfaz están en paquetes de recursos:
  - `src/main/resources/messages/GitToolBoxBundle.properties` (inglés por defecto)
  - `GitToolBoxBundle_zh_CN.properties` (chino simplificado)
  - `GitToolBoxBundle_zh_TW.properties` (chino tradicional)
  - `GitToolBoxBundle_ja.properties` (japonés)
  - `GitToolBoxBundle_ko.properties` (coreano)
  - `GitToolBoxBundle_ru.properties` (ruso)
  - `GitToolBoxBundle_es.properties` (español)
  - `GitToolBoxBundle_pt.properties` (portugués)
- Cobertura: acciones y descripciones del menú Tools, página de configuración, widget de la barra de estado y su información emergente, panel rápido, diálogos Blame / Log, notificaciones, información emergente de la vista Project, tiempo relativo (just now / x minutes ago, etc.) y errores de comandos git.
- Sigue automáticamente el idioma del IDE: IDE en inglés muestra inglés, IDE en chino simplificado (`zh-CN`) muestra chino simplificado, IDE en chino tradicional (`zh-TW`) muestra chino tradicional, y lo mismo para japonés (`ja`), coreano (`ko`), ruso (`ru`), español (`es`) y portugués (`pt` / `pt-BR`). Para añadir un idioma basta con crear el archivo `GitToolBoxBundle_<locale>.properties`.

### 7. Página de configuración

Ruta: **Settings → Tools → GitToolBox Lite** (o Tools → GitToolBox → Settings...). Se guarda por proyecto.

- Activar / desactivar el blame en línea
- Mostrar autor / fecha / mensaje del commit
- Usar tiempo relativo y patrón de fecha absoluta (patrón `java.time`, por defecto `yyyy-MM-dd HH:mm`)
- Longitud máxima del mensaje de commit (0 = sin límite, por defecto 100)
- Interruptor de colores por estado de Git en la vista Project
- Interruptor de rama y ahead/behind en la vista Project
- Interruptor e intervalo de fetch automático en segundo plano (minutos, desactivado por defecto; al activarlo ejecuta `git fetch --all --prune` en cada repositorio con ese intervalo)

## Notas de implementación

- ID del complemento: `com.local.gittoolbox`
- Estructura del código:
  - `core/`: ejecución de git y análisis de salida porcelain (blame, status, log, last commit), servicios de caché, servicio de fetch automático
  - `ui/`: renderizado del blame en línea, widget de la barra de estado, panel emergente, diálogos Blame/Log, decorador de la vista Project
  - `settings/`: configuración persistente y página de configuración
  - `actions/`: acciones de menú
  - `GitToolBoxBundle.java`: punto de entrada de los paquetes de recursos basado en `DynamicBundle` de IntelliJ
- Sin dependencias de terceros; solo se invoca el `git` local. Todas las llamadas a git establecen `GIT_TERMINAL_PROMPT=0` para evitar quedarse en autenticaciones interactivas; la autenticación de Pull/Push debe configurarse de antemano mediante credential helper o claves SSH.
- La carga de blame / estado se ejecuta en hilos en segundo plano con caché y se invalida automáticamente al cambiar el repositorio, guardar archivos o cambiar el directorio `.git`.

## Compilación y pruebas

Requiere JDK 25 (el bytecode de la plataforma de IDEA 2026.2/2026.3 es Java 25), Gradle 9.5.1 e IntelliJ Platform Gradle Plugin 2.20.1.

```bash
# Ejecutar pruebas unitarias e integración con repositorios git reales (22 pruebas, incluidas consistencia de recursos e i18n)
gradle test

# Compilar el paquete sin conexión build/distributions/GitToolBoxLite-1.3.0.zip (plataforma destino IU 2026.3.1)
gradle buildPlugin

# Verificar compatibilidad con IU-2026.3.1 e IU-2026.2.2 con JetBrains Plugin Verifier
gradle verifyPlugin
```

Resultados de pruebas y verificación:

- Las 22 pruebas unitarias / de integración pasan (análisis de blame, formato de fecha, análisis de status, pruebas de extremo a extremo con repositorios git reales, consistencia de claves y traducciones de los 8 paquetes de idioma, etc.).
- JetBrains Plugin Verifier: **Compatible** en `IU-263.8311.190` (2026.3.1) y `IU-262.10315.125` (2026.2.2), sin usos de API obsoleta (deprecated).
- IntelliJ IDEA 2026.3.1 real (entorno aislado): el paquete 1.3.0 se carga correctamente en un entorno aislado real de IntelliJ IDEA 2026.3.1 (junto con el GitToolBox oficial 600.3.9) sin errores del complemento; la interfaz en chino simplificado (barra de estado `1 小时前`, vista Project `sample-repo main ↑1 ↓1 ●`) se verificó con capturas en 1.2.0, y la carga de los paquetes de los nuevos idiomas está cubierta por pruebas unitarias.

## Limitaciones conocidas

- El blame en línea se dibuja al final de la línea; en líneas largas con un área visible estrecha, el texto final puede recortarse en el borde derecho del editor.
- Los cambios sin guardar del editor no se reflejan en los números de línea del blame hasta guardar (se refresca tras guardar).
- Pull / Push son comandos no interactivos y no muestran diálogos de credenciales.
- La información de rama de la vista Project se muestra en el nodo raíz del proyecto (y en los nodos de directorio que son raíz de repositorio); en proyectos con varios repositorios, los repositorios anidados se muestran en su directorio raíz.
- Compilado y verificado solo para IntelliJ IDEA 2026.2 / 2026.3 (build 262 / 263); versiones anteriores o posteriores no están verificadas.
