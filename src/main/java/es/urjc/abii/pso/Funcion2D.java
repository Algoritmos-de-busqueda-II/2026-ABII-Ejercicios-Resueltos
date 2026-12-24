package es.urjc.abii.pso;

/** Función objetivo del ejercicio: f(x,y), a minimizar en [0,5] x [0,5]. */
public final class Funcion2D {

    public static final double LIMITE_INFERIOR = 0.0;
    public static final double LIMITE_SUPERIOR = 5.0;

    private Funcion2D() {
    }

    public static double evaluar(double x, double y) {
        return Math.pow(x - 3.14, 2) + Math.pow(y - 2.72, 2)
                + Math.sin(3 * x + 1.41) + Math.sin(4 * y - 1.73);
    }

    public static double evaluar(double[] p) {
        return evaluar(p[0], p[1]);
    }
}
