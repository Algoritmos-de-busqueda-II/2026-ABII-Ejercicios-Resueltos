# Algoritmos de Búsqueda II — Ejercicios resueltos

Código que resuelve los ejercicios propuestos de la asignatura **Algoritmos de Búsqueda II**:

| Ejercicio | Tema | Paquete |
|---|---|---|
| Mínimo de una función bidimensional con PSO | 9. Optimización por enjambre de partículas | `es.urjc.abii.pso` |
| Problema del viajante (TSP) con 5 ciudades con ACO | 10. Optimización por colonia de hormigas | `es.urjc.abii.aco.tsp` |
| Mochila 0/1 con 5 productos con ACO | 10. Optimización por colonia de hormigas | `es.urjc.abii.aco.mochila` |
| Regresión simbólica con programación genética | 13. Programación genética | `es.urjc.abii.gp` |

Cada programa hace dos cosas:

1. **Reproduce la traza calculada a mano** en el documento de soluciones (*Ejercicios resueltos — Algoritmos de Búsqueda II*, https://hdl.handle.net/10115/544177). Usa los mismos datos, los mismos parámetros y los mismos números aleatorios declarados, e imprime todas las tablas intermedias. Así el alumnado puede comprobar cada paso.
2. **Ejecuta el algoritmo completo** con una semilla fija y muestra la evolución de la mejor solución. También prueba con 10 semillas para ver la variabilidad.

- **Autores:** Sergio Cavero Díaz, José Manuel Colmenar Verdugo, Eduardo García Pardo, Javier Yuste Moure <!-- [REVISAR] -->
- **Fecha:** diciembre de 2026
- **Asignatura:** Algoritmos de Búsqueda II
- **Titulación:** Grado en Inteligencia Artificial, Universidad Rey Juan Carlos
- **Depósito:** BURJC Digital (https://burjcdigital.urjc.es), handle https://hdl.handle.net/10115/544177, y Software Heritage
- **Licencia:** MIT (véase [LICENSE](LICENSE))

*Material docente en abierto de la Universidad Rey Juan Carlos.*

## Requisitos

- Java 17 o superior.
- Maven 3.8 o superior.

No hay dependencias externas.

## Compilar

```bash
mvn -q package
```

Se genera `target/ejercicios-resueltos.jar`.

## Ejecutar

```bash
java -jar target/ejercicios-resueltos.jar pso       # Tema 9: PSO, función 2D
java -jar target/ejercicios-resueltos.jar tsp       # Tema 10: ACO, TSP de 5 ciudades
java -jar target/ejercicios-resueltos.jar mochila   # Tema 10: ACO, mochila 0/1
java -jar target/ejercicios-resueltos.jar gp        # Tema 13: GP, regresión simbólica
java -jar target/ejercicios-resueltos.jar todos     # los cuatro seguidos
```

También puede lanzarse cada ejercicio directamente por su clase, por ejemplo
`java -cp target/classes es.urjc.abii.pso.EjercicioPso`.

## Estructura

```
src/main/java/es/urjc/abii/
├── Main.java                      selector de ejercicio
├── comun/                         utilidades compartidas
│   ├── FuenteAleatoria.java       interfaz de números aleatorios
│   ├── AleatorioSemilla.java      java.util.Random con semilla
│   ├── AleatorioFijo.java         lista de números declarada (trazas a mano)
│   ├── Ruleta.java                selección por ruleta
│   └── Formato.java               salida con coma decimal
├── pso/
│   ├── Funcion2D.java             f(x,y) en [0,5]^2
│   ├── Pso.java                   actualización de velocidad y posición, pBest y gBest
│   └── EjercicioPso.java          traza (3 partículas, 2 iteraciones) y ejecución completa
├── aco/tsp/
│   ├── InstanciaTsp.java          coordenadas, distancias y visibilidad
│   ├── AntSystemTsp.java          construcción de rutas y actualización de feromonas
│   └── EjercicioTsp.java          traza (3 hormigas), ejecución completa y enumeración
├── aco/mochila/
│   ├── InstanciaMochila.java      lectura de la instancia con el formato del enunciado
│   ├── AcoMochila.java            construcción factible y feromona por producto
│   └── EjercicioMochila.java      traza (2 iteraciones), ejecución completa y fuerza bruta
└── gp/
    ├── Nodo.java                  árbol de expresión (F = {+, -, *, sin, cos}, T = Z ∪ {x})
    ├── Evaluacion.java            datos, ECM y hits
    ├── Operadores.java            full, grow, cruce y mutación de subárboles, torneo
    ├── ProgramacionGenetica.java  bucle generacional con elitismo
    └── EjercicioGp.java           traza (2 generaciones) y ejecución completa
```

## Parámetros utilizados

| Ejercicio | Traza a mano | Ejecución completa |
|---|---|---|
| PSO | 3 partículas, 2 iteraciones, w = c1 = c2 = 0,5, sin límite de velocidad | 10 partículas, 100 iteraciones, w = c1 = c2 = 0,5, vMax = 1, pared absorbente, semilla 1 |
| TSP | 3 hormigas desde C1, C3 y C5, 1 iteración | 10 hormigas, 100 iteraciones, semilla 1 |
| Mochila | 3 hormigas, 2 iteraciones | 10 hormigas, 100 iteraciones, semilla 1 |
| GP | 6 árboles (Dmax = 2), 2 generaciones con operaciones declaradas | población 1000, ramped half-and-half (2 a 6), torneo 3, p_cruce 0,9, profundidad máxima 10, 50 000 evaluaciones o 10 hits, semilla 1 |

En los dos problemas de ACO: α = 1, β = 2, ρ = 0,1 (evaporación del 10 %) y τ0 = 1. En el TSP, Q = 100; en la mochila, el depósito es V/Q con Q = 30, la suma de los valores.

## Uso de inteligencia artificial

Este código se ha generado con ayuda de Claude, un modelo de inteligencia artificial de Anthropic, y ha sido revisado por los autores. <!-- [REVISAR] -->
Los resultados de cada programa se han contrastado con los cálculos del documento de soluciones.
