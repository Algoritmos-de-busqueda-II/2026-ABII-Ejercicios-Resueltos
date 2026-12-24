package es.urjc.abii.comun;

/**
 * Devuelve, en orden, una lista de números declarada de antemano.
 * Se usa para que el programa repita exactamente las trazas del documento.
 */
public class AleatorioFijo implements FuenteAleatoria {

    private final double[] valores;
    private int siguiente = 0;

    public AleatorioFijo(double... valores) {
        this.valores = valores.clone();
    }

    @Override
    public double siguiente() {
        if (siguiente >= valores.length) {
            throw new IllegalStateException("Se han agotado los números aleatorios declarados");
        }
        return valores[siguiente++];
    }

    /** Números que aún no se han usado (debería ser 0 al acabar una traza). */
    public int restantes() {
        return valores.length - siguiente;
    }
}
