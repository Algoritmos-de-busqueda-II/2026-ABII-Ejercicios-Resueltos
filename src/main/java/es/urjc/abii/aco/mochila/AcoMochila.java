package es.urjc.abii.aco.mochila;

import es.urjc.abii.comun.Formato;
import es.urjc.abii.comun.FuenteAleatoria;
import es.urjc.abii.comun.Ruleta;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

import static es.urjc.abii.comun.Formato.num;

/**
 * ACO para la mochila 0/1.
 * <ul>
 *   <li>Feromona tau_j asociada a cada producto (componente de la solución).</li>
 *   <li>Visibilidad eta_j = p_j / w_j (valor por unidad de peso).</li>
 *   <li>Candidatos: productos no elegidos que caben en la capacidad libre.</li>
 *   <li>Actualización: tau_j = (1 - rho) tau_j + suma_k V_k / Q, con Q = suma de todos los valores.</li>
 * </ul>
 */
public class AcoMochila {

    private final InstanciaMochila inst;
    private final double alpha;
    private final double beta;
    private final double rho;
    private final double q;
    private final double[] tau;
    private final double[] eta;

    private List<Integer> mejor = new ArrayList<>();
    private int mejorValor = -1;

    public AcoMochila(InstanciaMochila inst, double alpha, double beta, double rho, double tau0) {
        this.inst = inst;
        this.alpha = alpha;
        this.beta = beta;
        this.rho = rho;
        this.q = inst.sumaValores();
        int n = inst.getN();
        tau = new double[n];
        Arrays.fill(tau, tau0);
        eta = new double[n];
        for (int j = 0; j < n; j++) {
            eta[j] = (double) inst.valor(j) / inst.peso(j);
        }
    }

    /** Una hormiga añade productos hasta que ninguno cabe. Con un solo candidato no usa número aleatorio. */
    public List<Integer> construir(FuenteAleatoria rnd, boolean traza) {
        List<Integer> sol = new ArrayList<>();
        int libre = inst.getCapacidad();
        while (true) {
            List<Integer> cand = new ArrayList<>();
            for (int j = 0; j < inst.getN(); j++) {
                if (!sol.contains(j) && inst.peso(j) <= libre) {
                    cand.add(j);
                }
            }
            if (cand.isEmpty()) {
                if (traza) {
                    System.out.printf("  capacidad libre %d: ningún producto cabe, fin%n", libre);
                }
                return sol;
            }
            int elegido;
            if (cand.size() == 1) {
                elegido = cand.get(0);
                if (traza) {
                    System.out.printf("  capacidad libre %d: único candidato %d%n", libre, elegido + 1);
                }
            } else {
                double[] pesos = new double[cand.size()];
                for (int c = 0; c < pesos.length; c++) {
                    int j = cand.get(c);
                    pesos[c] = Math.pow(tau[j], alpha) * Math.pow(eta[j], beta);
                }
                double u = rnd.siguiente();
                elegido = cand.get(Ruleta.elegir(pesos, u));
                if (traza) {
                    double[] prob = Ruleta.probabilidades(pesos);
                    System.out.printf("  capacidad libre %d: candidatos %s%n", libre, nombres(cand));
                    System.out.printf("      tau*eta^2      = %s%n", Formato.lista(pesos, 4));
                    System.out.printf("      probabilidades = %s (acumuladas %s)%n",
                            Formato.lista(prob, 3), Formato.lista(Formato.acumuladas(prob), 3));
                    System.out.printf("      u = %s -> producto %d%n", num(u, 2), elegido + 1);
                }
            }
            sol.add(elegido);
            libre -= inst.peso(elegido);
        }
    }

    /** Evaporación y depósito proporcional al valor de cada solución. */
    public void actualizarFeromonas(List<List<Integer>> soluciones) {
        for (int j = 0; j < tau.length; j++) {
            tau[j] *= (1 - rho);
        }
        for (List<Integer> s : soluciones) {
            double deposito = inst.valorTotal(s) / q;
            for (int j : s) {
                tau[j] += deposito;
            }
        }
    }

    public void actualizarMejor(List<List<Integer>> soluciones) {
        for (List<Integer> s : soluciones) {
            int v = inst.valorTotal(s);
            if (v > mejorValor) {
                mejorValor = v;
                mejor = new ArrayList<>(s);
                mejor.sort(null);
            }
        }
    }

    /** Una iteración: construir con todas las hormigas y actualizar. */
    public List<List<Integer>> iterar(int nHormigas, FuenteAleatoria rnd, boolean traza) {
        List<List<Integer>> sols = new ArrayList<>();
        for (int k = 0; k < nHormigas; k++) {
            if (traza) {
                System.out.printf("Hormiga %d%n", k + 1);
            }
            List<Integer> s = construir(rnd, traza);
            if (traza) {
                System.out.printf("  Solución %s, peso %d, valor %d, depósito V/Q = %s%n", nombres(s),
                        inst.pesoTotal(s), inst.valorTotal(s), num(inst.valorTotal(s) / q, 4));
            }
            sols.add(s);
        }
        actualizarFeromonas(sols);
        actualizarMejor(sols);
        return sols;
    }

    public double[] getFeromonas() {
        return tau.clone();
    }

    public double[] getVisibilidad() {
        return eta.clone();
    }

    public List<Integer> getMejor() {
        return mejor;
    }

    public int getMejorValor() {
        return mejorValor;
    }

    public static String nombres(List<Integer> productos) {
        StringBuilder sb = new StringBuilder("{");
        for (int j : productos) {
            sb.append(sb.length() == 1 ? "" : ", ").append(j + 1);
        }
        return sb.append("}").toString();
    }
}
