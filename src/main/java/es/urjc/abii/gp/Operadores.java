package es.urjc.abii.gp;

import es.urjc.abii.comun.FuenteAleatoria;

import java.util.List;

/** Inicialización (full / grow), cruce y mutación de subárboles, y selección por torneo. */
public final class Operadores {

    /** Rango de las constantes enteras que pueden aparecer como terminal. */
    public static final int CONSTANTE_MIN = -10;
    public static final int CONSTANTE_MAX = 10;
    /** En grow, probabilidad de poner un terminal antes de llegar a la profundidad máxima. */
    public static final double PROB_TERMINAL_GROW = 0.3;

    private Operadores() {
    }

    public static Nodo terminal(FuenteAleatoria rnd) {
        if (rnd.siguiente() < 0.5) {
            return Nodo.x();
        }
        return Nodo.cte(CONSTANTE_MIN + rnd.siguienteEntero(CONSTANTE_MAX - CONSTANTE_MIN + 1));
    }

    /** Método full (completo = true) o grow (completo = false) hasta la profundidad prof. */
    public static Nodo generar(FuenteAleatoria rnd, int prof, boolean completo) {
        if (prof == 0 || (!completo && rnd.siguiente() < PROB_TERMINAL_GROW)) {
            return terminal(rnd);
        }
        String f = Nodo.FUNCIONES[rnd.siguienteEntero(Nodo.FUNCIONES.length)];
        Nodo[] h = new Nodo[Nodo.aridad(f)];
        for (int i = 0; i < h.length; i++) {
            h[i] = generar(rnd, prof - 1, completo);
        }
        return Nodo.f(f, h);
    }

    /** Cruce de subárboles en las posiciones c1 (de p1) y c2 (de p2): devuelve dos hijos. */
    public static Nodo[] cruce(Nodo p1, int[] c1, Nodo p2, int[] c2) {
        return new Nodo[]{p1.sustituir(c1, p2.obtener(c2)), p2.sustituir(c2, p1.obtener(c1))};
    }

    /** Cruce con puntos elegidos al azar. */
    public static Nodo[] cruce(Nodo p1, Nodo p2, FuenteAleatoria rnd) {
        List<int[]> a = p1.caminos();
        List<int[]> b = p2.caminos();
        return cruce(p1, a.get(rnd.siguienteEntero(a.size())), p2, b.get(rnd.siguienteEntero(b.size())));
    }

    /** Mutación de subárbol: sustituye el subárbol de la posición c por nuevo. */
    public static Nodo mutacion(Nodo p, int[] c, Nodo nuevo) {
        return p.sustituir(c, nuevo);
    }

    /** Mutación con punto y subárbol aleatorios (grow de profundidad 0 a 3). */
    public static Nodo mutacion(Nodo p, FuenteAleatoria rnd) {
        List<int[]> cs = p.caminos();
        int[] c = cs.get(rnd.siguienteEntero(cs.size()));
        return mutacion(p, c, generar(rnd, rnd.siguienteEntero(4), false));
    }

    /** Torneo: devuelve el índice con menor ECM entre los participantes. */
    public static int torneo(Evaluacion.Aptitud[] aptitud, int... participantes) {
        int mejor = participantes[0];
        for (int i : participantes) {
            if (aptitud[i].ecm() < aptitud[mejor].ecm()) {
                mejor = i;
            }
        }
        return mejor;
    }

    /** Torneo de tamaño k con participantes elegidos al azar (sin repetición). */
    public static int torneo(Evaluacion.Aptitud[] aptitud, int k, FuenteAleatoria rnd) {
        int n = aptitud.length;
        int[] part = new int[k];
        for (int i = 0; i < k; i++) {
            boolean repetido;
            do {
                part[i] = rnd.siguienteEntero(n);
                repetido = false;
                for (int j = 0; j < i; j++) {
                    repetido |= part[j] == part[i];
                }
            } while (repetido);
        }
        return torneo(aptitud, part);
    }
}
