# PR1 — Diseño de Estructuras de Datos (UOC)

**Asignatura:** Diseño de Estructuras de Datos  
**Práctica:** PR1 — Otoño 2026  
**Entrega:** Individual  
**Peso:** 10% de la nota final  
**Entrega en:** Registro de actividades (un único ZIP)
**Estudiante:** Marco Russo
**Email:** mrussorb@uoc.edu

---

## Objetivos

- Asegurar que dispones de las herramientas necesarias para la PR2 y la PR3.
- Realizar una implementación básica para refrescar la programación en Java y la orientación a objetos (OO).

### Observaciones importantes

- La PR1 se resuelve de forma **individual**.
- **NO** está permitido utilizar las **Colecciones de Java**; se deben usar los TADs de la librería de la asignatura (`DSLib-x.y.z.jar`).
- **NO** está permitido el uso de herramientas de inteligencia artificial.
- Consultas de instalación/configuración → Aula de Laboratorio Java.
- Dudas sobre TADs → Aula de teoría.

---

## Primera Parte (30%) — Configuración del entorno

### Requisitos previos

- IntelliJ IDEA **Community Edition**.
- **JDK 16 o superior** (recomendado JDK 17 LTS).

### Opciones de importación

**Opción A — Desde ZIP:**
1. Descomprimir `DS_PR1.zip`.
2. `File > New > Project from Existing Sources...`
3. Seleccionar el directorio descomprimido.
4. Marcar **Maven** como modelo de importación.
5. Pulsar **Trust Project**.

**Opción B — Clonar repositorio Git:**
1. `Get from VCS`.
2. URL: `https://eimtgit.uoc.edu/DS/DS_PR1.git`
3. Clonar.
4. Pulsar **Trust Project**.

### Estructura del proyecto

```
src/main/java/** → Clases principales
src/test/java/** → Pruebas unitarias
pom.xml → Definición del proyecto Maven
lib/DSLib-x.y.z.jar → Biblioteca de TADs de la asignatura
```

### Tareas

1. Importar el proyecto correctamente.
2. Compilar (`Build > Build Project`).
3. Ejecutar los tests (`mvn clean test` o clic derecho → `Run 'All Tests'`).
4. Debe finalizar con **`Process finished with exit code 0`** y tests en verde.

### Evidencias recomendadas (PDF)

- Versión de IntelliJ Community.
- Proceso de importación.
- Pantalla `Trust Project`.
- Estructura del proyecto en IntelliJ.
- Ejecución de tests con resultado exitoso.

---

## Segunda Parte (30%) — Pila y cola con enteros

### Enunciado

Modificar el proyecto base `DS_PR1` para que las estructuras de **pila** y **cola** trabajen con **números enteros** (`Integer`) en lugar de caracteres alfanuméricos (`Character`).

### Requisitos

- La inserción de valores debe realizarse en la **clase de test**.
- Se recomienda implementar la función en una **clase auxiliar**.
- Mantener el uso de los TADs de la asignatura (no usar Colecciones de Java).

### Pasos

1. Buscar todas las referencias a `Character` en `src/main/java` y `src/test/java`.
2. Cambiar el tipo genérico `Character` → `Integer` en:
   - Clases principales (`PR1Stack`, `PR1Queue`, etc.).
   - Clases de test (`PR1StackTest`, `PR1QueueTest`).
3. Actualizar los tests para insertar enteros.
4. Implementar la función pedida en una clase auxiliar.
5. Ejecutar `mvn clean test` y verificar que todo pasa.

### Entregable 2

- Fichero comprimido (ZIP) con el **código fuente modificado**.
- **Sin** archivos `.class` ni carpetas `target/` o `out/`.
- Mantener la estructura del proyecto.

---

## Tercera Parte (35%) — Snake con TADs

### Contexto

El clásico **Snake** (origen: *Blockade*, 1976; popularizado por Nokia en 1997). Consiste en controlar una serpiente que come objetos para crecer, sin chocar contra paredes ni contra su propia cola.

### Base del juego

- Matriz bidimensional de **10 × 10** de caracteres (`char[][]`):
  - Alimento: `@`
  - Serpiente: `S`
  - Espacio vacío: `.`
- La serpiente se representa como una **lista de posiciones**.
- El cálculo del siguiente estado depende de la acción:

| Acción | Delta     |
|--------|-----------|
| UP     | {x:0, y:-1} |
| DOWN   | {x:0, y:1}  |
| LEFT   | {x:-1, y:0} |
| RIGHT  | {x:1, y:0}  |

- Al moverse:
  1. Se crea un nuevo elemento como nueva cabeza (posición = cabeza anterior + delta).
  2. Se elimina el último elemento (la cola).
  3. Si la nueva cabeza coincide con la comida, **no** se elimina la cola (la serpiente crece).
- Detectar colisiones con las dimensiones de la matriz.

### Herramientas del juego

- Añadir una **cola** que actúe como log de auditoría, registrando todas las acciones del usuario.

Ejemplo de log:

```
Punto de inicio: {5,5}
RIGHT
RIGHT
RIGHT
EAT
RIGHT
COLLISION
```


### Requisitos técnicos

- La serpiente se debe implementar con el TAD **`LinkedList`** (`edu.uoc.ds.adt.sequential.LinkedList`).
  - Revisar `LinkedListTest` (operaciones `insertEnd`, `insertBeginning`, `deleteLast`, `peekFirst`, `peekLast`).
- El log de auditoría se debe implementar con **`QueueArrayList`**.
- **NO** se pide implementar interfaz de usuario.
- **NO** usar Colecciones de Java.

### Entregable 3

- Fichero comprimido (ZIP) con el código fuente modificado.

### Entregable 3 bis (opcional)

- Enlace a repositorio **PRIVADO** de Git (GitHub, GitLab o Bitbucket) con el proyecto publicado.
- Captura de pantalla de la interfaz web del repositorio.

---

## Formato de entrega

Un único fichero **ZIP** mediante el registro de actividades, que incluya:

1. **PDF** con la solución y las capturas requeridas.
   - Nombre en cada página (pie de página).
   - Páginas numeradas.
   - No copiar el enunciado.
2. **ZIP** con la implementación de la Segunda Parte.
   - Solo código fuente (sin `.class`, sin `target/`).
   - Mantener la estructura del proyecto.
3. **ZIP** con la implementación de la Tercera Parte.
   - Mismas indicaciones que el punto anterior.

---

## Restricciones globales

- ❌ No usar **Colecciones de Java**.
- ❌ No usar **herramientas de IA**.
- ✅ Usar los **TADs de la librería** de la asignatura (`DSLib-x.y.z.jar`).
- ✅ Entrega **individual**.



