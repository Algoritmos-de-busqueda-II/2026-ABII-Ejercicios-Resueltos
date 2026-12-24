package es.urjc.abii.gp;

import es.urjc.abii.comun.AleatorioSemilla;

import static es.urjc.abii.comun.Formato.num;
import static es.urjc.abii.comun.Formato.subtitulo;
import static es.urjc.abii.comun.Formato.titulo;
import static es.urjc.abii.gp.Nodo.cte;
import static es.urjc.abii.gp.Nodo.f;
import static es.urjc.abii.gp.Nodo.x;

/**
 * Ejercicio del Tema 13: regresión simbólica con programación genética.
 * Parte 1: traza del documento (población de 6 árboles, dos generaciones, operaciones declaradas).
 * Parte 2: ejecución completa (población 1000, 50 000 evaluaciones o 10 hits).
 */
public final class EjercicioGp {

    private EjercicioGp() {
    }

    public static void main(String[] args) {
        titulo("Tema 13 - GP: regresión simbólica");
        traza();
        ejecucionCompleta();
    }

    static void imprimir(String nombre, Nodo a) {
        Evaluacion.Aptitud ap = Evaluacion.evaluar(a);
        StringBuilder salidas = new StringBuilder();
        for (double[] caso : Evaluacion.DATOS) {
            salidas.append(salidas.length() == 0 ? "" : "; ").append(num(a.evaluar(caso[0]), 3));
        }
        System.out.printf("  %-3s %-28s prof. %d  nodos %d  ECM = %10s  hits = %d%n", nombre, a,
                a.profundidad(), a.tamano(), num(ap.ecm(), 4), ap.hits());
        System.out.println("        f(x_i) = " + salidas);
    }

    static void traza() {
        subtitulo("Traza: generación 0 (ramped half-and-half con Dmax = 2)");
        Nodo[] g0 = {
            f("*", x(), x()),                                         // I1: full, prof. 1
            f("-", x(), cte(7)),                                      // I2: grow, prof. 1
            f("*", f("+", x(), cte(2)), f("-", x(), cte(3))),         // I3: full, prof. 2
            f("-", f("cos", x()), f("*", cte(3), x())),               // I4: grow, prof. 2
            f("*", f("sin", x()), f("*", x(), x())),                  // I5: full, prof. 2
            f("+", f("*", x(), x()), cte(9))                          // I6: grow, prof. 2
        };
        Evaluacion.Aptitud[] a0 = new Evaluacion.Aptitud[g0.length];
        for (int i = 0; i < g0.length; i++) {
            imprimir("I" + (i + 1), g0[i]);
            a0[i] = Evaluacion.evaluar(g0[i]);
        }

        subtitulo("Generación 1 (torneos de tamaño 2 con participantes declarados)");
        int elite = 0;
        for (int i = 1; i < g0.length; i++) {
            if (a0[i].ecm() < a0[elite].ecm()) {
                elite = i;
            }
        }
        System.out.println("  Élite: I" + (elite + 1));
        // Cruce: torneo {I1, I6} y torneo {I4, I5}; puntos: raíz de I1 y cos(x) en I4 (camino 0)
        int p1 = Operadores.torneo(a0, 0, 5);
        int p2 = Operadores.torneo(a0, 3, 4);
        System.out.printf("  Cruce: torneo {I1, I6} -> I%d; torneo {I4, I5} -> I%d%n", p1 + 1, p2 + 1);
        Nodo[] ab = Operadores.cruce(g0[p2], new int[]{0}, g0[p1], new int[]{});
        // Mutación: torneo {I2, I5}; el terminal x de I2 (camino 0) se sustituye por (x * 2)
        int pm = Operadores.torneo(a0, 1, 4);
        System.out.printf("  Mutación: torneo {I2, I5} -> I%d; x se sustituye por (x * 2)%n", pm + 1);
        Nodo m2 = Operadores.mutacion(g0[pm], new int[]{0}, f("*", x(), cte(2)));
        // Cruce: torneo {I3, I2} y torneo {I6, I4}; puntos: (x - 3) en I3 (camino 1) y 9 en I6 (camino 1)
        int p3 = Operadores.torneo(a0, 2, 1);
        int p4 = Operadores.torneo(a0, 5, 3);
        System.out.printf("  Cruce: torneo {I3, I2} -> I%d; torneo {I6, I4} -> I%d%n", p3 + 1, p4 + 1);
        Nodo[] gh = Operadores.cruce(g0[p3], new int[]{1}, g0[p4], new int[]{1});
        Nodo[] g1 = {g0[elite], ab[0], ab[1], m2, gh[0], gh[1]};
        String[] nombres = {"I3", "A", "B", "M", "G", "H"};
        Evaluacion.Aptitud[] a1 = new Evaluacion.Aptitud[g1.length];
        for (int i = 0; i < g1.length; i++) {
            imprimir(nombres[i], g1[i]);
            a1[i] = Evaluacion.evaluar(g1[i]);
        }

        subtitulo("Generación 2");
        // Cruce: torneo {A, I3} y torneo {M, G}; puntos: raíz de A y (x * 2) en M (camino 0)
        int q1 = Operadores.torneo(a1, 1, 0);
        int q2 = Operadores.torneo(a1, 3, 4);
        System.out.printf("  Cruce: torneo {A, I3} -> %s; torneo {M, G} -> %s%n", nombres[q1], nombres[q2]);
        Nodo[] cd = Operadores.cruce(g1[q2], new int[]{0}, g1[q1], new int[]{});
        imprimir("C", cd[0]);
        imprimir("D", cd[1]);
        System.out.println("  C alcanza 10 hits: se cumple el criterio de parada.");
    }

    static void ejecucionCompleta() {
        subtitulo("Ejecución completa: población 1000, ramped half-and-half (2-6), torneo 3, "
                + "p_cruce 0,9, prof. máx. 10, semilla 1");
        ProgramacionGenetica gp = new ProgramacionGenetica(1000, 50_000, 0.9, 2, 6, 10, 3);
        ProgramacionGenetica.Resultado r = gp.ejecutar(new AleatorioSemilla(1), true);
        System.out.println("Mejor programa: " + r.mejor());
        System.out.printf("ECM = %s, hits = %d, nodos = %d%n", num(r.aptitud().ecm(), 6),
                r.aptitud().hits(), r.mejor().tamano());

        subtitulo("Robustez: 10 semillas");
        for (int s = 1; s <= 10; s++) {
            ProgramacionGenetica.Resultado rs = gp.ejecutar(new AleatorioSemilla(s), false);
            System.out.printf("Semilla %2d: gen. %2d, %5d eval., ECM = %s, hits = %2d, nodos = %2d%n", s,
                    rs.generaciones(), rs.evaluaciones(), num(rs.aptitud().ecm(), 4), rs.aptitud().hits(),
                    rs.mejor().tamano());
        }
    }
}
