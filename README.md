# Developer – File System (OO, In‑Memory)

> Implementación de un **file system en memoria**, estilo Linux, orientado a objetos y con separación en capas (MVC + fachada **Comandos**). **No usa** el filesystem real del SO: no hay `java.io.*` ni `java.nio.*`.

## Objetivo
Modelar un árbol de directorios/archivos totalmente en memoria y exponer los comandos mínimos:
- `cd(dirName)`
- `touch(fileName)`
- `ls()`
- `mkdir(dirName)`
- `pwd()`
- `rm(dirNameOrFile)` *(extra)*
- **BONUS**: aceptar **rutas completas/relativas** en `cd`, `touch`, `mkdir`, `rm` (p. ej.: `/home/files/a.txt`, `../..`).

---

## Supuestos y decisiones de diseño

- **In‑memory**: no se crean archivos/carpetas reales. Todo es estructura de datos Java (Map/List/Deque).
- **Modelo de árbol**:
  - `FsNode` (abstracta) → `Directory` y `FileNode`.
  - Cada `Directory` mantiene un `Map<String, FsNode>` para sus hijos.
  - El root tiene `name=""` y `parent=null`; su `path()` es `/`.
- **Resolución de rutas**: soporta **absolutas** y **relativas**, con `.` y `..` y múltiples `/` consecutivos.
- **mkdir “-p”**: `mkdir("/a/b/c")` **crea intermedios** si no existen (comportamiento tipo `mkdir -p`).
- **touch**: requiere que el **directorio padre exista** (si no, lanza error). Esto emula Linux.
- **rm**: elimina archivos o **directorios recursivamente** (tipo `rm -r`). Se documenta explícitamente.
- **ls**: devuelve lista de **nombres** del directorio actual, primero **directorios** y luego **archivos** (orden alfabético simple).
- **Errores**: excepciones del dominio con mensajes claros:
  - `PathNotFound`, `NotADirectory`, `AlreadyExists`, `FsException`.
- **Independencia de I/O**: **no** se usan clases de Java que toquen disco (`File`, `Files`, `Paths`, streams, etc.).

---

## Arquitectura (MVC + Fachada)

```
org.example.fs
├─ app/Main              → ejemplo de uso / demo
├─ controller/CommandController (opcional) → parsea líneas tipo shell y llama a Comandos
├─ view/ConsoleView (opcional)            → imprime salidas de Controller
├─ model/
│  ├─ FsNode           → base común
│  ├─ Directory        → directorio (Map de hijos)
│  ├─ FileNode         → archivo
│  └─ Exceptions       → FsException, PathNotFound, AlreadyExists, NotADirectory
└─ service/
   ├─ FileSystemService → lógica del dominio (navegación, creación, borrado, rutas)
   └─ Comandos          → **fachada** con la API pedida: cd/touch/ls/mkdir/pwd/rm
```

La clase **`Comandos`** es la API que “expone comandos”; internamente delega en `FileSystemService`, donde vive toda la lógica del árbol y resolución de rutas.

---

## Especificación de comandos

### `cd(dirName)`
- Cambia el directorio actual.
- Acepta rutas **absolutas**, **relativas**, `.` y `..`.
- Lanza `PathNotFound` si la ruta no existe. Lanza `NotADirectory` si el destino es archivo.

### `touch(fileName)`
- Crea un archivo vacío en el **directorio actual** o en el padre indicado en una **ruta absoluta/relativa**.
- Requiere que el **padre exista**. Si ya existe un hijo con ese nombre, `AlreadyExists`.

### `ls()`
- Devuelve `List<String>` con nombres de hijos (directorios primero, luego archivos).

### `mkdir(dirName)`
- Crea un directorio. **Crea intermedios** si no existen (estilo `mkdir -p`).
- Si encuentra un archivo en el camino, `NotADirectory`.

### `pwd()`
- Devuelve la ruta **absoluta** del directorio actual.

### `rm(dirNameOrFile)`
- Borra archivo o directorio de forma **recursiva**.
- Si se borra el directorio donde estaba el `cwd` (o un ancestro), política simple: `cwd` vuelve a `/`.

---

## Demo (Main)

```java
Comandos cmd = new Comandos();

System.out.println(cmd.pwd());           // /
cmd.mkdir("files");
cmd.cd("files");
cmd.touch("hello.txt");
System.out.println(cmd.ls());            // [hello.txt]
cmd.mkdir("documents");
System.out.println(cmd.ls());            // [documents, hello.txt]
cmd.cd("documents");
System.out.println(cmd.pwd());           // /files/documents
cmd.cd("../..");
System.out.println(cmd.pwd());           // /

// BONUS rutas enteras
cmd.mkdir("/home/projects/2025");
cmd.touch("/home/projects/2025/readme.txt");
cmd.cd("/home/projects/2025");
System.out.println(cmd.pwd());           // /home/projects/2025
System.out.println(cmd.ls());            // [readme.txt]
```

---

## Requisitos de entorno

- **JDK** 17 o 21 (probado con 17).
- **Maven** 3.8+.
- IDE recomendado: **IntelliJ IDEA**.

---

## `pom.xml` mínimo (JUnit 5 correcto)

> **Importante:** usá `junit-jupiter` (JUnit 5). No mezcles con `junit:junit` (JUnit 4).

