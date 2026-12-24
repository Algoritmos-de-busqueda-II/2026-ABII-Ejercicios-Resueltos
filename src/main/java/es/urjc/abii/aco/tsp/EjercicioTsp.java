package es.urjc.abii.aco.tsp;

import es.urjc.abii.comun.AleatorioFijo;
import es.urjc.abii.comun.AleatorioSemilla;

import java.util.ArrayList;
import java.util.List;
import java.util.TreeMap;

import static es.urjc.abii.comun.Formato.num;
import static es.urjc.abii.comun.Formato.subtitulo;
import static es.urjc.abii.comun.Formato.titulo;

/**
 * Ejercicio del Tema 10: TSP con 5 ciudades resuelto con Ant System.
 * Parámetros: alpha = 1, beta = 2, rho = 0,1, Q = 100, tau0 = 1.
 */
public final class EjercicioTsp {

    static final double ALPHA = 1;
    static final double BETA = 2;
    static final double RHO = 0.1;
    static final double Q = 100;
    static final double TAU0 = 1;

    private EjercicioTsp() {
    }

    public static void main(String[] args) {
        titulo("Tema 10 - ACO: TSP con 5 ciudades");
        InstanciaTsp inst = new InstanciaTsp(InstanciaTsp.CIUDADES);
        matrices(inst);
        traza(inst);
        ejecucionCompleta(inst);
        enumeracion(inst);
    }

    static void matrices(InstanciaTsp inst) {
        int n = inst.getN();
        subtitulo("Matriz de distancias d_ij");
        for (int i = 0; i < n; i++) {
            StringBuilder sb = new StringBuilder("C" + (i + 1) + "  ");
            for (int j = 0; j < n; j++) {
                sb.append(String.format("%8s", i == j ? "--" : num(inst.distancia(i, j), 2)));
            }
            System.out.println(sb);
        }
        subtitulo("Visibilidad al cuadrado eta_ij^2 x 1e4");
        for (int i = 0; i < n; i++) {
            StringBuilder sb = new StringBuilder("C" + (i + 1) + "  ");
            for (int j = 0; j < n; j++) {
                sb.append(String.format("%8s", i == j ? "--" : num(1e4 * Math.pow(inst.visibilidad(i, j), 2), 3)));
            }
            System.out.println(sb);
        }
    }

    /** Traza del documento: 3 hormigas desde C1, C3 y C5, una iteración. */
    static void traza(InstanciaTsp inst) {
        subtitulo("Traza: iteración 1 con 3 hormigas y números aleatorios declarados");
        AntSystemTsp as = new AntSystemTsp(inst, ALPHA, BETA, RHO, Q, TAU0);
        int[] inicios = {0, 2, 4};
        AleatorioFijo r = new AleatorioFijo(0.62, 0.35, 0.80, 0.15, 0.71, 0.40, 0.90, 0.25, 0.55);
        List<int[]> rutas = new ArrayList<>();
        for (int k = 0; k < inicios.length; k++) {
            System.out.printf("Hormiga %d (parte de C%d)%n", k + 1, inicios[k] + 1);
            int[] ruta = as.construir(inicios[k], r, true);
            double l = inst.longitud(ruta);
            System.out.printf("  Recorrido %s, L = %s, depósito Q/L = %s%n",
                    AntSystemTsp.texto(ruta), num(l, 2), num(Q / l, 4));
            rutas.add(ruta);
        }
        as.actualizarFeromonas(rutas);
        as.actualizarMejor(rutas);
        System.out.println("Feromona tras la iteración 1 (aristas i < j):");
        double[][] tau = as.getFeromonas();
        for (int i = 0; i < inst.getN(); i++) {
            for (int j = i + 1; j < inst.getN(); j++) {
                System.out.printf("  C%d-C%d: %s%n", i + 1, j + 1, num(tau[i][j], 4));
            }
        }
        System.out.printf("S* = %s con L = %s%n", AntSystemTsp.texto(as.getMejor()),
                num(as.getMejorLongitud(), 2));

        System.out.println("Probabilidades desde C1 en la iteración 2 (destinos C2..C5):");
        double[] pesos = new double[4];
        double suma = 0;
        for (int j = 1; j < 5; j++) {
            pesos[j - 1] = tau[0][j] * Math.pow(inst.visibilidad(0, j), 2);
            suma += pesos[j - 1];
        }
        StringBuilder sb = new StringBuilder("  ");
        for (double p : pesos) {
            sb.append(num(p / suma, 3)).append("  ");
        }
        System.out.println(sb);
    }

    static void ejecucionCompleta(InstanciaTsp inst) {
        subtitulo("Ejecución completa: 10 hormigas, 100 iteraciones, semilla 1");
        AntSystemTsp as = new AntSystemTsp(inst, ALPHA, BETA, RHO, Q, TAU0);
        as.ejecutar(10, 100, new AleatorioSemilla(1), true);
        System.out.printf("Best solution: %s --- Longitud: %s%n", AntSystemTsp.texto(as.getMejor()),
                num(as.getMejorLongitud(), 4));

        subtitulo("Robustez: 3 hormigas, 10 semillas");
        for (int semilla = 1; semilla <= 10; semilla++) {
            AntSystemTsp a = new AntSystemTsp(inst, ALPHA, BETA, RHO, Q, TAU0);
            AleatorioSemilla rnd = new AleatorioSemilla(semilla);
            int primera = -1;
            for (int t = 1; t <= 100; t++) {
                a.ejecutar(3, 1, rnd, false);
                if (primera < 0 && a.getMejorLongitud() < 232.681) {
                    primera = t;
                }
            }
            System.out.printf("Semilla %2d: L = %s (óptimo alcanzado en la iteración %d)%n", semilla,
                    num(a.getMejorLongitud(), 2), primera);
        }
    }

    /** Verificación: los (n-1)!/2 = 12 recorridos distintos. */
    static void enumeracion(InstanciaTsp inst) {
        subtitulo("Enumeración de los 12 recorridos (empezando en C1)");
        TreeMap<Double, String> tours = new TreeMap<>();
        int[] resto = {1, 2, 3, 4};
        permutar(resto, 0, inst, tours);
        tours.forEach((l, t) -> System.out.printf("  %s  %s%n", t, num(l, 2)));
    }

    private static void permutar(int[] a, int k, InstanciaTsp inst, TreeMap<Double, String> tours) {
        if (k == a.length) {
            if (a[0] < a[a.length - 1]) {   // descarta el recorrido inverso
                int[] ruta = {0, a[0], a[1], a[2], a[3]};
                tours.put(inst.longitud(ruta), AntSystemTsp.texto(ruta));
            }
            return;
        }
        for (int i = k; i < a.length; i++) {
            int tmp = a[k]; a[k] = a[i]; a[i] = tmp;
            permutar(a, k + 1, inst, tours);
            tmp = a[k]; a[k] = a[i]; a[i] = tmp;
        }
    }
}
