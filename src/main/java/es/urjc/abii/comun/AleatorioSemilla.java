package es.urjc.abii.comun;

import java.util.Random;

/** Números pseudoaleatorios de {@link java.util.Random} con una semilla fija. */
public class AleatorioSemilla implements FuenteAleatoria {

    private final Random random;

    public AleatorioSemilla(long semilla) {
        this.random = new Random(semilla);
    }

    @Override
    public double siguiente() {
        return random.nextDouble();
    }

    @Override
    public int siguienteEntero(int n) {
        return random.nextInt(n);
    }
}