```xml
<properties>
  <maven.compiler.source>17</maven.compiler.source>
  <maven.compiler.target>17</maven.compiler.target>
  <project.build.sourceEncoding>UTF-8</project.build.sourceEncoding>
  <junit.version>5.10.2</junit.version>
</properties>

<dependencies>
  <dependency>
    <groupId>junit</groupId>
    <artifactId>junit</artifactId>
    <version>5.8.1</version>
    <scope>test</scope>
  </dependency>
</dependencies>

<build>
  <plugins>
    <plugin>
      <groupId>org.apache.maven.plugins</groupId>
      <artifactId>maven-surefire-plugin</artifactId>
      <version>3.2.5</version>
      <configuration>
        <useModulePath>false</useModulePath>
      </configuration>
    </plugin>
  </plugins>
</build>
```

> Si tu Maven está en **modo offline**, desactivalo en IntelliJ (panel Maven → “Toggle Offline Mode”). Si hace falta, forzá el repositorio central:
>
> ```xml
> <repositories>
>   <repository>
>     <id>central</id>
>     <url>https://repo1.maven.org/maven2/</url>
>   </repository>
> </repositories>
> ```

---

## Estructura Maven

```
src/
├─ main/java/org/example/fs/
│  ├─ app/Main.java
│  ├─ controller/CommandController.java    
│  ├─ view/ConsoleView.java                
│  ├─ model/{FsNode,Directory,FileNode,Exceptions}.java
│  └─ service/{FileSystemService,Comandos}.java
└─ test/java/
   └─ ComandosTest.java
```

> **Los tests** deben ir en `src/test/java`. Si los ponés en `src/main/java`, IntelliJ no va a resolver los símbolos de JUnit.

---

## Tests (JUnit 5)

### Ejecución

- **IntelliJ**: abrir `ComandosTest` → click derecho → *Run*.
- **Maven** (root del proyecto):
  ```bash
  mvn test
  ```

### Archivo de ejemplo: `src/test/java/org/example/fs/ComandosTest.java`

```java
package org.example.fs;

import org.example.fs.service.Comandos;
import org.example.fs.model.Exceptions.*;
import org.junit.jupiter.api.Test;

import java.util.List;
import static org.junit.jupiter.api.Assertions.*;

class ComandosTest {

  @Test
  void flujoBasico() {
    Comandos c = new Comandos();
    assertEquals("/", c.pwd());

    c.mkdir("files");
    c.cd("files");
    c.touch("hello.txt");
    assertEquals(List.of("hello.txt"), c.ls());

    c.mkdir("documents");
    assertEquals(List.of("documents", "hello.txt"), c.ls());

    c.cd("documents");
    assertEquals("/files/documents", c.pwd());

    c.cd("../..");
    assertEquals("/", c.pwd());
  }

  @Test
  void mkdirConRutasEnteras() {
    Comandos c = new Comandos();
    c.mkdir("/home/projects/2025");
    c.touch("/home/projects/2025/readme.txt");
    c.cd("/home/projects/2025");
    assertEquals("/home/projects/2025", c.pwd());
    assertEquals(List.of("readme.txt"), c.ls());
  }

  @Test
  void erroresBasicos() {
    Comandos c = new Comandos();
    assertThrows(PathNotFound.class, () -> c.cd("/nope"));
    c.mkdir("/x");
    c.touch("/x/a.txt");
    assertThrows(NotADirectory.class, () -> c.cd("/x/a.txt"));
  }
}
```

### Buenas prácticas de testing
- **Arrange‑Act‑Assert**: estructura cada test en preparación, acción y verificación.
- **Casos de borde**:
  - `cd("/")`, `cd(".")`, `cd("..")` desde `/`.
  - `mkdir("a//b///c")` (múltiples `/`).  
  - `touch` sobre ruta con padre inexistente → debe fallar.
  - `rm` de árbol con varios niveles y posterior `cd` a rutas que ya no existen.
- **Nombres descriptivos**: `mkdirCreaIntermedios_cuandoPadreNoExiste()`.

---

## Limitaciones conocidas
- No hay permisos/usuarios ni timestamps reales.
- No hay tamaño de archivos; `FileNode` es “marcador” (placeholder).
- No se implementan `mv`, `cp`, `ln -s` (posibles extensiones).

---

## Extensiones sugeridas
- Permisos POSIX básicos (`rwx`), propietarios y grupos.
- `ls -l` con metadatos simulados.
- Enlaces simbólicos y duros.
- Cuotas/espacio máximo, límites de profundidad.
- `mv`, `cp`, `echo >> file` (contenido simulado).

---

## Troubleshooting
- **“Dependency … not found”**: revisá versión de `junit` (usa `5.8.1`), desactivá *Offline*, ejecutá *Reload All Maven Projects*.
- **“Cannot resolve symbol ‘Test’”**: el archivo de test está en *main* (mover a `src/test/java`) o Maven no descargó dependencias.
- **“Multiple root tags” en `pom.xml`**: quedó pegado dos veces el `<project>`. Dejá uno solo y todo adentro.

---

## Licencia
Uso académico y de entrevista técnica. Podés adaptar el código libremente, citando este proyecto si lo compartís.
