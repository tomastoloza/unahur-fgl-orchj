# OrchJ: Orquestador de Agentes en Java

El proyecto final de la cursada consiste en realizar las siguientes etapas:

## 1. Definir y describir un lenguaje de programación

OrchJ es un lenguaje de dominio específico (DSL) diseñado para coordinar y dirigir flujos de trabajo entre múltiples agentes de Inteligencia Artificial.
Construido sobre el ecosistema de Java, este lenguaje permite definir de manera declarativa qué agentes participan en un proceso, qué tareas deben ejecutar y cómo se estructuran las dependencias lógicas entre ellas.
El propósito de OrchJ es abstraer la complejidad de la orquestación de sistemas multi-agente. 
Al utilizar una sintaxis clara, estructurada y en español, busca facilitar la creación de procesos automatizados donde varios modelos de lenguaje colaboran de forma secuencial o condicional para resolver problemas complejos.

## 2. Implementar el scanner

Se utilizaron Expresiones Regulares (ER) en JFlex (`orchj.jflex`) para especificar los patrones. Internamente, la herramienta convierte estas ER en Autómatas Finitos (AF) capaces de tokenizar eficientemente la entrada. El scanner identifica y agrupa los caracteres en los siguientes componentes léxicos (tokens):

- Palabras Reservadas: `agente`, `tarea`, `flujo`, `si`, `sino`, `responsable`, `prompt`, `modelo`, `rol`.
- Identificadores (Variables): Usados para nombres de agentes, tareas y propiedades. Patrón: `[a-zA-Z_][a-zA-Z0-9_]*`.
- Textos (Cadenas): Usados para los mensajes de los prompts y valores. Patrón: `\"[^\"]*\"`.
- Símbolos y Operadores: `->`, `{`, `}`, `(`, `)`, `.`, `:`, `+`.
- Elementos a Ignorar: Espacios en blanco, tabulaciones (`\t`), retornos de carro (`\r`) y saltos de línea (`\n`).

## 3. Implementar el parser

El lenguaje fue modelado utilizando una Gramática Independiente del Contexto (GIC) definida en CUP (`orchj.cup`). Las reglas BNF capturaron la estructura de bloques anidados y la recursividad. El motor de CUP opera como un Analizador Sintáctico Ascendente (ASA o LR).
¿Por qué un ASA y no un ASD? Desde lo práctico, el uso de CUP (un generador LALR) induce directamente a utilizar esta estrategia. Desde lo teórico, los analizadores ascendentes poseen un mayor poder de expresión que los descendentes (LL) y soportan recursividad por izquierda de forma nativa, además de detectar errores más temprano (Fail-fast).

## 4. Implementar las acciones semánticas

A través de Acciones Semánticas incrustadas en el archivo de CUP, fuimos capaces de instanciar nuestro propio Árbol de Sintaxis Abstracta (AST) en Java. Emulamos el comportamiento de una Tabla de Símbolos dentro del SemanticValidator, lo que nos permitió validar la semántica y existencia de declaraciones antes de su ejecución.

Reglas semánticas implementadas:
- agente: Registra un nuevo participante en la Tabla de Símbolos.
- tarea: Verifica que el agente asignado en responsable haya sido declarado previamente.
- flujo: Verifica que las tareas enlazadas existan previamente.

## 5. Diseñar casos de prueba automatizados

La automatización de pruebas se logró utilizando el framework JUnit. Se crearon tests unitarios que capturan exitosamente el comportamiento esperado en programas válidos y validan el rechazo temprano (Fail-fast) lanzando excepciones `SemanticException` ante errores léxicos, sintácticos o semánticos en casos inválidos.

## 6. Elaborar conclusiones

La implementación del lenguaje OrchJ sirvió principalmente como un ejercicio académico y práctico para comprender a fondo los fundamentos teóricos y prácticos de la construcción de compiladores e intérpretes:
- Entendimiento de Scanner y Parser: Se profundizó en cómo un analizador léxico (scanner con JFlex) descompone el flujo de caracteres en tokens y cómo un analizador sintáctico (parser con CUP) valida la estructura gramatical mediante un algoritmo ascendente LALR, asimilando de forma práctica los conceptos de gramáticas y autómatas de la materia.
- Definición del Lenguaje y Cumplimiento de Requisitos: El diseño y la especificación del DSL OrchJ se estructuraron de manera tal que cumplen cabalmente con los requisitos académicos del trabajo práctico de la materia, logrando consolidar el flujo completo de traducción (fases de análisis léxico, sintáctico y semántico).
- Acciones Semánticas y Objetivo del Lenguaje: El objetivo fundamental de OrchJ se consolida a través de sus acciones semánticas. En lugar de limitarse al análisis pasivo del código, el parser aprovecha estas acciones para construir un AST e implementar una Tabla de Símbolos.

---

# Anexo

## Características Adicionales

- Declaración de Agentes: Permite registrar roles.
- Asignación de Tareas: Creación de prompts hacia agentes.
- Control de Flujo: Define orden de ejecución.
- Toma de Decisiones: Soporta estructuras condicionales (si/sino).
- Interacciones Uniformes: Input/Output delegados a Agentes de Sistema.

## Etimología
El nombre surge de la combinación de Orchestrator (Orquestador) y la letra J (Java, JFlex, CUP).

## Ejecución del Entorno Dinámico (OrchJ Studio)

El proyecto cuenta con un entorno gráfico donde puedes programar y validar el lenguaje en tiempo real. 

Para iniciarlo, necesitas abrir dos terminales:

1. Correr el Backend API:
```bash
mvn clean compile
mvn exec:java -Dexec.mainClass="unahur.orchj.server.OrchjServer"
```

2. Correr el Frontend (Vite + React):
```bash
cd frontend
npm install
npm run dev
```

Una vez que ambos estén corriendo, abre http://localhost:5173 en tu navegador.

## Ejemplos de Programas

### Programa 1 (Válido - OK)
```text
agente Programador {
    rol: "Desarrollador"
}
agente Revisor {
    rol: "Analista QA"
}

tarea EscribirCodigo {
    responsable: Programador
    prompt: "Crea una calculadora"
}
tarea RevisarCodigo {
    responsable: Revisor
    prompt: "Verifica la seguridad del código"
}

flujo Principal {
    EscribirCodigo -> RevisarCodigo
}
```

### Programa 2 (Error Sintáctico)
Falta la llave de cierre.
```text
agente Programador {
    rol: "Dev"

tarea EscribirCodigo(Programador, "Crear app")
```

### Programa 3 (Error Semántico)
El agente `QA` no fue declarado.
```text
tarea HacerTests {
    responsable: QA
    prompt: "Escribe tests unitarios"
}
```