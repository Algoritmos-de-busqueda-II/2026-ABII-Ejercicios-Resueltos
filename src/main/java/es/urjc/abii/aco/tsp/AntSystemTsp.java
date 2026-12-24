package es.urjc.abii.aco.tsp;

import es.urjc.abii.comun.Formato;
import es.urjc.abii.comun.FuenteAleatoria;
import es.urjc.abii.comun.Ruleta;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

import static es.urjc.abii.comun.Formato.num;

/**
 * Ant System para el TSP (apuntes, capítulo 10).
 * Transición: p_ij = tau_ij^alpha * eta_ij^beta / suma sobre los no visitados.
 * Actualización: tau_ij = (1 - rho) tau_ij + suma_k Q / L_k en las aristas de cada ruta.
 */
public class AntSystemTsp {

    private final InstanciaTsp inst;
    private final double alpha;
    private final double beta;
    private final double rho;
    private final double q;
    private final double[][] tau;

    /** Mejor solución encontrada (S*). */
    private int[] mejor;
    private double mejorLongitud = Double.POSITIVE_INFINITY;

    /** Paso 2 del enunciado: feromona inicial constante tau0. */
    public AntSystemTsp(InstanciaTsp inst, double alpha, double beta, double rho, double q, double tau0) {
        this.inst = inst;
        this.alpha = alpha;
        this.beta = beta;
        this.rho = rho;
        this.q = q;
        int n = inst.getN();
        tau = new double[n][n];
        for (double[] fila : tau) {
            Arrays.fill(fila, tau0);
        }
    }

    /**
     * Paso 3: una hormiga construye su ruta desde la ciudad inicio.
     * Si solo queda un candidato, se elige sin consumir número aleatorio.
     */
    public int[] construir(int inicio, FuenteAleatoria rnd, boolean traza) {
        int n = inst.getN();
        int[] ruta = new int[n];
        boolean[] visitada = new boolean[n];
        ruta[0] = inicio;
        visitada[inicio] = true;
        for (int paso = 1; paso < n; paso++) {
            int i = ruta[paso - 1];
            List<Integer> cand = new ArrayList<>();
            for (int j = 0; j < n; j++) {
                if (!visitada[j]) {
                    cand.add(j);
                }
            }
            int elegida;
            if (cand.size() == 1) {
                elegida = cand.get(0);
                if (traza) {
                    System.out.printf("  desde C%d: único candidato C%d%n", i + 1, elegida + 1);
                }
            } else {
                double[] pesos = new double[cand.size()];
                for (int c = 0; c < pesos.length; c++) {
                    int j = cand.get(c);
                    pesos[c] = Math.pow(tau[i][j], alpha) * Math.pow(inst.visibilidad(i, j), beta);
                }
                double u = rnd.siguiente();
                elegida = cand.get(Ruleta.elegir(pesos, u));
                if (traza) {
                    double[] prob = Ruleta.probabilidades(pesos);
                    double[] pesos4 = pesos.clone();
                    for (int c = 0; c < pesos4.length; c++) {
                        pesos4[c] *= 1e4;
                    }
                    System.out.printf("  desde C%d: candidatos %s%n", i + 1, nombres(cand));
                    System.out.printf("      tau*eta^2 x 1e4 = %s%n", Formato.lista(pesos4, 3));
                    System.out.printf("      probabilidades  = %s (acumuladas %s)%n",
                            Formato.lista(prob, 3), Formato.lista(Formato.acumuladas(prob), 3));
                    System.out.printf("      u = %s -> C%d%n", num(u, 2), elegida + 1);
                }
            }
            ruta[paso] = elegida;
            visitada[elegida] = true;
        }
        return ruta;
    }

    /** Paso 4: evaporación y depósito, cuando todas las hormigas han terminado. */
    public void actualizarFeromonas(List<int[]> rutas) {
        int n = inst.getN();
        for (int i = 0; i < n; i++) {
            for (int j = 0; j < n; j++) {
                tau[i][j] *= (1 - rho);
            }
        }
        for (int[] ruta : rutas) {
            double deposito = q / inst.longitud(ruta);
            for (int k = 0; k < n; k++) {
                int i = ruta[k];
                int j = ruta[(k + 1) % n];
                tau[i][j] += deposito;
                tau[j][i] += deposito;   // problema simétrico
            }
        }
    }

    /** Actualiza S* con las rutas de la iteración. */
    public void actualizarMejor(List<int[]> rutas) {
        for (int[] ruta : rutas) {
            double l = inst.longitud(ruta);
            if (l < mejorLongitud) {
                mejorLongitud = l;
                mejor = ruta.clone();
            }
        }
    }

    /** Bucle principal: cada hormiga parte de una ciudad aleatoria. */
    public void ejecutar(int nHormigas, int maxIteraciones, FuenteAleatoria rnd, boolean verIteraciones) {
        for (int t = 1; t <= maxIteraciones; t++) {
            List<int[]> rutas = new ArrayList<>();
            for (int k = 0; k < nHormigas; k++) {
                rutas.add(construir(rnd.siguienteEntero(inst.getN()), rnd, false));
            }
            actualizarFeromonas(rutas);
            actualizarMejor(rutas);
            if (verIteraciones) {
                System.out.printf("Iteración %3d: S* = %s%n", t, num(mejorLongitud, 4));
            }
        }
    }

    public double[][] getFeromonas() {
        return tau;
    }

    public int[] getMejor() {
        return mejor.clone();
    }

    public double getMejorLongitud() {
        return mejorLongitud;
    }

    static String nombres(List<Integer> ciudades) {
        StringBuilder sb = new StringBuilder();
        for (int c : ciudades) {
            sb.append(sb.length() == 0 ? "" : ", ").append("C").append(c + 1);
        }
        return sb.toString();
    }

    /** Recorrido en formato C1 -> C5 -> ... -> C1. */
    public static String texto(int[] ruta) {
        StringBuilder sb = new StringBuilder();
        for (int c : ruta) {
            sb.append("C").append(c + 1).append(" -> ");
        }
        return sb.append("C").append(ruta[0] + 1).toString();
    }
}
