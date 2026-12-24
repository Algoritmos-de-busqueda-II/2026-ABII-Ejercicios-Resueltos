package es.urjc.abii.gp;

/** Casos de entrenamiento y función objetivo: error cuadrático medio (ECM) y número de hits. */
public final class Evaluacion {

    /** Tabla de valores del enunciado (x, y). */
    public static final double[][] DATOS = {
        {-2, 3}, {4, -3}, {-6, 47}, {7, 21}, {0, -7}, {10, 63}, {2, -9}, {12, 101}, {-8, 81}, {1, -9}
    };

    /** Un caso es un hit si |f(x_i) - y_i| < 0,001. */
    public static final double UMBRAL_HIT = 1e-3;

    private Evaluacion() {
    }

    /** Resultado de evaluar un programa. */
    public record Aptitud(double ecm, int hits) {
    }

    public static Aptitud evaluar(Nodo programa) {
        double suma = 0;
        int hits = 0;
        for (double[] caso : DATOS) {
            double e = programa.evaluar(caso[0]) - caso[1];
            suma += e * e;
            if (Math.abs(e) < UMBRAL_HIT) {
                hits++;
            }
        }
        double ecm = suma / DATOS.length;
        if (!Double.isFinite(ecm)) {        // protección frente a desbordamientos
            return new Aptitud(Double.POSITIVE_INFINITY, 0);
        }
        return new Aptitud(ecm, hits);
    }
}
