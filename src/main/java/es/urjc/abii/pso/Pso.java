package es.urjc.abii.pso;

import es.urjc.abii.comun.FuenteAleatoria;

import static es.urjc.abii.comun.Formato.num;

/**
 * Optimización por enjambre de partículas (PSO) para minimizar {@link Funcion2D}.
 * <p>
 * Ecuaciones (apuntes, sección 9.3), aplicadas componente a componente:
 * V(t+1) = w V(t) + c1 r1 (pBest - X(t)) + c2 r2 (gBest - X(t)); X(t+1) = X(t) + V(t+1).
 * Para cada partícula y dimensión se generan r1 y, a continuación, r2.
 * gBest se actualiza al final de cada iteración (actualización síncrona).
 */
public class Pso {

    private static final int DIM = 2;

    private final double w;
    private final double c1;
    private final double c2;
    /** Velocidad máxima por componente; Double.POSITIVE_INFINITY para no limitarla. */
    private final double vMax;

    private final double[][] x;
    private final double[][] v;
    private final double[][] pBest;
    private final double[] pBestValor;
    private double[] gBest;
    private double gBestValor;

    /** Paso 2 del enunciado: enjambre inicial dado (posiciones y velocidades). */
    public Pso(double w, double c1, double c2, double vMax, double[][] x0, double[][] v0) {
        this.w = w;
        this.c1 = c1;
        this.c2 = c2;
        this.vMax = vMax;
        int n = x0.length;
        x = new double[n][];
        v = new double[n][];
        pBest = new double[n][];
        pBestValor = new double[n];
        for (int i = 0; i < n; i++) {
            x[i] = x0[i].clone();
            v[i] = v0[i].clone();
            pBest[i] = x0[i].clone();
            pBestValor[i] = Funcion2D.evaluar(x0[i]);
        }
        int g = indiceMejorPBest();
        gBest = pBest[g].clone();
        gBestValor = pBestValor[g];
    }

    /** Enjambre inicial aleatorio: posiciones en [0,5]^2 y velocidades en [-vMax, vMax]. */
    public static Pso aleatorio(int nParticulas, double w, double c1, double c2, double vMax,
                                FuenteAleatoria rnd) {
        double lo = Funcion2D.LIMITE_INFERIOR;
        double hi = Funcion2D.LIMITE_SUPERIOR;
        double[][] x0 = new double[nParticulas][DIM];
        double[][] v0 = new double[nParticulas][DIM];
        for (int i = 0; i < nParticulas; i++) {
            for (int d = 0; d < DIM; d++) {
                x0[i][d] = lo + (hi - lo) * rnd.siguiente();
            }
            for (int d = 0; d < DIM; d++) {
                v0[i][d] = -vMax + 2 * vMax * rnd.siguiente();
            }
        }
        return new Pso(w, c1, c2, vMax, x0, v0);
    }

    /** Paso 3 del enunciado: una iteración del bucle principal. */
    public void iterar(FuenteAleatoria rnd, boolean traza) {
        if (traza) {
            System.out.printf("gBest al empezar = (%s; %s)%n", num(gBest[0], 4), num(gBest[1], 4));
            System.out.println("Part. Dim.  Inercia  Cognitiva   Social      v(t+1)   Posición");
        }
        for (int i = 0; i < x.length; i++) {
            for (int d = 0; d < DIM; d++) {
                double r1 = rnd.siguiente();
                double r2 = rnd.siguiente();
                double inercia = w * v[i][d];
                double cognitiva = c1 * r1 * (pBest[i][d] - x[i][d]);
                double social = c2 * r2 * (gBest[d] - x[i][d]);
                v[i][d] = Math.max(-vMax, Math.min(vMax, inercia + cognitiva + social));
                x[i][d] += v[i][d];
                if (x[i][d] < Funcion2D.LIMITE_INFERIOR || x[i][d] > Funcion2D.LIMITE_SUPERIOR) {
                    // Pared absorbente: se coloca en el límite y se anula la velocidad
                    x[i][d] = Math.max(Funcion2D.LIMITE_INFERIOR,
                            Math.min(Funcion2D.LIMITE_SUPERIOR, x[i][d]));
                    v[i][d] = 0.0;
                }
                if (traza) {
                    System.out.printf("  %d    %s   %8s  %8s  %8s    %8s   %8s%n", i + 1, d == 0 ? "x" : "y",
                            num(inercia, 4), num(cognitiva, 4), num(social, 4),
                            num(v[i][d], 4), num(x[i][d], 4));
                }
            }
        }
        if (traza) {
            System.out.println("Part.  X(t+1)               f(X)      ¿Mejora pBest?");
        }
        for (int i = 0; i < x.length; i++) {
            double valor = Funcion2D.evaluar(x[i]);
            boolean mejora = valor < pBestValor[i];
            if (mejora) {
                pBest[i] = x[i].clone();
                pBestValor[i] = valor;
            }
            if (traza) {
                System.out.printf("  %d    (%s; %s)   %8s  %s%n", i + 1, num(x[i][0], 4), num(x[i][1], 4),
                        num(valor, 4), mejora ? "Sí" : "No");
            }
        }
        int g = indiceMejorPBest();
        if (pBestValor[g] < gBestValor) {
            gBest = pBest[g].clone();
            gBestValor = pBestValor[g];
        }
        if (traza) {
            System.out.printf("gBest al terminar = (%s; %s) con f = %s%n",
                    num(gBest[0], 4), num(gBest[1], 4), num(gBestValor, 4));
        }
    }

    private int indiceMejorPBest() {
        int g = 0;
        for (int i = 1; i < pBestValor.length; i++) {
            if (pBestValor[i] < pBestValor[g]) {
                g = i;
            }
        }
        return g;
    }

    public double[] getGBest() {
        return gBest.clone();
    }

    public double getGBestValor() {
        return gBestValor;
    }

    public double[][] getPosiciones() {
        return x;
    }
}
