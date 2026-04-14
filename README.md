# orchj - Java Agent Orchestrator Language

- Descripción: OrchJ es un lenguaje de dominio específico (DSL) diseñado para coordinar y dirigir flujos de trabajo
  entre múltiples agentes de Inteligencia Artificial.
- Etimología: El nombre surge de la combinación de "Orchestrator" (o su equivalente en español, Orquestador) y la
  letra "J", en clara referencia a su desarrollo sobre el ecosistema de herramientas de compilación de Java (como JFlex
  y CUP).
- Objetivo: Coordinar el trabajo entre distintos agentes de Inteligencia Artificial.
    - Contamos con agentes que tienen roles específicos.
    - Los agentes ejecutan tareas (prompts) y se pueden conectar en un flujo de trabajo.
- Alcance: Definir un lenguaje simple para crear agentes, asignarles tareas y establecer el orden de ejecución (flujo),
  incluyendo la posibilidad de tomar decisiones.

## Especificaciones

### Léxicas

Se utilizan Expresiones Regulares (ER) o patrones para identificar los componentes básicos (tokens):

- Variables/Identificadores: `Programador`, `Revisor`, `Tarea1`, `Tarea2` (nombres de agentes y tareas).
- Operaciones (Palabras reservadas): `agente`, `tarea`, `ejecutar`, `si`, `sino`.
- Símbolos: `->` (flecha de flujo), `()` (paréntesis), `{}` (llaves), `.` (acceso a propiedades).
- Textos: `"..."` (cadenas de texto para los prompts).

### Sintácticas

Se define la estructura válida de las operaciones:

- `agente(Nombre)` -> Declara la existencia de un agente.
- `tarea(NombreTarea, NombreAgente, "Prompt")` -> Crea una tarea y se la asigna a un agente.
- `ejecutar(TareaA -> TareaB)` -> Establece que la `TareaB` se ejecuta después de la `TareaA`.
- `si (Condicion) { ... } sino { ... }` -> Permite tomar decisiones basadas en el resultado de una tarea.

### Semánticas

Se define el significado y las reglas de validación de las operaciones:

- `agente`: Registra un nuevo participante en el entorno.
- `tarea`: Prepara una instrucción para un agente.
    - Validación: El `NombreAgente` utilizado debe haber sido declarado previamente con la instrucción `agente`.
- `ejecutar`: Arma la cadena de ejecución.
    - Validación: Las tareas enlazadas deben existir previamente. El analizador debe comprobar que no haya ciclos
      infinitos (ej: `A -> B -> A`).

---

## Ejemplos de Programas

### Programa 1 (Válido - OK)

La sintaxis, los componentes léxicos y la semántica son correctos. Los agentes se declaran antes de usarse, y las tareas
antes de ejecutarse.

```text
agente(Programador)
agente(Revisor)

tarea(EscribirCodigo, Programador, "Crea una calculadora")
tarea(RevisarCodigo, Revisor, "Verifica la seguridad del código")

ejecutar(EscribirCodigo -> RevisarCodigo)
```

### Programa 2 (Error Sintáctico)

La estructura no respeta el formato esperado para enlazar tareas. Falta la palabra reservada `ejecutar` y los
paréntesis.

```text
EscribirCodigo -> RevisarCodigo
```

### Programa 3 (Error Semántico)

El agente `QA` no existe en el registro (no fue declarado), por lo tanto no se le puede asignar una tarea.

```text
agente(Programador)
tarea(HacerTests, QA, "Escribe tests unitarios")
```

### Programa 4 (Decisiones y bifurcaciones - OK)

Uso válido de estructuras de control para decidir el flujo basado en el resultado de una tarea anterior.

```text
agente(Analista)
agente(Dev)

tarea(LeerLog, Analista, "Revisa si hay errores en el log")
tarea(FixBug, Dev, "Corrige el error encontrado")
tarea(Aprobar, Analista, "Marca el sistema como estable")

si (LeerLog.tiene_errores) {
    ejecutar(LeerLog -> FixBug)
} sino {
    ejecutar(LeerLog -> Aprobar)
}
```