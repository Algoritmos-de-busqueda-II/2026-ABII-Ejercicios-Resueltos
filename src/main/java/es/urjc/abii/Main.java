package es.urjc.abii;

import es.urjc.abii.aco.mochila.EjercicioMochila;
import es.urjc.abii.aco.tsp.EjercicioTsp;
import es.urjc.abii.gp.EjercicioGp;
import es.urjc.abii.pso.EjercicioPso;

/**
 * Punto de entrada: ejecuta la solución de uno o de todos los ejercicios.
 * Uso: java -jar target/ejercicios-resueltos.jar [pso|tsp|mochila|gp|todos]
 */
public final class Main {

    private Main() {
    }

    public static void main(String[] args) {
        String ejercicio = args.length > 0 ? args[0].toLowerCase() : "todos";
        switch (ejercicio) {
            case "pso" -> EjercicioPso.main(args);
            case "tsp" -> EjercicioTsp.main(args);
            case "mochila" -> EjercicioMochila.main(args);
            case "gp" -> EjercicioGp.main(args);
            case "todos" -> {
                EjercicioPso.main(args);
                EjercicioTsp.main(args);
                EjercicioMochila.main(args);
                EjercicioGp.main(args);
            }
            default -> {
                System.err.println("Ejercicio desconocido: " + ejercicio);
                System.err.println("Uso: java -jar target/ejercicios-resueltos.jar [pso|tsp|mochila|gp|todos]");
                System.exit(1);
            }
        }
    }
}
