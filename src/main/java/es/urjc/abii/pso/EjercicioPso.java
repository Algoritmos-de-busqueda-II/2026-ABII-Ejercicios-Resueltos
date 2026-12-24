package es.urjc.abii.pso;

import es.urjc.abii.comun.AleatorioFijo;
import es.urjc.abii.comun.AleatorioSemilla;

import static es.urjc.abii.comun.Formato.num;
import static es.urjc.abii.comun.Formato.subtitulo;
import static es.urjc.abii.comun.Formato.titulo;

/**
 * Ejercicio del Tema 9: mínimo de f(x,y) en [0,5]^2 con PSO.
 * Parte 1: traza del documento (3 partículas, 2 iteraciones, números aleatorios declarados).
 * Parte 2: ejecución completa (10 partículas, 100 iteraciones, semilla 1) y prueba con 10 semillas.
 */
public final class EjercicioPso {

    static final double W = 0.5;
    static final double C1 = 0.5;
    static final double C2 = 0.5;

    private EjercicioPso() {
    }

    public static void main(String[] args) {
        titulo("Tema 9 - PSO: mínimo de una función bidimensional");
        traza();
        ejecucionCompleta();
    }

    /** Traza hecha a mano en el documento. */
    static void traza() {
        subtitulo("Traza: 3 partículas, 2 iteraciones, w = c1 = c2 = 0,5, sin límite de velocidad");
        double[][] x0 = {{1.0, 1.0}, {4.0, 4.0}, {2.5, 3.5}};
        double[][] v0 = {{0.5, 0.5}, {-0.5, -0.5}, {0.0, 0.0}};
        // Orden de consumo: por partícula y dimensión, r1 y luego r2 -> (r1x, r2x, r1y, r2y)
        AleatorioFijo r = new AleatorioFijo(
                0.3, 0.6, 0.7, 0.4,   0.9, 0.5, 0.2, 0.8,   0.4, 0.7, 0.1, 0.3,   // iteración 1
                0.2, 0.8, 0.5, 0.6,   0.6, 0.1, 0.3, 0.9,   0.5, 0.4, 0.8, 0.2);  // iteración 2
        Pso pso = new Pso(W, C1, C2, Double.POSITIVE_INFINITY, x0, v0);
        System.out.println("Enjambre inicial:");
        for (int i = 0; i < x0.length; i++) {
            System.out.printf("  %d    X = (%s; %s)   V = (%s; %s)   f = %s%n", i + 1,
                    num(x0[i][0], 2), num(x0[i][1], 2), num(v0[i][0], 2), num(v0[i][1], 2),
                    num(Funcion2D.evaluar(x0[i]), 4));
        }
        for (int t = 1; t <= 2; t++) {
            System.out.println();
            System.out.println("Iteración " + t);
            pso.iterar(r, true);
        }
    }

    /** Ejecución completa con la configuración básica de la presentación. */
    static void ejecucionCompleta() {
        subtitulo("Ejecución completa: 10 partículas, 100 iteraciones, vMax = 1, semilla 1");
        AleatorioSemilla rnd1 = new AleatorioSemilla(1);
        Pso pso = Pso.aleatorio(10, W, C1, C2, 1.0, rnd1);
        System.out.println("Iteración   0: gBest = " + num(pso.getGBestValor(), 6));
        for (int t = 1; t <= 100; t++) {
            pso.iterar(rnd1, false);
            System.out.printf("Iteración %3d: gBest = %s%n", t, num(pso.getGBestValor(), 6));
        }
        double[] g = pso.getGBest();
        System.out.printf("Best solution: (%s; %s) -> %s%n", num(g[0], 4), num(g[1], 4),
                num(pso.getGBestValor(), 6));

        subtitulo("Robustez: 10 semillas (10 partículas, 100 iteraciones)");
        for (int semilla = 1; semilla <= 10; semilla++) {
            AleatorioSemilla rnd = new AleatorioSemilla(semilla);
            Pso p = Pso.aleatorio(10, W, C1, C2, 1.0, rnd);
            int ultimaMejora = 0;
            double anterior = p.getGBestValor();
            for (int t = 1; t <= 100; t++) {
                p.iterar(rnd, false);
                if (p.getGBestValor() < anterior - 1e-6) {
                    ultimaMejora = t;
                }
                anterior = Math.min(anterior, p.getGBestValor());
            }
            double[] b = p.getGBest();
            System.out.printf("Semilla %2d: (%s; %s) -> %s   (última mejora > 1e-6 en la iteración %d)%n",
                    semilla, num(b[0], 4), num(b[1], 4), num(p.getGBestValor(), 6), ultimaMejora);
        }
    }
}
