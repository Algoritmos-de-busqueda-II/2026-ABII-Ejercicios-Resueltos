package es.urjc.abii.aco.mochila;

import es.urjc.abii.comun.AleatorioFijo;
import es.urjc.abii.comun.AleatorioSemilla;
import es.urjc.abii.comun.Formato;

import java.util.ArrayList;
import java.util.List;

import static es.urjc.abii.comun.Formato.num;
import static es.urjc.abii.comun.Formato.subtitulo;
import static es.urjc.abii.comun.Formato.titulo;

/**
 * Ejercicio del Tema 10: mochila 0/1 con 5 productos resuelta con ACO.
 * Parámetros: alpha = 1, beta = 2, rho = 0,1, tau0 = 1, Q = 30.
 */
public final class EjercicioMochila {

    static final double ALPHA = 1;
    static final double BETA = 2;
    static final double RHO = 0.1;
    static final double TAU0 = 1;

    private EjercicioMochila() {
    }

    public static void main(String[] args) {
        titulo("Tema 10 - ACO: mochila 0/1 con 5 productos");
        InstanciaMochila inst = new InstanciaMochila(InstanciaMochila.ENUNCIADO);
        traza(inst);
        ejecucionCompleta(inst);
        fuerzaBruta(inst);
    }

    static void traza(InstanciaMochila inst) {
        AcoMochila aco = new AcoMochila(inst, ALPHA, BETA, RHO, TAU0);
        subtitulo("Visibilidad eta_j = p_j / w_j y eta_j^2");
        System.out.println("  eta   = " + Formato.lista(aco.getVisibilidad(), 4));
        double[] eta2 = aco.getVisibilidad();
        for (int j = 0; j < eta2.length; j++) {
            eta2[j] *= eta2[j];
        }
        System.out.println("  eta^2 = " + Formato.lista(eta2, 4));

        // Números aleatorios declarados (solo se consumen cuando hay dos o más candidatos)
        AleatorioFijo[] r = {
            new AleatorioFijo(0.50, 0.90, 0.75, 0.10, 0.95),
            new AleatorioFijo(0.20, 0.60, 0.45, 0.30, 0.70, 0.15)
        };
        for (int t = 1; t <= 2; t++) {
            subtitulo("Traza: iteración " + t + " con 3 hormigas");
            System.out.println("tau al empezar = " + Formato.lista(aco.getFeromonas(), 4));
            aco.iterar(3, r[t - 1], true);
            System.out.println("tau al terminar = " + Formato.lista(aco.getFeromonas(), 4));
            System.out.printf("S* = %s con valor %d%n", AcoMochila.nombres(aco.getMejor()), aco.getMejorValor());
        }
    }

    static void ejecucionCompleta(InstanciaMochila inst) {
        subtitulo("Ejecución completa: 10 hormigas, 100 iteraciones, semilla 1");
        AcoMochila aco = new AcoMochila(inst, ALPHA, BETA, RHO, TAU0);
        AleatorioSemilla rnd = new AleatorioSemilla(1);
        for (int t = 1; t <= 100; t++) {
            aco.iterar(10, rnd, false);
            if (t <= 5 || t % 25 == 0) {
                System.out.printf("Iteración %3d: S* = %d   tau = %s%n", t, aco.getMejorValor(),
                        Formato.lista(aco.getFeromonas(), 3));
            }
        }
        System.out.printf("Best solution: %s --- Valor: %d%n", AcoMochila.nombres(aco.getMejor()),
                aco.getMejorValor());
    }

    /** Verificación: enumeración de los 2^5 = 32 subconjuntos. */
    static void fuerzaBruta(InstanciaMochila inst) {
        subtitulo("Verificación por fuerza bruta (subconjuntos factibles, de mayor a menor valor)");
        List<int[]> factibles = new ArrayList<>();
        int n = inst.getN();
        for (int mask = 0; mask < (1 << n); mask++) {
            List<Integer> s = new ArrayList<>();
            for (int j = 0; j < n; j++) {
                if ((mask & (1 << j)) != 0) {
                    s.add(j);
                }
            }
            if (inst.pesoTotal(s) <= inst.getCapacidad()) {
                factibles.add(new int[]{inst.valorTotal(s), inst.pesoTotal(s), mask});
            }
        }
        factibles.sort((a, b) -> b[0] != a[0] ? b[0] - a[0] : a[1] - b[1]);
        System.out.println("  Subconjuntos factibles: " + factibles.size());
        for (int[] f : factibles) {
            List<Integer> s = new ArrayList<>();
            for (int j = 0; j < n; j++) {
                if ((f[2] & (1 << j)) != 0) {
                    s.add(j);
                }
            }
            System.out.printf("  %-16s peso %2d  valor %2d%n", AcoMochila.nombres(s), f[1], f[0]);
        }
        System.out.println("  (Q = suma de valores = " + num(inst.sumaValores(), 0) + ")");
    }
}
