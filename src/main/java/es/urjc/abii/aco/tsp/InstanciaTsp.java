package es.urjc.abii.aco.tsp;

/** Paso 1 del enunciado: matrices de distancias y de visibilidad. */
public class InstanciaTsp {

    /** Coordenadas de las 5 ciudades del ejercicio (C1..C5). */
    public static final double[][] CIUDADES = {{79, 31}, {87, 90}, {13, 23}, {67, 82}, {63, 17}};

    private final int n;
    private final double[][] distancia;
    private final double[][] visibilidad;

    public InstanciaTsp(double[][] coordenadas) {
        n = coordenadas.length;
        distancia = new double[n][n];
        visibilidad = new double[n][n];
        for (int i = 0; i < n; i++) {
            for (int j = 0; j < n; j++) {
                double dx = coordenadas[i][0] - coordenadas[j][0];
                double dy = coordenadas[i][1] - coordenadas[j][1];
                distancia[i][j] = Math.sqrt(dx * dx + dy * dy);
                // La diagonal no se usa nunca (1/0)
                visibilidad[i][j] = i == j ? 0.0 : 1.0 / distancia[i][j];
            }
        }
    }

    public int getN() {
        return n;
    }

    public double distancia(int i, int j) {
        return distancia[i][j];
    }

    public double visibilidad(int i, int j) {
        return visibilidad[i][j];
    }

    /** Longitud de un recorrido cerrado (incluye la vuelta a la ciudad inicial). */
    public double longitud(int[] ruta) {
        double l = 0;
        for (int k = 0; k < ruta.length; k++) {
            l += distancia[ruta[k]][ruta[(k + 1) % ruta.length]];
        }
        return l;
    }
}
