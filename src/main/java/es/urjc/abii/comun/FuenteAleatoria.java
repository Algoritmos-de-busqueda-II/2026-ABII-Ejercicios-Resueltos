package es.urjc.abii.comun;

/**
 * Fuente de números aleatorios uniformes en [0, 1).
 * Permite ejecutar los algoritmos con una semilla o con una lista de
 * números declarada de antemano, para reproducir las trazas hechas a mano.
 */
public interface FuenteAleatoria {

    /** Siguiente número aleatorio uniforme en [0, 1). */
    double siguiente();

    /** Entero uniforme en [0, n). */
    default int siguienteEntero(int n) {
        return Math.min(n - 1, (int) (siguiente() * n));
    }
}
