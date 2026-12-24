package es.urjc.abii.aco.mochila;

import java.util.ArrayList;
import java.util.List;

/** Instancia de la mochila 0/1 leída con el formato del enunciado. */
public class InstanciaMochila {

    /** Instancia del ejercicio, tal y como aparece en el enunciado. */
    public static final String ENUNCIADO = """
            # Número de productos
            5
            # Capacidad de la mochila
            10
            # Productos: cada línea contiene valor y peso de un producto
            3 2
            4 3
            5 4
            8 5
            10 9
            """;

    private final int n;
    private final int capacidad;
    private final int[] valor;
    private final int[] peso;

    public InstanciaMochila(String texto) {
        List<String> lineas = new ArrayList<>();
        for (String l : texto.split("\\R")) {
            if (!l.isBlank() && !l.trim().startsWith("#")) {
                lineas.add(l.trim());
            }
        }
        n = Integer.parseInt(lineas.get(0));
        capacidad = Integer.parseInt(lineas.get(1));
        valor = new int[n];
        peso = new int[n];
        for (int j = 0; j < n; j++) {
            String[] partes = lineas.get(2 + j).split("\\s+");
            valor[j] = Integer.parseInt(partes[0]);
            peso[j] = Integer.parseInt(partes[1]);
        }
    }

    public int getN() {
        return n;
    }

    public int getCapacidad() {
        return capacidad;
    }

    public int valor(int j) {
        return valor[j];
    }

    public int peso(int j) {
        return peso[j];
    }

    public int valorTotal(List<Integer> productos) {
        return productos.stream().mapToInt(j -> valor[j]).sum();
    }

    public int pesoTotal(List<Integer> productos) {
        return productos.stream().mapToInt(j -> peso[j]).sum();
    }

    public int sumaValores() {
        int s = 0;
        for (int v : valor) {
            s += v;
        }
        return s;
    }
}
