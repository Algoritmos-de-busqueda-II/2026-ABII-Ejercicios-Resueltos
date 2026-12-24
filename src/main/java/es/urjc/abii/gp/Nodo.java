package es.urjc.abii.gp;

import java.util.ArrayList;
import java.util.List;

/**
 * Nodo inmutable de un árbol de programación genética.
 * Funciones F = {+, -, *, sin, cos}; terminales T = Z ∪ {x}.
 */
public final class Nodo {

    /** Símbolos de función y su aridad. */
    public static final String[] FUNCIONES = {"+", "-", "*", "sin", "cos"};

    private final String simbolo;   // "x", una constante entera o una función
    private final Nodo[] hijos;

    private Nodo(String simbolo, Nodo... hijos) {
        this.simbolo = simbolo;
        this.hijos = hijos;
    }

    // ---------- Constructores cómodos ----------
    public static Nodo x() {
        return new Nodo("x");
    }

    public static Nodo cte(int valor) {
        return new Nodo(Integer.toString(valor));
    }

    public static Nodo f(String funcion, Nodo... hijos) {
        if (hijos.length != aridad(funcion)) {
            throw new IllegalArgumentException("Aridad incorrecta para " + funcion);
        }
        return new Nodo(funcion, hijos);
    }

    public static int aridad(String funcion) {
        return switch (funcion) {
            case "+", "-", "*" -> 2;
            case "sin", "cos" -> 1;
            default -> 0;
        };
    }

    public boolean esTerminal() {
        return hijos.length == 0;
    }

    // ---------- Evaluación ----------
    public double evaluar(double x) {
        if (esTerminal()) {
            return simbolo.equals("x") ? x : Integer.parseInt(simbolo);
        }
        double a = hijos[0].evaluar(x);
        return switch (simbolo) {
            case "+" -> a + hijos[1].evaluar(x);
            case "-" -> a - hijos[1].evaluar(x);
            case "*" -> a * hijos[1].evaluar(x);
            case "sin" -> Math.sin(a);
            case "cos" -> Math.cos(a);
            default -> throw new IllegalStateException(simbolo);
        };
    }

    // ---------- Medidas ----------
    /** Profundidad: niveles entre la raíz y la hoja más alejada (un terminal tiene profundidad 0). */
    public int profundidad() {
        int p = 0;
        for (Nodo h : hijos) {
            p = Math.max(p, 1 + h.profundidad());
        }
        return p;
    }

    public int tamano() {
        int t = 1;
        for (Nodo h : hijos) {
            t += h.tamano();
        }
        return t;
    }

    // ---------- Posiciones (caminos desde la raíz) ----------
    /** Caminos de todos los nodos en preorden; el camino vacío es la raíz. */
    public List<int[]> caminos() {
        List<int[]> res = new ArrayList<>();
        recorrer(new int[0], res);
        return res;
    }

    private void recorrer(int[] camino, List<int[]> res) {
        res.add(camino);
        for (int i = 0; i < hijos.length; i++) {
            int[] c = java.util.Arrays.copyOf(camino, camino.length + 1);
            c[camino.length] = i;
            hijos[i].recorrer(c, res);
        }
    }

    public Nodo obtener(int... camino) {
        Nodo n = this;
        for (int i : camino) {
            n = n.hijos[i];
        }
        return n;
    }

    /** Nuevo árbol igual a este pero con el subárbol de la posición camino sustituido. */
    public Nodo sustituir(int[] camino, Nodo nuevo) {
        return sustituir(camino, 0, nuevo);
    }

    private Nodo sustituir(int[] camino, int nivel, Nodo nuevo) {
        if (nivel == camino.length) {
            return nuevo;
        }
        Nodo[] h = hijos.clone();
        h[camino[nivel]] = hijos[camino[nivel]].sustituir(camino, nivel + 1, nuevo);
        return new Nodo(simbolo, h);
    }

    /** Expresión en notación infija. */
    @Override
    public String toString() {
        if (esTerminal()) {
            return simbolo;
        }
        if (hijos.length == 1) {
            return simbolo + "(" + hijos[0] + ")";
        }
        return "(" + hijos[0] + " " + simbolo + " " + hijos[1] + ")";
    }
}
