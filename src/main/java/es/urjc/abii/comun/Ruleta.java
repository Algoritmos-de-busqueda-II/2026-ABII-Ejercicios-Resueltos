package es.urjc.abii.comun;

/** Selección por ruleta (apuntes, sección 10.5). */
public final class Ruleta {

    private Ruleta() {
    }

    /**
     * Devuelve el índice del primer candidato cuya probabilidad acumulada
     * es mayor o igual que u. Los pesos no necesitan estar normalizados.
     */
    public static int elegir(double[] pesos, double u) {
        double suma = 0;
        for (double p : pesos) {
            suma += p;
        }
        double acumulada = 0;
        for (int i = 0; i < pesos.length; i++) {
            acumulada += pesos[i] / suma;
            if (u <= acumulada) {
                return i;
            }
        }
        return pesos.length - 1;
    }

    /** Probabilidades normalizadas de unos pesos. */
    public static double[] probabilidades(double[] pesos) {
        double suma = 0;
        for (double p : pesos) {
            suma += p;
        }
        double[] prob = new double[pesos.length];
        for (int i = 0; i < pesos.length; i++) {
            prob[i] = pesos[i] / suma;
        }
        return prob;
    }
}
